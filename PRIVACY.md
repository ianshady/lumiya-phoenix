# Privacy Policy — Lumiya Phoenix

**Effective date:** December 21, 2026
**Developer:** ianshady (Lumiya Phoenix)
**Contact:** https://github.com/ianshady/lumiya-phoenix/issues

Lumiya Phoenix ("the app") is a third-party viewer for Second Life on
Android. This policy explains what data the app handles and what it does
not.

## What the app does not do

- The app does **not** collect personal data.
- The app contains **no analytics, advertising, or tracking** SDKs.
- The developer operates **no servers** and receives **no data** from the
  app — no account information, no usage statistics, no crash reports,
  no location.

## Data handled on your device

The following stays on your device, in the app's private storage:

- **Settings and preferences** (graphics, sound, media, and similar).
- **Cached content** downloaded from the Second Life grid (textures,
  meshes, sounds, and similar assets) to make the world load faster.
  Corrupt cache entries are re-downloaded (self-healing) and the oldest
  cached textures are recycled once the texture cache passes 768 MiB.
- **Saved login information**, only if you choose to save it. The saved
  login hash is encrypted with a key held in the Android Keystore and
  is excluded from cloud backup and device-to-device transfer, so it
  does not leave the device; on a new device you sign in again.
  (Backups made by versions before 9.71 may still contain the older
  unencrypted saved-login value until those backups rotate; changing
  your Second Life password invalidates it.)
- **Chat and IM history** stored locally for the chat screens. You can
  export it yourself with the chat/IM backup option, which writes a
  readable text file to your Downloads folder; the app does not upload
  it anywhere. Clearing the chat/IM cache deletes the local history.
- **Privacy settings** (proximity-alarm and higher-alert lists) are
  stored per account on the device.
- **Dev scan file**, only if you press the in-world Dev button: a
  read-only diagnostic scan of the selected object/avatar and rendering
  state is appended to `Downloads/Lumiya/lumiya-dev-scans.txt` on your
  device. It is never uploaded; you choose whether to share it.

You can remove all of this at any time by clearing the app's storage or
uninstalling the app.

## Data sent to Second Life

The app is a viewer: to log in and use Second Life, it connects directly
from your device to Linden Lab's Second Life grid. Your Second Life
username and password are sent **only to Linden Lab's login service**,
over an encrypted connection, for the purpose of signing you in. The
developer never sees or receives them.

Everything you do in-world — chat, instant messages, voice, inventory,
transactions, and your avatar's appearance and movements (including
your hover-height preference, sent to the grid as an AgentPreferences
update so other viewers place your avatar correctly) — is exchanged
with Linden Lab's servers and, where the virtual world works that way,
with other Second Life residents, exactly as with any Second Life
viewer. That data is governed by
[Linden Lab's Privacy Policy](https://www.lindenlab.com/privacy) and
[Terms of Service](https://www.lindenlab.com/tos), not by this policy.

## Voice

Voice chat uses Second Life's WebRTC voice service. When voice is
enabled, your microphone audio is transmitted to the voice service so
other residents in your channel can hear you. Voice is off until you
enable it, and the microphone is used only while voice is active.

## In-world web media

Objects and parcels in Second Life can display web content. When web
media is enabled, those pages are loaded by the app's web view directly
from the third-party sites the content points to. Those sites may see
your device's IP address and may set cookies, as with any web browser.
You can disable web media in the app's sound settings or in-world sound
panel.

## Permissions

The app requests only the permissions it needs to function as a viewer,
such as internet access, microphone access for voice (only when you use
voice), and notifications for messages and media playback.

## Children

Second Life is a service for adults. The app is not directed at children
and does not knowingly collect data from anyone.

## Changes to this policy

If this policy changes, the updated version will be published at this
same URL with a new effective date.

## Contact

Questions about this policy: open an issue at
https://github.com/ianshady/lumiya-phoenix/issues
