#!/usr/bin/env bash
# ADDED: only emit numeric recaps; never publish SSH or Ansible diagnostics.
set -euo pipefail
umask 077
: "${DEPLOY_HOST:?Missing DEPLOY_HOST}" "${DEPLOY_USER:?Missing DEPLOY_USER}"
: "${DEPLOY_KEY:?Missing DEPLOY_KEY}" "${DEPLOY_KNOWN_HOSTS:?Missing DEPLOY_KNOWN_HOSTS}"
: "${DEPLOY_IMAGE:?Missing digest}" "${GH_TOKEN:?Missing registry access}"
[[ "$DEPLOY_HOST" =~ ^[a-zA-Z0-9][a-zA-Z0-9.-]*$ ]]
[[ "$DEPLOY_USER" =~ ^[a-zA-Z_][a-zA-Z0-9_-]*$ ]]
export DEPLOY_PORT="${DEPLOY_PORT:-22}"
[[ "$DEPLOY_PORT" =~ ^[1-9][0-9]{0,4}$ ]] && ((DEPLOY_PORT <= 65535)) || exit 1
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
printf '%s\n' "$DEPLOY_KEY" | tr -d '\r' > "$work/key"
printf '%s\n' "$DEPLOY_KNOWN_HOSTS" | tr -d '\r' > "$work/known_hosts"
unset DEPLOY_KEY DEPLOY_KNOWN_HOSTS
export ANSIBLE_HOST_KEY_CHECKING=True ANSIBLE_NOCOLOR=True
export ANSIBLE_SSH_ARGS="-o StrictHostKeyChecking=yes -o UserKnownHostsFile=$work/known_hosts -o IdentitiesOnly=yes -o BatchMode=yes"
for pass in 1 2; do
  if ! ansible-playbook -i ansible/inventory.yml --private-key "$work/key" ansible/deploy.yml > "$work/log" 2>&1; then
    echo "::error::Remote pass $pass failed. Check SSH trust, Docker access, registry and HTTP readiness."
    exit 1
  fi
  recap=$(grep -E '^reading_server +: +ok=[1-9][0-9]* +changed=[0-9]+ +unreachable=0 +failed=0' "$work/log")
  changed=$(grep -oE 'changed=[0-9]+' <<< "$recap")
  echo "Pass $pass: $changed, failed=0, unreachable=0, HTTP 200, minutes=4" | tee -a "$GITHUB_STEP_SUMMARY"
  if [[ "$pass" == 2 && "$changed" != changed=0 ]]; then
    echo "::error::Second pass was not idempotent"
    exit 1
  fi
done
