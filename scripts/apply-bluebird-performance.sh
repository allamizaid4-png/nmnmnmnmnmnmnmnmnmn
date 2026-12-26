#!/usr/bin/env bash
set -euo pipefail

TARGET="Bluebird/app/src/main/java/io/github/norbertweb/bluebird/ui/components/HazeBlurSetup.kt"
test -f "$TARGET"

python3 - "$TARGET" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
source = path.read_text()
old = "blurRadius = 128.dp,"
new = "blurRadius = 80.dp,"
count = source.count(old)
if count != 1:
    raise SystemExit(f"Expected exactly one active Mica blur assignment, found {count}; refusing unsafe patch.")
path.write_text(source.replace(old, new, 1))
print("Applied Bluebird performance profile: Mica blur radius 128dp -> 80dp.")
PY
