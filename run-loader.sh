#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if [ ! -d out ]; then
    ./compile.sh
fi
exec java -cp out dbloader.DbLoaderMain "$@"
