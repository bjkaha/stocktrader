#!/bin/sh
#
# Waits for Vault's root token (written by stocktrader-vault's entrypoint to
# the shared vault-data volume) and exports it as VAULT_TOKEN before starting
# the app. Local-dev convenience only, same caveat as
# stocktrader-vault/entrypoint.sh: a real app should authenticate with a
# scoped AppRole/token, never the Vault root token.

TOKEN_FILE=/vault-data/root_token

echo "Waiting for Vault root token..."
i=0
while [ ! -f "$TOKEN_FILE" ] && [ "$i" -lt 30 ]; do
  i=$((i + 1))
  sleep 1
done

if [ -f "$TOKEN_FILE" ]; then
  export VAULT_TOKEN=$(cat "$TOKEN_FILE")
else
  echo "Vault root token never appeared; starting without VAULT_TOKEN."
fi

exec java -jar /app/app.jar
