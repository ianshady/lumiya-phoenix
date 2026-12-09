# Lumiya Phoenix

**Lumiya Phoenix 7.8** — a Second Life viewer for Android, forked from Lumiya 3.4.2
and extended with the features below. Package `com.lumiyaviewer.lumiya.phoenix`.

> This repository is the recovered source of Lumiya Phoenix. The original project
> files were lost; the source was recovered from the release APK and repaired
> (see `README-RECOVERY.md` and `rebuild/BUILD-APK.md`). The current build logs in,
> renders the world, and chats — see the Releases page for the latest test build.

## What Phoenix adds over stock Lumiya

Everything in this list was verified by comparing this source against stock
Lumiya 3.4.2 feature by feature. If it isn't listed here, Phoenix behaves like
stock — that includes the full RLV implementation, WebRTC voice, inventory and
outfits, profiles, and search, which are Lumiya's own.

### World rendering

- **Particle systems** — Stock Lumiya has no particle support at all: particle
  data in object updates is ignored. Phoenix parses prim particle-system data,
  simulates it (`SLParticleSim`), and renders it (`ParticleRenderer`, grouped by
  texture and blend mode), with a **Max particle count** cap in the 3D
  performance settings. Scripted effects — smoke, sparkles, fountains, weather —
  actually display.
- **PBR / glTF materials** — Stock receives the new Second Life material data
  but never applies it. Phoenix resolves material assets
  (`GLTFMaterialStore`), models the full glTF 2.0 material (base color,
  metallic-roughness, normal, emissive, alpha mode/cutoff, double-sided, texture
  transforms), and applies per-face material overrides delivered over
  GenericMessage / LargeGenericMessage. PBR surfaces render as PBR.

### Sound

- **In-world sound engine** — In stock, the sound message handlers are empty
  stubs: sounds are decoded and dropped, so the world is silent. Phoenix adds a
  positional sound engine (`SLSoundPlayer` + `SoundManager`): attached sounds
  with distance falloff, gain changes, preloaded sounds, sound triggers, loop
  and cadence handling, plus gesture and IM sounds — classified into
  master / world / ambient / media / interface sound classes.
- **Sound settings page** — A dedicated preferences screen (per-class enable
  toggles and volumes, music and media volume) that stock doesn't have.
- **In-world volume panel** — Quick toggles and sliders for the sound classes
  from inside the 3D view, without opening settings.
- **Media-playback notification channel** for the streaming media service.

### Gestures

- **Gesture playback** — Stock can only send the activate/deactivate wire
  messages; gestures never play. Phoenix parses gesture assets (`SLGesture`)
  and plays them end-to-end (`SLGesturePlayer`): chat triggers, animation,
  sound, and chat steps, with arming from inventory and retry handling.
- **In-world gesture panel** — Lists your armed gestures in the 3D view;
  tap to play.

### Chat and IM

- **In-world chat panel** — A full two-way chat panel embedded in the world
  view: read and send nearby chat without leaving the 3D view. Stock only
  overlays transient chat text in-world; real chat lives on a separate screen.
- **Clickable SLURLs** — `secondlife://` links and SLURL/map links in chat
  messages become tappable links (`SLURLLinkifier`). Stock shows them as
  plain text.
- **Clickable profile links** (build 34) — Web links in profile text
  (about, picks, and First Life) are tappable and open in the browser.
  Stock shows them as plain text.

### Avatar controls

- **Ground sit** — Sit on the ground from the world view, with proper state
  tracking (stock has no ground sit).
- **Run toggle** (build 32) — A persistent Run button in the world view's
  move controls, directly above the Ground Sit button. Stock has no run
  control: its `SetAlwaysRun` message class exists in the code but is never
  sent, so the avatar can only ever walk. The toggle drives the simulator's
  AlwaysRun flag through that message — on, and the avatar runs whenever it
  moves, until toggled off. The on state shows as a filled accent circle.
- **AnimSync** — A world-view button that manually resyncs avatar animations
  and reports how many it repaired, for stuck or desynced animations.
- **Texture refresh** (build 37) — A button directly below AnimSync that
  reloads every texture in the loaded scene — rezzed objects, attachments,
  HUDs, animesh, and avatar baked/BOM textures — discarding the GL texture,
  the decoded copies, and the cached files so each one is genuinely
  re-fetched, like the desktop viewer's texture refresh. It reports how
  many textures it reloaded. (Terrain, sculpt maps, and name-tag/particle
  textures are not covered.)
- **Worn items panel** (build 34) — Long-press your own avatar in the world
  view to open an Inventory panel listing everything you are wearing;
  attachments and wearables can be removed in-world from that panel.
- **Camera position save** (build 35) — In manual camera mode, Save and
  Reset buttons appear beside the camera button (the HUD and camera buttons
  swapped places in the top cluster). Frame a shot, tap Save, and the follow
  camera keeps that position when you leave camera mode — across relogs —
  until Reset restores the default camera.

### Animated mesh and rendering fixes (build 34)

- **Animesh** — Animated mesh objects (animesh) are supported: objects
  flagged as animated are driven by their own skeleton and play their
  animations in-world. Stock has no animesh support at all.
- **Rendering correctness** — A series of fixes aligning the renderer with
  the reference viewer: BOM (baked-on-mesh) skin textures display correctly
  on mesh bodies; joint-position overrides from worn meshes compose
  per-mesh with the greatest-UUID winner (pelvis included) instead of
  being flattened; a vertex-array state guard stops avatars deforming when
  their pose goes live; and mesh rigging interning is restored, so shared
  rigs resolve correctly. (Build 36 note: the transparent-face handling
  described in the build 34 log was revised — see Build 36 below.)

### Build 35

- **Worn animesh, corrected** — Animesh now follows the reference model
  whether rezzed or worn: each animated object is driven by its own
  control-avatar skeleton (build 34's port left worn animesh undrawn), its
  own animations play while worn, and the wearer contributes only the
  attachment point as its anchor.
- **Facing snap fixed** — Avatars briefly snapping to face the wrong way
  during turns and spins baked into some animations: an original Phoenix
  bug in the animation sampler, which blended rotation keys across the
  180° seam without the hemisphere correction the reference viewer applies.
  Seam-crossing animations now turn smoothly; all other animations are
  bit-identical.
- **Sound rules** — Sounds not connected to an avatar are classed as
  ambient, and positioned sounds follow distance: far away not heard,
  nearby heard mildly, close heard fully. Sounds no longer burst at full
  volume before your position is known.
- **What's New page** — An in-app What's New list for the current version.

### Build 36

- **Transparent textures restored to build 32 behaviour** — The
  face-classification and promotion rules added after build 32 made
  transparent textures misbehave (script-driven alpha overlays stuck
  visible, tint and lace layers smearing, footwear states showing through
  themselves). The whole transparent-face path is build 32's again.
  Known price, accepted for this release: a class of rigged attachments
  whose faces carry placeholder alpha under MASK/BLEND materials — which
  builds 34/35 taught to draw — returns to its build 32 state (not drawn).

### Build 6.9

- **Worn animesh placement fixed** — Since worn animesh was moved to its
  own control-avatar skeleton, it rendered correctly posed but rooted at
  the wearer's feet instead of at its attachment point: the composed
  placement was computed but never delivered to the shader, so the draw
  used the wearer's ground frame. The composed model is now applied to
  the program before the draw (the reference viewer writes the
  attachment placement into the control avatar's skeleton root itself,
  so it has no such split to lose). Worn animesh — and every
  control-avatar attachment, at any attachment point — now sits at its
  attachment, posed and animated. Confirmed on device.
- **Frozen attachments and wrong-skeleton sheeting fixed** — Whether an
  object is animated is now recorded when the object is parsed (it was
  re-derived from a pooled cache, which misrouted ordinary worn items
  and froze them); control-avatar skeletons exist from creation (a
  deferred build could previously be lost, leaving attachments frozen
  or drawn on the wearer's skeleton); attachment joint overrides
  reconcile continuously.
- **Texture size control** — A setting in the 3D performance options
  caps texture decoding at 256, 512, or 1024 pixels (default 512), the
  mobile performance lever alongside render scale.
- **Render scale control** — A setting in the 3D performance options
  renders the 3D view at 100%, 85%, 75%, 67%, or 50% of the display
  resolution (default 75%). Name tags and floating text keep their
  presented size at every scale.

### Identity

- Package `com.lumiyaviewer.lumiya.phoenix`, app name "Lumiya Phoenix",
  plus `ACCESS_NETWORK_STATE` and `DUMP` permissions. No new activities or
  screens at the manifest level — the additions above live inside the
  existing world view and settings.

## Summary

| Area | Phoenix | Stock Lumiya 3.4.2 |
|---|---|---|
| Particles | Full simulation + rendering, with a settings cap | Ignored entirely |
| PBR materials | Material assets resolved and applied, per-face overrides | Data received, never applied |
| In-world sound | Positional sound engine with sound classes | Silent (handlers are stubs) |
| Sound settings | Dedicated settings page + in-world volume panel | None |
| Gestures | Full playback engine + in-world panel | Wire messages only, never play |
| Chat | Two-way chat panel inside the 3D view | Separate chat screen only |
| Chat links | SLURLs are tappable | Plain text |
| Sitting | Ground sit | No ground sit |
| Running | Run toggle (AlwaysRun) | No run control |
| Animations | AnimSync manual resync button | No resync |
| Animated mesh | Animesh support | None |

## Building

Open the project in Android Studio (AGP 8.7.3 / Gradle 8.9, compileSdk 34) and
sync. Dependencies are pinned to the exact versions shipped in the original
APK; see `BUILD-REPORT.md` for the recovery decisions and `rebuild/` for the
manual build pipeline used to produce the recovery test builds.

## Releases

Test builds signed with the recovery test key are attached to the Releases
page. They install over earlier recovery builds, not over an original
store build.

**Build 6.9** is the current release: build 37 plus the worn-animesh
placement fix, the frozen-attachment and sheeting fixes, and the
texture-size and render-scale controls described above. (From this
release on, build numbers carry a decimal point.)

**Build 37** is build 36 plus the texture refresh
button described under Avatar controls.

**Build 36** is build 35 with transparent-texture
handling restored to the build 32 behaviour described above.

**Build 35** is build 34 plus the worn-animesh
correction, the facing-snap fix, the sound rules, camera position
save/reset, and the in-app What's New page described above.

**Build 34** is build 32 plus clickable profile
links, the worn items panel, animesh support, and the rendering fixes
described above.

**Build 32** is build 31 plus the Run toggle described under Avatar
controls — no other changes.
