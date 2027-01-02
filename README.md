# Lumiya Phoenix

**Lumiya Phoenix 9.206** — a Second Life viewer for Android, forked from Lumiya 3.4.2
and extended with the features below. Package `com.lumiyaviewer.lumiya.phoenix`.

> This repository is the recovered source of Lumiya Phoenix. The original project
> files were lost; the source was recovered from the release APK and repaired
> (see `README-RECOVERY.md` and `rebuild/BUILD-APK.md`). **Build 9.206** is the
> current release — see the
> [Releases page](https://github.com/ianshady/lumiya-phoenix/releases) to download it.

This software is not provided or supported by Linden Lab, the makers of
Second Life. Lumiya Phoenix is a third-party viewer; support is provided by
the developer through this repository's
[issue tracker](https://github.com/ianshady/lumiya-phoenix/issues), not by
Linden Lab. See the [privacy policy](PRIVACY.md) for what data the app
handles.

## What Phoenix adds over stock Lumiya

This list covers what Phoenix adds or substantially reworks compared with
stock Lumiya 3.4.2. Where a feature's device verdict is still pending, that
is said plainly; everything else here is either device-checked or simply
described without a confirmation claim. Unlisted areas — outfits and
the core inventory model among them — behave like stock. RLV locking
and the RLV toggle follow Firestorm semantics: `@detach=n` locks only
the item that sent it (9.199, device-confirmed),
`@detach:<point>=n` locks that attachment point, `@remattach=n`
locks removing every attachment including the sender and
`@addattach=n` locks adding attachments (9.200; a named point locks
just that point, `=y` releases), and Settings → RLV options →
**RLV enabled** acts immediately — switching it off clears every RLV
lock without a relog, and switching it back on re-enables RLV
without resurrecting old locks.
Build 9.201 closes the inventory side of those locks: RLV-locked
items can no longer be removed from the inventory panels (including
multi-select and outfit replace, which keep locked items worn), the
Detach / Take off buttons are hidden for locked attachment points
in the 3D worn panel, an Aegis-style lock of all attachments and
clothing is respected everywhere, and RLV command coverage is
expanded toward Firestorm (movement, chat/IM/emote, touch, edit/rez,
buy/pay/share, group, minimap, names and hover-text restrictions,
plus more status replies). Built and rig-verified; device verdict
pending.
Build 9.202 continues that RLV coverage: `#RLV` shared-folder locks
and force-wear/remove, camera restrictions and clamps, sphere and
overlay tints, hiding self/location/nearby names, environment
locking, `/whisper` and `/shout` with their RLV gates, and
script-set distance modifiers. Some effects are approximated where
Phoenix has no matching surface (camera silhouette and texture
override are recorded but not drawn, sphere blur-style modes render
as a blend, and the overlay is tint/alpha only). Built and
rig-verified; device verdict pending.
Build 9.203 fixes media painting onto the wrong surfaces. Media
substitution previously matched by texture ID alone, so when a real
media screen used the common blank texture, unrelated worn items
and material maps sharing that texture could be painted like a
media page — hands, an attachment and eye makeup turning black
when media was switched on. Media now binds only to the intended
face: an object-media face substitutes only where that face carries
the media record for the texture (including a genuinely worn media
screen), parcel media substitutes only on a non-worn diffuse face
showing the parcel media texture, and unrelated diffuse faces and
normal/specular/emissive/PBR material maps never substitute.
Device-confirmed fixed.
Build 9.206 fixes HUDs going blank in a heavy crowd. The crowd
texture-memory bound (9.205) pauses texture decoding at the
Texture memory limit instead of letting decoded textures pile up
until the app collapses, but that pause also starved the on-screen
HUD, leaving it flat tint with no textures. HUD and selected-object
textures now get a small capped lane through the pause (at most
two decoding at a time) so the HUD finishes loading while world
and far textures stay paused, and HUD hover text shows again.
Both device-confirmed fixed. Nothing new to turn on; the bound is
the existing Texture memory limit (Settings → Graphics and
performance → Textures). This build also carries the 9.204 fix
for simulator-started teleports — accepting an Experience could
leave you looking at sky only because the teleport was discarded
as stale — and the 9.205 crowd texture-memory bound itself.
Those two are built and rig-verified; their device verdicts are
still pending, and far textures may rez more slowly in a heavy
crowd while the bound is engaged.

### World rendering

- **Particle systems** — Stock Lumiya has no particle support at all: particle
  data in object updates is ignored. Phoenix parses prim particle-system data,
  simulates it (`SLParticleSim`), and renders it (`ParticleRenderer`, grouped by
  texture and blend mode), with a **Max particle count** cap in the Graphics and
  performance settings. Scripted effects — smoke, sparkles, fountains, weather —
  actually display.
- **PBR / glTF materials** — Stock receives the new Second Life material data
  but never applies it. Phoenix resolves material assets
  (`GLTFMaterialStore`), models the full glTF 2.0 material (base color,
  metallic-roughness, normal, emissive, alpha mode/cutoff, double-sided, texture
  transforms), and applies per-face material overrides delivered over
  GenericMessage / LargeGenericMessage. PBR surfaces render as PBR, on
  placed objects, worn linksets, true animesh and HUD prims alike — they
  share one application path. 9.103 hardens that path: extra-params
  parsing can no longer lose material IDs to one bad block, a default-face
  PBR ID inherits across mesh submeshes, all 45 faces are covered, an
  unresolved PBR material shades with default PBR instead of classic, and
  the Materials toggle applies live. Materials are controlled by their own
  toggle, separate from Advanced rendering, and default **off**. The
  kitchen-cabinet case that prompted the hardening (PBR IDs absent in held
  params) was fixed by the 9.115 blend-pool parity — developer verdict:
  cabinets fixed.
- **Texture size tiers and render scale** — Graphics and performance settings for texture
  size (256 / 512 / 1024, default 512) and render scale (100% / 85% / 75% /
  67% / 50%, default 75%), so the world view can be tuned to the phone.
- **Windlight / EEP environments** — A Windlight entry in the main menu
  opens region environment (EEP, the default), shared day cycle, fixed
  times (Sunrise…Night), and 64 bundled Firestorm sky presets, in a compact
  menu that stays open while you try presets. Parcel environment overrides
  blend in and out as you cross parcel lines, altitude tracks are honoured
  as you fly up, and the sky follows the EEP day clock, with sun/moon discs
  and custom sun/moon/cloud/bloom textures where the environment provides
  them (basic rendering draws procedural discs). Environment editing can
  apply the current look to your parcel or region, reset it, and edit day
  length/offset and altitude thresholds. Presets are device-checked
  ("Windlight works great"); the parcel/altitude/editing layer is built and
  rig-verified with its device verdict pending. A full sky/water/day-cycle
  keyframe editor and an inventory settings picker are not yet built.
- **Emissive markings, fullbright, and glow** — Legacy emissive-alpha faces
  (for example the markings on some mesh bodies) render with the skin
  instead of making the body invisible, and stay bright in shadow by mixing
  toward unlit diffuse as in Firestorm. Settings → Graphics and performance → Quality → Visual effects adds a
  **Fullbright** toggle (device-confirmed: "Fulbright works") and a
  **Glow strength** selector (Off/Low/Default/High) driving an in-surface
  emissive boost plus a halo bloom pass on the Advanced/GL20+ tiers
  (basic rendering keeps the in-surface term only). The emissive-alpha
  fix is device-confirmed on the Advanced tier; the remaining tiers and
  the glow halo are built and rig-verified, verdict pending.
- **Attachment-point skinning** — Rigged meshes weighted to attachment
  points (ears, brows, muzzle) at authored positions now render at those
  positions instead of displaced (device-confirmed: "Holly is fixed").
  Rigid attachments at those points still use the standard offsets.
- **Avatar physics** — Settings → Graphics and performance → Avatars adds an **Avatar physics** toggle
  (default on) and a **Physics strength** selector (Off/Low/Default/High),
  live without relog. Six Firestorm motions drive the pec/belly/butt
  collision volumes, so rigged mesh weighted to them lags and settles;
  the system body and rigid pec attachments do not move. A worn physics
  wearable governs where set, otherwise a synthesized default amount
  applies. Built and rig-verified; device verdict pending.
- **Texture compression** — Alpha textures are ETC2-compressed on the
  Advanced path (a quarter of the GPU memory of uncompressed RGBA8), with
  an error-bound gate so sharp detail such as HUD art falls back to
  uncompressed. Settings → Graphics and performance → Scene → Textures adds an ETC2
  (default) / ASTC selector where the device supports ASTC, with
  ETC2/uncompressed fallback. ASTC is restricted to alpha-opaque textures
  (its alpha coupling eroded makeup/lace transparency); non-opaque alpha
  takes ETC2 under a tightened alpha error gate. ETC2 is device-checked;
  the ASTC selector and the transparency changes are built and
  rig-verified, verdict pending.
- **Performance controls** — A frame-rate cap setting (30/60/display),
  dynamic distance detail (LOD) with a switch restoring the exact
  non-LOD path, per-object frustum and angular-size culling, merged
  face-run submission, and an optional draggable FPS counter (off by
  default, position remembered). **Wide draw batching** (Settings → Graphics and
  performance → Scene → Scene detail, default on) widens draw-call batching
  and instancing: faces with identical materials batch into one draw,
  a disagreeing face group falls back on its own without unbatching
  the rest of the prim, material and glowing prims can instance, and
  large geometry over 65,536 vertices batches with 32-bit indices.
  Turning it off restores the previous submission exactly.
  **Fast draw** options (Settings → Graphics and performance →
  Performance → Performance optimisations, live)
  cut repeated CPU staging the GPU never reads: **Fast avatar
  draw**, **Fast glow and avatar draw**, and
  **Fast avatar and impostor draw** (all default on) skip identical
  per-face and per-avatar state repeats in the avatar, glow and
  impostor-capture passes. **Fast opaque draw** sits in the same
  list but defaults **off**: on device it settled at lower frame
  rates than off in the same scene, with no proven gain. **Grouped rigged draw** (default on)
  submits same-state faces of a rigged prim as one draw, in the
  main avatar pass and in impostor captures alike, so producing a
  snapshot costs less with the same cadence and quality.
  **Change-gated impostor capture** (default on) skips a due
  snapshot recapture only when pose, camera, extents and
  appearance are provably unchanged; animating avatars are never
  skipped. **Face verdict cache** sits in the same Fast draw list
  but defaults **off**: on device its per-face lookup cost more
  frame rate than the classification it saved. Turning any of
  them off restores the previous submission for that pass exactly. **Shadow culling**
  (Settings → Graphics and performance → Scene → Lighting and
  shadows, default on) batches shadow casters like the main pass,
  skips casters too small for the shadow map to resolve beyond a
  near exemption, and submits solid casters depth-only; masked
  faces keep exact staging so alpha-cut shadows stay shaped.
  It only matters while shadows are on.
- **Vulkan presenter, frame generation x2, and Adaptive graphics**
  (Settings → Graphics and performance → Performance; presenter and generation sit in
  an Experimental section, all default **off**)
  — On capable Vulkan 1.3 / arm64 devices the finished GLES frame can be
  presented through Vulkan, with optional x2 frame generation:
  Frame generation: [ZeroFG](https://github.com/ZeroFGLabs/ZeroFG)
  (Apache-2.0), vendored unmodified with its NOTICE/LICENSE in
  `app/src/main/cpp/zerofg/`. Generation shows real→presented FPS while
  generating, is display-paced so surplus real frames are not rendered
  then dropped, runs at reduced internal resolution with a payoff guard
  (the heat detector was turned off in 9.91 at the developer's
  direction), and fails open to the normal renderer. Adaptive graphics
  steps render scale, draw distance (clamped 10–512 m), texture cap,
  effects, dynamic lighting/shadows, and visible avatars (16 down to a
  minimum of 3, your own avatar counting toward the limit) graded by
  current FPS; it does not control the LOD setting. Settings it controls
  are greyed while it is on. Its highest levels step harder —
  lower render scale and draw distance, and a lower texture floor
  — so it still makes a visible difference when most settings are
  already near their floors; it still does not control LOD.
  Built and rig-verified;
  device verdicts on smoothness, shimmer, heat, and Adaptive feel are
  pending (see Known issues). Incapable devices keep the current renderer.
- **Dynamic lighting and shadows** — Settings → Graphics and performance →
  Scene → Lighting and shadows: Dynamic lighting (nearest up to 6 point
  lights, Advanced/GL20+ only) and Shadows (sun-only, one cascade to
  about 56 m), both default **off** and both stepped down or off by
  Adaptive at higher levels. Built and rig-verified; device verdict
  pending.
- **Avatar impostors with distance rules** — Avatars past the Avatar draw
  limit (default 12; Adaptive grades it 3–16, your own avatar counts)
  draw as clothed snapshot billboards at any distance, so nobody is
  simplified into nakedness. Their settings have their own page:
  **Settings → Graphics and performance → Avatars → Avatar impostors**.
  There you can switch impostors on or off, and choose how snapshot
  quality follows distance:
  - **Use distance rules** (default on) — snapshot resolution and
    animation refresh follow the rules below, stepping gradually
    between them. Changes apply live, no relog needed.
  - **Rule 1 – Close** (default 20 m, 256 px) — at or inside the close
    distance, impostors use the close resolution and refresh every few
    frames, so close animations stay smooth instead of being throttled
    like far avatars.
  - **Rule 2 – Middle (optional)** (default off; 40 m, 128 px) — turn on
    **Add middle rule** for a middle step between close and far; off,
    quality steps directly from close to far.
  - **Rule 3 – Far** (default 80 m, 64 px) — at or beyond the far
    distance, impostors use the far resolution and a slower refresh,
    saving frame rate, memory and heat in crowds.
  - Distances are selectable from 1–512 m (kept in close ≤ middle ≤ far
    order automatically) and resolutions are exactly 32, 64, 128, 256
    or 512 px. Higher close resolution is sharper but uses more memory;
    lower far resolution is cheaper in a crowd. A good starting point is
    the defaults; raise close resolution to 512 px if close impostors
    look soft and your phone stays cool, or lower far resolution to
    32 px in very busy areas.
  - **Fixed resolution** (default 128 px) — used at every distance when
    distance rules are off; animation refresh still grades by distance.
  - **Distant avatar animation throttle** (default on) — distant and far
    impostor avatars animate at a lower rate to save frame rate; close
    impostors always refresh fast.
  Impostors are whole against the sky and always clothed. Developer
  verdict on the current impostor behaviour: working fine, no
  glitching at all.
- **Far object proxy** (Settings → Graphics and performance → Scene →
  Far object proxy, default **off**) — One user rule: a distance
  (default 64 m, selectable 20–512 m). Beyond that distance, eligible
  opaque classic prims draw their real geometry merged into a single
  submission instead of one draw per face, saving draw calls while
  keeping exact depth, rotation and silhouette. Picked, worn, animated,
  media, glowing and alpha prims always draw in full. Multi-texture
  prims look simplified at distance (first-face texture); changes
  apply live.
- **Multi-section HUDs** — HUDs with several sections (for example
  body HUDs with Alpha / Layers / Skin-Base / Hands-Feet / Misc
  tabs) now show only the section the script has open, at full
  size, instead of every section stacked on screen; the compact
  logo button opens to its first page as authored, and invisible
  touch-overlay prims over button graphics receive taps, so
  section buttons work. If section selection cannot be trusted
  for a HUD, it fails open to showing its visible prims rather
  than showing nothing on screen. Hover text updates live,
  including clearing, shows on worn attachments as well as
  placed objects, displays the full string (long and multi-line
  text shrinks to fit instead of clipping), and renders unicode
  symbols such as ♥ correctly instead of junk characters.
  Saving notecards and scripts (in inventory or inside
  an object) completes through the editor instead of hanging,
  and editing an object's contents and saving items in it no
  longer crashes.
  Screenshots no longer carry a watermark or website stamp.
  Avatar animation blending no longer leaves a slight lean after
  sustained rotation.
- **Full-screen world view** — The 3D view and in-world media use the full
  screen in both portrait and landscape, with no letterbox bands. The top bar
  is compact (75% height) across the whole app, and the system navigation bar is hidden in the 3D
  view so it no longer covers the movement buttons (an edge swipe reveals it
  transiently).
- **Sculpted prims** — Sculpt maps are sampled at float precision (matching the
  reference viewer) instead of collapsing to an edge, and sculpties render in
  their proper shape as a single shell.
- **Basic rendering fallback** — With Advanced rendering off (or unavailable),
  basic sessions now create a true OpenGL ES 1.x context on an ES 1.x-renderable
  EGL config, instead of running the fixed-function basic path inside an ES 3.0
  context where it drew nothing but the clear colour. A crash when toggling
  Advanced off is also fixed. Basic sessions also draw a sky dome (gradient,
  haze, and clouds) and particle systems instead of a plain blue sky. This
  addresses [issue #4](https://github.com/ianshady/lumiya-phoenix/issues/4);
  on the Galaxy A54 class of hardware that reported it, sculpties, control
  positioning, the world, the sky, and particles are confirmed working —
  if you are on such a device, please test and report on the issue.

### Appearance

- **Settings, tidied** — Settings are grouped into clear sub-menus:
  Login and connection, Appearance, Chat and messages, Sound and
  media, Notifications, Privacy, Graphics and performance, RLV
  options, and Storage and cache. Graphics and performance is
  categorised into Quality, Performance, Avatars, Scene, 3D view
  display and Controls, with sub-pages for Visual effects,
  Adaptive/thermal/frame rate, Performance optimisations,
  Experimental, Lighting and shadows, Scene detail, Textures,
  Avatar impostors and Far object proxy. Duplicate entries were
  removed; every existing setting keeps its stored value and
  default, so nothing resets.

- **Seven selectable themes** (Settings → Appearance) — Graphite Grey,
  Midnight, Legacy Blue soft, Warm Dark, Deep Teal, Soft Light, and Soft
  Pink. All are low-glare with no pure white/black; the dark themes are
  greys, not the old different blues. Gradient top bars and primary
  buttons, rounded cards/buttons/fields/dialogs, and themed drawer,
  run/talk toggles, and floating buttons throughout.
- **Chat font size** — Small/Default/Large/XL in Settings → Chat and messages, applied
  to chat bubbles, timestamps, dialogs, input, panel tabs, and the
  in-world overlay.
- **GUI fade-out delay** — Settings → Appearance, from 5 seconds up to
  10 minutes.

### Voice

Voice was **non-functional in the recovered Phoenix** — the voice login wiring
was dead, so no channel was ever joined. It has been rebuilt end-to-end on
Second Life's modern WebRTC voice stack:

- **Parcel and estate voice channels** join automatically, with hearing and
  transmitting working in-world.
- **Talk button** — A latched Talk button in the 3D view, beside the chat
  button and shown only while voice is on.
- **IM voice calls** — One-to-one voice calls from an IM now ring the
  other person and connect on a shared channel, Firestorm-style.
  Incoming calls arrive as an Answer/Reject card in the caller's IM;
  answering joins the call, rejecting (or ending while it rings)
  declines it. Group voice joins use the same corrected channel
  setup.
- **Voice indicator** — A dot above the head of avatars in your voice channel,
  with speaking waves that grow with volume (grey quiet, green loud, red at
  overdrive). The indicator has not yet been tested with other participants in
  the channel; reports welcome.

### Web media

Stock Lumiya has no in-world web media: the media data in object updates is
parsed and dropped. Phoenix implements it:

- **Media surfaces** — Media faces and parcel media render on their in-world
  surfaces, including video playback, with a controls overlay
  (pause/back/forward/home and more). Media plays on the surface it is on.
  Since 9.203 it plays only on that intended surface: substitution is
  bound to the specific object-media face, or to a non-worn diffuse
  face for parcel media, never to unrelated worn items or material
  maps that merely share the screen's texture (device-confirmed
  fixed — hands, attachments and makeup no longer turn black like a
  media page when media is switched on).
- **Floating tools panel** — The media controls float over the world view, can
  be dragged out of the way and minimized, and are laid out in a 2×4 button
  grid with Done below.
- **Floating keyboard** — Type into a live media page (search boxes, forms)
  with an on-screen keyboard built for the media surface.
- **Media toggle** — Web media can be switched off in both the in-world sound
  panel and the sound settings (default on). Signing out or closing the app
  stops all media.

### Sound

- **In-world sound engine** — In stock, the sound message handlers are empty
  stubs: sounds are decoded and dropped, so the world is silent. Phoenix adds a
  positional sound engine (`SLSoundPlayer` + `SoundManager`): attached sounds
  with distance falloff, gain changes, preloaded sounds, sound triggers, loop
  and cadence handling, plus gesture and IM sounds — classified into
  master / world / ambient / media / interface sound classes. Small sounds not
  connected to an avatar are treated as ambient, and ambient and world sounds
  fade with distance.
- **Sound settings page** — A dedicated preferences screen (per-class enable
  toggles and volumes, music and media volume, and the media toggle) that
  stock doesn't have.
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
  The chat shrinks above the on-screen keyboard instead of being covered by it.
- **Floating chat window** — A Float/Dock toggle turns the chat window into
  a movable floating window and back. It defaults to the top of the screen,
  lifts clear of the keyboard when anchored to the bottom, and has a
  background-transparency slider (the background goes sheer while text and
  controls stay opaque). Position, Float/Dock state, and transparency
  persist across sessions. Unread tabs flash the theme accent until
  selected, closed group chats stay closed when new messages arrive
  (stored with unread counts), an optional "Show online notifications in
  chat" setting lives in Settings → Chat and messages (default off), and IMing a
  known-offline friend warns once. Built and rig-verified; device verdict
  pending.
- **Conference chat** — Add another person (or several) to a current chat:
  **Add person to chat…** from a 1:1 conversation, invite-more inside a
  conference, a Participants roster, Leave group chat, and New group chat to
  start fresh. Incoming conference invites arrive as a Join/Decline card
  instead of being dropped. The participant picker lists online friends first
  and has search-as-you-type. Known gaps: the picker covers friends only (no
  people search yet), and there is no conference voice, and group/conference typing indicators are not distinguished yet.
- **Typing indicators, sound and animation** — Nearby chat shows a
  clear label above the input naming who is typing ("Alice is
  typing…", "Alice and Bob are typing…"), clearing when they stop,
  send, or after a few seconds. A typing sound plays with distance
  falloff (Settings → Sound and media → **Typing sound**, default
  on), your own avatar plays the typing animation while you type
  nearby (Settings → Chat and messages → **Typing animation**,
  default on), and IMs show a clear "Name is typing…" label above
  the input instead of a tiny icon. Group and conference typing
  indicators are not distinguished yet.
- **Clickable SLURLs** — `secondlife://` links and SLURL/map links in chat
  messages become tappable links (`SLURLLinkifier`). Stock shows them as
  plain text.
- **Clickable profile links** — Web links in profile text (about, picks, and
  First Life) are tappable and open in the browser. Stock shows them as
  plain text.

### Touch and selection

- **Single-tap interaction** — A single tap interacts with objects in the
  world instead of requiring a touch-hold; touch-hold still works for
  interacting with avatars, including your own. Tapping a media face focuses
  it for interaction. A tap on a touchable object sends the script touch at
  the tapped point on the face (face, UV, position, and normal), so in-world
  games that read where you touched — a Go board, for example — can place a
  move where you tap.
- **Outline selection** — Selected objects show a rim outline instead of a
  red fill covering the view; alpha-cut shapes outline their shape.
- **Deselect button** — Appears beside the ground-sit button whenever
  something is selected; tap to clear the selection.

### Editing rezzed objects

Pick a placed object you can edit and tap **Edit**. A clean floating
panel opens — drag it by its title to move it out of the way — and the
object shows position arrows or rotation circles depending on mode:

- **Position / Rotation toggle** — Switches the panel and gizmo between
  moving and rotating the object.
- **Axis buttons** — Up, down, left and right move (or rotate) the
  object on its own prim-local axes; **In** and **Out** move it along
  its local Y axis. The arrows and rotation circles turn with the
  object, so a rotated prim nudges and turns along its own axes
  whatever the camera is doing. Rotating continuously past a half
  turn no longer flips the object.
- **Tap or hold** — A tap moves by the selected increment; holding a
  button moves continuously.
- **Increment pull-down** — Choose how far each tap moves: position
  increments from 1 cm to 1 m and rotation increments from 0.1° to
  45°, remembered separately for each mode (defaults 5 cm / 1°).
- **Reset position** — Returns the object to the position and
  rotation it had when editing started, and keeps editing.
- **Done** — Releases the object and returns the HUD to normal.
- **Take** — Takes the object back into your inventory, after a
  confirmation naming the object; cancelling keeps editing.
- **Delete** — Deletes the rezzed object to your Trash folder, after a
  confirmation; cancelling keeps editing.
- **Contents** — Lists what is inside the object, with **+ Add** to add
  items from your inventory (copyable items copy, no-copy items move,
  with a warning first), per-item **Take** and **Take all** to take
  items back out, and **Edit** for notecards and scripts. Saving an
  edited notecard or script is meant to persist instead of reverting.
- **Colour** — A Firestorm-style colour picker (saturation/value area,
  hue slider, RGB and alpha, hex entry, recent colours, per-face or
  all faces) with live preview; **Apply** confirms and **Cancel**
  restores the original.
- **Texture** — Search your textures and PBR material assets, then
  choose **Normal texture** or **PBR material**; a mismatched choice
  changes nothing and offers the correct path. PBR shows when
  Materials rendering is on.

The round **Create** button on the left edge of the world view (building
blocks icon, centred with the other left buttons) rezzes a new
Second Life primitive — box, cylinder, prism, sphere, torus, cone,
pyramid, tube or ring — in front of you and opens it in the edit panel
above. Colour and texture applies are sent in the simulator's explicit
per-face form and checked against the simulator's own state afterwards,
with an automatic re-apply if the change did not stick.

Edits are sent coalesced, Firestorm-style — the resting transform is
sent once when you release, rather than streaming updates while you
hold a button — so editing does not flood the connection. Developer
verdict: editing works without disconnecting.

### Inventory

- **Filters** — Composable inventory filters (type/category, worn/not worn,
  recent, links) scoped across all inventory, with sorting in the filter
  dialog. Under a filter, folders containing matches are listed
  Firestorm-style — tap to drill in, Up to return — instead of a flat list
  of every matching item. (Device-confirmed.)
- **Multi-select wear/add/detach/delete** — Long-press to select multiple
  items, then **Wear exactly this**, **Add to outfit**, **Detach** (for
  worn items), or **Delete** applies the whole selection in one
  operation. The selection bar is tidied so its buttons no longer wrap
  or overlap. Delete asks first, stating what moves to the Trash folder
  and what (links, items already in Trash) deletes permanently;
  cancelling sends nothing. Long-pressing a folder also offers
  **Delete** for the folder and its contents, with the same
  confirmation; system folders refuse. Folder, search, filter,
  selection, and scroll state are preserved across wear/add/detach, detail
  views, Back navigation, and leaving and re-entering inventory.

### Avatar controls

- **Ground sit** — Sit on the ground from the world view, with proper state
  tracking (stock has no ground sit).
- **Run toggle** — A persistent Run button in the world view's move controls,
  directly above the Ground Sit button. Stock has no run control: its
  `SetAlwaysRun` message class exists in the code but is never sent, so the
  avatar can only ever walk. The toggle drives the simulator's AlwaysRun flag
  through that message — on, and the avatar runs whenever it moves, until
  toggled off. The on state shows as a filled accent circle.
- **AnimSync** — A world-view button that manually resyncs avatar animations
  and reports how many it repaired, for stuck or desynced animations.
- **Reset Skeleton** — In the three-dot menu in the 3D view: resets your own
  avatar's skeleton joint overrides to fix deforming, without relogging, and
  broadcasts the reset to other viewers like Firestorm. Long-press a deformed
  other avatar to reset their skeleton locally; incoming resets are honoured.
- **Worn items panel** — Long-press your own avatar in the world view to open
  an Inventory panel listing everything you are wearing; attachments and
  wearables can be removed in-world from that panel.

### Animated mesh and rendering fixes

- **Animesh** — Animated mesh objects (animesh) are supported: objects
  flagged as animated are driven by their own skeleton and play their
  animations in-world. Stock has no animesh support at all.
- **Rendering correctness** — A series of fixes aligning the renderer with
  the reference viewer: BOM (baked-on-mesh) skin textures display correctly
  on mesh bodies; rigged attachments whose faces carry placeholder alpha
  (pets, ears, accessories) draw instead of vanishing — including faces
  whose glTF material resolves as MASK or BLEND; joint-position overrides
  from worn meshes compose per-mesh with the greatest-UUID winner (pelvis
  included) instead of being flattened; a vertex-array state guard stops
  avatars deforming when their pose goes live; and mesh rigging interning
  is restored, so shared rigs resolve correctly.

### Profiles, friends, and search

- **Profile overhaul** — Hero headers sized to the image's aspect ratio,
  profile/First Life/pick/group images tappable to full-screen with pinch
  zoom (aspect kept, never stretched), larger type and tidier cards, picks
  list thumbnails, and empty About/First Life/pick/charter cards hidden.
  Long text (About, First Life, notes, picks, group charter) sits in a
  scrollable box, fetched in full via the AgentProfile capability instead
  of the truncating legacy profile reply. Profile edit pages have a Save
  button at the bottom. Built and rig-verified; explicit device verdicts
  for the overhaul builds are still pending.
- **Friend permissions** — Friend profiles gain an "Allow this friend to:"
  card with icon checkboxes — **Online / Map / Edit mine** — with Firestorm
  coupling (granting Map grants Online; revoking Online revokes Map;
  granting Edit asks for confirmation). Changes are sent to the server;
  persistence across relogin is device-confirmed (2026-12-20).
- **Menu search** — People / Places / Groups / Events / Land / Classifieds
  with themed result cards, progressive rendering with Load-more
  pagination, maturity and online-only controls, event category/date
  filters with Teleport and Remind me, group Join quick action (fee
  confirmed first), one-tap place/land teleport with confirmation, and
  per-account search history. Built and rig-verified; explicit device
  verdicts for the search builds are still pending.
- **Script permissions** — Object permission dialogs work: Allow/Deny are
  no longer silently disabled by GUI idle fade, permission bits above 2048
  (such as teleport, which club entrances request) are granted in full,
  and Deny answers the script instead of sending nothing.

### Privacy and security

- **Proximity alarm** (Settings → Privacy) — List avatars (by search or
  from friends); when one is in the same sim an alarm sounds with a popup
  naming who is there, with **TP home**, **Stop alarm**, and **Sign out**
  buttons, once per arrival. Device-checked as part of the 9.68 tests.
- **Higher alert** (Settings → Privacy) — Listed friends no longer see
  you online, their IMs receive the standard offline reply each time, and
  if one enters your sim you are teleported to a favorite landmark you
  select. Privacy settings are **per account** and no longer carry over
  between accounts; removing someone from the list (or switching higher
  alert off) restores their show-online. Sign in first as the account that
  set up your lists so they migrate to it. Built and rig-verified; device
  verdict pending.
- **Encrypted saved logins** — The saved login hash (password-equivalent)
  is stored encrypted under an Android Keystore key, excluded from cloud
  backup and device-to-device transfer, and the old unencrypted copies are
  deleted on first launch. Backups made before this may still hold the old
  value until they rotate; changing your Second Life password once
  invalidates it. Built and rig-verified; device verdict pending.

### Cache and backup

- **Bounded strong cache** — The in-memory cache was weak-values-only, so
  leaving and re-entering a place rebuilt geometry, meshes, and textures.
  It is now bounded with eviction/trim safeguards, so returning reloads
  less. Device-checked: "Ok it feels better".
- **Split cache clears** (Settings → Storage and cache) — Texture, chat/IM, and
  inventory caches clear individually instead of one clear deleting
  everything.
- **Chat/IM backup** — Writes your conversations to a readable text file
  in Downloads/Lumiya. Back up before clearing chat/IM, since that clear
  removes local history. The older single-conversation export remains
  broken (see Known issues). Split clears and backup are built and
  rig-verified; device verdict pending.

### Identity

- Package `com.lumiyaviewer.lumiya.phoenix`, app name "Lumiya Phoenix",
  plus `ACCESS_NETWORK_STATE` and `DUMP` permissions.

## Summary

| Area | Phoenix | Stock Lumiya 3.4.2 |
|---|---|---|
| Particles | Full simulation + rendering, with a settings cap | Ignored entirely |
| PBR materials | Material assets resolved and applied, per-face overrides; toggle defaults off | Data received, never applied |
| Voice | WebRTC voice rebuilt end-to-end, IM voice calls, Talk button, voice indicator | Non-functional in the recovered build |
| Web media | In-world media surfaces with video, floating keyboard and tools panel | Media data parsed and dropped |
| In-world sound | Positional sound engine with sound classes | Silent (handlers are stubs) |
| Sound settings | Dedicated settings page + in-world volume panel | None |
| Gestures | Full playback engine + in-world panel | Wire messages only, never play |
| Chat | Two-way chat panel inside the 3D view | Separate chat screen only |
| Conference chat | Add people to a chat, roster, invite cards, picker with search | 1:1 and group IM only; invites dropped |
| Chat links | SLURLs and profile web links are tappable | Plain text |
| Touch | Single tap interacts at the tapped point; outline selection; deselect button | Touch-hold to interact |
| Inventory | Composable filters, folder pruning, multi-select wear/add/detach/delete to Trash, folder delete, state preserved | Name search and basic filtering |
| Building | Create button rezzing SL primitives, edit panel with contents, colour picker, Normal/PBR texture choice | No prim creation or colour/texture editing |
| Appearance | Seven low-glare themes, chat font size, GUI fade delay | Single legacy blue theme |
| Windlight/EEP | Region/parcel environment, altitude tracks, day clock, 64 Firestorm presets, editing | Fixed sky |
| Profiles | Hero headers, full-screen images, scrollable full-length text, pick thumbnails | Small images, truncated About |
| Search | People/Places/Groups/Events/Land/Classifieds, filters, per-account history | Basic search |
| Friend permissions | Online/Map/Edit mine checkboxes on friend profiles | None |
| Avatar physics | Toggle + strength selector driving collision volumes | None |
| Privacy | Proximity alarm, higher alert, per-account settings | None |
| Saved logins | Keystore-encrypted, excluded from backup/transfer | Unencrypted, backed up |
| Cache | Bounded strong cache, split clears, chat/IM backup | Weak-values-only, one clear for everything |
| Sitting | Ground sit | No ground sit |
| Running | Run toggle (AlwaysRun) | No run control |
| Animations | AnimSync manual resync button | No resync |
| Skeleton | Reset Skeleton in the three-dot menu | No reset |
| Animated mesh | Animesh support | None |
| Performance settings | Texture tiers, render scale, Vulkan presenter, ZeroFG x2 generation, Adaptive graphics | None |
| Basic rendering | ES 1.x context + renderable config; toggle crash fixed | Blank blue world in basic fallback |

## Known issues

- World vanishing / sky-only: after walking through a sim, objects can
  stop rezzing and vanish when turning, and a relogin can return to a
  sky-only world. 9.104 hardens the spatial-init and construction
  routes above, but the carrier is not yet device-convicted; reports
  with location, settings, and whether it recovers standing still are
  welcome.
- Some PBR surfaces whose material block is not delivered to Phoenix
  render through a legacy/shiny fallback instead of true PBR. The
  faceted kitchen cabinets were fixed by the 9.115 blend-pool parity
  (developer verdict: cabinets fixed); a marble countertop whose glTF
  base colour is still not delivered renders pale neutral rather than
  marble (developer verdict: fine).

- Progressive sluggishness after ~30 minutes in crowded areas (UI
  switching lag, eventual crash) was reported on both the S24 and
  Galaxy A54 classes. 9.80 bounds five code-proven unbounded growth
  paths and 9.81 fixes frame pacing/pop-in costs — developer verdict
  "Definitely an improvement" — but the long-session onset verdict
  and carrier conviction are still pending; reports with session
  length, settings, and crash type are welcome.
- Conference chat: the participant picker covers friends only (no people
  search yet), and there is no conference voice or typing indicators.
- The voice indicator has not yet been tested with other participants in
  the channel; reports welcome.
- Avatar Center animesh vertical placement remains parked.
- Windlight/EEP covers parcel and region environment, altitude tracks,
  shared day cycle, fixed times, 64 bundled Firestorm sky presets,
  sun/moon discs, and custom sun/moon/cloud/bloom textures on the GL
  tiers (basic rendering draws procedural discs). Applying the current
  look to a parcel/region and resetting it are supported; a full
  sky/water/day-cycle keyframe editor and an inventory settings picker
  are not yet built.
- Rigged meshes weighted to attachment points (ears, mouth, nose) now
  follow their authored positions; rigid attachments at those points
  still use the standard offsets.
- Legacy emissive-alpha markings (for example on some mesh bodies) render
  with the skin and stay bright in shadow, mixing toward unlit diffuse as
  in Firestorm. A Fullbright toggle (device-confirmed) and Glow strength
  selector with halo bloom (Advanced/GL20+; basic is in-surface only)
  are in Settings → Graphics and performance → Quality → Visual effects; the halo's device verdict is pending.
  Transparency handling was audited against Firestorm in 9.79 (ASTC
  alpha erosion, ETC2 alpha gate, discard floors, double-sided faces);
  the developer verdict on 9.79 was "Transparency looks fixed";
  sorting is unchanged and low-quality decode with HQ off remains a
  suspect if large patches return.
- A rigid (non-rigged) worn accessory using emissive/none/mask alpha
  modes can still be invisible-skinned on the GL tiers; basic rendering
  covers it.
- The single-conversation chat export is broken (scoped-storage path);
  use the chat/IM backup in Settings → Storage and cache instead.

## Building

Open the project in Android Studio (AGP 8.7.3 / Gradle 8.9, compileSdk 34) and
sync. Dependencies are pinned to the exact versions shipped in the original
APK; see `BUILD-REPORT.md` for the recovery decisions and `rebuild/` for the
manual build pipeline used to produce the recovery test builds.

## Releases

Builds signed with the recovery test key are attached to the
[Releases page](https://github.com/ianshady/lumiya-phoenix/releases). They
install over earlier recovery builds, not over an original store build.

**Build 9.206** is the current release. It fixes HUDs going blank
in a heavy crowd: the crowd texture-memory bound pauses texture
decoding at the Texture memory limit so decoded textures cannot
pile up until the app collapses, but that pause also starved the
on-screen HUD, leaving it flat tint with no textures. HUD and
selected-object textures now get a small capped lane through the
pause (at most two decoding at a time) so the HUD finishes
loading while world and far textures stay paused, and HUD hover
text shows again. Both device-confirmed fixed. Nothing new to
turn on; the bound is the existing Texture memory limit
(Settings → Graphics and performance → Textures). It also
carries the 9.204 simulator-started teleport fix (accepting an
Experience could leave you looking at sky only) and the 9.205
crowd texture-memory bound; those two are built and rig-verified
with device verdicts still pending, and far textures may rez
more slowly in a heavy crowd while the bound is engaged.
Build 9.203 before it: it fixes media painting
onto the wrong surfaces. The fault: media substitution matched by
texture ID alone, so any face whose texture matched a live media
surface was painted with the media page. Real media screens often
use the common blank texture, and that same texture appears on worn
items and in material-map roles — so switching media on could turn
hands, an attachment and eye makeup black like a media page. The
fix binds media to the intended face, the way Firestorm does: an
object-media face substitutes only where that exact face carries a
media record naming the texture (a genuinely worn media screen
still works, because it is the intended face); parcel media
substitutes only on a non-worn diffuse face showing the parcel
media texture; unrelated diffuse faces never substitute; and
normal, specular, emissive and PBR material maps never substitute.
The same rule covers picking, so tapping or highlighting no longer
resolves parcel media through a worn or HUD item that shares the
texture. Media lifecycle, autoplay, tap/focus, volume and the media
toggle (in the sound panel and sound settings, default on, live;
signing out, disconnecting or closing the app stops media) are
unchanged. Device-confirmed fixed.
Build 9.202 before it: the remaining RLV coverage toward Firestorm —
`#RLV` shared-folder locks with force-wear and force-remove and
folder/path/inventory replies; camera lock, distance and field-of-view
clamps, focus and mode control with camera replies; sphere and
overlay fullscreen tints (overlay can also block world touch);
hiding self, self head, location, nearby list and name tags;
environment locking, hover-height adjustment, idle and script
permission restrictions, strict permissive exceptions and
stand-teleport-back; `/whisper` and `/shout` sending with their RLV
gates; and script-set distance modifiers for touch, teleport and IM.
Approximations are stated plainly: camera silhouette and texture
override are recorded and reported but not drawn, sphere
blur/pixelate/chromatic modes render as a blend, the overlay quad is
tint/alpha only, and folder replace is approximated. Built and
rig-verified; device verdict pending.
Build 9.201 before it: RLV-locked items can no
longer be removed from the inventory panels: multi-select Detach
excludes locked items, outfit replace keeps locked attachments and
clothing worn while taking off unlocked items and wearing the new
outfit, and the 3D worn panel hides the Detach / Take off button
for locked attachment points instead of offering it and refusing
after the tap. A device that locks all attachments and clothing
while worn and active (Aegis-style) is respected in inventory and
in the world panel alike; unlocked items still remove normally.
RLV command coverage is expanded toward Firestorm: fly/jump/run and
sit-on-ground restrictions, per-person chat/IM/emote receive and
send blocks, touch restrictions by target, edit and rez
enforcement, buy/pay/share/gesture/group restrictions, minimap,
name-tag and hover-text hiding, restriction-change notifications,
and name/status/group/sitting-object replies. Built and
rig-verified; device verdict pending.
Build 9.200 before it: crowd memory: while the
texture cache is over its size limit in its emergency state, the
protections for textures still in use around you now apply
automatically, so the cache no longer deletes them and forces a
download-and-decode loop; genuinely unused textures still delete so
the cache can shrink back, the size limit itself is unchanged, and
normal behaviour returns when the emergency ends. RLV lock-all now
works the Firestorm way: `@remattach=n` locks removing every
attachment including the item that sent it, `@addattach=n` locks
adding attachments, a named point locks just that point, and `=y`
releases; force-detach only removes unlocked attachments, and
`@detach=n` still locks only the sending item.
Build 9.199 before it: RLV detach locking now
matches Firestorm: `@detach=n` locks only the worn item that sent it
(it previously locked everything else worn instead), and
`@detach:<point>=n` locks that attachment point, while clothing
locks keep their meanings. Settings → RLV options → **RLV enabled**
now acts immediately: off clears every RLV lock without a relog, on
re-enables RLV without old locks returning until an item re-sends
its commands. Device-confirmed working.
Build 9.198 before it, since 9.187: the edit
panel is compact and draggable, with a **Size** panel (tap, hold or
type X/Y/Z, Cancel restores) and a side selector with a clear
selected indicator shared by Colour, Texture and PBR. Settings →
Graphics and performance → 3D view display gains **Show RAM usage**
beside Show FPS. Avatar rendering is reworked for lower CPU cost:
skinning palettes are computed once per used joint, worn outfits
compile into grouped material batches under Grouped rigged draw
(default on; off restores the previous submission), and sheer
alpha layers such as stockings render correctly again
(device-confirmed). Crowd stability work bounds compiled-outfit
memory, throttles non-essential work only under sustained overload,
keeps the draw list following the camera under heavy object
updates, and walking up to an impostor within about 4 m now
promotes them to full 3D by swapping with a farther full avatar,
so the full-avatar count does not change.
Build 9.187 before it, since 9.184: Create rezzing
uses Firestorm's placement ray shape, a refused placement ends the
attempt straight away with the simulator's message (and a plain hint
on group land) instead of locking the button, and one automatic retry
lands closer in. Colour and texture applies hold the edit selection
the way Firestorm does, send the explicit per-face form the simulator
itself uses, and are verified against the simulator's state a few
seconds later, re-applying once if the change reverted. Chat commands
on negative channels work (`/-123 message`, `//again` repeats the
last channel). Settings → Storage and cache → **Memory (RAM)** gains
**Clear memory now** and an optional **Auto-clear memory** toggle
(default off, every 5/10/15/30/60 minutes) that reclaims the app's
own in-memory caches to head off memory crashes, without touching
settings, inventory, chat, or the disk cache.
Build 9.184 before it, since 9.180:
the inventory multi-select bar is tidied and gains **Delete** to the
Trash folder with a confirmation (links and items already in Trash
delete permanently, stated in the confirmation), long-pressing a
folder offers Delete for the folder and its contents, and the edit
panel gains **Delete** for a rezzed object (confirmation, to Trash).
**Contents** in the edit panel lists what is inside an object, with
**+ Add** from inventory, per-item **Take**, **Take all**, and
**Edit** for notecards and scripts, whose saves persist
instead of reverting. A round **Create** button on the left edge
rezzes Second Life primitives (box, cylinder, prism, sphere,
torus, cone, pyramid, tube, ring) into the edit panel, which gains a
Firestorm-style **Colour** picker (hue, RGB/alpha, hex, recents,
per-face, live preview, Cancel restores) and a **Texture** choice
that asks **Normal texture** or **PBR material**. Hover text no
longer turns into solid blocks after a theme change.
Build 9.180 before it, since 9.178:
hover text shows on worn attachments, displays the full string
without clipping either end, and renders unicode symbols such
as ♥ correctly. A HUD whose section selection cannot be
trusted now fails open to showing its visible prims instead of
nothing on screen. Fast opaque draw now defaults off, as it
settled at lower frame rates than off on device, and an
optional Static merged batches option (default off) merges
eligible static opaque faces into fewer draws. Editing an
object's contents and saving items in it no longer crashes.
Build 9.178 before it, since 9.171:
multi-section HUDs show only the open section at full size
instead of every section stacked, the compact logo button opens
to its first page, and invisible touch overlays over button
graphics receive taps so section buttons work in every section.
Grouped rigged draw submits same-state rigged faces as one draw
in the avatar pass and impostor captures, and change-gated
impostor capture skips recaptures only when nothing tracked has
changed (animating avatars never skip); both default on in
Settings → Graphics and performance → Performance →
Performance optimisations → Fast draw. Face verdict cache is in
the same list but defaults off, as its lookup cost more frame
rate on device than it saved. Adaptive's highest levels step
harder so it still helps when settings are already near their
floors. Hover text updates and clears live, notecard and script
saves complete instead of hanging, screenshots carry no
watermark, and avatar blending no longer leaves a slight lean
after sustained rotation.
Build 9.171 before it, since 9.165: settings
are tidied into clear grouped sub-menus (Graphics and
performance, Sound and media, Storage and cache and friends),
with duplicates removed and every stored value and default
preserved. Typing works properly: nearby chat names who is
typing above the input, a typing sound plays with distance
falloff, your avatar plays the typing animation while you type
nearby, and IMs show a clear "Name is typing…" label. A round
of frame-rate work cuts repeated CPU staging the GPU never
reads — shadow culling with batched depth-only casters, and
Fast avatar, Fast opaque, Fast glow and avatar, and Fast
avatar and impostor draw options (all default on, live;
turning one off restores that pass exactly) — so more of the
frame is GPU work and render scale is a working lever again.
Build 9.165 before it, since 9.161: IM voice calls
work end to end — outgoing calls ring the other person and connect
on a shared channel, incoming calls arrive as an Answer/Reject card
in the caller's IM, and group voice joins use the same corrected
channel setup. Editing now works on the object's own prim-local
axes (buttons, arrows and rotation circles turn with the prim),
with a **Reset position** button returning it to where editing
started, and rotating continuously past a half turn no longer
flips the object. **Wide draw batching** (default on, in the Graphics and
performance Scene detail settings) batches identical-material
faces into one draw, lets material and glowing prims instance, and
batches large geometry with 32-bit indices, saving draw calls;
turning it off restores the previous submission exactly.
Build 9.161 before it, since 9.151: rezzed-object
editing (see Editing rezzed objects above) — floating draggable edit
panel, Position/Rotation modes with axis and In/Out controls, tap/hold
movement, an increment pull-down, Done, and Take back into inventory,
with coalesced updates so editing does not disconnect you (developer
verdict: editing works without issue). Avatar impostors returned to
the simpler proven behaviour (developer verdict: working fine, no
glitching at all), and an optional far-object proxy (default off, one
distance rule) merges eligible far prims into a single draw.
Build 9.151 before it, since 9.141: HUDs render
unlit as in Firestorm, so material shading no longer greys HUD body
pieces (for example the Maitreya alpha-selection pieces) when
Materials are on; avatar impostors gained their own settings page
with selectable close, optional middle, and far distance rules
(resolutions exactly 32/64/128/256/512 px, distances 1–512 m,
applied live), close impostor animation refreshes near-continuously
instead of at the far rate, and impostors stay whole against the
sky. Crowd stability work followed: texture flicker from repeated
high-quality texture upgrades is guarded (developer verdict:
flicker fixed), occlusion changes need consistent frames before
holding an object hidden, impostor snapshot work cannot leak render
state into world textures, ping/keepalive traffic bypasses flooded
queues under load, and snapshot refresh plus texture uploads are
paced in crowds with near impostors served first, restoring the
frame-rate gain without losing close animation smoothness
(developer verdict on 9.151: it was good).
Build 9.141 before it, since 9.138: skin and
tattoo layer changes update on your own avatar without relogging
(the server rebake request now retries with the version the
sim expects instead of treating a rejection as success —
developer verdict: saw it update), other avatars' appearance
updates that arrive before the avatar itself are kept and applied
on arrival, and a texture change refreshes a clothed impostor
snapshot immediately instead of waiting for its next refresh.
Also further allocation/GC reduction in spatial rebuilds,
rendering and cache scanning, gated by the existing
GC-reduction toggle (default on, live). Occlusion culling has
now been observed actually culling hidden objects on device.
Build 9.138 before it, since 9.132: several
allocation/GC reduction rounds in hot paths (particles, instancing,
object updates, texture sidecar encoding, circuit receive, spatial
object updates and spatial-tree bounding-box shrinking — the last
removing a per-update identity-map allocation that grew with node
size), webpage media show/sync so a page changed by a script or
another viewer is refetched and shown on its in-world surface, a
media-on-a-prim padded-canvas crop fix so non-power-of-two pages are
no longer cropped and stretched, and an occlusion projection fix
(the test now uses the correct model-view-projection matrix and
engages in data; a prim-wall test with objects actually culled is
still owed, so culling is not claimed proven). Allocation work is
gated by the existing GC-reduction toggle (default on, live;
turning it off restores the previous behaviour at the gated sites).
Remaining allocation carriers are still being ranked; no frame-rate
or heat improvement is claimed beyond what is measured on device.
Build 9.132 before it, since 9.130: allocation
reduction in hot rendering paths (less garbage-collection work),
a shader state cache that skips redundant program binds and uniform
uploads, and texture-cache fixes — repeated zero-yield eviction
scanning now backs off even while the cache is over its cap, a
refetch guard protects recently seen textures and the only cached
copy of a texture from premature deletion, and the texture-cache
cap ceiling rises to 2048 MiB on devices with plenty of free
storage (the free-space reserve is unchanged, so small or nearly
full volumes are unaffected; the cache may use up to about 2 GB
where there is room). Each has a live toggle in the 3D performance
settings; turning one off restores the previous behaviour.
Build 9.130 before it, since 9.124: a frame-rate
round — draw-call batching (identical faces of a prim submit as one
draw; developer verdict: works very well, overall frame rate
improved), occlusion culling for objects wholly hidden behind a
large solid prim (anything doubtful still draws, and a newly
visible object draws immediately), texture streaming that reserves
decode capacity for near textures without leaving slots idle,
incremental scene rebuilds that re-walk only changed parts of the
world, cross-object instancing for repeated identical objects on
the GL30 tier, and a cache churn guard that stops the texture
cache deleting textures still queued or recently seen and then
refetching them. Each has a live toggle in the 3D performance
settings; turning one off restores the previous behaviour.
Build 9.124 before it, since 9.122: a screenshot
HUD — with the camera on, a photo button on the left side of the
screen, centred vertically, removes all other icons and opens
photo tools at the top (close, framing grid, and a Names toggle
that hides avatar name tags by default) and bottom (Save locally,
shutter, Upload); after the shot you are asked whether to save
locally to Pictures/Lumiya or upload to your Second Life inventory
Textures folder, with the upload cost confirmed first. Drag or
pinch to frame the shot; closing restores every icon and name tag
exactly as it was. Built and rig-verified, device verdict pending.
Build 9.122 before it, since 9.121: Firestorm-style
avatar impostors — avatars are ranked by screen size (your own first,
then a picked avatar), the top ones up to the Avatar draw limit
(default 12; Adaptive grades it 3–16) draw in full, and the rest
draw as clothed snapshot billboards refreshed periodically, at any
distance, so nobody is simplified into nakedness; complexity no
longer demotes anyone. Also reduced spatial rebuild work, allocation
and texture-memory pressure (the Texture memory limit choices are no
longer silently raised to 2 GiB), and less cache eviction churn.
Developer verdict: amazing results, with frame rate roughly doubling
in a forced-impostor test.
Build 9.121 before it, since 9.117: cache eviction
that protects textures still in use and removes redundant forms
before the only copy, with the cache cap scaled to available storage,
and suppression of unchanged object/camera updates (9.118); bounded
texture downloads so login and crowded-area bursts cannot flood the
device (9.119); stalled parked textures admitted again when download
slots are idle, nearby avatars within 20 m always drawing in full,
full restoration of settings and avatar drawing when Adaptive and
Thermal protection are turned off, and the opt-in Thermal protection
toggle usable on its own as well as with Adaptive (9.120); and
compressed-route animated-texture blocks read at the correct offset,
restoring scrolling effects such as falling snow (developer verdict:
animated snow functional) (9.121). Apart from the snow verdict, these
are built and rig-verified with device verdicts pending.
Build 9.117 before it, since 9.113: near-avatar
trim protection — nobody within 20 m is simplified (9.114); legacy
blend-pool parity that fixed the faceted PBR kitchen cabinets
(developer verdict: cabinets fixed), handshake/ObjectDeselect parity
(9.115); countertop shiny-fallback desaturation, parallel decode,
fetch-admission deadlock fix and spatial rebuild coalescing (9.116);
and in 9.117 the fallback widened to absent-material-block faces,
fetch/cache throughput and eviction fixes, and an opt-in Thermal
protection toggle (default off, never sheds mesh detail or
Materials). Apart from the cabinets verdict, these are built and
rig-verified with device verdicts pending.
Build 9.113 before it, since 9.104: texture
fetch/cache stranded-request and visible-texture unload fixes (9.105);
materials/PBR/name fixes (9.106); a PrimCompute list-cycle wedge that
froze geometry construction — world vanishing and worn clothes not
appearing — fixed with a mutation lock and cycle guards (9.107);
Firestorm-style distance-avatar handling with pixel-area ranking, a
simplified middle tier and complexity demotion, parallel texture
decode, chat-bubble dedup and Stop All Animations parity (9.108);
alpha-layer continuity and depth ordering (9.109); TextureAnim
implemented (it was dropped entirely) with stable blend order and PBR
tint parity (9.110); cache emergency latch and glTF re-ask (9.111);
hard avatar limit, aggregate complexity budget and draw-staging cache
(9.112); and in 9.113 a legacy-material root-cause fix (texture-entry
parse overrun misread TextureAnim data as material IDs — legacy
failures went to zero in the developer's crowd scan), TextureAnim
endian correction, cache-thrash braking, a complexity budget that can
demote, and removal of the zero-yield PBR background sweep. The
developer verdict on the 9.113 crowd run was positive.
Build 9.104 before it: the 9.103 release was withdrawn (release and
tag deleted). Since 9.93: Adaptive grades
visible avatars 16→3 and no longer controls LOD (9.94); dynamic
lighting and sun shadows, default off and Adaptive-controlled, plus a
frame-generation guard that stops flapping (9.95); a deep-dive pass
fixing 24 convicted defects including the agent pausing after login
(9.96); floating-object and world-stops routes
(9.97); placed-animesh animation looping and placement —
device-confirmed: animations work and one item sits properly — with
the character pelvis seam addressed next (9.98–9.99); kitchen
shading/LOD/shiny changes that left the PBR cabinets' facets unchanged
(9.99–9.102); hover height matching Firestorm on self-selection
(device-confirmed on self; others-see pending), texture-cache
self-healing with 768 MiB recycling, and attachments no longer deleted
from Current Outfit across relogins (9.99); and PBR application
hardening (9.103, withdrawn as above). 9.104 also linkifies SLURLs in
chat bubbles and other plain-text surfaces (agent links show the
resident name, group/parcel/chat links get readable labels), re-anchors
chat to its bottom line after keyboard/panel resizes, and hardens
world rezzing: spatial-index initialisation now runs on the spatial
thread with a retry watchdog instead of queueing once behind geometry
construction, draw-list rebuilds are re-requested periodically, and a
long construction pause opens periodic bursts so walking/turning
cannot hold rezzing at a trickle. Rig-verified; device verdicts
pending — vanishing/sky-only and the PBR cabinets are not claimed
fixed (see Known issues). Apart from the confirmations named, these are built
and rig-verified with device verdicts pending — the kitchen,
hover-others, cache, attachments and world-stops are not claimed
fixed. Builds 9.90 and 9.91 remain marked not recommended.
Build 9.93 before it, since 9.91: Vulkan presenter
and frame generation move into an Experimental section in Performance
options, default off; Adaptive draw distance is clamped 10–512 m;
generation is display-paced and Adaptive no longer re-applies unchanged
settings every second, answering the phone heating quicker with
Adaptive and with Vulkan (9.92). Terrain textures becomes a live
setting and HQ-off texture churn is removed, so turning those two
settings off should no longer drop FPS; returning to the 3D world from
main-menu chat no longer leaves a sky-only world (9.93). Built and
rig-verified; device verdicts pending — see Known issues.
Build 9.91 before it, since 9.90: fixes for the
world stopping rezzing while walking until it empties — far plane
following draw distance, draw-list rebuild on any frustum walk,
circuit-thread and texture-gate survival, construction trickling
while paused, and Adaptive no longer pinning at maximum level —
plus the frame-generation heat detector turned off (see Known
issues). Built and rig-verified; device verdict pending.
Build 9.90 before it, since 9.81: an experimental
Vulkan presenter (9.82, default off, capability-gated, fail-open) with
the presenter moved to its own thread after a log convicted
synchronous submit blocking the GL thread and starving rezzing (9.84);
that log's selected-prim scan also convicted the hollow-prim inner-face
geometry bug behind the wedge artifacts, fixed in 9.84. ZeroFG x2 frame
generation (Apache-2.0, attribution above) arrived in 9.85; x3/x4 were
tried and removed after they made things worse on device, leaving x2
only at reduced internal resolution with payoff guards and no
frame cap (9.86–9.89). Adaptive graphics steps settings graded by FPS
with controlled settings greyed and effective values shown (9.86–9.89),
and 9.90 fixes a Performance-options crash. Developer verdicts so far
are in Known issues; generation smoothness/shimmer/heat, Adaptive feel,
presenter FPS, store rezzing, and wedges are built and rig-verified
with device verdicts pending — nothing there is claimed confirmed.
Build 9.81 before it, since 9.79: five unbounded
growth paths that could pile up over a crowded session are bounded —
loaded sounds, particle texture slots, stale control avatars, queued
UI work (now drained in short slices so screen switching cannot stall
behind it), and material listeners (9.80); frame pacing is corrected
(a 30 FPS cap now honestly reads ~30 — judge headroom at cap 60 or
Display), rotation pop-in no longer waits for finger-lift, and glow,
physics, particles, and texture loading cost less per frame (9.81).
The developer's verdict on 9.81: "Definitely an improvement with those
changes." Whether the ~30-minute crowded-area sluggishness onset is
gone still needs a long crowded session on both device classes; the
carrier is not yet device-convicted. Land-music pulsing under voice
and friend-permission persistence across relogin are no longer issues
(developer verdict, 2026-12-20) and are removed from Known issues.
Build 9.79 before it, since 9.76: avatar physics with
a toggle and strength selector in Settings → 3D (9.77); glow gains a
halo bloom pass on Advanced/GL20+ — fullbright is device-confirmed
("Fulbright works"), the halo verdict is pending (9.77); texture
refresh no longer resurrects pre-refresh textures from in-flight loads
or a delete-window race — device-checked working and fast on 9.77,
the race hardening in 9.78 is rig-verified; texture loading survives a
single failing load instead of stopping for the session (9.77); and a
deep transparency audit restricts ASTC to alpha-opaque textures,
tightens the ETC2 alpha gate, aligns blended discard floors, honours
glTF double-sided faces, and scopes control-avatar pass-2 depth
(9.79). Physics and glow halo are built and rig-verified, verdicts pending;
transparency was device-confirmed fixed on 9.79. Build 9.76 before
it, since 9.70: saved-login hashes
are encrypted under an Android Keystore key and excluded from cloud
backup and device transfer, with migration deleting the old plaintext
copies (9.71; backups made before this still hold the old value until
they rotate — changing your Second Life password invalidates it);
Fullbright toggle and Glow strength selector in Settings → 3D →
Advanced, plus an index-count hardening (9.71); a bounded strong
in-memory cache replacing weak-values-only, so returning to a place
reloads less — device-checked: "Ok it feels better" (9.73–9.74);
Privacy higher alert — listed friends no longer see you online, their
IMs get the standard offline reply, and if one enters your sim you
auto-teleport to a chosen favorite landmark (9.73); texture
compression selector ETC2/ASTC, split texture/chat/inventory cache
clears, and chat/IM backup to Downloads (9.75); Privacy settings are
per account, and removing someone from the higher-alert list restores
their show-online (9.76). Apart from the cache verdict above, these
are built and rig-verified; device verdicts are still pending.
Build 9.70 before it, since 9.68: Windlight/EEP gains
the parcel environment layer, altitude tracks, the EEP day clock,
transitions, sun/moon discs with custom sun/moon/cloud/bloom textures,
and Environment editing — apply the current look to your parcel or
region, reset it, and edit day length/offset and altitude thresholds;
the picks list gains thumbnails and empty About/First Life/pick/charter
cards hide (9.69, built and rig-verified; device verdict pending).
Rigged attachment-point skinning is fixed: bodies like the Solarian
feline whose ears, brows, and muzzle skin to attachment points at
authored positions no longer render with ears displaced and brows low
(9.70, device-confirmed: "Holly is fixed"). Build 9.68 before it,
since 9.62: long profile text
(About, First Life, notes, picks, group charter) now sits in a
scrollable box with the full text fetched via the AgentProfile
capability instead of the truncating legacy reply; search gains Land
and Classifieds, group Join with fee confirmation, one-tap place/land
teleport, event category/date filters, and per-account search history;
legacy emissive markings stay bright in shadow (9.63). Object
permission dialogs work: Allow/Deny are no longer silently disabled by
GUI idle fade, permission bits above 2048 (such as teleport) are
granted in full, and Deny answers the script (9.64). Stand/deselect
buttons stay onscreen with voice active while sitting or selecting,
and Windlight arrives: a main-menu entry opening region environment
(EEP), shared day cycle, fixed times, and Firestorm sky presets —
64 in total by 9.67 — in a compact stay-open menu (9.65–9.67, EEP
pitch-black fixed in 9.66). Settings gains a Privacy proximity alarm:
list avatars, and when one is in the same sim an alarm sounds with a
popup naming them and TP home / Stop alarm / Sign out buttons; the
add-from-friends picker loads properly (9.67–9.68). Device-checked:
"Windlight works great", "everything else is good", and all tests
completed for 9.68. Build 9.62 before it, since 9.58, fixes menu search
not populating (9.58 replies arrived but copying the result list threw
and wedged delivery for the session; results now render progressively
with Load-more, and Events search dispatch — never wired up in 9.58 —
is live) (9.59), and overhauls profiles: profile, First Life, pick, and
group images tap to full-screen with pinch zoom and keep their aspect
ratio instead of stretching; a hero header sizes images to their aspect
with details below (no blank card under group insignia); long About,
First Life, notes, pick, and group charter text expands in place with
Read more / Read less and survives profile refreshes (9.60–9.62). These
builds are built and rig-verified; explicit device verdicts for
9.59–9.62 are still pending. Build 9.58 before it, since 9.53, keeps the in-world
chat window clear of the keyboard when anchored to the bottom, defaults
it to the top, and adds a persisted background-transparency slider beside
Float (9.54); preserves inventory folder/search/filter/scroll state
across wear/add and Back, halves the chat transparency bar, adds a Save
button to profile edit pages, adds a GUI fade-out delay setting (5
seconds to 10 minutes), adds multi-select Detach, and removes a
duplicate chat font size setting (9.55); keeps inventory search alive
when drilling into folders and moving back up, resetting only when the
search is cleared or changed (9.56); adds friend permission checkboxes
(Online / Map / Edit mine, with icons) to friend profiles (9.57); and
fixes the remaining inventory reset paths (layered Back, retained state
on re-entry) while overhauling menu search into People / Places /
Groups / Events with themed result cards, pagination, maturity and
online-only controls, and event detail with Teleport and Remind me
(9.58). These builds are built and rig-verified; explicit device
verdicts for 9.54–9.58 are still pending. Build 9.53 before it, since 9.52, extends the
emissive-alpha mesh-body fix to the remaining rendering tiers: 9.52
fixed the Advanced (GL30) path, but with Advanced rendering off
(basic ES1) — and on GL20-only devices — bodies like the Solarian
feline in issue #7 still rendered invisible except for their
markings. GL20 now mirrors the GL30 opaque/blended two-pass split
for rigged attachments, and basic rendering draws opaque-class faces
without the blend/alpha-test state that discarded them. Built and
rig-verified; the device verdict on these tiers is still pending, and
the markings then did not glow (fixed in 9.63). Build 9.52 before
it, since 9.50, fixes mesh bodies
with legacy emissive alpha mode rendering invisible except for their
markings (device-confirmed fixed; markings brightened in 9.63), moves the chat window's Float/move/close buttons to a
slim row above the chat tabs at about half their previous size, keeps
closed group chats closed when new messages arrive (they are stored
with unread counts until reopened), adds an optional "Show online
notifications in chat" setting in Settings → Chat and messages (default off), warns
once when you IM a known-offline friend, hides and deactivates the 3D
view buttons behind the open chat window so taps cannot fall through to
them, and adds a Float/Dock toggle that turns the chat window into a
movable floating window and back. Build 9.50 before it, since 9.47,
overhauls the GUI
with seven easy-on-the-eyes selectable themes in Settings → Appearance
(Graphite Grey, Midnight, Legacy Blue soft, Warm Dark, Deep Teal, Soft
Light, Soft Pink — the dark themes are greys, not blues), gradient top
bars and buttons, rounded cards, a chat font size setting
(Small/Default/Large/XL) in Settings → Chat and messages, themed run/talk toggles,
and unread in-world chat tabs that flash the theme accent until
selected. It also brings PBR/material shading closer to Firestorm:
ACES tonemapping, energy-correct diffuse, removal of the constant grey
environment wash on legacy shiny materials, back-face normal flipping,
and an analytic sky-probe reflection/irradiance term blurred by
roughness, in material modes only — Materials still defaults off and
Materials-off rendering is unchanged. Device-checked for the PBR
change: "it works much better." Build 9.47 before it, since 9.46,
compresses alpha
textures with ETC2 on the Advanced (ES3) path, using a quarter of the GPU
memory of uncompressed RGBA8, with an error-bound gate so sharp detail
(such as HUD art) falls back to uncompressed instead of softening. Basic
rendering is unchanged, no cache clear is needed, and turning Compressed
textures off disables it. Device-checked: "Everything worked as it
should." No profiling was done and no FPS numbers are claimed. Build 9.46
before it, since 9.45, reduces
control-avatar (linkset) polling to once per frame per linkset
instead of per prim per pass, tidies the 3D settings and performance
options pages into grouped sections, and adds an optional FPS counter:
a small draggable box over the 3D view, toggled by "Show FPS counter"
in the 3D settings and off by default, with its position remembered.
Device-checked: "Everything working." No profiling was done and no FPS
numbers are claimed. Build 9.45 before it, since 9.44, adds dynamic
distance detail (LOD) with a "Distance detail (LOD)" switch in 3D
performance options (default on) restoring the exact 9.44 detail path.
Build 9.44 before it, since 9.43,
continues the performance work: per-object frustum and angular-size
culling and merged face-run submission. Build 9.43 before it, since 9.37,
overhauls inventory:
composable filters scoped across all inventory with Firestorm-style folder
pruning (device-confirmed), long-press multi-select with Wear exactly this /
Add to outfit (device verdict pending), the compact 75% top bar across the
whole app, particles following worn attachment emitters (device verdict
pending), and a fix for the blank inventory screen in 9.41/9.42
(device-confirmed: inventory works again). Build 9.37 before it, since 9.31,
adds script-touch
placement at the tapped point for in-world games, outline selection instead
of the red fill, and fixes Maitreya LaraX applier tattoo/clothing layers
rendering invisible or erasing the body under them (device-confirmed).
Build 9.31 before it, since 9.20, adds a frame-rate cap
setting (30/60/display), gesture activate/deactivate switches with search and
an inventory-page toggle, a riding camera that follows while seated, agent
links in chat showing resident names, particle effects that stop when they
finish, corrected sound sliders, mipmapped textures (fixing HUD texture
glitches), alpha-mask foliage rendering, and full-resolution sculpt-map
decoding so sculpted trees and similar prims render in their proper shape.
Build 9.20 before it adds the new phoenix
launcher icon, fixes particle systems (the compressed object-update path now
parses the particle block, and particles draw in basic rendering too), and
gives basic rendering a sky dome with gradient, haze, and clouds instead of
plain blue — both device-confirmed. Build 9.18 before it fixed sculpted prims
rendering, deformer bodies (collision-volume offsets now land), Reset Skeleton
for other avatars (with broadcast and incoming resets), animesh tail seating
(pelvis-zero parity with Firestorm), and EvoX baked-on-mesh skins (auxiliary
bake channels). Build 9.12 before it compacted the 3D view's top bar to
75% height and hid the system navigation bar in the 3D view so it no longer
covers the movement buttons. Build 9.11 before that brought in the whole
8.x–9.x development line: WebRTC voice rebuilt end-to-end with a Talk button
and voice indicator, in-world web media with video, conference chat, Reset
Skeleton, single-tap interaction, full-screen world view, the basic-rendering
fixes for issue #4, and the chat keyboard resize fix. See the release notes
for details and known gaps.

Earlier releases (9.93, 9.76, 9.70, 9.68, 9.62, 9.58, 9.53, 9.52, 9.50, 9.47, 9.46, 9.45, 9.44, 9.43, 9.37, 9.31, 9.20, 9.18, 9.12, 9.11, 7.9, 7.8, 6.9, 37, 34, 32, 21) remain on the Releases page
for reference; 6.9 is the fallback if basic rendering still fails on your
device.
