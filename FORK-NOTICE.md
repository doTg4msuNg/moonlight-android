# Unofficial Artemis fork notice

This repository contains a modified version of
[ClassicOldSong/Artemis (moonlight-android)](https://github.com/ClassicOldSong/moonlight-android).

- Upstream base commit: `3397ec7750969466ad8983364ee1a33182bbffa1`
- Upstream branch: `moonlight-noir`
- Modification date: 2026-08-11
- Release version: `20.2.7-dotgamsung-fix2.4`
- Android application ID: `com.limelight.dotgamsung`
- Installed app name: `Artemis`
- Status: unofficial and not affiliated with or endorsed by the upstream
  maintainers

## Modified functionality

This fork adds a user-selectable dynamic remote-cursor option shared with the
companion Apollo fork. It:

- receives remote cursor shape, hotspot, visibility, and position updates;
- can apply the Windows cursor bitmap directly to Android's native system
  pointer when the local-cursor option is enabled, eliminating position
  reconciliation jitter for a physical mouse;
- negotiates client position authority so cursor-shape handoffs never switch
  back to a host-position overlay or a composited video cursor;
- keeps the predictive overlay disabled for the entire native-pointer
  negotiation so Android cannot draw a second client-side cursor during a
  transient shape or visibility handoff;
- defers host-hidden pointer capture while a mouse button is held so releasing
  a desktop drag cannot restore the Android pointer to its pre-drag position;
- suppresses only the Android cursor graphic when Apollo reports that
  Windows/DWM already embedded the host cursor in the captured frame, avoiding
  duplicate drag cursors without disturbing absolute input;
- scales Android's custom pointer bitmap and hotspot by the decoded video's
  source-to-view ratio so it matches the visible Windows cursor size;
- accepts Apollo's negotiated inverse-pixel mask and renders inverse pixels
  as a stable black core with a one-pixel white outline, retaining Android's
  native low-latency pointer position without background-sync flicker;
- switches touchscreen trackpad modes to the latest actual Windows cursor
  position reported by Apollo, rather than predicting a second local position,
  while physical-mouse modes continue using Android's native `PointerIcon`;
- applies that renderer switch immediately when the mouse mode is changed
  during an active stream, including natural and gaming trackpad modes;
- sends the original relative movement produced by touchscreen trackpad modes,
  including accelerated and inertial movement, when no hardware pointer is
  available to carry Android's native `PointerIcon`;
- keeps the Android low-latency pointer visible while Apollo's WGC backend
  excludes the Windows cursor before capture;
- reapplies the Windows cursor graphic after Android pointer-capture release;
- maps the cursor against the rendered video content;
- maintains correct pointer position during pan/zoom and resolution changes;
- automatically hides the remote cursor during relative/raw mouse input used
  by FPS games; and
- leaves the upstream mouse behavior active when the option is disabled.

The predictive overlay remains available as a fallback for direct touch and
devices without custom Android pointer-icon support.

The protocol is documented in
[`docs/dynamic-cursor-protocol-v1.md`](docs/dynamic-cursor-protocol-v1.md).
The native protocol changes in `moonlight-common-c` are published in the
separate submodule repository referenced by `.gitmodules`.

## License and source availability

Artemis, the modified `moonlight-common-c` submodule, and these modifications
are distributed under the GNU General Public License version 3. The complete
license is in [`LICENSE.txt`](LICENSE.txt). Release APKs are accompanied by the
corresponding source in the matching Git tag in this repository and the pinned
submodule commit.

Names, logos, and trademarks remain the property of their respective owners.
