package com.lumiyaviewer.lumiya.res.executors;

import kotlin.Metadata;

/* JADX INFO: compiled from: Startable.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/res/executors/Startable;", "", "start", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface Startable {
    void start();

    /* BUILD 9.105: start() threw before the producer took
     * ownership. The executor frees its slot and calls this
     * so the request completes (ordinary failure) instead
     * of stranding in requestMap with holders waiting
     * forever. Default: nothing to complete. */
    default void onStartFailed(Throwable t) {
    }

    /* BUILD 9.107 F3: gate poll asks waiting requests
     * whether their demand has gone stale (hint expired,
     * not selected, past bound); stale ones are removed
     * without starting and completed as the ordinary
     * failure via onStaleDemand, freeing standing for
     * live demand. Default: never stale. */
    default boolean isStaleDemand() {
        return false;
    }

    default void onStaleDemand() {
    }

    /* BUILD 9.206: while the memory decode pause is
     * engaged (9.205), the gate admits only requests
     * that say so here -- HUD/selected-flagged Prim
     * textures (TexturePriorityHints) -- capped at
     * StartingExecutor.PAUSED_CAP9206 concurrent per
     * gate, so an on-screen HUD finishes loading
     * instead of sitting flat pink/grey for as long
     * as the crowd holds the pause latched. World/
     * far work stays paused. Default: never. */
    default boolean admitWhilePaused9206() {
        return false;
    }
}
