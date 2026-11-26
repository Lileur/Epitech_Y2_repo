# Persona — newsletter personnalisée pilotée par chatbot (n8n)

Persona est un agrégateur d'actualités **sans interface** : tout passe par un **Chat Trigger n8n**.
L'utilisateur crée un compte, se connecte, donne ses centres d'intérêt, son heure et son fuseau,
puis reçoit chaque jour (ou chaque semaine) une newsletter HTML par email, avec un lien et un résumé par article.


## 1. Fonctionnement

Le projet contient un workflow principal, `Persona - Chatbot.json` (68 nœuds), avec deux entrées,
ainsi qu'un petit workflow d'initialisation de PostgreSQL à exécuter une seule fois.

```
Chat Trigger ─► authentification par jeton ─► commandes (preferences, newsletter, unsubscribe, logout, delete)
                         │
                         └─► (non connecté) register / login / verify / help

Schedule Trigger (chaque minute) ─► utilisateurs dont c'est l'heure ─► génération de la newsletter
```

**Génération d'une newsletter** (commune au Schedule et à `/newsletter`) :

1. Lecture de 3 flux RSS : **BBC World**, **The Guardian (World)**, **NASA**. Un flux en panne n'arrête pas les autres.
2. Nettoyage du HTML, suppression des doublons, des articles de plus de **14 jours** et de ceux déjà envoyés à l'utilisateur ces **30 derniers jours**.
3. Filtrage : un article est retenu s'il contient au moins un centre d'intérêt de l'utilisateur dans son titre ou sa description. Les 5 meilleurs sont gardés.
4. **Agent IA** (OpenAI `gpt-5-mini`) : classe les articles et rédige un résumé en français de 2 à 3 phrases.
5. Un nœud de validation ne garde que les URL présentes dans les candidats. Si l'IA échoue, un **secours sans IA** utilise l'extrait de la source.
6. Email HTML envoyé en SMTP, puis enregistrement du succès ou de l'échec dans `persona.newsletters`.

## 2. Prérequis

| Élément | Détail |
|---|---|
| Node.js | **v24 ou plus** (exigé par les versions récentes de n8n). Installation conseillée via [nvm](https://github.com/nvm-sh/nvm) |
| PostgreSQL | 13 ou plus, avec l'extension `pgcrypto` |
| Serveur SMTP | Un compte réel, ou [Mailpit](https://github.com/axllent/mailpit) pour tester sans envoyer de vrais emails |
| Clé API OpenAI | Optionnelle : sans elle, le secours sans IA fonctionne, mais les résumés seront les extraits bruts |

## 3. Installation de n8n

```bash
# Node 24 via nvm
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.1/install.sh | bash
# rouvrir le terminal, puis :
nvm install 24 && nvm use 24

npm install n8n -g
n8n start
```

L'éditeur est accessible sur <http://localhost:5678> (créez le compte propriétaire au premier lancement).
Aucun **community node** n'est nécessaire : seuls des nœuds officiels sont utilisés.

> Le message `Failed to start Python task runner` au démarrage est sans effet : tous les nœuds Code du workflow sont en JavaScript.

## 4. Base de données PostgreSQL

Exemple avec Docker :

```bash
docker run -d --name persona-db -e POSTGRES_PASSWORD=changeme -e POSTGRES_DB=persona \
  -p 5432:5432 postgres:16
```

Créez ensuite un credential PostgreSQL dans n8n, importez
`Persona - Initialiser inscription.json`, sélectionnez ce credential dans le nœud
`Créer les tables et fonctions`, puis exécutez le workflow une fois.

Ce workflow exécute le contenu de `sql/register.sql` et crée le schéma `persona` avec :

- tables `users`, `sessions`, `auth_requests`, `newsletters` ;
- fonctions `request_auth`, `auth_delivery`, `verify_auth`, `create_session`, `session_user`, appelées par le workflow.

Cette initialisation doit être exécutée **avant** l'activation du workflow principal,
sinon l'authentification et le déclencheur planifié échouent.

Il est également possible d'exécuter directement le fichier SQL :

```bash
docker exec -i persona-db psql -U postgres -d persona < sql/register.sql
```

Vérification : `docker exec -it persona-db psql -U postgres -d persona -c "\dt persona.*"` doit lister 4 tables.

## 5. Import du workflow et credentials

1. Importez et exécutez d'abord `Persona - Initialiser inscription.json` comme expliqué dans la section précédente.
2. Dans n8n : **Workflows → ⋯ → Import from file** → `Persona - Chatbot.json`.
3. Créez les credentials ci-dessous (**Credentials → Create**), puis ouvrez chaque nœud signalé par un triangle rouge pour les sélectionner. Le fichier ne contient volontairement aucun credential.

| Credential | Type n8n | Nœuds concernés | À renseigner |
|---|---|---|---|
| PostgreSQL | `Postgres` | les **15** nœuds Postgres | hôte, port 5432, base `persona`, utilisateur, mot de passe |
| SMTP | `SMTP` | `Authentification - Envoyer code`, `Newsletter - Envoyer email` | hôte, port, utilisateur, mot de passe, SSL/TLS |
| OpenAI | `OpenAI` | `OpenAI Chat Model - Newsletter` | clé API |

4. **Adresse d'expéditeur** : dans les deux nœuds d'envoi, le champ **From Email** est vide dans le fichier. Renseignez-le (par exemple `Persona <votre@adresse>`). Avec Gmail, utilisez un [mot de passe d'application](https://support.google.com/accounts/answer/185833) et `smtp.gmail.com` port 465 (SSL).
5. **Sans compte email réel** : lancez `docker run -d -p 1025:1025 -p 8025:8025 axllent/mailpit`, puis SMTP hôte `localhost`, port `1025`, sans authentification ni SSL. Les emails sont lisibles sur <http://localhost:8025>. Si n8n fonctionne lui aussi dans Docker, utilisez le nom du service Mailpit à la place de `localhost`.
6. **Activez** le workflow principal (bouton Active / Publish en haut à droite). Le déclencheur planifié ne tourne que s'il est actif.

## 6. Utilisation via le chatbot

Ouvrez le workflow puis **Open chat** (ou utilisez l'URL du Chat Trigger si vous la rendez publique).

### Compte et connexion (sans mot de passe)

| Commande | Effet |
|---|---|
| `/help` | affiche l'aide |
| `/register <pseudo> <email>` | demande la création d'un compte ; un code à 6 chiffres est envoyé par email |
| `/login <email>` | envoie un code de connexion |
| `/verify <email> <code>` | valide le code. Pour un `register`, le compte est créé. Dans les deux cas, un **jeton de session** de 64 caractères (valable 24 h) est renvoyé |

### Commandes réservées (le jeton est obligatoire)

| Commande | Effet |
|---|---|
| `/preferences <jeton>` | affiche votre configuration |
| `/preferences <jeton> <intérêts> <HH:MM> <fuseau> <daily\|weekly>` | enregistre intérêts, heure, fuseau et fréquence, et **active l'abonnement** |
| `/newsletter <jeton>` | envoie immédiatement une newsletter |
| `/unsubscribe <jeton>` | arrête les envois programmés (le compte est conservé) |
| `/logout <jeton>` | supprime la session |
| `/delete <jeton> CONFIRMER` | supprime définitivement le compte et les données |

Exemple complet :

```
/register alice alice@example.com
/verify alice@example.com 123456
/preferences 3f9a…(64 caractères) technology, space, climate 08:30 Europe/Paris daily
```

Règles : 1 à 10 centres d'intérêt séparés par des virgules (2 à 40 caractères), heure au format `HH:MM`, fuseau IANA (`Europe/Paris`, `America/New_York`…). `weekly` envoie le **lundi**.

> **Écrivez les centres d'intérêt en anglais** (`technology`, `space`, `climate`, `economy`…) : les trois sources sont anglophones et le filtre cherche ces mots dans leurs titres et descriptions. Seuls les résumés sont rédigés en français. Un intérêt en français comme `technologie` ne trouvera presque rien.

## 7. Tester rapidement un envoi

**Envoi immédiat (le plus rapide)** : après connexion et `/preferences`, tapez `/newsletter <jeton>`.

**Envoi planifié** (celui à montrer en démo) :

1. Le workflow doit être **actif** et le Schedule Trigger tourne chaque minute.
2. Choisissez une heure à **2 ou 3 minutes** de l'heure actuelle dans **votre fuseau** :
   ```
   /preferences <jeton> technology, space 14:07 Europe/Paris daily
   ```
3. À 14:07 précisément, l'email part (la comparaison se fait à la minute près). Contrôlez dans **Executions** et dans votre boîte mail (ou Mailpit).
4. Une seule newsletter planifiée est envoyée par jour et par utilisateur. Pour rejouer le test le même jour, récupérez d'abord l'identifiant de votre utilisateur, puis supprimez uniquement ses envois réussis du jour :
   ```sql
   SELECT user_id, username, email FROM persona.users;

   DELETE FROM persona.newsletters
   WHERE user_id = '<votre-user-id>'::uuid
     AND status = 'sent'
     AND sent_at::date = current_date;
   ```
   Les articles déjà envoyés sont aussi exclus pendant 30 jours ; si le test ne trouve plus rien, changez d'intérêts.

## 8. Sécurité

- **Authentification** : code à usage unique par email, valable 10 minutes, stocké haché, **5 essais maximum**, limité à 1 demande par minute et 3 par heure et par adresse.
- **Pas d'énumération de comptes** : `/register` et `/login` renvoient la même réponse générale, que l'adresse soit éligible ou non. Un observateur du chatbot ne peut donc pas déterminer si un compte existe.
- **Sessions** : jeton aléatoire de 256 bits, **seul son hash est stocké**, expiration à 24 h, révocable avec `/logout`.
- **Isolation** : chaque commande réservée résout l'utilisateur à partir du jeton, jamais à partir d'un identifiant fourni par l'utilisateur. On ne peut donc pas lire ni modifier le profil d'un autre. Il n'existe pas de commande d'administration exposée par le chat.
- **Injection SQL** : toutes les requêtes sont paramétrées (`$1`, `$2`…).
- **Entrées validées** par expressions régulières (pseudo, email, code, préférences, fuseau).
- **Agent IA** : il ne reçoit que les articles et les intérêts, jamais de données d'authentification, et ne prend aucune décision d'autorisation. Titres et extraits sont traités comme des données non fiables (anti prompt-injection), et sa sortie est limitée aux URL candidates.
- **Email HTML** : tout le contenu externe est échappé.
- **Secrets** : aucun credential, email ni clé dans le JSON. Ne committez jamais vos credentials, et vérifiez le JSON avant tout export (voir la note du sujet sur les en-têtes HTTP).

## 9. RGPD

| Sujet | Mise en œuvre |
|---|---|
| Données stockées | email, pseudo, centres d'intérêt, fuseau, heure, fréquence, historique des URL envoyées. Rien de plus |
| Minimisation | pas de mot de passe, pas de nom réel, pas d'adresse IP |
| Base légale | l'utilisateur fournit lui-même son email et active l'envoi via `/preferences`, après avoir prouvé qu'il en est propriétaire (double confirmation par code) |
| Désabonnement | `/unsubscribe <jeton>` stoppe immédiatement tout envoi |
| Effacement | `/delete <jeton> CONFIRMER` supprime le compte, ses sessions, ses demandes de code et son historique (suppression en cascade) |
| Sécurité des données | codes et jetons hachés, requêtes paramétrées, accès par jeton |

À prévoir avant un déploiement réel en Europe : politique de confidentialité, durée de conservation de l'historique, lien de désabonnement cliquable dans l'email, hébergement et sous-traitants (SMTP, OpenAI) à documenter.

## 10. Limites connues

- Le **jeton circule dans le chat** : il apparaît dans l'historique de la conversation, donc à ne pas utiliser sur un poste partagé.
- Le **désabonnement passe par le chat** et nécessite un jeton valide : l'email n'a pas de lien de désabonnement en un clic.
- Le **filtrage est lexical** (mots-clés) et limité aux 3 sources ; l'IA ne fait que classer et résumer les candidats.
- L'envoi planifié compare l'heure **à la minute près** : si n8n est arrêté à cette minute, l'envoi du jour est manqué.
- L'historique `newsletters` n'est pas purgé automatiquement (seulement à la suppression du compte).
- Le sujet de l'email et le texte des réponses sont en français.

## 11. Dépannage

| Symptôme | Cause probable |
|---|---|
| `relation "persona.newsletters" does not exist` | le workflow `Persona - Initialiser inscription.json` ou `sql/register.sql` n'a pas été exécuté |
| `function persona.session_user(...) does not exist` | idem, ou mauvaise base sélectionnée dans le credential |
| Aucun email de code reçu | SMTP ou **From Email** mal configuré ; vérifiez le nœud `Authentification - Envoyer code` dans Executions. Pensez aux spams |
| `Demande impossible pour le moment` | format incorrect, ou limite de débit atteinte (attendez 1 minute) |
| La newsletter dit qu'aucune actualité n'a été trouvée | intérêts trop spécifiques ou en français ; essayez `world, technology, space` |
| L'envoi planifié ne part pas | workflow inactif, fuseau ou heure incorrects (`/preferences <jeton>` pour vérifier), ou envoi déjà fait aujourd'hui |
| `EACCES` à l'installation de n8n | n'utilisez pas `sudo` : passez par nvm |

