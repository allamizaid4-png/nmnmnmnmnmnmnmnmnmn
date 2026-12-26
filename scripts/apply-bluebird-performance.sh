#!/usr/bin/env bash
set -euo pipefail

TARGET="Bluebird/app/src/main/java/io/github/norbertweb/bluebird/ui/components/HazeBlurSetup.kt"
test -f "$TARGET"

python3 - "$TARGET" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text()
old = "blurRadius = 128.dp"
new = "blurRadius = 80.dp"
count = text.count(old)
if count != 1:
    raise SystemExit(f"Expected exactly one Mica blur radius (128.dp), found {count}; refusing unsafe patch.")
path.write_text(text.replace(old, new, 1))
print("Applied Bluebird performance profile: Mica blur radius 128dp -> 80dp.")
PY
