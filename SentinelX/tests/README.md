# Tests non fonctionnels (rôle C)

Les tests fonctionnels (par endpoint) sont portés par A dans `app/tests/`.
Ici : **performance, sécurité, disponibilité** de la chaîne complète.

## 1. Performance / charge
Objectif : vérifier que l'app, les logs et `/metrics` tiennent sous charge, et
mesurer la latence.
```bash
# montée en charge progressive avec k6 (réutilise le profil de trafic)
k6 run -e RATE=20 -e DURATION=5m traffic/normal-traffic.js
```
À relever : latence p95 (Grafana), taux d'erreur, `/metrics` répond toujours,
`app.log` continue de se remplir.

## 2. Sécurité
- En-têtes HTTP de réponse (présence/absence : `X-Frame-Options`, CSP…).
- Entrées malformées (payloads cassés) -> pas de crash, 4xx propre.
- Rate limiting : absent aujourd'hui sur `/login` (c'est l'objet de la détection).
- **Aucun secret dans les logs** : vérifier que `password` est bien masqué (`***`).
```bash
grep -i '"password"' /var/log/sentinel/app.log   # ne doit jamais montrer de mot de passe en clair
```

## 3. Disponibilité
- Redémarrage d'un service et temps de reprise :
```bash
docker compose restart supportdesk
# vérifier : healthcheck repasse healthy, Prometheus re-scrape, Grafana reprend
docker compose ps
```
- Comportement si l'app redémarre entre deux scrapes Prometheus (les counters
  repartent de 0 -> c'est pourquoi les dashboards utilisent `rate()`).

## Résultats
Consigner les mesures dans `docs/tests.md` (porteur : A pour le fonctionnel,
C pour le non-fonctionnel).
