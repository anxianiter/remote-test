#!/usr/bin/env bash
set -euo pipefail
CLIENT_ID="C526EA1C514F1465D61B3BE94A5BA09D"
KEY="nc:device:cache:${CLIENT_ID}"

docker exec -i ems-redis redis-cli HSET "$KEY" 1945 "db:133:相电压UA1"
docker exec -i ems-redis redis-cli HSET "$KEY" 1946 "db:133:相电压UA2"
docker exec -i ems-redis redis-cli HSET "$KEY" 1947 "db:133:相电压UB1"
docker exec -i ems-redis redis-cli HSET "$KEY" 1948 "db:133:相电压UB2"
echo "HSET done: $KEY"