package com.lumiyaviewer.lumiya.databinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsoluteLayout;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.SafeDrawerLayout;
import com.lumiyaviewer.lumiya.ui.render.ChatPanelView;
import com.lumiyaviewer.lumiya.ui.render.GesturePanelView;
import com.lumiyaviewer.lumiya.ui.render.InsetColoringLayout;
import com.lumiyaviewer.lumiya.ui.render.VolumePanelView;
import com.lumiyaviewer.lumiya.ui.render.WornItemsPanelView;
import com.lumiyaviewer.lumiya.ui.voice.VoiceStatusView;

/* JADX INFO: loaded from: classes19.dex */
public final class WorldViewBinding implements ViewBinding {
    public final LinearLayout animSyncButtonsLayout;
    public final ImageView avatarIconView;
    public final LinearLayout bottomButtonControlsLayout;
    public final ImageButton buttonAnimSync;
    public final ImageButton buttonTextureRefresh;
    public final ImageButton buttonCamOff;
    public final ImageButton buttonCamOn;
    public final Button buttonCamReset;
    public final Button buttonCamSave;
    public final ImageButton buttonChat;
    public final ImageButton buttonFlyDownward;
    public final ImageButton buttonFlyUpward;
    public final ImageButton buttonGestures;
    public final ImageButton buttonGroundSit;
    public final Button buttonHud;
    public final ImageButton buttonMoveBackward;
    public final ImageButton buttonMoveForward;
    public final ImageButton buttonRunToggle;
    public final ImageButton buttonStandUp;
    public final ImageButton buttonStopFlying;
    public final ImageButton buttonTurnLeft;
    public final ImageButton buttonTurnRight;
    public final ImageButton buttonVolume;
    public final ChatPanelView chatPanelView;
    public final LinearLayout chatsOverlayLayout;
    public final FrameLayout details;
    public final AbsoluteLayout dragPointerLayout;
    public final ImageView dragPointerView;
    public final SafeDrawerLayout drawerLayout;
    public final LinearLayout flyButtonsLayout;
    public final GesturePanelView gesturePanelView;
    public final InsetColoringLayout insetsBackground;
    public final ListView leftDrawer;
    public final LinearLayout moveButtonsLayout;
    public final ImageButton objectChatButton;
    public final LinearLayout objectControlsPanel;
    public final ImageButton objectInventoryButton;
    public final ImageButton objectMoreButton;
    public final TextView objectNameTextView;
    public final ImageButton objectPayButton;
    public final View objectPopupLeftSpacer;
    public final FrameLayout objectPopupsContainer;
    public final ImageButton objectSitButton;
    public final ImageButton objectStandButton;
    public final ImageButton objectTouchButton;
    private final FrameLayout rootView;
    public final Toolbar toolbar;
    public final LinearLayout topButtonsRow;
    public final VoiceStatusView voiceStatusView3d;
    public final VolumePanelView volumePanelView;
    public final FrameLayout worldOverlaysContainer;
    public final LinearLayout worldOverlaysLayout;
    public final FrameLayout worldViewHolder;
    public final LinearLayout worldViewOverlays;
    public final View worldViewTouchReceiver;
    public final WornItemsPanelView wornItemsPanelView;

    private WorldViewBinding(FrameLayout rootView, LinearLayout animSyncButtonsLayout, ImageView avatarIconView, LinearLayout bottomButtonControlsLayout, ImageButton buttonAnimSync, ImageButton buttonTextureRefresh, ImageButton buttonCamOff, ImageButton buttonCamOn, Button buttonCamReset, Button buttonCamSave, ImageButton buttonChat, ImageButton buttonFlyDownward, ImageButton buttonFlyUpward, ImageButton buttonGestures, ImageButton buttonGroundSit, Button buttonHud, ImageButton buttonMoveBackward, ImageButton buttonMoveForward, ImageButton buttonRunToggle, ImageButton buttonStandUp, ImageButton buttonStopFlying, ImageButton buttonTurnLeft, ImageButton buttonTurnRight, ImageButton buttonVolume, ChatPanelView chatPanelView, LinearLayout chatsOverlayLayout, FrameLayout details, AbsoluteLayout dragPointerLayout, ImageView dragPointerView, SafeDrawerLayout drawerLayout, LinearLayout flyButtonsLayout, GesturePanelView gesturePanelView, InsetColoringLayout insetsBackground, ListView leftDrawer, LinearLayout moveButtonsLayout, ImageButton objectChatButton, LinearLayout objectControlsPanel, ImageButton objectInventoryButton, ImageButton objectMoreButton, TextView objectNameTextView, ImageButton objectPayButton, View objectPopupLeftSpacer, FrameLayout objectPopupsContainer, ImageButton objectSitButton, ImageButton objectStandButton, ImageButton objectTouchButton, Toolbar toolbar, LinearLayout topButtonsRow, VoiceStatusView voiceStatusView3d, VolumePanelView volumePanelView, FrameLayout worldOverlaysContainer, LinearLayout worldOverlaysLayout, FrameLayout worldViewHolder, LinearLayout worldViewOverlays, View worldViewTouchReceiver, WornItemsPanelView wornItemsPanelView) {
        this.rootView = rootView;
        this.animSyncButtonsLayout = animSyncButtonsLayout;
        this.avatarIconView = avatarIconView;
        this.bottomButtonControlsLayout = bottomButtonControlsLayout;
        this.buttonAnimSync = buttonAnimSync;
        this.buttonTextureRefresh = buttonTextureRefresh;
        this.buttonCamOff = buttonCamOff;
        this.buttonCamOn = buttonCamOn;
        this.buttonCamReset = buttonCamReset;
        this.buttonCamSave = buttonCamSave;
        this.buttonChat = buttonChat;
        this.buttonFlyDownward = buttonFlyDownward;
        this.buttonFlyUpward = buttonFlyUpward;
        this.buttonGestures = buttonGestures;
        this.buttonGroundSit = buttonGroundSit;
        this.buttonHud = buttonHud;
        this.buttonMoveBackward = buttonMoveBackward;
        this.buttonMoveForward = buttonMoveForward;
        this.buttonRunToggle = buttonRunToggle;
        this.buttonStandUp = buttonStandUp;
        this.buttonStopFlying = buttonStopFlying;
        this.buttonTurnLeft = buttonTurnLeft;
        this.buttonTurnRight = buttonTurnRight;
        this.buttonVolume = buttonVolume;
        this.chatPanelView = chatPanelView;
        this.chatsOverlayLayout = chatsOverlayLayout;
        this.details = details;
        this.dragPointerLayout = dragPointerLayout;
        this.dragPointerView = dragPointerView;
        this.drawerLayout = drawerLayout;
        this.flyButtonsLayout = flyButtonsLayout;
        this.gesturePanelView = gesturePanelView;
        this.insetsBackground = insetsBackground;
        this.leftDrawer = leftDrawer;
        this.moveButtonsLayout = moveButtonsLayout;
        this.objectChatButton = objectChatButton;
        this.objectControlsPanel = objectControlsPanel;
        this.objectInventoryButton = objectInventoryButton;
        this.objectMoreButton = objectMoreButton;
        this.objectNameTextView = objectNameTextView;
        this.objectPayButton = objectPayButton;
        this.objectPopupLeftSpacer = objectPopupLeftSpacer;
        this.objectPopupsContainer = objectPopupsContainer;
        this.objectSitButton = objectSitButton;
        this.objectStandButton = objectStandButton;
        this.objectTouchButton = objectTouchButton;
        this.toolbar = toolbar;
        this.topButtonsRow = topButtonsRow;
        this.voiceStatusView3d = voiceStatusView3d;
        this.volumePanelView = volumePanelView;
        this.worldOverlaysContainer = worldOverlaysContainer;
        this.worldOverlaysLayout = worldOverlaysLayout;
        this.worldViewHolder = worldViewHolder;
        this.worldViewOverlays = worldViewOverlays;
        this.worldViewTouchReceiver = worldViewTouchReceiver;
        this.wornItemsPanelView = wornItemsPanelView;
    }

    @Override // androidx.viewbinding.ViewBinding
    public FrameLayout getRoot() {
        return this.rootView;
    }

    public static WorldViewBinding inflate(LayoutInflater inflater) {
        return inflate(inflater, null, false);
    }

    public static WorldViewBinding inflate(LayoutInflater inflater, ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(R.layout.world_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }
        return bind(root);
    }

    public static WorldViewBinding bind(View rootView) {
        int id = R.id.anim_sync_buttons_layout;
        LinearLayout animSyncButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.anim_sync_buttons_layout);
        if (animSyncButtonsLayout != null) {
            id = R.id.avatarIconView;
            ImageView avatarIconView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.avatarIconView);
            if (avatarIconView != null) {
                id = R.id.bottom_button_controls_layout;
                LinearLayout bottomButtonControlsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.bottom_button_controls_layout);
                if (bottomButtonControlsLayout != null) {
                    id = R.id.button_anim_sync;
                    ImageButton buttonAnimSync = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_anim_sync);
                    if (buttonAnimSync != null) {
                        id = R.id.button_texture_refresh;
                        ImageButton buttonTextureRefresh = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_texture_refresh);
                        if (buttonTextureRefresh != null) {
                        id = R.id.button_cam_off;
                        ImageButton buttonCamOff = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_cam_off);
                        if (buttonCamOff != null) {
                            id = R.id.button_cam_on;
                            ImageButton buttonCamOn = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_cam_on);
                            if (buttonCamOn != null) {
                                id = R.id.button_cam_reset;
                                Button buttonCamReset = (Button) ViewBindings.findChildViewById(rootView, R.id.button_cam_reset);
                                if (buttonCamReset != null) {
                                id = R.id.button_cam_save;
                                Button buttonCamSave = (Button) ViewBindings.findChildViewById(rootView, R.id.button_cam_save);
                                if (buttonCamSave != null) {
                                id = R.id.button_chat;
                                ImageButton buttonChat = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_chat);
                                if (buttonChat != null) {
                                    id = R.id.button_fly_downward;
                                    ImageButton buttonFlyDownward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_fly_downward);
                                    if (buttonFlyDownward != null) {
                                        id = R.id.button_fly_upward;
                                        ImageButton buttonFlyUpward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_fly_upward);
                                        if (buttonFlyUpward != null) {
                                            id = R.id.button_gestures;
                                            ImageButton buttonGestures = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_gestures);
                                            if (buttonGestures != null) {
                                                id = R.id.button_ground_sit;
                                                ImageButton buttonGroundSit = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_ground_sit);
                                                if (buttonGroundSit != null) {
                                                    id = R.id.button_hud;
                                                    Button buttonHud = (Button) ViewBindings.findChildViewById(rootView, R.id.button_hud);
                                                    if (buttonHud != null) {
                                                        id = R.id.button_move_backward;
                                                        ImageButton buttonMoveBackward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_move_backward);
                                                        if (buttonMoveBackward != null) {
                                                            id = R.id.button_move_forward;
                                                            ImageButton buttonMoveForward = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_move_forward);
                                                            if (buttonMoveForward != null) {
                                                                id = R.id.button_run_toggle;
                                                                ImageButton buttonRunToggle = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_run_toggle);
                                                                if (buttonRunToggle != null) {
                                                                id = R.id.button_stand_up;
                                                                ImageButton buttonStandUp = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_stand_up);
                                                                if (buttonStandUp != null) {
                                                                    id = R.id.button_stop_flying;
                                                                    ImageButton buttonStopFlying = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_stop_flying);
                                                                    if (buttonStopFlying != null) {
                                                                        id = R.id.button_turn_left;
                                                                        ImageButton buttonTurnLeft = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_turn_left);
                                                                        if (buttonTurnLeft != null) {
                                                                            id = R.id.button_turn_right;
                                                                            ImageButton buttonTurnRight = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_turn_right);
                                                                            if (buttonTurnRight != null) {
                                                                                id = R.id.button_volume;
                                                                                ImageButton buttonVolume = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.button_volume);
                                                                                if (buttonVolume != null) {
                                                                                    id = R.id.chat_panel_view;
                                                                                    ChatPanelView chatPanelView = (ChatPanelView) ViewBindings.findChildViewById(rootView, R.id.chat_panel_view);
                                                                                    if (chatPanelView != null) {
                                                                                        id = R.id.chats_overlay_layout;
                                                                                        LinearLayout chatsOverlayLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.chats_overlay_layout);
                                                                                        if (chatsOverlayLayout != null) {
                                                                                            id = R.id.details;
                                                                                            FrameLayout details = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.details);
                                                                                            if (details != null) {
                                                                                                id = R.id.drag_pointer_layout;
                                                                                                AbsoluteLayout dragPointerLayout = (AbsoluteLayout) ViewBindings.findChildViewById(rootView, R.id.drag_pointer_layout);
                                                                                                if (dragPointerLayout != null) {
                                                                                                    id = R.id.drag_pointer_view;
                                                                                                    ImageView dragPointerView = (ImageView) ViewBindings.findChildViewById(rootView, R.id.drag_pointer_view);
                                                                                                    if (dragPointerView != null) {
                                                                                                        id = R.id.drawer_layout;
                                                                                                        SafeDrawerLayout drawerLayout = (SafeDrawerLayout) ViewBindings.findChildViewById(rootView, R.id.drawer_layout);
                                                                                                        if (drawerLayout != null) {
                                                                                                            id = R.id.fly_buttons_layout;
                                                                                                            LinearLayout flyButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.fly_buttons_layout);
                                                                                                            if (flyButtonsLayout != null) {
                                                                                                                id = R.id.gesture_panel_view;
                                                                                                                GesturePanelView gesturePanelView = (GesturePanelView) ViewBindings.findChildViewById(rootView, R.id.gesture_panel_view);
                                                                                                                if (gesturePanelView != null) {
                                                                                                                    id = R.id.insets_background;
                                                                                                                    InsetColoringLayout insetsBackground = (InsetColoringLayout) ViewBindings.findChildViewById(rootView, R.id.insets_background);
                                                                                                                    if (insetsBackground != null) {
                                                                                                                        id = R.id.left_drawer;
                                                                                                                        ListView leftDrawer = (ListView) ViewBindings.findChildViewById(rootView, R.id.left_drawer);
                                                                                                                        if (leftDrawer != null) {
                                                                                                                            id = R.id.move_buttons_layout;
                                                                                                                            LinearLayout moveButtonsLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.move_buttons_layout);
                                                                                                                            if (moveButtonsLayout != null) {
                                                                                                                                id = R.id.object_chat_button;
                                                                                                                                ImageButton objectChatButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_chat_button);
                                                                                                                                if (objectChatButton != null) {
                                                                                                                                    id = R.id.object_controls_panel;
                                                                                                                                    LinearLayout objectControlsPanel = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.object_controls_panel);
                                                                                                                                    if (objectControlsPanel != null) {
                                                                                                                                        id = R.id.object_inventory_button;
                                                                                                                                        ImageButton objectInventoryButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_inventory_button);
                                                                                                                                        if (objectInventoryButton != null) {
                                                                                                                                        id = R.id.object_more_button;
                                                                                                                                        ImageButton objectMoreButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_more_button);
                                                                                                                                        if (objectMoreButton != null) {
                                                                                                                                            id = R.id.objectNameTextView;
                                                                                                                                            TextView objectNameTextView = (TextView) ViewBindings.findChildViewById(rootView, R.id.objectNameTextView);
                                                                                                                                            if (objectNameTextView != null) {
                                                                                                                                                id = R.id.object_pay_button;
                                                                                                                                                ImageButton objectPayButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_pay_button);
                                                                                                                                                if (objectPayButton != null) {
                                                                                                                                                    id = R.id.object_popup_left_spacer;
                                                                                                                                                    View objectPopupLeftSpacer = ViewBindings.findChildViewById(rootView, R.id.object_popup_left_spacer);
                                                                                                                                                    if (objectPopupLeftSpacer != null) {
                                                                                                                                                        id = R.id.object_popups_container;
                                                                                                                                                        FrameLayout objectPopupsContainer = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.object_popups_container);
                                                                                                                                                        if (objectPopupsContainer != null) {
                                                                                                                                                            id = R.id.object_sit_button;
                                                                                                                                                            ImageButton objectSitButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_sit_button);
                                                                                                                                                            if (objectSitButton != null) {
                                                                                                                                                                id = R.id.object_stand_button;
                                                                                                                                                                ImageButton objectStandButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_stand_button);
                                                                                                                                                                if (objectStandButton != null) {
                                                                                                                                                                    id = R.id.object_touch_button;
                                                                                                                                                                    ImageButton objectTouchButton = (ImageButton) ViewBindings.findChildViewById(rootView, R.id.object_touch_button);
                                                                                                                                                                    if (objectTouchButton != null) {
                                                                                                                                                                        id = R.id.toolbar;
                                                                                                                                                                        Toolbar toolbar = (Toolbar) ViewBindings.findChildViewById(rootView, R.id.toolbar);
                                                                                                                                                                        if (toolbar != null) {
                                                                                                                                                                            id = R.id.top_buttons_row;
                                                                                                                                                                            LinearLayout topButtonsRow = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.top_buttons_row);
                                                                                                                                                                            if (topButtonsRow != null) {
                                                                                                                                                                                id = R.id.voice_status_view_3d;
                                                                                                                                                                                VoiceStatusView voiceStatusView3d = (VoiceStatusView) ViewBindings.findChildViewById(rootView, R.id.voice_status_view_3d);
                                                                                                                                                                                if (voiceStatusView3d != null) {
                                                                                                                                                                                    id = R.id.volume_panel_view;
                                                                                                                                                                                    VolumePanelView volumePanelView = (VolumePanelView) ViewBindings.findChildViewById(rootView, R.id.volume_panel_view);
                                                                                                                                                                                    if (volumePanelView != null) {
                                                                                                                                                                                        id = R.id.world_overlays_container;
                                                                                                                                                                                        FrameLayout worldOverlaysContainer = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.world_overlays_container);
                                                                                                                                                                                        if (worldOverlaysContainer != null) {
                                                                                                                                                                                            id = R.id.world_overlays_layout;
                                                                                                                                                                                            LinearLayout worldOverlaysLayout = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.world_overlays_layout);
                                                                                                                                                                                            if (worldOverlaysLayout != null) {
                                                                                                                                                                                                id = R.id.world_view_holder;
                                                                                                                                                                                                FrameLayout worldViewHolder = (FrameLayout) ViewBindings.findChildViewById(rootView, R.id.world_view_holder);
                                                                                                                                                                                                if (worldViewHolder != null) {
                                                                                                                                                                                                    id = R.id.world_view_overlays;
                                                                                                                                                                                                    LinearLayout worldViewOverlays = (LinearLayout) ViewBindings.findChildViewById(rootView, R.id.world_view_overlays);
                                                                                                                                                                                                    if (worldViewOverlays != null) {
                                                                                                                                                                                                        id = R.id.world_view_touch_receiver;
                                                                                                                                                                                                        View worldViewTouchReceiver = ViewBindings.findChildViewById(rootView, R.id.world_view_touch_receiver);
                                                                                                                                                                                                        if (worldViewTouchReceiver != null) {
                                                                                                                                                                                                            id = R.id.worn_items_panel_view;
                                                                                                                                                                                                            WornItemsPanelView wornItemsPanelView = (WornItemsPanelView) ViewBindings.findChildViewById(rootView, R.id.worn_items_panel_view);
                                                                                                                                                                                                            if (wornItemsPanelView != null) {
                                                                                                                                                                                                            return new WorldViewBinding((FrameLayout) rootView, animSyncButtonsLayout, avatarIconView, bottomButtonControlsLayout, buttonAnimSync, buttonTextureRefresh, buttonCamOff, buttonCamOn, buttonCamReset, buttonCamSave, buttonChat, buttonFlyDownward, buttonFlyUpward, buttonGestures, buttonGroundSit, buttonHud, buttonMoveBackward, buttonMoveForward, buttonRunToggle, buttonStandUp, buttonStopFlying, buttonTurnLeft, buttonTurnRight, buttonVolume, chatPanelView, chatsOverlayLayout, details, dragPointerLayout, dragPointerView, drawerLayout, flyButtonsLayout, gesturePanelView, insetsBackground, leftDrawer, moveButtonsLayout, objectChatButton, objectControlsPanel, objectInventoryButton, objectMoreButton, objectNameTextView, objectPayButton, objectPopupLeftSpacer, objectPopupsContainer, objectSitButton, objectStandButton, objectTouchButton, toolbar, topButtonsRow, voiceStatusView3d, volumePanelView, worldOverlaysContainer, worldOverlaysLayout, worldViewHolder, worldViewOverlays, worldViewTouchReceiver, wornItemsPanelView);
                                                                                                                                                                                                            }
                                                                                                                                                                                                        }
                                                                                                                                                                                                        }
                                                                                                                                                                                                        }
                                                                                                                                                                                                    }
                                                                                                                                                                                                }
                                                                                                                                                                                            }
                                                                                                                                                                                        }
                                                                                                                                                                                    }
                                                                                                                                                                                }
                                                                                                                                                                            }
                                                                                                                                                                        }
                                                                                                                                                                    }
                                                                                                                                                                }
                                                                                                                                                            }
                                                                                                                                                        }
                                                                                                                                                    }
                                                                                                                                                }
                                                                                                                                            }
                                                                                                                                        }
                                                                                                                                    }
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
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
