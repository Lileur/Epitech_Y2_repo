#!/usr/bin/env bash
# Attaque + vérification de détection (BONUS CI) — rôle C
# Joue un brute force et VÉRIFIE que la chaîne de détection l'a bien vu.
# Réutilisable en local ET dans la CI (.github/workflows/attack-detection.yml).
# PÉRIMÈTRE : instance Docker locale uniquement.
#
# Aujourd'hui : assertion sur les LOGS applicatifs (app.log) -> N auth_failure
# depuis la même IP. Quand B aura intégré Wazuh, étendre à l'assertion sur
# l'alerte 100101 dans alerts.json (voir TODO en bas).
#
# Usage:  bash attacks/scripts/attack-check.sh
#         BASE_URL=http://localhost:3000 ATTACKER_IP=203.0.113.42 THRESHOLD=8 bash attacks/scripts/attack-check.sh

set -eu

BASE_URL="${BASE_URL:-http://localhost:3000}"
ATTACKER_IP="${ATTACKER_IP:-203.0.113.42}"
ATTEMPTS="${ATTEMPTS:-12}"
THRESHOLD="${THRESHOLD:-8}"
SERVICE="${SERVICE:-supportdesk}"
LOG_FILE="${LOG_FILE:-/var/log/sentinel/app.log}"

echo "== Attaque : $ATTEMPTS échecs de login depuis $ATTACKER_IP vers $BASE_URL =="
for i in $(seq 1 "$ATTEMPTS"); do
  curl -s -o /dev/null \
    -H "X-Forwarded-For: $ATTACKER_IP" \
    --data-urlencode "email=admin@supportdesk.local" \
    --data-urlencode "password=wrong-$i" \
    "$BASE_URL/login"
done

# laisse le temps au log d'être flushé
sleep 2

echo "== Vérification : auth_failure depuis $ATTACKER_IP dans $LOG_FILE =="
count=$(docker compose exec -T "$SERVICE" cat "$LOG_FILE" \
  | grep '"event_type":"auth_failure"' \
  | grep -c "\"source_ip\":\"$ATTACKER_IP\"" || true)

echo "auth_failure détectés pour cette IP : $count (seuil attendu : $THRESHOLD)"

if [ "$count" -ge "$THRESHOLD" ]; then
  echo "✅ Détection OK : le pattern brute force est présent dans les logs."
  exit 0
else
  echo "❌ Détection KO : moins de $THRESHOLD auth_failure enregistrés."
  echo "   Dernières lignes du log :"
  docker compose exec -T "$SERVICE" tail -n 5 "$LOG_FILE" || true
  exit 1
fi

# TODO (après intégration Wazuh par B) :
#   Remplacer/compléter l'assertion par la présence de l'alerte 100101 :
#   docker compose exec -T wazuh.manager \
#     grep -c '"id":"100101"' /var/ossec/logs/alerts/alerts.json
