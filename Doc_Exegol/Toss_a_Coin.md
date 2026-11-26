# Toss a Coin

## Informations

- **Challenge:** Toss a Coin
- **IP cible:** `10.10.0.12`
- **Objectif:** récupérer le fichier `user.txt`
- **Difficulté:** Easy
- **Service principal:** HTTP / SSH

---

## 1. Reconnaissance

Le challenge fournit une adresse IP cible ainsi qu'une page web contenant une image de Jaskier accompagnée du texte :

> "Sing with me this amazing song !"

Le titre de la page est :

> "Toss a coin to your witcher"

Ces éléments orientent la recherche vers la chanson **"Toss a Coin to Your Witcher"**.

---

## 2. Énumération des services

Un scan Nmap a été effectué afin d'identifier les services accessibles sur la machine.

### Commande

```bash
nmap -sC -sV 10.10.0.12
Résultat
22/tcp open  ssh     OpenSSH 10.0p2 Debian 7+deb13u4
80/tcp open  http    Apache 2.4.68 Debian
8080/tcp filtered    http-proxy

Deux services sont particulièrement intéressants :

HTTP (80) : permet d'examiner l'application web.
SSH (22) : pourrait permettre une connexion distante si des identifiants sont trouvés.
3. Analyse de l'application web

La page d'accueil a été consultée avec curl.

Commande
curl http://10.10.0.12/
Résultat
<!DOCTYPE html>
<head>
    <title>Toss a coin to your witcher</title>
    <link rel="stylesheet" type="text/css" href="/main.css">
</head>
<body>
    <h1>Toss a coin to your witcher</h1>
    <p>Don't fight it, you know you want to sing it, it might even help you out.</p>
    <img src="/img/jaskier.jpg" style="height: 40rem;">
</body>

Le contenu fait directement référence à la chanson de Jaskier.

4. Énumération des répertoires

Une énumération des répertoires a été effectuée avec Feroxbuster.

Commande
feroxbuster -u http://10.10.0.12/

Plusieurs chemins intéressants ont été découverts :

/main.css
/img/
/img/jaskier.jpg
/img/jaskier2.jpg
/t/
/t/o/
/t/o/s/
/t/o/s/s/

La structure /t/o/s/s/ est particulièrement intéressante car elle semble représenter les lettres du mot :

t / o / s / s

Cela correspond au début du titre :

Toss a coin to your witcher

5. Recherche du chemin caché

La structure découverte semble utiliser un répertoire par lettre.

En suivant cette logique, le chemin peut être construit à partir des paroles :

toss
a
coin
to
your
witcher
oh
valley
of
plenty

Le chemin découvert est :

/t/o/s/s/_/a/_/c/o/i/n/_/t/o/_/y/o/u/r/_/w/i/t/c/h/e/r/_/o/h/_/v/a/l/l/e/y/_/o/f/_/p/l/e/n/t/y/

Chaque lettre est représentée par un répertoire.

Les _ permettent de séparer les différents mots de la phrase.

6. Analyse du chemin

La page correspondant à ce chemin indique que les paroles ont été correctement trouvées.

Le code source de la page contient notamment :

<p>"So you DO know the lyrics. Well, good for you!"</p>
<img src="/img/jaskier2.jpg" style="height: 40rem;">
<p style="display: none;">jaskier:YouHaveTheMostIncredibleNeckItsLikeASexyGoose</p>

La balise <p> avec display: none est particulièrement importante.

Elle contient des credentials :

Username: jaskier
Password: YouHaveTheMostIncredibleNeckItsLikeASexyGoose

Le mot de passe n'est donc pas affiché directement sur la page, mais reste présent dans le code HTML.

7. Connexion SSH

Le service SSH découvert pendant la reconnaissance peut maintenant être utilisé avec les credentials récupérés.

Commande
ssh jaskier@10.10.0.12

Mot de passe :

YouHaveTheMostIncredibleNeckItsLikeASexyGoose

La connexion SSH est réussie.

8. Recherche du flag

Une fois connecté, le contenu du répertoire personnel de jaskier est examiné.

Commande
ls -la
Résultat pertinent
-r-------- 1 jaskier jaskier   33 Jul 23 13:42 user.txt
-rw-r--r-- 1 root    root    1430 Aug 27 09:42 toss-a-coin.py

Le fichier user.txt est accessible par l'utilisateur jaskier.

Lecture du flag
cat user.txt
Résultat
EPI{R3Sp3C7_D03sNT_M4k3_h1S70rY}
9. Techniques utilisées

Les techniques utilisées pendant ce challenge sont :

Reconnaissance

Identification de la cible et des services réseau avec Nmap.

Énumération Web

Recherche de répertoires et ressources accessibles avec Feroxbuster.

Analyse manuelle de l'application

Analyse du contenu HTML et des différents chemins découverts.

Analyse du code source

Inspection du code HTML d'une page afin d'identifier des informations non visibles dans l'interface.

Credential discovery

Découverte d'un couple identifiant/mot de passe dans une balise HTML masquée avec :

display: none;
Remote Access

Utilisation des credentials récupérés pour se connecter au service SSH.

Local enumeration

Énumération du répertoire personnel après connexion SSH afin de rechercher user.txt.

10. Outils utilisés
Outil	Utilisation
Nmap	Scan des ports et identification des services
Curl	Récupération et analyse des pages HTTP
Feroxbuster	Énumération des répertoires Web
SSH	Connexion distante à la machine
ls	Énumération des fichiers après connexion
cat	Lecture du flag
11. Tentatives non concluantes

Plusieurs pistes ont également été vérifiées avant de trouver la bonne méthode.

Recherche directe du flag sur le serveur Web
curl http://10.10.0.12/user.txt

Résultat :

404 Not Found

Le fichier user.txt n'était donc pas directement accessible via HTTP.

Énumération avec Gobuster

Une tentative d'utilisation de Gobuster sur le chemin construit à partir des paroles n'a pas donné de résultat exploitable.

Cette approche a finalement été abandonnée au profit de l'analyse directe du chemin correspondant aux paroles.

Analyse des images

Les images jaskier.jpg et jaskier2.jpg ont également été examinées afin de rechercher d'éventuelles données cachées.

Les outils utilisés comprenaient notamment :

exiftool
binwalk
strings
steghide

Aucune information directement exploitable n'a été obtenue par ces méthodes.

La piste importante était finalement la structure des répertoires et l'analyse du code source de la page atteinte.

12. Chaîne d'exploitation

La chaîne complète permettant de résoudre le challenge est :

Nmap
  |
  v
HTTP :80
  |
  v
Analyse de la page
  |
  v
"Toss a coin to your witcher"
  |
  v
Énumération des répertoires
  |
  v
/t/o/s/s/...
  |
  v
Construction du chemin avec les paroles
  |
  v
Page cachée
  |
  v
Code source HTML
  |
  v
jaskier : YouHaveTheMostIncredibleNeckItsLikeASexyGoose
  |
  v
SSH
  |
  v
/home/jaskier/user.txt
  |
  v
EPI{R3Sp3C7_D03sNT_M4k3_h1S70rY}
13. Flag
EPI{R3Sp3C7_D03sNT_M4k3_h1S70rY}
Conclusion

Le challenge repose principalement sur l'observation des indices fournis par l'application Web. Le titre et les différents textes orientent vers les paroles de Toss a Coin to Your Witcher. La structure des répertoires reprend ensuite les lettres des paroles, permettant d'atteindre une page cachée.

L'analyse du code source de cette page révèle finalement des credentials SSH dissimulés dans une balise HTML invisible. Ces credentials permettent d'obtenir un accès SSH avec l'utilisateur jaskier, puis de récupérer le fichier user.txt.



### Petit point important

J'ai volontairement documenté **les tentatives qui n'ont pas marché** (`Gobuster`, `steghide`, `binwalk`, etc.). C'est utile pour un rapport de pentest : ça montre que tu as réellement suivi une méthodologie et pourquoi certaines pistes ont été écartées, plutôt que de présenter uniquement la solution finale.