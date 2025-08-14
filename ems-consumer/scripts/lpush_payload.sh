#!/usr/bin/env bash
set -euo pipefail
QUEUE="nc:mqtt:data:layer2:db"
JSON_FILE="$(cd "$(dirname "$0")" && pwd)/payload.json"

docker exec -i ems-redis sh -c "cat > /tmp/payload.json" < "$JSON_FILE"
docker exec -i ems-redis redis-cli LPUSH "$QUEUE" "$(docker exec -i ems-redis cat /tmp/payload.json)" >/dev/null
echo "LPUSH done: $QUEUE"