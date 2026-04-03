#!/bin/bash
set -e
SEED=/seed
if ls "$SEED"/*.bson.gz 1>/dev/null 2>&1; then
  mongorestore --gzip --db wellness_hub "$SEED"
elif ls "$SEED"/*.bson 1>/dev/null 2>&1; then
  mongorestore --db wellness_hub "$SEED"
else
  echo "No .bson or .bson.gz in ${SEED}; skip mongorestore."
  exit 0
fi
