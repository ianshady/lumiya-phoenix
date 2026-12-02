package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.TypingIndicatorView;

/* JADX INFO: loaded from: classes19.dex */
public final class ChatPanelBinding implements ViewBinding {
    public final CardView chatPanelCardView;
    public final ImageButton chatPanelClose;
    public final EditText chatPanelInput;
    public final RecyclerView chatPanelLog;
    public final ImageButton chatPanelMove;
    public final FloatingActionButton chatPanelScrollBottom;
    public final ImageButton chatPanelSend;
    public final TabLayout chatPanelTabs;
    public final TypingIndicatorView chatPanelTyping;
    private final CardView rootView;

    private ChatPanelBinding(CardView rootView, CardView chatPanelCardView, ImageButton chatPanelClose, EditText chatPanelInput, RecyclerView chatPanelLog, ImageButton chatPanelMove, FloatingActionButton chatPanelScrollBottom, ImageButton chatPanelSend, TabLayout chatPanelTabs, TypingIndicatorView chatPanelTyping) {
        this.rootView = rootView;
        this.chatPanelCardView = chatPanelCardView;
        this.chatPanelClose = chatPanelClose;
        this.chatPanelInput = chatPanelInput;
        this.chatPanelLog = chatPanelLog;
        this.chatPanelMove = chatPanelMove;
        this.chatPanelScrollBottom = chatPanelScrollBottom;
        this.chatPanelSend = chatPanelSend;
        this.chatPanelTabs = chatPanelTabs;
        this.chatPanelTyping = chatPanelTyping;
    }

    @Override // androidx.viewbinding.ViewBinding
    public CardView getRoot() {
        return this.rootView;
    }

    public static ChatPanelBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static ChatPanelBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.chat_panel, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static ChatPanelBinding bind(View rootView) {
        CardView chatPanelCardView = (CardView) rootView;
        int id = R.id.chat_panel_close;
        ImageButton chatPanelClose = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.chat_panel_close);
        if (chatPanelClose != null) {
            id = R.id.chat_panel_input;
            EditText chatPanelInput = (EditText) ViewBindings.findChildViewById(rootView, R.id.chat_panel_input);
            if (chatPanelInput != null) {
                id = R.id.chat_panel_log;
                RecyclerView chatPanelLog = (RecyclerView) ViewBindings.findChildViewById(rootView, R.id.chat_panel_log);
                if (chatPanelLog != null) {
                    id = R.id.chat_panel_move;
                    ImageButton chatPanelMove = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.chat_panel_move);
                    if (chatPanelMove != null) {
                        id = R.id.chat_panel_scroll_bottom;
                        FloatingActionButton chatPanelScrollBottom = (FloatingActionButton) ViewBindings.findChildViewById(rootView, R.id.chat_panel_scroll_bottom);
                        if (chatPanelScrollBottom != null) {
                            id = R.id.chat_panel_send;
                            ImageButton chatPanelSend = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.chat_panel_send);
                            if (chatPanelSend != null) {
                                id = R.id.chat_panel_tabs;
                                TabLayout chatPanelTabs = (TabLayout) ViewBindings.findChildViewById(rootView, R.id.chat_panel_tabs);
                                if (chatPanelTabs != null) {
                                    TypingIndicatorView chatPanelTyping = (TypingIndicatorView) ViewBindings.findChildViewById(rootView, R.id.chat_panel_typing);
                                    if (chatPanelTyping == null) {
                                        id = R.id.chat_panel_typing;
                                    } else {
                                        return new ChatPanelBinding((CardView) rootView, chatPanelCardView, chatPanelClose, chatPanelInput, chatPanelLog, chatPanelMove, chatPanelScrollBottom, chatPanelSend, chatPanelTabs, chatPanelTyping);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
