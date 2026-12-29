#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ASSET="$ROOT/.engines/stockfish-sf19.tar.gz"
mkdir -p "$ROOT/.engines"
cd "$ROOT/.engines"
if [[ -z "${1:-}" ]]; then
  if [[ "$(uname -m)" == "aarch64" ]]; then
    curl -L -o "$ASSET" https://github.com/official-stockfish/Stockfish/releases/download/sf_19/stockfish-linux-arm64-universal.tar.gz
  else
    curl -L -o "$ASSET" https://github.com/official-stockfish/Stockfish/releases/download/sf_19/stockfish-linux-x86-64-universal.tar.gz
  fi
else
  cp "$1" "$ASSET"
fi
tar -xf "$ASSET"
find . -type f -iname 'stockfish*' -exec chmod +x {} \;
echo "Stockfish SF19 installed under $ROOT/.engines"
