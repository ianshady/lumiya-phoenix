package com.lumiyaviewer.lumiya.slproto.assets;

import kotlin.text.KtTextDefaults;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLGesture.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u000b\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\r\b\u0016\u0018\u0000 \u001f2\u00020\u0001:\u0007\u001d\u001e\u001f !\"#B\u0005¢\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\bR\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u001a\u0010\u000f\u001a\u00020\u0004X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0006\"\u0004\b\u0011\u0010\bR\u001a\u0010\u0012\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\f\"\u0004\b\u0014\u0010\u000eR\u0017\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00170\u0016¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u001a\u0010\u001a\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\f\"\u0004\b\u001c\u0010\u000e¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "", "()V", "key", "", "getKey", "()I", "setKey", "(I)V", "layoutName", "", "getLayoutName", "()Ljava/lang/String;", "setLayoutName", "(Ljava/lang/String;)V", "mask", "getMask", "setMask", "replaceText", "getReplaceText", "setReplaceText", "steps", "", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "getSteps", "()Ljava/util/List;", "trigger", "getTrigger", "setTrigger", "AnimationStep", "ChatStep", "Companion", "LineReader", "SoundStep", "Step", "WaitStep", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLGesture {
    public static final int ANIM_FLAG_STOP = 1;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int GESTURE_VERSION = 2;
    private static final int MAX_STRING = 1024;
    public static final int TYPE_ANIMATION = 0;
    public static final int TYPE_CHAT = 2;
    public static final int TYPE_SOUND = 1;
    public static final int TYPE_WAIT = 3;
    public static final int WAIT_FLAG_ALL_ANIMS = 2;
    public static final int WAIT_FLAG_KEY_RELEASE = 4;
    public static final int WAIT_FLAG_TIME = 1;
    private static volatile String lastFailureHead;
    private int key;
    private int mask;
    private String trigger = "";
    private String replaceText = "";
    private final List<Step> steps = new ArrayList();
    private String layoutName = "";

    public final String getTrigger() {
        return this.trigger;
    }

    public final void setTrigger(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.trigger = str;
    }

    public final String getReplaceText() {
        return this.replaceText;
    }

    public final void setReplaceText(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.replaceText = str;
    }

    public final int getMask() {
        return this.mask;
    }

    public final void setMask(int i) {
        this.mask = i;
    }

    public final int getKey() {
        return this.key;
    }

    public final void setKey(int i) {
        this.key = i;
    }

    public final List<Step> getSteps() {
        return this.steps;
    }

    public final String getLayoutName() {
        return this.layoutName;
    }

    public final void setLayoutName(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        this.layoutName = str;
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "", "type", "", "(I)V", "getType", "()I", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class Step {
        private final int type;

        public Step(int type) {
            this.type = type;
        }

        public final int getType() {
            return this.type;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001f\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u000f\u001a\u00020\u00108F¢\u0006\u0006\u001a\u0004\b\u000f\u0010\u0011¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$AnimationStep;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "assetID", "Ljava/util/UUID;", "animName", "", "flags", "", "(Ljava/util/UUID;Ljava/lang/String;I)V", "getAnimName", "()Ljava/lang/String;", "getAssetID", "()Ljava/util/UUID;", "getFlags", "()I", "isStop", "", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnimationStep extends Step {
        private final String animName;
        private final UUID assetID;
        private final int flags;

        public final UUID getAssetID() {
            return this.assetID;
        }

        public final String getAnimName() {
            return this.animName;
        }

        public final int getFlags() {
            return this.flags;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AnimationStep(UUID assetID, String animName, int flags) {
            super(0);
            Intrinsics.checkNotNullParameter(animName, "animName");
            this.assetID = assetID;
            this.animName = animName;
            this.flags = flags;
        }

        public final boolean isStop() {
            return (this.flags & 1) != 0;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\b\u0018\u00002\u00020\u0001B\u001f\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$SoundStep;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "assetID", "Ljava/util/UUID;", "soundName", "", "flags", "", "(Ljava/util/UUID;Ljava/lang/String;I)V", "getAssetID", "()Ljava/util/UUID;", "getFlags", "()I", "getSoundName", "()Ljava/lang/String;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class SoundStep extends Step {
        private final UUID assetID;
        private final int flags;
        private final String soundName;

        public final UUID getAssetID() {
            return this.assetID;
        }

        public final String getSoundName() {
            return this.soundName;
        }

        public final int getFlags() {
            return this.flags;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SoundStep(UUID assetID, String soundName, int flags) {
            super(1);
            Intrinsics.checkNotNullParameter(soundName, "soundName");
            this.assetID = assetID;
            this.soundName = soundName;
            this.flags = flags;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$ChatStep;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "chatText", "", "flags", "", "(Ljava/lang/String;I)V", "getChatText", "()Ljava/lang/String;", "getFlags", "()I", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ChatStep extends Step {
        private final String chatText;
        private final int flags;

        public final String getChatText() {
            return this.chatText;
        }

        public final int getFlags() {
            return this.flags;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public ChatStep(String chatText, int flags) {
            super(2);
            Intrinsics.checkNotNullParameter(chatText, "chatText");
            this.chatText = chatText;
            this.flags = flags;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u000b\u001a\u00020\f8F¢\u0006\u0006\u001a\u0004\b\r\u0010\u000e¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$WaitStep;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "seconds", "", "flags", "", "(FI)V", "getFlags", "()I", "getSeconds", "()F", "waitsForAnimations", "", "getWaitsForAnimations", "()Z", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class WaitStep extends Step {
        private final int flags;
        private final float seconds;

        public final float getSeconds() {
            return this.seconds;
        }

        public final int getFlags() {
            return this.flags;
        }

        public WaitStep(float seconds, int flags) {
            super(3);
            this.seconds = seconds;
            this.flags = flags;
        }

        public final boolean getWaitsForAnimations() {
            return (this.flags & 2) != 0;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u0000 \u00112\u00020\u0001:\u0001\u0011B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\n\u001a\u00020\u000bJ\u0006\u0010\f\u001a\u00020\u0006J\u0006\u0010\r\u001a\u00020\tJ\u0006\u0010\u000e\u001a\u00020\u0006J\u0006\u0010\u000f\u001a\u00020\u0010R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$LineReader;", "", "data", "", "([B)V", "index", "", "lines", "", "", "nextFloat", "", "nextInt", "nextLine", "nextU8", "nextUUID", "Ljava/util/UUID;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class LineReader {
        private int index;
        private final List<String> lines;
        private static final Regex INT_PREFIX = new Regex("^[+-]?\\d+");
        private static final Regex FLOAT_PREFIX = new Regex("^[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?");
        private static final Regex WHITESPACE = new Regex("\\s+");

        /* JADX WARN: Code duplicated, block: B:19:0x005f  */
        public LineReader(byte[] data) {
            byte[] body;
            List<String> listDropLast;
            Intrinsics.checkNotNullParameter(data, "data");
            if (data.length >= 3 && data[0] == -17 && data[1] == -69 && data[2] == -65) {
                body = ArraysKt.copyOfRange(data, 3, data.length);
            } else {
                body = data;
            }
            List<String> listSplit$default = KtTextDefaults.split$default((CharSequence) new String(body, Charsets.UTF_8), new char[]{'\n'}, false, 0, 6, (Object) null);
            if (listSplit$default.isEmpty()) {
                listDropLast = listSplit$default;
            } else {
                if (((CharSequence) CollectionsKt.last((List) listSplit$default)).length() == 0) {
                    listDropLast = CollectionsKt.dropLast(listSplit$default, 1);
                } else {
                    listDropLast = listSplit$default;
                }
            }
            this.lines = listDropLast;
        }

        public final String nextLine() {
            if (this.index >= this.lines.size()) {
                throw new IndexOutOfBoundsException("gesture line past end");
            }
            List<String> list = this.lines;
            int i = this.index;
            this.index = i + 1;
            return StringsKt.removeSuffix(list.get(i), (CharSequence) "\r");
        }

        public final int nextInt() {
            String line = StringsKt.trim((CharSequence) nextLine()).toString();
            MatchResult match = INT_PREFIX.find(line, 0);
            if (match == null) {
                throw new NumberFormatException("gesture int line: " + line);
            }
            return (int) Long.parseLong(match.getValue());
        }

        public final int nextU8() {
            return nextInt() & 255;
        }

        public final float nextFloat() {
            String line = StringsKt.trim((CharSequence) nextLine()).toString();
            MatchResult match = FLOAT_PREFIX.find(line, 0);
            if (match == null) {
                throw new NumberFormatException("gesture float line: " + line);
            }
            return Float.parseFloat(match.getValue());
        }

        public final UUID nextUUID() {
            String token = (String) CollectionsKt.first((List) WHITESPACE.split(StringsKt.trim((CharSequence) nextLine()).toString(), 0));
            UUID uuidFromString = UUID.fromString(token);
            Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
            return uuidFromString;
        }
    }

    /* JADX INFO: compiled from: SLGesture.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\u0015H\u0002J\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u00172\u0006\u0010\u0014\u001a\u00020\u0015J\u0012\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\u0012\u0010\u001c\u001a\u0004\u0018\u00010\u00172\u0006\u0010\u0014\u001a\u00020\u0015H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\"\u0010\u0010\u001a\u0004\u0018\u00010\u000f2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000f@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Companion;", "", "()V", "ANIM_FLAG_STOP", "", "GESTURE_VERSION", "MAX_STRING", "TYPE_ANIMATION", "TYPE_CHAT", "TYPE_SOUND", "TYPE_WAIT", "WAIT_FLAG_ALL_ANIMS", "WAIT_FLAG_KEY_RELEASE", "WAIT_FLAG_TIME", "<set-?>", "", "lastFailureHead", "getLastFailureHead", "()Ljava/lang/String;", "escapeHead", "data", "", "parse", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture;", "readStep", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$Step;", "reader", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLGesture$LineReader;", "tryParse", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final String getLastFailureHead() {
            return SLGesture.lastFailureHead;
        }

        public final SLGesture parse(byte[] data) {
            Intrinsics.checkNotNullParameter(data, "data");
            SLGesture result = tryParse(data);
            SLGesture.lastFailureHead = result == null ? escapeHead(data) : null;
            return result;
        }

        private final String escapeHead(byte[] data) {
            StringBuilder sb = new StringBuilder();
            int count = Math.min(data.length, 48);
            for (int i = 0; i < count; i++) {
                int b = data[i] & 255;
                if (b == 13) {
                    sb.append("\\r");
                } else if (b == 10) {
                    sb.append("\\n");
                } else {
                    boolean z = false;
                    if (32 <= b && b < 127) {
                        z = true;
                    }
                    if (z) {
                        sb.append((char) b);
                    } else {
                        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                        String str = String.format("\\x%02X", Arrays.copyOf(new Object[]{Integer.valueOf(b)}, 1));
                        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                        sb.append(str);
                    }
                }
            }
            String string = sb.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            return string;
        }

        private final SLGesture tryParse(byte[] data) {
            int stepCount;
            try {
                LineReader reader = new LineReader(data);
                if (reader.nextInt() != 2) {
                    return null;
                }
                SLGesture gesture = new SLGesture();
                gesture.setKey(reader.nextU8());
                gesture.setMask(reader.nextInt());
                gesture.setTrigger(reader.nextLine());
                gesture.setReplaceText(reader.nextLine());
                if (gesture.getTrigger().length() > 1024 || gesture.getReplaceText().length() > 1024 || (stepCount = reader.nextInt()) < 0) {
                    return null;
                }
                for (int i = 0; i < stepCount; i++) {
                    Step step = SLGesture.INSTANCE.readStep(reader);
                    if (step == null) {
                        return null;
                    }
                    gesture.getSteps().add(step);
                }
                gesture.setLayoutName("ascii");
                return gesture;
            } catch (Throwable th) {
                return null;
            }
        }

        private final Step readStep(LineReader reader) {
            switch (reader.nextInt()) {
                case 0:
                    String name = StringsKt.removeSuffix(reader.nextLine(), (CharSequence) "\r");
                    UUID assetID = reader.nextUUID();
                    int flags = reader.nextInt();
                    return name.length() <= 1024 ? new AnimationStep(assetID, name, flags) : null;
                case 1:
                    String name2 = reader.nextLine();
                    UUID assetID2 = reader.nextUUID();
                    int flags2 = reader.nextInt();
                    return name2.length() <= 1024 ? new SoundStep(assetID2, name2, flags2) : null;
                case 2:
                    String text = reader.nextLine();
                    int flags3 = reader.nextInt();
                    return text.length() <= 1024 ? new ChatStep(text, flags3) : null;
                case 3:
                    float seconds = reader.nextFloat();
                    int flags4 = reader.nextInt();
                    return new WaitStep(seconds, flags4);
                default:
                    return null;
            }
        }
    }
}
