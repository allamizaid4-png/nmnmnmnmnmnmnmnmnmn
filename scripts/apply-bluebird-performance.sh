#!/usr/bin/env bash
set -euo pipefail

TARGET="Bluebird/app/src/main/java/io/github/norbertweb/bluebird/ui/components/HazeBlurSetup.kt"
test -f "$TARGET"

python3 - "$TARGET" <<'PY'
from pathlib import Path
import re
import sys

path = Path(sys.argv[1])
source = path.read_text()
pattern = re.compile(r"(?m)^(\s*blurRadius = )128(\.dp,\s*)$")
matches = list(pattern.finditer(source))
if len(matches) != 1:
    raise SystemExit(f"Expected exactly one active Mica blurRadius assignment at 128.dp, found {len(matches)}; refusing unsafe patch.")
updated = pattern.sub(r"\g<1>80\g<2>", source, count=1)
path.write_text(updated)
print("Applied Bluebird performance profile: active Mica blur radius 128dp -> 80dp.")
PY
