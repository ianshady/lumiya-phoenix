package com.lumiyaviewer.lumiya.ui.render;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.opengl.Matrix;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.eventbus.Subscribe;
import com.google.common.util.concurrent.AtomicDouble;
import com.google.vr.cardboard.FullscreenMode;
import com.google.vr.sdk.base.AndroidCompat;
import com.google.vrtoolkit.cardboard.ScreenOnFlagHelper;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.databinding.CardboardControlsBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.render.HeadTransformCompat;
import com.lumiyaviewer.lumiya.render.WorldViewRenderer;
import com.lumiyaviewer.lumiya.render.glres.textures.GLExternalTexture;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatPermissionRequestEvent;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatScriptDialog;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatYesNoEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLDrawDistance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.voice.SLVoice;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.types.CameraParams;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ContactsFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.render.vr.VrEye;
import com.lumiyaviewer.lumiya.ui.render.vr.VrInputState;
import com.lumiyaviewer.lumiya.ui.render.vr.VrPose;
import com.lumiyaviewer.lumiya.ui.render.vr.VrRuntime;
import com.lumiyaviewer.lumiya.ui.render.vr.VrRuntimeSelector;
import com.lumiyaviewer.lumiya.ui.render.vr.VrSession;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChannelInfo;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.microedition.khronos.egl.EGLConfig;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CardboardActivity.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000ª\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b3\b\u0017\u0018\u0000 ë\u00012\u00020\u00012\u00020\u0002:\nê\u0001ë\u0001ì\u0001í\u0001î\u0001B\u0005¢\u0006\u0002\u0010\u0003J\u001c\u0010\u0082\u0001\u001a\u00020/2\u0011\u0010\u0083\u0001\u001a\f\u0012\u0007\b\u0001\u0012\u00030\u0085\u00010\u0084\u0001H\u0014J\n\u0010\u0086\u0001\u001a\u00030\u0087\u0001H\u0002J\u0013\u0010\u0088\u0001\u001a\u00020/2\b\u0010\u0089\u0001\u001a\u00030\u008a\u0001H\u0016J\b\u0010\u008b\u0001\u001a\u00030\u0087\u0001J\u0014\u0010\u008c\u0001\u001a\u00030\u0087\u00012\b\u0010\u008d\u0001\u001a\u00030\u008e\u0001H\u0002J\n\u0010\u008f\u0001\u001a\u00030\u0087\u0001H\u0002JQ\u0010\u0090\u0001\u001a\u0004\u0018\u0001062\u0007\u0010\u0091\u0001\u001a\u00020N2\u0007\u0010\u0092\u0001\u001a\u0002012\u0007\u0010\u0093\u0001\u001a\u0002012\u0007\u0010\u0094\u0001\u001a\u0002012\u0007\u0010\u0095\u0001\u001a\u0002012\u000e\u0010\u0096\u0001\u001a\t\u0012\u0004\u0012\u0002060\u0097\u00012\u0007\u0010\u0098\u0001\u001a\u00020dH\u0003J\t\u0010\u0099\u0001\u001a\u00020/H\u0014J\u001b\u0010\u009a\u0001\u001a\u00030\u0087\u00012\b\u0010\u009b\u0001\u001a\u00030\u009c\u00012\u0007\u0010\u009d\u0001\u001a\u00020)J\u0013\u0010\u009e\u0001\u001a\u00030\u0087\u00012\t\u0010\u009f\u0001\u001a\u0004\u0018\u00010WJ\u0012\u0010 \u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u000206H\u0002J\t\u0010¢\u0001\u001a\u00020/H\u0002J\u0015\u0010£\u0001\u001a\u00030\u0087\u00012\t\u0010¤\u0001\u001a\u0004\u0018\u00010\u000bH\u0002J\u001a\u0010¥\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\u001a\u0010¨\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\n\u0010©\u0001\u001a\u00030\u0087\u0001H\u0002J\b\u0010ª\u0001\u001a\u00030\u0087\u0001J\u0016\u0010«\u0001\u001a\u00030\u0087\u00012\n\u0010¬\u0001\u001a\u0005\u0018\u00010\u00ad\u0001H\u0014J\u0014\u0010®\u0001\u001a\u00030\u0087\u00012\b\u0010\u0017\u001a\u0004\u0018\u00010\u0019H\u0002J\n\u0010¯\u0001\u001a\u00030\u0087\u0001H\u0014J\u001a\u0010°\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\t\u0010±\u0001\u001a\u00020/H\u0014J\u0011\u0010²\u0001\u001a\u00030\u0087\u00012\u0007\u0010³\u0001\u001a\u00020/J\u001c\u0010´\u0001\u001a\u00030\u0087\u00012\u0007\u0010\u0092\u0001\u001a\u0002012\u0007\u0010\u0093\u0001\u001a\u000201H\u0003J\u001c\u0010µ\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001H\u0002J\u0013\u0010¶\u0001\u001a\u00030\u0087\u00012\u0007\u0010·\u0001\u001a\u00020GH\u0002J\u0011\u0010¸\u0001\u001a\u00030\u0087\u00012\u0007\u0010¹\u0001\u001a\u00020!J\u0016\u0010º\u0001\u001a\u00030\u0087\u00012\n\u0010»\u0001\u001a\u0005\u0018\u00010¼\u0001H\u0016J\b\u0010½\u0001\u001a\u00030\u0087\u0001J\b\u0010¾\u0001\u001a\u00030\u0087\u0001J\u001a\u0010¿\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\u0013\u0010À\u0001\u001a\u00030\u0087\u00012\u0007\u0010\u0092\u0001\u001a\u000201H\u0016J\b\u0010Á\u0001\u001a\u00030\u0087\u0001J\b\u0010Â\u0001\u001a\u00030\u0087\u0001J\n\u0010Ã\u0001\u001a\u00030\u0087\u0001H\u0014J\u0013\u0010Ä\u0001\u001a\u00030\u0087\u00012\u0007\u0010Å\u0001\u001a\u00020UH\u0002J\n\u0010Æ\u0001\u001a\u00030\u0087\u0001H\u0014J\u001a\u0010Ç\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\u0013\u0010È\u0001\u001a\u00030\u0087\u00012\u0007\u0010É\u0001\u001a\u00020fH\u0002J\b\u0010Ê\u0001\u001a\u00030\u0087\u0001J\u001a\u0010Ë\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\b\u0010Ì\u0001\u001a\u00030\u0087\u0001J\b\u0010Í\u0001\u001a\u00030\u0087\u0001J\n\u0010Î\u0001\u001a\u00030\u0087\u0001H\u0014J\n\u0010Ï\u0001\u001a\u00030\u0087\u0001H\u0014J\b\u0010Ð\u0001\u001a\u00030\u0087\u0001J\n\u0010Ñ\u0001\u001a\u00030\u0087\u0001H\u0002J\u0015\u0010Ò\u0001\u001a\u00030\u0087\u00012\t\u0010Ó\u0001\u001a\u0004\u0018\u00010\u001fH\u0002J\u0013\u0010Ô\u0001\u001a\u00030\u0087\u00012\u0007\u0010¡\u0001\u001a\u000206H\u0002J\u0015\u0010Õ\u0001\u001a\u00030\u0087\u00012\t\u0010Ö\u0001\u001a\u0004\u0018\u00010vH\u0002J\u001b\u0010×\u0001\u001a\u00030\u0087\u00012\t\u0010Ø\u0001\u001a\u0004\u0018\u00010/H\u0002¢\u0006\u0003\u0010Ù\u0001J\u001a\u0010Ú\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\u001c\u0010Û\u0001\u001a\u00020/2\b\u0010¦\u0001\u001a\u00030§\u00012\u0007\u0010³\u0001\u001a\u00020/H\u0002J\u0013\u0010Ü\u0001\u001a\u00030\u0087\u00012\u0007\u0010³\u0001\u001a\u00020/H\u0016J\b\u0010Ý\u0001\u001a\u00030\u0087\u0001J\u001a\u0010Þ\u0001\u001a\u00020/2\u0007\u0010¡\u0001\u001a\u0002062\b\u0010¦\u0001\u001a\u00030§\u0001J\u0011\u0010ß\u0001\u001a\u00030\u0087\u00012\u0007\u0010à\u0001\u001a\u00020\u0016J\u0011\u0010á\u0001\u001a\u00030\u0087\u00012\u0007\u0010â\u0001\u001a\u00020BJ\u0011\u0010ã\u0001\u001a\u00030\u0087\u00012\u0007\u0010Ó\u0001\u001a\u00020\u001fJ\u0013\u0010ä\u0001\u001a\u00030\u0087\u00012\u0007\u0010³\u0001\u001a\u00020/H\u0002J\n\u0010å\u0001\u001a\u00030\u0087\u0001H\u0002J\n\u0010æ\u0001\u001a\u00030\u0087\u0001H\u0002J\b\u0010ç\u0001\u001a\u00030\u0087\u0001J\n\u0010è\u0001\u001a\u00030\u0087\u0001H\u0002J\n\u0010é\u0001\u001a\u00030\u0087\u0001H\u0002R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00060\u0012R\u00020\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u00190\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u001a\u001a\u00020\u001b8BX\u0082\u0004¢\u0006\u0006\u001a\u0004\b\u001c\u0010\u001dR\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010 \u001a\n\u0012\u0006\u0012\u0004\u0018\u00010!0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\"\u001a\u0004\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010$\u001a\u0004\u0018\u00010%X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u00020'8\u0002X\u0083\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020+X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020-X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u000204X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u00105\u001a\u0004\u0018\u000106X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00107\u001a\u0004\u0018\u000106X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020:X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010;\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010>\u001a\u00020-X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020@X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020BX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020DX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010E\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010F\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020G0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010H\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010I\u001a\u00020JX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010K\u001a\u00020LX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010M\u001a\u0004\u0018\u00010NX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010O\u001a\u00020JX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010P\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020R0QX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010S\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010T\u001a\u0004\u0018\u00010UX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010V\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010W0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010X\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010Y\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010Z\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010[\u001a\u00020\\X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010]\u001a\u0004\u0018\u00010^X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010_\u001a\u0004\u0018\u00010`X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010a\u001a\u00020bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010c\u001a\u00020dX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010e\u001a\u000e\u0012\u0004\u0012\u000201\u0012\u0004\u0012\u00020f0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010g\u001a\u0004\u0018\u00010hX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010i\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010j\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010k\u001a\u0004\u0018\u00010'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010l\u001a\u00020mX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010n\u001a\b\u0012\u0004\u0012\u0002060oX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010p\u001a\u00020-X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010q\u001a\u0004\u0018\u00010rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010s\u001a\u00020-X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010t\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u001f0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010u\u001a\u000e\u0012\u0004\u0012\u00020\u001f\u0012\u0004\u0012\u00020v0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010w\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010x\u001a\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020/0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010y\u001a\u000201X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010z\u001a\u00020{X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010|\u001a\u0004\u0018\u00010}X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010~\u001a\u0004\u0018\u00010\u007fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0080\u0001\u001a\u00030\u0081\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006ï\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ObjectPopupsManager$ObjectPopupListener;", "()V", "activeScriptDialog", "Lcom/lumiyaviewer/lumiya/slproto/chat/SLChatScriptDialog;", "activeYesNoEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatYesNoEvent;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "avatarControl", "Ljava/util/concurrent/atomic/AtomicReference;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/CardboardControlsBinding;", "chatEventHandler", "Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ChatEventHandler;", "controllerConnectionState", "Ljava/util/concurrent/atomic/AtomicInteger;", "currentControlsPage", "Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ControlsPage;", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "dialogQuestionText", "Landroid/widget/TextView;", "getDialogQuestionText", "()Landroid/widget/TextView;", "dictationChatterID", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "externalTextureRef", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLExternalTexture;", "fadingTextViewLog", "Lcom/lumiyaviewer/lumiya/ui/render/FadingTextViewLog;", "fullscreenMode", "Lcom/google/vr/cardboard/FullscreenMode;", "handler", "Landroid/os/Handler;", "headAgentHeading", "", "hitPointLock", "", "hitPointUpdatePosted", "Ljava/util/concurrent/atomic/AtomicBoolean;", "hitPointValid", "", "hitPointX", "", "hitPointY", "hoverListener", "Lcom/lumiyaviewer/lumiya/ui/render/OnHoverListenerCompat;", "hoveringOverButton", "Landroid/view/View;", "hoveringPressedButton", "insideControls", "insideSince", "", "isResumed", "isSpeechFinished", "isWalking", "keypadActive", "keypadTurning", "Lcom/google/common/util/concurrent/AtomicDouble;", "lastSpeechRecognitionResults", "", "locationInWindow", "", "moveButtonsTop", "myAvatarState", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "neutralAgentHeading", "onDialogButtonClick", "Landroid/view/View$OnClickListener;", "onHoverListener", "Landroid/view/View$OnHoverListener;", "onScreenControlsLayout", "Landroid/view/ViewGroup;", "onVoiceCallButtonListener", "outsideTouchListeners", "Lcom/google/common/collect/ImmutableMap;", "Landroid/view/View$OnTouchListener;", "ownAvatarVisible", "pickedAvatarNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "pickedObject", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "postedHitPointX", "postedHitPointY", "primaryButtonsViewBottom", "recognitionListener", "Landroid/speech/RecognitionListener;", "renderSettings", "Lcom/lumiyaviewer/lumiya/ui/render/RenderSettings;", "renderer", "Lcom/lumiyaviewer/lumiya/render/WorldViewRenderer;", "screenOnFlagHelper", "Lcom/google/vrtoolkit/cardboard/ScreenOnFlagHelper;", "scrollableViewPoint", "Landroid/graphics/Point;", "selectedObjectProfile", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "speechRecognizer", "Landroid/speech/SpeechRecognizer;", "speechRmsMax", "speechRmsMin", "stateHandler", "stereoRenderer", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Renderer;", "touchActivatedButtons", "", "touchRequested", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "viewDrawPosted", "voiceActiveChatter", "voiceChatInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "voiceEnabled", "voiceLoggedIn", "voiceViewHeightAllowance", "vrInputListener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$InputListener;", "vrRuntime", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntime;", "vrSession", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "vrSessionListener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "acceptsDetailFragment", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "closeSpeechControls", "", "dispatchKeyEvent", "keyEvent", "Landroid/view/KeyEvent;", "draw2DUI", "drawExternalViews", "canvas", "Landroid/graphics/Canvas;", "drawViews", "findMatchingView", "viewGroup", "i", "i2", "i3", "i4", "predicate", "Lcom/google/common/base/Predicate;", "point", "handleBackPressed", "handleMoveControl", "moveControl", "Lcom/lumiyaviewer/lumiya/ui/render/MoveControl;", "f", "handlePickedObject", "objectIntersectInfo", "isViewScrollable", "view", "isVoiceLoggedIn", "onAgentCircuit", "sLAgentCircuit", "onAimControlsTouch", "motionEvent", "Landroid/view/MotionEvent;", "onCamButtonTouch", "onCardboardTrigger", "onChatButton", "onCreate", "bundle", "Landroid/os/Bundle;", "onCurrentLocationChanged", "onDestroy", "onDetailsOutsideTouch", "onDetailsStackEmpty", "onExternalButtonAction", "z", "onExternalTexturePointer", "onHover", "onMyAvatarState", "myAvatarStateData", "onNewExternalTexture", "gLExternalTexture", "onNewObjectPopup", "sLChatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "onNoButton", "onObjectChat", "onObjectControlsTouch", "onObjectPopupCountChanged", "onObjectSit", "onObjectTouch", "onPause", "onPickedAvatarNameUpdated", "chatterNameRetriever", "onResume", "onScriptDialogOutsideTouch", "onSelectedObjectProfile", "sLObjectProfileData", "onSpeakButton", "onSpeakControlsTouch", "onSpeechSendButton", "onStandUpButton", "onStart", "onStop", "onTouchButton", "onViewsInvalidated", "onVoiceActiveChatter", ChatterFragment.CHATTER_ID_KEY, "onVoiceCallButton", "onVoiceChatInfo", "voiceChatInfoData", "onVoiceLoginStatusChanged", "bool", "(Ljava/lang/Boolean;)V", "onVrTouch", "onVrTouchInternal", "onWindowFocusChanged", "onYesButton", "onYesNoOutsideTouch", "setControlsPage", "controlsPage", "showSpeechRecognitionError", "str", "startDictation", "startWalking", "stopWalking", "updateDrawingEnabled", "updateExternalTexturePointer", "updateObjectPanel", "updateVoiceIndication", "ChatEventHandler", "Companion", "ControlsPage", "VrInputListenerImpl", "WorldStereoRenderer", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CardboardActivity extends DetailsActivity implements ObjectPopupsManager.ObjectPopupListener {
    private static final int DEFAULT_FONT_SIZE_SP = 16;
    private static final int LISTVIEW_SCROLL_DURATION = 500;
    private static final int LISTVIEW_SCROLL_OFFSET = 100;
    private static final int RECYCLERVIEW_SCROLL_OFFSET = 100;
    private static final float VOICE_VIEW_HEIGHT_ALLOWANCE_DP = 60.0f;
    public static final String VR_MODE_TAG = "vrMode";
    private static final float controlDrawSizeFactor = 1.5f;
    private static final float controlSizeFactorX = 1.0f;
    private static final float controlSizeFactorY = 0.75f;
    private static final float crosshairSize = 0.1f;
    private SLChatScriptDialog activeScriptDialog;
    private SLChatYesNoEvent activeYesNoEvent;
    private final AtomicReference<SLAvatarControl> avatarControl;
    private CardboardControlsBinding binding;
    private final ChatEventHandler chatEventHandler;
    private volatile ControlsPage currentControlsPage;
    private ChatterID dictationChatterID;
    private FadingTextViewLog fadingTextViewLog;
    /* BUILD 9.108: chat EventBus registered once per resume. */
    private boolean chatHandlerRegistered9108;
    private FullscreenMode fullscreenMode;
    private final Handler handler;
    private volatile float headAgentHeading;
    private boolean hitPointValid;
    private int hitPointX;
    private int hitPointY;
    private final OnHoverListenerCompat hoverListener;
    private View hoveringOverButton;
    private View hoveringPressedButton;
    private volatile boolean insideControls;
    private long insideSince;
    private boolean isResumed;
    private boolean isSpeechFinished;
    private volatile boolean isWalking;
    private String lastSpeechRecognitionResults;
    private final int[] locationInWindow;
    private int moveButtonsTop;
    private volatile float neutralAgentHeading;
    private final View.OnClickListener onDialogButtonClick;
    private final View.OnHoverListener onHoverListener;
    private ViewGroup onScreenControlsLayout;
    private final View.OnClickListener onVoiceCallButtonListener;
    private final ImmutableMap<ControlsPage, View.OnTouchListener> outsideTouchListeners;
    private volatile boolean ownAvatarVisible;
    private ChatterNameRetriever pickedAvatarNameRetriever;
    private final AtomicReference<ObjectIntersectInfo> pickedObject;
    private int postedHitPointX;
    private int postedHitPointY;
    private int primaryButtonsViewBottom;
    private final RecognitionListener recognitionListener;
    private RenderSettings renderSettings;
    private WorldViewRenderer renderer;
    private Point scrollableViewPoint;
    private final SubscriptionData<Integer, SLObjectProfileData> selectedObjectProfile;
    private SpeechRecognizer speechRecognizer;
    private float speechRmsMax;
    private float speechRmsMin;
    private Handler stateHandler;
    private final Set<View> touchActivatedButtons;
    private final AtomicBoolean touchRequested;
    private UserManager userManager;
    private boolean voiceEnabled;
    private int voiceViewHeightAllowance;
    private final VrSession.InputListener vrInputListener;
    private VrRuntime vrRuntime;
    private VrSession vrSession;
    private final VrSession.Listener vrSessionListener;
    private static final int[] dialogButtonIds = {R.id.buttonDialog1, R.id.buttonDialog2, R.id.buttonDialog3, R.id.buttonDialog4, R.id.buttonDialog5, R.id.buttonDialog6, R.id.buttonDialog7, R.id.buttonDialog8, R.id.buttonDialog9, R.id.buttonDialog10, R.id.buttonDialog11, R.id.buttonDialog12};
    private final ScreenOnFlagHelper screenOnFlagHelper = new ScreenOnFlagHelper(this);
    private final VrSession.Renderer stereoRenderer = new WorldStereoRenderer();
    private final AtomicBoolean viewDrawPosted = new AtomicBoolean(false);
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda12
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.agentCircuit$lambda$0(CardboardActivity.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, MyAvatarState> myAvatarState = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda18
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.myAvatarState$lambda$1(CardboardActivity.this, (MyAvatarState) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, Boolean> voiceLoggedIn = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda19
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.voiceLoggedIn$lambda$2(CardboardActivity.this, ((Boolean) obj).booleanValue());
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda20
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.currentLocationInfo$lambda$3(CardboardActivity.this, (CurrentLocationInfo) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, ChatterID> voiceActiveChatter = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda21
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.voiceActiveChatter$lambda$4(CardboardActivity.this, (ChatterID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<ChatterID, VoiceChatInfo> voiceChatInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda23
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            CardboardActivity.voiceChatInfo$lambda$5(CardboardActivity.this, (VoiceChatInfo) obj);
        }
    }, null, 4, null);
    private final AtomicReference<GLExternalTexture> externalTextureRef = new AtomicReference<>(null);
    private final AtomicBoolean hitPointUpdatePosted = new AtomicBoolean(false);
    private final Object hitPointLock = new Object();
    private final AtomicBoolean keypadActive = new AtomicBoolean(false);
    private final AtomicDouble keypadTurning = new AtomicDouble(0.0d);
    private final AtomicInteger controllerConnectionState = new AtomicInteger(0);

    /* JADX INFO: compiled from: CardboardActivity.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[MoveControl.values().length];
            try {
                iArr[MoveControl.Backward.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[MoveControl.Forward.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[MoveControl.Left.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                iArr[MoveControl.Right.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public CardboardActivity() {
        ImmutableMap<ControlsPage, View.OnTouchListener> immutableMapOf = ImmutableMap.of(ControlsPage.pageSpeech, new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda24
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.outsideTouchListeners$lambda$6(CardboardActivity.this, view, motionEvent);
            }
        }, ControlsPage.pageObject, new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda25
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.outsideTouchListeners$lambda$7(CardboardActivity.this, view, motionEvent);
            }
        }, ControlsPage.pageScriptDialog, new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda26
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.outsideTouchListeners$lambda$8(CardboardActivity.this, view, motionEvent);
            }
        }, ControlsPage.pageYesNo, new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda27
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.outsideTouchListeners$lambda$9(CardboardActivity.this, view, motionEvent);
            }
        }, ControlsPage.pageDetails, new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda13
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.outsideTouchListeners$lambda$10(CardboardActivity.this, view, motionEvent);
            }
        });
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        this.outsideTouchListeners = immutableMapOf;
        this.currentControlsPage = ControlsPage.pageDefault;
        this.lastSpeechRecognitionResults = "";
        this.speechRmsMin = Float.NaN;
        this.speechRmsMax = Float.NaN;
        this.neutralAgentHeading = Float.NaN;
        this.touchActivatedButtons = new HashSet();
        this.avatarControl = new AtomicReference<>();
        this.touchRequested = new AtomicBoolean(false);
        this.pickedObject = new AtomicReference<>();
        this.selectedObjectProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda14
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                CardboardActivity.selectedObjectProfile$lambda$11(CardboardActivity.this, (SLObjectProfileData) obj);
            }
        }, null, 4, null);
        this.hoverListener = new OnHoverListenerCompat() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$hoverListener$1
            @Override // com.lumiyaviewer.lumiya.ui.render.OnHoverListenerCompat
            public boolean onHoverEnter(View view) {
                Intrinsics.checkNotNullParameter(view, "view");
                view.setAlpha(1.0f);
                Debug.Printf("Cardboard: hovering enter %d", Integer.valueOf(view.getId()));
                CardboardActivity.this.hoveringOverButton = view;
                CardboardActivity.this.onViewsInvalidated();
                return false;
            }

            @Override // com.lumiyaviewer.lumiya.ui.render.OnHoverListenerCompat
            public boolean onHoverExit(View view) {
                Intrinsics.checkNotNullParameter(view, "view");
                view.setAlpha(0.5f);
                Debug.Printf("Cardboard: hovering exit %d", Integer.valueOf(view.getId()));
                if (Intrinsics.areEqual(CardboardActivity.this.hoveringOverButton, view)) {
                    CardboardActivity.this.hoveringOverButton = null;
                }
                CardboardActivity.this.onViewsInvalidated();
                return false;
            }
        };
        this.onHoverListener = new View.OnHoverListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnHoverListener
            public final boolean onHover(View view, MotionEvent motionEvent) {
                return CardboardActivity.onHoverListener$lambda$12(CardboardActivity.this, view, motionEvent);
            }
        };
        this.recognitionListener = new RecognitionListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$recognitionListener$1
            @Override // android.speech.RecognitionListener
            public void onBeginningOfSpeech() {
                Debug.Printf("Cardboard: beginning of speech", new Object[0]);
            }

            @Override // android.speech.RecognitionListener
            public void onBufferReceived(byte[] bArr) {
                Intrinsics.checkNotNullParameter(bArr, "bArr");
            }

            @Override // android.speech.RecognitionListener
            public void onEndOfSpeech() {
                Debug.Printf("Cardboard: end of speech", new Object[0]);
                CardboardControlsBinding cardboardControlsBinding = CardboardActivity.this.binding;
                CardboardControlsBinding cardboardControlsBinding2 = null;
                if (cardboardControlsBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding = null;
                }
                cardboardControlsBinding.speakLevelIndicator.setVisibility(4);
                CardboardControlsBinding cardboardControlsBinding3 = CardboardActivity.this.binding;
                if (cardboardControlsBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    cardboardControlsBinding2 = cardboardControlsBinding3;
                }
                cardboardControlsBinding2.speakNowText.setVisibility(4);
            }

            @Override // android.speech.RecognitionListener
            public void onError(int i) {
                String string;
                switch (i) {
                    case 1:
                    case 2:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_network);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 3:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_audio_recording_error);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 4:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_error_server);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 5:
                    default:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_error);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 6:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_error_timeout);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 7:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_no_match);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 8:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_error_busy);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                    case 9:
                        string = CardboardActivity.this.getString(R.string.speech_recognition_error_permissions);
                        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                        break;
                }
                String string2 = string;
                Debug.Printf("Cardboard: speech error %d", Integer.valueOf(i));
                CardboardActivity.this.showSpeechRecognitionError(string2);
            }

            @Override // android.speech.RecognitionListener
            public void onEvent(int i, Bundle bundle) {
                Intrinsics.checkNotNullParameter(bundle, "bundle");
            }

            @Override // android.speech.RecognitionListener
            public void onPartialResults(Bundle bundle) {
                Intrinsics.checkNotNullParameter(bundle, "bundle");
                Debug.Printf("Cardboard: speech recognition: got partial results", new Object[0]);
                ArrayList<String> stringArrayList = bundle.getStringArrayList("results_recognition");
                if (stringArrayList == null || stringArrayList.size() <= 0) {
                    return;
                }
                String str = stringArrayList.get(0);
                CardboardActivity cardboardActivity = CardboardActivity.this;
                Intrinsics.checkNotNull(str);
                cardboardActivity.lastSpeechRecognitionResults = str;
                CardboardControlsBinding cardboardControlsBinding = CardboardActivity.this.binding;
                CardboardControlsBinding cardboardControlsBinding2 = null;
                if (cardboardControlsBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding = null;
                }
                cardboardControlsBinding.speechRecognitionResults.setText(str);
                if (!Strings.isNullOrEmpty(str)) {
                    CardboardControlsBinding cardboardControlsBinding3 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        cardboardControlsBinding2 = cardboardControlsBinding3;
                    }
                    cardboardControlsBinding2.buttonSpeechSend.setVisibility(0);
                }
            }

            @Override // android.speech.RecognitionListener
            public void onReadyForSpeech(Bundle bundle) {
                Intrinsics.checkNotNullParameter(bundle, "bundle");
                CardboardControlsBinding cardboardControlsBinding = CardboardActivity.this.binding;
                if (cardboardControlsBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding = null;
                }
                cardboardControlsBinding.speakNowText.setVisibility(0);
            }

            @Override // android.speech.RecognitionListener
            public void onResults(Bundle bundle) {
                Intrinsics.checkNotNullParameter(bundle, "bundle");
                Debug.Printf("Cardboard: speech recognition: got some results", new Object[0]);
                ArrayList<String> stringArrayList = bundle.getStringArrayList("results_recognition");
                if (stringArrayList == null || stringArrayList.size() <= 0) {
                    return;
                }
                String str = stringArrayList.get(0);
                CardboardControlsBinding cardboardControlsBinding = CardboardActivity.this.binding;
                CardboardControlsBinding cardboardControlsBinding2 = null;
                if (cardboardControlsBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding = null;
                }
                cardboardControlsBinding.speechRecognitionResults.setText(str);
                CardboardActivity cardboardActivity = CardboardActivity.this;
                Intrinsics.checkNotNull(str);
                cardboardActivity.lastSpeechRecognitionResults = str;
                if (!Strings.isNullOrEmpty(str)) {
                    CardboardControlsBinding cardboardControlsBinding3 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        cardboardControlsBinding3 = null;
                    }
                    cardboardControlsBinding3.buttonSpeechSend.setVisibility(0);
                    CardboardControlsBinding cardboardControlsBinding4 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding4 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        cardboardControlsBinding2 = cardboardControlsBinding4;
                    }
                    cardboardControlsBinding2.speakLevelIndicator.setVisibility(4);
                    CardboardActivity.this.isSpeechFinished = true;
                }
            }

            @Override // android.speech.RecognitionListener
            public void onRmsChanged(float f) {
                if (!CardboardActivity.this.isSpeechFinished) {
                    if (Float.isNaN(CardboardActivity.this.speechRmsMin) || f < CardboardActivity.this.speechRmsMin) {
                        CardboardActivity.this.speechRmsMin = f;
                    }
                    if (Float.isNaN(CardboardActivity.this.speechRmsMax) || f > CardboardActivity.this.speechRmsMax) {
                        CardboardActivity.this.speechRmsMax = f;
                    }
                    float f2 = CardboardActivity.this.speechRmsMax;
                    if (f2 - CardboardActivity.this.speechRmsMin < 1.0f) {
                        f2 = CardboardActivity.this.speechRmsMin + 1.0f;
                    }
                    int round = Math.round(((f - CardboardActivity.this.speechRmsMin) * 100.0f) / (f2 - CardboardActivity.this.speechRmsMin));
                    if (round < 0) {
                        round = 0;
                    }
                    if (round > 100) {
                        round = 100;
                    }
                    Debug.Printf("Cardboard: speech recognition: RMS %f", Float.valueOf(f));
                    CardboardControlsBinding cardboardControlsBinding = CardboardActivity.this.binding;
                    CardboardControlsBinding cardboardControlsBinding2 = null;
                    if (cardboardControlsBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        cardboardControlsBinding = null;
                    }
                    cardboardControlsBinding.speakLevelIndicator.setVisibility(0);
                    CardboardControlsBinding cardboardControlsBinding3 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding3 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        cardboardControlsBinding2 = cardboardControlsBinding3;
                    }
                    cardboardControlsBinding2.speakLevelIndicator.setProgress(round);
                }
            }
        };
        this.locationInWindow = new int[2];
        this.scrollableViewPoint = new Point();
        final Looper mainLooper = Looper.getMainLooper();
        this.handler = new Handler(mainLooper) { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$handler$1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                boolean isMyAvatar;
                Intrinsics.checkNotNullParameter(message, "message");
                switch (message.what) {
                    case 1:
                        Object obj = message.obj;
                        if (obj != null && (obj instanceof ObjectIntersectInfo)) {
                            Debug.Printf("Cardboard: PICKED OBJECT isAvatar %b localID %d", Boolean.valueOf(((ObjectIntersectInfo) obj).objInfo.isAvatar()), Integer.valueOf(((ObjectIntersectInfo) obj).objInfo.getLocalID()));
                            if (((ObjectIntersectInfo) obj).objInfo instanceof SLObjectAvatarInfo) {
                                SLObjectInfo sLObjectInfo = ((ObjectIntersectInfo) obj).objInfo;
                                Intrinsics.checkNotNull(sLObjectInfo, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo");
                                isMyAvatar = ((SLObjectAvatarInfo) sLObjectInfo).getIsMyAvatarField();
                            } else {
                                isMyAvatar = false;
                            }
                            if (!isMyAvatar) {
                                CardboardActivity.this.handlePickedObject((ObjectIntersectInfo) obj);
                            }
                            break;
                        }
                        break;
                    case 2:
                        Object obj2 = message.obj;
                        if (obj2 != null && (obj2 instanceof SLObjectInfo)) {
                            Debug.Printf("Cardboard: touched object isAvatar %b localID %d", Boolean.valueOf(((SLObjectInfo) obj2).isAvatar()), Integer.valueOf(((SLObjectInfo) obj2).getLocalID()));
                            break;
                        }
                        break;
                }
            }
        };
        this.onDialogButtonClick = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onDialogButtonClick$lambda$13(CardboardActivity.this, view);
            }
        };
        this.chatEventHandler = new ChatEventHandler();
        this.onVoiceCallButtonListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onVoiceCallButtonListener$lambda$14(CardboardActivity.this, view);
            }
        };
        this.vrSessionListener = new VrSession.Listener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$vrSessionListener$1
            @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Listener
            public void onApiStatusChanged(int status) {
                Debug.Printf("Cardboard: controller API status: %d", Integer.valueOf(status));
            }

            @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Listener
            public void onRecentered() {
                VrSession vrSession = CardboardActivity.this.vrSession;
                if (vrSession != null) {
                    vrSession.recenterHeadTracker();
                }
            }
        };
        this.vrInputListener = new VrInputListenerImpl();
    }

    private final TextView getDialogQuestionText() {
        View viewFindViewById = findViewById(R.id.dialogQuestionText);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        return (TextView) viewFindViewById;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$0(CardboardActivity this$0, SLAgentCircuit data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onAgentCircuit(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void myAvatarState$lambda$1(CardboardActivity this$0, MyAvatarState data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onMyAvatarState(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceLoggedIn$lambda$2(CardboardActivity this$0, boolean data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVoiceLoginStatusChanged(Boolean.valueOf(data));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void currentLocationInfo$lambda$3(CardboardActivity this$0, CurrentLocationInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onCurrentLocationChanged(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceActiveChatter$lambda$4(CardboardActivity this$0, ChatterID data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceActiveChatter(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceChatInfo$lambda$5(CardboardActivity this$0, VoiceChatInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceChatInfo(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean outsideTouchListeners$lambda$6(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onSpeakControlsTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean outsideTouchListeners$lambda$7(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onObjectControlsTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean outsideTouchListeners$lambda$8(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onScriptDialogOutsideTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean outsideTouchListeners$lambda$9(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onYesNoOutsideTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean outsideTouchListeners$lambda$10(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onDetailsOutsideTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void selectedObjectProfile$lambda$11(CardboardActivity this$0, SLObjectProfileData data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onSelectedObjectProfile(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onHoverListener$lambda$12(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onHover(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onDialogButtonClick$lambda$13(CardboardActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.activeScriptDialog != null) {
            int i = 0;
            while (true) {
                if (i >= dialogButtonIds.length) {
                    i = -1;
                    break;
                } else if (view.getId() == dialogButtonIds[i]) {
                    break;
                } else {
                    i++;
                }
            }
            SLChatScriptDialog sLChatScriptDialog = this$0.activeScriptDialog;
            Intrinsics.checkNotNull(sLChatScriptDialog);
            UserManager userManager = this$0.userManager;
            Intrinsics.checkNotNull(userManager);
            sLChatScriptDialog.onDialogButton(userManager, i);
            this$0.activeScriptDialog = null;
        }
        this$0.handlePickedObject(null);
        this$0.setControlsPage(ControlsPage.pageDefault);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onVoiceCallButtonListener$lambda$14(CardboardActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onVoiceCallButton(view);
    }

    /* JADX INFO: compiled from: CardboardActivity.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ChatEventHandler;", "", "(Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity;)V", "onChatMessage", "", "chatMessageEvent", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager$ChatMessageEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class ChatEventHandler {
        public ChatEventHandler() {
        }

        @Subscribe
        public final void onChatMessage(final ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
            Intrinsics.checkNotNullParameter(chatMessageEvent, "chatMessageEvent");
            CardboardActivity cardboardActivity = CardboardActivity.this;
            final CardboardActivity cardboardActivity2 = CardboardActivity.this;
            cardboardActivity.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$ChatEventHandler$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CardboardActivity.ChatEventHandler.onChatMessage$lambda$0(cardboardActivity2, chatMessageEvent);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onChatMessage$lambda$0(CardboardActivity this$0, ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(chatMessageEvent, "$chatMessageEvent");
            if (this$0.fadingTextViewLog != null) {
                FadingTextViewLog fadingTextViewLog = this$0.fadingTextViewLog;
                Intrinsics.checkNotNull(fadingTextViewLog);
                fadingTextViewLog.handleChatEvent(chatMessageEvent);
            }
        }
    }

    /* JADX INFO: compiled from: CardboardActivity.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0016J\u0010\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\rH\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$VrInputListenerImpl;", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$InputListener;", "(Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity;)V", "activeMoveControl", "Lcom/lumiyaviewer/lumiya/ui/render/MoveControl;", "appButtonPressed", "", "onConnectionStateChanged", "", "state", "", "onInputUpdated", "inputState", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrInputState;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class VrInputListenerImpl implements VrSession.InputListener {
        private MoveControl activeMoveControl;
        private boolean appButtonPressed;

        public VrInputListenerImpl() {
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.InputListener
        public void onConnectionStateChanged(int state) {
            Debug.Printf("Cardboard: Daydream controller is now %s", state == 3 ? "connected" : "disconnected");
            CardboardActivity.this.controllerConnectionState.set(state);
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.InputListener
        public void onInputUpdated(VrInputState inputState) {
            MoveControl moveControl;
            Intrinsics.checkNotNullParameter(inputState, "inputState");
            if (inputState.getAppButtonPressed() && !this.appButtonPressed) {
                CardboardActivity cardboardActivity = CardboardActivity.this;
                final CardboardActivity cardboardActivity2 = CardboardActivity.this;
                cardboardActivity.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$0(cardboardActivity2);
                    }
                });
            } else if (!inputState.getAppButtonPressed() && this.appButtonPressed) {
                CardboardActivity cardboardActivity3 = CardboardActivity.this;
                final CardboardActivity cardboardActivity4 = CardboardActivity.this;
                cardboardActivity3.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$1(cardboardActivity4);
                    }
                });
            }
            this.appButtonPressed = inputState.getAppButtonPressed();
            if (!inputState.getTouching()) {
                if (this.activeMoveControl != null) {
                    final MoveControl moveControl2 = this.activeMoveControl;
                    CardboardActivity cardboardActivity5 = CardboardActivity.this;
                    final CardboardActivity cardboardActivity6 = CardboardActivity.this;
                    cardboardActivity5.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$2(cardboardActivity6, moveControl2);
                        }
                    });
                    this.activeMoveControl = null;
                    return;
                }
                return;
            }
            float f2 = (inputState.getTouchX() * 2.0f) - 1.0f;
            float f3 = -((inputState.getTouchY() * 2.0f) - 1.0f);
            if (Math.abs(f2) < 0.5f) {
                f2 = 0.0f;
            }
            if (Math.abs(f3) < 0.5f) {
                f3 = 0.0f;
            }
            float strength = 0.0f;
            if (Math.abs(f2) >= Math.abs(f3)) {
                if (f2 > 0.0f) {
                    strength = f2 * 2.0f;
                    moveControl = MoveControl.Right;
                } else if (f2 < 0.0f) {
                    strength = (-f2) * 2.0f;
                    moveControl = MoveControl.Left;
                } else {
                    moveControl = null;
                }
            } else if (f3 > 0.0f) {
                MoveControl moveControl3 = MoveControl.Forward;
                strength = f3 * 2.0f;
                moveControl = moveControl3;
            } else if (f3 < 0.0f) {
                MoveControl moveControl4 = MoveControl.Backward;
                strength = (-f3) * 2.0f;
                moveControl = moveControl4;
            } else {
                moveControl = null;
            }
            MoveControl moveControl5 = this.activeMoveControl;
            if (moveControl == moveControl5) {
                if (moveControl != null) {
                    final MoveControl mc = moveControl;
                    final float s = strength;
                    CardboardActivity cardboardActivity7 = CardboardActivity.this;
                    final CardboardActivity cardboardActivity8 = CardboardActivity.this;
                    cardboardActivity7.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$3(cardboardActivity8, mc, s);
                        }
                    });
                    return;
                }
                return;
            }
            if (moveControl != null) {
                this.activeMoveControl = moveControl;
                final MoveControl mc2 = moveControl;
                final float s2 = strength;
                CardboardActivity cardboardActivity9 = CardboardActivity.this;
                final CardboardActivity cardboardActivity10 = CardboardActivity.this;
                cardboardActivity9.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$4(cardboardActivity10, mc2, s2);
                    }
                });
                return;
            }
            final MoveControl moveControl6 = this.activeMoveControl;
            CardboardActivity cardboardActivity11 = CardboardActivity.this;
            final CardboardActivity cardboardActivity12 = CardboardActivity.this;
            cardboardActivity11.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$VrInputListenerImpl$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    CardboardActivity.VrInputListenerImpl.onInputUpdated$lambda$5(cardboardActivity12, moveControl6);
                }
            });
            this.activeMoveControl = null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$0(CardboardActivity this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.onExternalButtonAction(true);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$1(CardboardActivity this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.onExternalButtonAction(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$2(CardboardActivity this$0, MoveControl $moveControl2) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNull($moveControl2);
            this$0.handleMoveControl($moveControl2, 0.0f);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$3(CardboardActivity this$0, MoveControl $mc, float $s) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (this$0.ownAvatarVisible || $mc == MoveControl.Right || $mc == MoveControl.Left) {
                this$0.handleMoveControl($mc, $s);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$4(CardboardActivity this$0, MoveControl $mc, float $s) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.handleMoveControl($mc, $s);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onInputUpdated$lambda$5(CardboardActivity this$0, MoveControl $moveControl3) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNull($moveControl3);
            this$0.handleMoveControl($moveControl3, 0.0f);
        }
    }

    /* JADX INFO: compiled from: CardboardActivity.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\f\b\u0086\u0081\u0002\u0018\u0000 \u000e2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000eB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\r¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ControlsPage;", "", "pageViewId", "", "(Ljava/lang/String;II)V", "getPageViewId", "()I", "pageDefault", "pageSpeech", "pageTouchAim", "pageObject", "pageScriptDialog", "pageYesNo", "pageDetails", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ControlsPage {
        pageDefault(R.id.cardboard_primary_controls),
        pageSpeech(R.id.cardboard_speak_controls),
        pageTouchAim(R.id.cardboard_aim_controls),
        pageObject(R.id.cardboard_object_controls),
        pageScriptDialog(R.id.cardboard_script_dialog),
        pageYesNo(R.id.cardboard_yesno_dialog),
        pageDetails(R.id.cardboard_details_page);

        private final int pageViewId;
        private static final /* synthetic */ ControlsPage[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<ControlsPage> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ControlsPage[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        ControlsPage(int pageViewId) {
            this.pageViewId = pageViewId;
        }

        public final int getPageViewId() {
            return this.pageViewId;
        }

        /* JADX INFO: compiled from: CardboardActivity.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ControlsPage$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ControlsPage;", "()[Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$ControlsPage;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ControlsPage[] valuesCustom() {
                return ControlsPage.values();
            }
        }
    }

    /* JADX INFO: compiled from: CardboardActivity.kt */
    @Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0018\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!H\u0016J\b\u0010\"\u001a\u00020\u001fH\u0016J\u0010\u0010#\u001a\u00020\u001f2\u0006\u0010$\u001a\u00020%H\u0016J\b\u0010&\u001a\u00020\u001fH\u0016J\u0018\u0010'\u001a\u00020\u001f2\u0006\u0010(\u001a\u00020\u001c2\u0006\u0010)\u001a\u00020\u001cH\u0016J\u0010\u0010*\u001a\u00020\u001f2\u0006\u0010+\u001a\u00020,H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0018X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity$WorldStereoRenderer;", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Renderer;", "(Lcom/lumiyaviewer/lumiya/ui/render/CardboardActivity;)V", "TURN_DEGREES", "", "TURN_DEGREES_PER_MS", "YAW_AVERAGE_FACTOR", "agentHeadingAcquired", "", "crosshairVisible", "extTextureMatrixUV", "", "externalTexture", "Lcom/lumiyaviewer/lumiya/render/glres/textures/GLExternalTexture;", "eyeHitTests", "eyeOffset", "eyeOffsetMatrix", "eyeProjection", "eyeProjectionValid", "", "eyeSeparation", "eyeViewport", "", "headTransformCompat", "Lcom/lumiyaviewer/lumiya/render/HeadTransformCompat;", "lastFrameTime", "", "viewportHeight", "", "viewportWidth", "onDrawEye", "", "eye", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrEye;", "onFinishFrame", "onNewFrame", "pose", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrPose;", "onRendererShutdown", "onSurfaceChanged", "i", "i2", "onSurfaceCreated", "config", "Ljavax/microedition/khronos/egl/EGLConfig;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class WorldStereoRenderer implements VrSession.Renderer {
        private boolean agentHeadingAcquired;
        private boolean crosshairVisible;
        private GLExternalTexture externalTexture;
        private float eyeSeparation;
        private long lastFrameTime;
        private int viewportHeight;
        private int viewportWidth;
        private final float TURN_DEGREES = 35.0f;
        private final float TURN_DEGREES_PER_MS = 0.02f;
        private final float YAW_AVERAGE_FACTOR = 1.0E-4f;
        private final HeadTransformCompat headTransformCompat = new HeadTransformCompat();
        private final float[] eyeHitTests = new float[4];
        private final float[] extTextureMatrixUV = new float[16];
        private final float[] eyeOffset = new float[4];
        private final float[] eyeOffsetMatrix = new float[16];
        private final int[] eyeViewport = new int[4];
        private final float[] eyeProjection = new float[32];
        private final boolean[] eyeProjectionValid = new boolean[2];

        public WorldStereoRenderer() {
            Matrix.setIdentityM(this.eyeOffsetMatrix, 0);
            Matrix.rotateM(this.eyeOffsetMatrix, 0, -90.0f, 1.0f, 0.0f, 0.0f);
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onDrawEye(VrEye eye) {
            Intrinsics.checkNotNullParameter(eye, "eye");
            int type = eye.getType();
            float f = (type == 0 ? -0.5f : 0.5f) * this.eyeSeparation;
            for (int i = 0; i < 4; i++) {
                this.eyeOffset[i] = this.headTransformCompat.rightVector[i] * f;
            }
            eye.getViewport(this.eyeViewport, 0);
            int i2 = type == 0 ? 0 : 1;
            if (CardboardActivity.this.renderSettings != null && (!this.eyeProjectionValid[i2] || eye.isProjectionChanged())) {
                RenderSettings renderSettings = CardboardActivity.this.renderSettings;
                Intrinsics.checkNotNull(renderSettings);
                System.arraycopy(eye.getPerspective(0.5f, renderSettings.drawDistance), 0, this.eyeProjection, i2 * 16, 16);
            }
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.onDrawFrame(null, this.headTransformCompat, this.eyeOffset, this.eyeViewport, null, null, 0);
            if (this.externalTexture != null) {
                WorldViewRenderer worldViewRenderer2 = CardboardActivity.this.renderer;
                Intrinsics.checkNotNull(worldViewRenderer2);
                GLExternalTexture gLExternalTexture = this.externalTexture;
                Intrinsics.checkNotNull(gLExternalTexture);
                worldViewRenderer2.drawExternalTexture(gLExternalTexture, this.extTextureMatrixUV, f, this.headTransformCompat.pitchDegrees, this.headTransformCompat.useButtonsYaw, CardboardActivity.controlDrawSizeFactor, 1.125f, this.eyeHitTests, type != 0 ? 2 : 0);
                if (this.crosshairVisible) {
                    WorldViewRenderer worldViewRenderer3 = CardboardActivity.this.renderer;
                    Intrinsics.checkNotNull(worldViewRenderer3);
                    worldViewRenderer3.drawCrosshair(0.1f, f);
                }
            }
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onFinishFrame() {
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.onFinishFrame();
            if (this.externalTexture != null) {
                float f = (this.eyeHitTests[0] + this.eyeHitTests[2]) / 2.0f;
                GLExternalTexture gLExternalTexture = this.externalTexture;
                Intrinsics.checkNotNull(gLExternalTexture);
                int width = (int) (((f * 2.0f) + 0.5f) * gLExternalTexture.getWidth());
                float f2 = (-(((this.eyeHitTests[1] + this.eyeHitTests[3]) / 2.0f) * 2.0f)) + 0.5f;
                GLExternalTexture gLExternalTexture2 = this.externalTexture;
                Intrinsics.checkNotNull(gLExternalTexture2);
                int height = (int) (f2 * gLExternalTexture2.getHeight());
                Object obj = CardboardActivity.this.hitPointLock;
                CardboardActivity cardboardActivity = CardboardActivity.this;
                synchronized (obj) {
                    cardboardActivity.postedHitPointX = width;
                    cardboardActivity.postedHitPointY = height;
                    Unit unit = Unit.INSTANCE;
                }
                if (CardboardActivity.this.hitPointUpdatePosted.getAndSet(true)) {
                    return;
                }
                CardboardActivity cardboardActivity2 = CardboardActivity.this;
                final CardboardActivity cardboardActivity3 = CardboardActivity.this;
                cardboardActivity2.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$WorldStereoRenderer$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        CardboardActivity.WorldStereoRenderer.onFinishFrame$lambda$1(cardboardActivity3);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onFinishFrame$lambda$1(CardboardActivity this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.updateExternalTexturePointer();
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onNewFrame(VrPose pose) {
            Intrinsics.checkNotNullParameter(pose, "pose");
            SLAvatarControl sLAvatarControl = (SLAvatarControl) CardboardActivity.this.avatarControl.get();
            long uptimeMillis = SystemClock.uptimeMillis();
            pose.getQuaternion(this.headTransformCompat.rotationQuat, 0);
            pose.getTranslation(this.headTransformCompat.translationVector, 0);
            pose.getHeadView(this.headTransformCompat.headTransformMatrix, 0);
            pose.getEulerAngles(this.headTransformCompat.eulerAngles, 0);
            pose.getRightVector(this.headTransformCompat.rightVectorRaw, 0);
            Matrix.multiplyMV(this.headTransformCompat.rightVector, 0, this.eyeOffsetMatrix, 0, this.headTransformCompat.rightVectorRaw, 0);
            this.headTransformCompat.yawDegrees = CameraParams.INSTANCE.wrapAngle(this.headTransformCompat.eulerAngles[1] / 0.017453292f);
            if (sLAvatarControl != null && !this.agentHeadingAcquired) {
                this.headTransformCompat.viewExtraYaw = sLAvatarControl.getAgentHeading();
                this.agentHeadingAcquired = true;
                Debug.Printf("Cardboard: agent heading acquired: %.2f", Float.valueOf(this.headTransformCompat.viewExtraYaw));
            }
            if (CardboardActivity.this.currentControlsPage != ControlsPage.pageTouchAim) {
                if (CardboardActivity.this.currentControlsPage == ControlsPage.pageObject || CardboardActivity.this.currentControlsPage == ControlsPage.pageYesNo) {
                    this.headTransformCompat.pitchDegrees = 0.0f;
                    this.headTransformCompat.useButtonsYaw = (this.headTransformCompat.eulerAngles[1] - this.headTransformCompat.lastYaw) / 0.017453292f;
                } else {
                    this.headTransformCompat.pitchDegrees = this.headTransformCompat.eulerAngles[0] / 0.017453292f;
                    boolean z = false;
                    if (CardboardActivity.this.currentControlsPage != ControlsPage.pageSpeech) {
                        if (CardboardActivity.this.currentControlsPage == ControlsPage.pageDefault) {
                            z = CardboardActivity.this.insideControls && CardboardActivity.this.hitPointY >= CardboardActivity.this.primaryButtonsViewBottom;
                            if ((!CardboardActivity.this.insideControls || CardboardActivity.this.hitPointY > CardboardActivity.this.moveButtonsTop) && CardboardActivity.this.ownAvatarVisible) {
                                z = false;
                            }
                        }
                    } else {
                        z = true;
                    }
                    if (z) {
                        this.headTransformCompat.lastYaw = this.headTransformCompat.eulerAngles[1];
                        this.headTransformCompat.useButtonsYaw = 0.0f;
                    } else {
                        this.headTransformCompat.useButtonsYaw = (this.headTransformCompat.eulerAngles[1] - this.headTransformCompat.lastYaw) / 0.017453292f;
                    }
                }
            } else {
                this.headTransformCompat.pitchDegrees = 0.0f;
                this.headTransformCompat.useButtonsYaw = 0.0f;
                this.headTransformCompat.lastYaw = this.headTransformCompat.eulerAngles[1];
            }
            if (this.headTransformCompat.neutralYawValid) {
                long j = uptimeMillis - this.lastFrameTime;
                float angleMinusAngle = CameraParams.INSTANCE.angleMinusAngle(this.headTransformCompat.yawDegrees, this.headTransformCompat.neutralYaw);
                boolean z2 = CardboardActivity.this.keypadActive.get() || CardboardActivity.this.controllerConnectionState.get() == 3;
                boolean z3 = false;
                boolean z4 = false;
                float f = 1.0f;
                if (z2) {
                    double d = CardboardActivity.this.keypadTurning.get();
                    z3 = d < 0.0d;
                    z4 = d > 0.0d;
                    f = (float) Math.abs(d);
                }
                if ((angleMinusAngle < (-this.TURN_DEGREES) && !z2) || z4) {
                    this.headTransformCompat.viewExtraYaw = CameraParams.INSTANCE.wrapAngle(this.headTransformCompat.viewExtraYaw - ((j * this.TURN_DEGREES_PER_MS) * f));
                } else if ((angleMinusAngle <= this.TURN_DEGREES || z2) && !z3) {
                    this.headTransformCompat.neutralYaw = CameraParams.INSTANCE.wrapAngle(this.headTransformCompat.neutralYaw + (this.YAW_AVERAGE_FACTOR * angleMinusAngle * j));
                } else {
                    this.headTransformCompat.viewExtraYaw = CameraParams.INSTANCE.wrapAngle((j * f * this.TURN_DEGREES_PER_MS) + this.headTransformCompat.viewExtraYaw);
                }
            } else {
                this.headTransformCompat.neutralYawValid = true;
                this.headTransformCompat.neutralYaw = this.headTransformCompat.yawDegrees;
            }
            if (!(this.headTransformCompat.viewExtraYaw == CardboardActivity.this.neutralAgentHeading) || Float.isNaN(CardboardActivity.this.neutralAgentHeading)) {
                CardboardActivity.this.neutralAgentHeading = CameraParams.INSTANCE.wrapAngle(this.headTransformCompat.viewExtraYaw);
            }
            CardboardActivity.this.headAgentHeading = CameraParams.INSTANCE.wrapAngle(this.headTransformCompat.yawDegrees + this.headTransformCompat.viewExtraYaw);
            if (!Float.isNaN(CardboardActivity.this.neutralAgentHeading) && sLAvatarControl != null) {
                sLAvatarControl.setAgentHeading(CardboardActivity.this.isWalking ? CardboardActivity.this.headAgentHeading : CardboardActivity.this.neutralAgentHeading);
            }
            this.lastFrameTime = uptimeMillis;
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.setOwnAvatarHidden(!CardboardActivity.this.ownAvatarVisible);
            WorldViewRenderer worldViewRenderer2 = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer2);
            worldViewRenderer2.onPrepareFrame(this.headTransformCompat);
            if (CardboardActivity.this.touchRequested.getAndSet(false)) {
                WorldViewRenderer worldViewRenderer3 = CardboardActivity.this.renderer;
                Intrinsics.checkNotNull(worldViewRenderer3);
                worldViewRenderer3.pickObject(this.viewportWidth / 2, this.viewportHeight / 2, CardboardActivity.this.handler);
            }
            ObjectIntersectInfo objectIntersectInfo = (ObjectIntersectInfo) CardboardActivity.this.pickedObject.get();
            WorldViewRenderer worldViewRenderer4 = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer4);
            worldViewRenderer4.setDrawPickedObject(objectIntersectInfo != null ? objectIntersectInfo.objInfo : null);
            this.crosshairVisible = CardboardActivity.this.currentControlsPage == ControlsPage.pageDetails ? CardboardActivity.this.insideControls : false;
            if (this.externalTexture != null) {
                GLExternalTexture gLExternalTexture = this.externalTexture;
                Intrinsics.checkNotNull(gLExternalTexture);
                gLExternalTexture.update(this.extTextureMatrixUV);
            }
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onRendererShutdown() {
            GLExternalTexture gLExternalTexture = this.externalTexture;
            if (gLExternalTexture != null) {
                gLExternalTexture.release();
            }
            this.externalTexture = null;
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.onRendererShutdown();
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onSurfaceChanged(int i, int i2) {
            this.viewportWidth = i;
            this.viewportHeight = i2;
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.onSurfaceChanged(null, i, i2);
            if (this.externalTexture != null) {
                GLExternalTexture gLExternalTexture = this.externalTexture;
                Intrinsics.checkNotNull(gLExternalTexture);
                gLExternalTexture.release();
            }
            this.externalTexture = new GLExternalTexture((int) (i * 1.0f), ((int) (i2 * 0.75f)) + CardboardActivity.this.voiceViewHeightAllowance);
            VrSession vrSession = CardboardActivity.this.vrSession;
            this.eyeSeparation = vrSession != null ? vrSession.getInterpupillaryDistance() : 0.0f;
            this.headTransformCompat.neutralYawValid = false;
            CardboardActivity cardboardActivity = CardboardActivity.this;
            final CardboardActivity cardboardActivity2 = CardboardActivity.this;
            cardboardActivity.runOnUiThread(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$WorldStereoRenderer$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    CardboardActivity.WorldStereoRenderer.onSurfaceChanged$lambda$2(cardboardActivity2, CardboardActivity.WorldStereoRenderer.this);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onSurfaceChanged$lambda$2(CardboardActivity this$0, WorldStereoRenderer this$1) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(this$1, "this$1");
            GLExternalTexture gLExternalTexture = this$1.externalTexture;
            Intrinsics.checkNotNull(gLExternalTexture);
            this$0.onNewExternalTexture(gLExternalTexture);
            this$0.draw2DUI();
        }

        @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrSession.Renderer
        public void onSurfaceCreated(EGLConfig config) {
            Intrinsics.checkNotNullParameter(config, "config");
            WorldViewRenderer worldViewRenderer = CardboardActivity.this.renderer;
            Intrinsics.checkNotNull(worldViewRenderer);
            worldViewRenderer.onSurfaceCreated(null, config, true);
        }
    }

    private final void closeSpeechControls() {
        if (this.speechRecognizer != null) {
            SpeechRecognizer speechRecognizer = this.speechRecognizer;
            Intrinsics.checkNotNull(speechRecognizer);
            speechRecognizer.stopListening();
        }
        if (getCurrentDetailsFragment() != null) {
            setControlsPage(ControlsPage.pageDetails);
        } else {
            setControlsPage(ControlsPage.pageDefault);
        }
    }

    public final void draw2DUI() {
        GLExternalTexture gLExternalTexture = this.externalTextureRef.get();
        if (gLExternalTexture != null) {
            try {
                Canvas canvas = gLExternalTexture.getCanvas();
                drawExternalViews(canvas);
                gLExternalTexture.postCanvas(canvas);
            } catch (IllegalStateException e) {
            }
        }
    }

    private final void drawExternalViews(Canvas canvas) {
        canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        ViewGroup viewGroup = this.onScreenControlsLayout;
        if (viewGroup != null) {
            viewGroup.draw(canvas);
        }
    }

    private final void drawViews() {
        this.viewDrawPosted.set(false);
        Debug.Printf("Cardboard: drawing 2D UI", new Object[0]);
        draw2DUI();
    }

    private final View findMatchingView(ViewGroup viewGroup, int i, int i2, int i3, int i4, Predicate<View> predicate, Point point) {
        View findMatchingView;
        int childCount = viewGroup.getChildCount();
        for (int i5 = 0; i5 < childCount; i5++) {
            View childAt = viewGroup.getChildAt(i5);
            if (childAt.getVisibility() == 0 && childAt.isAttachedToWindow()) {
                if (predicate.apply(childAt)) {
                    childAt.getLocationInWindow(this.locationInWindow);
                    int i6 = this.locationInWindow[0];
                    int i7 = this.locationInWindow[1];
                    if (new Rect(i6, i7, childAt.getWidth() + i6, childAt.getHeight() + i7).contains(i, i2)) {
                        point.set(i - i6, i2 - i7);
                        return childAt;
                    }
                } else {
                    continue;
                }
            }
        }
        int i8 = 0;
        while (true) {
            int i9 = i8;
            if (i9 >= viewGroup.getChildCount()) {
                return null;
            }
            View childAt2 = viewGroup.getChildAt(i9);
            if (childAt2.getVisibility() == 0 && childAt2.isAttachedToWindow()) {
                if ((childAt2 instanceof ViewGroup) && (findMatchingView = findMatchingView((ViewGroup) childAt2, i, i2, 0, 0, predicate, point)) != null) {
                    return findMatchingView;
                }
            }
            i8 = i9 + 1;
        }
    }

    public final void handleMoveControl(MoveControl moveControl, float f) {
        Intrinsics.checkNotNullParameter(moveControl, "moveControl");
        SLAvatarControl sLAvatarControl = this.avatarControl.get();
        if (sLAvatarControl != null) {
            switch (WhenMappings.$EnumSwitchMapping$0[moveControl.ordinal()]) {
                case 1:
                    if (f == 0.0f) {
                        if (!this.ownAvatarVisible) {
                            stopWalking();
                        } else {
                            sLAvatarControl.stopCameraManualControl();
                        }
                    } else {
                        this.keypadActive.set(true);
                        if (!this.ownAvatarVisible) {
                            startWalking(false);
                        } else {
                            sLAvatarControl.startCameraManualControl(0.0f, (-1.0f) * f, 0.0f, 0.0f);
                        }
                    }
                    break;
                case 2:
                    if (f == 0.0f) {
                        if (!this.ownAvatarVisible) {
                            stopWalking();
                        } else {
                            sLAvatarControl.stopCameraManualControl();
                        }
                    } else {
                        this.keypadActive.set(true);
                        if (!this.ownAvatarVisible) {
                            startWalking(true);
                        } else {
                            sLAvatarControl.startCameraManualControl(0.0f, 1.0f * f, 0.0f, 0.0f);
                        }
                    }
                    break;
                case 3:
                    if (f == 0.0f) {
                        this.keypadTurning.set(0.0d);
                    } else {
                        this.keypadActive.set(true);
                        this.keypadTurning.set(-f);
                    }
                    break;
                case 4:
                    if (f == 0.0f) {
                        this.keypadTurning.set(0.0d);
                    } else {
                        this.keypadActive.set(true);
                        this.keypadTurning.set(f);
                    }
                    break;
            }
        }
    }

    public final void handlePickedObject(ObjectIntersectInfo objectIntersectInfo) {
        SLObjectInfo sLObjectInfo = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        if (sLObjectInfo == null) {
            this.selectedObjectProfile.unsubscribe();
            if (this.pickedAvatarNameRetriever != null) {
                ChatterNameRetriever chatterNameRetriever = this.pickedAvatarNameRetriever;
                Intrinsics.checkNotNull(chatterNameRetriever);
                chatterNameRetriever.dispose();
                this.pickedAvatarNameRetriever = null;
            }
            this.pickedObject.set(null);
            setControlsPage(ControlsPage.pageDefault);
            return;
        }
        this.pickedObject.set(objectIntersectInfo);
        if (sLObjectInfo.isAvatar()) {
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            ChatterID.ChatterIDUser userChatterID = companion.getUserChatterID(userManager.getUserID(), sLObjectInfo.getId());
            ChatterNameRetriever chatterNameRetriever2 = this.pickedAvatarNameRetriever;
            if (!Objects.equal(chatterNameRetriever2 != null ? chatterNameRetriever2.getChatterID() : null, userChatterID)) {
                if (this.pickedAvatarNameRetriever != null) {
                    ChatterNameRetriever chatterNameRetriever3 = this.pickedAvatarNameRetriever;
                    Intrinsics.checkNotNull(chatterNameRetriever3);
                    chatterNameRetriever3.dispose();
                    this.pickedAvatarNameRetriever = null;
                }
                this.pickedAvatarNameRetriever = new ChatterNameRetriever(userChatterID, new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda28
                    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                    public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever4) {
                        CardboardActivity.handlePickedObject$lambda$15(CardboardActivity.this, chatterNameRetriever4);
                    }
                }, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
            }
        } else {
            Debug.Printf("ObjectPick: picked object %d", Integer.valueOf(sLObjectInfo.getLocalID()));
            SubscriptionData<Integer, SLObjectProfileData> subscriptionData = this.selectedObjectProfile;
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            subscriptionData.subscribe(userManager2.getObjectsManager().getObjectProfile(), Integer.valueOf(sLObjectInfo.getLocalID()));
        }
        setControlsPage(ControlsPage.pageObject);
        updateObjectPanel();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePickedObject$lambda$15(CardboardActivity this$0, ChatterNameRetriever retriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(retriever, "retriever");
        this$0.onPickedAvatarNameUpdated(retriever);
    }

    private final boolean isViewScrollable(View view) {
        if (view instanceof ListView) {
            return true;
        }
        return view instanceof RecyclerView;
    }

    private final boolean isVoiceLoggedIn() {
        Boolean data = this.voiceLoggedIn.getData();
        if (data != null) {
            return data.booleanValue();
        }
        return false;
    }

    private final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        SLModules modules;
        updateDrawingEnabled();
        this.avatarControl.set((sLAgentCircuit == null || (modules = sLAgentCircuit.getModules()) == null) ? null : modules.getAvatarControl());
    }

    private final void onCardboardTrigger() {
        View view = this.hoveringOverButton;
        Integer numValueOf = Integer.valueOf(view != null ? view.getId() : -1);
        View view2 = this.hoveringPressedButton;
        Debug.Printf("Cardboard: trigger, hover over %d, hover pressed %d, hitPointValid %b", numValueOf, Integer.valueOf(view2 != null ? view2.getId() : -1), Boolean.valueOf(this.hitPointValid));
        if (this.hoveringPressedButton == null && this.hitPointValid) {
            long uptimeMillis = SystemClock.uptimeMillis();
            if (!this.insideControls) {
                View.OnTouchListener onTouchListener = this.outsideTouchListeners.get(this.currentControlsPage);
                Debug.Printf("Cardboard: outside touch, listener %s", onTouchListener);
                if (onTouchListener != null) {
                    onTouchListener.onTouch(findViewById(this.currentControlsPage.getPageViewId()), MotionEvent.obtain(uptimeMillis, uptimeMillis + ((long) 100), 1, 0.0f, 0.0f, 0));
                    return;
                }
                return;
            }
            if (this.hoveringOverButton == null || !CollectionsKt.contains(this.touchActivatedButtons, this.hoveringOverButton)) {
                MotionEvent obtain = MotionEvent.obtain(this.insideSince, uptimeMillis, 0, this.hitPointX, this.hitPointY, 0);
                obtain.setSource(2);
                ViewGroup viewGroup = this.onScreenControlsLayout;
                if (viewGroup != null) {
                    viewGroup.dispatchTouchEvent(obtain);
                }
                MotionEvent obtain2 = MotionEvent.obtain(this.insideSince, uptimeMillis + 1, 1, this.hitPointX, this.hitPointY, 0);
                obtain2.setSource(2);
                ViewGroup viewGroup2 = this.onScreenControlsLayout;
                if (viewGroup2 != null) {
                    viewGroup2.dispatchTouchEvent(obtain2);
                }
            }
        }
    }

    private final void onCurrentLocationChanged(CurrentLocationInfo currentLocationInfo) {
        updateVoiceIndication();
    }

    public final boolean onDetailsOutsideTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        if (motionEvent.getActionMasked() == 1) {
            handleBackPressed();
        }
        return true;
    }

    public final void onExternalButtonAction(boolean z) {
        long uptimeMillis = SystemClock.uptimeMillis();
        if (!z) {
            MotionEvent obtain = MotionEvent.obtain(uptimeMillis, uptimeMillis, 1, this.hitPointX, this.hitPointY, 0);
            obtain.setSource(2);
            Intrinsics.checkNotNull(obtain);
            onVrTouchInternal(obtain, true);
            return;
        }
        MotionEvent obtain2 = MotionEvent.obtain(uptimeMillis, uptimeMillis, 0, this.hitPointX, this.hitPointY, 0);
        obtain2.setSource(2);
        Intrinsics.checkNotNull(obtain2);
        onVrTouchInternal(obtain2, true);
        onCardboardTrigger();
    }

    private final void onExternalTexturePointer(int i, int i2) {
        this.hitPointValid = true;
        this.hitPointX = i;
        this.hitPointY = i2;
        GLExternalTexture gLExternalTexture = this.externalTextureRef.get();
        if (gLExternalTexture != null) {
            if (i < 0 || i >= gLExternalTexture.getWidth() || i2 < 0 || i2 >= gLExternalTexture.getHeight()) {
                if (this.insideControls) {
                    this.insideControls = false;
                    MotionEvent obtain = MotionEvent.obtain(this.insideSince, SystemClock.uptimeMillis(), 10, i, i2, 0);
                    obtain.setSource(2);
                    ViewGroup viewGroup = this.onScreenControlsLayout;
                    if (viewGroup != null) {
                        viewGroup.dispatchGenericMotionEvent(obtain);
                        return;
                    }
                    return;
                }
                return;
            }
            if (!this.insideControls) {
                this.insideControls = true;
                this.insideSince = SystemClock.uptimeMillis();
                MotionEvent obtain2 = MotionEvent.obtain(this.insideSince, this.insideSince, 9, i, i2, 0);
                obtain2.setSource(2);
                ViewGroup viewGroup2 = this.onScreenControlsLayout;
                if (viewGroup2 != null) {
                    viewGroup2.dispatchGenericMotionEvent(obtain2);
                }
            }
            MotionEvent obtain3 = MotionEvent.obtain(this.insideSince, SystemClock.uptimeMillis(), 7, i, i2, 0);
            obtain3.setSource(2);
            ViewGroup viewGroup3 = this.onScreenControlsLayout;
            if (viewGroup3 != null) {
                viewGroup3.dispatchGenericMotionEvent(obtain3);
            }
            if (this.currentControlsPage != ControlsPage.pageDetails) {
                return;
            }
            CardboardControlsBinding cardboardControlsBinding = this.binding;
            if (cardboardControlsBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                cardboardControlsBinding = null;
            }
            FrameLayout cardboardDetailsPage = cardboardControlsBinding.cardboardDetailsPage;
            Intrinsics.checkNotNullExpressionValue(cardboardDetailsPage, "cardboardDetailsPage");
            View findMatchingView = findMatchingView(cardboardDetailsPage, i, i2, 0, 0, new Predicate() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda9
                @Override // com.google.common.base.Predicate
                public final boolean apply(Object obj) {
                    return CardboardActivity.onExternalTexturePointer$lambda$16(CardboardActivity.this, (View) obj);
                }
            }, this.scrollableViewPoint);
            if (findMatchingView == null) {
                return;
            }
            int height = findMatchingView.getHeight();
            if (this.scrollableViewPoint.y < height / 4) {
                Debug.Printf("Cardboard: want to scroll up %s", findMatchingView);
                if (findMatchingView instanceof ListView) {
                    ((ListView) findMatchingView).smoothScrollBy(-100, 500);
                    return;
                } else {
                    if (findMatchingView instanceof RecyclerView) {
                        ((RecyclerView) findMatchingView).smoothScrollBy(0, -100);
                        return;
                    }
                    return;
                }
            }
            if (this.scrollableViewPoint.y > (height * 3) / 4) {
                Debug.Printf("Cardboard: want to scroll down %s", findMatchingView);
                if (findMatchingView instanceof ListView) {
                    ((ListView) findMatchingView).smoothScrollBy(100, 500);
                } else if (findMatchingView instanceof RecyclerView) {
                    ((RecyclerView) findMatchingView).smoothScrollBy(0, 100);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onExternalTexturePointer$lambda$16(CardboardActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        return this$0.isViewScrollable(view);
    }

    private final void onMyAvatarState(MyAvatarState myAvatarStateData) {
        SLAvatarControl sLAvatarControl;
        CardboardControlsBinding cardboardControlsBinding = null;
        if (myAvatarStateData.getIsSittingValue()) {
            CardboardControlsBinding cardboardControlsBinding2 = this.binding;
            if (cardboardControlsBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                cardboardControlsBinding2 = null;
            }
            cardboardControlsBinding2.moveButtonsLayout.setVisibility(0);
            CardboardControlsBinding cardboardControlsBinding3 = this.binding;
            if (cardboardControlsBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                cardboardControlsBinding = cardboardControlsBinding3;
            }
            cardboardControlsBinding.buttonStandUp.setVisibility(0);
            this.ownAvatarVisible = true;
            return;
        }
        if (this.ownAvatarVisible && (sLAvatarControl = this.avatarControl.get()) != null) {
            sLAvatarControl.setCameraManualControl(false);
            sLAvatarControl.setAgentHeading(this.neutralAgentHeading);
        }
        CardboardControlsBinding cardboardControlsBinding4 = this.binding;
        if (cardboardControlsBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding4 = null;
        }
        cardboardControlsBinding4.moveButtonsLayout.setVisibility(8);
        CardboardControlsBinding cardboardControlsBinding5 = this.binding;
        if (cardboardControlsBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding = cardboardControlsBinding5;
        }
        cardboardControlsBinding.buttonStandUp.setVisibility(8);
        this.ownAvatarVisible = false;
    }

    public final void onNewExternalTexture(GLExternalTexture gLExternalTexture) {
        Intrinsics.checkNotNullParameter(gLExternalTexture, "gLExternalTexture");
        this.externalTextureRef.set(gLExternalTexture);
        View viewFindViewById = findViewById(R.id.controls_placeholder);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.render.CardboardControlsPlaceholder");
        ((CardboardControlsPlaceholder) viewFindViewById).setFixedSize(gLExternalTexture.getWidth(), gLExternalTexture.getHeight());
    }

    private final void onPickedAvatarNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.cardboardObjectName.setText(chatterNameRetriever.getResolvedName());
    }

    private final void onSelectedObjectProfile(SLObjectProfileData sLObjectProfileData) {
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.cardboardObjectName.setText(sLObjectProfileData.name().or(getString(R.string.object_name_loading)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onViewsInvalidated() {
        if (this.viewDrawPosted.getAndSet(true)) {
            return;
        }
        Debug.Printf("Cardboard: posting draw views", new Object[0]);
        this.handler.post(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda10
            @Override // java.lang.Runnable
            public final void run() {
                CardboardActivity.onViewsInvalidated$lambda$17(CardboardActivity.this);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewsInvalidated$lambda$17(CardboardActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.drawViews();
    }

    private final void onVoiceActiveChatter(ChatterID chatterID) {
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.cardboardVoiceStatusView.setChatterID(chatterID);
        if (this.userManager == null || chatterID == null) {
            this.voiceChatInfo.unsubscribe();
            return;
        }
        SubscriptionData<ChatterID, VoiceChatInfo> subscriptionData = this.voiceChatInfo;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getVoiceChatInfo(), chatterID);
    }

    private final void onVoiceChatInfo(VoiceChatInfo voiceChatInfoData) {
        updateVoiceIndication();
    }

    private final void onVoiceLoginStatusChanged(Boolean bool) {
        updateVoiceIndication();
    }

    public final boolean onVrTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        return onVrTouchInternal(motionEvent, false);
    }

    private final boolean onVrTouchInternal(MotionEvent motionEvent, boolean z) {
        String str;
        int actionMasked = motionEvent.getActionMasked();
        switch (actionMasked) {
            case 0:
                str = "down";
                break;
            case 1:
                str = "up";
                break;
            default:
                str = null;
                break;
        }
        if (str != null) {
            View view = this.hoveringOverButton;
            Integer numValueOf = Integer.valueOf(view != null ? view.getId() : -1);
            View view2 = this.hoveringPressedButton;
            Debug.Printf("Cardboard: vr touch %s, hover over %d, hover pressed %d", str, numValueOf, Integer.valueOf(view2 != null ? view2.getId() : -1));
        }
        if (this.hoveringPressedButton != null && actionMasked == 1) {
            Debug.Printf("Cardboard: touch act: release on button %s", this.hoveringPressedButton);
            View view3 = this.hoveringPressedButton;
            Intrinsics.checkNotNull(view3);
            view3.dispatchTouchEvent(motionEvent);
            this.hoveringPressedButton = null;
            return true;
        }
        if (this.currentControlsPage == ControlsPage.pageDefault) {
            if (this.hoveringOverButton == null) {
                if (!z) {
                    switch (actionMasked) {
                        case 0:
                            startWalking(true);
                            return false;
                        case 1:
                            stopWalking();
                            return false;
                        default:
                            Debug.Printf("Cardboard: MotionEvent: %s", motionEvent.toString());
                            return false;
                    }
                }
                return false;
            }
            if (CollectionsKt.contains(this.touchActivatedButtons, this.hoveringOverButton) && actionMasked == 0) {
                Debug.Printf("Cardboard: touch act: press on button %s", this.hoveringOverButton);
                this.hoveringPressedButton = this.hoveringOverButton;
                View view4 = this.hoveringOverButton;
                Intrinsics.checkNotNull(view4);
                view4.dispatchTouchEvent(motionEvent);
                return false;
            }
            return false;
        }
        return false;
    }

    public final void setControlsPage(ControlsPage controlsPage) {
        Intrinsics.checkNotNullParameter(controlsPage, "controlsPage");
        ControlsPage[] valuesCustom = ControlsPage.INSTANCE.valuesCustom();
        int length = valuesCustom.length;
        for (int i = 0; i < length; i++) {
            ControlsPage controlsPage2 = valuesCustom[i];
            findViewById(controlsPage2.getPageViewId()).setVisibility(controlsPage2 == controlsPage ? 0 : 4);
        }
        this.currentControlsPage = controlsPage;
    }

    public final void showSpeechRecognitionError(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        CardboardControlsBinding cardboardControlsBinding2 = null;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.speakNowText.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding3 = this.binding;
        if (cardboardControlsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding3 = null;
        }
        cardboardControlsBinding3.speakLevelIndicator.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding4 = this.binding;
        if (cardboardControlsBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding4 = null;
        }
        cardboardControlsBinding4.buttonSpeechSend.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding5 = this.binding;
        if (cardboardControlsBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding2 = cardboardControlsBinding5;
        }
        cardboardControlsBinding2.speechRecognitionResults.setText(str);
        this.isSpeechFinished = true;
    }

    private final void startWalking(boolean z) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            this.isWalking = true;
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            SLAvatarControl sLAvatarControl = modules.getAvatarControl();
            sLAvatarControl.setAgentHeading(this.headAgentHeading);
            sLAvatarControl.StartAgentMotion(z ? 2 : 4);
        }
    }

    private final void stopWalking() {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            modules.getAvatarControl().StopAgentMotion();
            this.isWalking = false;
        }
    }

    private final void updateDrawingEnabled() {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data == null || this.renderSettings == null) {
            return;
        }
        if (this.isResumed) {
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            SLDrawDistance drawDistance = modules.getDrawDistance();
            RenderSettings renderSettings = this.renderSettings;
            Intrinsics.checkNotNull(renderSettings);
            drawDistance.Enable3DView(renderSettings.drawDistance);
            return;
        }
        SLModules modules2 = data.getModules();
        Intrinsics.checkNotNull(modules2);
        modules2.getDrawDistance().Disable3DView();
    }

    public final void updateExternalTexturePointer() {
        int i;
        int i2;
        if (this.hitPointUpdatePosted.getAndSet(false)) {
            synchronized (this.hitPointLock) {
                i = this.postedHitPointX;
                i2 = this.postedHitPointY;
                Unit unit = Unit.INSTANCE;
            }
            onExternalTexturePointer(i, i2);
        }
    }

    private final void updateObjectPanel() {
        ObjectIntersectInfo objectIntersectInfo = this.pickedObject.get();
        CardboardControlsBinding cardboardControlsBinding = null;
        SLObjectInfo sLObjectInfo = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        if (sLObjectInfo == null) {
            setControlsPage(ControlsPage.pageDefault);
            return;
        }
        if (sLObjectInfo.isAvatar()) {
            CardboardControlsBinding cardboardControlsBinding2 = this.binding;
            if (cardboardControlsBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                cardboardControlsBinding2 = null;
            }
            cardboardControlsBinding2.objectSitButton.setVisibility(8);
            CardboardControlsBinding cardboardControlsBinding3 = this.binding;
            if (cardboardControlsBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                cardboardControlsBinding3 = null;
            }
            cardboardControlsBinding3.objectTouchButton.setVisibility(8);
            CardboardControlsBinding cardboardControlsBinding4 = this.binding;
            if (cardboardControlsBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                cardboardControlsBinding = cardboardControlsBinding4;
            }
            cardboardControlsBinding.objectChatButton.setVisibility(0);
            return;
        }
        CardboardControlsBinding cardboardControlsBinding5 = this.binding;
        if (cardboardControlsBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding5 = null;
        }
        cardboardControlsBinding5.objectSitButton.setVisibility(0);
        CardboardControlsBinding cardboardControlsBinding6 = this.binding;
        if (cardboardControlsBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding6 = null;
        }
        cardboardControlsBinding6.objectTouchButton.setVisibility(sLObjectInfo.isTouchable() ? 0 : 8);
        CardboardControlsBinding cardboardControlsBinding7 = this.binding;
        if (cardboardControlsBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding = cardboardControlsBinding7;
        }
        cardboardControlsBinding.objectChatButton.setVisibility(8);
    }

    private final void updateVoiceIndication() {
        boolean isVoiceLoggedIn = isVoiceLoggedIn();
        CurrentLocationInfo data = this.currentLocationInfo.getData();
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        CardboardControlsBinding cardboardControlsBinding2 = null;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.cardboardVoiceStatusView.setCanConnect((!isVoiceLoggedIn || data == null || data.getParcelVoiceChannel() == null) ? false : true);
        ChatterID data2 = this.voiceActiveChatter.getData();
        VoiceChatInfo data3 = this.voiceChatInfo.getData();
        if (data2 == null || data3 == null || data3.getState() == VoiceChatInfo.VoiceChatState.None) {
            CardboardControlsBinding cardboardControlsBinding3 = this.binding;
            if (cardboardControlsBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                cardboardControlsBinding2 = cardboardControlsBinding3;
            }
            cardboardControlsBinding2.buttonSpeak.setVisibility(0);
            return;
        }
        CardboardControlsBinding cardboardControlsBinding4 = this.binding;
        if (cardboardControlsBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding2 = cardboardControlsBinding4;
        }
        cardboardControlsBinding2.buttonSpeak.setVisibility(4);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean acceptsDetailFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        if (ContactsFragment.class.isAssignableFrom(cls)) {
            return true;
        }
        return ChatFragment.class.isAssignableFrom(cls);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(keyEvent, "keyEvent");
        Debug.Printf("Cardboard: dispatch key event: keycode %d", Integer.valueOf(keyEvent.getKeyCode()));
        if (this.avatarControl.get() != null) {
            switch (keyEvent.getKeyCode()) {
                case 19:
                    if (keyEvent.getAction() == 0) {
                        this.keypadActive.set(true);
                        handleMoveControl(MoveControl.Forward, 1.0f);
                    } else if (keyEvent.getAction() == 1) {
                        handleMoveControl(MoveControl.Forward, 0.0f);
                    }
                    return true;
                case 20:
                    if (keyEvent.getAction() == 0) {
                        this.keypadActive.set(true);
                        handleMoveControl(MoveControl.Backward, 1.0f);
                    } else if (keyEvent.getAction() == 1) {
                        handleMoveControl(MoveControl.Backward, 0.0f);
                    }
                    return true;
                case 21:
                    if (keyEvent.getAction() == 0) {
                        handleMoveControl(MoveControl.Left, 1.0f);
                    } else if (keyEvent.getAction() == 1) {
                        handleMoveControl(MoveControl.Left, 0.0f);
                    }
                    return true;
                case 22:
                    if (keyEvent.getAction() == 0) {
                        this.keypadActive.set(true);
                        handleMoveControl(MoveControl.Right, 1.0f);
                    } else if (keyEvent.getAction() == 1) {
                        handleMoveControl(MoveControl.Right, 0.0f);
                    }
                    return true;
                case 23:
                    return true;
                case 62:
                case 96:
                    if (keyEvent.getAction() == 0) {
                        onExternalButtonAction(true);
                    } else if (keyEvent.getAction() == 1) {
                        onExternalButtonAction(false);
                    }
                    return true;
            }
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity
    protected boolean handleBackPressed() {
        if (this.currentControlsPage != ControlsPage.pageDetails) {
            return false;
        }
        return super.handleBackPressed();
    }

    private final boolean onHover(View view, MotionEvent motionEvent) {
        switch (motionEvent.getActionMasked()) {
            case 9:
                return this.hoverListener.onHoverEnter(view);
            case 10:
                return this.hoverListener.onHoverExit(view);
            default:
                return false;
        }
    }

    private final void onVoiceCallButton(View view) {
        SLAgentCircuit data = this.agentCircuit.getData();
        CurrentLocationInfo data2 = this.currentLocationInfo.getData();
        if (!this.voiceEnabled || data == null || !isVoiceLoggedIn() || data2 == null || data2.getParcelVoiceChannel() == null) {
            return;
        }
        SLModules modules = data.getModules();
        Intrinsics.checkNotNull(modules);
        SLVoice voice = modules.getVoice();
        VoiceChannelInfo parcelVoiceChannel = data2.getParcelVoiceChannel();
        Intrinsics.checkNotNull(parcelVoiceChannel);
        voice.nearbyVoiceChatRequest(parcelVoiceChannel);
    }

    public final boolean onAimControlsTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        Debug.Printf("Cardboard: aim controls touched, view %s", view);
        if (motionEvent.getActionMasked() == 1) {
            this.touchRequested.set(true);
        }
        return true;
    }

    public final boolean onCamButtonTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        float f = 1.0f;
        float f2 = -1.0f;
        Debug.Printf("Cardboard: cam button: event %s button %s", motionEvent, view);
        SLAvatarControl sLAvatarControl = this.avatarControl.get();
        if (sLAvatarControl != null) {
            if (motionEvent.getActionMasked() != 0) {
                if (motionEvent.getActionMasked() == 1) {
                    sLAvatarControl.stopCameraManualControl();
                }
            } else {
                switch (view.getId()) {
                    case R.id.button_move_backward /* com.lumiyaviewer.lumiya.R.id.button_move_backward */:
                        f = 0.0f;
                        break;
                    case R.id.button_move_forward /* com.lumiyaviewer.lumiya.R.id.button_move_forward */:
                        f2 = 1.0f;
                        f = 0.0f;
                        break;
                    case R.id.button_turn_left /* com.lumiyaviewer.lumiya.R.id.button_turn_left */:
                        f2 = 0.0f;
                        break;
                    case R.id.button_turn_right /* com.lumiyaviewer.lumiya.R.id.button_turn_right */:
                        f = -1.0f;
                        f2 = 0.0f;
                        break;
                    default:
                        f = 0.0f;
                        f2 = 0.0f;
                        break;
                }
                sLAvatarControl.startCameraManualControl(0.0f, f2, 0.0f, f);
            }
        }
        return true;
    }

    public final void onChatButton() {
        if (this.userManager != null) {
            setControlsPage(ControlsPage.pageDetails);
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            Bundle makeFragmentArguments = ActivityUtils.makeFragmentArguments(userManager.getUserID(), null);
            makeFragmentArguments.putBoolean(VR_MODE_TAG, true);
            DetailsActivity.INSTANCE.showEmbeddedDetails(this, ContactsFragment.class, makeFragmentArguments);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        CardboardControlsBinding cardboardControlsBinding;
        setTheme(com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Light);
        super.onCreate(bundle);
        requestWindowFeature(1);
        getWindow().setFlags(1024, 1024);
        this.fullscreenMode = new FullscreenMode(getWindow());
        setContentView(R.layout.cardboard_layout);
        this.userManager = ActivityUtils.getUserManager(getIntent());
        if (this.userManager == null) {
            finish();
            return;
        }
        UserManager um = this.userManager;
        Intrinsics.checkNotNull(um);
        AndroidCompat.trySetVrModeEnabled(this, true);
        AndroidCompat.setSustainedPerformanceMode(this, true);
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext());
        Intrinsics.checkNotNullExpressionValue(defaultSharedPreferences, "getDefaultSharedPreferences(...)");
        this.renderSettings = new RenderSettings(defaultSharedPreferences);
        this.stateHandler = new Handler(Looper.getMainLooper());
        Debug.Printf("Cardboard: creating VR view", new Object[0]);
        GlobalOptions globalOptions = GlobalOptions.INSTANCE.getInstance();
        View viewFindViewById = findViewById(R.id.controls_placeholder);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.render.CardboardControlsPlaceholder");
        CardboardControlsPlaceholder cardboardControlsPlaceholder = (CardboardControlsPlaceholder) viewFindViewById;
        CardboardControlsBinding cardboardControlsBindingInflate = CardboardControlsBinding.inflate(getLayoutInflater(), cardboardControlsPlaceholder, true);
        Intrinsics.checkNotNullExpressionValue(cardboardControlsBindingInflate, "inflate(...)");
        this.binding = cardboardControlsBindingInflate;
        CardboardControlsBinding cardboardControlsBinding2 = this.binding;
        if (cardboardControlsBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding2 = null;
        }
        this.onScreenControlsLayout = cardboardControlsBinding2.getRoot();
        cardboardControlsPlaceholder.setOnViewInvalidateListener(new CardboardControlsPlaceholder.OnViewInvalidateListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity.onCreate.1
            @Override // com.lumiyaviewer.lumiya.ui.render.CardboardControlsPlaceholder.OnViewInvalidateListener
            public void onViewInvalidated() {
                CardboardActivity.this.onViewsInvalidated();
            }
        });
        int applyDimension = (int) TypedValue.applyDimension(2, 16.0f, getResources().getDisplayMetrics());
        this.voiceViewHeightAllowance = globalOptions.getVoiceEnabled() ? (int) TypedValue.applyDimension(1, VOICE_VIEW_HEIGHT_ALLOWANCE_DP, getResources().getDisplayMetrics()) : 0;
        Handler handler = this.stateHandler;
        Intrinsics.checkNotNull(handler);
        WorldViewRenderer createdRenderer = new WorldViewRenderer(handler, true, um, applyDimension);
        this.renderer = createdRenderer;
        RenderSettings renderSettings = this.renderSettings;
        Intrinsics.checkNotNull(renderSettings);
        createdRenderer.setDrawDistance(renderSettings.drawDistance);
        RenderSettings renderSettings2 = this.renderSettings;
        Intrinsics.checkNotNull(renderSettings2);
        createdRenderer.setAvatarCountLimit(renderSettings2.avatarCountLimit);
        createdRenderer.setForcedTime(globalOptions.getForceDaylightTime(), globalOptions.getForceDaylightHour());
        VrRuntime runtime = VrRuntimeSelector.selectRuntime(this, getIntent());
        this.vrRuntime = runtime;
        VrSession session = runtime.createSession(this, this.vrSessionListener);
        this.vrSession = session;
        session.setRenderer(this.stereoRenderer);
        session.setInputListener(this.vrInputListener);
        Debug.Printf("Cardboard: has magnet: %b", Boolean.valueOf(session.hasMagnet()));
        View viewFindViewById2 = findViewById(R.id.vr_view_placeholder);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.FrameLayout");
        ((FrameLayout) viewFindViewById2).addView(session.getView(), new FrameLayout.LayoutParams(-1, -1));
        session.setOnTriggerListener(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                CardboardActivity.onCreate$lambda$19(CardboardActivity.this);
            }
        });
        CardboardControlsBinding cardboardControlsBinding3 = this.binding;
        if (cardboardControlsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding3 = null;
        }
        cardboardControlsBinding3.buttonChat.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda35
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$20(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding4 = this.binding;
        if (cardboardControlsBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding4 = null;
        }
        cardboardControlsBinding4.cardboardNoButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$21(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding5 = this.binding;
        if (cardboardControlsBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding5 = null;
        }
        cardboardControlsBinding5.objectChatButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$22(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding6 = this.binding;
        if (cardboardControlsBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding6 = null;
        }
        cardboardControlsBinding6.objectSitButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$23(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding7 = this.binding;
        if (cardboardControlsBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding7 = null;
        }
        cardboardControlsBinding7.objectTouchButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$24(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding8 = this.binding;
        if (cardboardControlsBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding8 = null;
        }
        cardboardControlsBinding8.buttonSpeak.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$25(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding9 = this.binding;
        if (cardboardControlsBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding9 = null;
        }
        cardboardControlsBinding9.buttonSpeechSend.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$26(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding10 = this.binding;
        if (cardboardControlsBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding10 = null;
        }
        cardboardControlsBinding10.buttonStandUp.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$27(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding11 = this.binding;
        if (cardboardControlsBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding11 = null;
        }
        cardboardControlsBinding11.buttonTouch.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$28(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding12 = this.binding;
        if (cardboardControlsBinding12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding12 = null;
        }
        cardboardControlsBinding12.cardboardYesButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CardboardActivity.onCreate$lambda$29(CardboardActivity.this, view);
            }
        });
        CardboardControlsBinding cardboardControlsBinding13 = this.binding;
        if (cardboardControlsBinding13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding13 = null;
        }
        cardboardControlsBinding13.cardboardAimControls.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda22
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$30(CardboardActivity.this, view, motionEvent);
            }
        });
        CardboardControlsBinding cardboardControlsBinding14 = this.binding;
        if (cardboardControlsBinding14 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding14 = null;
        }
        cardboardControlsBinding14.cardboardSpeakControls.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda29
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$31(CardboardActivity.this, view, motionEvent);
            }
        });
        CardboardControlsBinding cardboardControlsBinding15 = this.binding;
        if (cardboardControlsBinding15 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding15 = null;
        }
        cardboardControlsBinding15.cardboardObjectControls.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda30
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$32(CardboardActivity.this, view, motionEvent);
            }
        });
        CardboardControlsBinding cardboardControlsBinding16 = this.binding;
        if (cardboardControlsBinding16 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding16 = null;
        }
        cardboardControlsBinding16.cardboardScriptDialog.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda31
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$33(CardboardActivity.this, view, motionEvent);
            }
        });
        CardboardControlsBinding cardboardControlsBinding17 = this.binding;
        if (cardboardControlsBinding17 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding17 = null;
        }
        cardboardControlsBinding17.cardboardYesnoDialog.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda32
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$34(CardboardActivity.this, view, motionEvent);
            }
        });
        View[] viewArr = new View[4];
        CardboardControlsBinding cardboardControlsBinding18 = this.binding;
        if (cardboardControlsBinding18 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding18 = null;
        }
        ImageButton buttonMoveForward = cardboardControlsBinding18.buttonMoveForward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveForward, "buttonMoveForward");
        viewArr[0] = buttonMoveForward;
        CardboardControlsBinding cardboardControlsBinding19 = this.binding;
        if (cardboardControlsBinding19 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding19 = null;
        }
        ImageButton buttonMoveBackward = cardboardControlsBinding19.buttonMoveBackward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveBackward, "buttonMoveBackward");
        viewArr[1] = buttonMoveBackward;
        CardboardControlsBinding cardboardControlsBinding20 = this.binding;
        if (cardboardControlsBinding20 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding20 = null;
        }
        ImageButton buttonTurnLeft = cardboardControlsBinding20.buttonTurnLeft;
        Intrinsics.checkNotNullExpressionValue(buttonTurnLeft, "buttonTurnLeft");
        viewArr[2] = buttonTurnLeft;
        CardboardControlsBinding cardboardControlsBinding21 = this.binding;
        if (cardboardControlsBinding21 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding21 = null;
        }
        ImageButton buttonTurnRight = cardboardControlsBinding21.buttonTurnRight;
        Intrinsics.checkNotNullExpressionValue(buttonTurnRight, "buttonTurnRight");
        viewArr[3] = buttonTurnRight;
        int i = 0;
        for (int i2 = 4; i < i2; i2 = 4) {
            viewArr[i].setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda33
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return CardboardActivity.onCreate$lambda$35(CardboardActivity.this, view, motionEvent);
                }
            });
            i++;
            viewArr = viewArr;
        }
        View[] viewArr2 = new View[14];
        CardboardControlsBinding cardboardControlsBinding22 = this.binding;
        if (cardboardControlsBinding22 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding22 = null;
        }
        ImageButton buttonTouch = cardboardControlsBinding22.buttonTouch;
        Intrinsics.checkNotNullExpressionValue(buttonTouch, "buttonTouch");
        viewArr2[0] = buttonTouch;
        CardboardControlsBinding cardboardControlsBinding23 = this.binding;
        if (cardboardControlsBinding23 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding23 = null;
        }
        ImageButton buttonSpeak = cardboardControlsBinding23.buttonSpeak;
        Intrinsics.checkNotNullExpressionValue(buttonSpeak, "buttonSpeak");
        viewArr2[1] = buttonSpeak;
        CardboardControlsBinding cardboardControlsBinding24 = this.binding;
        if (cardboardControlsBinding24 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding24 = null;
        }
        ImageButton buttonChat = cardboardControlsBinding24.buttonChat;
        Intrinsics.checkNotNullExpressionValue(buttonChat, "buttonChat");
        viewArr2[2] = buttonChat;
        CardboardControlsBinding cardboardControlsBinding25 = this.binding;
        if (cardboardControlsBinding25 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding25 = null;
        }
        ImageButton buttonSpeechSend = cardboardControlsBinding25.buttonSpeechSend;
        Intrinsics.checkNotNullExpressionValue(buttonSpeechSend, "buttonSpeechSend");
        viewArr2[3] = buttonSpeechSend;
        CardboardControlsBinding cardboardControlsBinding26 = this.binding;
        if (cardboardControlsBinding26 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding26 = null;
        }
        ImageButton objectSitButton = cardboardControlsBinding26.objectSitButton;
        Intrinsics.checkNotNullExpressionValue(objectSitButton, "objectSitButton");
        viewArr2[4] = objectSitButton;
        CardboardControlsBinding cardboardControlsBinding27 = this.binding;
        if (cardboardControlsBinding27 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding27 = null;
        }
        ImageButton objectTouchButton = cardboardControlsBinding27.objectTouchButton;
        Intrinsics.checkNotNullExpressionValue(objectTouchButton, "objectTouchButton");
        viewArr2[5] = objectTouchButton;
        CardboardControlsBinding cardboardControlsBinding28 = this.binding;
        if (cardboardControlsBinding28 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding28 = null;
        }
        ImageButton objectChatButton = cardboardControlsBinding28.objectChatButton;
        Intrinsics.checkNotNullExpressionValue(objectChatButton, "objectChatButton");
        viewArr2[6] = objectChatButton;
        CardboardControlsBinding cardboardControlsBinding29 = this.binding;
        if (cardboardControlsBinding29 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding29 = null;
        }
        ImageButton buttonMoveForward2 = cardboardControlsBinding29.buttonMoveForward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveForward2, "buttonMoveForward");
        viewArr2[7] = buttonMoveForward2;
        CardboardControlsBinding cardboardControlsBinding30 = this.binding;
        if (cardboardControlsBinding30 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding30 = null;
        }
        ImageButton buttonMoveBackward2 = cardboardControlsBinding30.buttonMoveBackward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveBackward2, "buttonMoveBackward");
        viewArr2[8] = buttonMoveBackward2;
        CardboardControlsBinding cardboardControlsBinding31 = this.binding;
        if (cardboardControlsBinding31 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding31 = null;
        }
        ImageButton buttonTurnLeft2 = cardboardControlsBinding31.buttonTurnLeft;
        Intrinsics.checkNotNullExpressionValue(buttonTurnLeft2, "buttonTurnLeft");
        viewArr2[9] = buttonTurnLeft2;
        CardboardControlsBinding cardboardControlsBinding32 = this.binding;
        if (cardboardControlsBinding32 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding32 = null;
        }
        ImageButton buttonTurnRight2 = cardboardControlsBinding32.buttonTurnRight;
        Intrinsics.checkNotNullExpressionValue(buttonTurnRight2, "buttonTurnRight");
        viewArr2[10] = buttonTurnRight2;
        CardboardControlsBinding cardboardControlsBinding33 = this.binding;
        if (cardboardControlsBinding33 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding33 = null;
        }
        ImageButton buttonStandUp = cardboardControlsBinding33.buttonStandUp;
        Intrinsics.checkNotNullExpressionValue(buttonStandUp, "buttonStandUp");
        viewArr2[11] = buttonStandUp;
        CardboardControlsBinding cardboardControlsBinding34 = this.binding;
        if (cardboardControlsBinding34 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding34 = null;
        }
        ImageButton cardboardYesButton = cardboardControlsBinding34.cardboardYesButton;
        Intrinsics.checkNotNullExpressionValue(cardboardYesButton, "cardboardYesButton");
        viewArr2[12] = cardboardYesButton;
        CardboardControlsBinding cardboardControlsBinding35 = this.binding;
        if (cardboardControlsBinding35 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding35 = null;
        }
        ImageButton cardboardNoButton = cardboardControlsBinding35.cardboardNoButton;
        Intrinsics.checkNotNullExpressionValue(cardboardNoButton, "cardboardNoButton");
        viewArr2[13] = cardboardNoButton;
        int i3 = 0;
        while (i3 < 14) {
            View view = viewArr2[i3];
            view.setAlpha(0.5f);
            view.setOnHoverListener(this.onHoverListener);
            i3++;
            viewArr2 = viewArr2;
        }
        Set<View> set = this.touchActivatedButtons;
        CardboardControlsBinding cardboardControlsBinding36 = this.binding;
        if (cardboardControlsBinding36 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding36 = null;
        }
        ImageButton buttonMoveForward3 = cardboardControlsBinding36.buttonMoveForward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveForward3, "buttonMoveForward");
        set.add(buttonMoveForward3);
        Set<View> set2 = this.touchActivatedButtons;
        CardboardControlsBinding cardboardControlsBinding37 = this.binding;
        if (cardboardControlsBinding37 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding37 = null;
        }
        ImageButton buttonMoveBackward3 = cardboardControlsBinding37.buttonMoveBackward;
        Intrinsics.checkNotNullExpressionValue(buttonMoveBackward3, "buttonMoveBackward");
        set2.add(buttonMoveBackward3);
        Set<View> set3 = this.touchActivatedButtons;
        CardboardControlsBinding cardboardControlsBinding38 = this.binding;
        if (cardboardControlsBinding38 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding38 = null;
        }
        ImageButton buttonTurnLeft3 = cardboardControlsBinding38.buttonTurnLeft;
        Intrinsics.checkNotNullExpressionValue(buttonTurnLeft3, "buttonTurnLeft");
        set3.add(buttonTurnLeft3);
        Set<View> set4 = this.touchActivatedButtons;
        CardboardControlsBinding cardboardControlsBinding39 = this.binding;
        if (cardboardControlsBinding39 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding39 = null;
        }
        ImageButton buttonTurnRight3 = cardboardControlsBinding39.buttonTurnRight;
        Intrinsics.checkNotNullExpressionValue(buttonTurnRight3, "buttonTurnRight");
        set4.add(buttonTurnRight3);
        CardboardControlsBinding cardboardControlsBinding40 = this.binding;
        if (cardboardControlsBinding40 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding40 = null;
        }
        cardboardControlsBinding40.buttonStandUp.setVisibility(8);
        CardboardControlsBinding cardboardControlsBinding41 = this.binding;
        if (cardboardControlsBinding41 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding41 = null;
        }
        cardboardControlsBinding41.moveButtonsLayout.setVisibility(8);
        CardboardControlsBinding cardboardControlsBinding42 = this.binding;
        if (cardboardControlsBinding42 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding42 = null;
        }
        cardboardControlsBinding42.cardboardVoiceStatusView.setShowActiveChatterName(true);
        CardboardControlsBinding cardboardControlsBinding43 = this.binding;
        if (cardboardControlsBinding43 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding43 = null;
        }
        cardboardControlsBinding43.cardboardVoiceStatusView.hideBackground();
        CardboardControlsBinding cardboardControlsBinding44 = this.binding;
        if (cardboardControlsBinding44 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding44 = null;
        }
        cardboardControlsBinding44.cardboardVoiceStatusView.setLightTheme();
        CardboardControlsBinding cardboardControlsBinding45 = this.binding;
        if (cardboardControlsBinding45 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding45 = null;
        }
        cardboardControlsBinding45.cardboardVoiceStatusView.enableHover(this.hoverListener);
        CardboardControlsBinding cardboardControlsBinding46 = this.binding;
        if (cardboardControlsBinding46 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding46 = null;
        }
        cardboardControlsBinding46.cardboardVoiceStatusView.setOnCallButtonListener(this.onVoiceCallButtonListener);
        int applyDimension2 = (int) TypedValue.applyDimension(1, 1.0f, getResources().getDisplayMetrics());
        for (int i4 : dialogButtonIds) {
            View viewFindViewById3 = findViewById(i4);
            Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.Button");
            Button button = (Button) viewFindViewById3;
            button.setAlpha(0.5f);
            button.setOnHoverListener(this.onHoverListener);
            button.setOnClickListener(this.onDialogButtonClick);
            button.setPadding(applyDimension2, applyDimension2, applyDimension2, applyDimension2);
            button.setCompoundDrawablePadding(applyDimension2);
        }
        getDialogQuestionText().setTextColor(-1);
        CardboardActivity cardboardActivity = this;
        CardboardControlsBinding cardboardControlsBinding47 = this.binding;
        if (cardboardControlsBinding47 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding47 = null;
        }
        this.fadingTextViewLog = new FadingTextViewLog(um, cardboardActivity, cardboardControlsBinding47.cardboardIms, -1, 0);
        setControlsPage(ControlsPage.pageDefault);
        CardboardControlsBinding cardboardControlsBinding48 = this.binding;
        if (cardboardControlsBinding48 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding48 = null;
        }
        cardboardControlsBinding48.speechRecognitionResults.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity.onCreate.19
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                CardboardControlsBinding cardboardControlsBinding49 = CardboardActivity.this.binding;
                CardboardControlsBinding cardboardControlsBinding50 = null;
                if (cardboardControlsBinding49 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding49 = null;
                }
                int height = cardboardControlsBinding49.speechRecognitionResults.getHeight();
                CardboardControlsBinding cardboardControlsBinding51 = CardboardActivity.this.binding;
                if (cardboardControlsBinding51 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding51 = null;
                }
                int height2 = height / cardboardControlsBinding51.speechRecognitionResults.getLineHeight();
                Debug.Printf("Cardboard: setting max lines = %d", Integer.valueOf(height2));
                int i5 = height2 >= 1 ? height2 : 1;
                CardboardControlsBinding cardboardControlsBinding52 = CardboardActivity.this.binding;
                if (cardboardControlsBinding52 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding52 = null;
                }
                if (cardboardControlsBinding52.speechRecognitionResults.getMaxLines() != i5) {
                    CardboardControlsBinding cardboardControlsBinding53 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding53 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        cardboardControlsBinding53 = null;
                    }
                    cardboardControlsBinding53.speechRecognitionResults.setMaxLines(i5);
                    CardboardControlsBinding cardboardControlsBinding54 = CardboardActivity.this.binding;
                    if (cardboardControlsBinding54 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        cardboardControlsBinding50 = cardboardControlsBinding54;
                    }
                    cardboardControlsBinding50.speechRecognitionResults.setEllipsize(TextUtils.TruncateAt.END);
                }
            }
        });
        CardboardControlsBinding cardboardControlsBinding49 = this.binding;
        if (cardboardControlsBinding49 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        } else {
            cardboardControlsBinding = cardboardControlsBinding49;
        }
        cardboardControlsBinding.cardboardPrimaryControls.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity.onCreate.20
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                CardboardActivity cardboardActivity2 = CardboardActivity.this;
                CardboardControlsBinding cardboardControlsBinding50 = CardboardActivity.this.binding;
                CardboardControlsBinding cardboardControlsBinding51 = null;
                if (cardboardControlsBinding50 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding50 = null;
                }
                int top = cardboardControlsBinding50.buttonTouch.getTop();
                CardboardControlsBinding cardboardControlsBinding52 = CardboardActivity.this.binding;
                if (cardboardControlsBinding52 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding52 = null;
                }
                cardboardActivity2.primaryButtonsViewBottom = top + cardboardControlsBinding52.buttonTouch.getHeight();
                CardboardActivity cardboardActivity3 = CardboardActivity.this;
                CardboardControlsBinding cardboardControlsBinding53 = CardboardActivity.this.binding;
                if (cardboardControlsBinding53 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    cardboardControlsBinding51 = cardboardControlsBinding53;
                }
                cardboardActivity3.moveButtonsTop = cardboardControlsBinding51.moveButtonsLayout.getTop();
            }
        });
        session.setOnTouchListener(new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.CardboardActivity$$ExternalSyntheticLambda34
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view2, MotionEvent motionEvent) {
                return CardboardActivity.onCreate$lambda$36(CardboardActivity.this, view2, motionEvent);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$19(CardboardActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onCardboardTrigger();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$20(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onChatButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$21(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onNoButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$22(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectChat();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$23(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectSit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$24(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectTouch();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$25(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onSpeakButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$26(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onSpeechSendButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$27(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onStandUpButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$28(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onTouchButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$29(CardboardActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onYesButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$30(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onAimControlsTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$31(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onSpeakControlsTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$32(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onObjectControlsTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$33(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onScriptDialogOutsideTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$34(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onYesNoOutsideTouch(view, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$35(CardboardActivity this$0, View v, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(v);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onCamButtonTouch(v, motionEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean onCreate$lambda$36(CardboardActivity this$0, View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        Intrinsics.checkNotNull(motionEvent);
        return this$0.onVrTouch(view, motionEvent);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        if (this.vrSession != null) {
            VrSession vrSession = this.vrSession;
            Intrinsics.checkNotNull(vrSession);
            vrSession.onDestroy();
            this.vrSession = null;
        }
        super.onDestroy();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean onDetailsStackEmpty() {
        super.onDetailsStackEmpty();
        setControlsPage(ControlsPage.pageDefault);
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager.ObjectPopupListener
    public void onNewObjectPopup(SLChatEvent sLChatEvent) {
        if (!(sLChatEvent instanceof SLChatScriptDialog)) {
            if (sLChatEvent instanceof SLChatPermissionRequestEvent) {
                this.activeYesNoEvent = (SLChatYesNoEvent) sLChatEvent;
                CardboardControlsBinding cardboardControlsBinding = this.binding;
                if (cardboardControlsBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    cardboardControlsBinding = null;
                }
                cardboardControlsBinding.cardboardYesnoText.setText(((SLChatPermissionRequestEvent) sLChatEvent).getQuestion(this));
                setControlsPage(ControlsPage.pageYesNo);
                return;
            }
            return;
        }
        if (this.currentControlsPage != ControlsPage.pageYesNo) {
            this.activeScriptDialog = (SLChatScriptDialog) sLChatEvent;
            setControlsPage(ControlsPage.pageScriptDialog);
            String[] buttons = ((SLChatScriptDialog) sLChatEvent).getButtons();
            if (buttons == null) {
                buttons = new String[0];
            }
            int length = dialogButtonIds.length;
            for (int i = 0; i < length; i++) {
                View viewFindViewById = findViewById(dialogButtonIds[i]);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Button");
                Button button = (Button) viewFindViewById;
                if (i < buttons.length) {
                    button.setVisibility(0);
                    button.setText(buttons[i]);
                } else {
                    button.setVisibility(8);
                }
            }
            getDialogQuestionText().setText(((SLChatScriptDialog) sLChatEvent).getRawText());
        }
    }

    public final void onNoButton() {
        if (this.activeYesNoEvent != null && this.userManager != null) {
            SLChatYesNoEvent sLChatYesNoEvent = this.activeYesNoEvent;
            Intrinsics.checkNotNull(sLChatYesNoEvent);
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            sLChatYesNoEvent.onYesAction(this, userManager);
            this.activeYesNoEvent = null;
        }
        handlePickedObject(null);
        setControlsPage(ControlsPage.pageDefault);
    }

    public final void onObjectChat() {
        SLAgentCircuit data = this.agentCircuit.getData();
        ObjectIntersectInfo objectIntersectInfo = this.pickedObject.get();
        SLObjectInfo sLObjectInfo = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        if (data == null || sLObjectInfo == null || this.userManager == null || !sLObjectInfo.isAvatar()) {
            return;
        }
        ChatterID.Companion companion = ChatterID.INSTANCE;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        startDictation(companion.getUserChatterID(userManager.getUserID(), sLObjectInfo.getId()));
    }

    public final boolean onObjectControlsTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        if (motionEvent.getActionMasked() == 1) {
            handlePickedObject(null);
            setControlsPage(ControlsPage.pageDefault);
        }
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.slproto.users.manager.ObjectPopupsManager.ObjectPopupListener
    public void onObjectPopupCountChanged(int i) {
    }

    public final void onObjectSit() {
        SLAgentCircuit data = this.agentCircuit.getData();
        ObjectIntersectInfo objectIntersectInfo = this.pickedObject.get();
        SLObjectInfo sLObjectInfo = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        if (data == null || sLObjectInfo == null) {
            return;
        }
        SLModules modules = data.getModules();
        Intrinsics.checkNotNull(modules);
        modules.getAvatarControl().SitOnObject(sLObjectInfo.getId());
        handlePickedObject(null);
        setControlsPage(ControlsPage.pageDefault);
    }

    public final void onObjectTouch() {
        SLAgentCircuit data = this.agentCircuit.getData();
        ObjectIntersectInfo objectIntersectInfo = this.pickedObject.get();
        SLObjectInfo sLObjectInfo = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        if (data == null || sLObjectInfo == null || sLObjectInfo.isAvatar()) {
            return;
        }
        Intrinsics.checkNotNull(objectIntersectInfo);
        if (!objectIntersectInfo.intersectInfo.faceKnown) {
            data.TouchObject(sLObjectInfo.getLocalID());
        } else {
            LLVector3 absolutePosition = sLObjectInfo.getAbsolutePosition();
            data.TouchObjectFace(sLObjectInfo, objectIntersectInfo.intersectInfo.faceID, absolutePosition.getX(), absolutePosition.getY(), absolutePosition.getZ(), objectIntersectInfo.intersectInfo.u, objectIntersectInfo.intersectInfo.v, objectIntersectInfo.intersectInfo.s, objectIntersectInfo.intersectInfo.t,
                    objectIntersectInfo.intersectInfo.nx, objectIntersectInfo.intersectInfo.ny, objectIntersectInfo.intersectInfo.nz,
                    objectIntersectInfo.intersectInfo.bx, objectIntersectInfo.intersectInfo.by, objectIntersectInfo.intersectInfo.bz,
                    0.0f, 0.0f, 0.0f);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        if (this.speechRecognizer != null) {
            SpeechRecognizer speechRecognizer = this.speechRecognizer;
            Intrinsics.checkNotNull(speechRecognizer);
            speechRecognizer.destroy();
            this.speechRecognizer = null;
        }
        this.myAvatarState.unsubscribe();
        if (this.userManager != null) {
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getObjectPopupsManager().removeObjectPopupListener(this);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.getObjectPopupsManager().removePopupWatcher(this);
            try {
                UserManager userManager3 = this.userManager;
                Intrinsics.checkNotNull(userManager3);
                userManager3.getChatterList().getActiveChattersManager().getChatEventBus().unregister(this.chatEventHandler);
                this.chatHandlerRegistered9108 = false;
            } catch (IllegalArgumentException e) {
            }
        }
        this.isResumed = false;
        updateDrawingEnabled();
        if (this.vrSession != null) {
            VrSession vrSession = this.vrSession;
            Intrinsics.checkNotNull(vrSession);
            vrSession.onPause();
        }
        this.screenOnFlagHelper.stop();
        super.onPause();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.vrSession != null) {
            VrSession vrSession = this.vrSession;
            Intrinsics.checkNotNull(vrSession);
            vrSession.onResume();
        }
        FullscreenMode fullscreenMode = this.fullscreenMode;
        if (fullscreenMode != null) {
            fullscreenMode.goFullscreen();
        }
        this.screenOnFlagHelper.start();
        if (this.speechRecognizer == null) {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                Debug.Printf("Cardboard: speech recognition is available", new Object[0]);
                this.speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
                SpeechRecognizer speechRecognizer = this.speechRecognizer;
                Intrinsics.checkNotNull(speechRecognizer);
                speechRecognizer.setRecognitionListener(this.recognitionListener);
            } else {
                Debug.Printf("Cardboard: speech recognition is not available", new Object[0]);
                this.speechRecognizer = null;
            }
        }
        this.isResumed = true;
        updateDrawingEnabled();
        if (this.userManager != null) {
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            userManager.getObjectPopupsManager().addPopupWatcher(this);
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            userManager2.getObjectPopupsManager().setObjectPopupListener(this, UIThreadExecutor.INSTANCE.getInstance());
            SubscriptionData<SubscriptionSingleKey, MyAvatarState> subscriptionData = this.myAvatarState;
            UserManager userManager3 = this.userManager;
            Intrinsics.checkNotNull(userManager3);
            subscriptionData.subscribe(userManager3.getObjectsManager().myAvatarState(), SubscriptionSingleKey.Value);
            UserManager userManager4 = this.userManager;
            Intrinsics.checkNotNull(userManager4);
            if (!this.chatHandlerRegistered9108) {
                userManager4.getChatterList().getActiveChattersManager().getChatEventBus().register(this.chatEventHandler);
                this.chatHandlerRegistered9108 = true;
            }
        }
    }

    public final boolean onScriptDialogOutsideTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        if (motionEvent.getActionMasked() == 1) {
            if (this.activeScriptDialog != null) {
                SLChatScriptDialog sLChatScriptDialog = this.activeScriptDialog;
                Intrinsics.checkNotNull(sLChatScriptDialog);
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                sLChatScriptDialog.onDialogIgnored(userManager);
                this.activeScriptDialog = null;
            }
            handlePickedObject(null);
            setControlsPage(ControlsPage.pageDefault);
        }
        return true;
    }

    public final void onSpeakButton() {
        if (this.userManager != null) {
            ChatterID.Companion companion = ChatterID.INSTANCE;
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            startDictation(companion.getLocalChatterID(userManager.getUserID()));
        }
    }

    public final boolean onSpeakControlsTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        Debug.Printf("Cardboard: speak controls touched, view %s", view);
        if (motionEvent.getActionMasked() == 1) {
            closeSpeechControls();
        }
        return true;
    }

    public final void onSpeechSendButton() {
        if (!Strings.isNullOrEmpty(this.lastSpeechRecognitionResults)) {
            if (this.userManager != null) {
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
                if (activeAgentCircuit != null && this.dictationChatterID != null) {
                    ChatterID chatterID = this.dictationChatterID;
                    Intrinsics.checkNotNull(chatterID);
                    activeAgentCircuit.SendChatMessage(chatterID, this.lastSpeechRecognitionResults);
                }
            }
            this.lastSpeechRecognitionResults = "";
        }
        closeSpeechControls();
    }

    public final void onStandUpButton() {
        SLAvatarControl sLAvatarControl = this.avatarControl.get();
        if (sLAvatarControl != null) {
            sLAvatarControl.Stand();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        this.voiceEnabled = GlobalOptions.INSTANCE.getInstance().getVoiceEnabled();
        VrSession vrSession = this.vrSession;
        if (vrSession != null) {
            vrSession.onStart();
        }
        if (this.userManager != null) {
            SubscriptionData<UUID, SLAgentCircuit> subscriptionData = this.agentCircuit;
            Subscribable<UUID, SLAgentCircuit> subscribableAgentCircuits = UserManager.INSTANCE.agentCircuits();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            subscriptionData.subscribe(subscribableAgentCircuits, userManager.getUserID());
            SubscriptionData<SubscriptionSingleKey, Boolean> subscriptionData2 = this.voiceLoggedIn;
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            subscriptionData2.subscribe(userManager2.getVoiceLoggedIn(), SubscriptionSingleKey.Value);
            SubscriptionData<SubscriptionSingleKey, ChatterID> subscriptionData3 = this.voiceActiveChatter;
            UserManager userManager3 = this.userManager;
            Intrinsics.checkNotNull(userManager3);
            subscriptionData3.subscribe(userManager3.getVoiceActiveChatter(), SubscriptionSingleKey.Value);
            SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> subscriptionData4 = this.currentLocationInfo;
            UserManager userManager4 = this.userManager;
            Intrinsics.checkNotNull(userManager4);
            subscriptionData4.subscribe(userManager4.getCurrentLocationInfo(), SubscriptionSingleKey.Value);
        }
        CardboardControlsBinding cardboardControlsBinding = null;
        if (this.voiceEnabled) {
            CardboardControlsBinding cardboardControlsBinding2 = this.binding;
            if (cardboardControlsBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                cardboardControlsBinding = cardboardControlsBinding2;
            }
            cardboardControlsBinding.cardboardVoiceStatusView.setShowWhenInactive(true);
            return;
        }
        CardboardControlsBinding cardboardControlsBinding3 = this.binding;
        if (cardboardControlsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding = cardboardControlsBinding3;
        }
        cardboardControlsBinding.cardboardVoiceStatusView.setShowWhenInactive(false);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        this.voiceActiveChatter.unsubscribe();
        this.voiceLoggedIn.unsubscribe();
        this.currentLocationInfo.unsubscribe();
        this.agentCircuit.unsubscribe();
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.cardboardVoiceStatusView.setChatterID(null);
        this.keypadActive.set(false);
        VrSession vrSession = this.vrSession;
        if (vrSession != null) {
            vrSession.onStop();
        }
        super.onStop();
    }

    public final void onTouchButton() {
        setControlsPage(ControlsPage.pageTouchAim);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        FullscreenMode fullscreenMode = this.fullscreenMode;
        if (fullscreenMode != null) {
            fullscreenMode.onWindowFocusChanged(z);
        }
    }

    public final void onYesButton() {
        if (this.activeYesNoEvent != null && this.userManager != null) {
            SLChatYesNoEvent sLChatYesNoEvent = this.activeYesNoEvent;
            Intrinsics.checkNotNull(sLChatYesNoEvent);
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            sLChatYesNoEvent.onYesAction(this, userManager);
            this.activeYesNoEvent = null;
        }
        handlePickedObject(null);
        setControlsPage(ControlsPage.pageDefault);
    }

    public final boolean onYesNoOutsideTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        if (motionEvent.getActionMasked() == 1) {
            this.activeYesNoEvent = null;
            handlePickedObject(null);
            setControlsPage(ControlsPage.pageDefault);
        }
        return true;
    }

    public final void startDictation(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        setControlsPage(ControlsPage.pageSpeech);
        this.dictationChatterID = chatterID;
        CardboardControlsBinding cardboardControlsBinding = this.binding;
        CardboardControlsBinding cardboardControlsBinding2 = null;
        if (cardboardControlsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding = null;
        }
        cardboardControlsBinding.speakNowText.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding3 = this.binding;
        if (cardboardControlsBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding3 = null;
        }
        cardboardControlsBinding3.speakLevelIndicator.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding4 = this.binding;
        if (cardboardControlsBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            cardboardControlsBinding4 = null;
        }
        cardboardControlsBinding4.buttonSpeechSend.setVisibility(4);
        CardboardControlsBinding cardboardControlsBinding5 = this.binding;
        if (cardboardControlsBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            cardboardControlsBinding2 = cardboardControlsBinding5;
        }
        cardboardControlsBinding2.speechRecognitionResults.setText("");
        if (this.speechRecognizer == null) {
            String string = getString(R.string.speech_recognition_not_available);
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            showSpeechRecognitionError(string);
        } else {
            this.isSpeechFinished = false;
            Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
            intent.putExtra("android.speech.extra.PARTIAL_RESULTS", true);
            SpeechRecognizer speechRecognizer = this.speechRecognizer;
            Intrinsics.checkNotNull(speechRecognizer);
            speechRecognizer.startListening(intent);
        }
    }
}
