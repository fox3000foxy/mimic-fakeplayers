#!/usr/bin/env bash
# One-shot setup for the local vanilla test server (1.21.1, offline mode).
# Downloads the Mojang server jar once, writes eula.txt, server.properties
# and ops.json (bot pre-opped by offline UUID). Idempotent: skips download
# if test-server/server.jar already exists.
#
# Usage: ./test-server/setup.sh [BOT_NAME]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BOT_NAME="${1:-${MC_USERNAME:-fakeplayer1}}"
MC_VERSION="1.21.1"
JAR="$ROOT/server.jar"

if [ ! -f "$JAR" ]; then
  echo "Resolving $MC_VERSION server jar..."
  MANIFEST_URL=$(curl -fsSL https://piston-meta.mojang.com/mc/game/version_manifest_v2.json \
    | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>{const m=JSON.parse(s);console.log(m.versions.find(v=>v.id==='$MC_VERSION').url)})")
  SERVER_URL=$(curl -fsSL "$MANIFEST_URL" \
    | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>console.log(JSON.parse(s).downloads.server.url))")
  echo "Downloading $SERVER_URL ..."
  curl -fSL --retry 3 -o "$JAR.tmp" "$SERVER_URL"
  mv "$JAR.tmp" "$JAR"
  echo "Saved $(du -h "$JAR" | cut -f1) to $JAR"
else
  echo "server.jar already present, skipping download."
fi

# Offline UUID = UUIDv3(MD5("OfflinePlayer:<name>")) — what vanilla uses in offline mode.
OFFLINE_UUID=$(node -e "
const crypto = require('crypto');
const h = crypto.createHash('md5').update('OfflinePlayer:$BOT_NAME').digest();
h[6] = (h[6] & 0x0f) | 0x30; h[8] = (h[8] & 0x3f) | 0x80;
const x = h.toString('hex');
console.log(x.slice(0,8)+'-'+x.slice(8,12)+'-'+x.slice(12,16)+'-'+x.slice(16,20)+'-'+x.slice(20));
")
echo "Bot '$BOT_NAME' offline UUID: $OFFLINE_UUID"

cat > "$ROOT/ops.json" <<EOF
[
  {
    "uuid": "$OFFLINE_UUID",
    "name": "$BOT_NAME",
    "level": 4,
    "bypassesPlayerLimit": false
  }
]
EOF

echo "eula=true" > "$ROOT/eula.txt"

cat > "$ROOT/server.properties" <<'EOF'
server-port=25565
online-mode=false
enforce-secure-profile=false
gamemode=survival
difficulty=peaceful
level-type=minecraft\:flat
level-seed=
spawn-protection=0
max-players=5
view-distance=8
simulation-distance=6
white-list=false
allow-flight=false
pvp=false
enable-command-block=false
max-tick-time=60000
motd=mimic-fakeplayers test server
EOF

echo "Setup done. Start with ./test-server/start.sh"
