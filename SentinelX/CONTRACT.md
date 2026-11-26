# CONTRACT.md — Contrat technique Sentinel X

> Document co-rédigé par les 3. Revu au 1er check-in.
> **Sections C (réseau, ports, variables d'env, structure repo) : pré-remplies.**
> Sections A et B : à compléter / valider ensemble (marquées **TODO**).

---

## 1. Schéma de log — porteur A **[TODO A]**
Une ligne JSON plate par événement, `timestamp` ISO 8601 UTC.
Champs actuels observés dans `app/middleware/logger.js` (à figer ici) :
`timestamp, level, event_type, source_ip, user, endpoint, method, status_code,
message, query, body, user_agent, duration_ms`.

## 2. event_type — porteurs A + B **[TODO A+B]**
Liste fermée. Observés : `auth_success, auth_failure, logout, request,
not_found, forbidden, server_error`. À compléter (`rate_limit_exceeded`,
`suspicious_input` ?) selon les besoins des règles B.

## 3. level — porteur A **[TODO A]**
INFO / WARN / ERROR. Actuel : ≥500 ERROR, ≥400 WARN, sinon INFO.

## 4. Fichier de log — porteurs A + B
- Chemin dans le conteneur : `/var/log/sentinel/app.log`
- Volume Docker partagé : **`app_logs`** (app en écriture, wazuh.manager en lecture)
- Rotation : **[TODO A+B]**

## 5. Métriques — porteurs A + C
Noms attendus (à exposer par A, utilisés par le dashboard C) :
| Nom | Type | Labels |
|---|---|---|
| `auth_attempts_total` | counter | `result` (success/failure) |
| `http_requests_total` | counter | `method`, `route`, `status` |
| `http_request_duration_seconds` | histogram | `method`, `route`, `status` |
**Interdit en label : IP et user** (cardinalité). Route générique (`/tickets/:id`), pas l'URL réelle.

## 6. Ports et réseaux — porteur C ✅
Réseau Docker : **`sentinel-net`** (bridge).

| Service | Port interne | Port hôte | Variable |
|---|---|---|---|
| supportdesk | 3000 | 3000 | `APP_PORT` |
| prometheus | 9090 | 9090 | `PROMETHEUS_PORT` |
| grafana | 3000 | **3001** | `GRAFANA_PORT` |
| wazuh.manager | 1514/1515/55000 | 55000 | **[TODO B]** |
| wazuh.indexer | 9200 | 9200 | **[TODO B]** |
| wazuh.dashboard | 5601 | **8443** | **[TODO B]** |

> Grafana en 3001 côté hôte pour éviter le conflit avec l'app (3000).

## 7. Variables d'environnement — porteur C ✅
Voir `.env.example` (versionné). `.env` jamais committé. Aucun secret en clair.

## 8. IDs de règles — porteur B **[TODO B]**
Plages réservées : `100100-199` auth · `100200-299` web · `100300-399` scan · `100400+` divers.

## 9. Définition du faux positif — porteurs B + C **[TODO B+C]**
- Formule : alertes déclenchées par le trafic normal / total des alertes.
- Fenêtre de mesure : **à définir** (ex. 30 min de `traffic/normal-traffic.js` figé).

## 10. Workflow Git — les 3
- Une branche par fonctionnalité (`feat/…`, `docs/…`).
- PR relue par une autre personne avant merge.
- Convention de commits : **[à acter]**.

---
### Structure du dépôt — porteur C ✅
Voir `README.md` (arborescence) : `app/` (A), `monitoring/` + `attacks/` +
`traffic/` + `tests/` (C), `wazuh/` (B), `docs/` (partagé).
