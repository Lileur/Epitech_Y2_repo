# Sentinel X

Détection et observabilité d'une application web volontairement vulnérable
(**SupportDesk**). L'app écrit des logs JSON lus par **Wazuh** (détection) et
expose `/metrics` pour **Prometheus + Grafana** (observabilité).

## Démarrage rapide
```bash
cp .env.example .env         # adapter si besoin
docker compose up -d
```

| Service | URL | Identifiants |
|---|---|---|
| Application (SupportDesk) | http://localhost:3000 | `admin@supportdesk.local` / `Admin_123` (admin) · `jdupont@supportdesk.local` / `User_123` (user) |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3001 | admin / admin |
| Wazuh dashboard | https://localhost:8443 | *(ajouté par le rôle B)* |

> ⚠ La stack Wazuh complète demande **8–12 Go de RAM** et peut mettre plusieurs
> minutes à devenir saine. app + prometheus + grafana tournent sur une machine légère.

## Arborescence
```
sentinel-x/
├── CONTRACT.md              # contrat technique (les 3)
├── README.md               # ce fichier (C)
├── docker-compose.yml      # stack finale (C)
├── .env.example            # variables documentées (C)
├── app/                    # application instrumentée (A)
├── monitoring/             # (C)
│   ├── prometheus/prometheus.yml
│   └── grafana/provisioning/   # datasources/ + dashboards/*.json
├── attacks/                # (C)
│   ├── plans/              # 01-bruteforce.md, 02-sqli.md, 03-scan.md
│   ├── runbooks/           # un par scénario
│   └── scripts/
├── traffic/                # trafic réaliste k6 (C)
├── tests/                  # non fonctionnels : charge, sécu, dispo (C)
├── wazuh/                  # décodeurs + règles (B)  [à ajouter]
└── docs/                   # app.md, monitoring.md, detection.md, tests.md
```

## État d'avancement
- [x] Application SupportDesk + logs JSON (A)
- [x] Prometheus + Grafana provisionnés, dashboard 4 panels (C)
- [x] docker-compose (app + monitoring) (C)
- [x] 3 Attack Plans + templates runbook (C)
- [x] Script de trafic réaliste k6 (C)
- [ ] Endpoint `/metrics` exposé par l'app (A)
- [ ] Stack Wazuh + décodeurs + règles (B)
- [ ] Mesure du taux de faux positifs (B + C)

## Documentation
- `docs/monitoring.md` — Prometheus / Grafana (C)
- `docs/endpoints.md` — cartographie des routes (A)
- `tests/README.md` · `traffic/README.md` — tests & trafic (C)
