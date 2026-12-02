#!/usr/bin/env bash
# Eden Inventory portable core smoke test. Requires Java and kotlinc on PATH.
# Checks the real Kotlin production sources, without Android SDK or external dependencies.
set -euo pipefail
cd "$(dirname "$0")/.."
if ! command -v kotlinc >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
  echo "SKIP: install the Kotlin command-line compiler and Java to run this check." >&2
  exit 2
fi
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
cat > "$work/Smoke.kt" <<'KOTLIN'
import com.edenpractical.inventory.*
fun main() {
    check(QuantityRules.adjust(2, 1) == 3)
    check(QuantityRules.adjust(0, -1) == null)
    check(QuantityRules.adjust(Int.MAX_VALUE, 1) == null)
    check(QuantityRules.isLow(2, 2))
    val meal = PlanAvailability.assess(
        listOf(Requirement("bread", 2), Requirement("cheese", 1)),
        listOf(AvailableStock("bread", 8), AvailableStock("cheese", 3)))
    check(meal.status == AvailabilityState.READY && meal.possibleBuilds == 3)
    check(PlanAvailability.assess(listOf(Requirement("flour", 5)), emptyList()).status == AvailabilityState.UNKNOWN)
    val build = PlanAvailability.assess(listOf(Requirement("screws", 4), Requirement("screws", 4)),
        listOf(AvailableStock("screws", 10)))
    check(build.possibleBuilds == 1)
    println("PASS: portable Kotlin core compiled and seven smoke assertions passed")
}
KOTLIN
kotlinc \
  app/src/main/java/com/edenpractical/inventory/PlanAvailability.kt \
  app/src/main/java/com/edenpractical/inventory/QuantityRules.kt \
  "$work/Smoke.kt" -include-runtime -d "$work/smoke.jar"
java -jar "$work/smoke.jar"
