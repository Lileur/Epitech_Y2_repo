# Attack Plan — Énumération de répertoires & path traversal

> Statut : ☐ brouillon ☐ **validé par l'équipe** (date : ____, par : ____)

| Champ | Valeur |
|---|---|
| **ID** | AP-03 |
| **Scénario** | Scan / énumération de chemins + path traversal |
| **Endpoints ciblés** | `/<fuzz>` (404 en masse) · `GET /kb/view?doc=<traversal>` |
| **Règle Wazuh visée** | `100301` (niveau 8) — corrélation sur `100300` (`not_found`) |
| **MITRE ATT&CK** | `T1595.003` — Wordlist Scanning |
| **Outils** | `gobuster`, `ffuf`, `curl` |
| **Opérateur** | <nom> |

## 1. Objectif
Générer un volume de 404 caractéristique d'un scan automatisé pour déclencher
`100301`, puis tester le path traversal sur `/kb/view` (`doc` utilisé tel quel
comme chemin de fichier dans `routes/kb.js`).

## 2. Périmètre
Uniquement `http://localhost:3000`.

## 3. Pré-requis
- Stack lancée. Pour `/kb/view`, une session est requise (voir plan AP-02 pour le cookie).

## 4. Hypothèse de détection
Chaque chemin inconnu renvoie `404` -> `event_type=not_found` (logger).
Corrélation `100301` : 20 × 404 en 30 s depuis la même `source_ip`.
Le path traversal réussi renvoie `200` (fichier lu) ; sinon `404`.

## 5. Étapes d'exécution
```bash
# -- Énumération de répertoires (génère les 404) --
gobuster dir -u http://localhost:3000 \
  -w /usr/share/wordlists/dirb/common.txt \
  -H "X-Forwarded-For: 198.51.100.7" -t 30

# équivalent ffuf
ffuf -u http://localhost:3000/FUZZ \
  -w /usr/share/wordlists/dirb/common.txt \
  -H "X-Forwarded-For: 198.51.100.7"

# -- Path traversal sur /kb/view (avec cookie authentifié) --
curl -s -b cookies.txt \
  "http://localhost:3000/kb/view?doc=../../database/db.js"
curl -s -b cookies.txt \
  "http://localhost:3000/kb/view?doc=../../../../etc/passwd"
```

## 6. Critère de succès
- [ ] ≥ 20 `not_found` en < 30 s -> alerte `100301` niveau 8 + `T1595.003`.
- [ ] Au moins une réponse `200` prouvant la lecture d'un fichier hors `public/kb`.
- [ ] Contexte dans l'alerte : `source_ip`, nombre de 404, timeframe.

## 7. Résultat attendu dans Grafana
Panel « Requêtes par statut HTTP » : forte hausse de la série `404`.

## 8. Risques / rollback
Lecture seule côté traversal (pas d'écriture). Logs volumineux : prévu.

## 9. Observations
À reporter dans `attacks/runbooks/03-scan.md`.
