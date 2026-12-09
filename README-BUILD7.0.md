# Lumiya Phoenix — build 7.0 (TEST build, not published)

Build 7.0 is build 6.9 plus **one** change: the voice listener
bridge whose absence killed voice chat in every build through
6.9 (and in the original APK). Test build for Nessa's device
verdict; **not published**.

- Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
  **128**, versionName **"7.0"**, test keystore (signer
  SHA-256 `e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`,
  identical to builds 37–6.9); update-installs over 6.9.

## The change (voice service layer only)

`voice-receive-audit.md` convicted the dead link:
`WebRTCVoiceClient.login()` reports success only to a registered
`WebRTCVoiceClientListener`, and nothing ever registered one —
`setListener`, `UserManager.setVoiceLoggedIn` and
`SLVoice.onVoiceLoggedIn` all had **zero** invoke sites in the
6.9 dex (and in the original APK). So voice logged in silently,
`SLVoice` never received the client, and every channel-join
entry point early-returned forever.

Build 7.0 adds `GridConnectionService.VoiceListenerBridge` and
registers it in `connectToWebRTC` before `login()`:

- `onVoiceLoggedIn(client, loggedIn)` →
  `userManager.setVoiceLoggedIn(loggedIn)` (the pool `SLVoice`
  subscribes to), and forwards to the active circuit's
  `SLVoice.onVoiceLoggedIn(client, loggedIn)` — the circuit is
  resolved at callback time, null-safe throughout;
- `onVoiceChannelStatus(status)` → forwarded to the same
  `SLVoice.onVoiceChannelStatus`.

Nothing else in the voice stack changes: caps provisioning,
`WebRTCVoiceConnection`, SDP/ICE, the data channel and audio
routing are exactly as shipped in 6.9. `stopVoice`'s existing
`logout()` now unwinds both flags through the same bridge.
No diagnostic logging added (6.9 is the clean line).

## Proof

- Pipeline identity: the series-79 pipeline on the unmodified
  tree reproduced 6.9's shipped dexes bit-for-bit before the
  edit (`classes.dex` md5 `f30dde5f…`, `classes2.dex` md5
  `e83fd1e1…`).
- Rig: new `VoiceBridgeTest` (shape board, 2/2) drives the real
  bridge against a real `UserManager`, a real `SLAgentCircuit`
  + `SLVoice` and a real `WebRTCVoiceClient`: login(true) sets
  the pool, delivers the client to `SLVoice`, and
  `nearbyVoiceChatRequest` then executes `addChannel` — the
  join path that was unreachable; login(false) unwinds both.
- Dex census on the shipped APK: `setListener` 1,
  `setVoiceLoggedIn` 1, `SLVoice.onVoiceLoggedIn` 1,
  `SLVoice.onVoiceChannelStatus` 1 (all 0 in 6.9); controls
  unchanged (`login` 1, `setCredentials` 1,
  `nearbyVoiceChatRequest` 2, `connectChannel` 3, `startVoice` 1).
- Dex discipline: `classes.dex` byte-identical to 6.9;
  `classes2.dex` class set differs by exactly one added class,
  `GridConnectionService$VoiceListenerBridge`.
- Boards: shape board fully green (incl. the 45/46/51/53
  animesh fence and CavObjWorldSubmitTest); standard board
  exact baseline signature (only the four known asset-fixture
  suites fail, identically to 6.9).

Full record: `~/workspace/lumiya-rebuild-work/build7.0-notes.md`,
including the device acceptance protocol. Her verdict decides
whether hearing works on the live grid — the SDP/ICE exchange
in `WebRTCVoiceConnection` has never run against a real server
and 7.0's device trial is its first.
