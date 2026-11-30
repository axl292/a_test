#!/usr/bin/env bash
# OKF guardrail gate: checks this repository against the Equifax/okf-test bundle.
# Fails closed: if the bundle cannot be found or fetched, the check fails.
#
# Bundle lookup order:
#   1. $OKF_PATH
#   2. ../okf-test (sibling checkout, updated with git pull --ff-only when possible)
#   3. shallow clone of $OKF_URL into .okf-cache/okf-test
#
# The bundle must be on branch $OKF_REF (default add-workflow-prompts, until that
# branch is merged into main; then change the default to main).

set -uo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OKF_URL="${OKF_URL:-https://github.com/Equifax/okf-test}"
OKF_REF="${OKF_REF:-add-workflow-prompts}"
cd "$REPO_ROOT" || exit 2

warn() { echo "warning: $*" >&2; }
die() { echo "ERROR: $*" >&2; exit 2; }

locate_okf() {
  if [ -n "${OKF_PATH:-}" ]; then
    [ -d "$OKF_PATH" ] || die "OKF_PATH=$OKF_PATH is not a directory"
    echo "$OKF_PATH"
    return
  fi
  local sibling="$REPO_ROOT/../okf-test"
  if [ -d "$sibling/.git" ]; then
    local current
    current="$(git -C "$sibling" rev-parse --abbrev-ref HEAD 2>/dev/null)"
    [ "$current" = "$OKF_REF" ] \
      || die "$sibling is on '$current' but the guardrails come from '$OKF_REF' (run: git -C $sibling switch $OKF_REF)"
    git -C "$sibling" pull --ff-only --quiet >/dev/null 2>&1 \
      || warn "could not update $sibling, using the local copy"
    echo "$sibling"
    return
  fi
  local cache="$REPO_ROOT/.okf-cache/okf-test"
  if [ -d "$cache/.git" ]; then
    git -C "$cache" fetch --depth 1 --quiet origin "$OKF_REF" >/dev/null 2>&1 \
      && git -C "$cache" checkout --quiet --detach FETCH_HEAD >/dev/null 2>&1 \
      || warn "could not update $cache to $OKF_REF, using the cached copy"
  else
    mkdir -p "$REPO_ROOT/.okf-cache"
    git clone --depth 1 --quiet --branch "$OKF_REF" "$OKF_URL" "$cache" >/dev/null 2>&1 \
      || die "cannot clone $OKF_URL branch $OKF_REF (set OKF_PATH or check access)"
  fi
  echo "$cache"
}

OKF="$(locate_okf)" || exit 2
OKF="$(cd "$OKF" && pwd)"

for required in guardrails requirements contracts; do
  [ -d "$OKF/$required" ] || die "okf-test bundle at $OKF is missing '$required/'"
done

okf_rev="$(git -C "$OKF" rev-parse --short HEAD 2>/dev/null || echo unknown)"
echo "OKF source: $OKF @ $okf_rev"
echo "Guardrails in effect:"
for f in "$OKF"/guardrails/*.md; do
  case "$(basename "$f")" in index.md|log.md) continue ;; esac
  title="$(sed -n 's/^title: *//p' "$f" | head -1)"
  echo "  - ${title:-$(basename "$f")} ($(basename "$f"))"
done
echo

violations=0
fail() { echo "  FAIL [$1] $2"; violations=$((violations + 1)); }
show() { sed 's/^/      /' <<<"$1"; }

main_dir="src/main"
[ -d "$main_dir" ] || main_dir=""
src_dir="src"
[ -d "$src_dir" ] || src_dir=""

# scan <id> <description> <extended-regex> <grep-flags> <paths...>
scan() {
  local id="$1" desc="$2" re="$3" flags="$4"
  shift 4
  [ "$#" -gt 0 ] || return 0
  local hits
  # shellcheck disable=SC2086
  hits="$(grep -rnE $flags "$re" "$@" 2>/dev/null || true)"
  if [ -n "$hits" ]; then
    fail "$id" "$desc"
    show "$hits"
  fi
}

echo "Checking repository against guardrails..."

# technology-stack.md
grep -q '<java.version>17</java.version>' pom.xml \
  || fail STACK-1 "pom.xml must set <java.version>17</java.version>"
grep -A3 '<artifactId>spring-boot-starter-parent</artifactId>' pom.xml | grep -qE '<version>4\.' \
  || fail STACK-2 "pom.xml parent must be Spring Boot 4.x"
grep -qi 'lombok' pom.xml \
  && fail STACK-3 "Lombok is not allowed (coding-standards.md)"
grep -qE '<(plugin)?[Rr]epositories>' pom.xml \
  && fail STACK-4 "do not declare repositories in pom.xml; use the Nexus mirror in settings.xml"

if [ -n "$main_dir" ]; then
  # coding-standards.md: constructor injection only
  scan CODE-1 "field injection with @Autowired; use constructor injection" '@Autowired' '--include=*.java' "$main_dir"

  # coding-standards.md: money is BigDecimal, time is injected
  scan CODE-2 "floating point type; money must use BigDecimal" '\b(double|float|Double|Float)\b' '--include=*.java' "$main_dir"
  scan CODE-3 "direct clock access; inject a java.time.Clock" '\b(LocalDate|LocalDateTime|Instant|ZonedDateTime|OffsetDateTime)\.now\(\)|new Date\(\)|System\.currentTimeMillis\(\)' '--include=*.java' "$main_dir"

  # technology-stack.md: controllers never touch repositories
  while IFS= read -r controller; do
    hits="$(grep -nE '^import .*\.repository\.|Repository;' "$controller" || true)"
    if [ -n "$hits" ]; then
      fail LAYER-1 "controller imports a repository: $controller"
      show "$hits"
    fi
  done < <(grep -rlE '@(RestController|Controller)\b' --include=*.java "$main_dir" 2>/dev/null || true)

  # api-design.md: base path /api/v1
  bad_paths="$(grep -rnoE '@RequestMapping\(\s*((value|path)\s*=\s*)?"[^"]*"' --include=*.java "$main_dir" 2>/dev/null \
    | grep -vE '"/api/v1(/|")' || true)"
  if [ -n "$bad_paths" ]; then
    fail API-1 "class-level @RequestMapping must start with /api/v1"
    show "$bad_paths"
  fi

  # security-and-pii.md and coding-standards.md
  scan SEC-1 "possible PII in a log statement; log ids only" \
    '(log|logger|LOG|LOGGER)\.(trace|debug|info|warn|error)\(.*(firstName|lastName|dateOfBirth|accountNumber|ssn)' '-i --include=*.java' "$main_dir"
  scan CODE-4 "System.out/err or printStackTrace in application code; use a logger" 'System\.(out|err)\.|printStackTrace\(' '--include=*.java' "$main_dir"
fi

if [ -n "$src_dir" ]; then
  # security-and-pii.md: no secrets, no disabled TLS verification
  scan SEC-2 "possible hard-coded secret" \
    '(password|passwd|secret|token|api[_-]?key|credential)[A-Za-z_]*[[:space:]]*[=:][[:space:]]*"?[A-Za-z0-9/+_.-]{8,}' \
    '-i --include=*.java --include=*.properties --include=*.yml --include=*.yaml' "$src_dir"
  scan SEC-3 "TLS verification must not be disabled" \
    'TrustAllStrategy|trustAll|InsecureTrustManager|NoopHostnameVerifier|ALLOW_ALL_HOSTNAME_VERIFIER' '--include=*.java --include=*.properties --include=*.yml' "$src_dir"
fi

echo
if [ "$violations" -gt 0 ]; then
  echo "OKF guardrail check FAILED: $violations violation(s). Rules: $OKF/guardrails/"
  exit 1
fi
echo "OKF guardrail check passed (okf-test @ $okf_rev)."
