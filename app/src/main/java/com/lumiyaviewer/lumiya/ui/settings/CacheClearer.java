package com.lumiyaviewer.lumiya.ui.settings;

import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.utils.FileUtils;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/* BUILD 9.75: split cache + chat backup seams.
 * Pure/testable helpers; SettingsFragment owns dialogs,
 * executors and Android storage. */
public final class CacheClearer {
    public enum Kind { TEXTURE, CHAT, INVENTORY, BACKUP, LEGACY, MEMORY }

    private CacheClearer() {}

    public static Kind kindForKey(String key) {
        if ("clear_cache_texture".equals(key)) return Kind.TEXTURE;
        if ("clear_cache_chat".equals(key)) return Kind.CHAT;
        if ("clear_cache_inventory".equals(key)) return Kind.INVENTORY;
        if ("backup_chat".equals(key)) return Kind.BACKUP;
        if ("clear_memory_now".equals(key)) return Kind.MEMORY;
        return Kind.LEGACY;
    }

    /* Texture disk scope only. Deliberately excludes
     * mesh/, database/, world_sounds/, screenshots/ and
     * profile pictures: clearing textures must not delete
     * chat, inventory, friends or settings data. */
    public static List<File> textureDirs(List<File> bases) {
        List<File> out = new ArrayList<File>();
        if (bases == null) return out;
        String[] names = {"tex2", "textures", "bitmaps", "baker"};
        for (File base : bases) {
            if (base == null) continue;
            for (String name : names) out.add(new File(base, name));
        }
        return out;
    }

    public interface CancelCheck { boolean isCancelled(); }

    public static int clearTextureDisk(List<File> bases,
            CancelCheck cancel) {
        int cleared = 0;
        for (File dir : textureDirs(bases)) {
            if (cancel != null && cancel.isCancelled()) break;
            if (dir.isDirectory()) {
                FileUtils.clearFolder(dir);
                cleared++;
            }
        }
        return cleared;
    }

    public static String sanitizeFileName(String name) {
        if (name == null) return "chat-backup";
        String s = name.replaceAll("[^A-Za-z0-9._-]+", "_")
                .replaceAll("^_+|_+$", "");
        return s.length() == 0 ? "chat-backup" : s;
    }

    public static String typeName(int type) {
        switch (type) {
            case 0: return "Local chat";
            case 1: return "IM";
            case 2: return "Group chat";
            case 3: return "Conference";
            default: return "Conversation";
        }
    }

    /* Human-readable backup of every conversation for one
     * account. Read-only: never marks Drive sync, never
     * deletes. Empty history still produces a valid file. */
    public static String formatBackup(List<ChatMessage> messages,
            List<Chatter> chatters, Map<UUID, String> names,
            String accountLabel, Date exportedAt) {
        Map<Long, Chatter> byId = new LinkedHashMap<Long, Chatter>();
        if (chatters != null) {
            for (Chatter c : chatters) {
                if (c != null && c.getId() != null) byId.put(c.getId(), c);
            }
        }
        Map<Long, List<ChatMessage>> grouped =
                new LinkedHashMap<Long, List<ChatMessage>>();
        if (messages != null) {
            for (ChatMessage m : messages) {
                if (m == null) continue;
                List<ChatMessage> list = grouped.get(m.getChatterID());
                if (list == null) {
                    list = new ArrayList<ChatMessage>();
                    grouped.put(m.getChatterID(), list);
                }
                list.add(m);
            }
        }
        SimpleDateFormat fmt = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.US);
        StringBuilder sb = new StringBuilder();
        sb.append("Lumiya Phoenix chat / IM backup\n");
        if (accountLabel != null && accountLabel.length() > 0) {
            sb.append("Account: ").append(accountLabel).append('\n');
        }
        sb.append("Exported: ")
          .append(fmt.format(exportedAt == null
                  ? new Date() : exportedAt)).append('\n');
        int total = 0;
        for (List<ChatMessage> l : grouped.values()) total += l.size();
        sb.append("Conversations: ").append(grouped.size())
          .append("  Messages: ").append(total).append("\n\n");
        if (total == 0) {
            sb.append("No chat or IM history stored for this account.\n");
            return sb.toString();
        }
        List<Long> ids = new ArrayList<Long>(grouped.keySet());
        Collections.sort(ids);
        for (Long id : ids) {
            List<ChatMessage> list = grouped.get(id);
            Collections.sort(list, new Comparator<ChatMessage>() {
                @Override public int compare(ChatMessage a, ChatMessage b) {
                    Date da = a.getTimestamp(), db = b.getTimestamp();
                    long ta = da == null ? 0 : da.getTime();
                    long tb = db == null ? 0 : db.getTime();
                    if (ta != tb) return ta < tb ? -1 : 1;
                    long ia = a.getId() == null ? 0 : a.getId();
                    long ib = b.getId() == null ? 0 : b.getId();
                    return ia < ib ? -1 : (ia > ib ? 1 : 0);
                }
            });
            Chatter c = byId.get(id);
            String title = null;
            if (c != null && c.getUuid() != null && names != null) {
                title = names.get(c.getUuid());
            }
            sb.append("==== ");
            sb.append(c == null ? "Conversation" : typeName(c.getType()));
            if (title != null && title.length() > 0) {
                sb.append(" - ").append(title);
            }
            if (c != null && c.getUuid() != null) {
                sb.append(" (").append(c.getUuid()).append(')');
            }
            sb.append(" ====\n");
            for (ChatMessage m : list) {
                Date when = m.getOrigTimestamp() != null
                        ? m.getOrigTimestamp() : m.getTimestamp();
                sb.append('[')
                  .append(when == null ? "unknown time" : fmt.format(when))
                  .append("] ");
                String sender = m.getSenderName();
                if (sender == null || sender.length() == 0) {
                    sender = m.getSenderLegacyName();
                }
                if ((sender == null || sender.length() == 0)
                        && m.getSenderUUID() != null && names != null) {
                    sender = names.get(m.getSenderUUID());
                }
                if (sender == null || sender.length() == 0) {
                    sender = m.getObjectName();
                }
                if (sender != null && sender.length() > 0) {
                    sb.append(sender).append(": ");
                }
                if (Boolean.TRUE.equals(m.getIsOffline())) {
                    sb.append("(offline) ");
                }
                String text = m.getMessageText();
                if (text != null) sb.append(text);
                if (m.getItemName() != null
                        && m.getItemName().length() > 0) {
                    if (text != null && text.length() > 0) sb.append(' ');
                    sb.append("[item: ").append(m.getItemName())
                      .append(']');
                }
                sb.append('\n');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
