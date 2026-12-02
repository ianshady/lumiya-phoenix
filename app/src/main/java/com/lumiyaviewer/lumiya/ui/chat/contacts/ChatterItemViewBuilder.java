package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.TypingIndicatorView;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ChatterItemViewBuilder.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u000b\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J,\u0010\u0014\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u0006H\u0016J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\u0010\u0010\u001e\u001a\u00020\u001d2\u0006\u0010\u0007\u001a\u00020\u0006H\u0016J\u0010\u0010\u001f\u001a\u00020\u001d2\u0006\u0010\u0003\u001a\u00020\u0004H\u0016J\u0012\u0010 \u001a\u00020\u001d2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0016J\u0012\u0010!\u001a\u00020\u001d2\b\u0010\u000b\u001a\u0004\u0018\u00010\nH\u0016J\u0018\u0010\"\u001a\u00020\u001d2\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u0006H\u0016J\u001a\u0010#\u001a\u00020\u001d2\u0006\u0010$\u001a\u00020\u000e2\b\u0010\u0011\u001a\u0004\u0018\u00010\nH\u0016J\u0010\u0010%\u001a\u00020\u001d2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010&\u001a\u00020\u001d2\u0006\u0010\u0012\u001a\u00020\u0010H\u0016J\u0010\u0010'\u001a\u00020\u001d2\u0006\u0010\u0013\u001a\u00020\u0006H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ChatterItemViewBuilder;", "", "()V", "distance", "", "distanceSet", "", "isActiveGroup", "isOnline", "label", "", "lastMessage", "onlineVisible", "thumbnailChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "thumbnailDefaultIcon", "", "thumbnailLabel", "unreadCount", "voiceActive", "getView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "view", "viewGroup", "Landroid/view/ViewGroup;", "z", "reset", "", "setActiveGroup", "setDistance", "setLabel", "setLastMessage", "setOnlineStatusIcon", "setThumbnailChatterID", ChatterFragment.CHATTER_ID_KEY, "setThumbnailDefaultIcon", "setUnreadCount", "setVoiceActive", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterItemViewBuilder {
    private float distance;
    private boolean distanceSet;
    private boolean isActiveGroup;
    private boolean isOnline;
    private String label;
    private String lastMessage;
    private boolean onlineVisible;
    private ChatterID thumbnailChatterID;
    private int thumbnailDefaultIcon;
    private String thumbnailLabel;
    private int unreadCount;
    private boolean voiceActive;

    public ChatterItemViewBuilder() {
        reset();
    }

    public View getView(LayoutInflater layoutInflater, View view, ViewGroup viewGroup, boolean z) {
        int i;
        String string;
        int i2;
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        int i3 = R.id.userDistanceInlineTextView;
        View view2 = (view == null || view.getId() != R.id.contactListItemLayout) ? null : view;
        View inflate = view2 == null ? layoutInflater.inflate(R.layout.contact_list_item, viewGroup, false) : view2;
        if (inflate != null) {
            View viewFindViewById = inflate.findViewById(R.id.userNameTextView);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(this.label);
            View findViewById = inflate.findViewById(R.id.onlineUserIcon);
            if (findViewById != null) {
                if (this.onlineVisible) {
                    findViewById.setVisibility(0);
                } else {
                    findViewById.setVisibility(8);
                }
            }
            View findViewById2 = inflate.findViewById(R.id.activeVoiceIcon);
            if (findViewById2 != null) {
                if (this.voiceActive) {
                    i2 = 0;
                } else {
                    i2 = 8;
                }
                findViewById2.setVisibility(i2);
            }
            View viewFindViewById2 = inflate.findViewById(z ? R.id.userDistanceInlineTextView : R.id.userDistanceTextView);
            TextView textView = viewFindViewById2 instanceof TextView ? (TextView) viewFindViewById2 : null;
            if (textView != null) {
                if (this.distanceSet) {
                    StringBuilder sb = new StringBuilder();
                    if (this.distance >= 9.5f) {
                        string = Integer.toString(Math.round(this.distance));
                    } else {
                        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                        string = String.format("%.1f", Arrays.copyOf(new Object[]{Float.valueOf(this.distance)}, 1));
                        Intrinsics.checkNotNullExpressionValue(string, "format(...)");
                    }
                    textView.setText(sb.append(string).append(" m").toString());
                    if (this.distance > 20.0f) {
                        textView.setTypeface(Typeface.create(textView.getTypeface(), 0));
                    } else {
                        textView.setTypeface(textView.getTypeface(), 1);
                    }
                    textView.setVisibility(0);
                } else {
                    textView.setText((CharSequence) null);
                    textView.setVisibility(z ? 8 : 4);
                }
            }
            if (z) {
                i3 = R.id.userDistanceTextView;
            }
            View findViewById3 = inflate.findViewById(i3);
            if (findViewById3 != null) {
                findViewById3.setVisibility(8);
            }
            View viewFindViewById3 = inflate.findViewById(R.id.unreadCountTextView);
            TextView textView2 = viewFindViewById3 instanceof TextView ? (TextView) viewFindViewById3 : null;
            if (textView2 != null) {
                textView2.setText(Integer.toString(this.unreadCount));
                if (this.unreadCount != 0) {
                    textView2.setVisibility(0);
                } else {
                    textView2.setVisibility(8);
                }
            }
            View viewFindViewById4 = inflate.findViewById(R.id.lastMessageText);
            TextView textView3 = viewFindViewById4 instanceof TextView ? (TextView) viewFindViewById4 : null;
            if (textView3 != null) {
                if (this.lastMessage != null) {
                    textView3.setText(this.lastMessage);
                    textView3.setVisibility(0);
                } else {
                    textView3.setVisibility(8);
                }
            }
            View findViewById4 = inflate.findViewById(R.id.activeGroupIcon);
            if (findViewById4 != null) {
                if (this.isActiveGroup) {
                    i = 0;
                } else {
                    i = 8;
                }
                findViewById4.setVisibility(i);
            }
            View viewFindViewById5 = inflate.findViewById(R.id.userPicView);
            ChatterPicView chatterPicView = viewFindViewById5 instanceof ChatterPicView ? (ChatterPicView) viewFindViewById5 : null;
            if (chatterPicView != null) {
                chatterPicView.setDefaultIcon(this.thumbnailDefaultIcon, false);
                chatterPicView.setChatterID(this.thumbnailChatterID, this.thumbnailLabel);
                chatterPicView.setVisibility((this.thumbnailChatterID == null && this.thumbnailDefaultIcon == -1) ? 8 : 0);
            }
            View viewFindViewById6 = inflate.findViewById(R.id.typing_indicator);
            TypingIndicatorView typingIndicatorView = viewFindViewById6 instanceof TypingIndicatorView ? (TypingIndicatorView) viewFindViewById6 : null;
            if (typingIndicatorView != null) {
                typingIndicatorView.setChatterID(this.thumbnailChatterID);
            }
        }
        return inflate;
    }

    public void reset() {
        this.label = null;
        this.onlineVisible = false;
        this.distanceSet = false;
        this.unreadCount = 0;
        this.lastMessage = null;
        this.isActiveGroup = false;
        this.thumbnailChatterID = null;
        this.thumbnailLabel = null;
        this.thumbnailDefaultIcon = -1;
        this.voiceActive = false;
    }

    public void setActiveGroup(boolean isActiveGroup) {
        this.isActiveGroup = isActiveGroup;
    }

    public void setDistance(float distance) {
        if (Float.isNaN(distance)) {
            this.distanceSet = false;
        } else {
            this.distanceSet = true;
            this.distance = distance;
        }
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setOnlineStatusIcon(boolean onlineVisible, boolean isOnline) {
        this.onlineVisible = onlineVisible;
        this.isOnline = isOnline;
    }

    public void setThumbnailChatterID(ChatterID chatterID, String thumbnailLabel) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.thumbnailChatterID = chatterID;
        this.thumbnailLabel = thumbnailLabel;
    }

    public void setThumbnailDefaultIcon(int thumbnailDefaultIcon) {
        this.thumbnailDefaultIcon = thumbnailDefaultIcon;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    public void setVoiceActive(boolean voiceActive) {
        this.voiceActive = voiceActive;
    }
}
