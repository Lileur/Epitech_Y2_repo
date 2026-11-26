# Attack Plan — <TITRE>

> Statut : ☐ brouillon ☐ **validé par l'équipe** (date : ____, par : ____)
> Un plan est écrit et **validé AVANT** toute exécution (voir CONTRACT.md).

| Champ | Valeur |
|---|---|
| **ID** | AP-00 |
| **Scénario** | <brute force / injection / scan …> |
| **Endpoint(s) ciblé(s)** | `<METHOD /path>` |
| **Règle Wazuh visée** | `<id>` (niveau `<n>`) — porteur B |
| **MITRE ATT&CK** | `<Txxxx.xxx>` — <nom technique> |
| **Outils** | `<hydra / sqlmap / ffuf / curl …>` |
| **Opérateur** | <nom> |
| **Date d'exécution prévue** | <date> |

## 1. Objectif
Ce que l'attaque cherche à prouver (ex. « déclencher l'alerte brute force et
vérifier le délai de détection »).

## 2. Périmètre (scope)
- **Cible : uniquement l'instance Docker locale** (`http://localhost:3000`).
- Aucune cible tierce, aucun scan hors de cette instance.

## 3. Pré-requis
- Stack lancée (`docker compose up -d`), app et Wazuh sains.
- (Si besoin) session authentifiée : voir section cookie du plan concerné.

## 4. Hypothèse de détection
Quel événement de log (`event_type`) doit apparaître, et quelle règle doit
déclencher (atomique -> corrélation).

## 5. Étapes d'exécution
```bash
# commandes exactes, reproductibles
```

## 6. Critère de succès
- [ ] L'attaque produit l'effet attendu côté app (statuts, logs).
- [ ] L'alerte Wazuh attendue se déclenche (id, niveau, délai).
- [ ] Le contexte est présent dans l'alerte (source_ip, user, endpoint, MITRE).

## 7. Résultat attendu dans Grafana
Quel panel bouge (ex. pic du taux d'échec, hausse des 404).

## 8. Risques / rollback
Effets de bord (DB polluée, logs volumineux) et comment revenir à l'état sain.

## 9. Observations (rempli après coup -> reporté dans le runbook)
À remplir pendant la session attaque.
