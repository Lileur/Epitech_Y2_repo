#!/usr/bin/env bash
# Mesure du cold-start de la stack (BONUS dispo) — rôle C
# Démarre la stack à froid et mesure le temps jusqu'à ce que tous les services
# soient "healthy". S'appuie sur les healthchecks du docker-compose.
#
# Usage:  bash tests/cold-start.sh
#         SERVICES="supportdesk prometheus grafana" bash tests/cold-start.sh
#
# Prérequis : .env présent (cp .env.example .env), Docker lancé.

set -u

SERVICES="${SERVICES:-supportdesk prometheus grafana}"
TIMEOUT="${TIMEOUT:-300}"   # secondes max d'attente

echo "== Cold-start : arrêt propre de la stack =="
docker compose down >/dev/null 2>&1

echo "== Build + up -d =="
start=$(date +%s)
docker compose up -d --build >/dev/null

echo "== Attente que les services soient healthy (timeout ${TIMEOUT}s) =="
all_healthy() {
  for s in $SERVICES; do
    cid=$(docker compose ps -q "$s" 2>/dev/null)
    [ -n "$cid" ] || return 1
    status=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}' "$cid" 2>/dev/null)
    [ "$status" = "healthy" ] || return 1
  done
  return 0
}

while true; do
  if all_healthy; then
    end=$(date +%s)
    echo ""
    echo "✅ Tous les services sont healthy en $((end - start)) s."
    docker compose ps
    exit 0
  fi
  now=$(date +%s)
  if [ $((now - start)) -ge "$TIMEOUT" ]; then
    echo ""
    echo "❌ Timeout (${TIMEOUT}s). État actuel :"
    docker compose ps
    for s in $SERVICES; do
      cid=$(docker compose ps -q "$s" 2>/dev/null)
      [ -n "$cid" ] && echo "  $s : $(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}' "$cid")"
    done
    exit 1
  fi
  printf '.'
  sleep 3
done
