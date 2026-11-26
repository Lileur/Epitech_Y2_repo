# Attack Plan — Credential stuffing (BONUS)

> Statut : ☐ brouillon ☐ **validé par l'équipe** (date : ____, par : ____)

| Champ | Valeur |
|---|---|
| **ID** | AP-04 (bonus) |
| **Scénario** | Credential stuffing |
| **Endpoint ciblé** | `POST /login` (champs `email`, `password`) |
| **Règle Wazuh visée** | `100102` (niveau 10) — **à créer avec B** |
| **MITRE ATT&CK** | `T1110.004` — Credential Stuffing |
| **Outils** | script maison `attacks/scripts/credential-stuffing.sh` |
| **Opérateur** | <nom> |

## 1. Objectif
Rejouer une liste de couples `email:password` (comme une fuite réutilisée) contre
le login, et vérifier qu'une règle dédiée détecte le pattern.

## 2. Différence avec le brute force (AP-01) — important pour B
| | Brute force (AP-01) | Credential stuffing (AP-04) |
|---|---|---|
| `user` | **un seul** email, N mots de passe | **N emails différents**, 1 mot de passe chacun |
| Signature | beaucoup d'`auth_failure` sur le **même user** | beaucoup d'`auth_failure` sur des **users distincts**, même `source_ip` |
| Règle | `100101` (`same_field` source_ip) | `100102` : corréler sur `source_ip` avec **plusieurs users distincts** |

> La règle `100101` peut déjà déclencher (même IP, seuil d'échecs). Mais une règle
> dédiée `100102` est plus juste : elle caractérise « 1 IP qui teste beaucoup de
> comptes » plutôt que « 1 compte attaqué ». À arbitrer avec B.

## 3. Périmètre
Uniquement `http://localhost:3000`. Fichier de creds = comptes seedés + faux.

## 4. Étapes d'exécution
```bash
# fichier email:password par ligne (voir attacks/scripts/creds-sample.txt)
bash attacks/scripts/credential-stuffing.sh \
  attacks/scripts/creds-sample.txt \
  http://localhost:3000 \
  203.0.113.77      # IP source simulée (X-Forwarded-For)
```

## 5. Critère de succès
- [ ] N `auth_failure` sur des `user` **distincts** depuis la même `source_ip`.
- [ ] Alerte (`100101` et/ou `100102` dédiée) + `T1110.004`.
- [ ] Si un couple valide est dans la liste : `auth_success` -> idéalement une alerte
      « succès après rafale » (niveau 13+, compromission probable).

## 6. Résultat attendu dans Grafana
Pic du taux d'échec, comme le brute force — la distinction (users distincts) se voit
dans Wazuh, pas dans les métriques (à souligner : métriques vs SIEM).

## 7. Risques / rollback
Un couple valide crée une vraie session. Aucun effet de bord persistant sinon.

## 8. Observations
À reporter dans `attacks/runbooks/04-credential-stuffing.md`.
