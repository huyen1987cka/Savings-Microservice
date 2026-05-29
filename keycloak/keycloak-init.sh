#!/bin/sh
set -e

KC_URL="${KC_URL:-http://keycloak:8080}"
REALM="${KC_REALM:-microbank}"
ADMIN_USER="${KC_ADMIN_USER:-admin}"
ADMIN_PASS="${KC_ADMIN_PASS:-admin}"

echo "Waiting for Keycloak..."
until curl -sf "${KC_URL}/realms/${REALM}" >/dev/null 2>&1; do
  sleep 2
done

echo "Fetching admin token..."
ADMIN_TOKEN=$(curl -sf -X POST "${KC_URL}/realms/master/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&client_id=admin-cli&username=${ADMIN_USER}&password=${ADMIN_PASS}" \
  | sed -n 's/.*"access_token":"\([^"]*\)".*/\1/p')

if [ -z "${ADMIN_TOKEN}" ]; then
  echo "Failed to obtain admin token"
  exit 1
fi

USER_ID=$(curl -sf -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  "${KC_URL}/admin/realms/${REALM}/users?username=tester" \
  | sed -n 's/.*"id":"\([^"]*\)".*/\1/p' | head -n 1)

if [ -z "${USER_ID}" ]; then
  echo "User tester not found in realm ${REALM}"
  exit 1
fi

echo "Updating tester profile..."
curl -sf -X PUT -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  -H "Content-Type: application/json" \
  "${KC_URL}/admin/realms/${REALM}/users/${USER_ID}" \
  -d '{"username":"tester","enabled":true,"email":"tester@microbank.local","firstName":"Test","lastName":"User","emailVerified":true}'

CLIENT_ID=$(curl -sf -H "Authorization: Bearer ${ADMIN_TOKEN}" \
  "${KC_URL}/admin/realms/${REALM}/clients?clientId=transaction-service" \
  | sed -n 's/.*"id":"\([^"]*\)".*/\1/p' | head -n 1)

if [ -n "${CLIENT_ID}" ]; then
  echo "Ensuring transaction-service client uses RS256..."
  curl -sf -X PUT -H "Authorization: Bearer ${ADMIN_TOKEN}" \
    -H "Content-Type: application/json" \
    "${KC_URL}/admin/realms/${REALM}/clients/${CLIENT_ID}" \
    -d '{"clientId":"transaction-service","enabled":true,"protocol":"openid-connect","publicClient":false,"secret":"transaction-service-secret","directAccessGrantsEnabled":true,"standardFlowEnabled":true,"attributes":{"access.token.signed.response.alg":"RS256"}}'
fi

echo "Keycloak init completed."
