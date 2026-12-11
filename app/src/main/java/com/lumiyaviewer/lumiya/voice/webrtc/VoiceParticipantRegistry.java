package com.lumiyaviewer.lumiya.voice.webrtc;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BUILD 9.0-diag (voice-indicator-spec.md SS5.4): the
 * per-participant registry for the spatial (parcel/estate)
 * voice channel -- the state Firestorm's LLVoiceClient
 * participant map holds and Phoenix never kept: through
 * 8.9, joined/left were log-only in WebRTCVoiceClient and
 * the speaking energy was computed by the parser then
 * discarded, so nothing could answer "who is in the
 * channel, who is speaking, how loud" per avatar. The
 * overhead voice indicator (dot + speaking waves) reads
 * exactly those three questions.
 *
 * Membership IS map presence -- the direct equivalent of
 * the reference's participant map and of its
 * getVoiceEnabled(id) -> isParticipant(id) test. There is
 * no separate in-channel flag.
 *
 * Owned by WebRTCVoiceClient, which feeds it from the
 * parser callbacks behind the spatial gate
 * (VoiceChannelInfo.getIsSpatial() -- Firestorm's
 * inProximalChannel test) and clears it at every spatial
 * teardown, so an entry can never outlive its session.
 *
 * Threading: writes arrive on data-channel / WebRTC
 * threads; the render thread only reads. ConcurrentHashMap
 * plus volatile fields; no locks, no allocation on the
 * read path. Plain Java (no Android or WebRTC deps) so
 * the rig can drive it directly.
 */
public final class VoiceParticipantRegistry {

    public static final class Participant {
        public volatile boolean speaking;
        /** Last p/128 level; meaningful while speaking,
         *  read as 0 when not speaking (the reference's
         *  getCurrentPower semantics live in the client's
         *  participantEnergy getter). */
        public volatile float energy;
        /** Any field update, ms (caller's clock). */
        public volatile long lastUpdateMs;
        /** Last speaking==true update, ms. */
        public volatile long lastSpeakingMs;
    }

    private final ConcurrentHashMap<UUID, Participant> map = new ConcurrentHashMap<>();

    /** Insert (or refresh) an entry: the participant is in
     *  the channel. */
    public void join(UUID id) {
        if (id == null) {
            return;
        }
        Participant p = map.get(id);
        if (p == null) {
            Participant fresh = new Participant();
            fresh.lastUpdateMs = System.currentTimeMillis();
            Participant raced = map.putIfAbsent(id, fresh);
            p = raced != null ? raced : fresh;
        } else {
            p.lastUpdateMs = System.currentTimeMillis();
        }
    }

    /** Remove an entry: the participant left. */
    public void leave(UUID id) {
        if (id == null) {
            return;
        }
        map.remove(id);
    }

    /** Speaking-state update; UPSERTS -- a speaking update
     *  for an unknown UUID creates the entry (a speaker is
     *  definitionally in the channel; covers a missed join,
     *  and the reference's participant map is created on
     *  demand the same way). */
    public void setSpeaking(UUID id, boolean speaking, float energy) {
        if (id == null) {
            return;
        }
        Participant p = map.get(id);
        if (p == null) {
            Participant fresh = new Participant();
            Participant raced = map.putIfAbsent(id, fresh);
            p = raced != null ? raced : fresh;
        }
        long now = System.currentTimeMillis();
        p.speaking = speaking;
        p.energy = speaking ? energy : 0.0f;
        p.lastUpdateMs = now;
        if (speaking) {
            p.lastSpeakingMs = now;
        }
    }

    public void clear() {
        map.clear();
    }

    /** The live entry, or null when not a participant. */
    public Participant get(UUID id) {
        return id != null ? map.get(id) : null;
    }

    public int size() {
        return map.size();
    }
}
