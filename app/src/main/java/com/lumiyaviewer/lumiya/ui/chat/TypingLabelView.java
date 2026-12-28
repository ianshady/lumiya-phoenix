package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import com.lumiyaviewer.lumiya.slproto.chat.Typing9171;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;

import java.util.Collections;

/* BUILD 9.171: clear who-is-typing label above the
 * chat input. Replaces reliance on the tiny
 * 24x12dp typing icon (kept in the layouts) for
 * 1:1 IM, and shows nearby-chat typists by name
 * for the local chatter. Polls Typing9171 once a
 * second while attached so expiry clears the
 * label even when a stop notification is lost.
 * Group/conference typing is not distinguished by
 * the current routing and shows nothing rather
 * than guessing. Fail-open: any error hides the
 * label and never touches chat send/receive. */
public final class TypingLabelView extends TextView {
    private ChatterID chatterID;
    private final Handler handler =
            new Handler(Looper.getMainLooper());
    private boolean polling;
    private String shownText = "";

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh9171();
            if (polling) {
                handler.postDelayed(this, 1000L);
            }
        }
    };

    public TypingLabelView(Context context) {
        super(context);
        int pad = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8f,
                getResources().getDisplayMetrics());
        setPadding(pad, pad / 2, pad, pad / 2);
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        setTextColor(Color.WHITE);
        setBackgroundColor(0xCC3A3A3A);
        setVisibility(View.GONE);
    }

    public void setChatterID(ChatterID chatterID) {
        this.chatterID = chatterID;
        refresh9171();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!polling) {
            polling = true;
            handler.post(tick);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        polling = false;
        handler.removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    private void refresh9171() {
        try {
            String text = "";
            long now = System.currentTimeMillis();
            if (chatterID instanceof
                    ChatterID.ChatterIDLocal) {
                text = Typing9171.labelFor9171(
                        Typing9171.localNames9171(now));
            } else if (chatterID instanceof
                    ChatterID.ChatterIDUser) {
                java.util.UUID uuid =
                        ((ChatterID.ChatterIDUser)
                                chatterID).getUuid();
                if (Typing9171.imTyping9171(uuid, now)) {
                    String name =
                            Typing9171.imName9171(uuid);
                    text = Typing9171.labelFor9171(
                            Collections.singletonList(
                                    name.isEmpty()
                                            ? "Typing"
                                            : name));
                    if (name.isEmpty()) {
                        text = "Typing\u2026";
                    }
                }
            }
            if (!text.equals(shownText)) {
                shownText = text;
                setText(text);
                setVisibility(text.isEmpty()
                        ? View.GONE : View.VISIBLE);
                if (!text.isEmpty()) {
                    Typing9171.indicatorShown9171++;
                }
            }
        } catch (Throwable t) {
            setVisibility(View.GONE);
        }
    }
}
