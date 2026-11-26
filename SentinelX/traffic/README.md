# Trafic réaliste (rôle C)

Script de référence qui simule des utilisateurs normaux. Il sert de **base de
mesure du taux de faux positifs** : pendant qu'il tourne, Wazuh ne devrait
déclencher aucune alerte de haute sévérité. Toute alerte pendant ce trafic =
faux positif à qualifier (rôle B).

## Paramètres figés (à acter dans CONTRACT.md avant la mesure)
| Paramètre | Valeur par défaut | Variable |
|---|---|---|
| Outil | k6 | — |
| Débit | 5 req/s | `RATE` |
| Durée | 5 min (30 min pour la mesure finale) | `DURATION` |
| Cible | http://localhost:3000 | `BASE_URL` |
| % d'échecs de login | ~3 % (fautes de frappe) | en dur dans le script |

> ⚠ Une fois la mesure finale lancée, **ne plus modifier** le script ni ses
> paramètres, sinon la mesure n'est pas valide (CONTRACT.md).

## Installation de k6
- Windows : `winget install k6` ou `choco install k6`
- Doc : https://grafana.com/docs/k6/latest/set-up/install-k6/

## Lancer
```bash
# profil par défaut (5 req/s, 5 min)
k6 run traffic/normal-traffic.js

# mesure finale (exemple : 5 req/s pendant 30 min)
k6 run -e RATE=5 -e DURATION=30m traffic/normal-traffic.js
```

## Pendant la mesure
- Grafana doit montrer un trafic régulier, sans pic du taux d'échec.
- Wazuh : aucune alerte niveau ≥ 10. Noter toute alerte -> faux positif (B).
