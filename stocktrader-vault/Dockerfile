# Runs HashiCorp Vault in "production mode" (raft storage, TLS-disabled
# listener, auto init/unseal) for local Docker use. See entrypoint.sh for
# important caveats about the auto-unseal approach.
FROM hashicorp/vault:2.0.3

USER root
RUN apk add --no-cache jq

COPY vault.hcl /vault/config/vault.hcl
COPY entrypoint.sh /usr/local/bin/vault-entrypoint.sh
RUN chmod +x /usr/local/bin/vault-entrypoint.sh

# Seed the raft storage dir so a freshly-created named volume mounted here
# inherits vault:vault ownership instead of root.
RUN mkdir -p /vault/data && chown -R vault:vault /vault/data

USER vault

EXPOSE 8200

ENTRYPOINT ["/usr/local/bin/vault-entrypoint.sh"]
