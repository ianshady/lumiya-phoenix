# Lumiya Phoenix — build 64 (TEST BUILD, never published)

One item on build 63's base: **the diagnostic log that never
reached Downloads**. Nessa ran build 63 in view of a worn
animesh linkset (2026-12-08 ~01:02 MST) and Downloads held no
`lumiya-debug-log.txt` — the probes' evidence never reached
her. Build 64 is build 63 with the log sink convicted and
fixed; the text compensation and the GEOM + BINDCENSUS probes
are byte-for-byte build 63's (the classes-jar delta against
build 63 is exactly three class files: `DiagLog`,
`DiagLog$Writer`, `WorldViewActivity`).

Package `com.lumiyaviewer.lumiya.phoenix`, versionCode **122**,
versionName **"64"**, test keystore (signer SHA-256
`e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`,
identical to builds 37–63; update-installs over them).
`classes.dex` byte-identical to builds 61/62/63.

## The conviction (rig-proven, DiagLogDownloadsTest)

Build 63's sink was driven against a fake MediaStore Downloads
provider that models the real provider's INSERT
UNIQUIFICATION — a colliding display name is silently renamed
to `name (1).ext` — the behaviour the Aurora rig's provider
never modelled and build 63's own rig never exercised (its
writer thread had zero coverage against any provider). Against
build 63's sink: a fresh insert lands canonical, and a healthy
existing canonical file is appended to — but a **stale
canonical row** (this app owns the row; its backing file is
gone — the state left by deleting the file outside the app, a
media cleanup, or an MTP/USB deletion) strands the whole
session: the resolve walk cannot open the row and leaves it in
place; the fallback insert collides with the row's name and
the provider renames it to `lumiya-debug-log (1).txt`; the
rename reconciliation re-checks the canonical name, finds only
the same unopenable row, and accepts the renamed entry. The
log existed — under a name nobody was told to open — and every
step was swallowed, so the failure was invisible from the
phone. (Reproduced exactly: the scenario's assertion failed
with `resolved=lumiya-debug-log (1).txt`.)

## The fix (each piece adopted from the Aurora Downloads logger)

- The resolve walk **deletes a canonical row it cannot open**
  before inserting (Aurora deletes a reused entry that refuses
  to open, before any write — nothing is lost), so the insert
  takes the canonical name.
- Inserts use `MediaStore.Downloads.EXTERNAL_CONTENT_URI` and
  drop the `IS_PENDING` put/update (Aurora uses neither).
- Open failures are **counted**: build 63's `openStream`
  swallowed its own failures uncounted, so the 5-failure latch
  could never trip on a resolution failure and the writer
  retried resolution in a hot loop for the whole session. The
  latch is now real and bounded.
- A latched-off file side is **retried at the next session
  start** (no permanent latch).
- **Eager open**: `DiagLog.openSession()` is called from
  `WorldViewActivity.onResume`; the sink opens when a 3D
  session starts and writes its `DIAGLOG` header plus a
  `DIAGLOG SESSION build=64` line immediately — any session
  leaves the file proving the logger lived, even if no probe
  fires.

Residual, named honestly: a *foreign* same-named file (on disk,
no row this app can see — e.g. one written by an earlier
different-package diag build) still forces the provider to
rename our insert; no in-app mechanism can claim that name.
The log then lands in the renamed sibling, and its first line
(`DIAGLOG file=Downloads/<actual name> …`) names the file it
landed in. If Downloads ever shows `lumiya-debug-log (1).txt`,
that is the log.

Rig: `DiagLogDownloadsTest` — 6 scenarios against the fake
provider (fresh insert, stale row, healthy append, foreign
file, refused insert bounded + retried, eager open with no
probe lines), all pass. Full boards at build 61–63's signature;
shape board fully green including `GeomProbeTest` (6) and the
animesh fence suites. Full evidence: the "missing log" section
appended to `build63-notes.md`, and `build64-notes.md`, in
`~/workspace/lumiya-rebuild-work/`.
