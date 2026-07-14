#!/usr/bin/env bash
# Run the unit-test-generation skill and validate the generated tests.
# Usage:
#   ./run-skill.sh customer-service/src/main/java/com/example/app/service/OrderService.java
#
# In Windsurf/Devin, trigger the skill with the prompt pattern:
#   @unit-test-generation <path/to/Service.java>
# In Devin CLI, use the slash-command form:
#   /unit-test-generation <path/to/Service.java>
set -e

DEFAULT_SERVICE_FILE="customer-service/src/main/java/com/bank/loanapproval/customerservice/service/CustomerService.java"
SERVICE_FILE="${1:-$DEFAULT_SERVICE_FILE}"

SCRIPT_DIR=$(cd "$(dirname "$0")" && pwd)
PROJECT_ROOT=$(cd "$SCRIPT_DIR/../../.." && pwd)

# Resolve the service file path (relative to project root or absolute)
if [[ -f "$PROJECT_ROOT/$SERVICE_FILE" ]]; then
    SERVICE_PATH="$PROJECT_ROOT/$SERVICE_FILE"
elif [[ -f "$SERVICE_FILE" ]]; then
    SERVICE_PATH=$(cd "$(dirname "$SERVICE_FILE")" && pwd)/$(basename "$SERVICE_FILE")
else
    echo "Service file not found: $SERVICE_FILE" >&2
    exit 1
fi

PROMPT="@unit-test-generation $SERVICE_FILE"

if command -v devin &> /dev/null; then
    if devin auth status 2>&1 | grep -q "Not logged in"; then
        echo "Devin CLI is not authenticated. Copy this prompt into your Devin/Windsurf chat to trigger the skill:"
        echo "  $PROMPT"
    else
        echo "Triggering skill via Devin CLI..."
        devin -p "$PROMPT"
    fi
else
    echo "Devin CLI not available in this environment. Copy this prompt into your Devin/Windsurf chat to trigger the skill:"
    echo "  $PROMPT"
fi

# Find the Maven module root by looking for pom.xml up from the service file
SERVICE_DIR=$(dirname "$SERVICE_PATH")
MODULE_DIR=""
DIR="$SERVICE_DIR"
while [[ "$DIR" != "/" && -n "$DIR" ]]; do
    if [[ -f "$DIR/pom.xml" ]]; then
        MODULE_DIR="$DIR"
        break
    fi
    PARENT=$(dirname "$DIR")
    if [[ "$PARENT" == "$DIR" ]]; then
        break
    fi
    DIR="$PARENT"
done

if [[ -z "$MODULE_DIR" ]]; then
    echo "Could not find a pom.xml for the service file: $SERVICE_FILE" >&2
    exit 1
fi

TEST_CLASS_NAME=$(basename "$SERVICE_FILE" .java)Test

echo ""
echo "Running generated tests in $MODULE_DIR..."
cd "$MODULE_DIR"
mvn test -Dtest="$TEST_CLASS_NAME"
