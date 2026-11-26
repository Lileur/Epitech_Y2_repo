# Attack Plan — Contourner sa propre règle, puis la durcir (BONUS)

> Statut : ☐ brouillon ☐ **validé par l'équipe** (date : ____, par : ____)
> Exercice red/blue sur **nos propres règles**, instance Docker locale uniquement.
> Objectif pédagogique : montrer les limites d'un seuil, puis le corriger (C + B).

| Champ | Valeur |
|---|---|
| **ID** | AP-05 (bonus) |
| **Cibles** | règles `100101` (brute force), `100200` (injection), `100301` (scan) |
| **MITRE** | T1110.001 / T1190 / T1595.003 (techniques d'évasion associées) |
| **Outils** | `curl`, boucles shell, `sleep` |

Pour chaque règle : **1) comment on passe sous le radar**, **2) ce qu'on observe**,
**3) comment on durcit** (à appliquer par B, à re-mesurer par C).

---

## 1. Brute force `100101` (8 échecs / 60 s, même source_ip)

**Contournement**
- **Low-and-slow** : espacer les tentatives à > 60 s / fenêtre -> on reste sous `frequency`.
- **Rotation d'IP** : changer `X-Forwarded-For` à chaque essai -> `same_field source_ip` ne corrèle plus.
```bash
# low-and-slow : 1 essai toutes les 10 s (sous le seuil 8/60s)
for i in $(seq 1 20); do
  curl -s -o /dev/null -H "X-Forwarded-For: 203.0.113.42" \
    -d "email=admin@supportdesk.local&password=wrong$i" http://localhost:3000/login
  sleep 10
done
# rotation d'IP : une IP différente par tentative
for i in $(seq 1 30); do
  curl -s -o /dev/null -H "X-Forwarded-For: 203.0.113.$i" \
    -d "email=admin@supportdesk.local&password=wrong$i" http://localhost:3000/login
done
```
**Durcissement (B)**
- Ajouter une règle **basse fréquence / longue fenêtre** (ex. 30 échecs / 1 h) en plus du 8/60s.
- Ajouter une règle corrélée **par compte ciblé** (`same_field user`) indépendante de l'IP,
  pour attraper la rotation d'IP contre un même `user`.
- (Ops) ne pas faire confiance aveuglément à `X-Forwarded-For` : au besoin, logguer aussi l'IP réelle du socket.

## 2. Injection `100200` (regex sur le champ `query`)

**Contournement**
- **Encodage** : `%2527` (double URL-encode), commentaires inline `/**/`, casse mixte -> la regex rate le motif.
- **Changer de vecteur** : passer par `POST /tickets/search` (payload dans `body`, pas `query`).
```bash
curl -s -b cookies.txt "http://localhost:3000/tickets?status=open%2527%20OR%25201=1"
curl -s -b cookies.txt --data-urlencode "search=x'/**/UNION/**/SELECT/**/1--" \
  http://localhost:3000/tickets/search
```
**Durcissement (B)**
- Normaliser avant match (le logger décode déjà `%27` ; gérer le double-encodage).
- Étendre la regex (`/**/`, variantes de casse déjà couvertes par `(?i)`) **et** inspecter `body` en plus de `query`.
- Compléter par une règle comportementale (taux d'erreurs SQL / 500 sur un endpoint).

## 3. Scan `100301` (20 × 404 / 30 s, même source_ip)

**Contournement**
- **Ralentir** le fuzzing (`gobuster --delay`) pour rester sous 20/30s.
- **Rotation d'IP** (même limite que le brute force).
```bash
gobuster dir -u http://localhost:3000 -w common.txt --delay 2s -t 1 \
  -H "X-Forwarded-For: 198.51.100.7"
```
**Durcissement (B)**
- Seconde règle basse fréquence (ex. 100 × 404 / 30 min).
- Corréler aussi sur la **diversité des chemins** (beaucoup d'endpoints uniques), pas que le volume.

---

## Boucle de validation (C + B)
1. C exécute le contournement -> l'alerte **ne** part **pas** (preuve de la limite).
2. B durcit la règle, redémarre le manager.
3. C rejoue -> l'alerte part maintenant.
4. C relance `traffic/normal-traffic.js` -> vérifier que le durcissement **n'augmente pas** les faux positifs.
Documenter chaque itération dans un runbook `attacks/runbooks/05-evasion.md`.
