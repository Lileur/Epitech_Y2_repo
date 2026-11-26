# Monitoring — Prometheus & Grafana (rôle C)

## Vue d'ensemble
```
supportdesk /metrics  ──scrape 15s──▶  Prometheus  ──PromQL──▶  Grafana
```
- **Prometheus** collecte les métriques exposées par l'app sur `/metrics`.
- **Grafana** les visualise. Datasource et dashboard sont **provisionnés**
  (aucun clic de configuration au démarrage).

## Fichiers
| Fichier | Rôle |
|---|---|
| `monitoring/prometheus/prometheus.yml` | cible `supportdesk:3000/metrics`, scrape 15 s |
| `monitoring/grafana/provisioning/datasources/prometheus.yml` | datasource (uid `prometheus`) |
| `monitoring/grafana/provisioning/dashboards/dashboards.yml` | provider qui charge les dashboards |
| `monitoring/grafana/provisioning/dashboards/sentinel-overview.json` | dashboard 4 panels |

## Accès
| Service | URL | Identifiants |
|---|---|---|
| App | http://localhost:3000 | comptes seedés |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3001 | admin / admin (`.env`) |

## Métriques attendues (contrat avec A)
Le dashboard suppose ces métriques exposées par A sur `/metrics` :
- `auth_attempts_total{result="success|failure"}` — counter
- `http_requests_total{method,route,status}` — counter
- `http_request_duration_seconds_bucket{...,le}` — histogram

> Si A change un nom de métrique ou un label, le panel correspondant casse.
> Toute modification passe par CONTRACT.md (revue de contrat).

## Panels du dashboard « Sentinel X - Overview »
| Panel | PromQL |
|---|---|
| Échecs de login / minute | `sum(rate(auth_attempts_total{result="failure"}[1m])) * 60` |
| Taux d'échec (%) | `100 * sum(rate(auth_attempts_total{result="failure"}[5m])) / clamp_min(sum(rate(auth_attempts_total[5m])),1)` |
| Requêtes par statut | `sum by (status) (rate(http_requests_total[1m]))` |
| Latence p95 | `histogram_quantile(0.95, sum by (le) (rate(http_request_duration_seconds_bucket[5m])))` |

## Vérifier que c'est prêt
1. `docker compose up -d`
2. Prometheus > **Status > Targets** : `sentinel-app` en **UP**
   (si `/metrics` pas encore fourni par A -> DOWN, c'est attendu).
3. Grafana : dossier **Sentinel X** > dashboard **Overview** visible sans config.

## Points de soutenance
- Prometheus (collecte/stockage time-series, pull) vs Grafana (visualisation).
  On peut utiliser Prometheus seul (UI basique) ; Grafana a besoin d'une source.
- Alternatives : InfluxDB, Datadog, VictoriaMetrics.
- Types de métriques : counter / gauge / histogram / summary.
- App qui redémarre entre deux scrapes : counters remis à 0 -> toujours `rate()`.
- Valeur brute vs `rate()` : la brute ne fait que monter ; `rate()` = débit/s.
