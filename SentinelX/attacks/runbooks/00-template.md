## Runbook — <SCÉNARIO>

> Un runbook par scénario. Rempli **pendant** la session attaque (C attaque,
> B surveille les alertes, A surveille les logs).

**Métadonnées**
- Date / heure :
- Opérateur :
- Version de l'app / commit :
- Attack Plan associé : `attacks/plans/<xx>.md`

### Commandes exécutées
```bash
# copier les commandes réellement lancées
```

### Observations
- Début HH:MM:SS, fin HH:MM:SS, <N> requêtes, <N> succès
- Côté app : statuts observés, `event_type` produits
- Grafana : panel(s) impacté(s), valeurs (ex. taux d'échec 0 % -> 100 %, pic à …)

### Alertes obtenues
- `<id>` niveau `<n>` à HH:MM:SS (délai <s> s), `source_ip <ip>`, `user <…>`
- Contexte présent : ☐ IP ☐ user ☐ endpoint ☐ MITRE

### Conclusion / actions
- Critère de succès : ☐ atteint ☐ non atteint
- Seuil : ☐ OK ☐ à ajuster (-> B)
- Tickets pour A / B (ex. « vraie IP source via X-Forwarded-For », « étendre la règle au body »)
