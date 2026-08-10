# Apollo Dynamic Cursor Protocol v1

Artemis implements the Apollo dynamic cursor control extension documented in
the matching Apollo source tree:

`docs/dynamic-cursor-protocol-v1.md`

The client accepts version 1 cursor shapes up to 256 by 256 pixels and
reassembles reliable `CURSOR_SHAPE_CHUNK` packets. Format bit 0 carries the
premultiplied BGRA8 pixels used by previous builds. Format bit 1 appends one
packed bit per pixel identifying Windows inverse-mask pixels. For those pixels,
Artemis keeps black-on-light and white-on-dark bitmap variants while all
ordinary pixels remain unchanged. Capability flag bit 0 advertises local
prediction. Flag bit 1 advertises a client-authoritative
Android system pointer when `Use local mouse cursor` is enabled.

The client responds to an offer only in 2D render mode. It does not acknowledge
3D modes, malformed shapes, unsupported formats, or oversized shapes, so Apollo
keeps cursor composition in the video for those cases. `PREPARED` is
acknowledged only after the referenced shape is cached. `LEGACY` disables the
separate cursor path.

With capability flag bit 1 negotiated, Android remains authoritative for
pointer position throughout `PREPARED` and `ACTIVE`. Host state updates only
the cursor bitmap, hotspot, and visibility. Apollo keeps cursor-free video
selected across supported shape changes, so a delayed host coordinate can
never replace or reconcile the locally moving pointer.

The predictive overlay stays disabled for the full client-authoritative
session, including brief shape and visibility handoffs. Only Android's native
system pointer renders on the client.

`CURSOR_STATE` flag bit 0 reports that Windows/DWM already embedded the cursor
in the captured desktop pixels. During those frames Artemis suppresses only
the Android pointer graphic and leaves its absolute input state untouched.
The native Windows-shaped pointer is restored as soon as Apollo reports the
cursor as separate again.

State flag bit 1 reports whether Apollo sampled a dark desktop background under
the Windows cursor. Artemis uses it only for inverse-mask pixels, selecting the
white variant on dark content and the black variant on light content. Apollo
uses WGC to exclude the host cursor before capture while a metadata-only DDA
stream continues sending cursor shapes. If WGC is unavailable, bit 0 remains
the safe compatibility fallback and Artemis temporarily suppresses its local
graphic.

Transient host-hidden states do not enter Android pointer capture while a
mouse button is held. A short grace interval after button release lets an
ordinary desktop drag restore visibility without Android moving the pointer
back to its pre-capture location. Persistent hidden state still enters relative
pointer capture for FPS games.

Without client position-authority capability bit 1, `ACTIVE` enables the
predictive overlay used by V1. That
fallback shares the decoded surface's scale and translation so fit, fill,
zoom, and pan do not introduce a second coordinate space.
