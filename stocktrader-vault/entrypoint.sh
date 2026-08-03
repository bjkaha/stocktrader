#!/bin/sh
#
# Local "production mode" bootstrap for Vault: real (raft) storage instead of
# dev's in-memory store, plus an automated init/unseal so the container is
# usable without a manual step every time you run `docker compose up`.
#
# IMPORTANT: auto-unsealing like this (writing the unseal key + root token to
# a file the entrypoint reads back on its own) is only reasonable because
# this is a throwaway instance on your own machine. Real production Vault
# should never automate unsealing this way — use a proper auto-unseal
# mechanism (cloud KMS, HSM) or have trusted operators run
# `vault operator unseal` by hand with their own key shares.

CONFIG_PATH=/vault/config/vault.hcl
DATA_DIR=/vault/data
INIT_FILE="$DATA_DIR/init.json"

mkdir -p "$DATA_DIR"

vault server -config="$CONFIG_PATH" &
VAULT_PID=$!

export VAULT_ADDR="http://127.0.0.1:8200"

echo "Waiting for Vault to come up..."
i=0
while [ "$i" -lt 30 ]; do
  vault status >/dev/null 2>&1
  code=$?
  if [ "$code" -eq 0 ] || [ "$code" -eq 2 ]; then
    break
  fi
  i=$((i + 1))
  sleep 1
done

if [ ! -f "$INIT_FILE" ]; then
  echo "First run: initializing Vault..."
  vault operator init -key-shares=1 -key-threshold=1 -format=json > "$INIT_FILE"
  chmod 600 "$INIT_FILE"
fi

sealed=$(vault status -format=json | jq -r '.sealed')
if [ "$sealed" = "true" ]; then
  echo "Unsealing Vault..."
  unseal_key=$(jq -r '.unseal_keys_b64[0]' "$INIT_FILE")
  vault operator unseal "$unseal_key" >/dev/null
fi

root_token=$(jq -r '.root_token' "$INIT_FILE")
export VAULT_TOKEN="$root_token"

# init.json (which also holds the unseal key) stays locked down to this
# container's user. stocktrader-app runs as a different user in a different
# container and only needs the token, so hand it a separate, readable copy.
echo "$root_token" > "$DATA_DIR/root_token"
chmod 644 "$DATA_DIR/root_token"

# Ensure a KV v2 secrets engine is mounted at secret/ — unlike dev mode,
# production Vault doesn't mount one automatically.
if ! vault secrets list -format=json | jq -e 'has("secret/")' >/dev/null 2>&1; then
  echo "Enabling KV v2 secrets engine at secret/..."
  vault secrets enable -path=secret kv-v2 >/dev/null
fi

echo "=================================================================="
echo " Vault is unsealed and ready (local production-mode)."
echo " Root token: $root_token"
echo " (Unseal key + root token also saved at $INIT_FILE in the data volume)"
echo "=================================================================="

wait "$VAULT_PID"
