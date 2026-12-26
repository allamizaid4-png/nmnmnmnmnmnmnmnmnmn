# Bluebird performance profile

The CI build applies a guarded source overlay before compilation:

- Reduce the per-window Mica backdrop blur radius from 128dp to 80dp.
- Keep the original Bluebird source pinned as a submodule; the upstream source is not modified.
- The patch aborts if the upstream line changes or is not unique, rather than silently editing an unexpected version.

This is a GPU-cost experiment intended to improve window dragging and resizing on tablets. It must be measured on the target device before claiming a frame-rate improvement. The original visual treatment remains otherwise unchanged.
