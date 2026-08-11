# Apollo Dynamic Cursor Protocol v1

Artemis implements the Apollo dynamic cursor control extension documented in
the matching Apollo source tree:

`docs/dynamic-cursor-protocol-v1.md`

The client accepts version 1 cursor shapes up to 256 by 256 pixels and
reassembles reliable `CURSOR_SHAPE_CHUNK` packets. Format bit 0 carries the
premultiplied BGRA8 pixels used by previous builds. Format bit 1 appends one
packed bit per pixel identifying Windows inverse-mask pixels. For those pixels,
Artemis Fix2 renders a stable black core with a one-source-pixel white outline
inside transparent cursor padding. Ordinary non-transparent cursor pixels
remain unchanged. Capability flag bit 0 advertises local prediction. Flag bit
1 advertises a client-authoritative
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

A touchscreen trackpad does not create an Android hardware pointer that can
carry a custom `PointerIcon`. When Dynamic remote cursor is enabled, natural
and gaming trackpad modes therefore render the Windows cursor shape at the
latest actual host position reported by Apollo. Artemis does not predict a
second local trackpad position: it sends the original relative input and lets
each host state packet place the displayed cursor at Windows' resulting
position. This trades the native pointer's lowest display latency for exact
visual agreement with the host.

The renderer is reevaluated by the in-stream mouse-mode selector. Entering a
trackpad mode immediately adopts the latest cached host position; switching
back to direct touch or a physical-mouse mode immediately restores the normal
predictive or native `PointerIcon` path. If Apollo reports the cursor already
embedded in the video, Artemis suppresses the separate trackpad overlay and
uses the captured host cursor instead.

The predictive overlay stays disabled for the full client-authoritative
physical-pointer session, including brief shape and visibility handoffs. Only
Android's native system pointer renders on the client in those modes.

`CURSOR_STATE` flag bit 0 reports that Windows/DWM already embedded the cursor
in the captured desktop pixels. During those frames Artemis suppresses only
the Android pointer graphic and leaves its absolute input state untouched.
The native Windows-shaped pointer is restored as soon as Apollo reports the
cursor as separate again.

State flag bit 1 reports whether Apollo sampled a dark desktop background under
the Windows cursor. Artemis Fix2 accepts this bit for wire compatibility but
does not use it to change the native pointer graphic, avoiding a contrast-state
race between the locally moving pointer and delayed host video. Apollo uses WGC
to exclude the host cursor before capture while a metadata-only DDA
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
