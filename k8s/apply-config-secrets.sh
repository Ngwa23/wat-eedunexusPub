#!/usr/bin/env bash
# =============================================================================
# WAT-EEduNexus — generate & apply the three Kubernetes Secrets.
#
# WHY A SCRIPT (not committed Secret .yaml files)?
#   A Kubernetes Secret is only base64-encoded, NOT encrypted. Committing one to
#   git leaks the credentials. This script GENERATES strong random secrets and
#   pipes them straight into the cluster — nothing sensitive is written to disk.
#
#   It also keeps the SHARED passwords consistent:
#     app DB_PASSWORD                == postgres POSTGRES_PASSWORD
#     app SPRING_DATA_REDIS_PASSWORD == redis    REDIS_PASSWORD
#
#   The non-secret config lives in the committed ConfigMap files
#   (app-configmap.yml, postgres-configmap.yml, redis-configmap.yml).
#
# USAGE:
#   ./k8s/apply-config-secrets.sh                 # generate fresh secrets
#   NAMESPACE=prod ./k8s/apply-config-secrets.sh  # target a namespace
#   # Reuse existing values (e.g. to match an external DB):
#   DB_PASSWORD=... REDIS_PASSWORD=... JWT_SECRET=... ./k8s/apply-config-secrets.sh
# =============================================================================
set -euo pipefail

NAMESPACE="${NAMESPACE:-wat-eedunexus}"

# ---- Secrets: use provided values, otherwise generate strong random ones -----
DB_PASSWORD="${DB_PASSWORD:-$(openssl rand -base64 24)}"
REDIS_PASSWORD="${REDIS_PASSWORD:-$(openssl rand -base64 24)}"
JWT_SECRET="${JWT_SECRET:-$(openssl rand -base64 48)}"       # long & stable: shared by all replicas
SEED_ADMIN_PASSWORD="${SEED_ADMIN_PASSWORD:-$(openssl rand -base64 18)}"
SEED_SUPERADMIN_PASSWORD="${SEED_SUPERADMIN_PASSWORD:-$(openssl rand -base64 18)}"
SEED_SUPERADMIN2_PASSWORD="${SEED_SUPERADMIN2_PASSWORD:-$(openssl rand -base64 18)}"
SEED_SUPERADMIN3_PASSWORD="${SEED_SUPERADMIN3_PASSWORD:-$(openssl rand -base64 18)}"

echo "==> Namespace: $NAMESPACE"
kubectl create namespace "$NAMESPACE" --dry-run=client -o yaml | kubectl apply -f -

# ---- app Secret --------------------------------------------------------------
echo "==> Applying secret/wat-eedunexus-secrets"
kubectl -n "$NAMESPACE" create secret generic wat-eedunexus-secrets \
  --from-literal=DB_PASSWORD="$DB_PASSWORD" \
  --from-literal=SPRING_DATA_REDIS_PASSWORD="$REDIS_PASSWORD" \
  --from-literal=JWT_SECRET="$JWT_SECRET" \
  --from-literal=SEED_ADMIN_PASSWORD="$SEED_ADMIN_PASSWORD" \
  --from-literal=SEED_SUPERADMIN_PASSWORD="$SEED_SUPERADMIN_PASSWORD" \
  --from-literal=SEED_SUPERADMIN2_PASSWORD="$SEED_SUPERADMIN2_PASSWORD" \
  --from-literal=SEED_SUPERADMIN3_PASSWORD="$SEED_SUPERADMIN3_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply -f -

# ---- postgres Secret (POSTGRES_PASSWORD must match the app's DB_PASSWORD) -----
echo "==> Applying secret/postgres-secret"
kubectl -n "$NAMESPACE" create secret generic postgres-secret \
  --from-literal=POSTGRES_PASSWORD="$DB_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply -f -

# ---- redis Secret (REDIS_PASSWORD must match the app's redis password) --------
echo "==> Applying secret/redis-secret"
kubectl -n "$NAMESPACE" create secret generic redis-secret \
  --from-literal=REDIS_PASSWORD="$REDIS_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply -f -

cat <<EOF

==> Secrets applied to namespace '$NAMESPACE'.

Now apply the config + workloads (ConfigMaps, Services, StatefulSets, Deployment):

  kubectl -n $NAMESPACE apply \\
    -f k8s/postgres-configmap.yml -f k8s/postgres-service.yml -f k8s/postgres-statefulset.yml \\
    -f k8s/redis-configmap.yml    -f k8s/redis-service.yml    -f k8s/redis-statefulset.yml \\
    -f k8s/app-serviceaccount.yml -f k8s/app-configmap.yml \\
    -f k8s/app-deployment.yml     -f k8s/app-service.yml \\
    -f k8s/app-pdb.yml            -f k8s/app-networkpolicy.yml \\
    -f k8s/ingress.yml

(Or simply: kubectl -n $NAMESPACE apply -f k8s/  — but that also tries to apply
 the *-secret.yml TEMPLATES with CHANGE_ME placeholders, overwriting the real
 secrets above. Delete/ignore those template files if you use the whole-dir form.)

------------------------------------------------------------------
  SAVE THESE NOW — not stored anywhere else:
    Admin password           : $SEED_ADMIN_PASSWORD
    Super-admin password     : $SEED_SUPERADMIN_PASSWORD
    Super-admin 2 (HUNTER)   : $SEED_SUPERADMIN2_PASSWORD
    Super-admin 3 (NGWA23)   : $SEED_SUPERADMIN3_PASSWORD
------------------------------------------------------------------
EOF
