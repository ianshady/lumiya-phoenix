package com.lumiyaviewer.lumiya.slproto.users.manager;

import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: MyAvatarState.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\b&\u0018\u0000 \t2\u00020\u0001:\u0001\tB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0004H&J\b\u0010\u0006\u001a\u00020\u0004H&J\b\u0010\u0007\u001a\u00020\bH&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "", "()V", "hasHUDs", "", "isFlying", "isSitting", "sittingOn", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class MyAvatarState {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final MyAvatarState create(boolean z, int i, boolean z2, boolean z3) {
        return INSTANCE.create(z, i, z2, z3);
    }

    /* JADX INFO: renamed from: hasHUDs */
    public abstract boolean getHasHUDs();

    /* JADX INFO: renamed from: isFlying */
    public abstract boolean getIsFlying();

    /* JADX INFO: renamed from: isSitting */
    public abstract boolean getIsSittingValue();

    /* JADX INFO: renamed from: sittingOn */
    public abstract int getSittingOn();

    /* JADX INFO: compiled from: MyAvatarState.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u0006H\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "sitting", "", "sittingOn", "", "flying", "hasHUDs", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final MyAvatarState create(boolean sitting, int sittingOn, boolean flying, boolean hasHUDs) {
            return new AutoValue_MyAvatarState(sitting, sittingOn, flying, hasHUDs);
        }
    }
}
