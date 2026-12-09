# Lumiya Phoenix — build 62 (TEST BUILD, never published)

The Aurora line's two mobile FPS levers, ported to the Phoenix GL
renderer as user controls (Nessa's commission, 2026-12-07 23:06
MST). Base: build 61 (`~/workspace/lumiya-port-line`, series-71
pipeline). Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
**120**, versionName **"62"**, test keystore (signer SHA-256
`e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`,
identical to builds 37–61; update-installs over them). This build
carries **no floater fix** — the pelvis-anchor audit returned a
decider, not a conviction; attachment/control-avatar composition
is untouched.

## The two controls (3D performance options)

- **Texture size** — key `gl_texture_size`, tiers **256 / 512 /
  1024**, default **512**. Caps the resolution at which textures
  are decoded for the 3D view: the full decode in
  `TextureCache.TextureDecompressRequest.decompress()` — the one
  funnel for the whole GL texture pipeline — now goes through the
  native max-dimension `OpenJPEG` constructor with the tier as
  both axis caps (via `GlobalOptions.textureSizeCap`, read where
  `high_quality_textures` is read). An asset is never decoded or
  carried above the tier on either axis. The pre-existing
  low-quality first phase (Prim textures, HQ textures off) keeps
  the original discard decode, exactly as build 61; already-decoded
  raw-cache entries and resident GL textures keep their resolution
  until reloaded/regenerated — a tier change purges nothing.
- **Render scale** — key `gl_render_scale`, steps **100 / 85 / 75 /
  67 / 50%**, default **75%**. `WorldSurfaceView` fixes the EGL
  surface at that fraction of the view size
  (`SurfaceHolder.setFixedSize`); the compositor presents it at
  full size. The view and all 2D UI keep full layout size; the
  renderer's viewport and FXAA buffers follow the surface size as
  they always have. Pick and HUD-touch coordinates are corrected
  from view pixels to surface pixels at the view's two entry
  wrappers. At 100% no fixed size is ever applied — the surface
  behaves exactly as build 61's.

Both controls are read through `RenderSettings` in
`WorldViewActivity.onResume` and take effect on entering the 3D
view (the behaviour accepted on the Aurora line). Session start
stages two CONTROL lines (logcat, tag `Lumiya`), and the renderer
stages `render scale % - surface WxH - PIX n` at surface creation.

Full evidence, gates and honest limits: `build62-notes.md` in
`~/workspace/lumiya-rebuild-work/`.
