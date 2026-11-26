# Attack Plan — Brute force sur /login

> Statut : ☐ brouillon ☐ **validé par l'équipe** (date : ____, par : ____)

| Champ | Valeur |
|---|---|
| **ID** | AP-01 |
| **Scénario** | Brute force d'authentification |
| **Endpoint ciblé** | `POST /login` (champs `email`, `password`) |
| **Règle Wazuh visée** | `100101` (niveau 10) — corrélation sur `100100` (`auth_failure`) |
| **MITRE ATT&CK** | `T1110.001` — Password Guessing |
| **Outils** | `hydra`, boucle `curl` |
| **Opérateur** | <nom> |

## 1. Objectif
Générer une rafale d'échecs d'authentification depuis une même IP pour déclencher
l'alerte brute force de Wazuh, et mesurer le délai de détection.

## 2. Périmètre
Uniquement l'instance Docker locale `http://localhost:3000`. Comptes de test seedés
(`app/database/seed.js`), aucun compte réel.

## 3. Pré-requis
- Stack lancée, app saine (`GET /login` -> 200).
- Wazuh ingère `app.log` (vérifié par B).

## 4. Hypothèse de détection
Chaque `POST /login` en échec renvoie `302 -> /login?error=1` et produit une ligne
de log `event_type=auth_failure` (confirmé dans `middleware/logger.js`, le champ
`user` = email tenté, `password` masqué).
Règle atomique `100100` sur `auth_failure`, puis corrélation `100101` au seuil
(8 échecs / 60 s depuis la même `source_ip`).

## 5. Étapes d'exécution
```bash
# -- Option A : hydra --
# Échec = redirection vers /login?error=1 (condition F).
# L'en-tête X-Forwarded-For simule une IP source propre (sinon on voit l'IP du bridge Docker).
hydra -l admin@supportdesk.local -P wordlists/passwords.txt \
  -H "X-Forwarded-For: 203.0.113.42" \
  127.0.0.1 -s 3000 \
  http-post-form "/login:email=^USER^&password=^PASS^:F=error=1"

# -- Option B : boucle curl (20 tentatives rapides) --
for i in $(seq 1 20); do
  curl -s -o /dev/null -H "X-Forwarded-For: 203.0.113.42" \
    -d "email=admin@supportdesk.local&password=wrong$i" \
    http://localhost:3000/login
done
```
> Wordlist : mettre un petit fichier dans `attacks/scripts/wordlists/` (ex. top100),
> NE PAS committer de wordlist volumineuse.

## 6. Critère de succès
- [ ] ≥ 8 `auth_failure` en < 60 s depuis la même IP.
- [ ] Alerte `100101` niveau 10 déclenchée, avec `source_ip` + `user` + `T1110.001`.
- [ ] Délai de détection mesuré (timestamp 1er échec -> timestamp alerte).

## 7. Résultat attendu dans Grafana
Panel « Échecs de login / minute » : pic net ; « Taux d'échec (%) » : bascule vers rouge.

## 8. Risques / rollback
Aucun effet de bord persistant (échecs seulement). Les sessions ne sont pas créées.

## 9. Observations
À reporter dans `attacks/runbooks/01-bruteforce.md`.
