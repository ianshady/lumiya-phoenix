# Lumiya Phoenix — build 63 (TEST BUILD, never published)

Two items on build 62's base (Nessa's commission, 2026-12-08
00:11 MST). Base: build 62 (`~/workspace/lumiya-port-line`,
series-72 pipeline). Package
`com.lumiyaviewer.lumiya.phoenix`, versionCode **121**,
versionName **"63"**, test keystore (signer SHA-256
`e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`,
identical to builds 37–62; update-installs over them).

## Item A — name tags and floating text keep their size

Build 62's render scale shrank the surface, and text drawn into
it grew on presentation by the magnification factor (her build-62
verdict: "name tags and floating text change size when changing
resolution"). Build 63 compensates at the single sizing point:
`DrawableHoverText.GLDraw` — the one class through which both
avatar name tags (`DrawableAvatarStub`) and object floating text
(`DrawableObject`) are drawn — now multiplies the text quad's
extent by `RenderSettings.textScaleFactor(percent)` =
percent/100, carried on the `RenderContext` and kept in step by
`WorldViewRenderer` (at surface creation and on
`setRenderScalePercent`). Presented size is therefore constant
across 100/85/75/67/50%. At 100% the factor is exactly 1.0f and
the extent arithmetic is the build 61/62 expression bit-for-bit —
the 100% path is unchanged. What shares the path: name tags,
floating/hover text, and nothing else (the two
`DrawableHoverText` constructions are the cache's only
consumers). Text still rasterises and renders at the scaled
surface's resolution — size is compensated, sharpness is the
surface's, as with everything else in the scaled view. Rig:
`TextScaleCompensationTest`, 139 checks, all pass.

## Item B — the tail decider probes (staging only)

Build 59's GEOM + BINDCENSUS probes, restored and aimed at worn
control-avatar linksets, under the probe discipline the build-60
lag audit bought: a single buffered Downloads log
(`lumiya-debug-log.txt`, one writer thread, no per-line file
opens on the render thread), gating before computing, per-prim
debounce + heartbeat, a global rate cap, and a session cap. No
rendering behaviour changes; attachment/control-avatar
composition is untouched, and the builds 45/46/51/53 animesh
fixes are behind the shape board's regression suites, all green.

- **BINDCENSUS** (one line per rigged mesh, at load): the skin
  block's raw contents — joint_names count, inverse-bind count,
  alt-bind count, the alt gate's outcome with its rejection
  reason (`altgate=` absent / nojointnames / countmismatch /
  empty / admitted), unresolved joint names, the raw
  pelvis_offset, and the mPelvis entry specifically
  (`pelvisname=`, `pelvisalt=` notinames / absent / rejected /
  subthreshold / admitted + `pelvisaltval=`), plus the stored
  mPelvis inverse-bind, its inverse A(mPelvis), and the
  A∘invBind residual.
- **GEOM** (per worn CAV prim, at draw): one representative
  skinned vertex's true world landing through the full skinning
  product (`vland=`), beside the joint-level landing
  (`jointland=`), the linkset's placed origin (`modelorg=`), the
  host wearer's corresponding joint (`hostjoint=`), their delta,
  and the anchor joint's factor breakdown. The probe never calls
  `UpdateRiggedMatrices`; the GL20 path reads the mapped matrices
  exactly as the draw left them.

Together they are decider 2 of the pelvis-anchor audit: for one
known floater they settle absent-vs-mismatched alt block and
measure where the geometry actually lands. Rig: `GeomProbeTest`
(6 tests) on the shape board, all pass — including a deviant-bind
fixture (A(mPelvis) = 1.496) whose vertex the product lands on
the template pelvis (1.067) while its census prints the planted
values with `altgate=absent`.

Full evidence, gates and honest limits: `build63-notes.md` in
`~/workspace/lumiya-rebuild-work/`.
