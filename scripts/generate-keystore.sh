#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT_DIR="${ROOT}/src/main/resources/keys"
OUT_FILE="${OUT_DIR}/idp-signing.p12"
ALIAS="idp-signing"
PASSWORD="${KEYSTORE_PASSWORD:-changeit}"
DNAME="${CERT_DNAME:-CN=SAML IdP Dev, OU=Reference, O=Example, L=Columbus, ST=OH, C=US}"

mkdir -p "${OUT_DIR}"

keytool -genkeypair \
  -alias "${ALIAS}" \
  -keyalg RSA \
  -keysize 2048 \
  -validity 3650 \
  -storetype PKCS12 \
  -keystore "${OUT_FILE}" \
  -storepass "${PASSWORD}" \
  -keypass "${PASSWORD}" \
  -dname "${DNAME}"

echo "Created ${OUT_FILE}"
echo "Configure saml.idp.keystore in application.yml (password: ${PASSWORD}, alias: ${ALIAS})"
