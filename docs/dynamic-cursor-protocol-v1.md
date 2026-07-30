# Apollo Dynamic Cursor Protocol v1

Artemis implements the Apollo dynamic cursor control extension documented in
the matching Apollo source tree:

`docs/dynamic-cursor-protocol-v1.md`

The client accepts version 1, premultiplied BGRA8 color shapes up to 256 by 256
pixels, reassembles reliable `CURSOR_SHAPE_CHUNK` packets, and renders the
negotiated cursor in a transparent 2D overlay.

The client responds to an offer only in 2D render mode. It does not acknowledge
3D modes, malformed shapes, unsupported formats, or oversized shapes, so Apollo
keeps cursor composition in the video for those cases. `PREPARED` is
acknowledged only after the referenced shape is cached. `ACTIVE` enables the
overlay; `LEGACY` disables it.

Host state remains authoritative. Absolute and relative Android input can
update the overlay immediately, while each subsequent host state reconciles the
predicted position. The overlay shares the decoded surface's scale and
translation so fit, fill, zoom, and pan do not introduce a second coordinate
space.
