package com.lumiyaviewer.lumiya.ui.render;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/* BUILD 9.108: floating chat bubble dedup (Nessa screenshot:
 * the same "Bunny Belmont: looks Nana it kitty" bubble twice).
 * Duplicate delivery can arrive as the same ChatMessageEvent
 * twice (double listener registration / activity recreation)
 * or as two DB rows for one wire message (new row ID, same
 * sender + text moments apart). The old overlay map was keyed
 * by row ID only and a second "new" event created a second
 * TextView, orphaning the first (never stale-removed).
 *
 * tryAcquire returns true once per message: same row ID is
 * always a duplicate while retained; same sender+text inside
 * WINDOW_MS is a duplicate delivery. Distinct text, distinct
 * sender, or a repeat after the window still shows. Pure
 * Java so the rig can pin it. */
public final class ChatBubbleDedup {
    public static final long WINDOW_MS = 4000L;
    private static final long RETAIN_MS = 60000L;
    private static final int MAX_ENTRIES = 256;

    private final Map<String, Long> seen =
            new LinkedHashMap<String, Long>();
    private int suppressed;

    public synchronized boolean tryAcquire(long messageId,
            String sender, String text, long nowMs) {
        prune(nowMs);
        String idKey = messageId > 0 ? "id:" + messageId : null;
        String bodyKey = "body:" + (sender == null ? "" : sender)
                + "\n" + (text == null ? "" : text);
        if (idKey != null && seen.containsKey(idKey)) {
            suppressed++;
            return false;
        }
        Long bodyAt = seen.get(bodyKey);
        if (bodyAt != null && nowMs - bodyAt.longValue() <= WINDOW_MS) {
            suppressed++;
            return false;
        }
        if (idKey != null) {
            seen.put(idKey, Long.valueOf(nowMs));
        }
        seen.put(bodyKey, Long.valueOf(nowMs));
        return true;
    }

    public synchronized int suppressedCount() {
        return suppressed;
    }

    public synchronized void clear() {
        seen.clear();
    }

    private void prune(long nowMs) {
        Iterator<Map.Entry<String, Long>> it =
                seen.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> e = it.next();
            if (nowMs - e.getValue().longValue() > RETAIN_MS
                    || seen.size() > MAX_ENTRIES) {
                it.remove();
            } else {
                break;
            }
        }
    }
}
