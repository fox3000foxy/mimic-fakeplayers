#!/usr/bin/env bash
# Start the local vanilla test server (runs setup first if needed).
# Usage: ./test-server/start.sh [BOT_NAME]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
"$ROOT/setup.sh" "${1:-${MC_USERNAME:-fakeplayer1}}"

echo "Starting vanilla 1.21.1 on :25565 (Ctrl+C to stop)..."
cd "$ROOT"
exec java -Xms512M -Xmx1G -jar "$ROOT/server.jar" nogui
