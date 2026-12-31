package com.lumiyaviewer.lumiya.ui.render;

import kotlin.text.KtTextDefaults;

import android.animation.ValueAnimator;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsoluteLayout;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.GestureDetectorCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.preference.PreferenceManager;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.eventbus.Subscribe;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.databinding.WorldViewBinding;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.ui.common.CompactTopBar;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.render.picking.ObjectIntersectInfo;
import com.lumiyaviewer.lumiya.render.picking.TouchSurface;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.avatar.HoverHeight;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDDouble;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLBakingProgressEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarControl;
import com.lumiyaviewer.lumiya.slproto.modules.SLDrawDistance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectAvatarInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.ActiveChattersManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.ThemeMapper;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ContactsFragment;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.ScriptDialogHandler;
import com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment;
import com.lumiyaviewer.lumiya.ui.objects.ObjectPayDialog;
import com.lumiyaviewer.lumiya.ui.objects.TouchableObjectsFragment;
import com.lumiyaviewer.lumiya.ui.outfits.OutfitsFragment;
import com.lumiyaviewer.lumiya.ui.inventory.UploadImageAsyncTask;
import com.lumiyaviewer.lumiya.ui.inventory.UploadImageParams;
import com.lumiyaviewer.lumiya.voice.common.model.VoiceChatInfo;
import com.lumiyaviewer.lumiya.voice.webrtc.WebRTCVoiceClient;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: WorldViewActivity.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000ð\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0007\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\u0015\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u001b\b\u0016\u0018\u0000 ñ\u00012\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u00042\u00020\u0005:\u0006ð\u0001ñ\u0001ò\u0001B\u0005¢\u0006\u0002\u0010\u0006J\b\u0010d\u001a\u00020eH\u0002J\b\u0010f\u001a\u00020eH\u0002J\b\u0010g\u001a\u00020eH\u0002J\b\u0010h\u001a\u00020eH\u0002J\b\u0010i\u001a\u00020eH\u0002J\u0010\u0010j\u001a\u00020e2\u0006\u0010k\u001a\u00020SH\u0002J\b\u0010l\u001a\u00020eH\u0002J\b\u0010m\u001a\u00020\fH\u0002J\u0010\u0010n\u001a\u00020\f2\u0006\u0010o\u001a\u00020pH\u0016J\u0010\u0010q\u001a\u00020e2\u0006\u0010r\u001a\u00020)H\u0002J\u0016\u0010s\u001a\u00020e2\u0006\u0010t\u001a\u00020)2\u0006\u0010u\u001a\u00020)J\b\u0010v\u001a\u00020eH\u0002J\b\u0010w\u001a\u00020eH\u0002J\u0010\u0010x\u001a\u00020e2\u0006\u0010y\u001a\u00020zH\u0007J\u000e\u0010{\u001a\u00020e2\u0006\u0010|\u001a\u00020}J\u0010\u0010~\u001a\u00020e2\b\u0010\u007f\u001a\u0004\u0018\u00010QJ\t\u0010\u0080\u0001\u001a\u00020eH\u0002J\u001c\u0010\u0081\u0001\u001a\u00020\f2\u0011\u0010\u0082\u0001\u001a\f\u0012\u0007\b\u0001\u0012\u00030\u0084\u00010\u0083\u0001H\u0014J\u0012\u0010\u0085\u0001\u001a\u00020)2\u0007\u0010\u0086\u0001\u001a\u00020)H\u0016J\u0014\u0010\u0087\u0001\u001a\u00020e2\t\u0010\u0088\u0001\u001a\u0004\u0018\u00010#H\u0002J\u001a\u0010\u0089\u0001\u001a\u00020e2\u0007\u0010\u008a\u0001\u001a\u00020)2\b\u0010\u008b\u0001\u001a\u00030\u008c\u0001J\u0014\u0010\u008d\u0001\u001a\u00020e2\t\u0010\u008e\u0001\u001a\u0004\u0018\u00010\nH\u0002J\u0007\u0010\u008f\u0001\u001a\u00020eJ\u0007\u0010\u0090\u0001\u001a\u00020eJ\u0007\u0010\u0091\u0001\u001a\u00020eJ\u0007\u0010\u0092\u0001\u001a\u00020eJ\u0013\u0010\u0093\u0001\u001a\u00020e2\b\u0010\u0094\u0001\u001a\u00030\u0095\u0001H\u0016J\u0015\u0010\u0096\u0001\u001a\u00020e2\n\u0010\u0097\u0001\u001a\u0005\u0018\u00010\u0098\u0001H\u0014J\u0013\u0010\u0099\u0001\u001a\u00020\f2\b\u0010\u009a\u0001\u001a\u00030\u009b\u0001H\u0016J\u0014\u0010\u009c\u0001\u001a\u00020e2\t\u0010\u0088\u0001\u001a\u0004\u0018\u00010#H\u0002J\t\u0010\u009d\u0001\u001a\u00020\fH\u0014J\u0007\u0010\u009e\u0001\u001a\u00020eJ \u0010\u009f\u0001\u001a\u0005\u0018\u00010 \u00012\b\u0010¡\u0001\u001a\u00030¢\u00012\b\u0010£\u0001\u001a\u00030 \u0001H\u0016J\u0013\u0010¤\u0001\u001a\u00020e2\b\u0010¥\u0001\u001a\u00030¦\u0001H\u0007J\u0007\u0010§\u0001\u001a\u00020eJ\u0007\u0010¨\u0001\u001a\u00020eJ$\u0010©\u0001\u001a\u00020e2\u0007\u0010ª\u0001\u001a\u00020&2\u0007\u0010«\u0001\u001a\u00020&2\u0007\u0010¬\u0001\u001a\u00020\fH\u0002J\u0014\u0010\u00ad\u0001\u001a\u00020e2\t\u0010®\u0001\u001a\u0004\u0018\u00010GH\u0002J\u0013\u0010¯\u0001\u001a\u00020e2\b\u0010£\u0001\u001a\u00030 \u0001H\u0014J\u0007\u0010°\u0001\u001a\u00020eJ\u0007\u0010±\u0001\u001a\u00020eJ\u0007\u0010²\u0001\u001a\u00020eJ\u0007\u0010³\u0001\u001a\u00020eJ\u0007\u0010´\u0001\u001a\u00020eJ\u0007\u0010µ\u0001\u001a\u00020eJ\u0013\u0010¶\u0001\u001a\u00020\f2\b\u0010·\u0001\u001a\u00030¸\u0001H\u0016J\t\u0010¹\u0001\u001a\u00020eH\u0014J\u0012\u0010º\u0001\u001a\u00020e2\u0007\u0010»\u0001\u001a\u00020OH\u0002J\u0013\u0010¼\u0001\u001a\u00020\f2\b\u0010\u009a\u0001\u001a\u00030\u009b\u0001H\u0016J2\u0010½\u0001\u001a\u00020e2\u0007\u0010¾\u0001\u001a\u00020)2\u000e\u0010¿\u0001\u001a\t\u0012\u0004\u0012\u00020&0À\u00012\b\u0010Á\u0001\u001a\u00030Â\u0001H\u0016¢\u0006\u0003\u0010Ã\u0001J\t\u0010Ä\u0001\u001a\u00020eH\u0014J\u0014\u0010Å\u0001\u001a\u00020e2\t\u0010Æ\u0001\u001a\u0004\u0018\u00010[H\u0002J\t\u0010Ç\u0001\u001a\u00020eH\u0014J\t\u0010È\u0001\u001a\u00020eH\u0014J\u0007\u0010É\u0001\u001a\u00020eJ\u001d\u0010Ê\u0001\u001a\u00020\f2\b\u0010Ë\u0001\u001a\u00030Ì\u00012\b\u0010\u008b\u0001\u001a\u00030\u008c\u0001H\u0016J\t\u0010Í\u0001\u001a\u00020eH\u0016J\u0014\u0010Î\u0001\u001a\u00020e2\t\u0010Ï\u0001\u001a\u0004\u0018\u00010_H\u0002J\u0014\u0010Ð\u0001\u001a\u00020e2\t\u0010Ñ\u0001\u001a\u0004\u0018\u00010aH\u0002J\u0007\u0010Ò\u0001\u001a\u00020eJ\u0012\u0010Ó\u0001\u001a\u00020e2\u0007\u0010Ô\u0001\u001a\u00020\fH\u0016J\t\u0010Õ\u0001\u001a\u00020eH\u0002J\u0011\u0010Ö\u0001\u001a\u00020e2\b\u0010×\u0001\u001a\u00030Ø\u0001J\u0007\u0010Ù\u0001\u001a\u00020eJ\t\u0010Ú\u0001\u001a\u00020eH\u0007J\u0007\u0010Û\u0001\u001a\u00020eJ\u0017\u0010Ü\u0001\u001a\u00020e2\u0006\u0010t\u001a\u00020)2\u0006\u0010u\u001a\u00020)J\t\u0010Ý\u0001\u001a\u00020eH\u0002J\u0014\u0010Þ\u0001\u001a\u00020e2\t\u0010ß\u0001\u001a\u0004\u0018\u00010\tH\u0016J\u0011\u0010à\u0001\u001a\u00020e2\b\u0010k\u001a\u0004\u0018\u00010SJ3\u0010á\u0001\u001a\u0005\u0018\u00010\u0084\u00012\u0011\u0010\u0082\u0001\u001a\f\u0012\u0007\b\u0001\u0012\u00030\u0084\u00010\u0083\u00012\b\u0010£\u0001\u001a\u00030 \u00012\b\u0010â\u0001\u001a\u00030\u0098\u0001H\u0016J\u0011\u0010ã\u0001\u001a\u00020e2\u0006\u0010k\u001a\u00020SH\u0002J\u0007\u0010ä\u0001\u001a\u00020eJ\t\u0010å\u0001\u001a\u00020eH\u0002J\u0012\u0010æ\u0001\u001a\u00020e2\u0007\u0010ç\u0001\u001a\u00020&H\u0002J\t\u0010è\u0001\u001a\u00020eH\u0002J\t\u0010é\u0001\u001a\u00020eH\u0002J\t\u0010ê\u0001\u001a\u00020eH\u0002J\u001e\u0010ë\u0001\u001a\u00020e2\b\u0010k\u001a\u0004\u0018\u00010S2\t\u0010ì\u0001\u001a\u0004\u0018\u00010QH\u0002J\t\u0010í\u0001\u001a\u00020eH\u0002J\t\u0010î\u0001\u001a\u00020eH\u0002J\t\u0010ï\u0001\u001a\u00020eH\u0002R\u001a\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\n0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u0013\u001a\u00020\u00148BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0017\u0010\u0018\u001a\u0004\b\u0015\u0010\u0016R\u000e\u0010\u0019\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u00060\u001dR\u00020\u0000X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010!\u001a\u000e\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020#0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010$\u001a\u0012\u0012\u0004\u0012\u00020&0%j\b\u0012\u0004\u0012\u00020&`'X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010*\u001a\u0004\u0018\u00010+X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010,\u001a\u0004\u0018\u00010-X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020/X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u000201X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000203X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u000203X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u000203X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020;X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010<\u001a\u0004\u0018\u00010&X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020;X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010>\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020AX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010B\u001a\u00020CX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010D\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010E\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010F\u001a\u000e\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020G0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010H\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010I\u001a\u00020\u00148BX\u0082\u0084\u0002¢\u0006\f\n\u0004\bK\u0010\u0018\u001a\u0004\bJ\u0010\u0016R\u000e\u0010L\u001a\u000203X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010M\u001a\u000203X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010N\u001a\u0004\u0018\u00010OX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010P\u001a\u0004\u0018\u00010QX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010R\u001a\u0004\u0018\u00010SX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010T\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010U\u001a\u00020)X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010V\u001a\u00020WX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010X\u001a\u00020YX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010Z\u001a\u000e\u0012\u0004\u0012\u00020)\u0012\u0004\u0012\u00020[0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\\\u001a\u0004\u0018\u00010]X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010^\u001a\u000e\u0012\u0004\u0012\u00020\"\u0012\u0004\u0012\u00020_0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010`\u001a\u000e\u0012\u0004\u0012\u00020_\u0012\u0004\u0012\u00020a0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010c\u001a\u00020\u0002X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006ó\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/DetailsActivity;", "Landroid/view/View$OnTouchListener;", "Lcom/lumiyaviewer/lumiya/ui/ThemeMapper;", "Lcom/lumiyaviewer/lumiya/ui/common/ScriptDialogHandler;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager$NotifyCapture;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "arrowsToTurn", "", "avatarControl", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarControl;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/WorldViewBinding;", "buttonsFadeAnimator", "Landroid/animation/ValueAnimator;", "buttonsFadeTask", "Ljava/lang/Runnable;", "getButtonsFadeTask", "()Ljava/lang/Runnable;", "buttonsFadeTask$delegate", "Lkotlin/Lazy;", "buttonsFadeTimerStarted", "buttonsRestoreTask", "camButtonEnabled", "chatEventHandler", "Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity$ChatEventHandler;", "chatOver3D", "chatPanelAtTop", "chatPanelOpen", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "deniedMusicUrls", "Ljava/util/HashSet;", "", "Lkotlin/collections/HashSet;", "displayedHUDid", "", "drawDistance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLDrawDistance;", "fadingTextViewLog", "Lcom/lumiyaviewer/lumiya/ui/render/FadingTextViewLog;", "gestureDetector", "Landroidx/core/view/GestureDetectorCompat;", "gestureListener", "Landroid/view/GestureDetector$OnGestureListener;", "hudOffsetX", "", "hudOffsetY", "hudScaleFactor", "isDragging", "isInScaling", "isInteracting", "isSplitScreen", "lastActivityTime", "", "lastAskedMusicUrl", "lastObjectActivityTime", "lastTouchUUID", "localDrawingEnabled", "mGLView", "Lcom/lumiyaviewer/lumiya/ui/render/WorldSurfaceView;", "mHandler", "Landroid/os/Handler;", "manualCamMode", "musicPromptShowing", "myAvatarState", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "objectDeselectTimerStarted", "objectDeselectTimerTask", "getObjectDeselectTimerTask", "objectDeselectTimerTask$delegate", "oldScaleFocusX", "oldScaleFocusY", "pickedAvatarNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "pickedIntersectInfo", "Lcom/lumiyaviewer/lumiya/render/picking/ObjectIntersectInfo;", "pickedObject", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "prefDrawDistance", "prevDisplayedHUDid", "scaleGestureDetector", "Landroid/view/ScaleGestureDetector;", "scaleGestureListener", "Landroid/view/ScaleGestureDetector$OnScaleGestureListener;", "selectedObjectProfile", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "voiceActiveChatter", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "voiceChatInfo", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceChatInfo;", "wasInScaling", "worldViewTouchListener", "applyChatPanelGeometry", "", "applyImmersiveFullscreen", "beginCountingButtonsFade", "beginCountingObjectDeselect", "beginDragSelection", "chatWithObject", "objectInfo", "closeChatPanel", "detailsVisible", "dispatchKeyEvent", "keyEvent", "Landroid/view/KeyEvent;", "displayHUD", "id", "dragSelectorSetRawPosition", "x", "y", "endDragSelection", "enterVrView", "handleBakingProgressEvent", "bakingProgressEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLBakingProgressEvent;", "handleChatEvent", "chatMessageEvent", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager$ChatMessageEvent;", "handlePickedObject", "objectIntersectInfo", "initContentView", "isRootDetailsFragment", "cls", "Ljava/lang/Class;", "Landroidx/fragment/app/Fragment;", "mapThemeResourceId", "resourceId", "maybePromptParcelMusic", "locationInfo", "moveTouchEvent", "mask", "motionEvent", "Landroid/view/MotionEvent;", "onAgentCircuit", "circuit", "onAnimSyncButton", "onCamOffButton", "onCamOnButton", "onChatButton", "onConfigurationChanged", "newConfig", "Landroid/content/res/Configuration;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onCurrentLocation", "onDetailsStackEmpty", "onGesturesButton", "onGetNotifyCaptureIntent", "Landroid/content/Intent;", "unreadNotificationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "intent", "onGlobalOptionsChanged", "globalOptionsChangedEvent", "Lcom/lumiyaviewer/lumiya/GlobalOptions$GlobalOptionsChangedEvent;", "onGroundSitButton", "onHUDButton", "onMusicPromptAnswered", "url", "parcelName", "allowed", "onMyAvatarState", "state", "onNewIntent", "onObjectChatButton", "onObjectMoreButton", "onObjectPayButton", "onObjectSitButton", "onObjectStandButton", "onObjectTouchButton", "onOptionsItemSelected", "menuItem", "Landroid/view/MenuItem;", "onPause", "onPickedAvatarNameUpdated", "chatterNameRetriever", "onPrepareOptionsMenu", "onRequestPermissionsResult", "requestCode", "permissions", "", "grantResults", "", "(I[Ljava/lang/String;[I)V", "onResume", "onSelectedObjectProfile", "profileData", "onStart", "onStop", "onStopFlyingButton", "onTouch", "view", "Landroid/view/View;", "onUserInteraction", "onVoiceActiveChatter", ChatterFragment.CHATTER_ID_KEY, "onVoiceChatInfo", "info", "onVolumeButton", "onWindowFocusChanged", "hasFocus", "openChatPanel", "processScreenshot", "bitmap", "Landroid/graphics/Bitmap;", "rendererAdvancedRenderingChanged", "rendererShaderCompileError", "rendererSurfaceCreated", "selectByDragPointer", "selectHUDtoDisplay", "setLastTouchUUID", "uuid", "setTouchedObject", "showDetailsFragment", "bundle", "showObjectInfo", "startFadingButtons", "startFadingButtonsTimer", "startVrActivity", "vrRuntime", "stopAvatarAnimations", "takeScreenshot", "toggleChatPanelPosition", "touchObject", "intersectInfo", "updateObjectPanel", "updateSimTimeOverride", "updateSplitScreenLayout", "ChatEventHandler", "Companion", "SelectableAttachment", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class WorldViewActivity extends DetailsActivity implements View.OnTouchListener, ThemeMapper, ScriptDialogHandler, UnreadNotificationManager.NotifyCapture {
    private static final long BUTTONS_FADE_TIMEOUT_MILLIS = 7500;
    private static final float CHAT_PANEL_HEIGHT_FRACTION = 0.45f;
    private static final String FROM_NOTIFICATION_TAG = "fromNotification";
    private static final long OBJECT_DESELECT_TIMEOUT_MILLIS = 6000;
    private static final int PERMISSION_AUDIO_REQUEST_CODE = 100;
    /* Build 7.9 (Talk toggle): RECORD_AUDIO request code for the
       Talk button's permission flow (100 above is the VR flow's). */
    private static final int TALK_PERMISSION_REQUEST_CODE = 101;
    private static final float TURNING_SPEED = 50.0f;
    private boolean arrowsToTurn;
    private SLAvatarControl avatarControl;
    private WorldViewBinding binding;
    private ValueAnimator buttonsFadeAnimator;
    private boolean buttonsFadeTimerStarted;
    private boolean camButtonEnabled;
    private boolean chatOver3D;
    private boolean nameTagShowTitlesApplied = true;
    /* BUILD 9.54: default docked location is TOP
     * (keyboard cannot cover it there); a saved
     * position/float state overrides on load. */
    private boolean chatPanelAtTop = true;
    private int chatWindowImeBottomPx;
    private boolean chatPanelOpen;
    /* BUILD 9.51 (items 4-5): 3D chat window state.
     * Floating geometry is fractions (FpsOverlay pattern):
     * x/y of free travel, width/height of parent, so rotation
     * keeps the window proportionally placed and on-screen.
     * savedDockedAtTop is the prior docked state captured on
     * float and restored exactly on dock (geometry recomputed
     * from the current parent, never stale px). */
    private boolean chatPanelFloating;
    private boolean savedDockedAtTop = true;
    private float chatFloatXFraction = 0.5f;
    private float chatFloatYFraction = 0.98f;
    private float chatFloatWidthFraction = 0.85f;
    private float chatFloatHeightFraction = 0.45f;
    private int chatDragPointerId = -1;
    private float chatDragDownScreenX;
    private float chatDragDownScreenY;
    private float chatDragStartXFraction;
    private float chatDragStartYFraction;
    /* BUILD 9.51 (item 4): overlay gating state. The old
     * hiding mechanism was alpha only, which does not affect
     * touch dispatch -- invisible buttons stayed live (the
     * random-gestures root cause). Gating is real
     * INVISIBLE + disabled while chat is open, re-applied at
     * the end of every owner function so state changes
     * mid-chat cannot resurrect a button. Idle fade (same
     * root cause, plain 3D) gates by disabled-only: alpha
     * already hides, and a disabled clickable still consumes
     * the wake tap instead of letting it fall through to the
     * world or a button. */
    private boolean overlayIdleFaded;
    private boolean lastShowMoveControls = true;
    private boolean movementGateApplied;
    private int displayedHUDid;
    private SLDrawDistance drawDistance;
    private FadingTextViewLog fadingTextViewLog;
    /* BUILD 9.108: chat EventBus registered once per resume. */
    private boolean chatHandlerRegistered9108;
    /* BUILD 9.46: the draggable FPS counter box (null until
     * initContentView installs it). */
    private FpsOverlay fpsOverlay;
    /* BUILD 9.188: RAM usage overlay, like the
     * FPS box (toggle beside Show FPS counter,
     * default OFF). */
    private RamOverlay ramOverlay9188;
    private android.content.SharedPreferences
            .OnSharedPreferenceChangeListener
            ramPrefListener9188;
    private GestureDetectorCompat gestureDetector;
    private float hudOffsetX;
    private float hudOffsetY;
    private boolean isDragging;
    private boolean isInScaling;
    private boolean isInteracting;
    /* BUILD 9.202 @showloc: last parcel name so
     * the title can blank/restore immediately. */
    private String lastLocationName9202;
    private boolean showLocApplied9202 = true;
    private boolean isSplitScreen;
    private String lastAskedMusicUrl;
    private UUID lastTouchUUID;
    private boolean localDrawingEnabled;
    private WorldSurfaceView mGLView;
    /* BUILD 9.82 ZeroFG phase 1 presenter controller (default off). */
    private ZeroFgPresenterController zeroFgController;
    /* BUILD 9.86 Adaptive graphics: 1 s FPS poll, hysteresis state
     * machine, minimum-graphics floor while busy (avatar count
     * unchanged), restore on sustained FPS recovery. Default OFF. */
    private final AdaptiveGraphics adaptiveGraphics = new AdaptiveGraphics();
    private RenderSettings adaptiveSettings;
    private final Runnable adaptivePoll = new Runnable() {
        @Override public void run() {
            adaptiveTick();
            mHandler.postDelayed(this, 1000L);
        }
    };
    private boolean manualCamMode;
    /* BUILD 9.123 screenshot photo mode. */
    private boolean photoMode;
    private boolean photoShowNameTags; // BUILD 9.124
    private boolean photoCapturePending;
    private int photoDestination = ScreenshotHud.DEST_ASK;
    private int photoSavedToolbarVis = View.VISIBLE;
    private int photoSavedOverlaysVis = View.VISIBLE;
    private int photoSavedChatVis = View.GONE;
    private int photoSavedDetailsVis = View.GONE;
    private int photoSavedPopupsVis = View.VISIBLE;
    private boolean musicPromptShowing;
    private boolean objectDeselectTimerStarted;
    private ChatterNameRetriever pickedAvatarNameRetriever;
    private ObjectIntersectInfo pickedIntersectInfo;
    private SLObjectInfo pickedObject;
    private int prevDisplayedHUDid;
    private ScaleGestureDetector scaleGestureDetector;
    private UserManager userManager;
    private boolean wasInScaling;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private int prefDrawDistance = 20;
    private float hudScaleFactor = 1.0f;
    private long lastActivityTime = SystemClock.uptimeMillis();
    private long lastObjectActivityTime = SystemClock.uptimeMillis();
    private float oldScaleFocusX = Float.NaN;
    private float oldScaleFocusY = Float.NaN;
    private final HashSet<String> deniedMusicUrls = new HashSet<>();
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda11
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.agentCircuit$lambda$0(WorldViewActivity.this, (SLAgentCircuit) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, MyAvatarState> myAvatarState = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda22
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.myAvatarState$lambda$1(WorldViewActivity.this, (MyAvatarState) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<Integer, SLObjectProfileData> selectedObjectProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda24
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.selectedObjectProfile$lambda$2(WorldViewActivity.this, (SLObjectProfileData) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda25
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.currentLocationInfo$lambda$3(WorldViewActivity.this, (CurrentLocationInfo) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, ChatterID> voiceActiveChatter = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda26
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.voiceActiveChatter$lambda$4(WorldViewActivity.this, (ChatterID) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<ChatterID, VoiceChatInfo> voiceChatInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda27
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            WorldViewActivity.voiceChatInfo$lambda$5(WorldViewActivity.this, (VoiceChatInfo) obj);
        }
    }, null, 4, null);
    private final ChatEventHandler chatEventHandler = new ChatEventHandler();
    /* Build 7.9 (Talk toggle): the Talk button from world_view.xml,
       looked up by ID in initContentView (the generated
       WorldViewBinding predates the button and is not regenerated
       for a single added view; findViewById is the same mechanism
       this activity already uses for the toolbar). talkEnablePending
       is true while a RECORD_AUDIO request issued by the Talk button
       is outstanding, so the permission result can complete the
       toggle -- and a denial leaves the toggle unlatched. */
    private Button talkButton;
    private boolean talkEnablePending;

    // BUILD 8.1-diag (web media, Phase 2): the media
    // controls overlay, built programmatically (no layout
    // or binding changes, so older resource sets still
    // inflate the world view in the rig).
    private android.widget.LinearLayout mediaControlsBar;
    private android.widget.Button mediaPlayPauseButton;
    private android.widget.Button mediaBackButton;
    private android.widget.Button mediaForwardButton;
    private android.widget.Button mediaHomeButton;
    private android.widget.Button mediaReloadButton;
    private android.widget.Button mediaStopButton;
    private android.widget.Button mediaZoomButton;
    private android.widget.Button mediaKeyboardButton;
    /* BUILD 9.2-diag: staging latch for the controls bar
     * (see refreshMediaOverlay): the MEDIA controls line
     * is written once per hidden->shown transition so the
     * device log proves which bar mode a focused surface
     * actually presented. */
    private boolean mediaControlsStageShown;
    /* BUILD 9.1-diag (floating media keyboard): the panel
     * and its state. Built in code like the controls bar;
     * keys dispatch KeyEvents into the focused surface
     * (MediaKeyboard) because the system IME never appears
     * for this app's off-screen surface WebView. */
    private android.widget.LinearLayout mediaKeyboardPanel;
    private boolean mediaKeyboardShift;
    private boolean mediaKeyboardSymbols;
    /* BUILD 9.3-diag (scopes B+D): the media controls are
     * a floating panel now -- a header strip (drag grip +
     * minimize toggle) over a 2x4 button grid with Done
     * below it (Nessa's layout spec), draggable by the
     * grip and minimizable to the header strip. Panel
     * position/minimized state live in these fields: they
     * persist while a surface stays focused and across
     * focus changes within the session (a fresh activity
     * starts at the default bottom-centre placement). */
    private android.widget.LinearLayout mediaGridRow1;
    private android.widget.LinearLayout mediaGridRow2;
    private android.widget.Button mediaDoneButton;
    private android.widget.Button mediaMinimizeButton;
    private boolean mediaPanelMinimized;
    private boolean mediaPanelPlaced;
    private boolean mediaDragActive;
    private float mediaDragDownRawX;
    private float mediaDragDownRawY;
    private int mediaDragStartLeft;
    private int mediaDragStartTop;
    /* BUILD 9.3-diag (scope E): the explicit Deselect
     * button, built in code (frozen resources) and inserted
     * into the bottom control row immediately left of the
     * run/ground-sit stack; visible only while something
     * is picked (see updateObjectPanel). */
    private android.widget.ImageButton deselectButton;
    /* BUILD 9.158 rezzed-object edit controls: Edit
     * button in the object-controls panel (rezzed
     * objects only), the edit panel, and the session
     * target (linkset root) + predicted transform. */
    private android.widget.Button editObjectButton9158;
    private ObjectEditPanel9158 editPanel9158;
    /* BUILD 9.182 Create button (left centre);
     * 9.183 circular themed icon button. */
    private android.widget.ImageButton
            createButton9182;
    /* BUILD 9.183: one Create in flight, so
     * repeated taps cannot stack ObjectAdds
     * (and repeated refusal alerts). */
    private boolean createInFlight9183;
    /* BUILD 9.185: exact TE bytes of the last
     * colour/texture apply, per prim, for the
     * idempotent re-send (never rebuilt). */
    private java.util.Map<SLObjectInfo, byte[]>
            lastTeBytes9185;
    private SLObjectInfo editTarget9158;
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLVector3 editPos9158 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3();
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLQuaternion editRot9158 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion();
    private boolean editMoved9158;
    /* BUILD 9.159: edit send coalescing. Steps are
     * local prediction; editDirty9159 = predicted
     * transform not yet sent, editLastSendMs9159
     * paces the at-most-twice-a-second hold send.
     * Release/Done flushes once, reliably. */
    private boolean editDirty9159;
    private long editLastSendMs9159;
    /* BUILD 9.163 Reset position: the root
     * transform captured at edit start. Reset
     * restores exactly this (position+rotation)
     * and keeps the session open. */
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLVector3 editOrigPos9163 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3();
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLQuaternion editOrigRot9163 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion();
    /* BUILD 9.188 Size: predicted root scale,
     * the scale captured at edit start (Reset
     * restores it), every linkset prim's
     * captured offset+scale for Reset, and the
     * unsent-size flag (coalesced like move). */
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLVector3 editScale9188 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3(0.5f, 0.5f, 0.5f);
    private final com.lumiyaviewer.lumiya.slproto
            .types.LLVector3 editOrigScale9188 =
            new com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3(0.5f, 0.5f, 0.5f);
    private boolean editSizeDirty9188;
    private java.util.List<SLObjectInfo>
            editOrigPrims9188;
    private java.util.List<float[]>
            editOrigPrimCoords9188;
    /* BUILD 9.189 compact draggable Size panel
     * (was the 9.188 modal dialog) + the size it
     * opened with, for Cancel restore. */
    private ObjectSizePanel9189 sizePanel9189;
    private final float[] sizeOpened9189 =
            new float[3];
    /* BUILD 9.104 clean: dev scan tool removed; the
     * 9.103 dev build release was withdrawn at Nessa's
     * direction ("You cant release the dev build"). */
    /* BUILD 9.15: Reset Skeleton for the picked avatar
     * (Firestorm other-avatar menu parity), built in code
     * into the object-controls panel beside the chat
     * button; visible when the pick is an avatar or worn
     * by one. */
    private android.widget.ImageButton resetSkeletonButton;
    /* BUILD 9.99: hover-height panel for the picked own
     * avatar (Firestorm Set Hover Height parity), built
     * in code under the object-controls panel; GONE
     * unless the pick is self, so it reserves no width
     * in any row (9.65 fence). hoverStoredZ is the
     * per-account preference; the applied offset is
     * region-gated (HoverHeight.effectiveOffset). */
    private android.widget.LinearLayout hoverPanel;
    private android.widget.SeekBar hoverSeekBar;
    private TextView hoverValueText;
    private Button hoverMinusButton;
    private Button hoverPlusButton;
    private Button hoverResetButton;
    private float hoverStoredZ;
    private int hoverRegionState = HoverHeight.REGION_UNKNOWN;
    private UUID hoverAccount;
    private float hoverLastSentZ = -999.0f;
    private boolean hoverSyncingUi;

    /* JADX INFO: renamed from: objectDeselectTimerTask$delegate, reason: from kotlin metadata */
    private final Lazy objectDeselectTimerTask = LazyKt.lazy(new Function0<Runnable>() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$objectDeselectTimerTask$2
        /* JADX WARN: Can't rename method to resolve collision */
        /* JADX WARN: Type inference failed for: r0v0, types: [com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$objectDeselectTimerTask$2$1] */
        @Override // kotlin.jvm.functions.Function0
        public final Runnable invoke() {
            final WorldViewActivity worldViewActivity = WorldViewActivity.this;
            return new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$objectDeselectTimerTask$2.1
                @Override // java.lang.Runnable
                public void run() {
                    worldViewActivity.objectDeselectTimerStarted = false;
                    if (!worldViewActivity.detailsVisible() && !worldViewActivity.isDragging && !com.lumiyaviewer.lumiya.render.ObjectEdit9158.active9158) {
                        long remaining = (worldViewActivity.lastObjectActivityTime + 6000) - SystemClock.uptimeMillis();
                        Debug.Printf("ObjectDeselect: remaining %d", Long.valueOf(remaining));
                        if (remaining > 0) {
                            worldViewActivity.objectDeselectTimerStarted = true;
                            worldViewActivity.mHandler.postDelayed(worldViewActivity.getObjectDeselectTimerTask(), remaining);
                        } else {
                            worldViewActivity.handlePickedObject(null);
                        }
                    }
                }
            };
        }
    });

    /* JADX INFO: renamed from: buttonsFadeTask$delegate, reason: from kotlin metadata */
    private final Lazy buttonsFadeTask = LazyKt.lazy(new Function0<Runnable>() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$buttonsFadeTask$2
        /* JADX WARN: Can't rename method to resolve collision */
        /* JADX WARN: Type inference failed for: r0v0, types: [com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$buttonsFadeTask$2$1] */
        @Override // kotlin.jvm.functions.Function0
        public final Runnable invoke() {
            final WorldViewActivity worldViewActivity = WorldViewActivity.this;
            return new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$buttonsFadeTask$2.1
                @Override // java.lang.Runnable
                public void run() {
                    worldViewActivity.buttonsFadeTimerStarted = false;
                    if (!worldViewActivity.chatPanelOpen && !worldViewActivity.hasObjectPopupDisplayed() && !worldViewActivity.detailsVisible() && !worldViewActivity.isDragging && worldViewActivity.agentCircuit.hasData()) {
                        VoiceChatInfo info = (VoiceChatInfo) worldViewActivity.voiceChatInfo.getData();
                        if (info == null || info.getState() != VoiceChatInfo.VoiceChatState.Active || !info.getLocalMicActive()) {
                            long remaining = (worldViewActivity.lastActivityTime + worldViewActivity.guiFadeDelayMillis()) - SystemClock.uptimeMillis();
                            Debug.Printf("ButtonsFade: remaining %d", Long.valueOf(remaining));
                            if (remaining > 0) {
                                worldViewActivity.buttonsFadeTimerStarted = true;
                                worldViewActivity.mHandler.postDelayed(worldViewActivity.getButtonsFadeTask(), remaining);
                            } else {
                                worldViewActivity.startFadingButtons();
                            }
                        }
                    }
                }
            };
        }
    });
    private final Runnable buttonsRestoreTask = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$buttonsRestoreTask$1
        @Override // java.lang.Runnable
        public void run() {
            if (WorldViewActivity.this.binding != null && !WorldViewActivity.this.chatPanelOpen) {
                ValueAnimator valueAnimator = WorldViewActivity.this.buttonsFadeAnimator;
                if (valueAnimator != null) {
                    valueAnimator.cancel();
                }
                WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
                if (worldViewBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding = null;
                }
                worldViewBinding.insetsBackground.setAlpha(1.0f);
                // BUILD 9.51 (item 4): idle-fade gating lifts
                // with the alpha restore.
                WorldViewActivity.this.overlayIdleFaded = false;
                WorldViewActivity.this.applyOverlayGating();
            }
        }
    };
    private final View.OnTouchListener worldViewTouchListener = new View.OnTouchListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$worldViewTouchListener$1
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            Intrinsics.checkNotNullParameter(view, "view");
            Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
            boolean z = false;
            /* BUILD 9.202 @setoverlay_touch=n:
             * overlay blocks world touch. */
            if (com.lumiyaviewer.lumiya.slproto.modules
                    .rlv.Perf9199.overlayTouch9202) {
                return true;
            }
            /* BUILD 9.202 @showloc immediate
             * blank/restore on next touch if the
             * restriction changed since the title
             * was set (location changes also gate
             * in onCurrentLocation). */
            boolean showLoc9202 = com.lumiyaviewer
                    .lumiya.slproto.modules.rlv.Perf9199
                    .showLoc9202;
            if (showLoc9202 != WorldViewActivity.this
                    .showLocApplied9202) {
                WorldViewActivity.this
                        .showLocApplied9202 = showLoc9202;
                WorldViewActivity.this.setDefaultTitle(
                        showLoc9202
                                ? WorldViewActivity.this
                                        .lastLocationName9202
                                : "", null);
            }
            boolean wasInteracting = WorldViewActivity.this.isInteracting;
            switch (motionEvent.getActionMasked()) {
                case 0:
                    WorldViewActivity.this.isInteracting = true;
                    z = true;
                    break;
                case 1:
                case 3: // BUILD 9.81 ACTION_CANCEL: never stick responsive
                    WorldViewActivity.this.isInteracting = false;
                    // BUILD 8.1-diag: a media scroll gesture
                    // ends with the finger.
                    MediaSurfaceManager.INSTANCE.onMediaGestureEnd();
                    z = true;
                    break;
            }
            WorldSurfaceView worldSurfaceView = null;
            if (WorldViewActivity.this.isInteracting && !wasInteracting) {
                WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                if (worldSurfaceView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                    worldSurfaceView2 = null;
                }
                worldSurfaceView2.setIsInteracting$app_debug(true);
            }
            WorldViewActivity.this.wasInScaling = WorldViewActivity.this.isInScaling;
            ScaleGestureDetector scaleGestureDetector = WorldViewActivity.this.scaleGestureDetector;
            if (scaleGestureDetector == null) {
                Intrinsics.throwUninitializedPropertyAccessException("scaleGestureDetector");
                scaleGestureDetector = null;
            }
            boolean zOnTouchEvent = scaleGestureDetector.onTouchEvent(motionEvent) | z;
            GestureDetectorCompat gestureDetectorCompat = WorldViewActivity.this.gestureDetector;
            if (gestureDetectorCompat == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gestureDetector");
                gestureDetectorCompat = null;
            }
            boolean onTouchEvent = zOnTouchEvent | gestureDetectorCompat.onTouchEvent(motionEvent);
            if (wasInteracting && !WorldViewActivity.this.isInteracting) {
                WorldSurfaceView worldSurfaceView3 = WorldViewActivity.this.mGLView;
                if (worldSurfaceView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                } else {
                    worldSurfaceView = worldSurfaceView3;
                }
                worldSurfaceView.setIsInteracting$app_debug(false);
            }
            return onTouchEvent;
        }
    };
    private final GestureDetector.OnGestureListener gestureListener = new GestureDetector.SimpleOnGestureListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$gestureListener$1
        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            Intrinsics.checkNotNullParameter(e2, "e2");
            if (WorldViewActivity.this.isInScaling || WorldViewActivity.this.wasInScaling || WorldViewActivity.this.isDragging) {
                return false;
            }
            float f = velocityX * 60.0f;
            WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
            WorldViewBinding worldViewBinding2 = null;
            if (worldViewBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding = null;
            }
            float height = f / worldViewBinding.worldViewHolder.getHeight();
            float f2 = (-velocityY) * 60.0f;
            WorldViewBinding worldViewBinding3 = WorldViewActivity.this.binding;
            if (worldViewBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                worldViewBinding2 = worldViewBinding3;
            }
            float height2 = f2 / worldViewBinding2.worldViewHolder.getHeight();
            SLAvatarControl control = WorldViewActivity.this.avatarControl;
            if (control == null) {
                return true;
            }
            control.processCameraFling(height / 1.5f, height2 / 2.5f);
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public void onLongPress(MotionEvent e) {
            Intrinsics.checkNotNullParameter(e, "e");
            float rawX = e.getRawX();
            float rawY = e.getRawY();
            if (!WorldViewActivity.this.isDragging) {
                if (WorldViewActivity.this.isInScaling || WorldViewActivity.this.wasInScaling) {
                    return;
                }
                int[] location = new int[2];
                WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
                WorldSurfaceView worldSurfaceView = null;
                if (worldViewBinding == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding = null;
                }
                worldViewBinding.worldViewHolder.getLocationOnScreen(location);
                WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                if (worldSurfaceView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                } else {
                    worldSurfaceView = worldSurfaceView2;
                }
                worldSurfaceView.pickObjectHover$app_debug(rawX - location[0], rawY - location[1]);
                return;
            }
            WorldViewActivity.this.dragSelectorSetRawPosition((int) rawX, (int) rawY);
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            Intrinsics.checkNotNullParameter(e2, "e2");
            // BUILD 8.1-diag (web media, Phase 2): while a
            // media surface is focused, world drags scroll
            // the page (modal focus; the controls bar signals
            // the mode) instead of orbiting the camera.
            if (!WorldViewActivity.this.isDragging) {
                WorldSurfaceView glView = WorldViewActivity.this.mGLView;
                int vw = glView != null ? glView.getWidth() : 0;
                int vh = glView != null ? glView.getHeight() : 0;
                if (MediaSurfaceManager.INSTANCE.onFocusedScroll(
                        distanceX, distanceY, vw, vh)) {
                    return true;
                }
            }
            WorldViewBinding worldViewBinding = null;
            WorldViewBinding worldViewBinding2 = null;
            WorldSurfaceView worldSurfaceView = null;
            if (WorldViewActivity.this.isDragging) {
                WorldViewBinding worldViewBinding3 = WorldViewActivity.this.binding;
                if (worldViewBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding3 = null;
                }
                ViewGroup.LayoutParams layoutParams = worldViewBinding3.dragPointerView.getLayoutParams();
                AbsoluteLayout.LayoutParams layoutParams2 = layoutParams instanceof AbsoluteLayout.LayoutParams ? (AbsoluteLayout.LayoutParams) layoutParams : null;
                if (layoutParams2 != null) {
                    int i = (int) (layoutParams2.x - distanceX);
                    WorldViewBinding worldViewBinding4 = WorldViewActivity.this.binding;
                    if (worldViewBinding4 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding4 = null;
                    }
                    int width = worldViewBinding4.dragPointerLayout.getWidth();
                    WorldViewBinding worldViewBinding5 = WorldViewActivity.this.binding;
                    if (worldViewBinding5 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding5 = null;
                    }
                    layoutParams2.x = Math.max(Math.min(i, width - worldViewBinding5.dragPointerView.getWidth()), 0);
                    int i2 = (int) (layoutParams2.y - distanceY);
                    WorldViewBinding worldViewBinding6 = WorldViewActivity.this.binding;
                    if (worldViewBinding6 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding6 = null;
                    }
                    int height = worldViewBinding6.dragPointerLayout.getHeight();
                    WorldViewBinding worldViewBinding7 = WorldViewActivity.this.binding;
                    if (worldViewBinding7 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding7 = null;
                    }
                    layoutParams2.y = Math.max(Math.min(i2, height - worldViewBinding7.dragPointerView.getHeight()), 0);
                    WorldViewBinding worldViewBinding8 = WorldViewActivity.this.binding;
                    if (worldViewBinding8 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                    } else {
                        worldViewBinding2 = worldViewBinding8;
                    }
                    worldViewBinding2.dragPointerView.setLayoutParams(layoutParams2);
                    WorldViewActivity.this.selectByDragPointer(layoutParams2.x, layoutParams2.y);
                }
                return true;
            }
            if (WorldViewActivity.this.isInScaling || WorldViewActivity.this.wasInScaling) {
                return false;
            }
            if (WorldViewActivity.this.displayedHUDid != 0) {
                WorldViewActivity worldViewActivity = WorldViewActivity.this;
                float f = worldViewActivity.hudOffsetX;
                WorldViewBinding worldViewBinding9 = WorldViewActivity.this.binding;
                if (worldViewBinding9 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding9 = null;
                }
                worldViewActivity.hudOffsetX = f + ((distanceX / worldViewBinding9.worldViewHolder.getHeight()) / 2.0f);
                WorldViewActivity worldViewActivity2 = WorldViewActivity.this;
                float f2 = worldViewActivity2.hudOffsetY;
                WorldViewBinding worldViewBinding10 = WorldViewActivity.this.binding;
                if (worldViewBinding10 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding10 = null;
                }
                worldViewActivity2.hudOffsetY = f2 + ((distanceY / worldViewBinding10.worldViewHolder.getHeight()) / 2.0f);
                WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                if (worldSurfaceView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                } else {
                    worldSurfaceView = worldSurfaceView2;
                }
                worldSurfaceView.setHUDOffset$app_debug(WorldViewActivity.this.hudOffsetX, WorldViewActivity.this.hudOffsetY);
            } else {
                float f3 = (-distanceX) * 60.0f;
                WorldViewBinding worldViewBinding11 = WorldViewActivity.this.binding;
                if (worldViewBinding11 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding11 = null;
                }
                float height2 = f3 / worldViewBinding11.worldViewHolder.getHeight();
                float f4 = 60.0f * distanceY;
                WorldViewBinding worldViewBinding12 = WorldViewActivity.this.binding;
                if (worldViewBinding12 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    worldViewBinding = worldViewBinding12;
                }
                float height3 = f4 / worldViewBinding.worldViewHolder.getHeight();
                SLAvatarControl sLAvatarControl = WorldViewActivity.this.avatarControl;
                if (sLAvatarControl != null) {
                    sLAvatarControl.processCameraRotate(height2, height3);
                }
            }
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onSingleTapUp(MotionEvent e) {
            Intrinsics.checkNotNullParameter(e, "e");
            if (!WorldViewActivity.this.isDragging) {
                WorldSurfaceView worldSurfaceView = null;
                if (WorldViewActivity.this.displayedHUDid != 0) {
                    int[] location = new int[2];
                    WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
                    if (worldViewBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding = null;
                    }
                    worldViewBinding.worldViewHolder.getLocationOnScreen(location);
                    WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                    if (worldSurfaceView2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                    } else {
                        worldSurfaceView = worldSurfaceView2;
                    }
                    worldSurfaceView.touchHUD$app_debug(e.getRawX() - location[0], e.getRawY() - location[1]);
                } else if (MediaSurfaceManager.INSTANCE.singleTapShouldPick()) {
                    // BUILD 9.0-diag (media interaction fix):
                    // a media surface is focused, so a single
                    // tap is a page interaction, not a
                    // deselect. Route it through a pick at the
                    // tap point -- the same seam onLongPress
                    // uses -- and the async pick result lands
                    // in handlePickedObject, whose media hook
                    // turns a hit on the focused face into
                    // MediaSurfaceManager.onFaceTapped (the
                    // click) and any other hit into the normal
                    // focus release + selection. Through 8.9
                    // this branch called handlePickedObject(
                    // null) unconditionally (the original
                    // viewer's tap = deselect, smali-verified),
                    // so a focused surface could never receive
                    // a click: onFaceTapped was reachable only
                    // from long-press picks. With nothing
                    // focused, singleTapShouldPick() is false
                    // and the tap keeps its original meaning.
                    int[] location = new int[2];
                    WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
                    if (worldViewBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding = null;
                    }
                    worldViewBinding.worldViewHolder.getLocationOnScreen(location);
                    WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                    if (worldSurfaceView2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                    } else {
                        worldSurfaceView = worldSurfaceView2;
                    }
                    worldSurfaceView.pickObjectHover$app_debug(e.getRawX() - location[0], e.getRawY() - location[1]);
                } else {
                    // BUILD 9.1-diag (touch model, Nessa
                    // 2026-12-09): a single tap now INTERACTS
                    // with objects in world, the interaction
                    // the long-press object path performs;
                    // avatars (others and her own) keep
                    // hold-to-interact exactly as-is, and a
                    // tap on an avatar or on empty ground
                    // keeps today's meaning (deselect). The
                    // decision needs the pick outcome --
                    // object vs avatar vs miss -- so the tap
                    // routes through a tap pick whose result
                    // (message 6) always arrives, in
                    // handleTapPickResult. Through 9.0 this
                    // branch deselected unconditionally.
                    int[] location = new int[2];
                    WorldViewBinding worldViewBinding = WorldViewActivity.this.binding;
                    if (worldViewBinding == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("binding");
                        worldViewBinding = null;
                    }
                    worldViewBinding.worldViewHolder.getLocationOnScreen(location);
                    WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
                    if (worldSurfaceView2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                    } else {
                        worldSurfaceView = worldSurfaceView2;
                    }
                    worldSurfaceView.pickObjectForTap$app_debug(
                            e.getRawX() - location[0], e.getRawY() - location[1]);
                }
            } else {
                WorldViewActivity.this.dragSelectorSetRawPosition((int) e.getRawX(), (int) e.getRawY());
            }
            return true;
        }
    };
    private final ScaleGestureDetector.OnScaleGestureListener scaleGestureListener = new ScaleGestureDetector.SimpleOnScaleGestureListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$scaleGestureListener$1
        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public boolean onScale(ScaleGestureDetector detector) {
            Intrinsics.checkNotNullParameter(detector, "detector");
            Debug.Printf("Gesture: scale factor: %f", Float.valueOf(detector.getScaleFactor()));
            WorldViewBinding worldViewBinding = null;
            WorldSurfaceView worldSurfaceView = null;
            if (WorldViewActivity.this.displayedHUDid == 0) {
                WorldViewBinding worldViewBinding2 = WorldViewActivity.this.binding;
                if (worldViewBinding2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                    worldViewBinding2 = null;
                }
                float width = worldViewBinding2.worldViewTouchReceiver.getWidth();
                WorldViewBinding worldViewBinding3 = WorldViewActivity.this.binding;
                if (worldViewBinding3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("binding");
                } else {
                    worldViewBinding = worldViewBinding3;
                }
                float height = worldViewBinding.worldViewTouchReceiver.getHeight();
                float focusX = detector.getFocusX();
                float focusY = detector.getFocusY();
                float f = ((focusX / width) - 0.5f) * (height / width);
                float f2 = (focusY / height) - 0.5f;
                float f3 = (focusX - WorldViewActivity.this.oldScaleFocusX) / height;
                float f4 = (focusY - WorldViewActivity.this.oldScaleFocusY) / height;
                WorldViewActivity.this.oldScaleFocusX = focusX;
                WorldViewActivity.this.oldScaleFocusY = focusY;
                SLAvatarControl sLAvatarControl = WorldViewActivity.this.avatarControl;
                if (sLAvatarControl != null) {
                    sLAvatarControl.processCameraZoom(detector.getScaleFactor(), (-f) * 2.0f, 2.0f * (-f2), f3, f4);
                    return true;
                }
                return true;
            }
            WorldViewActivity.this.hudScaleFactor = Math.max(0.1f, Math.min(WorldViewActivity.this.hudScaleFactor * detector.getScaleFactor(), 10.0f));
            WorldSurfaceView worldSurfaceView2 = WorldViewActivity.this.mGLView;
            if (worldSurfaceView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            } else {
                worldSurfaceView = worldSurfaceView2;
            }
            worldSurfaceView.setHUDScaleFactor$app_debug(WorldViewActivity.this.hudScaleFactor);
            return true;
        }

        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public boolean onScaleBegin(ScaleGestureDetector detector) {
            Intrinsics.checkNotNullParameter(detector, "detector");
            WorldViewActivity.this.isInScaling = true;
            WorldViewActivity.this.oldScaleFocusX = detector.getFocusX();
            WorldViewActivity.this.oldScaleFocusY = detector.getFocusY();
            return true;
        }

        @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
        public void onScaleEnd(ScaleGestureDetector detector) {
            Intrinsics.checkNotNullParameter(detector, "detector");
            WorldViewActivity.this.isInScaling = false;
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$0(WorldViewActivity this$0, SLAgentCircuit data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onAgentCircuit(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void myAvatarState$lambda$1(WorldViewActivity this$0, MyAvatarState data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onMyAvatarState(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void selectedObjectProfile$lambda$2(WorldViewActivity this$0, SLObjectProfileData data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onSelectedObjectProfile(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void currentLocationInfo$lambda$3(WorldViewActivity this$0, CurrentLocationInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onCurrentLocation(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceActiveChatter$lambda$4(WorldViewActivity this$0, ChatterID data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceActiveChatter(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void voiceChatInfo$lambda$5(WorldViewActivity this$0, VoiceChatInfo data) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(data, "data");
        this$0.onVoiceChatInfo(data);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: WorldViewActivity.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity$ChatEventHandler;", "", "(Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity;)V", "onChatMessage", "", "chatMessageEvent", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ActiveChattersManager$ChatMessageEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class ChatEventHandler {
        public ChatEventHandler() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onChatMessage$lambda$0(WorldViewActivity this$0, ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(chatMessageEvent, "$chatMessageEvent");
            this$0.handleChatEvent(chatMessageEvent);
        }

        @Subscribe
        public final void onChatMessage(final ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
            Intrinsics.checkNotNullParameter(chatMessageEvent, "chatMessageEvent");
            Handler handler = WorldViewActivity.this.mHandler;
            final WorldViewActivity worldViewActivity = WorldViewActivity.this;
            handler.post(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$ChatEventHandler$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    WorldViewActivity.ChatEventHandler.onChatMessage$lambda$0(worldViewActivity, chatMessageEvent);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getObjectDeselectTimerTask() {
        return (Runnable) this.objectDeselectTimerTask.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Runnable getButtonsFadeTask() {
        return (Runnable) this.buttonsFadeTask.getValue();
    }

    /* JADX INFO: compiled from: WorldViewActivity.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0007\u001a\u00020\u0003J\b\u0010\b\u001a\u00020\u0005H\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/WorldViewActivity$SelectableAttachment;", "", "localID", "", "attachmentName", "", "(ILjava/lang/String;)V", "getLocalID", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class SelectableAttachment {
        private final String attachmentName;
        private final int localID;

        public SelectableAttachment(int localID, String attachmentName) {
            Intrinsics.checkNotNullParameter(attachmentName, "attachmentName");
            this.localID = localID;
            this.attachmentName = attachmentName;
        }

        public final int getLocalID() {
            return this.localID;
        }

        @Override
        public String toString() {
            return this.attachmentName;
        }
    }

    private final void beginCountingButtonsFade() {
        this.lastActivityTime = SystemClock.uptimeMillis();
        this.lastObjectActivityTime = this.lastActivityTime;
        startFadingButtonsTimer();
    }

    private final void beginCountingObjectDeselect() {
        if (this.pickedObject != null) {
            this.lastObjectActivityTime = SystemClock.uptimeMillis();
            if (this.objectDeselectTimerStarted) {
                return;
            }
            this.objectDeselectTimerStarted = true;
            this.mHandler.postDelayed(getObjectDeselectTimerTask(), OBJECT_DESELECT_TIMEOUT_MILLIS);
        }
    }

    private final void beginDragSelection() {
        this.isDragging = true;
        removeAllDetails();
        WorldViewBinding worldViewBinding = this.binding;
        WorldSurfaceView worldSurfaceView = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        ViewGroup.LayoutParams layoutParams = worldViewBinding.dragPointerView.getLayoutParams();
        Intrinsics.checkNotNull(layoutParams, "null cannot be cast to non-null type android.widget.AbsoluteLayout.LayoutParams");
        AbsoluteLayout.LayoutParams layoutParams2 = (AbsoluteLayout.LayoutParams) layoutParams;
        WorldViewBinding worldViewBinding2 = this.binding;
        if (worldViewBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding2 = null;
        }
        int width = worldViewBinding2.dragPointerLayout.getWidth();
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding3 = null;
        }
        layoutParams2.x = (width - worldViewBinding3.dragPointerView.getWidth()) / 2;
        WorldViewBinding worldViewBinding4 = this.binding;
        if (worldViewBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4 = null;
        }
        int height = worldViewBinding4.dragPointerLayout.getHeight();
        WorldViewBinding worldViewBinding5 = this.binding;
        if (worldViewBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding5 = null;
        }
        layoutParams2.y = (height - worldViewBinding5.dragPointerView.getHeight()) / 2;
        WorldViewBinding worldViewBinding6 = this.binding;
        if (worldViewBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding6 = null;
        }
        worldViewBinding6.dragPointerView.setLayoutParams(layoutParams2);
        selectByDragPointer(layoutParams2.x, layoutParams2.y);
        WorldSurfaceView worldSurfaceView2 = this.mGLView;
        if (worldSurfaceView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
        } else {
            worldSurfaceView = worldSurfaceView2;
        }
        worldSurfaceView.setOwnAvatarHidden$app_debug(true);
        updateObjectPanel();
    }

    private final void chatWithObject(SLObjectInfo objectInfo) {
        if (!(objectInfo instanceof SLObjectAvatarInfo) || ((SLObjectAvatarInfo) objectInfo).getIsMyAvatarField()) {
            return;
        }
        ChatFragment.Companion companion = ChatFragment.INSTANCE;
        ChatterID.Companion companion2 = ChatterID.INSTANCE;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        DetailsActivity.INSTANCE.showEmbeddedDetails(this, ChatFragment.class, companion.makeSelection(companion2.getUserChatterID(userManager.getUserID(), objectInfo.getId())));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean detailsVisible() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(fragmentManager, "getSupportFragmentManager(...)");
        Fragment fragment = fragmentManager.findFragmentById(R.id.details);
        return fragment != null && fragment.isVisible();
    }

    private final void displayHUD(int id) {
        Debug.Printf("Displaying HUD with ID %d", Integer.valueOf(id));
        this.displayedHUDid = id;
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.setDisplayedHUDid$app_debug(id);
        if (this.displayedHUDid != this.prevDisplayedHUDid) {
            this.hudScaleFactor = 1.0f;
            this.hudOffsetX = 0.0f;
            this.hudOffsetY = 0.0f;
            this.prevDisplayedHUDid = this.displayedHUDid;
        }
        WorldSurfaceView worldSurfaceView2 = this.mGLView;
        if (worldSurfaceView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView2 = null;
        }
        worldSurfaceView2.setHUDScaleFactor$app_debug(this.hudScaleFactor);
        WorldSurfaceView worldSurfaceView3 = this.mGLView;
        if (worldSurfaceView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView3 = null;
        }
        worldSurfaceView3.setHUDOffset$app_debug(this.hudOffsetX, this.hudOffsetY);
        if (this.displayedHUDid != 0) {
            handlePickedObject(null);
        }
        updateObjectPanel();
    }

    public final void dragSelectorSetRawPosition(int x, int y) {
        int[] location = new int[2];
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.dragPointerLayout.getLocationOnScreen(location);
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding3 = null;
        }
        int width = x - (worldViewBinding3.dragPointerView.getWidth() / 2);
        WorldViewBinding worldViewBinding4 = this.binding;
        if (worldViewBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4 = null;
        }
        int height = y - (worldViewBinding4.dragPointerView.getHeight() / 2);
        WorldViewBinding worldViewBinding5 = this.binding;
        if (worldViewBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding5 = null;
        }
        ViewGroup.LayoutParams layoutParams = worldViewBinding5.dragPointerView.getLayoutParams();
        AbsoluteLayout.LayoutParams layoutParams2 = layoutParams instanceof AbsoluteLayout.LayoutParams ? (AbsoluteLayout.LayoutParams) layoutParams : null;
        if (layoutParams2 != null) {
            int i = width - location[0];
            WorldViewBinding worldViewBinding6 = this.binding;
            if (worldViewBinding6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding6 = null;
            }
            int width2 = worldViewBinding6.dragPointerLayout.getWidth();
            WorldViewBinding worldViewBinding7 = this.binding;
            if (worldViewBinding7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding7 = null;
            }
            layoutParams2.x = Math.max(Math.min(i, width2 - worldViewBinding7.dragPointerView.getWidth()), 0);
            int i2 = height - location[1];
            WorldViewBinding worldViewBinding8 = this.binding;
            if (worldViewBinding8 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding8 = null;
            }
            int height2 = worldViewBinding8.dragPointerLayout.getHeight();
            WorldViewBinding worldViewBinding9 = this.binding;
            if (worldViewBinding9 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding9 = null;
            }
            layoutParams2.y = Math.max(Math.min(i2, height2 - worldViewBinding9.dragPointerView.getHeight()), 0);
            WorldViewBinding worldViewBinding10 = this.binding;
            if (worldViewBinding10 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                worldViewBinding2 = worldViewBinding10;
            }
            worldViewBinding2.dragPointerView.setLayoutParams(layoutParams2);
            selectByDragPointer(layoutParams2.x, layoutParams2.y);
        }
    }

    private final void endDragSelection() {
        this.isDragging = false;
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.setOwnAvatarHidden$app_debug(false);
        updateObjectPanel();
        beginCountingButtonsFade();
        beginCountingObjectDeselect();
    }

    private final void enterVrView() {
        if (ContextCompat.checkSelfPermission(this, "android.permission.RECORD_AUDIO") != 0) {
            Debug.Printf("Cardboard: audio permission not yet granted", new Object[0]);
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.RECORD_AUDIO"}, 100);
        } else {
            Debug.Printf("Cardboard: audio permission already granted", new Object[0]);
            startVrActivity("cardboard");
        }
    }

    /* BUILD 9.46: install the FPS counter box into the root
     * layout, below the chat panel (so chat stays above it)
     * and above the 3D surface. It starts GONE; onResume
     * shows it only while the 3D settings toggle
     * (show_fps_counter, default OFF) is on. The box itself
     * handles its own drag touches and persisted position
     * (FpsOverlay); nothing else in the layout is touched. */
    private final void installFpsOverlay(WorldViewBinding binding) {
        try {
            android.view.View root = binding.getRoot();
            if (!(root instanceof android.view.ViewGroup)) {
                return;
            }
            android.view.ViewGroup rootGroup = (android.view.ViewGroup) root;
            final WorldViewActivity self = this;
            FpsOverlay overlay = new FpsOverlay(this,
                    PreferenceManager.getDefaultSharedPreferences(getBaseContext()),
                    new java.util.function.Supplier<Float>() {
                        @Override
                        public Float get() {
                            WorldSurfaceView gl = self.mGLView;
                            return Float.valueOf(gl != null ? gl.getCurrentFps() : 0.0f);
                        }
                    });
            overlay.setTextSupplier(new java.util.function.Supplier<String>() {
                @Override
                public String get() {
                    WorldSurfaceView gl = self.mGLView;
                    float real = gl != null ? gl.getCurrentFps() : 0.0f;
                    if (self.zeroFgController != null
                            && self.zeroFgController.isGenerationActive()) {
                        // BUILD 9.87: real side is native real-presented
                        // rate over the same window as presented.
                        return FpsOverlay.formatFpsPair(
                                self.zeroFgController.realPresentedFps(),
                                self.zeroFgController.presentedFps());
                    }
                    return FpsOverlay.formatFps(real);
                }
            });
            int chatIndex = rootGroup.indexOfChild(binding.chatPanelView);
            if (chatIndex >= 0) {
                rootGroup.addView(overlay, chatIndex);
            } else {
                rootGroup.addView(overlay);
            }
            // Keep the persisted fraction placed across
            // rotation/resize of the root.
            rootGroup.addOnLayoutChangeListener(new android.view.View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(android.view.View v, int l, int t, int r, int b,
                                           int ol, int ot, int orr, int ob) {
                    if (self.fpsOverlay != null
                            && self.fpsOverlay.getVisibility() == android.view.View.VISIBLE) {
                        self.fpsOverlay.applyPosition();
                    }
                    if (self.ramOverlay9188 != null
                            && self.ramOverlay9188
                                    .getVisibility()
                                    == android.view.View.VISIBLE) {
                        self.ramOverlay9188
                                .applyPosition();
                    }
                }
            });
            this.fpsOverlay = overlay;
            /* BUILD 9.188: RAM box in the same
             * spot family, below chat like FPS. */
            RamOverlay ram = new RamOverlay(this,
                    PreferenceManager
                            .getDefaultSharedPreferences(
                                    getBaseContext()));
            int chatIndex9188 = rootGroup
                    .indexOfChild(
                            binding.chatPanelView);
            if (chatIndex9188 >= 0) {
                rootGroup.addView(ram,
                        chatIndex9188);
            } else {
                rootGroup.addView(ram);
            }
            this.ramOverlay9188 = ram;
            /* Live toggle: apply the moment the
             * preference changes, not only on
             * resume. Registered here, removed in
             * onPause; onResume re-reads it. */
            this.ramPrefListener9188 =
                    new android.content
                            .SharedPreferences
                            .OnSharedPreferenceChangeListener() {
                        @Override
                        public void
                                onSharedPreferenceChanged(
                                        android.content
                                                .SharedPreferences
                                                prefs,
                                        String key) {
                            if (RamOverlay.KEY_ENABLED
                                    .equals(key)
                                    && self
                                            .ramOverlay9188
                                            != null) {
                                self.ramOverlay9188
                                        .setEnabledVisible(
                                                RamOverlay
                                                        .isEnabled(
                                                                prefs));
                            }
                        }
                    };
        } catch (Throwable t) {
            Debug.Printf("FPS overlay install failed (%s)", String.valueOf(t));
            this.fpsOverlay = null;
            this.ramOverlay9188 = null;
        }
    }

    private final void initContentView() {
        WorldViewBinding worldViewBindingInflate = WorldViewBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(worldViewBindingInflate, "inflate(...)");
        this.binding = worldViewBindingInflate;
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        setContentView(worldViewBinding.getRoot());
        installFpsOverlay(worldViewBinding);
        // BUILD 9.3-diag (scope A, full-screen fill):
        // neutralize the content column's fitsSystemWindows
        // NOW, before the first window-insets dispatch can
        // reach it -- see neutralizeContentInsets.
        neutralizeContentInsets(worldViewBinding.insetsBackground);
        installImeInsets(worldViewBinding);
        loadChatWindowState954();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        applyCompactTopBar(toolbar);
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding3 = null;
        }
        worldViewBinding3.buttonCamOff.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$6(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding4 = this.binding;
        if (worldViewBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4 = null;
        }
        worldViewBinding4.buttonCamOn.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$7(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding4b = this.binding;
        if (worldViewBinding4b == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4b = null;
        }
        worldViewBinding4b.buttonCamSave.setOnClickListener(new View.OnClickListener() { // BUILD 43: camera-position Save beside the camera button
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.this.onCamSaveButton();
            }
        });
        WorldViewBinding worldViewBinding4c = this.binding;
        if (worldViewBinding4c == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4c = null;
        }
        worldViewBinding4c.buttonCamReset.setOnClickListener(new View.OnClickListener() { // BUILD 43: camera-position Reset beside the camera button
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.this.onCamResetButton();
            }
        });
        setupScreenshotHud(); // BUILD 9.123
        WorldViewBinding worldViewBinding5 = this.binding;
        if (worldViewBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding5 = null;
        }
        worldViewBinding5.buttonHud.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$8(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding6 = this.binding;
        if (worldViewBinding6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding6 = null;
        }
        worldViewBinding6.buttonVolume.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$9(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding7 = this.binding;
        if (worldViewBinding7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding7 = null;
        }
        worldViewBinding7.volumePanelView.setUserManager(this.userManager);
        worldViewBinding7.wornItemsPanelView.setUserManager(this.userManager);
        WorldViewBinding worldViewBinding8 = this.binding;
        if (worldViewBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding8 = null;
        }
        worldViewBinding8.volumePanelView.setMusicPlayListener(new Function1<String, Unit>() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity.initContentView.5
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(String str) {
                invoke2(str);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(String url) {
                Intrinsics.checkNotNullParameter(url, "url");
                WorldViewActivity.this.lastAskedMusicUrl = url;
            }
        });
        WorldViewBinding worldViewBinding9 = this.binding;
        if (worldViewBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding9 = null;
        }
        worldViewBinding9.buttonGestures.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$10(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding10 = this.binding;
        if (worldViewBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding10 = null;
        }
        worldViewBinding10.gesturePanelView.setUserManager(this.userManager);
        WorldViewBinding worldViewBinding11 = this.binding;
        if (worldViewBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding11 = null;
        }
        worldViewBinding11.buttonChat.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$11(WorldViewActivity.this, view);
            }
        });
        // Build 7.9 (Talk toggle): wire the Talk button that sits
        // next to the chat button in the bottom controls column.
        this.talkButton = (Button) findViewById(R.id.button_talk);
        Button talkButtonLocal = this.talkButton;
        if (talkButtonLocal != null) {
            talkButtonLocal.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambdaTalk
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    WorldViewActivity.this.onTalkButton();
                }
            });
        }
        updateTalkButton();
        WorldViewBinding worldViewBinding12 = this.binding;
        if (worldViewBinding12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding12 = null;
        }
        worldViewBinding12.chatPanelView.setUserManager(this.userManager);
        WorldViewBinding worldViewBinding13 = this.binding;
        if (worldViewBinding13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding13 = null;
        }
        worldViewBinding13.chatPanelView.setCloseListener(new Function0<Unit>() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity.initContentView.8
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                WorldViewActivity.this.closeChatPanel();
            }
        });
        WorldViewBinding worldViewBinding14 = this.binding;
        if (worldViewBinding14 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding14 = null;
        }
        worldViewBinding14.chatPanelView.setMoveToggleListener(new Function0<Unit>() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity.initContentView.9
            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                WorldViewActivity.this.toggleChatPanelPosition();
            }
        });
        // BUILD 9.51 (item 5): Float/Dock toggle + grip drag
        worldViewBinding14.chatPanelView.setFloatToggleListener(
                new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        WorldViewActivity.this.toggleChatPanelFloat();
                        return Unit.INSTANCE;
                    }
                });
        worldViewBinding14.chatPanelView.setGripTouchListener(
                new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v,
                            MotionEvent event) {
                        return WorldViewActivity.this
                                .onChatGripTouch(v, event);
                    }
                });
        WorldViewBinding worldViewBinding15 = this.binding;
        if (worldViewBinding15 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding15 = null;
        }
        worldViewBinding15.buttonStandUp.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$12(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding16 = this.binding;
        if (worldViewBinding16 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding16 = null;
        }
        worldViewBinding16.buttonGroundSit.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$13(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBindingRunToggle = this.binding;
        if (worldViewBindingRunToggle == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBindingRunToggle = null;
        }
        worldViewBindingRunToggle.buttonRunToggle.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.this.onRunToggleButton();
            }
        });
        WorldViewBinding worldViewBinding17 = this.binding;
        if (worldViewBinding17 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding17 = null;
        }
        worldViewBinding17.buttonStopFlying.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$14(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding18 = this.binding;
        if (worldViewBinding18 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding18 = null;
        }
        worldViewBinding18.buttonAnimSync.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$15(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding18b = this.binding;
        if (worldViewBinding18b == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding18b = null;
        }
        worldViewBinding18b.buttonTextureRefresh.setOnClickListener(new View.OnClickListener() { // BUILD 39: texture refresh, below AnimSync
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.this.onTextureRefreshButton();
            }
        });
        WorldViewBinding worldViewBinding19 = this.binding;
        if (worldViewBinding19 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding19 = null;
        }
        worldViewBinding19.objectChatButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$16(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding20 = this.binding;
        if (worldViewBinding20 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding20 = null;
        }
        worldViewBinding20.objectMoreButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$17(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding20inv = this.binding;
        if (worldViewBinding20inv == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding20inv = null;
        }
        worldViewBinding20inv.objectInventoryButton.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$22(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding21 = this.binding;
        if (worldViewBinding21 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding21 = null;
        }
        worldViewBinding21.objectPayButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$18(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding22 = this.binding;
        if (worldViewBinding22 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding22 = null;
        }
        worldViewBinding22.objectSitButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$19(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding23 = this.binding;
        if (worldViewBinding23 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding23 = null;
        }
        worldViewBinding23.objectStandButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$20(WorldViewActivity.this, view);
            }
        });
        WorldViewBinding worldViewBinding24 = this.binding;
        if (worldViewBinding24 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding24 = null;
        }
        worldViewBinding24.objectTouchButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WorldViewActivity.initContentView$lambda$21(WorldViewActivity.this, view);
            }
        });
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        this.mGLView = new WorldSurfaceView(this, userManager);
        WorldViewBinding worldViewBinding25 = this.binding;
        if (worldViewBinding25 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding25 = null;
        }
        FrameLayout frameLayout = worldViewBinding25.worldViewHolder;
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        frameLayout.addView(worldSurfaceView);
        this.zeroFgController = new ZeroFgPresenterController(this);
        frameLayout.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right,
                    int bottom, int oldLeft, int oldTop, int oldRight,
                    int oldBottom) {
                if (WorldViewActivity.this.zeroFgController != null
                        && v instanceof FrameLayout) {
                    WorldViewActivity.this.zeroFgController
                            .onHolderResized((FrameLayout) v);
                }
            }
        });
        WorldViewBinding worldViewBinding26 = this.binding;
        if (worldViewBinding26 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding26 = null;
        }
        worldViewBinding26.buttonMoveForward.setOnTouchListener(this);
        WorldViewBinding worldViewBinding27 = this.binding;
        if (worldViewBinding27 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding27 = null;
        }
        worldViewBinding27.buttonMoveBackward.setOnTouchListener(this);
        WorldViewBinding worldViewBinding28 = this.binding;
        if (worldViewBinding28 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding28 = null;
        }
        worldViewBinding28.buttonTurnLeft.setOnTouchListener(this);
        WorldViewBinding worldViewBinding29 = this.binding;
        if (worldViewBinding29 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding29 = null;
        }
        worldViewBinding29.buttonTurnRight.setOnTouchListener(this);
        WorldViewBinding worldViewBinding30 = this.binding;
        if (worldViewBinding30 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding30 = null;
        }
        worldViewBinding30.buttonMoveForward.setFocusable(false);
        WorldViewBinding worldViewBinding31 = this.binding;
        if (worldViewBinding31 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding31 = null;
        }
        worldViewBinding31.buttonMoveBackward.setFocusable(false);
        WorldViewBinding worldViewBinding32 = this.binding;
        if (worldViewBinding32 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding32 = null;
        }
        worldViewBinding32.buttonTurnLeft.setFocusable(false);
        WorldViewBinding worldViewBinding33 = this.binding;
        if (worldViewBinding33 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding33 = null;
        }
        worldViewBinding33.buttonTurnRight.setFocusable(false);
        WorldViewBinding worldViewBinding34 = this.binding;
        if (worldViewBinding34 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding34 = null;
        }
        worldViewBinding34.buttonFlyUpward.setOnTouchListener(this);
        WorldViewBinding worldViewBinding35 = this.binding;
        if (worldViewBinding35 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding35 = null;
        }
        worldViewBinding35.buttonFlyDownward.setOnTouchListener(this);
        WorldViewBinding worldViewBinding36 = this.binding;
        if (worldViewBinding36 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding36 = null;
        }
        worldViewBinding36.buttonFlyUpward.setFocusable(false);
        WorldViewBinding worldViewBinding37 = this.binding;
        if (worldViewBinding37 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding37 = null;
        }
        worldViewBinding37.buttonFlyDownward.setFocusable(false);
        WorldViewBinding worldViewBinding38 = this.binding;
        if (worldViewBinding38 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding38 = null;
        }
        worldViewBinding38.voiceStatusView3d.setShowActiveChatterName(true);
        WorldViewBinding worldViewBinding39 = this.binding;
        if (worldViewBinding39 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding39 = null;
        }
        worldViewBinding39.worldViewTouchReceiver.setOnTouchListener(this.worldViewTouchListener);
        WorldViewBinding worldViewBinding40 = this.binding;
        if (worldViewBinding40 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            worldViewBinding2 = worldViewBinding40;
        }
        worldViewBinding2.objectControlsPanel.setVisibility(8);
        View offlineLayout = findViewById(R.id.offline_notify_status_layout);
        if (offlineLayout != null) {
            offlineLayout.setBackgroundColor(Color.argb(128, 0, 0, 0));
            int padding = (int) TypedValue.applyDimension(1, 10.0f, getResources().getDisplayMetrics());
            offlineLayout.setPadding(padding, padding, padding, padding);
        }
        // BUILD 9.3-diag (scope E): the Deselect button
        // joins the bottom control row here (its visibility
        // is driven by updateObjectPanel from then on).
        setupDeselectButton();
        setupResetSkeletonButton();
        setupHoverPanel();
        setupObjectEdit9158();
        setupCreateButton9182();
        setupMediaOverlay();
    }

    /** BUILD 8.1-diag (web media, Phase 2): build the media
     *  controls bar into the overlays container, register as
     *  the media focus listener, and offer the view root as
     *  the IME host. The bar is the Phoenix analogue of the
     *  reference's prim media controls: play/pause, back,
     *  forward, home, reload, stop, zoom -- shown while a
     *  media face is focused and the agent holds the entry's
     *  control permission; the entry's MINI control set shows
     *  only play/pause + back/forward/home. */
    private void setupMediaOverlay() {
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        MediaSurfaceManager.INSTANCE.setFocusHost(b.worldViewHolder);
        MediaSurfaceManager.INSTANCE.setMediaFocusListener(
                new MediaSurfaceManager.MediaFocusListener() {
                    @Override
                    public void onMediaFocusChanged() {
                        refreshMediaOverlay();
                    }
                });
        int pad = (int) TypedValue.applyDimension(1, 6.0f, getResources().getDisplayMetrics());
        // BUILD 9.3-diag (scopes B+D): the controls bar is
        // now the floating media panel -- header strip
        // (drag grip + minimize), the 2x4 grid, Done below
        // -- built by buildMediaPanel from the grid seam
        // (mediaBarGridLabels), so the layout the rig
        // grades is the layout the activity shows.
        MediaPanelViews panelViews = buildMediaPanel(this, new MediaPanelCallbacks() {
            @Override
            public void onCell(int index) {
                onMediaPanelCell(index);
            }

            @Override
            public void onDone() {
                MediaSurfaceManager.INSTANCE.clearFocus();
            }

            @Override
            public void onToggleMinimize() {
                toggleMediaPanelMinimized();
            }
        });
        android.widget.LinearLayout bar = panelViews.panel;
        this.mediaGridRow1 = panelViews.row1;
        this.mediaGridRow2 = panelViews.row2;
        this.mediaDoneButton = panelViews.doneButton;
        this.mediaMinimizeButton = panelViews.minimizeButton;
        this.mediaPlayPauseButton = panelViews.cells[0];
        this.mediaBackButton = panelViews.cells[1];
        this.mediaForwardButton = panelViews.cells[2];
        this.mediaHomeButton = panelViews.cells[3];
        this.mediaReloadButton = panelViews.cells[4];
        this.mediaStopButton = panelViews.cells[5];
        this.mediaZoomButton = panelViews.cells[6];
        this.mediaKeyboardButton = panelViews.cells[7];
        // BUILD 9.3-diag (scope D): the panel drags by its
        // header -- the grip label and the header's empty
        // area both carry the drag listener. The minimize
        // button and every grid/Done button are clickable
        // children and consume their own touches, so
        // buttons still tap normally and only the header
        // strip starts a drag.
        View.OnTouchListener dragListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                return onMediaPanelGripTouch(event);
            }
        };
        panelViews.grip.setOnTouchListener(dragListener);
        panelViews.header.setOnTouchListener(dragListener);
        android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = (int) TypedValue.applyDimension(1, 96.0f, getResources().getDisplayMetrics());
        int barSideMargin = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
        lp.leftMargin = barSideMargin;
        lp.rightMargin = barSideMargin;
        bar.setLayoutParams(lp);
        bar.setVisibility(View.GONE);
        b.worldOverlaysContainer.addView(bar);
        this.mediaControlsBar = bar;
        // BUILD 9.1-diag: the floating keyboard panel,
        // anchored above the controls bar, full width so
        // the ten-key rows stay tappable. Hidden until the
        // Keyboard button opens it; refreshMediaOverlay
        // closes it whenever media focus (and with it the
        // bar) goes away.
        android.widget.LinearLayout panel = new android.widget.LinearLayout(this);
        panel.setOrientation(android.widget.LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(178, 24, 24, 24));
        panel.setPadding(pad, pad, pad, pad);
        android.widget.FrameLayout.LayoutParams panelLp = new android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        panelLp.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL;
        panelLp.bottomMargin = (int) TypedValue.applyDimension(1, 148.0f, getResources().getDisplayMetrics());
        int sideMargin = (int) TypedValue.applyDimension(1, 8.0f, getResources().getDisplayMetrics());
        panelLp.leftMargin = sideMargin;
        panelLp.rightMargin = sideMargin;
        panel.setLayoutParams(panelLp);
        panel.setVisibility(View.GONE);
        b.worldOverlaysContainer.addView(panel);
        this.mediaKeyboardPanel = panel;
        rebuildMediaKeyboardPanel();
    }

    /** BUILD 9.1-diag: (re)build the keyboard panel's rows
     *  from MediaKeyboard's layer data for the current
     *  shift/symbol state. Keys are non-focusable for the
     *  same reason as the controls buttons (addMediaButton):
     *  a focusable key would steal Android view focus from
     *  the surface WebView the keys are dispatched into. */
    private void rebuildMediaKeyboardPanel() {
        android.widget.LinearLayout panel = this.mediaKeyboardPanel;
        if (panel == null) {
            return;
        }
        panel.removeAllViews();
        com.lumiyaviewer.lumiya.media.MediaKeyboard.KeySpec[][] rows =
                this.mediaKeyboardSymbols
                        ? com.lumiyaviewer.lumiya.media.MediaKeyboard.SYMBOL_ROWS
                        : com.lumiyaviewer.lumiya.media.MediaKeyboard.LETTER_ROWS;
        for (com.lumiyaviewer.lumiya.media.MediaKeyboard.KeySpec[] rowSpecs : rows) {
            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            for (final com.lumiyaviewer.lumiya.media.MediaKeyboard.KeySpec spec : rowSpecs) {
                android.widget.Button key = new android.widget.Button(this);
                String label = spec.label;
                if (spec.action == com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_NONE
                        && this.mediaKeyboardShift && !this.mediaKeyboardSymbols
                        && spec.ch >= 'a' && spec.ch <= 'z') {
                    label = String.valueOf(Character.toUpperCase(spec.ch));
                }
                if (spec.action == com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_NONE
                        && spec.ch == ' ') {
                    label = "Space";
                }
                key.setText(label);
                key.setTextSize(13.0f);
                key.setAllCaps(false);
                key.setFocusable(false);
                key.setMinWidth(0);
                key.setMinimumWidth(0);
                key.setPadding(0, 0, 0, 0);
                android.widget.LinearLayout.LayoutParams klp =
                        new android.widget.LinearLayout.LayoutParams(
                                0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                                spec.ch == ' ' ? 3.0f : 1.0f);
                key.setLayoutParams(klp);
                key.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onMediaKeyboardKey(spec);
                    }
                });
                row.addView(key);
            }
            panel.addView(row);
        }
    }

    private void toggleMediaKeyboard() {
        android.widget.LinearLayout panel = this.mediaKeyboardPanel;
        if (panel == null) {
            return;
        }
        if (panel.getVisibility() == View.VISIBLE) {
            panel.setVisibility(View.GONE);
        } else {
            rebuildMediaKeyboardPanel();
            // BUILD 9.3-diag: the keyboard panel anchors
            // above the media panel, which is taller than
            // the pre-9.3 single row (and may have been
            // dragged) -- compute its bottom margin from
            // the panel's live geometry instead of 9.1's
            // fixed 148dp.
            android.widget.FrameLayout.LayoutParams panelLp =
                    (android.widget.FrameLayout.LayoutParams) panel.getLayoutParams();
            panelLp.bottomMargin = mediaKeyboardBottomMarginPx();
            panel.setLayoutParams(panelLp);
            panel.setVisibility(View.VISIBLE);
        }
    }

    private void hideMediaKeyboard() {
        android.widget.LinearLayout panel = this.mediaKeyboardPanel;
        if (panel != null && panel.getVisibility() == View.VISIBLE) {
            panel.setVisibility(View.GONE);
        }
    }

    /** BUILD 9.1-diag: one panel key press. Character keys
     *  resolve through MediaKeyboard.keyForChar (the shift
     *  state uppercases letters first; shifted symbols
     *  carry their own shift meta from the mapping) and go
     *  to the focused surface via the manager; with no
     *  field focused in the page the dispatched events are
     *  harmless. Shift is one-shot on the letter layer. */
    private void onMediaKeyboardKey(com.lumiyaviewer.lumiya.media.MediaKeyboard.KeySpec spec) {
        switch (spec.action) {
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_SHIFT:
                this.mediaKeyboardShift = !this.mediaKeyboardShift;
                rebuildMediaKeyboardPanel();
                return;
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_SYMBOLS:
                this.mediaKeyboardSymbols = true;
                rebuildMediaKeyboardPanel();
                return;
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_LETTERS:
                this.mediaKeyboardSymbols = false;
                rebuildMediaKeyboardPanel();
                return;
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_HIDE:
                hideMediaKeyboard();
                return;
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_BACKSPACE:
                MediaSurfaceManager.INSTANCE.focusedKeyboardKey(KeyEvent.KEYCODE_DEL, 0);
                return;
            case com.lumiyaviewer.lumiya.media.MediaKeyboard.ACTION_ENTER:
                MediaSurfaceManager.INSTANCE.focusedKeyboardKey(KeyEvent.KEYCODE_ENTER, 0);
                return;
            default:
                break;
        }
        char c = spec.ch;
        if (this.mediaKeyboardShift && !this.mediaKeyboardSymbols
                && c >= 'a' && c <= 'z') {
            c = Character.toUpperCase(c);
        }
        int[] mapping = com.lumiyaviewer.lumiya.media.MediaKeyboard.keyForChar(c);
        if (mapping != null) {
            MediaSurfaceManager.INSTANCE.focusedKeyboardKey(mapping[0], mapping[1]);
        }
        if (this.mediaKeyboardShift) {
            this.mediaKeyboardShift = false;
            rebuildMediaKeyboardPanel();
        }
    }

    /* BUILD 9.3-diag (scopes B+D): the media panel's
     * callbacks, addressed by grid index in
     * mediaBarGridLabels order (0=Play .. 7=Keyboard). */
    public interface MediaPanelCallbacks {
        void onCell(int index);

        void onDone();

        void onToggleMinimize();
    }

    /* BUILD 9.3-diag: the built media panel's parts, so
     * setupMediaOverlay can wire the activity's button
     * fields and the rig can grade the real view tree. */
    public static final class MediaPanelViews {
        public android.widget.LinearLayout panel;
        public android.widget.LinearLayout header;
        public android.view.View grip;
        public android.widget.Button minimizeButton;
        public android.widget.LinearLayout row1;
        public android.widget.LinearLayout row2;
        public android.widget.Button[] cells;
        public android.widget.Button doneButton;
    }

    /* BUILD 9.3-diag: one media panel button, with the
     * properties the pre-9.3 bar's addMediaButton set. */
    private static android.widget.Button mediaPanelButton(android.content.Context ctx,
                                                          String label) {
        android.widget.Button button = new android.widget.Button(ctx);
        button.setText(label);
        button.setTextSize(13.0f);
        button.setAllCaps(false);
        // BUILD 9.0-diag (media interaction fix): the
        // overlay buttons must not take Android view focus.
        // A focused Button becomes the window's input
        // target, and the media surface's WebView then has
        // no live input connection -- no on-screen keyboard
        // can ever appear for a page text field after any
        // overlay press (the movement buttons in
        // initContentView are set non-focusable for the
        // same reason). Clicks still fire; focus stays
        // with the surface WebView.
        button.setFocusable(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        return button;
    }

    /* BUILD 9.3-diag (scope B): Nessa's controls layout --
     * "rows of 2 x 4 buttons each and the done button
     * below them". The grid's labels and order, factored
     * out: buildMediaPanel builds exactly this, and the
     * rig grades it. Row 1 is the always-present set;
     * row 2 carries the mode-dependent cells (see
     * mediaBarCellVisibility). */
    public static String[][] mediaBarGridLabels() {
        return new String[][]{
                {"Play", "Back", "Fwd", "Home"},
                {"Reload", "Stop", "Zoom", "Keyboard"}};
    }

    /* BUILD 9.3-diag (scope B): per-cell visibility in
     * grid order, derived from mediaBarOptionalButtons so
     * the 9.2 mode rule stays the single source of truth.
     * A hidden cell is INVISIBLE, never GONE: the grid
     * keeps its 2x4 shape in MINI mode (Reload/Stop/Zoom
     * leave empty cells; Keyboard keeps its own cell --
     * in the pre-9.3 single row, the mini set's buttons
     * each carried a ~88dp default minimum width, so six
     * of them overflowed portrait width and Keyboard, the
     * last cell, was clipped off the row's right edge;
     * the weight-1 grid cells cannot overflow). */
    public static int[] mediaBarCellVisibility(boolean mini) {
        boolean[] optional = mediaBarOptionalButtons(mini);
        return new int[]{
                View.VISIBLE, View.VISIBLE, View.VISIBLE, View.VISIBLE,
                optional[0] ? View.VISIBLE : View.INVISIBLE,
                optional[1] ? View.VISIBLE : View.INVISIBLE,
                optional[2] ? View.VISIBLE : View.INVISIBLE,
                optional[3] ? View.VISIBLE : View.INVISIBLE};
    }

    /* BUILD 9.3-diag (scopes B+D): build the floating
     * media panel: a header strip (grip label + minimize
     * toggle) over the 2x4 grid with Done full-width
     * below it. The panel is a vertical LinearLayout;
     * grid cells are weight-1 within their rows, so the
     * panel fits any portrait width without horizontal
     * clipping in either mode. The grip is a plain label
     * (not clickable), so touches on it land on the
     * header, where setupMediaOverlay puts the drag
     * listener. Static and context-driven so the rig can
     * build and measure the real tree. */
    public static MediaPanelViews buildMediaPanel(android.content.Context ctx,
                                           final MediaPanelCallbacks callbacks) {
        MediaPanelViews views = new MediaPanelViews();
        float density = ctx.getResources().getDisplayMetrics().density;
        int pad = (int) (6.0f * density);
        android.widget.LinearLayout panel = new android.widget.LinearLayout(ctx);
        panel.setOrientation(android.widget.LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(178, 24, 24, 24));
        panel.setPadding(pad, pad, pad, pad);
        android.widget.LinearLayout header = new android.widget.LinearLayout(ctx);
        header.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.TextView grip = new android.widget.TextView(ctx);
        grip.setText("≡ Media");
        grip.setTextColor(Color.WHITE);
        grip.setTextSize(12.0f);
        grip.setPadding(pad, pad / 2, pad, pad / 2);
        header.addView(grip, new android.widget.LinearLayout.LayoutParams(
                0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        android.widget.Button minimize = mediaPanelButton(ctx, "–");
        minimize.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callbacks.onToggleMinimize();
            }
        });
        header.addView(minimize);
        panel.addView(header);
        String[][] labels = mediaBarGridLabels();
        views.cells = new android.widget.Button[8];
        android.widget.LinearLayout[] rows = new android.widget.LinearLayout[2];
        int idx = 0;
        for (int r = 0; r < labels.length; r++) {
            android.widget.LinearLayout row = new android.widget.LinearLayout(ctx);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            for (int c = 0; c < labels[r].length; c++) {
                final int cellIndex = idx;
                android.widget.Button cell = mediaPanelButton(ctx, labels[r][c]);
                cell.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        callbacks.onCell(cellIndex);
                    }
                });
                row.addView(cell, new android.widget.LinearLayout.LayoutParams(
                        0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
                views.cells[idx] = cell;
                idx++;
            }
            panel.addView(row, new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
            rows[r] = row;
        }
        android.widget.Button done = mediaPanelButton(ctx, "Done");
        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callbacks.onDone();
            }
        });
        panel.addView(done, new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
        views.panel = panel;
        views.header = header;
        views.grip = grip;
        views.minimizeButton = minimize;
        views.row1 = rows[0];
        views.row2 = rows[1];
        views.doneButton = done;
        return views;
    }

    /** BUILD 9.2-diag: visibility of the controls bar's
     *  optional buttons, as {reload, stop, zoom,
     *  keyboard}. Reload/Stop/Zoom stay hidden in MINI
     *  mode (the 9.1 behaviour, unchanged). The Keyboard
     *  button is visible in BOTH modes: 9.1 hid it in
     *  MINI, but the MINI bar (play/pause + back/fwd/
     *  home) is the bar the device actually presents for
     *  a focused surface (Nessa's 9.1 screenshot: the
     *  Gremlins Inc YouTube entry is CONTROLS_MINI), so
     *  the floating keyboard was unreachable and the
     *  device log carried zero keyboard staging. */
    static boolean[] mediaBarOptionalButtons(boolean mini) {
        return new boolean[] {!mini, !mini, !mini, true};
    }

    /** Recompute the controls bar from the manager's focus
     *  state. Called on the main thread (focus changes
     *  originate in picks and button clicks). */
    private void refreshMediaOverlay() {
        if (this.mediaControlsBar == null) {
            return;
        }
        MediaSurfaceManager manager = MediaSurfaceManager.INSTANCE;
        boolean show = manager.focusedTextureID() != null && manager.mayControlFocused();
        this.mediaControlsBar.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) {
            this.mediaControlsStageShown = false;
            // BUILD 9.1-diag: the floating keyboard belongs
            // to the focused surface; it closes with the bar.
            hideMediaKeyboard();
            applyOverlayGating();
            return;
        }
        boolean mini = manager.focusedControlsMode()
                == com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry.CONTROLS_MINI;
        // BUILD 9.3-diag (scope B): cell visibilities come
        // from the grid seam -- hidden cells go INVISIBLE
        // so the 2x4 grid holds its shape in MINI mode.
        int[] cells = mediaBarCellVisibility(mini);
        this.mediaReloadButton.setVisibility(cells[4]);
        this.mediaStopButton.setVisibility(cells[5]);
        this.mediaZoomButton.setVisibility(cells[6]);
        if (this.mediaKeyboardButton != null) {
            this.mediaKeyboardButton.setVisibility(cells[7]);
        }
        // BUILD 9.3-diag (scope D): the panel's minimized
        // state and any dragged position persist across
        // focus changes; re-assert both on every show, and
        // clamp the dragged position into the (possibly
        // rotated) parent once it has been laid out.
        applyMediaPanelMinimized();
        if (this.mediaPanelPlaced) {
            final android.widget.LinearLayout barNow = this.mediaControlsBar;
            barNow.post(new Runnable() {
                @Override
                public void run() {
                    clampMediaPanelIntoParent();
                }
            });
        }
        if (!this.mediaControlsStageShown) {
            // BUILD 9.2-diag staging, extended by 9.3: one
            // line per focus gain, so the next device log
            // proves which bar mode was presented (and that
            // the Keyboard button was in it, in the grid).
            this.mediaControlsStageShown = true;
        }
        com.lumiyaviewer.lumiya.media.MediaSurface surface = manager.focusedSurface();
        this.mediaPlayPauseButton.setText(
                surface != null && surface.isPlaying() ? "Pause" : "Play");
        this.mediaBackButton.setEnabled(surface != null && surface.canGoBack());
        this.mediaForwardButton.setEnabled(surface != null && surface.canGoForward());
        // BUILD 9.51 (item 4): media focus changes must not
        // resurrect the bar while chat is open.
        applyOverlayGating();
    }

    /* BUILD 9.3-diag (scopes B+D): one grid cell press,
     * by grid index -- the same manager calls the pre-9.3
     * row's per-button listeners made. */
    private void onMediaPanelCell(int index) {
        MediaSurfaceManager manager = MediaSurfaceManager.INSTANCE;
        switch (index) {
            case 0:
                manager.focusedPlayPause();
                break;
            case 1:
                manager.focusedBack();
                break;
            case 2:
                manager.focusedForward();
                break;
            case 3:
                manager.focusedHome();
                break;
            case 4:
                manager.focusedReload();
                break;
            case 5:
                manager.focusedStop();
                break;
            case 6:
                manager.focusedZoom();
                break;
            case 7:
                toggleMediaKeyboard();
                break;
            default:
                break;
        }
    }

    /* BUILD 9.3-diag (scope D): minimize/restore the
     * media panel. Minimized, only the header strip (grip
     * + restore toggle) remains -- still draggable, still
     * in the overlays container, so touches outside the
     * strip keep reaching the world. Staged once per
     * toggle. */
    private void toggleMediaPanelMinimized() {
        this.mediaPanelMinimized = !this.mediaPanelMinimized;
        applyMediaPanelMinimized();
    }

    /* BUILD 9.3-diag (scope D): the panel body's
     * visibility for a minimized state -- GONE, so the
     * collapsed panel is exactly its header strip.
     * Factored out for the rig. */
    public static int mediaPanelBodyVisibility(boolean minimized) {
        return minimized ? View.GONE : View.VISIBLE;
    }

    /* BUILD 9.3-diag (scope D): apply the minimized state
     * to the panel's body (grid rows + Done). The floating
     * keyboard belongs to the expanded panel and closes
     * with it. */
    private void applyMediaPanelMinimized() {
        int bodyVisibility = mediaPanelBodyVisibility(this.mediaPanelMinimized);
        if (this.mediaGridRow1 != null) {
            this.mediaGridRow1.setVisibility(bodyVisibility);
        }
        if (this.mediaGridRow2 != null) {
            this.mediaGridRow2.setVisibility(bodyVisibility);
        }
        if (this.mediaDoneButton != null) {
            this.mediaDoneButton.setVisibility(bodyVisibility);
        }
        if (this.mediaMinimizeButton != null) {
            this.mediaMinimizeButton.setText(this.mediaPanelMinimized ? "+" : "–");
        }
        if (this.mediaPanelMinimized) {
            hideMediaKeyboard();
        }
    }

    /* BUILD 9.3-diag (scope D): the drag clamp -- a panel
     * margin stays within [0, parent - panel] on its axis
     * (and at 0 when the panel is the larger of the two).
     * Factored out for the rig. */
    public static int clampPanelMargin(int proposed, int parentSize, int panelSize) {
        int max = Math.max(0, parentSize - panelSize);
        return Math.max(0, Math.min(proposed, max));
    }

    /* BUILD 9.3-diag (scope D): convert the panel from
     * its default bottom-centre placement to explicit
     * top-left margins at its current on-screen position,
     * the first time a drag starts. The width is pinned
     * to the measured width so margins can actually move
     * it (a MATCH_PARENT panel has nowhere to go). */
    private void ensureMediaPanelPlaced() {
        android.widget.LinearLayout bar = this.mediaControlsBar;
        if (bar == null || this.mediaPanelPlaced) {
            return;
        }
        android.widget.FrameLayout.LayoutParams lp =
                (android.widget.FrameLayout.LayoutParams) bar.getLayoutParams();
        int w = bar.getWidth();
        if (w > 0) {
            lp.width = w;
        }
        lp.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
        lp.leftMargin = bar.getLeft();
        lp.topMargin = bar.getTop();
        lp.rightMargin = 0;
        lp.bottomMargin = 0;
        bar.setLayoutParams(lp);
        this.mediaPanelPlaced = true;
    }

    /* BUILD 9.3-diag (scope D): clamp a placed panel back
     * inside its parent (rotation can leave a dragged
     * position outside the new bounds). */
    private void clampMediaPanelIntoParent() {
        android.widget.LinearLayout bar = this.mediaControlsBar;
        if (bar == null || !this.mediaPanelPlaced) {
            return;
        }
        android.view.View parent = (android.view.View) bar.getParent();
        if (parent == null || parent.getWidth() <= 0 || parent.getHeight() <= 0) {
            return;
        }
        android.widget.FrameLayout.LayoutParams lp =
                (android.widget.FrameLayout.LayoutParams) bar.getLayoutParams();
        int left = clampPanelMargin(lp.leftMargin, parent.getWidth(), bar.getWidth());
        int top = clampPanelMargin(lp.topMargin, parent.getHeight(), bar.getHeight());
        if (left != lp.leftMargin || top != lp.topMargin) {
            lp.leftMargin = left;
            lp.topMargin = top;
            bar.setLayoutParams(lp);
        }
    }

    /* BUILD 9.3-diag (scope D): the header drag. Moves
     * are applied live through the panel's margins
     * (clamped to the parent); only the DROP is staged,
     * so a long drag costs one log line. Returns true for
     * every event it is offered -- the listener sits only
     * on the grip and the header's non-button area, so
     * consuming there can never eat a button press. */
    private boolean onMediaPanelGripTouch(android.view.MotionEvent event) {
        android.widget.LinearLayout bar = this.mediaControlsBar;
        if (bar == null) {
            return false;
        }
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                ensureMediaPanelPlaced();
                android.widget.FrameLayout.LayoutParams downLp =
                        (android.widget.FrameLayout.LayoutParams) bar.getLayoutParams();
                this.mediaDragStartLeft = downLp.leftMargin;
                this.mediaDragStartTop = downLp.topMargin;
                this.mediaDragDownRawX = event.getRawX();
                this.mediaDragDownRawY = event.getRawY();
                this.mediaDragActive = true;
                return true;
            case android.view.MotionEvent.ACTION_MOVE:
                if (!this.mediaDragActive) {
                    return false;
                }
                android.view.View parent = (android.view.View) bar.getParent();
                int parentW = parent != null ? parent.getWidth() : 0;
                int parentH = parent != null ? parent.getHeight() : 0;
                android.widget.FrameLayout.LayoutParams moveLp =
                        (android.widget.FrameLayout.LayoutParams) bar.getLayoutParams();
                moveLp.leftMargin = clampPanelMargin(
                        this.mediaDragStartLeft + (int) (event.getRawX() - this.mediaDragDownRawX),
                        parentW, bar.getWidth());
                moveLp.topMargin = clampPanelMargin(
                        this.mediaDragStartTop + (int) (event.getRawY() - this.mediaDragDownRawY),
                        parentH, bar.getHeight());
                bar.setLayoutParams(moveLp);
                return true;
            case android.view.MotionEvent.ACTION_UP:
            case android.view.MotionEvent.ACTION_CANCEL:
                if (this.mediaDragActive) {
                    this.mediaDragActive = false;
                    android.widget.FrameLayout.LayoutParams upLp =
                            (android.widget.FrameLayout.LayoutParams) bar.getLayoutParams();
                }
                return true;
            default:
                return false;
        }
    }

    /* BUILD 9.3-diag: the floating keyboard's bottom
     * margin -- it anchors above the media panel. With
     * the panel dragged, that is the space above the
     * panel's current top edge; at the default placement
     * it is the panel's bottom margin plus its height. */
    private int mediaKeyboardBottomMarginPx() {
        float density = getResources().getDisplayMetrics().density;
        int fallback = (int) (264.0f * density);
        android.widget.LinearLayout bar = this.mediaControlsBar;
        if (bar == null) {
            return fallback;
        }
        if (this.mediaPanelPlaced) {
            android.view.View parent = (android.view.View) bar.getParent();
            int parentH = parent != null ? parent.getHeight() : 0;
            int top = bar.getTop();
            if (parentH > 0 && top > 0) {
                return Math.max((int) (8.0f * density),
                        parentH - top + (int) (8.0f * density));
            }
            return fallback;
        }
        int barHeight = bar.getHeight();
        return (int) (96.0f * density)
                + (barHeight > 0 ? barHeight : (int) (170.0f * density))
                + (int) (8.0f * density);
    }

    /* BUILD 9.3-diag (scope E): the Deselect visibility
     * rule -- shown exactly while a pick is held, with a
     * live circuit, outside a drag-selection. Factored
     * out for the rig (TouchModelTest). */
    public static boolean deselectButtonVisible(boolean hasPicked, boolean hasCircuit,
                                                boolean isDragging) {
        return hasPicked && hasCircuit && !isDragging;
    }

    /* BUILD 9.3-diag (scope E): build the explicit
     * Deselect button into the bottom control row,
     * immediately LEFT of the run/ground-sit stack: the
     * stack's parent row gets the button at the stack's
     * own index, bottom-aligned like its neighbours.
     * Resources are frozen, so the button is code-built
     * in the cluster's own idiom (world_view.xml: the
     * move-control background attr, fab diameter, 14dp
     * padding, fitCenter) with the existing close icon.
     * BUILD 9.65: selection hides the move pad + run
     * toggle GONE, freeing far more width than this
     * button takes, so the right-anchored sit/stand
     * buttons stay on-screen when it appears. */
    private void setupDeselectButton() {
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        android.widget.ImageButton sitButton = b.buttonGroundSit;
        android.view.ViewGroup stack =
                (android.view.ViewGroup) sitButton.getParent();
        android.view.ViewGroup row = stack != null
                ? (android.view.ViewGroup) stack.getParent() : null;
        if (row == null) {
            return;
        }
        android.widget.ImageButton button = new android.widget.ImageButton(this);
        android.util.TypedValue themeValue = new android.util.TypedValue();
        if (getTheme().resolveAttribute(R.attr.buttonShapeMoveControl,
                themeValue, true) && themeValue.resourceId != 0) {
            button.setBackgroundResource(themeValue.resourceId);
        }
        button.setImageResource(R.drawable.icon_material_close);
        button.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        int pad = (int) TypedValue.applyDimension(1, 14.0f,
                getResources().getDisplayMetrics());
        button.setPadding(pad, pad, pad, pad);
        button.setContentDescription("Deselect");
        button.setFocusable(false);
        int size = (int) TypedValue.applyDimension(1, 56.0f,
                getResources().getDisplayMetrics());
        android.widget.LinearLayout.LayoutParams lp =
                new android.widget.LinearLayout.LayoutParams(size, size);
        lp.gravity = android.view.Gravity.BOTTOM;
        button.setLayoutParams(lp);
        button.setVisibility(View.GONE);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onDeselectButton();
            }
        });
        row.addView(button, row.indexOfChild(stack));
        this.deselectButton = button;
    }





    /* BUILD 9.3-diag (scope E): the Deselect press --
     * exactly the existing deselect end state: the null
     * pick (selection, highlight, object panel and the
     * deselect timer's basis all clear through
     * handlePickedObject) plus the media-focus release a
     * non-media pick performs, so a focused media surface
     * is let go too. The tap-empty-space and avatar
     * deselect routes are untouched. */
    private void onDeselectButton() {
        handlePickedObject(null);
        MediaSurfaceManager.INSTANCE.onNonMediaPicked();
    }

    /* BUILD 9.158 rezzed-object edit controls. Edit
     * button joins the object-controls panel (code-
     * built, frozen resources); the edit panel floats
     * bottom-centre in the overlays container like the
     * media bar. Session: begin selects the linkset
     * root sim-side and shows panel+gizmo; steps move
     * the root (local prediction + ObjectPosition /
     * ObjectRotation); Done resends the resting
     * transform reliably, hides the panel, and
     * releases the object through the normal deselect
     * end state, returning the HUD to normal. */
    private void setupObjectEdit9158() {
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        android.widget.Button edit =
                new android.widget.Button(this);
        edit.setText("Edit");
        edit.setContentDescription("Edit object");
        edit.setFocusable(false);
        edit.setVisibility(View.GONE);
        edit.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        beginObjectEdit9158();
                    }
                });
        b.objectControlsPanel.addView(edit);
        this.editObjectButton9158 = edit;
        ObjectEditPanel9158 panel =
                new ObjectEditPanel9158(this,
                        new ObjectEditPanel9158
                                .Listener() {
                            @Override
                            public void onEditStep9158(
                                    int control,
                                    boolean hold) {
                                stepObjectEdit9158(
                                        control, hold);
                            }

                            @Override
                            public void
                                    onEditStepEnd9158() {
                                flushObjectEdit9158();
                            }

                            @Override
                            public void
                                    onEditModeToggle9158() {
                                com.lumiyaviewer.lumiya
                                        .render.ObjectEdit9158
                                        .mode9158 =
                                        com.lumiyaviewer
                                                .lumiya.render
                                                .ObjectEdit9158
                                                .mode9158
                                        == com.lumiyaviewer
                                                .lumiya.render
                                                .ObjectEdit9158
                                                .MODE_POS9158
                                        ? com.lumiyaviewer
                                                .lumiya.render
                                                .ObjectEdit9158
                                                .MODE_ROT9158
                                        : com.lumiyaviewer
                                                .lumiya.render
                                                .ObjectEdit9158
                                                .MODE_POS9158;
                                if (editPanel9158
                                        != null) {
                                    editPanel9158
                                            .setMode9158(
                                            com.lumiyaviewer
                                                    .lumiya
                                                    .render
                                                    .ObjectEdit9158
                                                    .mode9158);
                                }
                                beginCountingObjectDeselect();
                            }

                            @Override
                            public void
                                    onEditDone9158() {
                                endObjectEdit9158(true);
                            }

                            @Override
                            public void onEditTake9160() {
                                confirmTakeObject9160();
                            }

                            @Override
                            public void
                                    onEditReset9163() {
                                resetObjectEdit9163();
                            }

                            @Override
                            public void
                                    onEditDelete9181() {
                                confirmDeleteObject9181();
                            }

                            @Override
                            public void
                                    onEditContents9181() {
                                showContents9182();
                            }

                            @Override
                            public void
                                    onEditColour9182() {
                                showColour9182();
                            }

                            @Override
                            public void
                                    onEditTexture9182() {
                                showTexture9182();
                            }

                            @Override
                            public void
                                    onEditSize9188() {
                                showSize9188();
                            }

                            @Override
                            public void onEditSide9188(
                                    int side) {
                                setEditSide9188(side);
                            }
                        });
        android.widget.FrameLayout.LayoutParams lp =
                new android.widget.FrameLayout
                        .LayoutParams(
                        android.widget.FrameLayout
                                .LayoutParams.WRAP_CONTENT,
                        android.widget.FrameLayout
                                .LayoutParams
                                .WRAP_CONTENT);
        lp.gravity = android.view.Gravity.BOTTOM
                | android.view.Gravity.CENTER_HORIZONTAL;
        lp.bottomMargin = (int) TypedValue
                .applyDimension(1, 96.0f,
                        getResources()
                                .getDisplayMetrics());
        panel.getRoot().setLayoutParams(lp);
        b.worldOverlaysContainer.addView(
                panel.getRoot());
        this.editPanel9158 = panel;
    }

    /* BUILD 9.160 Take (Nessa: Pick Up / Take
     * button in the edit HUD, labelled exactly
     * "Take"). Firestorm parity: Take asks for
     * confirmation, then sends one reliable
     * DeRezObject with DRD_TAKE_INTO_AGENT_INVENTORY
     * for the linkset root -- the existing
     * SLAgentCircuit.DerezObject path the object
     * derez dialog already uses. Cancel keeps the
     * edit session untouched. Confirm flushes any
     * resting transform first, sends the take,
     * then releases edit/HUD to normal. Fail-safe:
     * nothing is deleted locally; if the sim
     * refuses (no permission), the object stays
     * rezzed and the sim alert explains why. */
    private void confirmTakeObject9160() {
        final SLObjectInfo root = this.editTarget9158;
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        String name = root.getName();
        String message = getString(
                com.lumiyaviewer.lumiya.phoenix.R
                        .string.derez_confirm_take)
                + (name != null && !name.isEmpty()
                        ? "\n\n" + name : "");
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Take",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.dismiss();
                                takeObject9160(root,
                                        circuit);
                            }
                        })
                .setNegativeButton("Cancel",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.cancel();
                            }
                        })
                .create().show();
    }

    private void takeObject9160(SLObjectInfo root,
            SLAgentCircuit circuit) {
        if (root == null || circuit == null
                || this.editTarget9158 != root) {
            return;
        }
        /* Resting transform first (coalesced flush,
         * exactly as Done), then the take. */
        flushObjectEdit9158();
        circuit.DerezObject(root.getLocalID(),
                com.lumiyaviewer.lumiya.slproto.types
                        .EDeRezDestination
                        .DRD_TAKE_INTO_AGENT_INVENTORY);
        com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.takes9160++;
        /* Release edit/HUD to normal. The object
         * itself is removed by the sim (KillObject)
         * if the take succeeds; on refusal it stays
         * and can be re-edited. */
        endObjectEdit9158(true);
    }

    /* BUILD 9.181 Delete rezzed object: same
     * shape as Take (9.160) -- confirmation first,
     * cancel keeps the edit session untouched,
     * confirm flushes the resting transform, sends
     * one reliable DeRezObject with DRD_TRASH for
     * the linkset root (the destination the object
     * derez dialog already uses), then releases
     * edit/HUD. Nothing is deleted locally; on sim
     * refusal the object stays and its alert says
     * why. */
    private void confirmDeleteObject9181() {
        final SLObjectInfo root = this.editTarget9158;
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        String name = root.getName();
        String message = getString(
                com.lumiyaviewer.lumiya.phoenix.R
                        .string.derez_confirm_delete)
                + (name != null && !name.isEmpty()
                        ? "\n\n" + name : "")
                + "\n\nIt will move to your Trash folder.";
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Delete",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.dismiss();
                                deleteObject9181(root,
                                        circuit);
                            }
                        })
                .setNegativeButton("Cancel",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.cancel();
                            }
                        })
                .create().show();
    }

    private void deleteObject9181(SLObjectInfo root,
            SLAgentCircuit circuit) {
        if (root == null || circuit == null
                || this.editTarget9158 != root) {
            return;
        }
        flushObjectEdit9158();
        circuit.DerezObject(root.getLocalID(),
                com.lumiyaviewer.lumiya.slproto.types
                        .EDeRezDestination.DRD_TRASH);
        com.lumiyaviewer.lumiya.render.Perf9181
                .objectDelete9181++;
        endObjectEdit9158(true);
    }

    /* BUILD 9.182 Contents dialog: Contents in
     * the edit panel now opens a box listing what
     * is inside the rezzed object (name, type,
     * permissions), with a + button opening the
     * 9.181 Add-to-contents search, a Take button
     * per item, Take all, and Refresh. Tapping a
     * notecard/script offers Edit, opening the
     * existing editor on the task item; other
     * items offer Take. The list subscribes to
     * the same task-inventory pool the existing
     * contents view uses and requests a fresh
     * copy on open, so adds/takes/saves refresh
     * it in place. The edit session stays open
     * throughout; nothing is removed locally. */
    private void showContents9182() {
        final SLObjectInfo root = this.editTarget9158;
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || circuit.getModules() == null
                || circuit.getModules().getInventory() == null
                || this.userManager == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        com.lumiyaviewer.lumiya.render.Perf9182
                .contentsOpen9182++;
        final int localID = root.getLocalID();
        final java.util.List<com.lumiyaviewer.lumiya
                .slproto.inventory.SLInventoryEntry>
                entries = new java.util.ArrayList<>();
        final android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        int pad = (int) TypedValue.applyDimension(1,
                12.0f, getResources()
                        .getDisplayMetrics());
        body.setPadding(pad, pad, pad, 0);
        final android.widget.TextView status =
                new android.widget.TextView(this);
        status.setText("Loading contents…");
        body.addView(status);
        final android.widget.LinearLayout rows =
                new android.widget.LinearLayout(this);
        rows.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        final android.widget.ScrollView scroll =
                new android.widget.ScrollView(this);
        scroll.addView(rows);
        body.addView(scroll, new android.widget
                .LinearLayout.LayoutParams(
                android.widget.LinearLayout
                        .LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(1,
                        340.0f, getResources()
                                .getDisplayMetrics())));
        final android.widget.LinearLayout buttons =
                new android.widget.LinearLayout(this);
        buttons.setOrientation(
                android.widget.LinearLayout.HORIZONTAL);
        final android.widget.Button addButton =
                new android.widget.Button(this);
        addButton.setText("+ Add");
        addButton.setContentDescription(
                "Add item to contents");
        final android.widget.Button takeAllButton =
                new android.widget.Button(this);
        takeAllButton.setText("Take all");
        takeAllButton.setEnabled(false);
        final android.widget.Button refreshButton =
                new android.widget.Button(this);
        refreshButton.setText("Refresh");
        android.widget.LinearLayout.LayoutParams blp =
                new android.widget.LinearLayout
                        .LayoutParams(0,
                        android.widget.LinearLayout
                                .LayoutParams
                                .WRAP_CONTENT, 1.0f);
        buttons.addView(addButton, blp);
        buttons.addView(takeAllButton,
                new android.widget.LinearLayout
                        .LayoutParams(0,
                        android.widget.LinearLayout
                                .LayoutParams
                                .WRAP_CONTENT, 1.0f));
        buttons.addView(refreshButton,
                new android.widget.LinearLayout
                        .LayoutParams(0,
                        android.widget.LinearLayout
                                .LayoutParams
                                .WRAP_CONTENT, 1.0f));
        body.addView(buttons);
        String objectName = root.getName();
        final android.app.AlertDialog dialog =
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Contents"
                                + (objectName != null
                                        && !objectName
                                                .isEmpty()
                                        ? " — " + objectName
                                        : ""))
                        .setView(body)
                        .setNegativeButton("Close", null)
                        .create();
        final Runnable rebuild = new Runnable() {
            @Override
            public void run() {
                rows.removeAllViews();
                if (entries.isEmpty()) {
                    status.setText(
                            "This object is empty.");
                } else {
                    status.setText(entries.size()
                            + (entries.size() == 1
                                    ? " item" : " items")
                            + " — tap a notecard or"
                            + " script to edit it");
                }
                takeAllButton.setEnabled(
                        !entries.isEmpty());
                for (final com.lumiyaviewer.lumiya
                        .slproto.inventory
                        .SLInventoryEntry entry
                        : entries) {
                    android.widget.LinearLayout row =
                            new android.widget
                                    .LinearLayout(
                                    WorldViewActivity
                                            .this);
                    row.setOrientation(android.widget
                            .LinearLayout.HORIZONTAL);
                    row.setGravity(android.view
                            .Gravity.CENTER_VERTICAL);
                    android.widget.TextView label =
                            new android.widget
                                    .TextView(
                                    WorldViewActivity
                                            .this);
                    label.setText((entry.name != null
                            ? entry.name : "")
                            + "\n"
                            + contentsTypeLabel9182(
                                    entry)
                            + " · "
                            + com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .permLabel9182(
                                            entry.ownerMask,
                                            entry.baseMask));
                    label.setPadding(0, pad / 2, pad,
                            pad / 2);
                    row.addView(label,
                            new android.widget
                                    .LinearLayout
                                    .LayoutParams(0,
                                    android.widget
                                            .LinearLayout
                                            .LayoutParams
                                            .WRAP_CONTENT,
                                    1.0f));
                    android.widget.Button take =
                            new android.widget.Button(
                                    WorldViewActivity
                                            .this);
                    take.setText("Take");
                    take.setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(
                                        View v) {
                                    confirmTakeContents9182(
                                            root, entry);
                                }
                            });
                    row.addView(take);
                    row.setOnClickListener(
                            new View.OnClickListener() {
                                @Override
                                public void onClick(
                                        View v) {
                                    showContentsItem9182(
                                            root, entry);
                                }
                            });
                    rows.addView(row);
                }
            }
        };
        final Subscription<Integer,
                com.lumiyaviewer.lumiya.slproto
                        .inventory.SLTaskInventory>[]
                subscription = new Subscription[1];
        subscription[0] = this.userManager
                .getObjectsManager()
                .getObjectTaskInventory()
                .subscribe(Integer.valueOf(localID),
                        UIThreadExecutor.INSTANCE
                                .getInstance(),
                        new Subscription.OnData<
                                com.lumiyaviewer.lumiya
                                        .slproto.inventory
                                        .SLTaskInventory>() {
                            @Override
                            public void onData(
                                    com.lumiyaviewer
                                            .lumiya.slproto
                                            .inventory
                                            .SLTaskInventory
                                            taskInventory) {
                                if (!dialog.isShowing()) {
                                    return;
                                }
                                entries.clear();
                                if (taskInventory != null
                                        && taskInventory
                                                .entries
                                                != null) {
                                    entries.addAll(
                                            taskInventory
                                                    .entries);
                                }
                                rebuild.run();
                            }
                        });
        dialog.setOnDismissListener(
                new android.content.DialogInterface
                        .OnDismissListener() {
                    @Override
                    public void onDismiss(
                            android.content
                                    .DialogInterface d) {
                        if (subscription[0] != null) {
                            subscription[0]
                                    .unsubscribe();
                            subscription[0] = null;
                        }
                    }
                });
        addButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        /* + opens the 9.181 search;
                         * this dialog stays open
                         * underneath and refreshes
                         * when the add lands. */
                        showContentsAdd9181();
                    }
                });
        takeAllButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        confirmTakeAllContents9182(
                                root,
                                new java.util
                                        .ArrayList<>(
                                        entries));
                    }
                });
        refreshButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        status.setText(
                                "Loading contents…");
                        userManager.getObjectsManager()
                                .requestTaskInventoryUpdate(
                                        localID);
                    }
                });
        dialog.show();
        this.userManager.getObjectsManager()
                .requestTaskInventoryUpdate(localID);
    }

    private String contentsTypeLabel9182(
            com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        try {
            int res = com.lumiyaviewer.lumiya.slproto
                    .inventory.SLAssetType.INSTANCE
                    .getByType(entry.assetType)
                    .getTypeDescription();
            if (res > 0) {
                return getString(res);
            }
        } catch (Exception e9182) {
            /* Fall through to the generic label. */
        }
        return "Item";
    }

    /* Tap on a contents row: notecards/scripts
     * offer Edit (existing editor, task save
     * path) plus Take; everything else offers
     * Take. */
    private void showContentsItem9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        if (root == null || entry == null
                || this.editTarget9158 != root) {
            return;
        }
        boolean editable = com.lumiyaviewer.lumiya
                .render.Perf9182.isEditable9182(
                        entry.assetType);
        android.app.AlertDialog.Builder builder =
                new android.app.AlertDialog
                        .Builder(this)
                        .setTitle(entry.name != null
                                ? entry.name : "Item")
                        .setMessage(
                                contentsTypeLabel9182(
                                        entry)
                                + " · "
                                + com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9182
                                        .permLabel9182(
                                                entry.ownerMask,
                                                entry.baseMask))
                        .setNegativeButton("Cancel", null);
        if (editable) {
            builder.setPositiveButton("Edit",
                    new android.content
                            .DialogInterface
                            .OnClickListener() {
                        @Override
                        public void onClick(
                                android.content
                                        .DialogInterface d,
                                int which) {
                            openContentsEditor9182(
                                    root, entry);
                        }
                    });
            builder.setNeutralButton("Take",
                    new android.content
                            .DialogInterface
                            .OnClickListener() {
                        @Override
                        public void onClick(
                                android.content
                                        .DialogInterface d,
                                int which) {
                            confirmTakeContents9182(
                                    root, entry);
                        }
                    });
        } else {
            builder.setPositiveButton("Take",
                    new android.content
                            .DialogInterface
                            .OnClickListener() {
                        @Override
                        public void onClick(
                                android.content
                                        .DialogInterface d,
                                        int which) {
                            confirmTakeContents9182(
                                    root, entry);
                        }
                    });
        }
        builder.create().show();
    }

    private void openContentsEditor9182(
            SLObjectInfo root,
            com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        if (root == null || entry == null
                || this.userManager == null
                || this.editTarget9158 != root) {
            return;
        }
        try {
            com.lumiyaviewer.lumiya.render.Perf9182
                    .contentsEditOpen9182++;
            startActivity(com.lumiyaviewer.lumiya.ui
                    .inventory.NotecardEditActivity
                    .createIntent(this,
                            this.userManager
                                    .getUserID(),
                            null, entry,
                            com.lumiyaviewer.lumiya
                                    .render.Perf9182
                                    .isScript9182(
                                            entry.assetType),
                            root.getId(),
                            root.getLocalID()));
        } catch (Exception e9182) {
            Toast.makeText(this,
                    "Could not open editor",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmTakeContents9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        if (root == null || entry == null
                || this.editTarget9158 != root) {
            return;
        }
        boolean moves = com.lumiyaviewer.lumiya
                .render.Perf9182.takeMoves9182(
                        entry.isCopyable());
        String message = "Take \"" + entry.name
                + "\" into your inventory?"
                + (moves
                        ? "\n\nThis item is no-copy: it"
                                + " will move out of the"
                                + " object."
                        : "\n\nA copy will go to your"
                                + " inventory; the item"
                                + " stays in the object.");
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Take",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface d,
                                    int which) {
                                d.dismiss();
                                SLAgentCircuit circuit =
                                        agentCircuit
                                                .getData();
                                if (circuit == null
                                        || circuit
                                                .getModules()
                                                == null
                                        || circuit
                                                .getModules()
                                                .getInventory()
                                                == null
                                        || editTarget9158
                                                != root) {
                                    return;
                                }
                                boolean sent = circuit
                                        .getModules()
                                        .getInventory()
                                        .TakeFromTaskInventory9182(
                                                entry,
                                                root.getLocalID());
                                Toast.makeText(
                                        WorldViewActivity
                                                .this,
                                        sent ? "Taking item"
                                                : "Inventory"
                                                        + " folder"
                                                        + " not"
                                                        + " ready"
                                                        + " yet",
                                        Toast.LENGTH_SHORT)
                                        .show();
                                if (sent
                                        && userManager
                                                != null) {
                                    /* The sim copy/move
                                     * lands async; refresh
                                     * again shortly so the
                                     * list settles. */
                                    mHandler.postDelayed(
                                            new Runnable() {
                                                @Override
                                                public void
                                                        run() {
                                                    if (userManager
                                                            != null) {
                                                        userManager
                                                                .getObjectsManager()
                                                                .requestTaskInventoryUpdate(
                                                                        root.getLocalID());
                                                    }
                                                }
                                            }, 1200L);
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    private void confirmTakeAllContents9182(
            final SLObjectInfo root,
            final java.util.List<com.lumiyaviewer
                    .lumiya.slproto.inventory
                    .SLInventoryEntry> entries) {
        if (root == null || entries == null
                || entries.isEmpty()
                || this.editTarget9158 != root) {
            return;
        }
        int noCopy = 0;
        for (com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry entry
                : entries) {
            if (!entry.isCopyable()) {
                noCopy++;
            }
        }
        String objectName = root.getName();
        String message = "Take all " + entries.size()
                + (entries.size() == 1 ? " item"
                        : " items")
                + " from \""
                + (objectName != null
                        && !objectName.isEmpty()
                        ? objectName : "this object")
                + "\" into a new inventory folder?"
                + (noCopy > 0
                        ? "\n\n" + noCopy
                                + (noCopy == 1
                                        ? " item is"
                                        : " items are")
                                + " no-copy and will"
                                + " move out of the"
                                + " object."
                        : "\n\nCopies will be taken;"
                                + " the items stay in"
                                + " the object.");
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Take all",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface d,
                                    int which) {
                                d.dismiss();
                                SLAgentCircuit circuit =
                                        agentCircuit
                                                .getData();
                                if (circuit == null
                                        || circuit
                                                .getModules()
                                                == null
                                        || circuit
                                                .getModules()
                                                .getInventory()
                                                == null
                                        || editTarget9158
                                                != root) {
                                    return;
                                }
                                java.util.HashSet<
                                        java.util.UUID>
                                        ids = new java
                                                .util
                                                .HashSet<>();
                                for (com.lumiyaviewer
                                        .lumiya.slproto
                                        .inventory
                                        .SLInventoryEntry e
                                        : entries) {
                                    if (e.uuid != null) {
                                        ids.add(e.uuid);
                                    }
                                }
                                String folderName = root
                                        .getName();
                                if (folderName == null
                                        || folderName
                                                .isEmpty()) {
                                    folderName =
                                            "Object contents";
                                }
                                com.lumiyaviewer.lumiya
                                        .render.Perf9182
                                        .contentsTakeAll9182++;
                                circuit.getModules()
                                        .getInventory()
                                        .CopyObjectContents(
                                                folderName,
                                                root.getLocalID(),
                                                ids,
                                                new com.google
                                                        .common
                                                        .base
                                                        .Function<
                                                        java.util
                                                                .UUID,
                                                        Void>() {
                                                    @Override
                                                    public Void
                                                            apply(
                                                            java.util
                                                                    .UUID
                                                                    folder) {
                                                        runOnUiThread(
                                                                new Runnable() {
                                                                    @Override
                                                                    public void
                                                                            run() {
                                                                        if (userManager
                                                                                != null) {
                                                                            userManager
                                                                                    .getObjectsManager()
                                                                                    .requestTaskInventoryUpdate(
                                                                                            root.getLocalID());
                                                                        }
                                                                        Toast.makeText(
                                                                                WorldViewActivity
                                                                                        .this,
                                                                                "Contents taken to inventory",
                                                                                Toast.LENGTH_SHORT)
                                                                                .show();
                                                                    }
                                                                });
                                                        return null;
                                                    }
                                                });
                                Toast.makeText(
                                        WorldViewActivity
                                                .this,
                                        "Taking all contents",
                                        Toast.LENGTH_SHORT)
                                        .show();
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    /* BUILD 9.181 Contents: pick an item from your
     * own inventory and add it into the rezzed
     * object being edited -- the mobile form of
     * Firestorm's Contents-tab drag-drop. Search
     * box filters your cached inventory by name
     * (items only: no folders, links or calling
     * cards, Firestorm willObjectAcceptInventory);
     * tapping a result asks for confirmation,
     * warning that a no-copy item moves out of
     * your inventory into the object while a
     * copyable item stays and a copy is added.
     * The edit session stays open throughout. */
    private void showContentsAdd9181() {
        final SLObjectInfo root = this.editTarget9158;
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || circuit.getModules() == null
                || circuit.getModules().getInventory() == null
                || this.userManager == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        final android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        final android.widget.EditText search =
                new android.widget.EditText(this);
        search.setHint("Search your inventory");
        search.setSingleLine(true);
        body.addView(search);
        final android.widget.ListView list =
                new android.widget.ListView(this);
        body.addView(list, new android.widget
                .LinearLayout.LayoutParams(
                android.widget.LinearLayout
                        .LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(1,
                        320.0f, getResources()
                                .getDisplayMetrics())));
        final java.util.List<com.lumiyaviewer.lumiya
                .slproto.inventory.SLInventoryEntry>
                results = new java.util.ArrayList<>();
        final ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout
                                .simple_list_item_1,
                        new java.util.ArrayList<String>());
        list.setAdapter(adapter);
        final android.app.AlertDialog dialog =
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Add to contents")
                        .setView(body)
                        .setNegativeButton("Cancel", null)
                        .create();
        final Runnable[] query = new Runnable[1];
        query[0] = new Runnable() {
            @Override
            public void run() {
                final String text = search.getText()
                        .toString().trim();
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final java.util.List<com
                                .lumiyaviewer.lumiya
                                .slproto.inventory
                                .SLInventoryEntry> found =
                                queryContentsCandidates9181(
                                        text);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!dialog.isShowing()) {
                                    return;
                                }
                                results.clear();
                                results.addAll(found);
                                adapter.clear();
                                for (com.lumiyaviewer
                                        .lumiya.slproto
                                        .inventory
                                        .SLInventoryEntry e
                                        : found) {
                                    adapter.add((e.name
                                            != null
                                            ? e.name : "")
                                            + (e.isCopyable()
                                            ? "" : " (no copy)"));
                                }
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                }).start();
            }
        };
        search.addTextChangedListener(
                new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                        query[0].run();
                    }
                });
        list.setOnItemClickListener(
                new android.widget.AdapterView
                        .OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            android.widget.AdapterView<?>
                                    parent, View view,
                            int position, long id) {
                        if (position < 0
                                || position >= results
                                        .size()) {
                            return;
                        }
                        dialog.dismiss();
                        confirmContentsAdd9181(root,
                                results.get(position));
                    }
                });
        dialog.show();
        query[0].run();
    }

    /* Cached-inventory name search for the contents
     * picker, off the UI thread. Items only, capped
     * at 100, alphabetical. */
    private java.util.List<com.lumiyaviewer.lumiya
            .slproto.inventory.SLInventoryEntry>
            queryContentsCandidates9181(String text) {
        java.util.List<com.lumiyaviewer.lumiya.slproto
                .inventory.SLInventoryEntry> out =
                new java.util.ArrayList<>();
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    this.userManager.getInventoryManager()
                            .getDatabase();
            if (db == null || db.getDb() == null) {
                return out;
            }
            String like = "%" + text.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_") + "%";
            android.database.Cursor cursor = com
                    .lumiyaviewer.lumiya.slproto.inventory
                    .SLInventoryEntry.query(db.getDb(),
                            "NOT isFolder AND name LIKE ?"
                                    + " ESCAPE '\\'",
                            new String[]{like},
                            "name COLLATE NOCASE LIMIT 100");
            try {
                while (cursor.moveToNext()) {
                    com.lumiyaviewer.lumiya.slproto
                            .inventory.SLInventoryEntry e =
                            new com.lumiyaviewer.lumiya
                                    .slproto.inventory
                                    .SLInventoryEntry(cursor);
                    if (com.lumiyaviewer.lumiya.render
                            .Perf9181.contentsEligible9181(
                                    e.isFolder,
                                    e.assetType)) {
                        out.add(e);
                    }
                }
            } finally {
                cursor.close();
            }
        } catch (Exception e) {
            /* Picker shows empty; never crash edit. */
        }
        return out;
    }

    private void confirmContentsAdd9181(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        if (root == null || entry == null
                || this.editTarget9158 != root) {
            return;
        }
        boolean moves = com.lumiyaviewer.lumiya.render
                .Perf9181.contentsMoves9181(
                        entry.isCopyable());
        String objectName = root.getName();
        String message = "Add \"" + entry.name
                + "\" to the contents of \""
                + (objectName != null
                        && !objectName.isEmpty()
                        ? objectName : "this object")
                + "\"?"
                + (moves
                        ? "\n\nThis item is no-copy: it will"
                                + " move out of your inventory"
                                + " into the object."
                        : "\n\nA copy will be added; the"
                                + " original stays in your"
                                + " inventory.");
        new android.app.AlertDialog.Builder(this)
                .setMessage(message)
                .setCancelable(true)
                .setPositiveButton("Add",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.dismiss();
                                SLAgentCircuit circuit =
                                        agentCircuit
                                                .getData();
                                if (circuit == null
                                        || circuit.getModules()
                                                == null
                                        || circuit.getModules()
                                                .getInventory()
                                                == null
                                        || editTarget9158
                                                != root) {
                                    return;
                                }
                                circuit.getModules()
                                        .getInventory()
                                        .AddToTaskInventory9181(
                                                entry,
                                                root.getLocalID(),
                                                root.getId());
                                Toast.makeText(
                                        WorldViewActivity
                                                .this,
                                        "Adding to contents",
                                        Toast.LENGTH_SHORT)
                                        .show();
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    /* BUILD 9.182 Create button: left screen edge,
     * vertically centred just above the photo
     * button's spot. BUILD 9.183 (Nessa: "doesn't
     * match theme, make it a circle with icon of
     * building blocks or something"): the same
     * circular themed control as the other round
     * buttons -- 56dp fab diameter, theme
     * buttonShapeMoveControl background (the
     * photo/deselect idiom), 14dp padding,
     * fitCenter -- with a drawn building-blocks
     * icon instead of the unthemed rectangular
     * "Create" text button. Position preserved. */
    private void setupCreateButton9182() {
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        android.widget.ImageButton create =
                new android.widget.ImageButton(this);
        android.util.TypedValue themeValue =
                new android.util.TypedValue();
        if (getTheme().resolveAttribute(
                R.attr.buttonShapeMoveControl,
                themeValue, true)
                && themeValue.resourceId != 0) {
            create.setBackgroundResource(
                    themeValue.resourceId);
        }
        create.setImageDrawable(
                buildingBlocksIcon9183());
        create.setScaleType(
                android.widget.ImageView.ScaleType
                        .FIT_CENTER);
        int pad = (int) TypedValue.applyDimension(
                1, 14.0f, getResources()
                        .getDisplayMetrics());
        create.setPadding(pad, pad, pad, pad);
        create.setContentDescription(
                "Create a prim");
        create.setFocusable(false);
        create.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showCreate9182();
                    }
                });
        int size = (int) TypedValue.applyDimension(
                1, 56.0f, getResources()
                        .getDisplayMetrics());
        android.widget.FrameLayout.LayoutParams lp =
                new android.widget.FrameLayout
                        .LayoutParams(size, size);
        lp.gravity = android.view.Gravity.LEFT
                | android.view.Gravity
                        .CENTER_VERTICAL;
        /* BUILD 9.184: align with the other
         * left-column buttons (anim-sync stack,
         * gestures/volume/chat sit flush at
         * 0 dp left margin; Create used 8 dp). */
        lp.leftMargin = (int) TypedValue
                .applyDimension(1,
                        com.lumiyaviewer.lumiya.render
                                .Perf9184
                                .CREATE_LEFT_MARGIN_DP_9184,
                        getResources()
                                .getDisplayMetrics());
        lp.bottomMargin = (int) TypedValue
                .applyDimension(1, 128.0f,
                        getResources()
                                .getDisplayMetrics());
        create.setLayoutParams(lp);
        b.worldOverlaysContainer.addView(create);
        this.createButton9182 = create;
    }

    /* BUILD 9.183 building-blocks icon, drawn
     * (no emoji, no new resource): three stacked
     * isometric cubes in the round buttons'
     * white-on-theme idiom. */
    private android.graphics.drawable.Drawable
            buildingBlocksIcon9183() {
        return new android.graphics.drawable
                .Drawable() {
            private int alpha9183 = 255;

            @Override
            public void draw(
                    android.graphics.Canvas canvas) {
                android.graphics.Rect bounds =
                        getBounds();
                float w = bounds.width();
                float h = bounds.height();
                if (w <= 0 || h <= 0) {
                    return;
                }
                android.graphics.Paint fill =
                        new android.graphics.Paint(
                                android.graphics.Paint
                                        .ANTI_ALIAS_FLAG);
                fill.setStyle(
                        android.graphics.Paint.Style
                                .FILL);
                android.graphics.Paint line =
                        new android.graphics.Paint(
                                android.graphics.Paint
                                        .ANTI_ALIAS_FLAG);
                line.setStyle(
                        android.graphics.Paint.Style
                                .STROKE);
                line.setStrokeWidth(
                        Math.max(1.5f, w * 0.045f));
                line.setStrokeJoin(
                        android.graphics.Paint.Join
                                .ROUND);
                /* Two cubes along the bottom, one
                 * centred on top. Each cube: top
                 * rhombus, left and right faces. */
                drawCube9183(canvas, fill, line,
                        w * 0.30f, h * 0.66f,
                        w * 0.30f);
                drawCube9183(canvas, fill, line,
                        w * 0.70f, h * 0.66f,
                        w * 0.30f);
                drawCube9183(canvas, fill, line,
                        w * 0.50f, h * 0.36f,
                        w * 0.30f);
            }

            private void drawCube9183(
                    android.graphics.Canvas canvas,
                    android.graphics.Paint fill,
                    android.graphics.Paint line,
                    float cx, float cy, float s) {
                float hw = s * 0.5f;
                float hh = s * 0.28f;
                float drop = s * 0.52f;
                android.graphics.Path top =
                        new android.graphics.Path();
                top.moveTo(cx, cy - hh);
                top.lineTo(cx + hw, cy);
                top.lineTo(cx, cy + hh);
                top.lineTo(cx - hw, cy);
                top.close();
                android.graphics.Path left =
                        new android.graphics.Path();
                left.moveTo(cx - hw, cy);
                left.lineTo(cx, cy + hh);
                left.lineTo(cx, cy + hh + drop);
                left.lineTo(cx - hw, cy + drop);
                left.close();
                android.graphics.Path right =
                        new android.graphics.Path();
                right.moveTo(cx + hw, cy);
                right.lineTo(cx, cy + hh);
                right.lineTo(cx, cy + hh + drop);
                right.lineTo(cx + hw, cy + drop);
                right.close();
                fill.setColor(Color.argb(
                        alpha9183, 255, 255, 255));
                canvas.drawPath(top, fill);
                fill.setColor(Color.argb(
                        alpha9183 * 3 / 4,
                        255, 255, 255));
                canvas.drawPath(left, fill);
                fill.setColor(Color.argb(
                        alpha9183 / 2,
                        255, 255, 255));
                canvas.drawPath(right, fill);
                line.setColor(Color.argb(
                        alpha9183, 255, 255, 255));
                canvas.drawPath(top, line);
                canvas.drawPath(left, line);
                canvas.drawPath(right, line);
            }

            @Override
            public void setAlpha(int alpha) {
                alpha9183 = alpha;
                invalidateSelf();
            }

            @Override
            public void setColorFilter(
                    android.graphics.ColorFilter
                            filter) {
            }

            @Override
            public int getOpacity() {
                return android.graphics
                        .PixelFormat.TRANSLUCENT;
            }
        };
    }

    private void toast9182(String text) {
        Toast.makeText(this, text,
                Toast.LENGTH_SHORT).show();
    }

    private void showCreate9182() {
        if (com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.active9158) {
            toast9182("Finish editing first "
                    + "(Done), then Create");
            return;
        }
        if (this.agentCircuit.getData() == null) {
            toast9182("Not connected yet");
            return;
        }
        if (this.createInFlight9183) {
            com.lumiyaviewer.lumiya.render.Perf9183
                    .createBusy9183++;
            toast9182("Still creating the last "
                    + "prim…");
            return;
        }
        com.lumiyaviewer.lumiya.render.Perf9182
                .createOpen9182++;
        new android.app.AlertDialog.Builder(this)
                .setTitle("Create prim")
                .setItems(com.lumiyaviewer.lumiya
                        .render.Perf9182
                        .PRIM_NAMES9182,
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                rezPrim9182(which);
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    /* Rez 2 m in front of the avatar at avatar
     * height, then watch for the new prim and
     * open the existing edit panel on it. */
    private void rezPrim9182(final int type) {
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (circuit == null || circuit.getModules()
                == null || circuit.getModules()
                        .getAvatarControl() == null) {
            toast9182("Not connected yet");
            return;
        }
        com.lumiyaviewer.lumiya.slproto.types
                .ImmutableVector pos = circuit
                .getModules().getAvatarControl()
                .getAgentPosition()
                .getImmutablePosition();
        if (pos == null) {
            toast9182("Avatar position not known yet");
            return;
        }
        float headingDeg = circuit.getModules()
                .getAvatarControl()
                .getAgentHeading();
        if (!com.lumiyaviewer.lumiya.render
                .Perf9183.finitePoint9183(
                        pos.x, pos.y, pos.z)
                || !Float.isFinite(headingDeg)) {
            toast9182("Avatar position not known yet");
            return;
        }
        float heading = headingDeg * 0.017453292f;
        /* BUILD 9.183: clamp the rez point inside
         * the region (past the edge the sim
         * refuses placement), RayStart is the
         * avatar position exactly, matching the
         * working inventory rez. */
        final float endX = com.lumiyaviewer.lumiya
                .render.Perf9183.clampRezCoord9183(
                        pos.x + (float) Math.cos(
                                heading) * 2.0f);
        final float endY = com.lumiyaviewer.lumiya
                .render.Perf9183.clampRezCoord9183(
                        pos.y + (float) Math.sin(
                                heading) * 2.0f);
        final float endZ = com.lumiyaviewer.lumiya
                .render.Perf9183.clampRezZ9183(pos.z);
        final java.util.Set<Integer> known =
                circuit.objectLocalIDs9182();
        boolean sent = circuit.createPrim9182(type,
                pos.x, pos.y, pos.z,
                endX, endY, endZ);
        if (!sent) {
            toast9182("Could not create prim");
            return;
        }
        this.createInFlight9183 = true;
        toast9182("Creating "
                + com.lumiyaviewer.lumiya.render
                        .Perf9182.PRIM_NAMES9182[type]
                + "…");
        /* BUILD 9.185: watcher ends on the
         * sim's own refusal instead of waiting
         * out the deadline (scan 46 busy=2),
         * retries once at a nearer/higher
         * point, and otherwise waits 20 s so
         * a late object update is not read as
         * refusal. */
        final float[] curEnd9185 = {endX, endY,
                endZ};
        final int[] attempt9185 = {0};
        final long[] sendMs9185 = {
                System.currentTimeMillis()};
        final long[] deadline9185 = {
                SystemClock.uptimeMillis()
                        + com.lumiyaviewer.lumiya
                                .render.Perf9185
                                .WATCHER_DEADLINE_MS9185};
        final float heading9185 = heading;
        final float posX9185 = pos.x;
        final float posY9185 = pos.y;
        final float posZ9185 = pos.z;
        final Runnable[] watch = new Runnable[1];
        watch[0] = new Runnable() {
            @Override
            public void run() {
                if (com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
                    createInFlight9183 = false;
                    return;
                }
                SLObjectInfo found = circuit
                        .findCreatedPrim9182(known,
                                curEnd9185[0],
                                curEnd9185[1],
                                curEnd9185[2]);
                if (found != null) {
                    createInFlight9183 = false;
                    pickedObject = found;
                    com.lumiyaviewer.lumiya.render
                            .Perf9182
                            .createEditOpen9182++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.found9185++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.lastOutcome9185 = 4;
                    beginObjectEdit9158();
                    toast9182("Prim created — "
                            + "editing it");
                    return;
                }
                boolean refused9185 = com
                        .lumiyaviewer.lumiya.render
                        .Perf9185
                        .failedPlaceAlert9185(com
                                .lumiyaviewer.lumiya
                                .render.Perf9185
                                .lastAlertText9185)
                        && com.lumiyaviewer.lumiya
                                .render.Perf9185
                                .lastAlertMs9185
                                >= sendMs9185[0];
                if (refused9185
                        && attempt9185[0] == 0) {
                    attempt9185[0] = 1;
                    float rx = com.lumiyaviewer
                            .lumiya.render.Perf9183
                            .clampRezCoord9183(posX9185
                                    + (float) Math.cos(
                                            heading9185)
                                            * com
                                            .lumiyaviewer
                                            .lumiya.render
                                            .Perf9185
                                            .RETRY_DIST_M9185);
                    float ry = com.lumiyaviewer
                            .lumiya.render.Perf9183
                            .clampRezCoord9183(posY9185
                                    + (float) Math.sin(
                                            heading9185)
                                            * com
                                            .lumiyaviewer
                                            .lumiya.render
                                            .Perf9185
                                            .RETRY_DIST_M9185);
                    float rz = com.lumiyaviewer
                            .lumiya.render.Perf9183
                            .clampRezZ9183(posZ9185
                                    + com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9185
                                            .RETRY_Z_LIFT_M9185);
                    curEnd9185[0] = rx;
                    curEnd9185[1] = ry;
                    curEnd9185[2] = rz;
                    sendMs9185[0] = System
                            .currentTimeMillis();
                    deadline9185[0] = SystemClock
                            .uptimeMillis()
                            + com.lumiyaviewer.lumiya
                                    .render.Perf9185
                                    .WATCHER_DEADLINE_MS9185;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.retries9185++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.lastOutcome9185 = 3;
                    toast9182("Placement refused, "
                            + "retrying nearer…");
                    circuit.createPrim9182(type,
                            posX9185, posY9185,
                            posZ9185, rx, ry, rz);
                    mHandler.postDelayed(watch[0],
                            400L);
                    return;
                }
                if (refused9185) {
                    createInFlight9183 = false;
                    com.lumiyaviewer.lumiya.render
                            .Perf9183
                            .createRefused9183++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185
                            .alertRefusals9185++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.lastOutcome9185 = 2;
                    /* BUILD 9.185: scan 48 later
                     * attempts were on group-owned
                     * land with parcelMember=0 and
                     * group choice none -- say so
                     * plainly instead of a bare
                     * refusal. */
                    toast9182("Prim did not rez: "
                            + com.lumiyaviewer.lumiya
                                    .render.Perf9185
                                    .lastAlertText9185
                            + (com.lumiyaviewer.lumiya
                                            .render.Perf9184
                                            .lastParcelGroupOwned9184
                                            == 1
                                    && com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9184
                                            .lastParcelMember9184
                                            == 0
                                    ? " This land is "
                                            + "group-owned "
                                            + "and you may "
                                            + "not be in "
                                            + "that group."
                                    : ""));
                    return;
                }
                if (SystemClock.uptimeMillis()
                        < deadline9185[0]) {
                    mHandler.postDelayed(watch[0],
                            400L);
                } else {
                    createInFlight9183 = false;
                    com.lumiyaviewer.lumiya.render
                            .Perf9183
                            .createRefused9183++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185
                            .watcherTimeouts9185++;
                    com.lumiyaviewer.lumiya.render
                            .Perf9185.lastOutcome9185 = 5;
                    toast9182("Prim did not rez. "
                            + "Check build is allowed "
                            + "here, then try again");
                }
            }
        };
        mHandler.postDelayed(watch[0], 400L);
    }
    /* Colour/texture edit target: the edit root,
     * own objects only (fail-open message;
     * group-modify of others' objects is not
     * attempted). Null + toast when refused. */
    private SLObjectInfo appearanceRoot9182() {
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return null;
        }
        java.util.UUID owner = root.getOwnerUUID();
        java.util.UUID me = this.userManager != null
                ? this.userManager.getUserID() : null;
        if (owner != null && me != null
                && !owner.equals(me)) {
            toast9182("Colour and texture can only "
                    + "be edited on your own objects");
            return null;
        }
        return root;
    }

    private com.lumiyaviewer.lumiya.slproto
            .textures.SLTextureEntry currentTE9182(
                    SLObjectInfo root) {
        try {
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimDrawParams params = root
                    .getRawDrawParams9182();
            return params != null
                    ? params.getTextures() : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private String mediaURL9182(SLObjectInfo root) {
        try {
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimDrawParams params = root
                    .getRawDrawParams9182();
            if (params != null
                    && params.getFaceMedia() != null) {
                for (com.lumiyaviewer.lumiya.slproto
                        .prims.FaceMedia fm
                        : params.getFaceMedia()) {
                    if (fm != null && fm.entry != null
                            && fm.entry.currentURL
                                    != null
                            && !fm.entry.currentURL
                                    .isEmpty()) {
                        return fm.entry.currentURL;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /* Rebuild the root prim's texture entry with
     * one aspect overridden (colour, or texture +
     * transform), every other face attribute
     * preserved from the raw TE. face -1 = all
     * faces (default + every per-face override),
     * otherwise just that face. Null on failure. */
    private byte[] buildTE9182(SLObjectInfo root,
            int face, Integer colourStored,
            java.util.UUID texture,
            Float repeatU, Float repeatV,
            Float offsetU, Float offsetV,
            Float rotation) {
        try {
            com.lumiyaviewer.lumiya.slproto.textures
                    .SLTextureEntry te =
                    currentTE9182(root);
            if (te == null) {
                return null;
            }
            com.lumiyaviewer.lumiya.slproto.textures
                    .SLTextureEntryFace def =
                    te.getDefaultTexture();
            long mask = te.getFaceMask();
            int size = 0;
            for (int i = 0; i < 45; i++) {
                if ((mask & (1L << i)) != 0) {
                    size = i + 1;
                }
            }
            if (face >= size) {
                size = face + 1;
            }
            com.lumiyaviewer.lumiya.slproto.textures
                    .SLTextureEntryFace[] faces =
                    new com.lumiyaviewer.lumiya
                            .slproto.textures
                            .SLTextureEntryFace[size];
            for (int i = 0; i < size; i++) {
                if ((mask & (1L << i)) == 0
                        && i != face) {
                    continue;
                }
                com.lumiyaviewer.lumiya.slproto
                        .textures
                        .MutableSLTextureEntryFace m =
                        copyFace9182(te.GetFace(i),
                                def);
                if (face < 0 || i == face) {
                    overrideFace9182(m, colourStored,
                            texture, repeatU, repeatV,
                            offsetU, offsetV,
                            rotation);
                }
                faces[i] = com.lumiyaviewer.lumiya
                        .slproto.textures
                        .SLTextureEntryFace.INSTANCE
                        .create(m);
            }
            com.lumiyaviewer.lumiya.slproto.textures
                    .MutableSLTextureEntryFace md =
                    copyFace9182(def, def);
            if (face < 0) {
                overrideFace9182(md, colourStored,
                        texture, repeatU, repeatV,
                        offsetU, offsetV, rotation);
            }
            com.lumiyaviewer.lumiya.slproto.textures
                    .SLTextureEntryFace newDef =
                    com.lumiyaviewer.lumiya.slproto
                            .textures
                            .SLTextureEntryFace.INSTANCE
                            .create(md);
            /* BUILD 9.187: explicit-form TE
             * (default + grouped per-face
             * entries + field 11 always), the
             * form the sim itself sent for the
             * scan-51 prim -- not the collapsed
             * 47-byte default-only entry the
             * sim never retained. Avatar
             * packByteArray is untouched. */
            return com.lumiyaviewer.lumiya.render
                    .Perf9187.packExplicitTE9187(
                            newDef, faces);
        } catch (Throwable t) {
            return null;
        }
    }

    private com.lumiyaviewer.lumiya.slproto
            .textures.MutableSLTextureEntryFace
            copyFace9182(
                    com.lumiyaviewer.lumiya.slproto
                            .textures
                            .SLTextureEntryFace src,
                    com.lumiyaviewer.lumiya.slproto
                            .textures
                            .SLTextureEntryFace def) {
        com.lumiyaviewer.lumiya.slproto.textures
                .MutableSLTextureEntryFace m =
                new com.lumiyaviewer.lumiya.slproto
                        .textures
                        .MutableSLTextureEntryFace(-1);
        m.setTextureID(src.getTextureID(def));
        m.setRGBA(src.getRGBA(def));
        m.setRepeatU(src.getRepeatU(def));
        m.setRepeatV(src.getRepeatV(def));
        m.setOffsetU(src.getOffsetU(def));
        m.setOffsetV(src.getOffsetV(def));
        m.setRotation(src.getRotation(def));
        m.setGlow(src.getGlow(def));
        m.setMaterial(src.getMaterial(def));
        m.setMedia(src.getMedia(def));
        java.util.UUID mid = src.getMaterialID(def);
        if (mid != null) {
            m.setMaterialID(mid);
        }
        return m;
    }

    private void overrideFace9182(
            com.lumiyaviewer.lumiya.slproto.textures
                    .MutableSLTextureEntryFace m,
            Integer colourStored,
            java.util.UUID texture,
            Float repeatU, Float repeatV,
            Float offsetU, Float offsetV,
            Float rotation) {
        if (colourStored != null) {
            m.setRGBA(colourStored.intValue());
        }
        if (texture != null) {
            m.setTextureID(texture);
        }
        if (repeatU != null) {
            m.setRepeatU(repeatU.floatValue());
        }
        if (repeatV != null) {
            m.setRepeatV(repeatV.floatValue());
        }
        if (offsetU != null) {
            m.setOffsetU(offsetU.floatValue());
        }
        if (offsetV != null) {
            m.setOffsetV(offsetV.floatValue());
        }
        if (rotation != null) {
            m.setRotation(rotation.floatValue());
        }
    }

    /* BUILD 9.183: colour/texture act on the
     * whole linkset (Firestorm selection
     * parity), not the root only -- on a
     * linkset whose visible prims are children,
     * root-only was invisible ("apply
     * nothing"). Each prim's entry is rebuilt
     * from its own texture entry, the linkset
     * is re-selected immediately before the
     * sends, and each prim predicts locally so
     * the change shows at once. Returns how
     * many prims were sent. */
    private int applyAppearance9183(
            SLObjectInfo root, int face,
            Integer colourStored,
            java.util.UUID texture,
            Float repeatU, Float repeatV,
            Float offsetU, Float offsetV,
            Float rotation) {
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (circuit == null || root == null) {
            return 0;
        }
        /* BUILD 9.185: every newer apply
         * cancels any pending re-send of an
         * older one. */
        com.lumiyaviewer.lumiya.render.Perf9185
                .teSeq9185.incrementAndGet();
        java.util.List<SLObjectInfo> prims =
                root.linksetPrims9183();
        java.util.List<Integer> ids =
                new java.util.ArrayList<>();
        for (SLObjectInfo prim : prims) {
            ids.add(Integer.valueOf(
                    prim.getLocalID()));
        }
        circuit.selectPrims9183(ids,
                root.getLocalID());
        int sent = 0;
        java.util.Map<SLObjectInfo, byte[]>
                sentBytes9185 =
                new java.util.LinkedHashMap<>();
        for (SLObjectInfo prim : prims) {
            byte[] teBytes = buildTE9182(prim,
                    face, colourStored, texture,
                    repeatU, repeatV, offsetU,
                    offsetV, rotation);
            if (teBytes == null) {
                continue;
            }
            if (circuit.applyObjectImage9182(
                    prim.getLocalID(),
                    mediaURL9182(prim), teBytes)) {
                prim.applyLocalTextureEntry9183(
                        teBytes);
                sentBytes9185.put(prim, teBytes);
                sent++;
            }
        }
        if (sent > 0) {
            this.lastTeBytes9185 = sentBytes9185;
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastTeKind9185 =
                    texture != null ? 2 : 1;
            byte[] first9185 = sentBytes9185
                    .values().iterator().next();
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastTeBytes9185 =
                    first9185.length;
            com.lumiyaviewer.lumiya.render.Perf9185
                    .lastTeHash9185 = java.util
                            .Arrays.hashCode(
                                    first9185);
            if (texture != null) {
                com.lumiyaviewer.lumiya.render
                        .Perf9185.teTexture9185++;
            } else if (colourStored != null) {
                com.lumiyaviewer.lumiya.render
                        .Perf9185.teColour9185++;
            }
        }
        if (colourStored != null) {
            com.lumiyaviewer.lumiya.render.Perf9183
                    .colourPrims9183 += sent;
        }
        if (texture != null) {
            com.lumiyaviewer.lumiya.render.Perf9183
                    .texturePrims9183 += sent;
        }
        return sent;
    }

    /* BUILD 9.184: final colour/texture Apply.
     * Sends now, then re-sends the same final
     * entry once after a short delay with a
     * fresh selection. 9.183 Apply could land
     * while its re-selection was still in
     * flight (or after a pick change dropped
     * it); the sim then silently drops the
     * ObjectImage and the local prediction
     * reverts on the next echo -- "changed,
     * reverted once finished". The re-send is
     * idempotent (same TE rebuilt from the
     * predicted entry) and counted. Live
     * preview and Cancel restore do not use
     * this path. */
    private int applyAppearanceFinal9184(
            final SLObjectInfo root,
            final int face,
            final Integer colourStored,
            final java.util.UUID texture,
            final Float repeatU,
            final Float repeatV,
            final Float offsetU,
            final Float offsetV,
            final Float rotation) {
        int sent = applyAppearance9183(root,
                face, colourStored, texture,
                repeatU, repeatV, offsetU,
                offsetV, rotation);
        /* BUILD 9.185: re-send the EXACT bytes
         * of this apply (9.184 rebuilt from the
         * then-current raw TE, so a colour
         * re-send could carry the pre-texture
         * entry and vanish the texture, and
         * vice versa). A newer apply or Cancel
         * cancels the pending re-send by token.
         * Two exact re-sends (1.5 s, 4.5 s)
         * cover selection-in-flight and a slow
         * stale echo; both are idempotent. */
        final java.util.Map<SLObjectInfo, byte[]>
                exact9185 = this.lastTeBytes9185;
        final long token9185 = com.lumiyaviewer
                .lumiya.render.Perf9185.teSeq9185
                .get();
        if (sent > 0 && exact9185 != null
                && this.mHandler != null) {
            Runnable resend9185 = new Runnable() {
                @Override
                public void run() {
                    if (!com.lumiyaviewer.lumiya
                            .render.Perf9185
                            .teTokenCurrent9185(
                                    token9185)) {
                        com.lumiyaviewer.lumiya
                                .render.Perf9185
                                .teResendCancelled9185++;
                        return;
                    }
                    SLAgentCircuit circuit =
                            agentCircuit.getData();
                    if (circuit == null) {
                        return;
                    }
                    java.util.List<Integer> ids =
                            new java.util
                                    .ArrayList<>();
                    for (SLObjectInfo prim
                            : exact9185.keySet()) {
                        ids.add(Integer.valueOf(
                                prim.getLocalID()));
                    }
                    circuit.selectPrims9183(ids,
                            root.getLocalID());
                    int again = 0;
                    for (java.util.Map.Entry<
                            SLObjectInfo, byte[]> e
                            : exact9185.entrySet()) {
                        if (circuit
                                .applyObjectImage9182(
                                        e.getKey()
                                                .getLocalID(),
                                        mediaURL9182(
                                                e.getKey()),
                                        e.getValue())) {
                            e.getKey()
                                    .applyLocalTextureEntry9183(
                                            e.getValue());
                            again++;
                        }
                    }
                    if (again > 0) {
                        com.lumiyaviewer.lumiya
                                .render.Perf9185
                                .teExactResends9185++;
                        if (colourStored != null) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9184
                                    .colourResend9184++;
                        }
                        if (texture != null) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9184
                                    .textureResend9184++;
                        }
                    }
                }
            };
            this.mHandler.postDelayed(resend9185,
                    com.lumiyaviewer.lumiya.render
                            .Perf9184
                            .APPLY_RESEND_DELAY_MS_9184);
            this.mHandler.postDelayed(resend9185,
                    com.lumiyaviewer.lumiya.render
                            .Perf9185
                            .TE_RESEND2_DELAY_MS9185);
            /* BUILD 9.186 echo check: after both
             * exact re-sends, compare the prim's
             * current raw TE with the sent entry.
             * Only an authoritative revert (echo
             * mismatch) fires one exact re-apply
             * with a fresh held selection; a match
             * is counted and left alone. */
            this.mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!com.lumiyaviewer.lumiya
                            .render.Perf9185
                            .teTokenCurrent9185(
                                    token9185)) {
                        return;
                    }
                    try {
                        java.util.Map.Entry<
                                SLObjectInfo, byte[]>
                                first = exact9185
                                .entrySet().iterator()
                                .next();
                        com.lumiyaviewer.lumiya
                                .slproto.textures
                                .SLTextureEntry sentTe =
                                com.lumiyaviewer
                                .lumiya.slproto
                                .textures
                                .SLTextureEntry
                                .create(java.nio
                                        .ByteBuffer
                                        .wrap(first
                                                .getValue()),
                                        first.getValue()
                                                .length);
                        com.lumiyaviewer.lumiya
                                .slproto.textures
                                .SLTextureEntry curTe =
                                currentTE9182(
                                        first.getKey());
                        if (sentTe == null
                                || curTe == null) {
                            return;
                        }
                        int f = face < 0 ? 0 : face;
                        com.lumiyaviewer.lumiya
                                .slproto.textures
                                .SLTextureEntryFace
                                sentFace = sentTe
                                .GetFace(f);
                        com.lumiyaviewer.lumiya
                                .slproto.textures
                                .SLTextureEntryFace
                                curFace = curTe
                                .GetFace(f);
                        boolean match =
                                com.lumiyaviewer
                                .lumiya.render
                                .Perf9186
                                .teEchoMatches9186(
                                        sentFace
                                        .getTextureID(
                                                sentTe
                                                .getDefaultTexture()),
                                        sentFace.getRGBA(
                                                sentTe
                                                .getDefaultTexture()),
                                        curFace
                                        .getTextureID(
                                                curTe
                                                .getDefaultTexture()),
                                        curFace.getRGBA(
                                                curTe
                                                .getDefaultTexture()));
                        if (match) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9186
                                    .echoMatch9186++;
                            return;
                        }
                        com.lumiyaviewer.lumiya.render
                                .Perf9186
                                .echoMismatch9186++;
                        SLAgentCircuit circuit =
                                agentCircuit.getData();
                        if (circuit == null) {
                            return;
                        }
                        java.util.List<Integer> ids =
                                new java.util
                                        .ArrayList<>();
                        for (SLObjectInfo prim
                                : exact9185.keySet()) {
                            ids.add(Integer.valueOf(
                                    prim.getLocalID()));
                        }
                        circuit.selectPrims9183(ids,
                                root.getLocalID());
                        int again = 0;
                        for (java.util.Map.Entry<
                                SLObjectInfo, byte[]> e
                                : exact9185
                                        .entrySet()) {
                            if (circuit
                                    .applyObjectImage9182(
                                            e.getKey()
                                                    .getLocalID(),
                                            mediaURL9182(
                                                    e.getKey()),
                                            e.getValue())) {
                                e.getKey()
                                        .applyLocalTextureEntry9183(
                                                e.getValue());
                                again++;
                            }
                        }
                        if (again > 0) {
                            com.lumiyaviewer.lumiya
                                    .render.Perf9186
                                    .echoRetry9186++;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, com.lumiyaviewer.lumiya.render
                    .Perf9186
                    .ECHO_CHECK_DELAY_MS9186);
            /* BUILD 9.187: authoritative
             * verify-and-repair probes. */
            scheduleAuthProbe9187(root, face,
                    exact9185, token9185,
                    com.lumiyaviewer.lumiya.render
                            .Perf9187
                            .AUTH_PROBE1_MS9187,
                    false);
            scheduleAuthProbe9187(root, face,
                    exact9185, token9185,
                    com.lumiyaviewer.lumiya.render
                            .Perf9187
                            .AUTH_PROBE2_MS9187,
                    true);
        }
        return sent;
    }

    /* BUILD 9.187 verify-and-repair: the
     * 9.186 echo check compared against the
     * local prediction and could never see
     * the revert (echoMatch=3, mismatch=0 in
     * scan 51 while the sim kept the old
     * entry). Re-selecting the linkset
     * elicits the sim's authoritative
     * compressed update (the PBR-recovery
     * selection probe proved that reply on
     * device); after the reply window the
     * authoritative entry is compared with
     * the sent one and a mismatch re-sends
     * the exact bytes once per check. */
    private void scheduleAuthProbe9187(
            final SLObjectInfo root,
            final int face,
            final java.util.Map<SLObjectInfo,
                    byte[]> exact9187,
            final long token9187,
            long delayMs9187,
            final boolean last9187) {
        if (this.mHandler == null) {
            return;
        }
        this.mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!com.lumiyaviewer.lumiya.render
                        .Perf9185.teTokenCurrent9185(
                                token9187)) {
                    return;
                }
                /* BUILD 9.187: never steal the
                 * pick from a newer edit session
                 * on a different prim. */
                if (com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158
                        && editTarget9158 != null
                        && editTarget9158 != root) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9187.ring9187(
                                    "authProbeSkip",
                                    root.getLocalID(),
                                    "editingOther");
                    return;
                }
                SLAgentCircuit circuit =
                        agentCircuit.getData();
                if (circuit == null) {
                    return;
                }
                final java.util.List<Integer> ids =
                        new java.util.ArrayList<>();
                for (SLObjectInfo prim
                        : exact9187.keySet()) {
                    ids.add(Integer.valueOf(
                            prim.getLocalID()));
                }
                com.lumiyaviewer.lumiya.render
                        .Perf9187.authProbes9187++;
                com.lumiyaviewer.lumiya.render
                        .Perf9187.ring9187("authProbe",
                                root.getLocalID(),
                                "last=" + last9187);
                circuit.selectPrims9183(ids,
                        root.getLocalID());
                mHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!com.lumiyaviewer.lumiya
                                .render.Perf9185
                                .teTokenCurrent9185(
                                        token9187)) {
                            return;
                        }
                        try {
                            /* BUILD 9.187: check
                             * EVERY prim in the
                             * linkset, not just the
                             * root -- a reverted
                             * child must also
                             * trigger repair. */
                            boolean match9187 = true;
                            boolean checked9187 =
                                    false;
                            String authSummary9187 =
                                    "";
                            String sentSummary9187 =
                                    "";
                            for (java.util.Map.Entry<
                                    SLObjectInfo,
                                    byte[]> first
                                    : exact9187
                                            .entrySet()) {
                            com.lumiyaviewer.lumiya
                                    .slproto.textures
                                    .SLTextureEntry
                                    sentTe =
                                    com.lumiyaviewer
                                    .lumiya.slproto
                                    .textures
                                    .SLTextureEntry
                                    .create(java.nio
                                            .ByteBuffer
                                            .wrap(first
                                                    .getValue()),
                                            first.getValue()
                                                    .length);
                            com.lumiyaviewer.lumiya
                                    .slproto.textures
                                    .SLTextureEntry
                                    curTe =
                                    currentTE9182(
                                            first.getKey());
                            if (sentTe != null
                                    && curTe != null) {
                                int f = face < 0
                                        ? 0 : face;
                                com.lumiyaviewer
                                        .lumiya.slproto
                                        .textures
                                        .SLTextureEntryFace
                                        sentFace = sentTe
                                        .GetFace(f);
                                com.lumiyaviewer
                                        .lumiya.slproto
                                        .textures
                                        .SLTextureEntryFace
                                        curFace = curTe
                                        .GetFace(f);
                                checked9187 = true;
                                boolean match =
                                        com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9186
                                        .teEchoMatches9186(
                                                sentFace
                                                .getTextureID(
                                                        sentTe
                                                        .getDefaultTexture()),
                                                sentFace
                                                .getRGBA(
                                                        sentTe
                                                        .getDefaultTexture()),
                                                curFace
                                                .getTextureID(
                                                        curTe
                                                        .getDefaultTexture()),
                                                curFace
                                                .getRGBA(
                                                        curTe
                                                        .getDefaultTexture()));
                                if (!match) {
                                    match9187 = false;
                                    authSummary9187 =
                                            com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .teSummary9187(
                                                    curTe);
                                    sentSummary9187 =
                                            com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .teSummary9187(
                                                    sentTe);
                                }
                                }
                            }
                            if (checked9187) {
                                if (match9187) {
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .authMatch9187++;
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .ring9187(
                                                    "authMatch",
                                                    root
                                                    .getLocalID(),
                                                    authSummary9187
                                                            .isEmpty()
                                                    ? "allMatch"
                                                    : authSummary9187);
                                } else {
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .authMismatch9187++;
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9187
                                            .ring9187(
                                                    "authMismatch",
                                                    root
                                                    .getLocalID(),
                                                    "auth="
                                                    + authSummary9187
                                                    + " sent="
                                                    + sentSummary9187);
                                    SLAgentCircuit c2 =
                                            agentCircuit
                                                    .getData();
                                    if (c2 != null) {
                                        c2.selectPrims9183(
                                                ids, root
                                                .getLocalID());
                                        int again = 0;
                                        for (java.util
                                                .Map.Entry<
                                                SLObjectInfo,
                                                byte[]> e
                                                : exact9187
                                                .entrySet()) {
                                            if (c2.applyObjectImage9182(
                                                    e.getKey()
                                                    .getLocalID(),
                                                    mediaURL9182(
                                                            e.getKey()),
                                                    e.getValue())) {
                                                e.getKey()
                                                .applyLocalTextureEntry9183(
                                                        e.getValue());
                                                again++;
                                            }
                                        }
                                        if (again > 0) {
                                            com.lumiyaviewer
                                                    .lumiya
                                                    .render
                                                    .Perf9187
                                                    .authRepairs9187++;
                                            com.lumiyaviewer
                                                    .lumiya
                                                    .render
                                                    .Perf9187
                                                    .ring9187(
                                                            "authRepair",
                                                            root
                                                            .getLocalID(),
                                                            "prims="
                                                            + again);
                                        }
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        if (last9187
                                && !com.lumiyaviewer
                                        .lumiya.render
                                        .ObjectEdit9158
                                        .active9158) {
                            SLAgentCircuit c3 =
                                    agentCircuit
                                            .getData();
                            if (c3 != null) {
                                c3.releaseSelectionHold9186(
                                        ids);
                            }
                        }
                    }
                }, com.lumiyaviewer.lumiya.render
                        .Perf9187
                        .AUTH_REPLY_WAIT_MS9187);
            }
        }, delayMs9187);
    }

    /* BUILD 9.183: original entry of every
     * prim in the linkset, for Cancel. */
    private java.util.Map<SLObjectInfo, byte[]>
            captureOriginalTEs9183(
                    SLObjectInfo root) {
        java.util.Map<SLObjectInfo, byte[]> out =
                new java.util.LinkedHashMap<>();
        for (SLObjectInfo prim
                : root.linksetPrims9183()) {
            byte[] te = buildTE9182(prim, -1,
                    null, null, null, null, null,
                    null, null);
            if (te != null) {
                out.put(prim, te);
            }
        }
        return out;
    }

    private void restoreAppearance9183(
            SLObjectInfo root,
            java.util.Map<SLObjectInfo, byte[]>
                    originals) {
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (circuit == null || root == null
                || originals == null) {
            return;
        }
        /* BUILD 9.185: Cancel is newer intent;
         * a pending final-apply re-send must
         * not resurrect the cancelled change. */
        com.lumiyaviewer.lumiya.render.Perf9185
                .teSeq9185.incrementAndGet();
        java.util.List<Integer> ids =
                new java.util.ArrayList<>();
        for (SLObjectInfo prim
                : originals.keySet()) {
            ids.add(Integer.valueOf(
                    prim.getLocalID()));
        }
        circuit.selectPrims9183(ids,
                root.getLocalID());
        for (java.util.Map.Entry<SLObjectInfo,
                byte[]> e : originals.entrySet()) {
            if (circuit.applyObjectImage9182(
                    e.getKey().getLocalID(),
                    mediaURL9182(e.getKey()),
                    e.getValue())) {
                e.getKey()
                        .applyLocalTextureEntry9183(
                                e.getValue());
            }
        }
    }

    private String faceLabel9182(int face) {
        return face < 0 ? "All faces"
                : "Face " + face;
    }

    /* BUILD 9.188: the panel side chips and the
     * dialogs share Perf9188.selectedSide9188;
     * every change refreshes the chip highlight
     * + "Side: All / Side: N" label. */
    private void setEditSide9188(int side) {
        int chosen = com.lumiyaviewer.lumiya.render
                .Perf9188.setSide9188(side);
        if (this.editPanel9158 != null) {
            this.editPanel9158.setSides9188(
                    com.lumiyaviewer.lumiya.render
                            .Perf9188.faceCount9188,
                    chosen);
        }
        beginCountingObjectDeselect();
    }

    /* Face cycle button shared by the colour,
     * texture and PBR dialogs. BUILD 9.188: it
     * starts on the panel's selected side,
     * cycles All -> 0..faceCount-1 -> All (the
     * prim's real face count, not a fixed 0..8),
     * and writes back to the panel indicator. */
    private android.widget.Button faceButton9182(
            final int[] face) {
        face[0] = com.lumiyaviewer.lumiya.render
                .Perf9188.selectedSide9188;
        final android.widget.Button b =
                new android.widget.Button(this);
        b.setText("Faces: " + faceLabel9182(face[0])
                + " (tap to change)");
        b.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        face[0] = com.lumiyaviewer
                                .lumiya.render
                                .Perf9188.nextSide9188(
                                        face[0],
                                        com.lumiyaviewer
                                                .lumiya
                                                .render
                                                .Perf9188
                                                .faceCount9188);
                        setEditSide9188(face[0]);
                        b.setText("Faces: "
                                + faceLabel9182(
                                        face[0])
                                + " (tap to change)");
                    }
                });
        return b;
    }

    /* BUILD 9.182 colour picker, Firestorm
     * llfloatercolorpicker parity adapted to
     * mobile: saturation/value area + hue slider,
     * RGB + alpha sliders, hex entry, recent
     * swatches, old/new preview. Live preview
     * sends throttled ObjectImage updates to the
     * prim; Cancel (or back) restores the exact
     * original texture entry; Apply confirms. */
    private void showColour9182() {
        final SLObjectInfo root =
                appearanceRoot9182();
        if (root == null) {
            return;
        }
        com.lumiyaviewer.lumiya.slproto.textures
                .SLTextureEntry te =
                currentTE9182(root);
        if (te == null) {
            toast9182("Object colour not known yet");
            return;
        }
        final java.util.Map<SLObjectInfo,
                byte[]> originalTEs =
                captureOriginalTEs9183(root);
        int stored = te.getDefaultTexture().getRgba();
        final int[] rgba = {
                com.lumiyaviewer.lumiya.render
                        .Perf9182.decodeChannel9182(
                                stored, 0),
                com.lumiyaviewer.lumiya.render
                        .Perf9182.decodeChannel9182(
                                stored, 8),
                com.lumiyaviewer.lumiya.render
                        .Perf9182.decodeChannel9182(
                                stored, 16),
                com.lumiyaviewer.lumiya.render
                        .Perf9182.decodeChannel9182(
                                stored, 24)};
        final float[] hsv = new float[3];
        Color.RGBToHSV(rgba[0], rgba[1], rgba[2],
                hsv);
        final int[] face = {-1};
        final boolean[] confirmed = {false};
        final boolean[] liveSent = {false};
        final long[] lastSend = {0L};
        final boolean[] syncing = {false};

        android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        int pad = (int) TypedValue.applyDimension(1,
                12.0f, getResources()
                        .getDisplayMetrics());
        body.setPadding(pad, pad, pad, pad);

        final View previewOld = new View(this);
        final View previewNew = new View(this);
        android.widget.LinearLayout previewRow =
                new android.widget.LinearLayout(this);
        previewRow.setOrientation(
                android.widget.LinearLayout
                        .HORIZONTAL);
        int prevH = (int) TypedValue.applyDimension(
                1, 36.0f, getResources()
                        .getDisplayMetrics());
        previewRow.addView(previewOld,
                new android.widget.LinearLayout
                        .LayoutParams(0, prevH, 1f));
        previewRow.addView(previewNew,
                new android.widget.LinearLayout
                        .LayoutParams(0, prevH, 1f));
        previewOld.setBackgroundColor(Color.argb(
                rgba[3], rgba[0], rgba[1], rgba[2]));
        body.addView(previewRow);
        body.addView(faceButton9182(face));

        /* Saturation (x) / value (y) area. */
        final View sv = new View(this) {
            @Override
            protected void onDraw(
                    android.graphics.Canvas canvas) {
                super.onDraw(canvas);
                int w = getWidth();
                int h = getHeight();
                android.graphics.Paint p =
                        new android.graphics.Paint();
                int steps = 24;
                for (int ix = 0; ix < steps; ix++) {
                    for (int iy = 0; iy < steps;
                            iy++) {
                        float[] c = {hsv[0],
                                (ix + 0.5f) / steps,
                                1f - (iy + 0.5f)
                                        / steps};
                        p.setColor(Color.HSVToColor(c));
                        canvas.drawRect(
                                w * ix / steps,
                                h * iy / steps,
                                w * (ix + 1) / steps
                                        + 1,
                                h * (iy + 1) / steps
                                        + 1, p);
                    }
                }
                p.setColor(Color.WHITE);
                p.setStyle(android.graphics.Paint
                        .Style.STROKE);
                p.setStrokeWidth(3f);
                canvas.drawCircle(hsv[1] * w,
                        (1f - hsv[2]) * h, 12f, p);
            }

            @Override
            public boolean onTouchEvent(
                    MotionEvent e) {
                if (e.getAction()
                        == MotionEvent.ACTION_DOWN
                        && getParent() != null) {
                    /* BUILD 9.183: the dialog
                     * ScrollView must not steal the
                     * drag. */
                    getParent()
                            .requestDisallowInterceptTouchEvent(
                                    true);
                }
                if (e.getAction()
                        == MotionEvent.ACTION_UP) {
                    refreshColour9182(root, face,
                            rgba, hsv, previewNew,
                            null, null, syncing,
                            liveSent, lastSend,
                            false, true);
                    return true;
                }
                if (e.getAction()
                        == MotionEvent.ACTION_DOWN
                        || e.getAction()
                                == MotionEvent
                                        .ACTION_MOVE) {
                    hsv[1] = Math.max(0f, Math.min(
                            1f, e.getX()
                                    / Math.max(1,
                                            getWidth())));
                    hsv[2] = Math.max(0f, Math.min(
                            1f, 1f - e.getY()
                                    / Math.max(1,
                                            getHeight())));
                    invalidate();
                    colourFromHsv9182(rgba, hsv);
                    refreshColour9182(root, face,
                            rgba, hsv, previewNew,
                            null, null, syncing,
                            liveSent, lastSend,
                            false, false);
                    return true;
                }
                return super.onTouchEvent(e);
            }
        };
        body.addView(sv, new android.widget
                .LinearLayout.LayoutParams(
                android.widget.LinearLayout
                        .LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(1,
                        180.0f, getResources()
                                .getDisplayMetrics())));

        final android.widget.SeekBar[] sliders =
                new android.widget.SeekBar[5];
        String[] labels = {"Hue", "Red", "Green",
                "Blue", "Alpha"};
        final android.widget.EditText hex =
                new android.widget.EditText(this);
        hex.setSingleLine(true);
        hex.setHint("Hex RRGGBB");
        for (int i = 0; i < 5; i++) {
            android.widget.LinearLayout row =
                    new android.widget.LinearLayout(
                            this);
            row.setOrientation(android.widget
                    .LinearLayout.HORIZONTAL);
            android.widget.TextView label =
                    new android.widget.TextView(
                            this);
            label.setText(labels[i]);
            label.setWidth((int) TypedValue
                    .applyDimension(1, 56.0f,
                            getResources()
                                    .getDisplayMetrics()));
            row.addView(label);
            final android.widget.SeekBar bar =
                    new android.widget.SeekBar(this);
            bar.setMax(i == 0 ? 360 : 255);
            sliders[i] = bar;
            row.addView(bar, new android.widget
                    .LinearLayout.LayoutParams(0,
                    android.widget.LinearLayout
                            .LayoutParams
                            .WRAP_CONTENT, 1f));
            body.addView(row);
            final int idx = i;
            /* BUILD 9.183: keep the dialog
             * ScrollView from stealing slider
             * drags (hue included). */
            bar.setOnTouchListener(
                    new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(
                                View v,
                                MotionEvent e) {
                            if (e.getAction()
                                    == MotionEvent
                                            .ACTION_DOWN
                                    && v.getParent()
                                            != null) {
                                v.getParent()
                                        .requestDisallowInterceptTouchEvent(
                                                true);
                            }
                            return false;
                        }
                    });
            bar.setOnSeekBarChangeListener(
                    new android.widget.SeekBar
                            .OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(
                                android.widget.SeekBar s,
                                int progress,
                                boolean fromUser) {
                            if (!fromUser
                                    || syncing[0]) {
                                return;
                            }
                            if (idx == 0) {
                                /* BUILD 9.183 hue
                                 * fix: from a
                                 * white/grey/black
                                 * tint, hue alone
                                 * changes no RGB;
                                 * raise saturation/
                                 * value so the hue
                                 * shows in preview
                                 * and on the prim. */
                                com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9183
                                        .applyHue9183(
                                                hsv,
                                                progress);
                                colourFromHsv9182(
                                        rgba, hsv);
                                sv.invalidate();
                            } else {
                                rgba[idx - 1] =
                                        progress;
                                Color.RGBToHSV(
                                        rgba[0],
                                        rgba[1],
                                        rgba[2], hsv);
                                sv.invalidate();
                            }
                            refreshColour9182(root,
                                    face, rgba, hsv,
                                    previewNew,
                                    sliders, hex,
                                    syncing, liveSent,
                                    lastSend, false,
                                    false);
                        }

                        @Override
                        public void
                                onStartTrackingTouch(
                                        android.widget
                                                .SeekBar s) {
                        }

                        @Override
                        public void
                                onStopTrackingTouch(
                                        android.widget
                                                .SeekBar s) {
                            /* BUILD 9.183: send
                             * the final value even
                             * inside the live
                             * throttle window. */
                            refreshColour9182(root,
                                    face, rgba, hsv,
                                    previewNew,
                                    sliders, hex,
                                    syncing, liveSent,
                                    lastSend, false,
                                    true);
                        }
                    });
        }
        android.widget.LinearLayout hexRow =
                new android.widget.LinearLayout(this);
        hexRow.setOrientation(
                android.widget.LinearLayout
                        .HORIZONTAL);
        hexRow.addView(hex, new android.widget
                .LinearLayout.LayoutParams(0,
                android.widget.LinearLayout
                        .LayoutParams.WRAP_CONTENT,
                1f));
        android.widget.Button hexApply =
                new android.widget.Button(this);
        hexApply.setText("Set hex");
        hexApply.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String t = hex.getText()
                                .toString().trim()
                                .replace("#", "");
                        try {
                            int val = Integer.parseInt(
                                    t, 16);
                            if (t.length() == 6) {
                                rgba[0] = (val >> 16)
                                        & 255;
                                rgba[1] = (val >> 8)
                                        & 255;
                                rgba[2] = val & 255;
                            } else if (t.length()
                                    == 8) {
                                rgba[3] = (val >> 24)
                                        & 255;
                                rgba[0] = (val >> 16)
                                        & 255;
                                rgba[1] = (val >> 8)
                                        & 255;
                                rgba[2] = val & 255;
                            } else {
                                throw new
                                        NumberFormatException();
                            }
                            Color.RGBToHSV(rgba[0],
                                    rgba[1], rgba[2],
                                    hsv);
                            sv.invalidate();
                            refreshColour9182(root,
                                    face, rgba, hsv,
                                    previewNew,
                                    sliders, hex,
                                    syncing, liveSent,
                                    lastSend, false,
                                    false);
                        } catch (Exception e) {
                            toast9182("Hex must be "
                                    + "RRGGBB");
                        }
                    }
                });
        hexRow.addView(hexApply);
        body.addView(hexRow);

        /* Recent swatches. */
        android.widget.LinearLayout swatches =
                new android.widget.LinearLayout(this);
        swatches.setOrientation(
                android.widget.LinearLayout
                        .HORIZONTAL);
        for (final int recent
                : recentColours9182()) {
            View sw = new View(this);
            sw.setBackgroundColor(recent);
            int sz = (int) TypedValue
                    .applyDimension(1, 36.0f,
                            getResources()
                                    .getDisplayMetrics());
            android.widget.LinearLayout.LayoutParams
                    swLp = new android.widget
                    .LinearLayout.LayoutParams(
                            sz, sz);
            swLp.rightMargin = 6;
            sw.setLayoutParams(swLp);
            sw.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            rgba[0] = Color.red(
                                    recent);
                            rgba[1] = Color.green(
                                    recent);
                            rgba[2] = Color.blue(
                                    recent);
                            rgba[3] = Color.alpha(
                                    recent);
                            Color.RGBToHSV(rgba[0],
                                    rgba[1], rgba[2],
                                    hsv);
                            sv.invalidate();
                            refreshColour9182(root,
                                    face, rgba, hsv,
                                    previewNew,
                                    sliders, hex,
                                    syncing, liveSent,
                                    lastSend, false,
                                    false);
                        }
                    });
            swatches.addView(sw);
        }
        body.addView(swatches);

        android.widget.ScrollView scroll =
                new android.widget.ScrollView(this);
        scroll.addView(body);
        refreshColour9182(root, face, rgba, hsv,
                previewNew, sliders, hex, syncing,
                liveSent, lastSend, true, false);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Colour")
                .setView(scroll)
                .setPositiveButton("Apply",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                confirmed[0] = true;
                                int sent9183 =
                                        applyAppearanceFinal9184(
                                                root,
                                                face[0],
                                                Integer.valueOf(
                                                com.lumiyaviewer
                                                .lumiya.render
                                                .Perf9182
                                                .encodeColour9182(
                                                rgba[0],
                                                rgba[1],
                                                rgba[2],
                                                rgba[3])),
                                                null, null,
                                                null, null,
                                                null, null);
                                if (sent9183 > 0) {
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9182
                                            .colourApply9182++;
                                    saveRecentColour9182(
                                            Color.argb(
                                                    rgba[3],
                                                    rgba[0],
                                                    rgba[1],
                                                    rgba[2]));
                                    toast9182("Colour "
                                            + "applied to "
                                            + faceLabel9182(
                                                    face[0])
                                                    .toLowerCase()
                                            + " ("
                                            + sent9183
                                            + (sent9183 == 1
                                                    ? " prim)"
                                                    : " prims)"));
                                } else {
                                    toast9182("Could "
                                            + "not apply "
                                            + "colour");
                                }
                            }
                        })
.setNegativeButton("Cancel",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                dialog.cancel();
                            }
                        })
                .setOnCancelListener(
                        new android.content
                                .DialogInterface
                                .OnCancelListener() {
                            @Override
                            public void onCancel(
                                    android.content
                                            .DialogInterface
                                            dialog) {
                                if (!confirmed[0]
                                        && liveSent[0]) {
                                    restoreAppearance9183(
                                            root,
                                            originalTEs);
                                    toast9182("Colour "
                                            + "restored");
                                }
                            }
                        })
                .create().show();
    }

    private void colourFromHsv9182(int[] rgba,
            float[] hsv) {
        int c = Color.HSVToColor(hsv);
        rgba[0] = Color.red(c);
        rgba[1] = Color.green(c);
        rgba[2] = Color.blue(c);
    }

    /* Sync preview/sliders/hex and live-preview
     * the linkset (throttled, never on first
     * open; force sends the final drag value).
     * BUILD 9.183: hsv is the source of truth
     * for the hue slider -- re-deriving hue
     * from RGB snapped it to 0 at zero
     * saturation while dragging. */
    private void refreshColour9182(
            SLObjectInfo root, int[] face,
            int[] rgba, float[] hsv,
            View previewNew,
            android.widget.SeekBar[] sliders,
            android.widget.EditText hex,
            boolean[] syncing, boolean[] liveSent,
            long[] lastSend, boolean initial,
            boolean force) {
        previewNew.setBackgroundColor(Color.argb(
                rgba[3], rgba[0], rgba[1], rgba[2]));
        if (sliders != null) {
            syncing[0] = true;
            sliders[0].setProgress(
                    Math.round(hsv[0]));
            sliders[1].setProgress(rgba[0]);
            sliders[2].setProgress(rgba[1]);
            sliders[3].setProgress(rgba[2]);
            sliders[4].setProgress(rgba[3]);
            syncing[0] = false;
        }
        if (hex != null) {
            hex.setText(String.format("%02X%02X%02X",
                    rgba[0], rgba[1], rgba[2]));
        }
        if (initial) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (!force && now - lastSend[0] < 500L) {
            return;
        }
        lastSend[0] = now;
        int sent = applyAppearance9183(root,
                face[0],
                Integer.valueOf(com.lumiyaviewer
                        .lumiya.render.Perf9182
                        .encodeColour9182(rgba[0],
                                rgba[1], rgba[2],
                                rgba[3])),
                null, null, null, null, null, null);
        if (sent > 0) {
            liveSent[0] = true;
        }
    }

    private java.util.List<Integer>
            recentColours9182() {
        java.util.List<Integer> out =
                new java.util.ArrayList<>();
        try {
            String saved = getSharedPreferences(
                    "lumiya9182", MODE_PRIVATE)
                    .getString("colourRecent9182",
                            "");
            for (String part : saved.split(",")) {
                if (!part.trim().isEmpty()) {
                    out.add(Integer.parseInt(
                            part.trim()));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private void saveRecentColour9182(int colour) {
        try {
            java.util.List<Integer> list =
                    recentColours9182();
            list.remove(Integer.valueOf(colour));
            list.add(0, colour);
            while (list.size() > 8) {
                list.remove(list.size() - 1);
            }
            StringBuilder sb = new StringBuilder();
            for (int c : list) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(c);
            }
            getSharedPreferences("lumiya9182",
                    MODE_PRIVATE).edit()
                    .putString("colourRecent9182",
                            sb.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    /* BUILD 9.182 texture edit: pick from cached
     * inventory (textures + PBR material assets),
     * then choose Normal (legacy diffuse TE) or
     * PBR (glTF material via ModifyMaterialParams,
     * Firestorm llgltfmateriallist parity). A
     * mismatched choice fails open with the
     * correct path offered; the existing texture
     * is never touched by a refused pick. */
    private void showTexture9182() {
        final SLObjectInfo root =
                appearanceRoot9182();
        if (root == null) {
            return;
        }
        if (this.userManager == null) {
            toast9182("Inventory not ready yet");
            return;
        }
        android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        final android.widget.EditText search =
                new android.widget.EditText(this);
        search.setHint("Search textures and "
                + "PBR materials");
        search.setSingleLine(true);
        body.addView(search);
        final android.widget.ListView list =
                new android.widget.ListView(this);
        body.addView(list, new android.widget
                .LinearLayout.LayoutParams(
                android.widget.LinearLayout
                        .LayoutParams.MATCH_PARENT,
                (int) TypedValue.applyDimension(1,
                        320.0f, getResources()
                                .getDisplayMetrics())));
        final java.util.List<com.lumiyaviewer.lumiya
                .slproto.inventory.SLInventoryEntry>
                results = new java.util.ArrayList<>();
        final ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout
                                .simple_list_item_1,
                        new java.util.ArrayList<String>());
        list.setAdapter(adapter);
        final android.app.AlertDialog dialog =
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Texture")
                        .setView(body)
                        .setNegativeButton("Cancel", null)
                        .create();
        final Runnable[] query = new Runnable[1];
        query[0] = new Runnable() {
            @Override
            public void run() {
                final String text = search.getText()
                        .toString().trim();
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final java.util.List<com
                                .lumiyaviewer.lumiya
                                .slproto.inventory
                                .SLInventoryEntry> found =
                                queryTextureCandidates9182(
                                        text);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!dialog
                                        .isShowing()) {
                                    return;
                                }
                                results.clear();
                                results.addAll(found);
                                adapter.clear();
                                for (com.lumiyaviewer
                                        .lumiya.slproto
                                        .inventory
                                        .SLInventoryEntry e
                                        : found) {
                                    adapter.add(
                                            (e.name != null
                                                    ? e.name
                                                    : "")
                                            + (com.lumiyaviewer
                                                    .lumiya
                                                    .render
                                                    .Perf9182
                                                    .isPbrMaterial9182(
                                                            e.assetType)
                                                    ? " (PBR material)"
                                                    : " (texture)"));
                                }
                                adapter
                                        .notifyDataSetChanged();
                            }
                        });
                    }
                }).start();
            }
        };
        search.addTextChangedListener(
                new android.text.TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                        query[0].run();
                    }
                });
        list.setOnItemClickListener(
                new android.widget.AdapterView
                        .OnItemClickListener() {
                    @Override
                    public void onItemClick(
                            android.widget.AdapterView<?>
                                    parent, View view,
                            int position, long id) {
                        if (position < 0
                                || position >= results
                                        .size()) {
                            return;
                        }
                        dialog.dismiss();
                        chooseTextureKind9182(root,
                                results.get(position));
                    }
                });
        dialog.show();
        query[0].run();
    }

    private java.util.List<com.lumiyaviewer.lumiya
            .slproto.inventory.SLInventoryEntry>
            queryTextureCandidates9182(String text) {
        java.util.List<com.lumiyaviewer.lumiya
                .slproto.inventory.SLInventoryEntry>
                out = new java.util.ArrayList<>();
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    this.userManager
                            .getInventoryManager()
                            .getDatabase();
            if (db == null || db.getDb() == null) {
                return out;
            }
            String like = "%" + text.replace("\\",
                    "\\\\").replace("%", "\\%")
                    .replace("_", "\\_") + "%";
            android.database.Cursor cursor = com
                    .lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry.query(
                            db.getDb(),
                            "NOT isFolder AND name LIKE ?"
                                    + " ESCAPE '\\'",
                            new String[]{like},
                            "name COLLATE NOCASE LIMIT 100");
            try {
                while (cursor.moveToNext()) {
                    com.lumiyaviewer.lumiya.slproto
                            .inventory.SLInventoryEntry e =
                            new com.lumiyaviewer.lumiya
                                    .slproto.inventory
                                    .SLInventoryEntry(cursor);
                    if (com.lumiyaviewer.lumiya.render
                            .Perf9182
                            .texturePickEligible9182(
                                    e.isFolder,
                                    e.assetType)) {
                        out.add(e);
                    }
                }
            } finally {
                cursor.close();
            }
        } catch (Exception e) {
            /* Picker shows empty; never crash edit. */
        }
        return out;
    }

    private void chooseTextureKind9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        if (root == null || entry == null
                || this.editTarget9158 != root) {
            return;
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(entry.name != null
                        ? entry.name : "Texture")
                .setMessage("Apply as a normal "
                        + "texture (legacy diffuse) or "
                        + "as a PBR material?")
                .setPositiveButton("Normal texture",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                if (com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9182
                                        .isPbrMaterial9182(
                                                entry.assetType)) {
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9182
                                            .pbrReject9182++;
                                    mismatch9182(root,
                                            entry, true);
                                } else {
                                    showTextureTransform9182(
                                            root, entry);
                                }
                            }
                        })
                .setNeutralButton("PBR material",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                if (!com.lumiyaviewer
                                        .lumiya.render
                                        .Perf9182
                                        .isPbrMaterial9182(
                                                entry.assetType)) {
                                    com.lumiyaviewer
                                            .lumiya.render
                                            .Perf9182
                                            .pbrReject9182++;
                                    mismatch9182(root,
                                            entry, false);
                                } else {
                                    showPbrApply9182(
                                            root, entry);
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    /* Fail-open mismatch: nothing applied, the
     * correct path offered instead. */
    private void mismatch9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry,
            final boolean isMaterial) {
        new android.app.AlertDialog.Builder(this)
                .setMessage(isMaterial
                        ? "That item is a PBR material "
                                + "asset, so it cannot "
                                + "be applied as a "
                                + "normal texture. "
                                + "Nothing was changed."
                        : "That item is a normal "
                                + "texture, not a PBR "
                                + "material asset. "
                                + "Nothing was changed.")
                .setPositiveButton(isMaterial
                                ? "Apply as PBR"
                                : "Apply as normal",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                if (isMaterial) {
                                    showPbrApply9182(
                                            root, entry);
                                } else {
                                    showTextureTransform9182(
                                            root, entry);
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    private void showTextureTransform9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        com.lumiyaviewer.lumiya.slproto.textures
                .SLTextureEntry te =
                currentTE9182(root);
        com.lumiyaviewer.lumiya.slproto.textures
                .SLTextureEntryFace def = te != null
                ? te.getDefaultTexture() : null;
        final int[] face = {-1};
        android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        int pad = (int) TypedValue.applyDimension(1,
                12.0f, getResources()
                        .getDisplayMetrics());
        body.setPadding(pad, pad, pad, pad);
        body.addView(faceButton9182(face));
        String[] labels = {"Repeat U", "Repeat V",
                "Offset U", "Offset V",
                "Rotation (degrees)"};
        float[] values = {
                def != null ? def.getRepeatU() : 1f,
                def != null ? def.getRepeatV() : 1f,
                def != null ? def.getOffsetU() : 0f,
                def != null ? def.getOffsetV() : 0f,
                def != null ? (float) Math.toDegrees(
                        def.getRotation()) : 0f};
        final android.widget.EditText[] fields =
                new android.widget.EditText[5];
        for (int i = 0; i < 5; i++) {
            android.widget.LinearLayout row =
                    new android.widget.LinearLayout(
                            this);
            row.setOrientation(android.widget
                    .LinearLayout.HORIZONTAL);
            android.widget.TextView label =
                    new android.widget.TextView(
                            this);
            label.setText(labels[i]);
            label.setWidth((int) TypedValue
                    .applyDimension(1, 150.0f,
                            getResources()
                                    .getDisplayMetrics()));
            row.addView(label);
            android.widget.EditText field =
                    new android.widget.EditText(this);
            field.setSingleLine(true);
            field.setText(String.valueOf(values[i]));
            fields[i] = field;
            row.addView(field, new android.widget
                    .LinearLayout.LayoutParams(0,
                    android.widget.LinearLayout
                            .LayoutParams
                            .WRAP_CONTENT, 1f));
            body.addView(row);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("Normal texture")
                .setView(body)
                .setPositiveButton("Apply",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                try {
                                    if (entry.assetUUID
                                            == null
                                            || entry.assetUUID
                                                    .equals(com
                                                            .lumiyaviewer
                                                            .lumiya
                                                            .utils
                                                            .UUIDPool
                                                            .ZeroUUID)) {
                                        com.lumiyaviewer
                                                .lumiya.render
                                                .Perf9185
                                                .teAssetMissing9185++;
                                        toast9182("That "
                                                + "texture has "
                                                + "no asset id "
                                                + "yet; try "
                                                + "again after "
                                                + "inventory "
                                                + "loads");
                                        return;
                                    }
                                    float repU = clamp9182(
                                            parse9182(fields[0]),
                                            -100f, 100f);
                                    float repV = clamp9182(
                                            parse9182(fields[1]),
                                            -100f, 100f);
                                    float offU = clamp9182(
                                            parse9182(fields[2]),
                                            -1f, 1f);
                                    float offV = clamp9182(
                                            parse9182(fields[3]),
                                            -1f, 1f);
                                    float rot = (float)
                                            Math.toRadians(
                                                    parse9182(
                                                            fields[4]));
                                    int sent9183 =
                                            applyAppearanceFinal9184(
                                                    root,
                                                    face[0],
                                                    null,
                                                    entry.assetUUID,
                                                    repU, repV,
                                                    offU, offV,
                                                    rot);
                                    if (sent9183 > 0) {
                                        com.lumiyaviewer
                                                .lumiya.render
                                                .Perf9182
                                                .textureApply9182++;
                                        toast9182("Texture "
                                                + "applied to "
                                                + faceLabel9182(
                                                        face[0])
                                                        .toLowerCase()
                                                + " ("
                                                + sent9183
                                                + (sent9183 == 1
                                                        ? " prim)"
                                                        : " prims)"));
                                    } else {
                                        toast9182("Could "
                                                + "not apply "
                                                + "texture");
                                    }
                                } catch (Exception e) {
                                    toast9182("Check the "
                                            + "numbers and "
                                            + "try again");
                                }
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    private float parse9182(
            android.widget.EditText field) {
        return Float.parseFloat(field.getText()
                .toString().trim());
    }

    private float clamp9182(float v, float lo,
            float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private void showPbrApply9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry) {
        final int[] face = {-1};
        android.widget.LinearLayout body =
                new android.widget.LinearLayout(this);
        body.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        int pad = (int) TypedValue.applyDimension(1,
                12.0f, getResources()
                        .getDisplayMetrics());
        body.setPadding(pad, pad, pad, pad);
        android.widget.TextView note =
                new android.widget.TextView(this);
        note.setText("Applies the PBR material "
                + "asset to the chosen faces. It "
                + "shows when Materials rendering is "
                + "on for the session.");
        body.addView(note);
        body.addView(faceButton9182(face));
        new android.app.AlertDialog.Builder(this)
                .setTitle("PBR material")
                .setView(body)
                .setPositiveButton("Apply",
                        new android.content
                                .DialogInterface
                                .OnClickListener() {
                            @Override
                            public void onClick(
                                    android.content
                                            .DialogInterface
                                            dialog,
                                    int which) {
                                applyPbr9182(root, entry,
                                        face[0]);
                            }
                        })
                .setNegativeButton("Cancel", null)
                .create().show();
    }

    private void applyPbr9182(
            final SLObjectInfo root,
            final com.lumiyaviewer.lumiya.slproto
                    .inventory.SLInventoryEntry entry,
            final int face) {
        final SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (circuit == null || circuit.getModules()
                == null || circuit.getModules()
                        .getInventory() == null
                || root.getId() == null
                || entry.assetUUID == null) {
            toast9182("Could not apply PBR material");
            return;
        }
        toast9182("Applying PBR material…");
        /* BUILD 9.183: whole linkset, like
         * colour/texture (root-only was
         * invisible on child-prim linksets), and
         * select it first. */
        final java.util.List<SLObjectInfo> prims =
                root.linksetPrims9183();
        java.util.List<Integer> ids =
                new java.util.ArrayList<>();
        for (SLObjectInfo prim : prims) {
            ids.add(Integer.valueOf(
                    prim.getLocalID()));
        }
        circuit.selectPrims9183(ids,
                root.getLocalID());
        new Thread(new Runnable() {
            @Override
            public void run() {
                int total = 0;
                for (SLObjectInfo prim : prims) {
                    if (prim.getId() == null) {
                        continue;
                    }
                    total += circuit.getModules()
                            .getInventory()
                            .applyPbrMaterial9182(
                                    prim.getId(),
                                    face,
                                    entry.assetUUID);
                }
                if (total > 0) {
                    com.lumiyaviewer.lumiya.render
                            .Perf9183.pbrPrims9183 +=
                            prims.size();
                }
                final int ok = total;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        toast9182(ok > 0
                                ? "PBR material "
                                        + "applied to "
                                        + faceLabel9182(
                                                face)
                                                .toLowerCase()
                                : "PBR material was "
                                        + "not applied");
                    }
                });
            }
        }).start();
    }

    /* BUILD 9.188: the edit root's face count
     * for the side chips. The volume's own face
     * count is the authority for prim shapes (a
     * box is 6 even when its sim texture entry
     * is explicit faces 0-4 + default face 5);
     * mesh/sculpt fall back to the texture
     * entry mask and per-face records. */
    private int faceCount9188(SLObjectInfo root) {
        int volumeFaces = 0;
        long mask = 0L;
        int records = 0;
        try {
            com.lumiyaviewer.lumiya.slproto.prims
                    .PrimDrawParams params = root
                    .getRawDrawParams9182();
            if (params != null) {
                if (params.getTextures() != null) {
                    mask = params.getTextures()
                            .getFaceMask();
                }
                if (params.getFaceMaterials()
                        != null) {
                    records = Math.max(records,
                            params.getFaceMaterials()
                                    .length);
                }
                if (params.getFaceMedia() != null) {
                    records = Math.max(records,
                            params.getFaceMedia()
                                    .length);
                }
                com.lumiyaviewer.lumiya.slproto
                        .prims.PrimVolumeParams vp =
                        params.getVolumeParams();
                if (vp != null && !vp.isSculpt()
                        && !vp.isMesh()) {
                    com.lumiyaviewer.lumiya.slproto
                            .prims.PrimVolume vol =
                            com.lumiyaviewer.lumiya
                                    .slproto.prims
                                    .PrimVolume.INSTANCE
                                    .create(vp, 1.0f,
                                            false, false,
                                            null);
                    if (vol != null
                            && vol.VolumeFaces
                                    != null) {
                        volumeFaces =
                                vol.VolumeFaces.size();
                    }
                }
            }
        } catch (Throwable ignored9188) {
        }
        return com.lumiyaviewer.lumiya.render
                .Perf9188.faceCount9188(volumeFaces,
                        mask, records);
    }

    /* BUILD 9.188 Size, 9.189 compact draggable
     * panel (Firestorm Object tab size fields,
     * adapted): X/Y/Z numeric fields in metres
     * with - / + steppers. Tap steps by the panel
     * increment, hold repeats at twice it; every
     * step is local prediction, network sends
     * coalesce like move (at most twice a second
     * while held, one reliable flush on
     * release/Done). Done also applies typed
     * values; Cancel restores the size the panel
     * opened with. The send carries
     * UPD_LINKED_SETS, so the whole linkset
     * stretches, not just the root prim.
     * 9.189 layout/drag only: the 9.188 modal
     * dialog (nearly full-width, ~40% of screen
     * height, hiding object + side selector) is
     * now a floating card like the edit panel,
     * draggable by its title, clamped on screen. */
    private void showSize9188() {
        final SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        if (this.sizePanel9189 == null) {
            WorldViewBinding b = this.binding;
            if (b == null) {
                return;
            }
            ObjectSizePanel9189 panel =
                    new ObjectSizePanel9189(this,
                            new ObjectSizePanel9189
                                    .Listener() {
                        @Override
                        public void onSizeStep9189(
                                int axis, int dir,
                                boolean hold) {
                            stepSize9189(axis, dir,
                                    hold);
                        }

                        @Override
                        public void
                                onSizeStepEnd9189() {
                            flushSize9188();
                        }

                        @Override
                        public void onSizeDone9189(
                                String x, String y,
                                String z) {
                            applySize9188(
                                    parseSize9188(x,
                                            editScale9188
                                                    .getX()),
                                    parseSize9188(y,
                                            editScale9188
                                                    .getY()),
                                    parseSize9188(z,
                                            editScale9188
                                                    .getZ()),
                                    false);
                            flushSize9188();
                            hideSize9189();
                            beginCountingObjectDeselect();
                        }

                        @Override
                        public void
                                onSizeCancel9189() {
                            applySize9188(
                                    sizeOpened9189[0],
                                    sizeOpened9189[1],
                                    sizeOpened9189[2],
                                    false);
                            flushSize9188();
                            hideSize9189();
                            beginCountingObjectDeselect();
                        }
                    });
            android.widget.FrameLayout.LayoutParams lp =
                    new android.widget.FrameLayout
                            .LayoutParams(
                            android.widget.FrameLayout
                                    .LayoutParams
                                    .WRAP_CONTENT,
                            android.widget.FrameLayout
                                    .LayoutParams
                                    .WRAP_CONTENT);
            lp.gravity = android.view.Gravity.BOTTOM
                    | android.view.Gravity
                            .CENTER_HORIZONTAL;
            /* Sit above the edit panel (96 dp
             * bottom margin + ~246 dp tall) so both
             * stay visible; drag anywhere. */
            lp.bottomMargin = (int) TypedValue
                    .applyDimension(1, 352.0f,
                            getResources()
                                    .getDisplayMetrics());
            panel.getRoot().setLayoutParams(lp);
            b.worldOverlaysContainer.addView(
                    panel.getRoot());
            this.sizePanel9189 = panel;
        }
        this.sizeOpened9189[0] =
                this.editScale9188.getX();
        this.sizeOpened9189[1] =
                this.editScale9188.getY();
        this.sizeOpened9189[2] =
                this.editScale9188.getZ();
        this.sizePanel9189.show9189(
                root.linksetPrims9183().size(),
                sizeText9188(this.sizeOpened9189[0]),
                sizeText9188(this.sizeOpened9189[1]),
                sizeText9188(this.sizeOpened9189[2]));
        beginCountingObjectDeselect();
    }

    private void hideSize9189() {
        if (this.sizePanel9189 != null) {
            this.sizePanel9189.hide9189();
        }
    }

    /* One stepper step (tap or hold repeat):
     * panel increment, hold at twice it; fields
     * follow the predicted size. */
    private void stepSize9189(int axis, int dir,
            boolean hold) {
        float increment = com.lumiyaviewer.lumiya
                .render.ObjectEdit9158
                .stepAmount9158(com.lumiyaviewer
                        .lumiya.render
                        .ObjectEdit9158.MODE_POS9158,
                        false);
        float[] cur = {this.editScale9188.getX(),
                this.editScale9188.getY(),
                this.editScale9188.getZ()};
        cur[axis] = com.lumiyaviewer.lumiya.render
                .Perf9188.sizeStep9188(cur[axis],
                        dir, hold, increment);
        applySize9188(cur[0], cur[1], cur[2], hold);
        if (this.sizePanel9189 != null) {
            this.sizePanel9189.setValues9189(
                    sizeText9188(cur[0]),
                    sizeText9188(cur[1]),
                    sizeText9188(cur[2]));
        }
    }

    private String sizeText9188(float v) {
        return String.format(
                java.util.Locale.US, "%.3f",
                Float.valueOf(com.lumiyaviewer
                        .lumiya.render.Perf9188
                        .clampSize9188(v)));
    }

    private float parseSize9188(String text,
            float fallback) {
        try {
            return com.lumiyaviewer.lumiya.render
                    .Perf9188.clampSize9188(
                            Float.parseFloat(
                                    text.trim()));
        } catch (Throwable t) {
            return fallback;
        }
    }

    /* Apply a predicted size: root scale plus,
     * for a linkset, each child prim's offset
     * and scale scaled by the same per-axis
     * ratio (the wire send stretches the whole
     * linkset sim-side; this keeps the local
     * prediction in step until the echo).
     * Network: coalesced like move -- hold steps
     * send at most twice a second, the rest
     * fold into the release/Done flush. */
    private void applySize9188(float sx, float sy,
            float sz, boolean hold) {
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        float nx = com.lumiyaviewer.lumiya.render
                .Perf9188.clampSize9188(sx);
        float ny = com.lumiyaviewer.lumiya.render
                .Perf9188.clampSize9188(sy);
        float nz = com.lumiyaviewer.lumiya.render
                .Perf9188.clampSize9188(sz);
        float ox = this.editScale9188.getX();
        float oy = this.editScale9188.getY();
        float oz = this.editScale9188.getZ();
        if (Math.abs(nx - ox) < 1.0e-6f
                && Math.abs(ny - oy) < 1.0e-6f
                && Math.abs(nz - oz) < 1.0e-6f) {
            return;
        }
        float rx = ox > 0.0f ? nx / ox : 1.0f;
        float ry = oy > 0.0f ? ny / oy : 1.0f;
        float rz = oz > 0.0f ? nz / oz : 1.0f;
        this.editScale9188.setX(nx);
        this.editScale9188.setY(ny);
        this.editScale9188.setZ(nz);
        for (SLObjectInfo prim
                : root.linksetPrims9183()) {
            if (prim == root) {
                prim.getObjectCoords().set(1,
                        nx, ny, nz);
            } else {
                com.lumiyaviewer.lumiya.slproto
                        .types.LLVector3 pos = prim
                        .getObjectCoords().get(0);
                com.lumiyaviewer.lumiya.slproto
                        .types.LLVector3 scl = prim
                        .getObjectCoords().get(1);
                prim.getObjectCoords().set(0,
                        pos.getX() * rx,
                        pos.getY() * ry,
                        pos.getZ() * rz);
                prim.getObjectCoords().set(1,
                        com.lumiyaviewer.lumiya
                                .render.Perf9188
                                .clampSize9188(
                                        scl.getX()
                                                * rx),
                        com.lumiyaviewer.lumiya
                                .render.Perf9188
                                .clampSize9188(
                                        scl.getY()
                                                * ry),
                        com.lumiyaviewer.lumiya
                                .render.Perf9188
                                .clampSize9188(
                                        scl.getZ()
                                                * rz));
            }
            prim.updateWorldMatrix(false);
            prim.updateSpatialIndex(false);
        }
        this.editMoved9158 = true;
        this.editSizeDirty9188 = true;
        com.lumiyaviewer.lumiya.render.Perf9188
                .sizeSteps9188++;
        com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.noteEditScale9188(
                        nx, ny, nz,
                        System.currentTimeMillis());
        long now9188 = SystemClock.uptimeMillis();
        if (com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.holdSendDue9159(hold,
                        now9188,
                        this.editLastSendMs9159)) {
            circuit.sendObjectSize9188(
                    root.getLocalID(),
                    new com.lumiyaviewer.lumiya
                            .slproto.types.LLVector3(
                                    this.editPos9158),
                    new com.lumiyaviewer.lumiya
                            .slproto.types.LLVector3(
                                    this.editScale9188),
                    false);
            this.editSizeDirty9188 = false;
            this.editLastSendMs9159 = now9188;
        } else {
            com.lumiyaviewer.lumiya.render.Perf9188
                    .sizeCoalesced9188++;
        }
        beginCountingObjectDeselect();
    }

    /* One reliable resting-size send, only when
     * a size step since the last send changed
     * it (button release / dialog Done / edit
     * Done). */
    private void flushSize9188() {
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !this.editSizeDirty9188) {
            return;
        }
        circuit.sendObjectSize9188(
                root.getLocalID(),
                new com.lumiyaviewer.lumiya.slproto
                        .types.LLVector3(
                                this.editPos9158),
                new com.lumiyaviewer.lumiya.slproto
                        .types.LLVector3(
                                this.editScale9188),
                true);
        this.editSizeDirty9188 = false;
        this.editLastSendMs9159 =
                SystemClock.uptimeMillis();
    }

    private void beginObjectEdit9158() {
        SLObjectInfo picked = this.pickedObject;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (picked == null || circuit == null) {
            return;
        }
        SLObjectInfo root = picked.getRootPrim();
        if (root == null || !com.lumiyaviewer.lumiya
                .render.ObjectEdit9158.eligible9158(
                        root.isAvatar(),
                        root.getIsAttachment(),
                        root.getAttachedTo() != null,
                        root.getLocalID())) {
            return;
        }
        this.editTarget9158 = root;
        this.editMoved9158 = false;
        this.editDirty9159 = false;
        this.editLastSendMs9159 =
                SystemClock.uptimeMillis();
        root.getObjectCoords().get(0, this.editPos9158);
        com.lumiyaviewer.lumiya.slproto.types
                .LLQuaternion rot = root.getRotation();
        if (rot != null) {
            this.editRot9158.setComponents9134(
                    rot.getX(), rot.getY(), rot.getZ(),
                    rot.getW());
        } else {
            this.editRot9158.setIdentity();
        }
        /* BUILD 9.163: capture the starting
         * transform for Reset position. */
        this.editOrigPos9163.setX(
                this.editPos9158.getX());
        this.editOrigPos9163.setY(
                this.editPos9158.getY());
        this.editOrigPos9163.setZ(
                this.editPos9158.getZ());
        this.editOrigRot9163.setComponents9134(
                this.editRot9158.getX(),
                this.editRot9158.getY(),
                this.editRot9158.getZ(),
                this.editRot9158.getW());
        /* BUILD 9.188: capture size state for
         * Size/Reset and the root's face count
         * for the side chips; side resets to All
         * for each new session. */
        root.getObjectCoords().get(1,
                this.editScale9188);
        this.editOrigScale9188.setX(
                this.editScale9188.getX());
        this.editOrigScale9188.setY(
                this.editScale9188.getY());
        this.editOrigScale9188.setZ(
                this.editScale9188.getZ());
        this.editSizeDirty9188 = false;
        this.editOrigPrims9188 =
                root.linksetPrims9183();
        this.editOrigPrimCoords9188 =
                new java.util.ArrayList<>();
        for (SLObjectInfo prim9188
                : this.editOrigPrims9188) {
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 pos9188 =
                    prim9188.getObjectCoords().get(0);
            com.lumiyaviewer.lumiya.slproto.types
                    .LLVector3 scl9188 =
                    prim9188.getObjectCoords().get(1);
            this.editOrigPrimCoords9188.add(
                    new float[]{pos9188.getX(),
                            pos9188.getY(),
                            pos9188.getZ(),
                            scl9188.getX(),
                            scl9188.getY(),
                            scl9188.getZ()});
        }
        com.lumiyaviewer.lumiya.render.Perf9188
                .beginSides9188(faceCount9188(root));
        circuit.beginObjectEdit9158(root.getLocalID());
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .begin9158(root.getLocalID(),
                        this.editPos9158.getX(),
                        this.editPos9158.getY(),
                        this.editPos9158.getZ(),
                        root.getObjRadius(),
                        this.editRot9158.getX(),
                        this.editRot9158.getY(),
                        this.editRot9158.getZ(),
                        this.editRot9158.getW());
        if (this.editPanel9158 != null) {
            this.editPanel9158.show9158(root.getName(),
                    com.lumiyaviewer.lumiya.render
                            .ObjectEdit9158.MODE_POS9158);
            this.editPanel9158.setSides9188(
                    com.lumiyaviewer.lumiya.render
                            .Perf9188.faceCount9188,
                    com.lumiyaviewer.lumiya.render
                            .Perf9188
                            .selectedSide9188);
        }
        beginCountingObjectDeselect();
        updateObjectPanel();
    }

    private void stepObjectEdit9158(int control,
            boolean hold) {
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        int mode = com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.mode9158;
        float amount = com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.stepAmount9158(mode,
                        hold);
        /* BUILD 9.163: directions/axes are the
         * root's own local axes, recomputed from its
         * current rotation every step -- never the
         * camera/screen. */
        float[] axes9163 = new float[9];
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .axesFromQuat9163(
                        this.editRot9158.getX(),
                        this.editRot9158.getY(),
                        this.editRot9158.getZ(),
                        this.editRot9158.getW(),
                        axes9163);
        if (mode == com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.MODE_POS9158) {
            float[] step = new float[3];
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.stepVector9163(
                            control, axes9163,
                            amount, step);
            this.editPos9158.setX(
                    this.editPos9158.getX() + step[0]);
            this.editPos9158.setY(
                    this.editPos9158.getY() + step[1]);
            this.editPos9158.setZ(
                    this.editPos9158.getZ() + step[2]);
            root.getObjectCoords().set(0,
                    this.editPos9158.getX(),
                    this.editPos9158.getY(),
                    this.editPos9158.getZ());
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.centre9158[0] =
                    this.editPos9158.getX();
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.centre9158[1] =
                    this.editPos9158.getY();
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.centre9158[2] =
                    this.editPos9158.getZ();
            /* BUILD 9.159: no per-step network send
             * (Firestorm sends on release only); the
             * step is local prediction, coalesced
             * below. */
        } else {
            float[] axis = new float[3];
            float signedDeg = com.lumiyaviewer.lumiya
                    .render.ObjectEdit9158
                    .rotationStep9163(control,
                            axes9163, amount, axis);
            com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion delta =
                    new com.lumiyaviewer.lumiya.slproto
                            .types.LLQuaternion();
            delta.setQuat((float) Math.toRadians(
                    signedDeg), axis[0], axis[1],
                    axis[2]);
            com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion next =
                    new com.lumiyaviewer.lumiya.slproto
                            .types.LLQuaternion();
            /* setMul(a, b) computes b * a: world-frame
             * premultiply of the step onto the current
             * rotation. */
            next.setMul(this.editRot9158, delta);
            next.normalize();
            /* BUILD 9.165 flip fix: keep the local
             * quaternion in the canonical w >= 0
             * hemisphere (same rotation/axes), so it
             * can never drift past w = 0 into the
             * form the wire/sim rebuild flips. */
            float[] canon9165 = new float[4];
            if (com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.canonical9165(
                            next.getX(), next.getY(),
                            next.getZ(), next.getW(),
                            canon9165)) {
                com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158
                        .canonicalised9165++;
                next.setComponents9134(canon9165[0],
                        canon9165[1], canon9165[2],
                        canon9165[3]);
            }
            this.editRot9158.setComponents9134(
                    next.getX(), next.getY(),
                    next.getZ(), next.getW());
            com.lumiyaviewer.lumiya.slproto.types
                    .LLQuaternion rootRot =
                    root.getRotation();
            if (rootRot != null) {
                rootRot.setComponents9134(
                        next.getX(), next.getY(),
                        next.getZ(), next.getW());
            }
            /* BUILD 9.163: gizmo axes turn with the
             * prim, so the next step/gizmo frame use
             * the new local orientation. */
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.setLocalAxes9163(
                            next.getX(), next.getY(),
                            next.getZ(), next.getW());
            /* BUILD 9.159: local prediction only,
             * coalesced below. */
        }
        root.updateWorldMatrix(false);
        root.updateSpatialIndex(false);
        this.editMoved9158 = true;
        this.editDirty9159 = true;
        /* BUILD 9.165: arm the stale-echo guard with
         * the live edit transform. */
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .noteEditTransform9165(
                        this.editPos9158.getX(),
                        this.editPos9158.getY(),
                        this.editPos9158.getZ(),
                        this.editRot9158.getX(),
                        this.editRot9158.getY(),
                        this.editRot9158.getZ(),
                        this.editRot9158.getW(),
                        System.currentTimeMillis());
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .steps9158++;
        /* BUILD 9.159 coalescing: during a long hold,
         * at most one unreliable send per
         * HOLD_SEND_MS9159; every other step is
         * coalesced into the release/Done flush. */
        long now9159 = SystemClock.uptimeMillis();
        if (com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.holdSendDue9159(hold,
                        now9159,
                        this.editLastSendMs9159)) {
            circuit.sendObjectEdit9158(
                    root.getLocalID(),
                    new com.lumiyaviewer.lumiya.slproto
                            .types.LLVector3(
                                    this.editPos9158),
                    new com.lumiyaviewer.lumiya.slproto
                            .types.LLQuaternion(
                                    this.editRot9158),
                    false);
            this.editDirty9159 = false;
            this.editLastSendMs9159 = now9159;
        } else {
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.coalesced9159++;
        }
        beginCountingObjectDeselect();
    }

    /* BUILD 9.163 Reset position: restore the
     * position+rotation captured at edit start and
     * keep editing (panel/mode/increment untouched).
     * One coalesced send: the same reliable
     * MultipleObjectUpdate flush as button release,
     * and only when the current transform actually
     * differs from the original or an unsent
     * prediction is outstanding -- tapping Reset
     * with nothing moved sends nothing. */
    private void resetObjectEdit9163() {
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158) {
            return;
        }
        boolean changed =
                Math.abs(this.editPos9158.getX()
                        - this.editOrigPos9163.getX())
                        > 1.0e-6f
                || Math.abs(this.editPos9158.getY()
                        - this.editOrigPos9163.getY())
                        > 1.0e-6f
                || Math.abs(this.editPos9158.getZ()
                        - this.editOrigPos9163.getZ())
                        > 1.0e-6f
                || Math.abs(this.editRot9158.getX()
                        - this.editOrigRot9163.getX())
                        > 1.0e-6f
                || Math.abs(this.editRot9158.getY()
                        - this.editOrigRot9163.getY())
                        > 1.0e-6f
                || Math.abs(this.editRot9158.getZ()
                        - this.editOrigRot9163.getZ())
                        > 1.0e-6f
                || Math.abs(this.editRot9158.getW()
                        - this.editOrigRot9163.getW())
                        > 1.0e-6f
                /* BUILD 9.188: a size change alone
                 * is resettable too. */
                || Math.abs(this.editScale9188.getX()
                        - this.editOrigScale9188
                                .getX()) > 1.0e-6f
                || Math.abs(this.editScale9188.getY()
                        - this.editOrigScale9188
                                .getY()) > 1.0e-6f
                || Math.abs(this.editScale9188.getZ()
                        - this.editOrigScale9188
                                .getZ()) > 1.0e-6f;
        if (!changed && !this.editDirty9159) {
            if (!this.editSizeDirty9188) {
                return;
            }
        }
        this.editPos9158.setX(
                this.editOrigPos9163.getX());
        this.editPos9158.setY(
                this.editOrigPos9163.getY());
        this.editPos9158.setZ(
                this.editOrigPos9163.getZ());
        this.editRot9158.setComponents9134(
                this.editOrigRot9163.getX(),
                this.editOrigRot9163.getY(),
                this.editOrigRot9163.getZ(),
                this.editOrigRot9163.getW());
        root.getObjectCoords().set(0,
                this.editPos9158.getX(),
                this.editPos9158.getY(),
                this.editPos9158.getZ());
        com.lumiyaviewer.lumiya.slproto.types
                .LLQuaternion rootRot =
                root.getRotation();
        if (rootRot != null) {
            rootRot.setComponents9134(
                    this.editRot9158.getX(),
                    this.editRot9158.getY(),
                    this.editRot9158.getZ(),
                    this.editRot9158.getW());
        }
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .centre9158[0] =
                this.editPos9158.getX();
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .centre9158[1] =
                this.editPos9158.getY();
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .centre9158[2] =
                this.editPos9158.getZ();
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .setLocalAxes9163(
                        this.editRot9158.getX(),
                        this.editRot9158.getY(),
                        this.editRot9158.getZ(),
                        this.editRot9158.getW());
        /* BUILD 9.188: restore the captured size
         * of every prim (root scale + child
         * offsets/scales) alongside position. */
        this.editScale9188.setX(
                this.editOrigScale9188.getX());
        this.editScale9188.setY(
                this.editOrigScale9188.getY());
        this.editScale9188.setZ(
                this.editOrigScale9188.getZ());
        if (this.editOrigPrims9188 != null
                && this.editOrigPrimCoords9188
                        != null) {
            for (int i = 0; i
                    < this.editOrigPrims9188.size()
                    && i < this
                            .editOrigPrimCoords9188
                            .size(); i++) {
                SLObjectInfo prim9188 = this
                        .editOrigPrims9188.get(i);
                float[] c9188 = this
                        .editOrigPrimCoords9188
                        .get(i);
                if (prim9188 != root) {
                    prim9188.getObjectCoords()
                            .set(0, c9188[0],
                                    c9188[1],
                                    c9188[2]);
                }
                prim9188.getObjectCoords().set(1,
                        c9188[3], c9188[4],
                        c9188[5]);
                prim9188.updateWorldMatrix(false);
                prim9188.updateSpatialIndex(false);
            }
        } else {
            root.getObjectCoords().set(1,
                    this.editScale9188.getX(),
                    this.editScale9188.getY(),
                    this.editScale9188.getZ());
        }
        this.editSizeDirty9188 = true;
        root.updateWorldMatrix(false);
        root.updateSpatialIndex(false);
        this.editMoved9158 = true;
        this.editDirty9159 = true;
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .noteEditTransform9165(
                        this.editPos9158.getX(),
                        this.editPos9158.getY(),
                        this.editPos9158.getZ(),
                        this.editRot9158.getX(),
                        this.editRot9158.getY(),
                        this.editRot9158.getZ(),
                        this.editRot9158.getW(),
                        System.currentTimeMillis());
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .noteEditScale9188(
                        this.editScale9188.getX(),
                        this.editScale9188.getY(),
                        this.editScale9188.getZ(),
                        System.currentTimeMillis());
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .resets9163++;
        /* Coalesced send: one reliable flush, then
         * keep editing from the restored transform. */
        flushObjectEdit9158();
        beginCountingObjectDeselect();
    }

    /* BUILD 9.159: the ONE reliable resting-
     * transform send on button release / Done, and
     * only when steps since the last send actually
     * changed it (9.158 sent reliable duplicates on
     * tap, release and Done). Firestorm's mouse-up
     * MultipleObjectUpdate, same shape. */
    private void flushObjectEdit9158() {
        /* BUILD 9.188: Done/release also flushes
         * any resting size change. */
        flushSize9188();
        SLObjectInfo root = this.editTarget9158;
        SLAgentCircuit circuit =
                this.agentCircuit.getData();
        if (root == null || circuit == null
                || !this.editMoved9158
                || !this.editDirty9159) {
            return;
        }
        circuit.sendObjectEdit9158(root.getLocalID(),
                new com.lumiyaviewer.lumiya.slproto.types
                        .LLVector3(this.editPos9158),
                new com.lumiyaviewer.lumiya.slproto.types
                        .LLQuaternion(this.editRot9158),
                true);
        this.editDirty9159 = false;
        this.editLastSendMs9159 =
                SystemClock.uptimeMillis();
    }

    /* Done (release=true): flush, hide panel/gizmo,
     * release the object through the normal deselect
     * end state so the HUD returns to normal. Pick
     * change (release=false): just close the session;
     * the pick flow owns what happens next. */
    private void endObjectEdit9158(boolean release) {
        if (!com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.active9158
                && this.editTarget9158 == null) {
            return;
        }
        flushObjectEdit9158();
        /* BUILD 9.187 ring: Done timing. */
        if (this.editTarget9158 != null) {
            com.lumiyaviewer.lumiya.render
                    .Perf9187.ring9187("done",
                            this.editTarget9158
                                    .getLocalID(),
                            "release=" + release);
        }
        /* BUILD 9.186: keep the edit selection
         * held through the colour/texture
         * re-send + echo window after Done
         * (Firestorm holds until selection
         * clear); release + deselect after it,
         * unless a new edit session started. */
        final SLObjectInfo heldRoot9186 =
                this.editTarget9158;
        if (heldRoot9186 != null
                && this.mHandler != null) {
            final java.util.List<Integer>
                    heldIds9186 =
                    new java.util.ArrayList<>();
            for (SLObjectInfo prim : heldRoot9186
                    .linksetPrims9183()) {
                heldIds9186.add(Integer.valueOf(
                        prim.getLocalID()));
            }
            this.mHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (com.lumiyaviewer.lumiya
                            .render.ObjectEdit9158
                            .active9158) {
                        return;
                    }
                    SLAgentCircuit circuit =
                            agentCircuit.getData();
                    if (circuit != null) {
                        circuit
                                .releaseSelectionHold9186(
                                        heldIds9186);
                    }
                }
            }, com.lumiyaviewer.lumiya.render
                    .Perf9186
                    .HOLD_RELEASE_DELAY_MS9186);
        }
        if (this.editPanel9158 != null) {
            this.editPanel9158.hide9158();
        }
        hideSize9189();
        com.lumiyaviewer.lumiya.render.ObjectEdit9158
                .end9158();
        this.editTarget9158 = null;
        this.editMoved9158 = false;
        this.editDirty9159 = false;
        this.editSizeDirty9188 = false;
        if (release) {
            handlePickedObject(null);
            MediaSurfaceManager.INSTANCE
                    .onNonMediaPicked();
        }
        updateObjectPanel();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$6(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onCamOffButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$7(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onCamOnButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$8(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onHUDButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$9(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onVolumeButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$10(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onGesturesButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$11(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onChatButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$12(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectStandButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$13(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onGroundSitButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$14(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onStopFlyingButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$15(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onAnimSyncButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$16(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectChatButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$17(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectMoreButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$18(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectPayButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$19(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectSitButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$20(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectStandButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$21(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectTouchButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initContentView$lambda$22(WorldViewActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onObjectInventoryButton();
    }

    private final void onAgentCircuit(SLAgentCircuit circuit) {
        SLDrawDistance sLDrawDistance;
        if (circuit != null) {
            SLModules modules = circuit.getModules();
            this.avatarControl = modules != null ? modules.getAvatarControl() : null;
            // BUILD 40 (kept in build 43, where Save/Reset moved
            // beside the camera button): re-apply the saved camera
            // offset on world entry, so a saved placement holds across
            // relogs until Reset clears it.
            float[] savedCameraOffset = CameraSavedOffset.loadDefault();
            if (savedCameraOffset != null && this.avatarControl != null) {
                this.avatarControl.setCameraOffset(savedCameraOffset[0], savedCameraOffset[1], savedCameraOffset[2]);
            }
            SLModules modules2 = circuit.getModules();
            this.drawDistance = modules2 != null ? modules2.getDrawDistance() : null;
            if (this.localDrawingEnabled && (sLDrawDistance = this.drawDistance) != null) {
                sLDrawDistance.Enable3DView(this.prefDrawDistance);
            }
            if (this.camButtonEnabled) {
                SLAvatarControl sLAvatarControl = this.avatarControl;
                this.manualCamMode = sLAvatarControl != null ? sLAvatarControl.getIsManualCamming() : false;
            }
            /* BUILD 9.99: per-account hover offset load /
             * apply / send + region feature fetch. */
            onHoverCircuit(circuit);
        } else {
            handlePickedObject(null);
            this.avatarControl = null;
            this.drawDistance = null;
        }
        this.mHandler.post(this.buttonsRestoreTask);
        beginCountingButtonsFade();
        beginCountingObjectDeselect();
        updateObjectPanel();
    }

    private final void onCurrentLocation(CurrentLocationInfo locationInfo) {
        ParcelData parcelData = locationInfo != null ? locationInfo.getParcelDataValue() : null;
        String name = parcelData != null ? parcelData.getName() : null;
        if (name == null) {
            name = getString(R.string.name_loading_title);
        }
        /* BUILD 9.202 @showloc=n: parcel/location
         * name hidden from the title bar. */
        this.lastLocationName9202 = name;
        this.showLocApplied9202 = com.lumiyaviewer
                .lumiya.slproto.modules.rlv.Perf9199
                .showLoc9202;
        if (!this.showLocApplied9202) {
            name = "";
        }
        setDefaultTitle(name, null);
        maybePromptParcelMusic(locationInfo);
    }

    public final void onChatButton() {
        if (this.chatPanelOpen) {
            closeChatPanel();
        } else {
            openChatPanel();
        }
    }

    private final void openChatPanel() {
        if (this.chatPanelOpen) {
            return;
        }
        this.chatPanelOpen = true;
        // BUILD 9.51 (item 4): no alpha fade while chat is
        // open. Alpha does not stop touches; gated controls
        // get real INVISIBLE + disabled (applyOverlayGating)
        // and the overlay alpha stays 1 so movement controls
        // that should show (chat at top / floating clear of
        // the bottom row) are honestly visible.
        this.overlayIdleFaded = false;
        if (this.buttonsFadeAnimator != null) {
            this.buttonsFadeAnimator.cancel();
        }
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.insetsBackground.setAlpha(1.0f);
        worldViewBinding.volumePanelView.setVisibility(8);
        worldViewBinding.gesturePanelView.setVisibility(8);
        worldViewBinding.wornItemsPanelView.setVisibility(8);
        applyChatPanelGeometry();
        worldViewBinding.chatPanelView.showPanel();
        updateObjectPanel();
        refreshMediaOverlay();
        applyOverlayGating();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void closeChatPanel() {
        if (!this.chatPanelOpen) {
            return;
        }
        this.chatPanelOpen = false;
        // BUILD 9.54: close keeps the window state --
        // docked position / floating + fractions persist
        // across sessions, so reopening (this session or
        // next) restores exactly where she left it.
        // (Supersedes 9.51 close-resets-to-docked.)
        saveChatWindowState954();
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.chatPanelView.hidePanel();
        applyChatPanelGeometry();
        // Restore by re-running the owners from current state
        // (sit/fly/pick/voice/media may have changed while
        // chat was open), never by snapshot.
        updateObjectPanel();
        updateTalkButton();
        refreshMediaOverlay();
        applyOverlayGating();
        this.mHandler.post(this.buttonsRestoreTask);
        beginCountingButtonsFade();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void toggleChatPanelPosition() {
        // BUILD 9.51 (item 5): docked position is part of the
        // saved prior state; it cannot change mid-float (the
        // move button is also disabled while floating).
        if (this.chatPanelFloating) {
            return;
        }
        this.chatPanelAtTop = !this.chatPanelAtTop;
        saveChatWindowState954();
        applyChatPanelGeometry();
    }

    /* BUILD 9.51 (item 5): Float/Dock toggle. Floating is a
     * geometry-only change: showPanel/hidePanel are never
     * called, so tab, adapter, scroll, input text and typing
     * state are preserved in both directions. */
    private final void toggleChatPanelFloat() {
        if (!this.chatPanelOpen) {
            return;
        }
        if (!this.chatPanelFloating) {
            this.savedDockedAtTop = this.chatPanelAtTop;
            float[] defaults =
                    chatFloatDefaultFractions(this.chatPanelAtTop);
            this.chatFloatXFraction = defaults[0];
            this.chatFloatYFraction = defaults[1];
            this.chatFloatWidthFraction = defaults[2];
            this.chatFloatHeightFraction = defaults[3];
            this.chatPanelFloating = true;
        } else {
            this.chatPanelFloating = false;
            this.chatPanelAtTop = this.savedDockedAtTop;
        }
        saveChatWindowState954();
        applyChatPanelGeometry();
    }

    /* BUILD 9.54: chat window state persistence --
     * docked top/bottom (default top), floating on/off,
     * saved docked edge, float fractions. Transparency
     * persists in ChatPanelView (chat_window_opacity).
     * Same default prefs as the FPS counter position. */
    private void loadChatWindowState954() {
        try {
            SharedPreferences prefs = PreferenceManager
                    .getDefaultSharedPreferences(getBaseContext());
            this.chatPanelAtTop = prefs.getBoolean(
                    "chat_window_at_top", true);
            this.savedDockedAtTop = prefs.getBoolean(
                    "chat_window_saved_at_top", this.chatPanelAtTop);
            this.chatPanelFloating = prefs.getBoolean(
                    "chat_window_floating", false);
            this.chatFloatXFraction = clampFraction954(
                    prefs.getFloat("chat_window_float_x", 0.5f),
                    0.5f);
            this.chatFloatYFraction = clampFraction954(
                    prefs.getFloat("chat_window_float_y", 0.02f),
                    0.02f);
            this.chatFloatWidthFraction = Math.max(0.3f,
                    clampFraction954(prefs.getFloat(
                            "chat_window_float_width", 0.85f),
                            0.85f));
            this.chatFloatHeightFraction = Math.max(0.2f,
                    clampFraction954(prefs.getFloat(
                            "chat_window_float_height", 0.45f),
                            0.45f));
        } catch (Throwable t) {
            // defaults (top, docked) stand
        }
    }

    private void saveChatWindowState954() {
        try {
            PreferenceManager
                    .getDefaultSharedPreferences(getBaseContext())
                    .edit()
                    .putBoolean("chat_window_at_top",
                            this.chatPanelAtTop)
                    .putBoolean("chat_window_saved_at_top",
                            this.savedDockedAtTop)
                    .putBoolean("chat_window_floating",
                            this.chatPanelFloating)
                    .putFloat("chat_window_float_x",
                            this.chatFloatXFraction)
                    .putFloat("chat_window_float_y",
                            this.chatFloatYFraction)
                    .putFloat("chat_window_float_width",
                            this.chatFloatWidthFraction)
                    .putFloat("chat_window_float_height",
                            this.chatFloatHeightFraction)
                    .apply();
        } catch (Throwable t) {
            // persistence is best-effort; window still works
        }
    }

    private static float clampFraction954(float value,
            float fallback) {
        if (Float.isNaN(value)) {
            return fallback;
        }
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    /* BUILD 9.54 pure seams, rig-proven in
     * Build954SeamsTest. The chat panel is a SIBLING of
     * the IME-padded content column in world_view.xml,
     * so the 9.10 column padding never moved it -- a
     * bottom-anchored panel sat under the keyboard.
     * Docked bottom now lifts by the full IME height
     * and shrinks to 45% of the space above it;
     * floating shifts up only enough to clear it,
     * never off the top of the screen. */
    public static int chatImeBottomMarginPx(boolean atTop,
            boolean floating, int imeBottomPx) {
        if (atTop || floating) {
            return 0;
        }
        return Math.max(0, imeBottomPx);
    }

    public static int chatDockedHeightPx(int parentHeightPx,
            int imeBottomPx, boolean atTop) {
        if (parentHeightPx <= 0) {
            return 0;
        }
        int available = atTop ? parentHeightPx
                : Math.max(0, parentHeightPx
                        - Math.max(0, imeBottomPx));
        return (int) (available * CHAT_PANEL_HEIGHT_FRACTION);
    }

    public static int chatFloatImeShiftPx(int parentHeightPx,
            int floatBottomPx, int imeBottomPx, int floatTopPx) {
        if (imeBottomPx <= 0 || parentHeightPx <= 0) {
            return 0;
        }
        int keyboardTop = parentHeightPx - imeBottomPx;
        int shift = floatBottomPx - keyboardTop;
        if (shift <= 0) {
            return 0;
        }
        return Math.min(shift, Math.max(0, floatTopPx));
    }

    /* BUILD 9.51 (items 4-5) pure seams, rig-proven in
     * Build951SeamsTest. Gate mask: 1 left-side, 2 other
     * overlay, 4 movement -- gated means hidden + inactive.
     * Movement shows only when the window does not cover the
     * bottom control area: docked top, or floating with its
     * bottom edge at/above 55% of parent height. Idle fade
     * gates everything (disabled-only at apply time). */
    public static int overlayGateMask(boolean chatOpen,
            boolean dockedAtTop, boolean floating,
            float floatBottomFraction, boolean idleFaded) {
        if (!chatOpen) {
            return idleFaded ? 7 : 0;
        }
        boolean movementClear = floating
                ? floatBottomFraction <= 0.55f
                : dockedAtTop;
        return movementClear ? 3 : 7;
    }

    public static float chatFloatBottomFraction(float yFraction,
            float heightFraction) {
        return yFraction * (1.0f - heightFraction) + heightFraction;
    }

    /* {x, y, width, height} fractions for a fresh float:
     * centred, 85% x 45% (same reading height, narrower so
     * world/buttons show at the sides), anchored near the
     * docked edge it came from. */
    public static float[] chatFloatDefaultFractions(
            boolean dockedAtTop) {
        return new float[]{0.5f, dockedAtTop ? 0.02f : 0.98f,
                0.85f, 0.45f};
    }

    private final void applyChatPanelGeometry() {
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        ViewGroup.LayoutParams layoutParams = worldViewBinding.chatPanelView.getLayoutParams();
        Intrinsics.checkNotNull(layoutParams, "null cannot be cast to non-null type android.widget.FrameLayout.LayoutParams");
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) layoutParams;
        int parentWidth = worldViewBinding.getRoot().getWidth();
        int parentHeight = worldViewBinding.getRoot().getHeight();
        if (this.chatPanelFloating) {
            if (parentWidth > 0) {
                params.width = Math.round(
                        parentWidth * this.chatFloatWidthFraction);
            }
            if (parentHeight > 0) {
                params.height = Math.round(
                        parentHeight * this.chatFloatHeightFraction);
            }
            params.gravity = 48 | 3;
            params.leftMargin = FpsOverlay.marginPx(
                    this.chatFloatXFraction, parentWidth,
                    params.width > 0 ? params.width : parentWidth);
            params.topMargin = FpsOverlay.marginPx(
                    this.chatFloatYFraction, parentHeight,
                    params.height > 0 ? params.height : parentHeight);
            params.rightMargin = 0;
            params.bottomMargin = 0;
            // BUILD 9.54: floating window lifts clear of
            // the keyboard without changing its saved
            // fractions (shift is geometry-only).
            if (parentHeight > 0 && params.height > 0) {
                params.topMargin -= chatFloatImeShiftPx(
                        parentHeight,
                        params.topMargin + params.height,
                        this.chatWindowImeBottomPx,
                        params.topMargin);
            }
        } else {
            // Docked: recomputed from the current parent
            // (correct after rotation). BUILD 9.54:
            // bottom anchor sits above the keyboard --
            // bottom margin = IME height, height = 45%
            // of the space above it. Top anchor (the
            // default) is untouched by the IME.
            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
            if (parentHeight > 0) {
                params.height = chatDockedHeightPx(parentHeight,
                        this.chatWindowImeBottomPx,
                        this.chatPanelAtTop);
            }
            params.gravity = this.chatPanelAtTop ? 48 : 80;
            params.leftMargin = 0;
            params.topMargin = 0;
            params.rightMargin = 0;
            params.bottomMargin = chatImeBottomMarginPx(
                    this.chatPanelAtTop, false,
                    this.chatWindowImeBottomPx);
        }
        worldViewBinding.chatPanelView.setLayoutParams(params);
        worldViewBinding.chatPanelView.setAtTop(this.chatPanelAtTop);
        worldViewBinding.chatPanelView.setFloating(
                this.chatPanelFloating);
        applyOverlayGating();
    }

    /* BUILD 9.51 (item 5): grip drag. Raw screen deltas from
     * the DOWN point applied to the start fractions
     * (FpsOverlay pattern), clamped so the window always
     * stays fully on-screen. Gating re-evaluates live, so
     * dragging clear of the bottom row reveals movement and
     * dragging over it gates movement (with stop-motion). */
    private final boolean onChatGripTouch(View grip,
            MotionEvent event) {
        if (!this.chatPanelFloating || !this.chatPanelOpen) {
            return false;
        }
        WorldViewBinding b = this.binding;
        if (b == null) {
            return false;
        }
        int parentWidth = b.getRoot().getWidth();
        int parentHeight = b.getRoot().getHeight();
        int panelWidth = b.chatPanelView.getWidth();
        int panelHeight = b.chatPanelView.getHeight();
        int[] loc = new int[2];
        grip.getLocationOnScreen(loc);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.chatDragPointerId = event.getPointerId(0);
                this.chatDragDownScreenX = loc[0] + event.getX(0);
                this.chatDragDownScreenY = loc[1] + event.getY(0);
                this.chatDragStartXFraction = this.chatFloatXFraction;
                this.chatDragStartYFraction = this.chatFloatYFraction;
                return true;
            case MotionEvent.ACTION_MOVE: {
                int idx = event.findPointerIndex(
                        this.chatDragPointerId);
                if (idx < 0) {
                    return true;
                }
                float screenX = loc[0] + event.getX(idx);
                float screenY = loc[1] + event.getY(idx);
                this.chatFloatXFraction = FpsOverlay.dragFraction(
                        this.chatDragStartXFraction,
                        screenX - this.chatDragDownScreenX,
                        parentWidth, panelWidth);
                this.chatFloatYFraction = FpsOverlay.dragFraction(
                        this.chatDragStartYFraction,
                        screenY - this.chatDragDownScreenY,
                        parentHeight, panelHeight);
                applyChatPanelGeometry();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                this.chatDragPointerId = -1;
                saveChatWindowState954();
                applyOverlayGating();
                return true;
            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex())
                        == this.chatDragPointerId) {
                    this.chatDragPointerId = -1;
                    applyOverlayGating();
                }
                return true;
            default:
                return false;
        }
    }

    /* BUILD 9.51 (item 4): gate one view. Chat-open gating
     * is INVISIBLE + disabled (layout space kept, touch and
     * focus removed); idle-fade gating is disabled-only
     * (alpha hides, disabled still consumes the wake tap).
     * Ungating re-enables; visibility restore is the owners'
     * job except for the always-visible set handled by the
     * caller. */
    private final void gateView951(View view, boolean gated,
            boolean invisibleWhenGated) {
        if (view == null) {
            return;
        }
        if (gated) {
            if (invisibleWhenGated) {
                view.setVisibility(View.INVISIBLE);
            }
            view.setEnabled(false);
        } else {
            view.setEnabled(true);
        }
    }

    private final void gateRecursive951(View view, boolean gated,
            boolean invisibleWhenGated, View skipA, View skipB) {
        if (view == null) {
            return;
        }
        if (view != skipA && view != skipB) {
            view.setEnabled(!gated);
        }
        if (gated && invisibleWhenGated) {
            view.setVisibility(View.INVISIBLE);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                gateRecursive951(group.getChildAt(i), gated,
                        false, skipA, skipB);
            }
        }
    }

    private final void stopMotion951() {
        SLAvatarControl control = this.avatarControl;
        if (control != null) {
            control.StopAgentMotion();
            control.stopTurning();
            control.stopCameraManualControl();
        }
    }

    /* BUILD 9.51 (item 4): the single gating pass, called
     * from open/close/toggle/drag and re-applied at the end
     * of updateObjectPanel / updateTalkButton /
     * refreshMediaOverlay so no owner can resurrect a gated
     * button mid-chat. Exempt while chat is open: world touch
     * receiver, voice status (incoming call/mic), object
     * popups/script dialogs, offline-notify, FPS overlay,
     * fading chat log (already suppressed while chat open).
     * Voice status is disabled only under idle fade, where
     * alpha would otherwise leave it invisible and tappable.
     * BUILD 9.64: object popups are NEVER gated -- the
     * idle-fade gate silently disabled Allow/Deny on a
     * script-permission card (first tap only woke the GUI),
     * and the card sits inside insetsBackground, so the
     * fade itself is suppressed while a popup is displayed
     * and popup arrival wakes the GUI (onNewObjectPopup). */
    private final void applyOverlayGating() {
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        boolean chat = this.chatPanelOpen;
        if (chat || hasObjectPopupDisplayed()) {
            // BUILD 9.64: a displayed popup stays visible
            // and tappable even if the GUI had idle-faded.
            this.overlayIdleFaded = false;
            b.insetsBackground.setAlpha(1.0f);
        }
        float bottomFraction = this.chatPanelFloating
                ? chatFloatBottomFraction(this.chatFloatYFraction,
                        this.chatFloatHeightFraction)
                : (this.chatPanelAtTop
                        ? CHAT_PANEL_HEIGHT_FRACTION : 1.0f);
        int mask = overlayGateMask(chat, this.chatPanelAtTop,
                this.chatPanelFloating, bottomFraction,
                this.overlayIdleFaded);
        boolean leftGated = (mask & 1) != 0;
        boolean otherGated = (mask & 2) != 0;
        boolean movementGated = (mask & 4) != 0;
        boolean invisible = chat;
        // drawer: no invisible edge-swipe drawer while chatting
        b.drawerLayout.setDrawerLockMode(chat
                ? DrawerLayout.LOCK_MODE_LOCKED_CLOSED
                : DrawerLayout.LOCK_MODE_UNLOCKED);
        if (chat) {
            b.drawerLayout.closeDrawers();
        }
        // left-side group (item 4 core)
        gateView951(b.buttonGestures, leftGated, invisible);
        gateView951(b.buttonVolume, leftGated, invisible);
        gateView951(b.buttonChat, leftGated, invisible);
        gateView951(this.talkButton, leftGated, invisible);
        gateRecursive951(b.animSyncButtonsLayout, leftGated,
                invisible, null, null);
        if (!leftGated) {
            b.buttonGestures.setVisibility(View.VISIBLE);
            b.buttonVolume.setVisibility(View.VISIBLE);
            b.buttonChat.setVisibility(View.VISIBLE);
            b.animSyncButtonsLayout.setVisibility(View.VISIBLE);
            b.buttonAnimSync.setVisibility(View.VISIBLE);
            b.buttonTextureRefresh.setVisibility(View.VISIBLE);
        }
        // other overlay group (same invisible-active bug)
        gateRecursive951(b.toolbar, otherGated, invisible,
                null, null);
        if (!otherGated) {
            b.toolbar.setVisibility(View.VISIBLE);
        }
        gateRecursive951(b.objectControlsPanel, otherGated,
                invisible, null, null);
        /* BUILD 9.99: hover panel gates with the
         * selection row it belongs to; chat-open hides
         * it GONE below (no reserved height), and
         * updateObjectPanel re-owns VISIBLE/GONE on
         * close. */
        if (this.hoverPanel != null
                && this.hoverPanel.getVisibility()
                        != View.GONE) {
            gateRecursive951(this.hoverPanel, otherGated,
                    false, null, null);
            if (!otherGated) {
                this.hoverPanel.setVisibility(View.VISIBLE);
                syncHoverPanel();
            }
        }
        gateView951(b.buttonGroundSit, otherGated, invisible);
        gateView951(b.buttonStandUp, otherGated, invisible);
        gateView951(this.deselectButton, otherGated, invisible);
        if (chat) {
            b.gesturePanelView.setVisibility(View.GONE);
            b.volumePanelView.setVisibility(View.GONE);
            b.wornItemsPanelView.setVisibility(View.GONE);
            if (this.hoverPanel != null) {
                this.hoverPanel.setVisibility(View.GONE);
            }
            if (this.mediaControlsBar != null) {
                this.mediaControlsBar.setVisibility(View.GONE);
            }
            if (this.mediaKeyboardPanel != null) {
                this.mediaKeyboardPanel.setVisibility(View.GONE);
            }
        }
        gateRecursive951(b.gesturePanelView, otherGated, false,
                null, null);
        gateRecursive951(b.volumePanelView, otherGated, false,
                null, null);
        gateRecursive951(b.wornItemsPanelView, otherGated, false,
                null, null);
        // media back/forward enabled state is owned by
        // refreshMediaOverlay; never blanket-enable them here
        gateRecursive951(this.mediaControlsBar, otherGated, false,
                this.mediaBackButton, this.mediaForwardButton);
        gateRecursive951(this.mediaKeyboardPanel, otherGated,
                false, null, null);
        // movement group
        boolean effectiveMovementGated = movementGated
                || (chat && !this.lastShowMoveControls);
        gateRecursive951(b.moveButtonsLayout,
                effectiveMovementGated, invisible, null, null);
        gateView951(b.buttonRunToggle, effectiveMovementGated,
                invisible);
        gateRecursive951(b.flyButtonsLayout,
                effectiveMovementGated, invisible, null, null);
        if (chat && movementGated) {
            // BUILD 9.65: gated movement frees its width
            // (GONE) instead of reserving it INVISIBLE,
            // so nothing else in the bottom row is pushed
            // off-screen while chat is docked bottom.
            b.moveButtonsLayout.setVisibility(View.GONE);
            b.buttonRunToggle.setVisibility(View.GONE);
        }
        if (chat && !movementGated) {
            b.moveButtonsLayout.setVisibility(
                    this.lastShowMoveControls
                            ? View.VISIBLE : View.GONE);
            b.buttonRunToggle.setVisibility(
                    this.lastShowMoveControls
                            ? View.VISIBLE : View.GONE);
            b.flyButtonsLayout.setVisibility(
                    this.lastShowMoveControls
                            ? View.VISIBLE : View.GONE);
        }
        if (effectiveMovementGated && !this.movementGateApplied) {
            // a pressed movement button hidden mid-touch must
            // not stick motion/turning/camera
            stopMotion951();
        }
        this.movementGateApplied = effectiveMovementGated;
        // idle-fade-only gating for chat-exempt surfaces
        boolean idleOnly = !chat && this.overlayIdleFaded;
        gateRecursive951(b.voiceStatusView3d, idleOnly, false,
                null, null);
        // BUILD 9.64: never gate the popup container.
        // While a popup is displayed, explicitly keep it
        // (and Allow/Deny inside it) enabled.
        if (hasObjectPopupDisplayed()) {
            gateRecursive951(b.objectPopupsContainer, false,
                    false, null, null);
        }
    }

    private final void applyImmersiveFullscreen() {
        getWindow().getDecorView().setSystemUiVisibility(immersiveSystemUiVisibility());
        // BUILD 9.2-diag (landscape fix): opt the window
        // into the display cutout on short edges. The
        // default cutout mode letterboxes a fullscreen
        // window beside the punch-hole camera in
        // landscape -- on device the 3D view started
        // ~84 px in from the left edge with a full-height
        // black bar (9.1 landscape screenshot), i.e. the
        // layout did not fill the screen. SHORT_EDGES
        // lets the window extend under the cutout in
        // both orientations, the standard fullscreen-game
        // behaviour; portrait rendering is unchanged in
        // practice (the status bar is already hidden by
        // the immersive flags above).
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            android.view.WindowManager.LayoutParams attrs = getWindow().getAttributes();
            attrs.layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams
                            .LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(attrs);
        }
        // BUILD 9.3-diag (scope A, full-screen fill): hand
        // the window's layout to the app entirely -- the
        // decor must not fit the content inside the system
        // bars. Together with the content column's
        // neutralized fitsSystemWindows (initContentView),
        // nothing insets the content any more: the GL
        // surface and the UI extend to all four display
        // edges and InsetColoringLayout has no padding
        // strips left to paint its primary-dark bands
        // from. API 30+ only (the call does not exist
        // below); on 26-29 the immersive flags above carry
        // the layout, since the legacy visibility path
        // never reserved decor space for hidden bars.
        if (usesDecorFitsCall(android.os.Build.VERSION.SDK_INT)) {
            getWindow().setDecorFitsSystemWindows(false);
            // BUILD 9.12: hide the navigation-bar shelf too
            // (see compactTopBarHeight). Transient-by-swipe
            // keeps the bars reachable with an edge swipe
            // without reserving the bottom strip.
            android.view.WindowInsetsController controller =
                    getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController
                                .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(android.view.WindowInsets.Type.statusBars()
                        | android.view.WindowInsets.Type.navigationBars());
            }
        }
    }

    /* BUILD 9.3-diag (scope A): whether the API-30
     * setDecorFitsSystemWindows call is available.
     * Factored out for the rig. */
    public static boolean usesDecorFitsCall(int sdkInt) {
        return sdkInt >= 30;
    }

    /* BUILD 9.3-diag (scope A): strip the content column
     * of its fitsSystemWindows inset padding. The column
     * is child 0 of the InsetColoringLayout (world_view
     * .xml): the layout declares it fitsSystemWindows=
     * "true", so every insets dispatch padded it by the
     * status-bar height (portrait AND landscape top band)
     * and, since 9.2 let the window into the cutout, by
     * the cutout depth on the cutout side (the landscape
     * left band) -- and InsetColoringLayout paints exactly
     * those paddings primary-dark over the GL surface,
     * which already fills the whole window behind it.
     * Resources are frozen, so the neutralization is done
     * in code at content-view install, before the first
     * dispatch: flag off (later dispatches then leave the
     * padding alone) and any padding already applied
     * zeroed. Returns false when there is no column to
     * neutralize. Factored out for the rig. */
    public static boolean neutralizeContentInsets(android.view.ViewGroup insetsBackground) {
        if (insetsBackground == null || insetsBackground.getChildCount() == 0) {
            return false;
        }
        android.view.View column = insetsBackground.getChildAt(0);
        column.setFitsSystemWindows(false);
        if (column.getPaddingLeft() != 0 || column.getPaddingTop() != 0
                || column.getPaddingRight() != 0 || column.getPaddingBottom() != 0) {
            column.setPadding(0, 0, 0, 0);
        }
        return true;
    }

    /* BUILD 9.10-diag (chat keyboard resize, Nessa
     * 2026-12-10 20:38 MST): the 9.3 full-screen change
     * (setDecorFitsSystemWindows(false) + the content
     * column's fitsSystemWindows neutralization) removed
     * ALL inset handling from this window, IME included,
     * and the manifest declares no windowSoftInputMode
     * for WorldViewActivity -- so the keyboard overlays
     * the chat-over-3D input line and messages instead
     * of resizing the content above it (her screenshots:
     * input visible, then covered whole). ChatNewActivity
     * is a different surface and keeps its manifest
     * adjustResize. The fix restores exactly the IME
     * part by hand: an insets listener on the root pads
     * the content column's bottom by the IME inset, so
     * toolbar/drawer/chat shrink above the keyboard
     * (adjustResize semantics) while system-bar insets
     * stay ignored and the GL surface behind (a sibling
     * of the column) keeps the full screen in both
     * orientations. Insets are returned unconsumed, so
     * every other dispatch behaves as before. */
    public static int imeBottomPadding(int imeBottom) {
        return Math.max(0, imeBottom);
    }

    /* BUILD 9.12 (Nessa 2026-12-11 11:39 MST): top bar at
     * 75% of its current height, and the bottom shelf bar
     * removed. Desk: world_view.xml declares the Toolbar
     * wrap_content with minHeight ?actionBarSize (56dp in
     * portrait), so the bar's height is the theme action-bar
     * size; resources are frozen, so the 75% height is
     * applied in code. Title text (20sp -> 15sp), subtitle
     * (16sp -> 12sp), content insets and icon padding are
     * scaled to match so nothing clips; icon buttons keep a
     * 48dp-wide touch target and the full 75% bar height.
     * The "bottom shelf" is the system navigation bar: the
     * immersive flags hid the status bar (FULLSCREEN) but
     * never the navigation bar, so its translucent shelf
     * and gesture pill sat over the movement buttons at
     * the bottom edge. HIDE_NAVIGATION +
     * LAYOUT_HIDE_NAVIGATION (and, on API 30+, the
     * WindowInsetsController hide with transient-by-swipe
     * behaviour) remove it; the layout already extends
     * behind it (decorFitsSystemWindows false), so the
     * buttons are simply uncovered, and the 9.10 IME
     * insets listener is untouched. */
    public static int compactTopBarHeight(int actionBarSizePx) {
        // BUILD 9.41: implementation extracted to CompactTopBar
        // so the whole app gets the 75% bar; seam retained.
        return CompactTopBar.height(actionBarSizePx);
    }

    public static int immersiveSystemUiVisibility() {
        // IMMERSIVE_STICKY | LAYOUT_FULLSCREEN | FULLSCREEN
        // (the previous 5124) plus LAYOUT_HIDE_NAVIGATION |
        // HIDE_NAVIGATION for the bottom shelf.
        return 5124 | 512 | 2;
    }

    private void postCompactTopBar() {
        final Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        if (toolbar == null) {
            return;
        }
        toolbar.post(new Runnable() {
            @Override
            public void run() {
                applyCompactTopBar(toolbar);
            }
        });
    }

    private void applyCompactTopBar(Toolbar toolbar) {
        // BUILD 9.41: verbatim code now lives in CompactTopBar,
        // shared with every ThemedActivity action bar.
        CompactTopBar.apply(this, toolbar);
    }

    private void installImeInsets(WorldViewBinding b) {
        if (b == null || b.getRoot() == null || b.insetsBackground == null
                || b.insetsBackground.getChildCount() == 0) {
            return;
        }
        final android.view.View column = b.insetsBackground.getChildAt(0);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(
                b.getRoot(),
                new androidx.core.view.OnApplyWindowInsetsListener() {
                    @Override
                    public androidx.core.view.WindowInsetsCompat onApplyWindowInsets(
                            android.view.View v,
                            androidx.core.view.WindowInsetsCompat insets) {
                        int ime = insets.getInsets(
                                androidx.core.view.WindowInsetsCompat.Type.ime()).bottom;
                        int pad = imeBottomPadding(ime);
                        if (column.getPaddingBottom() != pad) {
                            column.setPadding(column.getPaddingLeft(),
                                    column.getPaddingTop(),
                                    column.getPaddingRight(), pad);
                        }
                        // BUILD 9.54: the chat panel is a
                        // sibling of this column, so column
                        // padding alone left a bottom-
                        // anchored panel under the keyboard.
                        // Feed the IME height into chat
                        // geometry too (bottom margin /
                        // float shift in applyChatPanelGeometry).
                        if (WorldViewActivity.this
                                .chatWindowImeBottomPx != pad) {
                            WorldViewActivity.this
                                    .chatWindowImeBottomPx = pad;
                            if (WorldViewActivity.this
                                    .chatPanelOpen) {
                                WorldViewActivity.this
                                        .applyChatPanelGeometry();
                            }
                        }
                        return insets;
                    }
                });
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyImmersiveFullscreen();
        }
    }

    public final void onVolumeButton() {
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        VolumePanelView volumePanelView = worldViewBinding.volumePanelView;
        Intrinsics.checkNotNullExpressionValue(volumePanelView, "volumePanelView");
        if (volumePanelView.getVisibility() == 0) {
            volumePanelView.setVisibility(8);
            return;
        }
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            worldViewBinding2 = worldViewBinding3;
        }
        worldViewBinding2.gesturePanelView.setVisibility(8);
        volumePanelView.refreshFromPreferences();
        volumePanelView.setVisibility(0);
    }

    public final void onGesturesButton() {
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        GesturePanelView gesturePanelView = worldViewBinding.gesturePanelView;
        Intrinsics.checkNotNullExpressionValue(gesturePanelView, "gesturePanelView");
        if (gesturePanelView.getVisibility() == 0) {
            gesturePanelView.setVisibility(8);
            return;
        }
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            worldViewBinding2 = worldViewBinding3;
        }
        worldViewBinding2.volumePanelView.setVisibility(8);
        gesturePanelView.refreshGestures();
        gesturePanelView.setVisibility(0);
    }

    private final void maybePromptParcelMusic(CurrentLocationInfo locationInfo) {
        ParcelData parcelData;
        if (locationInfo == null || (parcelData = locationInfo.getParcelDataValue()) == null) {
            return;
        }
        final String url = parcelData.getMediaURL();
        if (Strings.isNullOrEmpty(url) || Intrinsics.areEqual(url, this.lastAskedMusicUrl) || this.deniedMusicUrls.contains(url)) {
            return;
        }
        this.lastAskedMusicUrl = url;
        if (!GlobalOptions.INSTANCE.getInstance().musicEnabled || this.musicPromptShowing || isFinishing() || isDestroyed()) {
            return;
        }
        this.musicPromptShowing = true;
        final String parcelName = parcelData.getName();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Play the music stream of parcel \"" + parcelName + "\"?").setPositiveButton("Play", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda20
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WorldViewActivity.maybePromptParcelMusic$lambda$22(WorldViewActivity.this, url, parcelName, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda21
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WorldViewActivity.maybePromptParcelMusic$lambda$23(WorldViewActivity.this, url, parcelName, dialogInterface, i);
            }
        }).setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda23
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                WorldViewActivity.maybePromptParcelMusic$lambda$24(WorldViewActivity.this, dialogInterface);
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void maybePromptParcelMusic$lambda$22(WorldViewActivity this$0, String url, String parcelName, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(url, "$url");
        Intrinsics.checkNotNullParameter(parcelName, "$parcelName");
        dialogInterface.dismiss();
        this$0.onMusicPromptAnswered(url, parcelName, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void maybePromptParcelMusic$lambda$23(WorldViewActivity this$0, String url, String parcelName, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(url, "$url");
        Intrinsics.checkNotNullParameter(parcelName, "$parcelName");
        dialogInterface.dismiss();
        this$0.onMusicPromptAnswered(url, parcelName, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void maybePromptParcelMusic$lambda$24(WorldViewActivity this$0, DialogInterface it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.musicPromptShowing = false;
    }

    private final void onMusicPromptAnswered(String url, String parcelName, boolean allowed) {
        if (allowed) {
            StreamingMediaService.INSTANCE.startStreamingMediaService(this, this.userManager);
            return;
        }
        this.deniedMusicUrls.add(url);
        if (Intrinsics.areEqual((Object) StreamingMediaService.isPlayingMedia.getData(), (Object) true)) {
            Intent intent = new Intent(this, (Class<?>) StreamingMediaService.class);
            intent.setAction("com.lumiyaviewer.lumiya.ACTION_STOP_MEDIA");
            StreamingMediaService.INSTANCE.startServiceCompat(this, intent);
        }
    }

    private final void onMyAvatarState(MyAvatarState state) {
        updateObjectPanel();
    }

    private final void onPickedAvatarNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        if (Intrinsics.areEqual(chatterNameRetriever, this.pickedAvatarNameRetriever)) {
            updateObjectPanel();
        }
    }

    private final void onSelectedObjectProfile(SLObjectProfileData profileData) {
        Debug.Printf("got selected object profile: %s", profileData);
        updateObjectPanel();
        if (profileData != null) {
            SLAgentCircuit data = this.agentCircuit.getData();
            if (profileData.getIsPayable() && profileData.getPayInfo() == null && data != null) {
                UUID objectUUIDValue = profileData.getObjectUUIDValue();
                Intrinsics.checkNotNull(objectUUIDValue);
                data.DoRequestPayPrice(objectUUIDValue);
            }
        }
    }

    private final void onVoiceActiveChatter(ChatterID chatterID) {
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.voiceStatusView3d.setChatterID(chatterID);
        if (chatterID == null || this.userManager == null) {
            this.voiceChatInfo.unsubscribe();
            return;
        }
        SubscriptionData<ChatterID, VoiceChatInfo> subscriptionData = this.voiceChatInfo;
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        subscriptionData.subscribe(userManager.getVoiceChatInfo(), chatterID);
    }

    private final void onVoiceChatInfo(VoiceChatInfo info) {
    }

    public final void selectByDragPointer(int x, int y) {
        int[] location = new int[2];
        WorldViewBinding worldViewBinding = this.binding;
        WorldSurfaceView worldSurfaceView = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.dragPointerLayout.getLocationOnScreen(location);
        int i = location[0];
        WorldViewBinding worldViewBinding2 = this.binding;
        if (worldViewBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding2 = null;
        }
        int width = i + (worldViewBinding2.dragPointerView.getWidth() / 2) + x;
        int i2 = location[1];
        WorldViewBinding worldViewBinding3 = this.binding;
        if (worldViewBinding3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding3 = null;
        }
        int height = i2 + (worldViewBinding3.dragPointerView.getHeight() / 2) + y;
        int[] worldLocation = new int[2];
        WorldViewBinding worldViewBinding4 = this.binding;
        if (worldViewBinding4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding4 = null;
        }
        worldViewBinding4.worldViewHolder.getLocationOnScreen(worldLocation);
        WorldSurfaceView worldSurfaceView2 = this.mGLView;
        if (worldSurfaceView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
        } else {
            worldSurfaceView = worldSurfaceView2;
        }
        worldSurfaceView.pickObjectHover$app_debug(width - worldLocation[0], height - worldLocation[1]);
    }

    private final void selectHUDtoDisplay() {
        SLAttachmentPoint attachmentPoint;
        final ArrayList attachments = new ArrayList();
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            SLObjectAvatarInfo agentAvatar = data.getGridConnection().parcelInfo.getAgentAvatar();
            if (agentAvatar != null) {
                try {
                    for (SLObjectInfo objectInfo : agentAvatar.getTreeNode()) {
                        int attachmentID = objectInfo.getAttachmentID();
                        String strNullToEmpty = Strings.nullToEmpty(objectInfo.getName());
                        Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
                        if (!KtTextDefaults.startsWith$default(strNullToEmpty, "#", false, 2, (Object) null) && attachmentID >= 0 && attachmentID < 56 && (attachmentPoint = SLAttachmentPoint.attachmentPoints[attachmentID]) != null && attachmentPoint.getIsHUD()) {
                            attachments.add(new SelectableAttachment(objectInfo.getLocalID(), objectInfo.name));
                        }
                    }
                } catch (NoSuchElementException e) {
                    Debug.Warning(e);
                }
            }
            if (attachments.isEmpty()) {
                return;
            }
            if (attachments.size() == 1) {
                displayHUD(((SelectableAttachment) attachments.get(0)).getLocalID());
                return;
            }
            ArrayAdapter adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, attachments);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(R.string.select_hud_title);
            builder.setAdapter(adapter, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda29
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    WorldViewActivity.selectHUDtoDisplay$lambda$25(attachments, WorldViewActivity.this, dialogInterface, i);
                }
            });
            builder.create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void selectHUDtoDisplay$lambda$25(ArrayList attachments, WorldViewActivity this$0, DialogInterface dialogInterface, int which) {
        Intrinsics.checkNotNullParameter(attachments, "$attachments");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (which >= 0 && which < attachments.size()) {
            this$0.displayHUD(((SelectableAttachment) attachments.get(which)).getLocalID());
        }
    }

    private final void showObjectInfo(SLObjectInfo objectInfo) {
        UserManager manager = this.userManager;
        if (manager == null) {
            return;
        }
        if (!objectInfo.isAvatar()) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(this, ObjectDetailsFragment.class, ObjectDetailsFragment.INSTANCE.makeSelection(manager.getUserID(), objectInfo.getLocalID()));
        } else if (objectInfo instanceof SLObjectAvatarInfo) {
            DetailsActivity.INSTANCE.showEmbeddedDetails(this, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(manager.getUserID(), objectInfo.getId())));
        }
    }

    private final void startVrActivity(String vrRuntime) {
        UserManager manager = this.userManager;
        if (manager != null) {
            Intent intent = new Intent(this, (Class<?>) CardboardTransitionActivity.class);
            ActivityUtils.setActiveAgentID(intent, manager.getUserID());
            intent.putExtra(VrIntentContract.EXTRA_VR_RUNTIME, vrRuntime);
            intent.addFlags(16777216);
            startActivity(intent);
        }
        finish();
    }

    public final void startFadingButtons() {
        // BUILD 9.51 (item 4): never fade while chat is open.
        // BUILD 9.64: nor while an object popup is displayed
        // (the card is inside the fading insets background).
        if (this.chatPanelOpen || hasObjectPopupDisplayed()) {
            return;
        }
        ValueAnimator valueAnimator;
        if (this.buttonsFadeAnimator != null && (valueAnimator = this.buttonsFadeAnimator) != null) {
            valueAnimator.start();
        }
    }

    /** Build 9.55: GUI fade-out delay setting
     * (gui_fade_delay_seconds, Appearance settings),
     * persisted, default the previous 7.5s, max 10 min. */
    public static long guiFadeDelayMillis(String value) {
        double seconds;
        try {
            seconds = value != null
                    ? Double.parseDouble(value) : 7.5;
        } catch (NumberFormatException e) {
            seconds = 7.5;
        }
        if (Double.isNaN(seconds)) {
            seconds = 7.5;
        }
        seconds = Math.max(1.0, Math.min(600.0, seconds));
        return Math.round(seconds * 1000.0);
    }

    private long guiFadeDelayMillis() {
        return guiFadeDelayMillis(PreferenceManager
                .getDefaultSharedPreferences(getBaseContext())
                .getString("gui_fade_delay_seconds", "7.5"));
    }

    private final void startFadingButtonsTimer() {
        if (this.buttonsFadeTimerStarted) {
            return;
        }
        Debug.Printf("ButtonsFade: starting timer", new Object[0]);
        this.buttonsFadeTimerStarted = true;
        this.mHandler.postDelayed(getButtonsFadeTask(), guiFadeDelayMillis());
    }

    /* BUILD 9.7-diag: Reset Skeleton menu item (Nessa). Added
       programmatically after inflation: resources are frozen
       (merged-96 / stable IDs), and a non-resource item ID
       cannot collide with the 0x7f...... resource ID space.
       Overflow-only, ordered after Stop Animations. Own
       avatar only, Firestorm parity; animations keep running
       (Reset Skeleton & Animations is a separate Firestorm
       item, not commissioned here). */
    private static final int MENU_ITEM_RESET_SKELETON = 970001;

    /* BUILD 9.15: shared reset path with honest toasts.
     * Own avatar additionally broadcasts the HUD effect so
     * other viewers reset her skeleton too (Firestorm
     * self-reset); other avatars reset locally only
     * (Firestorm other-avatar menu). */
    private final void resetAvatarSkeleton(
            com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar avatar) {
        if (avatar == null) {
            Toast.makeText(this,
                    "Reset Skeleton: avatar not loaded", 0).show();
            return;
        }
        if (!avatar.resetSkeleton()) {
            Toast.makeText(this,
                    "Reset Skeleton: appearance not received yet",
                    0).show();
            return;
        }
        if (avatar.avatarObject != null
                && avatar.avatarObject.getIsMyAvatarField()) {
            SLAgentCircuit circuit = this.agentCircuit.getData();
            if (circuit != null) {
                circuit.sendResetSkeletonEffect(false);
            }
        }
        Toast.makeText(this, "Reset Skeleton", 0).show();
    }

    private final void resetOwnSkeleton() {
        WorldSurfaceView glView = this.mGLView;
        com.lumiyaviewer.lumiya.render.DrawableStore store =
                glView != null ? glView.getDrawableStore() : null;
        com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar own = null;
        if (store != null) {
            for (com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar avatar
                    : new java.util.ArrayList<>(
                            store.drawableAvatarCache.asMap().values())) {
                if (avatar != null && avatar.avatarObject != null
                        && avatar.avatarObject.getIsMyAvatarField()) {
                    own = avatar;
                    break;
                }
            }
        }
        resetAvatarSkeleton(own);
    }

    /* BUILD 9.15: the picked-avatar reset press. Resolves
     * the pick (or its wearer, for a picked attachment) to
     * the rendered avatar; a stub/over-limit avatar has no
     * drawable and gets the honest not-loaded toast. */
    private final void resetPickedSkeleton() {
        SLObjectInfo picked = this.pickedObject;
        SLObjectInfo target = picked == null ? null
                : (picked.isAvatar() ? picked
                        : picked.getAttachedTo());
        com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar avatar =
                target == null ? null
                        : com.lumiyaviewer.lumiya.render.spatial
                                .SpatialIndex.INSTANCE.getInstance()
                                .getDrawableAvatar(target);
        resetAvatarSkeleton(avatar);
    }

    /* BUILD 9.15: build the reset button into the object
     * panel right after the chat button, copying its
     * layout size/padding/background (frozen resources;
     * existing refresh icon). */
    private void setupResetSkeletonButton() {
        WorldViewBinding b = this.binding;
        if (b == null || b.objectControlsPanel == null
                || b.objectChatButton == null) {
            return;
        }
        android.widget.ImageButton chat = b.objectChatButton;
        android.widget.ImageButton button =
                new android.widget.ImageButton(this);
        if (chat.getBackground() != null) {
            button.setBackground(chat.getBackground()
                    .getConstantState() != null
                    ? chat.getBackground().getConstantState()
                            .newDrawable()
                    : chat.getBackground());
        }
        button.setImageResource(R.drawable.icon_material_refresh);
        button.setScaleType(
                android.widget.ImageView.ScaleType.FIT_CENTER);
        button.setPadding(chat.getPaddingLeft(),
                chat.getPaddingTop(), chat.getPaddingRight(),
                chat.getPaddingBottom());
        button.setContentDescription("Reset Skeleton");
        button.setFocusable(false);
        if (chat.getLayoutParams() != null) {
            button.setLayoutParams(new android.widget
                    .LinearLayout.LayoutParams(
                            chat.getLayoutParams().width,
                            chat.getLayoutParams().height));
        }
        button.setVisibility(View.GONE);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetPickedSkeleton();
            }
        });
        int chatIndex = b.objectControlsPanel.indexOfChild(chat);
        b.objectControlsPanel.addView(button,
                chatIndex >= 0 ? chatIndex + 1 : -1);
        this.resetSkeletonButton = button;
    }

    /* BUILD 9.99: build the hover panel directly under
     * the object-controls panel (its own full-width row,
     * never the bottom row): label + value over
     * [-] slider [+] [0]. At 360dp the slider keeps
     * ~200dp (360 - 16 padding - 3x48 buttons); hidden
     * it is GONE and reserves nothing. Themed from the
     * same attrs as the selection row (frozen
     * resources, code-built like the reset button). */
    private void setupHoverPanel() {
        WorldViewBinding b = this.binding;
        if (b == null || b.worldOverlaysLayout == null
                || b.objectControlsPanel == null) {
            return;
        }
        float density = getResources().getDisplayMetrics()
                .density;
        int pad = (int) (8.0f * density);
        int buttonSize = (int) (48.0f * density);
        android.widget.LinearLayout panel =
                new android.widget.LinearLayout(this);
        panel.setOrientation(
                android.widget.LinearLayout.VERTICAL);
        panel.setPadding(pad, pad / 2, pad, pad / 2);
        TypedValue bg = new TypedValue();
        if (getTheme().resolveAttribute(
                R.attr.TranslucentBackground, bg, true)) {
            if (bg.resourceId != 0) {
                panel.setBackgroundResource(bg.resourceId);
            } else {
                panel.setBackgroundColor(bg.data);
            }
        }
        int textColor = b.objectNameTextView != null
                ? b.objectNameTextView.getCurrentTextColor()
                : Color.WHITE;
        android.widget.LinearLayout labelRow =
                new android.widget.LinearLayout(this);
        labelRow.setOrientation(
                android.widget.LinearLayout.HORIZONTAL);
        TextView label = new TextView(this);
        label.setText("Hover height");
        label.setTextColor(textColor);
        labelRow.addView(label,
                new android.widget.LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT,
                        1.0f));
        TextView value = new TextView(this);
        value.setTextColor(textColor);
        labelRow.addView(value,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(labelRow,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        android.widget.LinearLayout controlRow =
                new android.widget.LinearLayout(this);
        controlRow.setOrientation(
                android.widget.LinearLayout.HORIZONTAL);
        controlRow.setGravity(android.view.Gravity
                .CENTER_VERTICAL);
        Button minus = hoverButton("-", "Hover height down",
                textColor);
        Button plus = hoverButton("+", "Hover height up",
                textColor);
        Button reset = hoverButton("0",
                "Reset hover height", textColor);
        android.widget.SeekBar seek =
                new android.widget.SeekBar(this);
        seek.setMax(HoverHeight.SLIDER_MAX);
        seek.setContentDescription("Hover height");
        controlRow.addView(minus,
                new android.widget.LinearLayout.LayoutParams(
                        buttonSize, buttonSize));
        controlRow.addView(seek,
                new android.widget.LinearLayout.LayoutParams(
                        0, buttonSize, 1.0f));
        controlRow.addView(plus,
                new android.widget.LinearLayout.LayoutParams(
                        buttonSize, buttonSize));
        controlRow.addView(reset,
                new android.widget.LinearLayout.LayoutParams(
                        buttonSize, buttonSize));
        panel.addView(controlRow,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.setVisibility(View.GONE);
        int panelIndex = b.worldOverlaysLayout
                .indexOfChild(b.objectControlsPanel);
        b.worldOverlaysLayout.addView(panel,
                panelIndex >= 0 ? panelIndex + 1 : -1,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
        this.hoverPanel = panel;
        this.hoverSeekBar = seek;
        this.hoverValueText = value;
        this.hoverMinusButton = minus;
        this.hoverPlusButton = plus;
        this.hoverResetButton = reset;
        seek.setOnSeekBarChangeListener(
                new android.widget.SeekBar
                        .OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            android.widget.SeekBar seekBar,
                            int progress, boolean fromUser) {
                        if (!fromUser
                                || WorldViewActivity.this
                                        .hoverSyncingUi) {
                            return;
                        }
                        /* Firestorm: drag live-applies,
                         * sends only on release. */
                        WorldViewActivity.this.hoverStoredZ =
                                HoverHeight.offsetFromSlider(
                                        progress);
                        WorldViewActivity.this
                                .applyHoverOffset();
                        WorldViewActivity.this
                                .syncHoverValueText();
                        WorldViewActivity.this
                                .beginCountingObjectDeselect();
                    }

                    @Override
                    public void onStartTrackingTouch(
                            android.widget.SeekBar seekBar) {
                        WorldViewActivity.this
                                .beginCountingObjectDeselect();
                    }

                    @Override
                    public void onStopTrackingTouch(
                            android.widget.SeekBar seekBar) {
                        WorldViewActivity.this
                                .commitHoverOffset();
                    }
                });
        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WorldViewActivity.this.hoverStoredZ =
                        HoverHeight.stepped(
                                WorldViewActivity.this
                                        .hoverStoredZ, -1);
                WorldViewActivity.this.commitHoverOffset();
            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WorldViewActivity.this.hoverStoredZ =
                        HoverHeight.stepped(
                                WorldViewActivity.this
                                        .hoverStoredZ, 1);
                WorldViewActivity.this.commitHoverOffset();
            }
        });
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WorldViewActivity.this.hoverStoredZ = 0.0f;
                WorldViewActivity.this.commitHoverOffset();
            }
        });
        syncHoverPanel();
    }

    private Button hoverButton(String text,
            String description, int textColor) {
        Button button = new Button(this);
        TypedValue themeValue = new TypedValue();
        if (getTheme().resolveAttribute(
                R.attr.buttonShapeMoveControl, themeValue,
                true) && themeValue.resourceId != 0) {
            button.setBackgroundResource(
                    themeValue.resourceId);
        }
        button.setText(text);
        button.setTextColor(textColor);
        button.setContentDescription(description);
        button.setFocusable(false);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setPadding(0, 0, 0, 0);
        return button;
    }

    private void syncHoverValueText() {
        if (this.hoverValueText != null) {
            this.hoverValueText.setText(String.format(
                    Locale.US, "%+.3f m", this.hoverStoredZ));
        }
    }

    /* Reflect stored value + region gate into the panel
     * controls (never visibility: updateObjectPanel
     * owns that). */
    private void syncHoverPanel() {
        if (this.hoverPanel == null) {
            return;
        }
        boolean enabled = HoverHeight.editingEnabled(
                this.hoverRegionState);
        this.hoverSyncingUi = true;
        if (this.hoverSeekBar != null) {
            this.hoverSeekBar.setProgress(
                    HoverHeight.sliderProgress(
                            this.hoverStoredZ));
            this.hoverSeekBar.setEnabled(enabled);
        }
        this.hoverSyncingUi = false;
        if (this.hoverMinusButton != null) {
            this.hoverMinusButton.setEnabled(enabled);
        }
        if (this.hoverPlusButton != null) {
            this.hoverPlusButton.setEnabled(enabled);
        }
        if (this.hoverResetButton != null) {
            this.hoverResetButton.setEnabled(enabled);
        }
        syncHoverValueText();
    }

    /* Push the effective (region-gated) offset into the
     * draw registry for the own avatar. */
    private void applyHoverOffset() {
        if (this.hoverAccount != null) {
            HoverHeight.setHoverOffset(this.hoverAccount,
                    HoverHeight.effectiveOffset(
                            this.hoverStoredZ,
                            this.hoverRegionState));
        }
    }

    /* Firestorm final commit: persist per account, apply
     * live, send to the sim. */
    private void commitHoverOffset() {
        this.hoverStoredZ = HoverHeight.clampOffset(
                this.hoverStoredZ);
        String key = HoverHeight.prefKey(this.hoverAccount);
        if (key != null) {
            PreferenceManager
                    .getDefaultSharedPreferences(this)
                    .edit().putFloat(key, this.hoverStoredZ)
                    .apply();
        }
        applyHoverOffset();
        syncHoverPanel();
        beginCountingObjectDeselect();
        sendHoverHeight();
    }

    /* AgentPreferences cap POST {hover_height: z}
     * (llvoavatarself.cpp:3441-3460). BUILD 9.100:
     * dedup marker set only on 2xx success (9.99 set
     * it before sending, so any failure -- including
     * the login send racing agent establishment --
     * poisoned that value for the circuit's life and
     * nobody else ever saw the hover change).
     * Bounded retry like UpdateAvatarAppearance;
     * empty cap URL guarded (Firestorm !url.empty()). */
    private void sendHoverHeight() {
        SLAgentCircuit circuit = this.agentCircuit.getData();
        if (circuit == null || circuit.getCaps() == null) {
            return;
        }
        final float z = HoverHeight.effectiveOffset(
                this.hoverStoredZ, this.hoverRegionState);
        if (z == this.hoverLastSentZ) {
            return;
        }
        final String url = circuit.getCaps().getCapability(
                SLCaps.SLCapability.AgentPreferences);
        if (url == null || url.isEmpty()) {
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                for (int attempt = 0; attempt < 3; attempt++) {
                    try {
                        HashMap<String, LLSDNode> update =
                                new HashMap<String, LLSDNode>();
                        update.put("hover_height",
                                new LLSDDouble(z));
                        LLSDXMLRequest.Result result =
                                new LLSDXMLRequest()
                                .performWithResult(url,
                                        new LLSDMap(update),
                                        "POST");
                        Debug.Printf("HoverHeight send z=%f"
                                + " code=%d attempt=%d",
                                z, result.code, attempt);
                        if (result.code >= 200
                                && result.code < 300) {
                            WorldViewActivity.this
                                    .hoverLastSentZ = z;
                            return;
                        }
                    } catch (Exception e) {
                        Debug.Warning(e);
                    }
                    try {
                        Thread.sleep(2000L * (attempt + 1));
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }
        }, "HoverHeightSend").start();
    }

    /* Account changed without a circuit pass (or the
     * circuit pass ran before userManager was set):
     * reload the stored offset for the current account
     * before the panel is shown or edited. */
    private void refreshHoverAccountIfNeeded() {
        UserManager manager = this.userManager;
        UUID account = manager != null
                ? manager.getUserID() : null;
        if (account == null
                || account.equals(this.hoverAccount)) {
            return;
        }
        this.hoverAccount = account;
        String key = HoverHeight.prefKey(account);
        this.hoverStoredZ = key == null ? 0.0f
                : HoverHeight.clampOffset(PreferenceManager
                        .getDefaultSharedPreferences(this)
                        .getFloat(key, 0.0f));
        applyHoverOffset();
    }

    /* World entry: load this account's stored offset,
     * apply it, send it (Firestorm sends after login),
     * and fetch the region's AvatarHoverHeightEnabled
     * feature; an explicit false zeroes the applied
     * offset and disables editing, preference kept. */
    private void onHoverCircuit(final SLAgentCircuit circuit) {
        UserManager manager = this.userManager;
        this.hoverAccount = manager != null
                ? manager.getUserID() : null;
        this.hoverRegionState = HoverHeight.REGION_UNKNOWN;
        this.hoverLastSentZ = -999.0f;
        String key = HoverHeight.prefKey(this.hoverAccount);
        this.hoverStoredZ = key == null ? 0.0f
                : HoverHeight.clampOffset(PreferenceManager
                        .getDefaultSharedPreferences(this)
                        .getFloat(key, 0.0f));
        applyHoverOffset();
        syncHoverPanel();
        /* BUILD 9.100: no synchronous login send -- it
         * raced UseCircuitCode/agent establishment.
         * Firestorm sends after login-complete and on
         * simulator-features-received; ours sends when
         * the features fetch below completes (or fails,
         * so a features outage cannot suppress hover). */
        if (circuit == null || circuit.getCaps() == null) {
            sendHoverHeight();
            return;
        }
        final String url = circuit.getCaps().getCapability(
                SLCaps.SLCapability.SimulatorFeatures);
        if (url == null || url.isEmpty()) {
            sendHoverHeight();
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    LLSDNode features = new LLSDXMLRequest()
                            .PerformRequest(url, null);
                    if (features == null || !features
                            .keyExists(
                                    "AvatarHoverHeightEnabled")) {
                        WorldViewActivity.this.mHandler.post(
                                new Runnable() {
                            @Override public void run() {
                                WorldViewActivity.this
                                        .sendHoverHeight();
                            }
                        });
                        return;
                    }
                    final boolean enabled = features.byKey(
                            "AvatarHoverHeightEnabled")
                            .asBoolean();
                    WorldViewActivity.this.mHandler.post(
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (WorldViewActivity.this
                                            .agentCircuit
                                            .getData()
                                            != circuit) {
                                        return;
                                    }
                                    WorldViewActivity.this
                                            .hoverRegionState =
                                            enabled
                                            ? HoverHeight
                                                    .REGION_ENABLED
                                            : HoverHeight
                                                    .REGION_DISABLED;
                                    WorldViewActivity.this
                                            .applyHoverOffset();
                                    WorldViewActivity.this
                                            .syncHoverPanel();
                                    /* Features known: send
                                     * now (effective value,
                                     * zero if disabled). */
                                    WorldViewActivity.this
                                            .hoverLastSentZ =
                                            -999.0f;
                                    WorldViewActivity.this
                                            .sendHoverHeight();
                                }
                            });
                } catch (Exception e) {
                    Debug.Warning(e);
                    WorldViewActivity.this.mHandler.post(
                            new Runnable() {
                        @Override public void run() {
                            WorldViewActivity.this
                                    .sendHoverHeight();
                        }
                    });
                }
            }
        }, "HoverHeightFeatures").start();
    }

    /* BUILD 9.108: Stop All Animations dispatch. Resolve
     * the control from the live circuit if the cached
     * field is stale/null (silent no-op was the reported
     * failure), and give visible feedback. */
    private final void stopAvatarAnimations() {
        SLAvatarControl sLAvatarControl = this.avatarControl;
        if (sLAvatarControl == null) {
            SLAgentCircuit circuit = this.agentCircuit.getData();
            if (circuit != null && circuit.getModules() != null) {
                sLAvatarControl = circuit.getModules()
                        .getAvatarControl();
                this.avatarControl = sLAvatarControl;
            }
        }
        if (sLAvatarControl != null) {
            sLAvatarControl.StopAvatarAnimations();
            Toast.makeText(this,
                    "Stop all animations", 0).show();
        } else {
            Toast.makeText(this,
                    "Stop all animations: not connected",
                    0).show();
        }
    }

    private final void takeScreenshot() {
        Toast.makeText(this, R.string.taking_screenshot, 0).show();
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.takeScreenshot$app_debug();
    }

    private final void touchObject(SLObjectInfo objectInfo, ObjectIntersectInfo intersectInfo) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data == null || objectInfo == null) {
            return;
        }
        if (objectInfo.isAvatar()) {
            if (objectInfo.hasTouchableChildren()) {
                TouchableObjectsFragment.Companion companion = TouchableObjectsFragment.INSTANCE;
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, TouchableObjectsFragment.class, companion.makeSelection(userManager.getUserID(), objectInfo.getId()));
                return;
            }
            return;
        }
        this.lastTouchUUID = objectInfo.getId();
        if (intersectInfo == null || !intersectInfo.intersectInfo.faceKnown) {
            data.TouchObject(objectInfo.getLocalID());
        } else {
            /* BUILD 9.32 (games touch): Position is the
             * actual pick intersection in region coords,
             * Normal/Binormal world-axis directions,
             * GrabOffset root-to-prim -- Firestorm parity.
             * Through 9.31 Position was the object origin
             * and Normal/Binormal were hardcoded, so a game
             * board reading llDetectedTouchPos placed every
             * move at the prim centre. */
            com.lumiyaviewer.lumiya.render.picking.IntersectInfo hit = intersectInfo.intersectInfo;
            float[] worldMatrix = objectInfo.getWorldMatrix();
            LLVector3 scale = objectInfo.getObjectCoords().get(1);
            float[] pos;
            float[] nor;
            float[] bin;
            if (worldMatrix != null && scale != null) {
                pos = TouchSurface.regionPosition(worldMatrix,
                        scale.getX(), scale.getY(), scale.getZ(),
                        hit.intersectPoint.getX(), hit.intersectPoint.getY(), hit.intersectPoint.getZ());
                nor = TouchSurface.worldDirection(worldMatrix,
                        scale.getX(), scale.getY(), scale.getZ(), hit.nx, hit.ny, hit.nz);
                bin = TouchSurface.worldDirection(worldMatrix,
                        scale.getX(), scale.getY(), scale.getZ(), hit.bx, hit.by, hit.bz);
            } else {
                LLVector3 absolutePosition = objectInfo.getAbsolutePosition();
                pos = new float[]{absolutePosition.getX(), absolutePosition.getY(), absolutePosition.getZ()};
                nor = new float[]{hit.nx, hit.ny, hit.nz};
                bin = new float[]{hit.bx, hit.by, hit.bz};
            }
            SLObjectInfo root = objectInfo.getRootPrim();
            LLVector3 rootPos = root.getAbsolutePosition();
            LLVector3 primPos = objectInfo.getAbsolutePosition();
            com.lumiyaviewer.lumiya.slproto.types.LLQuaternion rootRot = root.getRotation();
            float[] grab = TouchSurface.grabOffset(
                    rootPos.getX(), rootPos.getY(), rootPos.getZ(),
                    primPos.getX(), primPos.getY(), primPos.getZ(),
                    rootRot.getX(), rootRot.getY(), rootRot.getZ(), rootRot.getW());
            data.TouchObjectFace(objectInfo, hit.faceID,
                    pos[0], pos[1], pos[2], hit.u, hit.v, hit.s, hit.t,
                    nor[0], nor[1], nor[2], bin[0], bin[1], bin[2],
                    grab[0], grab[1], grab[2]);
        }
    }

    /* JADX WARN: Code duplicated, block: B:193:0x025e  */
    /* JADX WARN: Code duplicated, block: B:195:0x0261  */
    /* JADX WARN: Code duplicated, block: B:198:0x0268  */
    /* JADX WARN: Code duplicated, block: B:203:0x0276  */
    /* JADX WARN: Code duplicated, block: B:206:0x0281  */
    /* JADX WARN: Code duplicated, block: B:211:0x028d  */
    /* JADX WARN: Code duplicated, block: B:214:0x0296  */
    /* JADX WARN: Code duplicated, block: B:217:0x029e  */
    /* JADX WARN: Code duplicated, block: B:218:0x02a0  */
    /* JADX WARN: Code duplicated, block: B:221:0x02a9  */
    /* JADX WARN: Code duplicated, block: B:224:0x02b1  */
    /* JADX WARN: Code duplicated, block: B:225:0x02b3  */
    /* JADX WARN: Code duplicated, block: B:228:0x02bc  */
    /* JADX WARN: Code duplicated, block: B:235:0x02d2  */
    /* JADX WARN: Code duplicated, block: B:238:0x02d9  */
    /* JADX WARN: Code duplicated, block: B:240:0x02dd  */
    /* JADX WARN: Code duplicated, block: B:241:0x02e2  */
    /* JADX WARN: Code duplicated, block: B:243:0x02e7  */
    /* JADX WARN: Code duplicated, block: B:251:0x0316  */
    /* JADX WARN: Code duplicated, block: B:253:0x031a  */
    /* JADX WARN: Code duplicated, block: B:256:0x0325  */
    /* JADX WARN: Code duplicated, block: B:84:0x010c  */
    private final void updateObjectPanel() {
        boolean canStandUp;
        boolean canSit;
        boolean groundSitting;
        WorldViewBinding worldViewBinding;
        boolean sittingOnPicked = false;
        boolean canSitOn;
        WorldViewBinding worldViewBinding2;
        int i;
        WorldViewBinding worldViewBinding3;
        int i2;
        WorldViewBinding worldViewBinding4;
        int i3;
        WorldViewBinding worldViewBinding5;
        int i4;
        WorldViewBinding worldViewBinding6;
        int i5;
        SLObjectProfileData profile;
        String name;
        WorldViewBinding worldViewBinding7;
        ChatterNameRetriever chatterNameRetriever;
        String resolvedName;
        MyAvatarState state = this.myAvatarState.getData();
        SLAgentCircuit circuit = this.agentCircuit.getData();
        boolean hasCircuit = circuit != null;
        boolean isSitting = state != null ? state.getIsSittingValue() : false;
        boolean hasHUDs = state != null ? state.getHasHUDs() : false;
        boolean isFlying = state != null ? state.getIsFlying() : false;
        if (circuit != null) {
            SLModules modules = circuit.getModules();
            Intrinsics.checkNotNull(modules);
            canStandUp = modules.getRlvController().canStandUp();
        } else {
            canStandUp = false;
        }
        if (circuit != null) {
            SLModules modules2 = circuit.getModules();
            Intrinsics.checkNotNull(modules2);
            canSit = modules2.getRlvController().canSit();
        } else {
            canSit = false;
        }
        boolean hasPicked = this.pickedObject != null;
        // Build 7.9: the Talk button's visibility/selected state is
        // refreshed with the rest of the 3D controls (the run toggle
        // is refreshed in this same method, below).
        updateTalkButton();
        Debug.Printf("isSitting %b, isFlying %b, hasHUDs %b, isDragging %b", Boolean.valueOf(isSitting), Boolean.valueOf(isFlying), Boolean.valueOf(hasHUDs), Boolean.valueOf(this.isDragging));
        WorldViewBinding worldViewBinding8 = this.binding;
        if (worldViewBinding8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding8 = null;
        }
        worldViewBinding8.dragPointerLayout.setVisibility(this.isDragging ? 0 : 4);
        WorldViewBinding worldViewBinding9 = this.binding;
        if (worldViewBinding9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding9 = null;
        }
        worldViewBinding9.dragPointerView.setVisibility(this.isDragging ? 0 : 4);
        boolean camManual = this.camButtonEnabled && this.manualCamMode;
        boolean showMoveControls = (this.isDragging || hasPicked || (!camManual && (isSitting || !hasCircuit))) ? false : true;
        this.lastShowMoveControls = showMoveControls;
        WorldViewBinding worldViewBinding10 = this.binding;
        if (worldViewBinding10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding10 = null;
        }
        worldViewBinding10.flyButtonsLayout.setVisibility(showMoveControls ? 0 : 8);
        WorldViewBinding worldViewBinding11 = this.binding;
        if (worldViewBinding11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding11 = null;
        }
        // BUILD 9.65: GONE, not INVISIBLE -- the hidden
        // move pad (168dp) + run toggle (56dp) reserved
        // dead width in the bottom row, pushing the
        // stand button (sitting, Talk visible) and the
        // deselect button (object selected) off the
        // right edge of the screen.
        worldViewBinding11.moveButtonsLayout.setVisibility(showMoveControls ? 0 : 8);
        WorldViewBinding worldViewBinding12 = this.binding;
        if (worldViewBinding12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding12 = null;
        }
        worldViewBinding12.buttonStandUp.setVisibility((canStandUp && isSitting && !this.isDragging) ? 0 : 8);
        WorldViewBinding worldViewBindingRunToggle2 = this.binding;
        if (worldViewBindingRunToggle2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBindingRunToggle2 = null;
        }
        worldViewBindingRunToggle2.buttonRunToggle.setVisibility(showMoveControls ? 0 : 8);
        SLAvatarControl runControl = this.avatarControl;
        worldViewBindingRunToggle2.buttonRunToggle.setSelected(runControl != null && runControl.getAlwaysRun());
        if (isSitting) {
            if ((state != null ? state.getSittingOn() : 0) == 0) {
                groundSitting = true;
            } else {
                groundSitting = false;
            }
        } else {
            groundSitting = false;
        }
        WorldViewBinding worldViewBinding13 = this.binding;
        if (worldViewBinding13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding13 = null;
        }
        worldViewBinding13.buttonGroundSit.setVisibility((!hasCircuit || this.isDragging || (!groundSitting && (!canSit || isSitting))) ? 8 : 0);
        // BUILD 9.3-diag (scope E): the Deselect button
        // tracks selection state in this same pass, so it
        // appears and disappears with the pick however the
        // pick was made or cleared (tap routes, the
        // deselect timer, this button itself).
        if (this.deselectButton != null) {
            this.deselectButton.setVisibility(
                    deselectButtonVisible(hasPicked, hasCircuit, this.isDragging)
                            ? 0 : 8);
        }
        /* BUILD 9.158: Edit button only for a rezzed
         * (placed, non-attachment) object pick, and
         * never while an edit session is already open
         * (the edit panel replaces the object panel). */
        if (this.editObjectButton9158 != null) {
            SLObjectInfo editPick = this.pickedObject;
            boolean canEdit9158 = editPick != null
                    && hasCircuit && !this.isDragging
                    && !com.lumiyaviewer.lumiya.render
                            .ObjectEdit9158.active9158
                    && com.lumiyaviewer.lumiya.render
                            .ObjectEdit9158.eligible9158(
                            editPick.isAvatar(),
                            editPick.getIsAttachment(),
                            editPick.getAttachedTo() != null,
                            editPick.getRootPrim()
                                    .getLocalID());
            this.editObjectButton9158.setVisibility(
                    canEdit9158 ? 0 : 8);
        }
        if (groundSitting) {
            WorldViewBinding worldViewBinding14 = this.binding;
            if (worldViewBinding14 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding14 = null;
            }
            worldViewBinding14.buttonGroundSit.setImageResource(R.drawable.icon_material_eject);
            WorldViewBinding worldViewBinding15 = this.binding;
            if (worldViewBinding15 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding15 = null;
            }
            worldViewBinding15.buttonGroundSit.setContentDescription(getString(R.string.description_stand_up));
        } else {
            WorldViewBinding worldViewBinding16 = this.binding;
            if (worldViewBinding16 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding16 = null;
            }
            worldViewBinding16.buttonGroundSit.setImageResource(R.drawable.icon_material_sit);
            WorldViewBinding worldViewBinding17 = this.binding;
            if (worldViewBinding17 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding17 = null;
            }
            worldViewBinding17.buttonGroundSit.setContentDescription(getString(R.string.description_ground_sit));
        }
        WorldViewBinding worldViewBinding18 = this.binding;
        if (worldViewBinding18 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding18 = null;
        }
        worldViewBinding18.buttonHud.setVisibility((hasHUDs && !this.isDragging && hasCircuit) ? 0 : 8);
        WorldViewBinding worldViewBinding19 = this.binding;
        if (worldViewBinding19 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding19 = null;
        }
        worldViewBinding19.buttonFlyDownward.setVisibility(((isFlying && hasCircuit) || camManual) ? 0 : 8);
        WorldViewBinding worldViewBinding20 = this.binding;
        if (worldViewBinding20 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding20 = null;
        }
        worldViewBinding20.buttonStopFlying.setVisibility((isFlying && hasCircuit && !camManual) ? 0 : 8);
        WorldViewBinding worldViewBinding21 = this.binding;
        if (worldViewBinding21 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding21 = null;
        }
        worldViewBinding21.buttonCamOn.setVisibility((!this.camButtonEnabled || this.manualCamMode || this.isDragging || hasPicked) ? 8 : 0);
        WorldViewBinding worldViewBinding22 = this.binding;
        if (worldViewBinding22 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding22 = null;
        }
        worldViewBinding22.buttonCamOff.setVisibility((!this.camButtonEnabled || !this.manualCamMode || this.isDragging || hasPicked) ? 8 : 0);
        WorldViewBinding worldViewBindingCamSave = this.binding;
        if (worldViewBindingCamSave == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBindingCamSave = null;
        }
        worldViewBindingCamSave.buttonCamSave.setVisibility((!this.camButtonEnabled || !this.manualCamMode || this.isDragging || hasPicked) ? 8 : 0);
        WorldViewBinding worldViewBindingCamReset = this.binding;
        if (worldViewBindingCamReset == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBindingCamReset = null;
        }
        worldViewBindingCamReset.buttonCamReset.setVisibility((!this.camButtonEnabled || !this.manualCamMode || this.isDragging || hasPicked) ? 8 : 0);
        View camPhotoButton = findViewById(R.id.button_cam_photo); // BUILD 9.123
        if (camPhotoButton != null) {
            camPhotoButton.setVisibility(ScreenshotHud.photoButtonVisible(
                    this.camButtonEnabled, this.manualCamMode,
                    this.isDragging, hasPicked, this.photoMode) ? 0 : 8);
        }
        SLObjectInfo picked = this.pickedObject;
        if (picked == null || !hasCircuit) {
            WorldViewBinding worldViewBinding23 = this.binding;
            if (worldViewBinding23 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding = null;
            } else {
                worldViewBinding = worldViewBinding23;
            }
            worldViewBinding.objectControlsPanel.setVisibility(8);
            if (this.hoverPanel != null) {
                this.hoverPanel.setVisibility(8);
            }
            // BUILD 9.51 (item 4): gating re-applied even on
            // the no-pick early return.
            applyOverlayGating();
            return;
        }
        WorldViewBinding worldViewBinding24 = this.binding;
        if (worldViewBinding24 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding24 = null;
        }
        worldViewBinding24.objectControlsPanel.setVisibility(
                com.lumiyaviewer.lumiya.render
                        .ObjectEdit9158.active9158 ? 8 : 0);
        boolean touchable = picked.isTouchable();
        boolean isAvatar = picked.isAvatar();
        if (isAvatar) {
            touchable |= picked.hasTouchableChildren();
        }
        WorldViewBinding worldViewBinding25 = this.binding;
        if (worldViewBinding25 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding25 = null;
        }
        worldViewBinding25.objectTouchButton.setVisibility(touchable ? 0 : 8);
        if (isSitting && state != null && picked.getLocalID() == state.getSittingOn()) {
            sittingOnPicked = true;
        }
        canSitOn = !isAvatar && !sittingOnPicked;
        if (isAvatar) {
            sittingOnPicked = false;
        }
        {
            worldViewBinding2 = this.binding;
            if (worldViewBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding2 = null;
            }
            ImageButton imageButton = worldViewBinding2.objectSitButton;
            if (!canSitOn || !canSit) {
                i = 8;
            } else {
                i = 0;
            }
            imageButton.setVisibility(i);
            worldViewBinding3 = this.binding;
            if (worldViewBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding3 = null;
            }
            ImageButton imageButton2 = worldViewBinding3.objectStandButton;
            if (!sittingOnPicked || !canStandUp) {
                i2 = 8;
            } else {
                i2 = 0;
            }
            imageButton2.setVisibility(i2);
            worldViewBinding4 = this.binding;
            if (worldViewBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding4 = null;
            }
            ImageButton imageButton3 = worldViewBinding4.objectChatButton;
            if (isAvatar) {
                i3 = 0;
            } else {
                i3 = 8;
            }
            imageButton3.setVisibility(i3);
            // BUILD 9.15: reset button shows for a picked
            // avatar or a picked attachment of one.
            if (this.resetSkeletonButton != null) {
                boolean wornByAvatar = !isAvatar
                        && picked.getAttachedTo() != null;
                this.resetSkeletonButton.setVisibility(
                        (isAvatar || wornByAvatar) ? 0 : 8);
            }
            worldViewBinding5 = this.binding;
            if (worldViewBinding5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding5 = null;
            }
            ImageView imageView = worldViewBinding5.avatarIconView;
            if (isAvatar) {
                i4 = 0;
            } else {
                i4 = 8;
            }
            imageView.setVisibility(i4);
            worldViewBinding6 = this.binding;
            if (worldViewBinding6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding6 = null;
            }
            ImageButton imageButton4 = worldViewBinding6.objectPayButton;
            if (!picked.isPayable() && picked.getSaleType() == 0) {
                i5 = 8;
            } else {
                i5 = 0;
            }
            imageButton4.setVisibility(i5);
            WorldViewBinding worldViewBindingInv = this.binding;
            if (worldViewBindingInv == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBindingInv = null;
            }
            UserManager userManagerInv = this.userManager;
            worldViewBindingInv.objectInventoryButton.setVisibility(isOwnAvatarOrWornItem(picked, userManagerInv != null ? userManagerInv.getUserID() : null) ? 0 : 8);
            /* BUILD 9.99: hover panel, own avatar (or worn
             * item) only, GONE otherwise -- never
             * INVISIBLE, so it reserves no layout space
             * (9.65 fence). */
            if (this.hoverPanel != null) {
                boolean showHover = HoverHeight.panelVisible(
                        true, true, this.isDragging,
                        isOwnAvatarOrWornItem(picked,
                                userManagerInv != null
                                        ? userManagerInv
                                                .getUserID()
                                        : null));
                if (showHover) {
                    refreshHoverAccountIfNeeded();
                    syncHoverPanel();
                }
                this.hoverPanel.setVisibility(
                        showHover ? 0 : 8);
            }
            if (isAvatar) {
                chatterNameRetriever = this.pickedAvatarNameRetriever;
                if (chatterNameRetriever != null) {
                    resolvedName = chatterNameRetriever.getResolvedName();
                } else {
                    resolvedName = null;
                }
                name = resolvedName;
            } else {
                profile = this.selectedObjectProfile.getData();
                if (profile != null && Objects.equal(profile.getObjectUUIDValue(), picked.getId())) {
                    name = profile.name().orNull();
                } else {
                    name = null;
                }
                if (name == null) {
                    name = picked.name;
                }
            }
            if (name == null) {
                name = getString(R.string.object_name_loading);
            }
            worldViewBinding7 = this.binding;
            if (worldViewBinding7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding7 = null;
            }
            worldViewBinding7.objectNameTextView.setText(name);
        }
        // BUILD 9.51 (item 4): owner re-apply (see
        // applyOverlayGating).
        applyOverlayGating();
    }

    private final void updateSimTimeOverride() {
        if (this.mGLView != null) {
            GlobalOptions globalOptions = GlobalOptions.INSTANCE.getInstance();
            WorldSurfaceView worldSurfaceView = this.mGLView;
            if (worldSurfaceView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mGLView");
                worldSurfaceView = null;
            }
            worldSurfaceView.setForcedTime$app_debug(globalOptions.getForceDaylightTime(), globalOptions.getForceDaylightHour());
        }
    }

    private final void updateSplitScreenLayout() {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.details);
        Debug.Printf("updateSplitScreenLayout: isSplitScreen now %b details has %b detached %b", Boolean.valueOf(this.isSplitScreen), Boolean.valueOf(fragment != null), Boolean.valueOf(fragment != null ? fragment.isDetached() : false));
        WorldViewBinding worldViewBinding = null;
        if (fragment == null || fragment.isDetached()) {
            WorldViewBinding worldViewBinding2 = this.binding;
            if (worldViewBinding2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding2 = null;
            }
            worldViewBinding2.worldOverlaysContainer.setVisibility(0);
        } else {
            WorldViewBinding worldViewBinding3 = this.binding;
            if (worldViewBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding3 = null;
            }
            worldViewBinding3.details.setVisibility(0);
            WorldViewBinding worldViewBinding4 = this.binding;
            if (worldViewBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding4 = null;
            }
            worldViewBinding4.worldOverlaysContainer.setVisibility(this.isSplitScreen ? 0 : 8);
        }
        WorldViewBinding worldViewBinding5 = this.binding;
        if (worldViewBinding5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            worldViewBinding = worldViewBinding5;
        }
        worldViewBinding.objectPopupLeftSpacer.setVisibility(this.isSplitScreen ? 0 : 8);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        Intrinsics.checkNotNullParameter(keyEvent, "keyEvent");
        if (this.photoMode && keyEvent.getKeyCode() == KeyEvent.KEYCODE_BACK) { // BUILD 9.123
            if (keyEvent.getAction() == KeyEvent.ACTION_UP) {
                exitScreenshotHud();
            }
            return true;
        }
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        if (worldViewBinding.details.getVisibility() == 0) {
            return super.dispatchKeyEvent(keyEvent);
        }
        SLAvatarControl control = this.avatarControl;
        switch (keyEvent.getKeyCode()) {
            case 19:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.StopAgentMotion();
                        }
                    } else {
                        control.stopCamming();
                        control.StartAgentMotion(2);
                    }
                }
                break;
            case 20:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.StopAgentMotion();
                        }
                    } else {
                        control.stopCamming();
                        control.StartAgentMotion(4);
                    }
                }
                break;
            case 21:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.stopTurning();
                        }
                    } else {
                        control.startTurning(50.0f);
                    }
                }
                break;
            case 22:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.stopTurning();
                        }
                    } else {
                        control.startTurning(-50.0f);
                    }
                }
                break;
            case 92:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.StopAgentMotion();
                        }
                    } else {
                        control.stopCamming();
                        control.StartAgentMotion(8);
                    }
                }
                break;
            case 93:
                if (control != null) {
                    if (keyEvent.getAction() != 0) {
                        if (keyEvent.getAction() == 1) {
                            control.StopAgentMotion();
                        }
                    } else {
                        control.stopCamming();
                        control.StartAgentMotion(16);
                    }
                }
                break;
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    @EventHandler
    public final void handleBakingProgressEvent(SLBakingProgressEvent bakingProgressEvent) {
        Intrinsics.checkNotNullParameter(bakingProgressEvent, "bakingProgressEvent");
        if (bakingProgressEvent.first) {
            Toast.makeText(this, "Updating avatar appearance...", 0).show();
        }
    }

    public final void handleChatEvent(ActiveChattersManager.ChatMessageEvent chatMessageEvent) {
        FadingTextViewLog fadingTextViewLog;
        Intrinsics.checkNotNullParameter(chatMessageEvent, "chatMessageEvent");
        if (!this.chatOver3D || detailsVisible() || this.chatPanelOpen || this.userManager == null || this.fadingTextViewLog == null || (fadingTextViewLog = this.fadingTextViewLog) == null) {
            return;
        }
        fadingTextViewLog.handleChatEvent(chatMessageEvent);
    }

    /* BUILD 9.1-diag (touch model): the single-tap routing
     * decision, factored pure so the rig grades the table.
     * A tap interacts only with an OBJECT pick; an avatar
     * pick (another avatar or her own -- hold-to-interact
     * is unchanged for both) and a miss both resolve to
     * the pre-9.1 tap outcome, deselect. */
    public static boolean tapPickShouldInteract(ObjectIntersectInfo info) {
        return info != null && info.objInfo != null && !info.objInfo.isAvatar();
    }

    /* BUILD 9.1-diag (touch model): a single-tap pick
     * result (WorldSurfaceView handler message 6; null =
     * the tap hit nothing). Object picks take the full
     * handlePickedObject path -- the identical end state
     * the long-press object path produces, media hook
     * included, so an unfocused media face's tap focuses
     * it per first_click_interact. Avatar picks and misses
     * take handlePickedObject(null): exactly what a single
     * tap did through 9.0. Long-press is untouched. */
    public final void handleTapPickResult(ObjectIntersectInfo info) {
        if (tapPickShouldInteract(info)) {
            boolean mediaFace = handlePickedObject(info);
            /* BUILD 9.32 (games touch): a single tap now
             * actually TOUCHES a touchable object -- through
             * 9.31 the tap only selected it and the script
             * touch fired solely from the object panel's
             * Touch button, at the stale selection point, so
             * a Go board could never receive the tapped
             * intersection. Media faces never generate
             * script touch (Firestorm media swallow);
             * avatars keep hold-to-interact. */
            if (TouchSurface.tapShouldTouch(info.objInfo.isAvatar(),
                    mediaFace, info.objInfo.isTouchable(),
                    info.objInfo.getRootPrim().isTouchable())) {
                touchObject(info.objInfo, info);
            }
        } else {
            handlePickedObject(null);
        }
    }

    public final boolean handlePickedObject(ObjectIntersectInfo objectIntersectInfo) {
        /* BUILD 9.158: a pick change away from the edit
         * target (including the deselect routes) ends
         * the edit session first; Done ends it itself
         * before clearing the pick, so this is a no-op
         * there. */
        if (com.lumiyaviewer.lumiya.render
                .ObjectEdit9158.active9158
                && (objectIntersectInfo == null
                        || objectIntersectInfo.objInfo
                                == null
                        || objectIntersectInfo.objInfo
                                .getRootPrim()
                                != this.editTarget9158)) {
            endObjectEdit9158(false);
        }
        this.pickedIntersectInfo = objectIntersectInfo;
        WorldSurfaceView worldSurfaceView = null;
        this.pickedObject = objectIntersectInfo != null ? objectIntersectInfo.objInfo : null;
        /* BUILD 9.106: selected-object texture boost --
         * the picked linkset's textures jump the fetch
         * queue instead of competing with the region. */
        if (this.pickedObject != null) {
            com.lumiyaviewer.lumiya.res.textures
                    .TexturePriorityHints.noteSelectedObject(
                            this.pickedObject.getRootPrim());
        }
        // BUILD 8.0-diag (web media, Phase 1): taps on media
        // faces reach the media manager here. Selection
        // behaviour below is unchanged; the manager answers
        // only for faces it has bound.
        // BUILD 8.1-diag (Phase 2): the hook now also reports
        // non-media picks so media focus can be released; a
        // null pick (the deselect timer) is NOT a tap and
        // leaves focus alone.
        boolean mediaFace = false;
        if (objectIntersectInfo != null && objectIntersectInfo.objInfo != null
                && !objectIntersectInfo.objInfo.isAvatar()
                && objectIntersectInfo.intersectInfo != null
                && objectIntersectInfo.intersectInfo.faceKnown) {
            mediaFace = MediaSurfaceManager.INSTANCE.onFaceTapped(
                    objectIntersectInfo.objInfo,
                    objectIntersectInfo.intersectInfo.faceID,
                    objectIntersectInfo.intersectInfo.u,
                    objectIntersectInfo.intersectInfo.v);
        }
        if (!mediaFace && objectIntersectInfo != null
                && objectIntersectInfo.objInfo != null) {
            MediaSurfaceManager.INSTANCE.onNonMediaPicked();
        }
        SLObjectInfo picked = this.pickedObject;
        if (picked != null) {
            if (picked.isAvatar()) {
                ChatterID.Companion companion = ChatterID.INSTANCE;
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                ChatterID.ChatterIDUser userChatterID = companion.getUserChatterID(userManager.getUserID(), picked.getId());
                ChatterNameRetriever chatterNameRetriever = this.pickedAvatarNameRetriever;
                if (!Objects.equal(chatterNameRetriever != null ? chatterNameRetriever.getChatterID() : null, userChatterID)) {
                    if (this.pickedAvatarNameRetriever != null) {
                        ChatterNameRetriever chatterNameRetriever2 = this.pickedAvatarNameRetriever;
                        if (chatterNameRetriever2 != null) {
                            chatterNameRetriever2.dispose();
                        }
                        this.pickedAvatarNameRetriever = null;
                    }
                    this.pickedAvatarNameRetriever = new ChatterNameRetriever(userChatterID, new ChatterNameRetriever.OnChatterNameUpdated() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda30
                        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
                        public final void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever3) {
                            WorldViewActivity.handlePickedObject$lambda$26(WorldViewActivity.this, chatterNameRetriever3);
                        }
                    }, UIThreadExecutor.INSTANCE.getInstance(), false, 8, null);
                }
            } else {
                Debug.Printf("ObjectPick: picked object %d", Integer.valueOf(picked.getLocalID()));
                SubscriptionData<Integer, SLObjectProfileData> subscriptionData = this.selectedObjectProfile;
                UserManager userManager2 = this.userManager;
                Intrinsics.checkNotNull(userManager2);
                subscriptionData.subscribe(userManager2.getObjectsManager().getObjectProfile(), Integer.valueOf(picked.getLocalID()));
            }
            updateObjectPanel();
            beginCountingObjectDeselect();
        } else {
            this.selectedObjectProfile.unsubscribe();
            if (this.pickedAvatarNameRetriever != null) {
                ChatterNameRetriever chatterNameRetriever3 = this.pickedAvatarNameRetriever;
                if (chatterNameRetriever3 != null) {
                    chatterNameRetriever3.dispose();
                }
                this.pickedAvatarNameRetriever = null;
            }
        }
        WorldSurfaceView worldSurfaceView2 = this.mGLView;
        if (worldSurfaceView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
        } else {
            worldSurfaceView = worldSurfaceView2;
        }
        // BUILD 9.1-diag (media selection removal): the
        // picked-object highlight paints every face of the
        // picked object flat translucent red, which covers
        // a media page end to end. For a media-bearing
        // object the highlight is suppressed -- selection
        // state, the object panel and the deselect timer
        // above are unchanged; only the red overlay is not
        // handed to the renderer. Non-media objects keep
        // the highlight exactly as before.
        SLObjectInfo highlightObject = this.pickedObject;
        if (highlightObject != null
                && MediaSurfaceManager.INSTANCE.shouldSuppressPickedHighlight(highlightObject)) {
            highlightObject = null;
        }
        worldSurfaceView.setDrawPickedObject$app_debug(highlightObject);
        updateObjectPanel();
        return mediaFace;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handlePickedObject$lambda$26(WorldViewActivity this$0, ChatterNameRetriever retriever) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(retriever, "retriever");
        this$0.onPickedAvatarNameUpdated(retriever);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean isRootDetailsFragment(Class<? extends Fragment> cls) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        return Intrinsics.areEqual(cls, ContactsFragment.class) || Intrinsics.areEqual(cls, ChatFragment.class) || Intrinsics.areEqual(cls, ObjectDetailsFragment.class) || Intrinsics.areEqual(cls, OutfitsFragment.class) || Intrinsics.areEqual(cls, UserProfileFragment.class);
    }

    @Override // com.lumiyaviewer.lumiya.ui.ThemeMapper
    public int mapThemeResourceId(int resourceId) {
        /* BUILD 9.48: every theme maps to its own
         * NoActionBar variant; the old default collapsed
         * new themes to the blue world theme. */
        switch (resourceId) {
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Midnight:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Midnight_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Blue:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Blue_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Warm:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Warm_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Teal:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Teal_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_LightSoft:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_LightSoft_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_PinkSoft:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_PinkSoft_NoActionBar;
            case com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Grey:
            default:
                return com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Grey_NoActionBar;
        }
    }

    public final void moveTouchEvent(int mask, MotionEvent motionEvent) {
        float f;
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        SLAvatarControl control = this.avatarControl;
        if (control == null) {
            return;
        }
        if (motionEvent.getAction() != 0) {
            // BUILD 9.51 (item 4): ACTION_CANCEL (3) stops
            // motion exactly like ACTION_UP -- a button gated
            // mid-press may never deliver its UP.
            if (motionEvent.getAction() == 1
                    || motionEvent.getAction() == 3) {
                if (this.manualCamMode && this.camButtonEnabled) {
                    control.stopCameraManualControl();
                    return;
                } else {
                    control.StopAgentMotion();
                    return;
                }
            }
            return;
        }
        if (this.manualCamMode && this.camButtonEnabled) {
            float f2 = -1.0f;
            if ((mask & 16) != 0) {
                f = -1.0f;
            } else {
                f = (mask & 8) != 0 ? 1.0f : 0.0f;
            }
            float f3 = (mask & 2) != 0 ? 1.0f : 0.0f;
            if ((mask & 4) != 0) {
                f3 = -1.0f;
            }
            if ((mask & 64) == 0) {
                f2 = (mask & 32) == 0 ? 0.0f : 1.0f;
            }
            control.startCameraManualControl(0.0f, f3, f, f2);
            return;
        }
        control.stopCamming();
        control.StartAgentMotion(mask);
        if ((mask & 8) == 0 && (mask & 16) == 0) {
            return;
        }
        updateObjectPanel();
    }

    public final void onCamOffButton() {
        if (this.camButtonEnabled) {
            this.manualCamMode = false;
            SLAvatarControl sLAvatarControl = this.avatarControl;
            if (sLAvatarControl != null) {
                sLAvatarControl.setCameraManualControl(false);
                // BUILD 44 (released as build 35): on exit, adopt the
                // saved offset when one exists, so the follow camera
                // keeps the framing Save captured. With no saved
                // offset nothing is applied -- the exit is stock.
                float[] savedCameraOffset = CameraSavedOffset.loadDefault();
                if (savedCameraOffset != null) {
                    sLAvatarControl.setCameraOffset(savedCameraOffset[0], savedCameraOffset[1], savedCameraOffset[2]);
                }
            }
            updateObjectPanel();
        }
    }

    public final void onCamOnButton() {
        if (this.camButtonEnabled) {
            this.manualCamMode = true;
            SLAvatarControl sLAvatarControl = this.avatarControl;
            if (sLAvatarControl != null) {
                // BUILD 44 (released as build 35): entering camera
                // mode starts from the saved offset when one exists.
                float[] savedCameraOffset = CameraSavedOffset.loadDefault();
                if (savedCameraOffset != null) {
                    sLAvatarControl.setCameraOffset(savedCameraOffset[0], savedCameraOffset[1], savedCameraOffset[2]);
                }
                sLAvatarControl.setCameraManualControl(true);
            }
            updateObjectPanel();
        }
    }


    /* BUILD 9.123: screenshot photo mode (Nessa). The
     * photo-icon button appears on the left side,
     * centred vertically (BUILD 9.124; beside Save/Reset
     * in 9.123), when camera mode is on; pressing it
     * removes all other
     * icons and opens the screenshot HUD -- tools at the
     * top (close, framing grid) and bottom (Save locally,
     * shutter, Upload). After the shot the user is asked
     * whether to save locally or upload, unless a bottom
     * destination was preselected. The capture itself is
     * the existing GL-surface screenshot, so no UI is in
     * the image. Centre of the HUD stays touch-open so
     * camera framing drags still work. */
    private void setupScreenshotHud() {
        // BUILD 9.124: never inherit a stale name-tag
        // gate from a destroyed activity instance.
        ScreenshotHud.setNameTagsHiddenForPhoto(false);
        View photo = findViewById(R.id.button_cam_photo);
        if (photo != null) {
            photo.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    enterScreenshotHud();
                }
            });
        }
        View close = findViewById(R.id.screenshot_close);
        if (close != null) {
            close.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    exitScreenshotHud();
                }
            });
        }
        View gridToggle = findViewById(R.id.screenshot_grid_toggle);
        if (gridToggle != null) {
            gridToggle.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    View grid = findViewById(R.id.screenshot_grid);
                    if (grid != null) {
                        grid.setVisibility(grid.getVisibility()
                                == View.VISIBLE
                                ? View.GONE : View.VISIBLE);
                    }
                }
            });
        }
        View namesToggle = findViewById(
                R.id.screenshot_nametags_toggle);
        if (namesToggle != null) {
            namesToggle.setOnClickListener(
                    new View.OnClickListener() {
                @Override public void onClick(View v) {
                    photoShowNameTags = !photoShowNameTags;
                    syncPhotoNameTags();
                }
            });
        }
        View shutter = findViewById(R.id.screenshot_shutter);
        if (shutter != null) {
            shutter.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    photoCapturePending = true;
                    takeScreenshot();
                }
            });
        }
        View save = findViewById(R.id.screenshot_save_local);
        if (save != null) {
            save.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    photoDestination = ScreenshotHud.toggleDestination(
                            photoDestination,
                            ScreenshotHud.DEST_SAVE_LOCAL);
                    syncPhotoDestination();
                }
            });
        }
        View upload = findViewById(R.id.screenshot_upload);
        if (upload != null) {
            upload.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    photoDestination = ScreenshotHud.toggleDestination(
                            photoDestination,
                            ScreenshotHud.DEST_UPLOAD);
                    syncPhotoDestination();
                }
            });
        }
    }

    /* BUILD 9.124: name tags default hidden in photo
     * mode; Names toggle in the top tools shows them.
     * Dimmed toggle = name tags hidden. */
    private void syncPhotoNameTags() {
        ScreenshotHud.setNameTagsHiddenForPhoto(
                ScreenshotHud.nameTagsHidden(
                        this.photoMode,
                        this.photoShowNameTags));
        View namesToggle = findViewById(
                R.id.screenshot_nametags_toggle);
        if (namesToggle != null) {
            namesToggle.setAlpha(
                    this.photoShowNameTags ? 1.0f : 0.45f);
        }
    }

    private void syncPhotoDestination() {
        View save = findViewById(R.id.screenshot_save_local);
        View upload = findViewById(R.id.screenshot_upload);
        if (save != null) {
            save.setAlpha(photoDestination
                    == ScreenshotHud.DEST_UPLOAD ? 0.45f : 1.0f);
        }
        if (upload != null) {
            upload.setAlpha(photoDestination
                    == ScreenshotHud.DEST_SAVE_LOCAL ? 0.45f : 1.0f);
        }
    }

    private void enterScreenshotHud() {
        if (this.photoMode) {
            return;
        }
        WorldViewBinding b = this.binding;
        if (b == null) {
            return;
        }
        this.photoMode = true;
        this.photoDestination = ScreenshotHud.DEST_ASK;
        this.photoShowNameTags = false;
        syncPhotoDestination();
        syncPhotoNameTags();
        /* Remove all other icons: toolbar, world overlays
         * (object/top/bottom buttons, chat overlay, panels),
         * details, object popups, chat panel, FPS overlay.
         * Prior visibilities are restored exactly on exit. */
        this.photoSavedToolbarVis = b.toolbar.getVisibility();
        this.photoSavedOverlaysVis = b.worldOverlaysLayout.getVisibility();
        this.photoSavedChatVis = b.chatPanelView.getVisibility();
        this.photoSavedDetailsVis = b.details.getVisibility();
        this.photoSavedPopupsVis = b.objectPopupsContainer.getVisibility();
        b.toolbar.setVisibility(View.GONE);
        b.worldOverlaysLayout.setVisibility(View.GONE);
        b.chatPanelView.setVisibility(View.GONE);
        b.details.setVisibility(View.GONE);
        b.objectPopupsContainer.setVisibility(View.GONE);
        if (this.fpsOverlay != null) {
            this.fpsOverlay.setEnabledVisible(false);
        }
        if (this.ramOverlay9188 != null) {
            this.ramOverlay9188
                    .setEnabledVisible(false);
        }
        View hud = findViewById(R.id.screenshot_hud);
        if (hud != null) {
            hud.setVisibility(View.VISIBLE);
        }
        updateObjectPanel();
    }

    private void exitScreenshotHud() {
        if (!this.photoMode) {
            return;
        }
        this.photoMode = false;
        this.photoCapturePending = false;
        // BUILD 9.124: restore name tags exactly.
        this.photoShowNameTags = false;
        syncPhotoNameTags();
        View hud = findViewById(R.id.screenshot_hud);
        if (hud != null) {
            hud.setVisibility(View.GONE);
        }
        WorldViewBinding b = this.binding;
        if (b != null) {
            b.toolbar.setVisibility(this.photoSavedToolbarVis);
            b.worldOverlaysLayout.setVisibility(
                    this.photoSavedOverlaysVis);
            b.chatPanelView.setVisibility(this.photoSavedChatVis);
            b.details.setVisibility(this.photoSavedDetailsVis);
            b.objectPopupsContainer.setVisibility(
                    this.photoSavedPopupsVis);
        }
        if (this.fpsOverlay != null) {
            this.fpsOverlay.setEnabledVisible(FpsOverlay.isEnabled(
                    PreferenceManager
                            .getDefaultSharedPreferences(this)));
        }
        if (this.ramOverlay9188 != null) {
            this.ramOverlay9188.setEnabledVisible(
                    RamOverlay.isEnabled(
                            PreferenceManager
                                    .getDefaultSharedPreferences(
                                            this)));
        }
        updateObjectPanel();
    }

    private void onPhotoCaptured(final Bitmap bitmap) {
        if (this.photoDestination
                == ScreenshotHud.DEST_SAVE_LOCAL) {
            savePhotoLocally(bitmap);
            return;
        }
        if (this.photoDestination == ScreenshotHud.DEST_UPLOAD) {
            confirmPhotoUpload(bitmap);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.photo_ask_title)
                .setMessage(R.string.photo_ask_message)
                .setPositiveButton(R.string.photo_save_locally,
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    DialogInterface d, int w) {
                                savePhotoLocally(bitmap);
                            }
                        })
                .setNegativeButton(R.string.photo_upload,
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    DialogInterface d, int w) {
                                confirmPhotoUpload(bitmap);
                            }
                        })
                .setNeutralButton(android.R.string.cancel, null)
                .show();
    }

    /* Save to Pictures/Lumiya via MediaStore on API 29+
     * (no permission), app-specific Pictures below that.
     * Off the UI thread; toast reports the location. */
    private void savePhotoLocally(final Bitmap bitmap) {
        final String stamp = new SimpleDateFormat(
                "yyyy-MM-dd-HHmmss", Locale.US).format(new Date());
        new Thread(new Runnable() {
            @Override public void run() {
                String result = null;
                try {
                    String name = ScreenshotHud.localFileName(stamp);
                    if (android.os.Build.VERSION.SDK_INT >= 29) {
                        android.content.ContentValues values =
                                new android.content.ContentValues();
                        values.put(android.provider.MediaStore
                                .Images.Media.DISPLAY_NAME, name);
                        values.put(android.provider.MediaStore
                                .Images.Media.MIME_TYPE, "image/jpeg");
                        values.put(android.provider.MediaStore
                                .Images.Media.RELATIVE_PATH,
                                android.os.Environment
                                        .DIRECTORY_PICTURES
                                        + "/Lumiya");
                        values.put(android.provider.MediaStore
                                .Images.Media.IS_PENDING, 1);
                        Uri uri = getContentResolver().insert(
                                android.provider.MediaStore.Images
                                        .Media.EXTERNAL_CONTENT_URI,
                                values);
                        if (uri != null) {
                            java.io.OutputStream out =
                                    getContentResolver()
                                            .openOutputStream(uri);
                            if (out != null) {
                                try {
                                    bitmap.compress(
                                            Bitmap.CompressFormat.JPEG,
                                            92, out);
                                } finally {
                                    out.close();
                                }
                                values.clear();
                                values.put(android.provider.MediaStore
                                        .Images.Media.IS_PENDING, 0);
                                getContentResolver().update(
                                        uri, values, null, null);
                                result = "Pictures/Lumiya/" + name;
                            }
                        }
                    } else {
                        File dir = getExternalFilesDir(
                                android.os.Environment
                                        .DIRECTORY_PICTURES);
                        if (dir == null) {
                            dir = getFilesDir();
                        }
                        File lumiya = new File(dir, "Lumiya");
                        if (!lumiya.isDirectory()) {
                            lumiya.mkdirs();
                        }
                        File file = new File(lumiya, name);
                        FileOutputStream out =
                                new FileOutputStream(file);
                        try {
                            bitmap.compress(
                                    Bitmap.CompressFormat.JPEG, 92, out);
                        } finally {
                            out.close();
                        }
                        result = file.getAbsolutePath();
                    }
                } catch (Exception e) {
                    Debug.Warning(e);
                    result = null;
                }
                final String shown = result;
                mHandler.post(new Runnable() {
                    @Override public void run() {
                        Toast.makeText(WorldViewActivity.this,
                                shown != null
                                        ? getString(
                                                R.string.photo_saved_locally,
                                                shown)
                                        : getString(
                                                R.string.photo_save_failed),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        }, "PhotoSaveLocal").start();
    }

    /* Upload = existing inventory picture upload
     * (NewFileAgentInventory, JPEG2000), into the
     * Textures special folder when known, else the
     * inventory root. Cost confirmed first, exactly as
     * the inventory upload does. */
    private void confirmPhotoUpload(final Bitmap bitmap) {
        SLAgentCircuit circuit = this.agentCircuit.getData();
        UserManager um = this.userManager;
        if (circuit == null || circuit.getModules() == null
                || um == null || um.getUserID() == null) {
            Toast.makeText(this,
                    R.string.photo_upload_unavailable,
                    Toast.LENGTH_LONG).show();
            return;
        }
        int cost = circuit.getModules().getFinancialInfo()
                .getUploadCost();
        if (cost == 0) {
            uploadPhoto(bitmap);
            return;
        }
        new AlertDialog.Builder(this)
                .setMessage(getString(
                        R.string.upload_confirm_question, cost))
                .setPositiveButton(android.R.string.yes,
                        new DialogInterface.OnClickListener() {
                            @Override public void onClick(
                                    DialogInterface d, int w) {
                                uploadPhoto(bitmap);
                            }
                        })
                .setNegativeButton(android.R.string.no, null)
                .show();
    }

    private void uploadPhoto(Bitmap bitmap) {
        SLAgentCircuit circuit = this.agentCircuit.getData();
        UserManager um = this.userManager;
        UUID folder = null;
        if (circuit != null && circuit.getModules() != null
                && circuit.getModules().getInventory() != null) {
            if (circuit.getModules().getInventory()
                    .rootFolder != null) {
                folder = circuit.getModules().getInventory()
                        .findSpecialFolder(0);
            }
            if (folder == null
                    && circuit.getModules().getInventory()
                            .rootFolder != null) {
                folder = circuit.getModules().getInventory()
                        .rootFolder.uuid;
            }
        }
        if (um == null || um.getUserID() == null || folder == null) {
            Toast.makeText(this,
                    R.string.photo_upload_unavailable,
                    Toast.LENGTH_LONG).show();
            return;
        }
        String stamp = new SimpleDateFormat(
                "yyyy-MM-dd-HHmmss", Locale.US).format(new Date());
        Toast.makeText(this, R.string.photo_uploading,
                Toast.LENGTH_SHORT).show();
        new UploadImageAsyncTask(this, um.getUserID()).execute(
                new UploadImageParams(
                        ScreenshotHud.uploadName(stamp), bitmap,
                        um.getUserID(), folder));
    }

    /* BUILD 43: Save (shown beside the camera button while camera
     * mode is on) pins the camera placement via the build-40
     * CameraSavedOffset persistence: it is re-applied on every world
     * entry and survives relaunch until Reset.
     * BUILD 44 (released as build 35): Save now CAPTURES the current
     * composed framing as the offset (captureCameraOffset) instead of
     * persisting the pre-existing offset, which manual-mode
     * positioning never modified -- the saved value therefore was
     * never the position the user had framed, and leaving camera
     * mode re-seated the camera from the agent, discarding it. */
    public final void onCamSaveButton() {
        SLAvatarControl sLAvatarControl = this.avatarControl;
        if (sLAvatarControl != null) {
            float[] o = sLAvatarControl.captureCameraOffset();
            CameraSavedOffset.saveDefault(o[0], o[1], o[2]);
        }
        Toast.makeText(this, R.string.camera_panel_saved, 0).show();
    }

    /* BUILD 43: Reset (beside the camera button) clears the saved
     * camera offset and restores the default offset immediately. */
    public final void onCamResetButton() {
        CameraSavedOffset.clearDefault();
        SLAvatarControl sLAvatarControl = this.avatarControl;
        if (sLAvatarControl != null) {
            sLAvatarControl.resetCameraOffset();
        }
        Toast.makeText(this, R.string.camera_panel_default, 0).show();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.appcompat.app.AppCompatActivity, androidx.activity.ComponentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        Intrinsics.checkNotNullParameter(newConfig, "newConfig");
        super.onConfigurationChanged(newConfig);
        this.isSplitScreen = LumiyaApp.INSTANCE.isSplitScreenNeeded(this);
        updateSplitScreenLayout();
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        if (toolbar != null) {
            applyCompactTopBar(toolbar);
        }
        if (this.chatPanelOpen) {
            WorldViewBinding worldViewBinding = this.binding;
            if (worldViewBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding = null;
            }
            worldViewBinding.chatPanelView.post(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    WorldViewActivity.onConfigurationChanged$lambda$27(WorldViewActivity.this);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onConfigurationChanged$lambda$27(WorldViewActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (this$0.chatPanelOpen) {
            this$0.applyChatPanelGeometry();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.userManager = ActivityUtils.getUserManager(getIntent());
        if (this.userManager == null) {
            finish();
            return;
        }
        this.isSplitScreen = LumiyaApp.INSTANCE.isSplitScreenNeeded(this);
        this.scaleGestureDetector = new ScaleGestureDetector(this, this.scaleGestureListener);
        ScaleGestureDetector scaleGestureDetector = this.scaleGestureDetector;
        WorldViewBinding worldViewBinding = null;
        if (scaleGestureDetector == null) {
            Intrinsics.throwUninitializedPropertyAccessException("scaleGestureDetector");
            scaleGestureDetector = null;
        }
        scaleGestureDetector.setQuickScaleEnabled(true);
        this.gestureDetector = new GestureDetectorCompat(this, this.gestureListener);
        initContentView();
        applyImmersiveFullscreen();
        UserManager userManager = this.userManager;
        Intrinsics.checkNotNull(userManager);
        WorldViewActivity worldViewActivity = this;
        WorldViewBinding worldViewBinding2 = this.binding;
        if (worldViewBinding2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
        } else {
            worldViewBinding = worldViewBinding2;
        }
        this.fadingTextViewLog = new FadingTextViewLog(userManager, worldViewActivity, worldViewBinding.chatsOverlayLayout, Color.rgb(192, 192, 192), Color.argb(160, 0, 0, 0));
        ValueAnimator animator = ValueAnimator.ofFloat(0.0f, 1.0f);
        animator.setDuration(1000L);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda28
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                WorldViewActivity.onCreate$lambda$28(WorldViewActivity.this, valueAnimator);
            }
        });
        this.buttonsFadeAnimator = animator;
        updateSplitScreenLayout();
        startFadingButtonsTimer();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$28(WorldViewActivity this$0, ValueAnimator valueAnimator) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(valueAnimator, "valueAnimator");
        WorldViewBinding worldViewBinding = this$0.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        if (this$0.chatPanelOpen
                || this$0.hasObjectPopupDisplayed()) {
            // BUILD 9.64: popup up -- no fade, no gating.
            this$0.overlayIdleFaded = false;
            worldViewBinding.insetsBackground.setAlpha(1.0f);
            return;
        }
        worldViewBinding.insetsBackground.setAlpha(1.0f - valueAnimator.getAnimatedFraction());
        // BUILD 9.51 (item 4): idle fade complete -- gate
        // the invisible buttons (disabled-only) until the
        // next user interaction restores alpha.
        if (valueAnimator.getAnimatedFraction() >= 1.0f
                && !this$0.overlayIdleFaded) {
            this$0.overlayIdleFaded = true;
            this$0.applyOverlayGating();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.world_view_menu, menu);
        menu.add(Menu.NONE, MENU_ITEM_RESET_SKELETON, 100, "Reset Skeleton")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        postCompactTopBar();
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    protected boolean onDetailsStackEmpty() {
        if (super.onDetailsStackEmpty()) {
            return true;
        }
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.details.setVisibility(8);
        if (!this.isSplitScreen) {
            WorldViewBinding worldViewBinding3 = this.binding;
            if (worldViewBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                worldViewBinding2 = worldViewBinding3;
            }
            worldViewBinding2.worldOverlaysContainer.setVisibility(0);
        }
        beginCountingButtonsFade();
        beginCountingObjectDeselect();
        return false;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager.NotifyCapture
    public Intent onGetNotifyCaptureIntent(UnreadNotificationInfo unreadNotificationInfo, Intent intent) {
        Intrinsics.checkNotNullParameter(unreadNotificationInfo, "unreadNotificationInfo");
        Intrinsics.checkNotNullParameter(intent, "intent");
        Debug.Printf("NotifyCapture: returning new intent", new Object[0]);
        Intent newIntent = new Intent(this, (Class<?>) WorldViewActivity.class);
        newIntent.putExtras(intent);
        newIntent.putExtra(FROM_NOTIFICATION_TAG, true);
        newIntent.addFlags(SLMoveEvents.AGENT_CONTROL_LBUTTON_UP);
        return newIntent;
    }

    @EventHandler
    public final void onGlobalOptionsChanged(GlobalOptions.GlobalOptionsChangedEvent globalOptionsChangedEvent) {
        Intrinsics.checkNotNullParameter(globalOptionsChangedEvent, "globalOptionsChangedEvent");
        updateSimTimeOverride();
        refreshAllNameTags();
        this.nameTagShowTitlesApplied = GlobalOptions.INSTANCE.getInstance().getShowGroupTitles();
        // Build 7.9: the Talk button appears/disappears live with the
        // voice-enabled preference while this activity is started.
        updateTalkButton();
    }

    // Build 27 (name-tag toggle fix): extracted from onGlobalOptionsChanged so the
    // resume seam below runs the exact same refresh. Re-composes every nearby
    // avatar's name tag from the current GlobalOptions values.
    public final void refreshAllNameTags() {
        SLAgentCircuit circuit = this.agentCircuit.getData();
        if (circuit != null) {
            for (SLObjectInfo objectInfo : circuit.getGridConnection().parcelInfo.allObjectsNearby.values()) {
                if (objectInfo.isAvatar()) {
                    objectInfo.refreshNameTag();
                }
            }
        }
    }

    // Build 27 (name-tag toggle fix): ThemedActivity subscribes activities to the
    // EventBus only between onStart and onStop, so a GlobalOptionsChangedEvent
    // published while the Settings activity is in front never reaches this
    // activity. onResume therefore re-checks the option directly (the same
    // pattern onResume already uses for chat_over_3d / cam_button_enabled) and
    // re-composes the tags if the value changed while we were stopped.
    public final void applyGroupTitlesOptionOnResume() {
        boolean showGroupTitles = GlobalOptions.INSTANCE.getInstance().getShowGroupTitles();
        if (showGroupTitles != this.nameTagShowTitlesApplied) {
            this.nameTagShowTitlesApplied = showGroupTitles;
            refreshAllNameTags();
        }
    }

    public final void onHUDButton() {
        if (this.displayedHUDid == 0) {
            selectHUDtoDisplay();
            return;
        }
        this.displayedHUDid = 0;
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.setDisplayedHUDid$app_debug(this.displayedHUDid);
        updateObjectPanel();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        super.onNewIntent(intent);
        Debug.Printf("NotifyCapture: got newIntent: %s", intent);
        this.mHandler.post(this.buttonsRestoreTask);
        beginCountingButtonsFade();
        beginCountingObjectDeselect();
        if (intent.hasExtra(FROM_NOTIFICATION_TAG)) {
            Bundle bundleExtra = intent.hasExtra(MasterDetailsActivity.INTENT_SELECTION_KEY) ? intent.getBundleExtra(MasterDetailsActivity.INTENT_SELECTION_KEY) : null;
            if (bundleExtra != null) {
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, ChatFragment.class, bundleExtra);
            } else if (this.userManager != null) {
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, ContactsFragment.class, ActivityUtils.makeFragmentArguments(userManager.getUserID(), null));
            }
        }
    }

    public final void onObjectChatButton() {
        SLObjectInfo it = this.pickedObject;
        if (it != null) {
            chatWithObject(it);
        }
    }

    public final void onObjectMoreButton() {
        SLObjectInfo it = this.pickedObject;
        if (it != null) {
            showObjectInfo(it);
        }
    }

    /** True when the picked object is the agent's own avatar. */
    public static boolean isOwnAvatar(boolean isAvatar, UUID objectID, UUID agentID) {
        return isAvatar && objectID != null && agentID != null && agentID.equals(objectID);
    }

    /**
     * True when the picked object is the agent's own avatar, or an
     * attachment worn by it. A long-press on the avatar in third person
     * often lands on a worn attachment rather than the avatar object
     * itself; both must offer the own-avatar actions (Inventory).
     */
    public static boolean isOwnAvatarOrWornItem(SLObjectInfo picked, UUID agentID) {
        if (picked == null) {
            return false;
        }
        return isOwnAvatar(picked.isAvatar(), picked.getId(), agentID) || picked.isMyAttachment();
    }

    public final void onObjectInventoryButton() {
        WorldViewBinding worldViewBinding = this.binding;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        WornItemsPanelView panel = worldViewBinding.wornItemsPanelView;
        if (panel.getVisibility() == 0) {
            panel.hidePanel();
        } else {
            panel.setUserManager(this.userManager);
            panel.showPanel();
        }
    }

    public final void onObjectPayButton() {
        SLObjectInfo picked = this.pickedObject;
        if (picked != null) {
            String name = picked.getName();
            if (Strings.isNullOrEmpty(name)) {
                String string = getString(R.string.object_name_loading);
                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                name = string;
            }
            if (picked.getSaleType() != 0) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                String string2 = getString(R.string.object_buy_confirm);
                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                String str = String.format(string2, Arrays.copyOf(new Object[]{name, Integer.valueOf(picked.getSalePrice())}, 2));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                builder.setMessage(str).setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda18
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        WorldViewActivity.onObjectPayButton$lambda$31(WorldViewActivity.this, dialogInterface, i);
                    }
                }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.render.WorldViewActivity$$ExternalSyntheticLambda19
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
                builder.show();
                return;
            }
            SLObjectProfileData data = this.selectedObjectProfile.getData();
            if (!picked.isPayable() || data == null || this.userManager == null) {
                return;
            }
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            ObjectPayDialog.INSTANCE.show(this, userManager, data);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onObjectPayButton$lambda$31(WorldViewActivity this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UserManager manager = this$0.userManager;
        SLAgentCircuit circuit = manager != null ? manager.getActiveAgentCircuit() : null;
        SLObjectInfo currentPicked = this$0.pickedObject;
        if (manager != null && circuit != null && currentPicked != null) {
            circuit.BuyObject(currentPicked.getLocalID(), currentPicked.getSaleType(), currentPicked.getSalePrice());
        }
        dialogInterface.dismiss();
    }

    public final void onObjectSitButton() {
        SLAvatarControl sLAvatarControl;
        SLObjectInfo picked = this.pickedObject;
        if (picked == null || this.avatarControl == null || (sLAvatarControl = this.avatarControl) == null) {
            return;
        }
        sLAvatarControl.SitOnObject(picked.getId());
    }

    public final void onObjectStandButton() {
        SLAvatarControl sLAvatarControl = this.avatarControl;
        if (sLAvatarControl != null) {
            sLAvatarControl.Stand();
        }
    }

    public final void onGroundSitButton() {
        MyAvatarState state = this.myAvatarState.getData();
        boolean groundSitting = false;
        if (state != null ? state.getIsSittingValue() : false) {
            if ((state != null ? state.getSittingOn() : 0) == 0) {
                groundSitting = true;
            }
        }
        if (groundSitting) {
            SLAvatarControl sLAvatarControl = this.avatarControl;
            if (sLAvatarControl != null) {
                sLAvatarControl.Stand();
                return;
            }
            return;
        }
        SLAvatarControl sLAvatarControl2 = this.avatarControl;
        if (sLAvatarControl2 != null) {
            sLAvatarControl2.SitOnGround();
        }
    }

    public final void onRunToggleButton() {
        SLAvatarControl sLAvatarControl = this.avatarControl;
        if (sLAvatarControl != null) {
            sLAvatarControl.setAlwaysRun(!sLAvatarControl.getAlwaysRun());
        }
        updateObjectPanel();
    }

    /* Build 7.9 (Talk toggle, Nessa's spec): a latched toggle next
       to the chat button, mirroring the run toggle above -- on =
       highlighted (the run toggle's state_selected background) and
       the phone mic feeds the current voice channel; off = muted.
       The mic state itself is held by WebRTCVoiceClient (its
       enableMic/isMicEnabled pair, reached through
       GridConnectionService.enableVoiceMic -- the same seam
       VoiceStatusView's mic buttons use), so a toggle latched before
       the parcel channel auto-joins applies when the connection is
       made: the client's local track is added to every new
       PeerConnection with its held enabled state. Toggling on
       without the RECORD_AUDIO permission requests it through the
       same runtime flow enterVrView uses; the toggle does NOT latch
       unless the permission is granted (see
       onRequestPermissionsResult). */
    public final void onTalkButton() {
        GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
        WebRTCVoiceClient client = serviceInstance != null ? serviceInstance.getWebRTCVoiceClient() : null;
        boolean talkOn = client != null && client.isMicEnabled();
        // Build 7.9-diag (TALK): the tap, its prior state and the
        // RECORD_AUDIO grant state at tap time.
        if (talkOn) {
            serviceInstance.enableVoiceMic(false);
        } else if (ContextCompat.checkSelfPermission(this, "android.permission.RECORD_AUDIO") != 0) {
            this.talkEnablePending = true;
            ActivityCompat.requestPermissions(this, new String[]{"android.permission.RECORD_AUDIO"}, TALK_PERMISSION_REQUEST_CODE);
        } else if (serviceInstance != null) {
            serviceInstance.enableVoiceMic(true);
        }
        updateTalkButton();
    }

    /* Build 7.9: refresh the Talk button from the two sources of
       truth -- visibility from the voice-enabled preference (the
       button exists only while voice is on), selected state from
       the voice client's held mic state. Called from initContentView,
       onResume (the build-27 pattern: settings changes made while
       this activity is stopped are picked up here), the
       GlobalOptionsChangedEvent handler (live, while started), the
       controls refresh in updateObjectPanel, and after every Talk
       interaction. Turning voice off also forces the mic muted. */
    public final void updateTalkButton() {
        Button button = this.talkButton;
        if (button == null) {
            return;
        }
        boolean voiceOn = GlobalOptions.INSTANCE.getInstance().getVoiceEnabled();
        GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
        WebRTCVoiceClient client = serviceInstance != null ? serviceInstance.getWebRTCVoiceClient() : null;
        if (!voiceOn && client != null && client.isMicEnabled()) {
            serviceInstance.enableVoiceMic(false);
            client = serviceInstance.getWebRTCVoiceClient();
        }
        button.setVisibility(voiceOn ? 0 : 8);
        button.setSelected(client != null && client.isMicEnabled());
        // BUILD 9.51 (item 4): voice pref flips must not
        // resurrect Talk while chat is open. Mic state itself
        // is untouched by gating.
        applyOverlayGating();
    }

    public final void onObjectTouchButton() {
        SLObjectInfo it = this.pickedObject;
        if (it != null) {
            touchObject(it, this.pickedIntersectInfo);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == MENU_ITEM_RESET_SKELETON) {
            resetOwnSkeleton();
            return true;
        }
        switch (menuItem.getItemId()) {
            case R.id.item_cardboard_view /* com.lumiyaviewer.lumiya.R.id.item_cardboard_view */:
                enterVrView();
                return true;
            case R.id.item_chat /* com.lumiyaviewer.lumiya.R.id.item_chat */:
                UserManager userManager = this.userManager;
                Intrinsics.checkNotNull(userManager);
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, ContactsFragment.class, ActivityUtils.makeFragmentArguments(userManager.getUserID(), null));
                return true;
            case R.id.item_outfits /* com.lumiyaviewer.lumiya.R.id.item_outfits */:
                OutfitsFragment.Companion companion = OutfitsFragment.INSTANCE;
                UserManager userManager2 = this.userManager;
                Intrinsics.checkNotNull(userManager2);
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, OutfitsFragment.class, companion.makeSelection(userManager2.getUserID(), null));
                return true;
            case R.id.item_select_object /* com.lumiyaviewer.lumiya.R.id.item_select_object */:
                if (this.isDragging) {
                    endDragSelection();
                    return true;
                }
                beginDragSelection();
                return true;
            case R.id.item_stop_animations /* com.lumiyaviewer.lumiya.R.id.item_stop_animations */:
                stopAvatarAnimations();
                return true;
            case R.id.item_take_screenshot /* com.lumiyaviewer.lumiya.R.id.item_take_screenshot */:
                takeScreenshot();
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    /* BUILD 9.86 Adaptive graphics tick: FPS-triggered floor with
     * hysteresis (AdaptiveGraphics). Engage grades graphics
     * settings down by level -- render scale, draw distance
     * capped [10, 512] m, GlobalOptions level profile -- with
     * visible avatars graded 3-16, LOD not controlled (9.94). Restore re-reads prefs
     * and the RenderSettings snapshot, so user settings return
     * exactly (including any changed while floored). */
    /* BUILD 9.92: panel refresh rate for display-paced x2
     * generation; 0 (unknown) fails open to uncapped. */
    private float displayRefreshHz() {
        try {
            android.view.Display d = getWindowManager()
                    .getDefaultDisplay();
            return d != null ? d.getRefreshRate() : 0.0f;
        } catch (Throwable t) {
            return 0.0f;
        }
    }

    /* BUILD 9.116: thermal status/headroom reader
     * (PowerManager API 29/30+; unknown fails open to
     * no floor). Polled on the existing 1 s adaptive
     * tick, no new timer or listener. */
    private int thermalStatusNow() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.os.PowerManager pm =
                        (android.os.PowerManager)
                        getSystemService(
                                android.content.Context
                                        .POWER_SERVICE);
                if (pm != null) {
                    return pm.getCurrentThermalStatus();
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }
    private float thermalHeadroomNow() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.os.PowerManager pm =
                        (android.os.PowerManager)
                        getSystemService(
                                android.content.Context
                                        .POWER_SERVICE);
                if (pm != null) {
                    return pm.getThermalHeadroom(0);
                }
            }
        } catch (Throwable ignored) {
        }
        return Float.NaN;
    }
    private int lastThermalShedApplied = -1;

    private void adaptiveTick() {
        RenderSettings rs = adaptiveSettings;
        if (rs == null || mGLView == null) return;
        long nowMs = System.currentTimeMillis();
        /* BUILD 9.116 thermal floor: sampled whether
         * Adaptive is on or off; severe thermals shed
         * render scale/draw/texture through the same
         * graded profile (visible, prefs untouched,
         * exact restore when cool) and decode/fetch
         * through TextureCache thermal backpressure. */
        /* BUILD 9.117: FPS corroboration for the
         * moderate/light thermal floor -- ratio to
         * the Adaptive target when on, to 60 FPS when
         * off (90 FPS healthy must not shed hard). */
        /* BUILD 9.120 (Nessa fold-in): thermal floor
         * is opt-in (Thermal protection toggle,
         * default off) and standalone. Toggle off:
         * floor cleared at once, no shed of any kind.
         * Toggle on: sampled and applied whether or
         * not Adaptive graphics is on. */
        boolean thermalActive = rs.thermalFloorEnabled;
        float thermalFps = mGLView.getCurrentFps();
        float thermalTarget = rs.adaptiveTargetFps();
        float thermalFpsRatio = thermalFps > 0.0f
                && thermalTarget > 0.0f
                ? thermalFps / thermalTarget
                : Float.NaN;
        boolean thermalChanged;
        if (thermalActive) {
            thermalChanged = adaptiveGraphics
                    .sampleThermal(thermalStatusNow(),
                            thermalHeadroomNow(),
                            thermalFpsRatio, nowMs);
        } else {
            thermalChanged =
                    adaptiveGraphics.thermalFloor() != 0;
            adaptiveGraphics.clearThermalFloor();
        }
        try {
            com.lumiyaviewer.lumiya.res.textures
                    .TextureCache.getInstance()
                    .drainDeferredFetches();
        } catch (Throwable ignored) {
        }
        int thermalFloor = adaptiveGraphics.thermalFloor();
        if (thermalFloor != lastThermalShedApplied) {
            lastThermalShedApplied = thermalFloor;
            try {
                com.lumiyaviewer.lumiya.res.textures
                        .TextureCache.getInstance()
                        .setThermalShedLevel(thermalFloor);
            } catch (Throwable ignored) {
            }
            if (thermalChanged) {
                Debug.Printf("THERMAL SHED: floor %d status %d headroom %.2f",
                        thermalFloor,
                        AdaptiveGraphics
                                .publishedThermalStatus,
                        AdaptiveGraphics
                                .publishedThermalHeadroom);
            }
        }
        if (!rs.adaptiveGraphicsEnabled) {
            adaptiveGraphics.forceRelease();
            /* BUILD 9.120: standalone thermal. Toggle
             * on + hot floor grades scale/draw/texture/
             * avatars at the thermal level while the
             * GlobalOptions extras ride FPS level 0,
             * so mesh detail and Materials are never
             * shed. Toggle off / cool floor: exact
             * restore of user settings. */
            if (thermalActive && thermalFloor > 0) {
                applyAdaptiveEffective(rs, thermalFloor,
                        0, mGLView.getCurrentFps(),
                        rs.adaptiveTargetFps());
                return;
            }
            /* BUILD 9.120 restore fix (Nessa: >5
             * avatars not drawing after Adaptive +
             * thermal on then off, restart cured it):
             * restore is no longer signature-gated.
             * The first both-off/cool tick runs the
             * full restore (user limit/scale/draw,
             * extras, thermal shed, forced avatar
             * tier resort); later ticks cheaply
             * re-assert the user setters so no stale
             * graded value can stand. */
            if (!adaptiveRestored) {
                restoreAdaptiveGraphics();
            } else {
                mGLView.setRenderScale(rs.renderScale);
                mGLView.setDrawDistance(rs.drawDistance);
                mGLView.setAvatarCountLimit(
                        rs.avatarCountLimit);
            }
            AdaptiveGraphics.publish(0, rs.renderScale,
                    rs.drawDistance, rs.textureSize,
                    mGLView.getCurrentFps(), 0,
                    rs.avatarCountLimit);
            return;
        }
        float target = rs.adaptiveTargetFps();
        float fps = mGLView.getCurrentFps();
        int action = adaptiveGraphics.sample(fps, target,
                nowMs);
        int lvl = AdaptiveGraphics.effectiveLevel(
                adaptiveGraphics.level(), thermalFloor,
                true, rs.thermalFloorEnabled);
        if (action != AdaptiveGraphics.NONE
                || thermalChanged) {
            Debug.Printf("ADAPTIVE GRAPHICS: level %d (fps %.1f target %.0f), avatars %d",
                    lvl, fps, target,
                    AdaptiveGraphics.avatarLimitFor(rs.avatarCountLimit, lvl));
        }
        applyAdaptiveEffective(rs, lvl,
                adaptiveGraphics.level(), fps, target);
    }

    /* BUILD 9.89: one idempotent apply of the effective triple,
     * re-asserted every poll (pref reloads / resume overwrites can
     * no longer silently undo it), published for Settings. No
     * restore-then-apply double surface resize. Visible avatars
     * graded 3-16 from the pref value (9.94); LOD untouched. */
    private long lastAdaptiveApplyMs;
    private int lastAdaptiveSignature = Integer.MIN_VALUE;
    /* BUILD 9.120 restore fix: true only after a
     * full restoreAdaptiveGraphics; any graded
     * apply (Adaptive and/or standalone thermal)
     * clears it, so toggling both off always
     * restores exactly once, ungated. */
    private boolean adaptiveRestored = true;
    private void applyAdaptiveEffective(RenderSettings rs, int lvl,
            float fps, float target) {
        applyAdaptiveEffective(rs, lvl, lvl, fps, target);
    }
    /* BUILD 9.117/9.120: lvl grades scale/draw/
     * texture/avatars (FPS level possibly raised
     * by the opt-in thermal floor, or the thermal
     * floor alone with Adaptive off); fpsLevel
     * alone drives the GlobalOptions extras, so a
     * thermal raise can never shed mesh rendering,
     * Materials, or any other extra. */
    private void applyAdaptiveEffective(RenderSettings rs, int lvl,
            int fpsLevel, float fps, float target) {
        int scale = AdaptiveGraphics.renderScaleFor(rs.renderScale, lvl);
        int draw = AdaptiveGraphics.drawDistanceFor(rs.drawDistance, lvl);
        int tex = AdaptiveGraphics.textureCapFor(rs.textureSize, lvl);
        /* BUILD 9.92 heat fix: the 1 s poll re-read ALL prefs
         * (updateFromPreferences incl. cache-dir checks) and
         * re-asserted every setter every second even when the
         * effective triple was unchanged. Full reapply now runs
         * on any effective change, and at most every 10 s when
         * unchanged (still self-heals a pref reload overwrite);
         * publish below still updates FPS/target every poll. */
        int userAvatars = rs.avatarCountLimit;
        try {
            userAvatars = RenderSettings.parseIntSetting(
                    PreferenceManager.getDefaultSharedPreferences(
                            getBaseContext()).getString(
                            "avatarCountLimit",
                            String.valueOf(userAvatars)),
                    userAvatars);
        } catch (Throwable ignored) {
        }
        int avatars = AdaptiveGraphics.avatarLimitFor(userAvatars, lvl);
        int signature = ((((lvl * 131 + fpsLevel) * 131 + scale) * 131 + draw) * 131 + tex)
                * 131 + avatars;
        long nowMs = System.currentTimeMillis();
        if (signature == lastAdaptiveSignature
                && nowMs - lastAdaptiveApplyMs < 10000L) {
            AdaptiveGraphics.publish(lvl, scale, draw, tex, fps, target, avatars);
            return;
        }
        lastAdaptiveSignature = signature;
        lastAdaptiveApplyMs = nowMs;
        adaptiveRestored = false;
        com.lumiyaviewer.lumiya.GlobalOptions opts =
                com.lumiyaviewer.lumiya.GlobalOptions.getInstance();
        try {
            opts.updateFromPreferences(getBaseContext(),
                    PreferenceManager.getDefaultSharedPreferences(
                            getBaseContext()));
        } catch (Throwable ignored) {
        }
        opts.applyAdaptiveLevel(fpsLevel);
        opts.textureSizeCap = Math.min(opts.textureSizeCap, tex);
        mGLView.setRenderScale(scale);
        mGLView.setDrawDistance(draw);
        mGLView.setAvatarCountLimit(avatars);
        if (zeroFgController != null) {
            zeroFgController.setRenderScalePercent(scale);
        }
        AdaptiveGraphics.publish(lvl, scale, draw, tex, fps, target, avatars);
    }

    /* BUILD 9.120 restore fix: FULL restore, no
     * gates. Clears the FPS level, the thermal
     * floor and its TextureCache shed, the
     * GlobalOptions extras floor, and re-asserts
     * exact user render scale / draw distance /
     * avatar limit (prefs never written), then
     * forces a fresh avatar tier resort so graded
     * tiers cannot outlive the toggle-off (the
     * >5-avatars-not-drawing-until-restart bug).
     * Standalone thermal re-samples on the next
     * tick and re-engages at once if still hot. */
    private void restoreAdaptiveGraphics() {
        lastAdaptiveSignature = Integer.MIN_VALUE;
        adaptiveRestored = true;
        adaptiveGraphics.forceRelease();
        adaptiveGraphics.clearThermalFloor();
        lastThermalShedApplied = 0;
        try {
            com.lumiyaviewer.lumiya.res.textures
                    .TextureCache.getInstance()
                    .setThermalShedLevel(0);
        } catch (Throwable ignored) {
        }
        RenderSettings rs = adaptiveSettings;
        com.lumiyaviewer.lumiya.GlobalOptions opts =
                com.lumiyaviewer.lumiya.GlobalOptions.getInstance();
        opts.clearAdaptiveFloor();
        try {
            opts.updateFromPreferences(getBaseContext(),
                    PreferenceManager.getDefaultSharedPreferences(
                            getBaseContext()));
        } catch (Throwable ignored) {
        }
        if (rs != null && mGLView != null) {
            mGLView.setRenderScale(rs.renderScale);
            mGLView.setDrawDistance(rs.drawDistance);
            // Restore exact user avatar limit (pref never written).
            mGLView.setAvatarCountLimit(rs.avatarCountLimit);
            if (zeroFgController != null) {
                zeroFgController.setRenderScalePercent(
                        rs.renderScale);
            }
            mGLView.forceAvatarTierRefresh();
            AdaptiveGraphics.publish(0, rs.renderScale,
                    rs.drawDistance, rs.textureSize,
                    mGLView.getCurrentFps(), 0,
                    rs.avatarCountLimit);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        Debug.Printf("WorldViewActivity: onPause", new Object[0]);
        mHandler.removeCallbacks(adaptivePoll);
        // BUILD 9.89: retain Adaptive level across Settings
        // navigation so effective values remain visible there and
        // return to 3D does not re-ramp from zero.
        // BUILD 9.46: stop the FPS box update loop while
        // paused; onResume re-shows it per the toggle.
        if (this.fpsOverlay != null) {
            this.fpsOverlay.setEnabledVisible(false);
        }
        if (this.ramOverlay9188 != null) {
            this.ramOverlay9188
                    .setEnabledVisible(false);
        }
        if (this.ramPrefListener9188 != null) {
            PreferenceManager
                    .getDefaultSharedPreferences(
                            getBaseContext())
                    .unregisterOnSharedPreferenceChangeListener(
                            this.ramPrefListener9188);
        }
        if (this.chatPanelOpen) {
            closeChatPanel();
        }
        UserManager manager = this.userManager;
        if (manager != null) {
            manager.getNotificationManager().clearNotifyCapture(this);
            try {
                manager.getChatterList().getActiveChattersManager().getChatEventBus().unregister(this.chatEventHandler);
                this.chatHandlerRegistered9108 = false;
            } catch (IllegalArgumentException e) {
            }
            FadingTextViewLog fadingTextViewLog = this.fadingTextViewLog;
            if (fadingTextViewLog != null) {
                fadingTextViewLog.clearChatEvents();
            }
        }
        this.localDrawingEnabled = false;
        SLDrawDistance sLDrawDistance = this.drawDistance;
        if (sLDrawDistance != null) {
            sLDrawDistance.Disable3DView();
        }
        /* BUILD 9.82 ZeroFG: presenter teardown before GL pause;
         * GL frame underneath is current, so this is seamless. */
        if (this.zeroFgController != null) {
            WorldViewBinding zb = this.binding;
            this.zeroFgController.stop(
                    zb != null ? zb.worldViewHolder : null, this.mGLView);
        }
        WorldSurfaceView worldSurfaceView = this.mGLView;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.onPause();
        this.mHandler.removeCallbacks(getObjectDeselectTimerTask());
        this.mHandler.removeCallbacks(getButtonsFadeTask());
        this.objectDeselectTimerStarted = false;
        this.buttonsFadeTimerStarted = false;
        this.myAvatarState.unsubscribe();
        this.selectedObjectProfile.unsubscribe();
        this.currentLocationInfo.unsubscribe();
        System.gc();
        super.onPause();
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        MenuItem findItem = menu.findItem(R.id.item_cardboard_view);
        if (findItem != null) {
            findItem.setVisible(true);
        }
        postCompactTopBar();
        return super.onPrepareOptionsMenu(menu);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Intrinsics.checkNotNullParameter(permissions, "permissions");
        Intrinsics.checkNotNullParameter(grantResults, "grantResults");
        Debug.Printf("Cardboard: onRequestPermissionResult, code %d", Integer.valueOf(requestCode));
        if (requestCode == 100) {
            startVrActivity("cardboard");
        }
        if (requestCode == TALK_PERMISSION_REQUEST_CODE) {
            // Build 7.9 (Talk toggle): complete the toggle only if
            // the mic permission was actually granted; on denial the
            // toggle stays unlatched (updateTalkButton re-reads the
            // client's held state, which was never set).
            boolean granted = grantResults.length > 0 && grantResults[0] == 0;
            // Build 7.9-diag (TALK): the permission verdict.
            if (granted && this.talkEnablePending) {
                GridConnectionService serviceInstance = GridConnectionService.INSTANCE.getServiceInstance();
                if (serviceInstance != null) {
                    serviceInstance.enableVoiceMic(true);
                }
            }
            this.talkEnablePending = false;
            updateTalkButton();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        applyImmersiveFullscreen();
        Debug.Printf("WorldViewActivity: onResume", new Object[0]);
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext());
        this.chatOver3D = defaultSharedPreferences.getBoolean("chat_over_3d", true);
        // BUILD 9.46: FPS counter toggle (3D settings page,
        // default OFF) -- show/hide the draggable box.
        if (this.fpsOverlay != null) {
            this.fpsOverlay.setEnabledVisible(FpsOverlay.isEnabled(defaultSharedPreferences));
        }
        /* BUILD 9.188: RAM usage toggle beside
         * Show FPS counter (default OFF), live
         * via the preference listener. */
        if (this.ramOverlay9188 != null) {
            this.ramOverlay9188.setEnabledVisible(
                    RamOverlay.isEnabled(
                            defaultSharedPreferences));
        }
        if (this.ramPrefListener9188 != null) {
            defaultSharedPreferences
                    .registerOnSharedPreferenceChangeListener(
                            this.ramPrefListener9188);
        }
        this.arrowsToTurn = defaultSharedPreferences.getBoolean("arrows_rotate_avatar", false);
        this.camButtonEnabled = defaultSharedPreferences.getBoolean("cam_button_enabled", false);
        applyGroupTitlesOptionOnResume();
        // Build 7.9: pick up voice-enabled / mic state changes made
        // while this activity was stopped (same seam as the group
        // titles option above).
        updateTalkButton();
        UserManager manager = this.userManager;
        if (manager != null) {
            manager.getNotificationManager().setNotifyCapture(this);
            this.myAvatarState.subscribe(manager.getObjectsManager().myAvatarState(), SubscriptionSingleKey.Value);
            this.currentLocationInfo.subscribe(manager.getCurrentLocationInfo(), SubscriptionSingleKey.Value);
            /* BUILD 9.108: register once; a second onResume
             * without onPause (or recreation overlap) must not
             * double-deliver chat bubbles. */
            if (!this.chatHandlerRegistered9108) {
                manager.getChatterList().getActiveChattersManager().getChatEventBus().register(this.chatEventHandler);
                this.chatHandlerRegistered9108 = true;
            }
        }
        Intrinsics.checkNotNull(defaultSharedPreferences);
        RenderSettings renderSettings = new RenderSettings(defaultSharedPreferences);
        this.adaptiveSettings = renderSettings;
        this.prefDrawDistance = renderSettings.drawDistance;
        this.localDrawingEnabled = true;
        SLDrawDistance sLDrawDistance = this.drawDistance;
        if (sLDrawDistance != null) {
            sLDrawDistance.Enable3DView(this.prefDrawDistance);
        }
        if (this.camButtonEnabled && this.avatarControl != null) {
            SLAvatarControl sLAvatarControl = this.avatarControl;
            Intrinsics.checkNotNull(sLAvatarControl);
            this.manualCamMode = sLAvatarControl.getIsManualCamming();
        }
        WorldSurfaceView worldSurfaceView = this.mGLView;
        WorldSurfaceView worldSurfaceView2 = null;
        if (worldSurfaceView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView = null;
        }
        worldSurfaceView.setDrawDistance(this.prefDrawDistance);
        WorldSurfaceView worldSurfaceView3 = this.mGLView;
        if (worldSurfaceView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView3 = null;
        }
        worldSurfaceView3.setAvatarCountLimit(renderSettings.avatarCountLimit);
        /* BUILD 62: push the render-scale control into the GL view
         * (it fixes the surface size from it) and stage both new
         * controls, Aurora-style: one line per control at session
         * start naming the control, its key, the value in force,
         * and what it drives, so the session log proves the options
         * work. The texture tier's gate itself reads the same key
         * through GlobalOptions (see TextureCache). */
        WorldSurfaceView worldSurfaceView62 = this.mGLView;
        if (worldSurfaceView62 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView62 = null;
        }
        worldSurfaceView62.setRenderScale(renderSettings.renderScale);
        Debug.Printf("CONTROL TEXTURE SIZE (TEXTURE SIZE, KEY gl_texture_size): %d - CAPS THE GL TEXTURE PIPELINE'S FULL DECODE AT %d ON EITHER AXIS (TEXTURECACHE DECODE GATE VIA GLOBALOPTIONS.TEXTURESIZECAP)", Integer.valueOf(renderSettings.textureSize), Integer.valueOf(renderSettings.textureSize));
        Debug.Printf("CONTROL RENDER SCALE (RENDER SCALE, KEY gl_render_scale): %d%% - THE 3D SURFACE RENDERS AT %d%% OF THE VIEW SIZE AND IS PRESENTED AT FULL SIZE; THE RENDERER STAGES THE SURFACE SIZE AND PIX AT SURFACE CREATION", Integer.valueOf(renderSettings.renderScale), Integer.valueOf(renderSettings.renderScale));
        /* BUILD 7.1: stage the materials toggle the same way --
         * the value in force at session start, its key, and what
         * it drives (the application pass in SLObjectInfo and
         * the shader stage staged into RenderContext, both of
         * which read the same key through GlobalOptions). */
        /* BUILD 9.22: push the frame-cap control into the GL
         * view and stage it like the other controls. */
        WorldSurfaceView worldSurfaceView922 = this.mGLView;
        if (worldSurfaceView922 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
            worldSurfaceView922 = null;
        }
        worldSurfaceView922.setFrameCap(renderSettings.effectiveFrameCap(displayRefreshHz()));  // BUILD 9.92 generation display-paced
        Debug.Printf("CONTROL FRAME CAP (FRAME CAP, KEY gl_frame_cap): %s - RENDER THREAD PACES TO %d MS MINIMUM FRAME INTERVAL (0 = DISPLAY RATE, VSYNC ONLY)", renderSettings.frameCap == 0 ? "DISPLAY" : Integer.valueOf(renderSettings.frameCap) + " FPS", Long.valueOf(com.lumiyaviewer.lumiya.ui.render.RenderSettings.frameIntervalMs(renderSettings.frameCap)));
        Debug.Printf("CONTROL MATERIALS (MATERIALS, KEY gl_materials): %s - PER-FACE PBR AND LEGACY MATERIAL SHADING (SPECULAR, NORMAL MAPS, EMISSIVE, MASK CUTOFF) IN THE 3D VIEW; OFF FORCES THE PRE-7.1 DIFFUSE-ONLY PATH FOR EVERY FACE", renderSettings.materialsEnabled ? "ON" : "OFF");
        WorldSurfaceView worldSurfaceView4 = this.mGLView;
        if (worldSurfaceView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mGLView");
        } else {
            worldSurfaceView2 = worldSurfaceView4;
        }
        /* BUILD 9.82 ZeroFG phase 1: push presenter desired state
         * after render scale/frame cap, before GL resume. Default
         * off; incapable devices fail open inside the controller. */
        if (this.zeroFgController != null) {
            WorldViewBinding zb = this.binding;
            this.zeroFgController.applyDesiredState(
                    renderSettings.zeroFgPresenterEnabled,
                    renderSettings.zeroFgGenerationEnabled,
                    renderSettings.zeroFgMultiplier,
                    AdaptiveGraphics.renderScaleFor(
                            renderSettings.renderScale,
                            renderSettings.adaptiveGraphicsEnabled
                                    ? adaptiveGraphics.level() : 0),
                    zb != null ? zb.worldViewHolder : null,
                    worldSurfaceView2);
            Debug.Printf("CONTROL ZEROFG (KEYS gl_zerofg_presenter/gl_zerofg_generation): presenter=%s generation=%s - VULKAN PRESENTATION, X2 GENERATION DISPLAY-PACED, FAIL-OPEN TO GL", renderSettings.zeroFgPresenterEnabled ? "ON" : "OFF", renderSettings.zeroFgGenerationEnabled ? "ON" : "OFF");
        }
        worldSurfaceView2.onResume();
        // BUILD 9.86: adaptive poll (no-op cost when setting off:
        // tick returns immediately; still scheduled so toggling the
        // setting and returning takes effect on this resume).
        if (renderSettings.adaptiveGraphicsEnabled) {
            adaptiveGraphics.resumeGrace(System.currentTimeMillis());
            // BUILD 9.92: resume re-asserted user scale/draw
            // above, so force the Adaptive reapply past the
            // unchanged-signature guard.
            // BUILD 9.120: resume applies the EFFECTIVE
            // level (thermal floor included when its
            // toggle is on) with extras on the FPS
            // level only -- the old resume call graded
            // extras by the FPS level alone and dropped
            // the thermal raise until the first tick.
            lastAdaptiveSignature = Integer.MIN_VALUE;
            if (!renderSettings.thermalFloorEnabled) {
                adaptiveGraphics.clearThermalFloor();
            }
            applyAdaptiveEffective(renderSettings,
                    AdaptiveGraphics.effectiveLevel(
                            adaptiveGraphics.level(),
                            adaptiveGraphics.thermalFloor(),
                            true,
                            renderSettings
                                    .thermalFloorEnabled),
                    adaptiveGraphics.level(), 0, 0);
        } else if (renderSettings.thermalFloorEnabled
                && adaptiveGraphics.thermalFloor() > 0) {
            // BUILD 9.120 standalone thermal: Adaptive
            // off, thermal on and hot -- keep grading
            // at the thermal floor, extras at 0.
            lastAdaptiveSignature = Integer.MIN_VALUE;
            applyAdaptiveEffective(renderSettings,
                    adaptiveGraphics.thermalFloor(),
                    0, 0, 0);
        } else {
            // BUILD 9.120 restore fix: unconditional
            // full restore on return with Adaptive
            // off (was gated on forceRelease(), so a
            // thermal-only grade-down with FPS level
            // 0 never restored on resume).
            restoreAdaptiveGraphics();
        }
        mHandler.removeCallbacks(adaptivePoll);
        mHandler.postDelayed(adaptivePoll, 1000L);
        updateObjectPanel();
        FadingTextViewLog fadingTextViewLog = this.fadingTextViewLog;
        if (fadingTextViewLog != null) {
            fadingTextViewLog.postRemovingStaleChats();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        UserManager manager = this.userManager;
        if (manager != null) {
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), manager.getUserID());
            this.voiceActiveChatter.subscribe(manager.getVoiceActiveChatter(), SubscriptionSingleKey.Value);
        }
        updateSimTimeOverride();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        this.agentCircuit.unsubscribe();
        this.voiceActiveChatter.unsubscribe();
        this.voiceChatInfo.unsubscribe();
        if (this.binding != null) {
            WorldViewBinding worldViewBinding = this.binding;
            if (worldViewBinding == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding = null;
            }
            worldViewBinding.voiceStatusView3d.setChatterID(null);
        }
        super.onStop();
    }

    public final void onStopFlyingButton() {
        if (this.avatarControl != null) {
            SLAvatarControl sLAvatarControl = this.avatarControl;
            Intrinsics.checkNotNull(sLAvatarControl);
            sLAvatarControl.stopFlying();
            updateObjectPanel();
        }
    }

    public final void onAnimSyncButton() {
        SLAvatarControl sLAvatarControl = this.avatarControl;
        int repairs = sLAvatarControl != null ? sLAvatarControl.resyncAnimations() : 0;
        Debug.Printf("AnimSync: manual resync, %d repairs", Integer.valueOf(repairs));
        Toast.makeText(this, R.string.description_anim_sync, 0).show();
    }

    /* BUILD 39 (release line): texture refresh button (below AnimSync in
       the top cluster). Mirrors onAnimSyncButton: run the refresh, log
       the count, and report it in a toast. */
    public final void onTextureRefreshButton() {
        WorldSurfaceView glView = this.mGLView;
        com.lumiyaviewer.lumiya.render.DrawableStore store = glView != null ? glView.getDrawableStore() : null;
        int refreshed = com.lumiyaviewer.lumiya.res.textures.TextureRefresher.refreshSceneTextures(store);
        Debug.Printf("TextureRefresh: manual refresh, %d textures", Integer.valueOf(refreshed));
        Toast.makeText(this, getString(R.string.texture_refresh_result, new Object[]{Integer.valueOf(refreshed)}), 0).show();
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(motionEvent, "motionEvent");
        switch (view.getId()) {
            case R.id.button_fly_downward /* com.lumiyaviewer.lumiya.R.id.button_fly_downward */:
                moveTouchEvent(16, motionEvent);
                return false;
            case R.id.button_fly_upward /* com.lumiyaviewer.lumiya.R.id.button_fly_upward */:
                moveTouchEvent(8, motionEvent);
                return false;
            case R.id.button_move_backward /* com.lumiyaviewer.lumiya.R.id.button_move_backward */:
                moveTouchEvent(4, motionEvent);
                return false;
            case R.id.button_move_forward /* com.lumiyaviewer.lumiya.R.id.button_move_forward */:
                moveTouchEvent(2, motionEvent);
                return false;
            case R.id.button_turn_left /* com.lumiyaviewer.lumiya.R.id.button_turn_left */:
                if (this.arrowsToTurn) {
                    SLAvatarControl control = this.avatarControl;
                    if (control != null) {
                        if (this.manualCamMode && this.camButtonEnabled) {
                            if (motionEvent.getActionMasked() == 0) {
                                control.startCameraManualControl(50.0f, 0.0f, 0.0f, 0.0f);
                            } else if (motionEvent.getActionMasked() == 1
                                    || motionEvent.getActionMasked() == 3) {
                                control.stopCameraManualControl();
                            }
                        } else if (motionEvent.getActionMasked() == 0) {
                            control.startTurning(50.0f);
                        } else if (motionEvent.getActionMasked() == 1
                                || motionEvent.getActionMasked() == 3) {
                            control.stopTurning();
                        }
                    }
                } else {
                    moveTouchEvent(32, motionEvent);
                }
                return false;
            case R.id.button_turn_right /* com.lumiyaviewer.lumiya.R.id.button_turn_right */:
                if (this.arrowsToTurn) {
                    SLAvatarControl control2 = this.avatarControl;
                    if (control2 != null) {
                        if (this.manualCamMode && this.camButtonEnabled) {
                            if (motionEvent.getActionMasked() == 0) {
                                control2.startCameraManualControl(-50.0f, 0.0f, 0.0f, 0.0f);
                            } else if (motionEvent.getActionMasked() == 1
                                    || motionEvent.getActionMasked() == 3) {
                                control2.stopCameraManualControl();
                            }
                        } else if (motionEvent.getActionMasked() == 0) {
                            control2.startTurning(-50.0f);
                        } else if (motionEvent.getActionMasked() == 1
                                || motionEvent.getActionMasked() == 3) {
                            control2.stopTurning();
                        }
                    }
                } else {
                    moveTouchEvent(64, motionEvent);
                }
                return false;
            default:
                return false;
        }
    }

    /* BUILD 9.64: a popup arriving while the GUI is
     * idle-faded wakes it (alpha back, gating lifted via
     * buttonsRestoreTask) so Allow/Deny are visible and
     * tappable on the first tap. Fade stays suppressed
     * while the popup is displayed. */
    @Override
    public void onNewObjectPopup(SLChatEvent chatEvent) {
        super.onNewObjectPopup(chatEvent);
        if (chatEvent != null) {
            this.mHandler.post(this.buttonsRestoreTask);
            beginCountingButtonsFade();
        }
    }

    @Override // android.app.Activity
    public void onUserInteraction() {
        super.onUserInteraction();
        if (this.chatPanelOpen) {
            return;
        }
        Debug.Printf("ButtonsFade: some user interaction", new Object[0]);
        this.mHandler.post(this.buttonsRestoreTask);
        beginCountingButtonsFade();
        beginCountingObjectDeselect();
    }

    public final void processScreenshot(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        if (this.photoCapturePending) { // BUILD 9.123
            this.photoCapturePending = false;
            onPhotoCaptured(bitmap);
            return;
        }
        try {
            File dir = new File(getCacheDir(), "screenshots");
            dir.mkdirs();
            File file = new File(dir, "Lumiya-" + new SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US).format(new Date()) + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream);
            outputStream.close();
            Uri uriForFile = FileProvider.getUriForFile(this, getString(R.string.file_provider_authority), file);
            SLAgentCircuit data = this.agentCircuit.getData();
            String agentSLURL = data != null ? data.getAgentSLURL() : null;
            String text = agentSLURL != null ? getString(R.string.screenshot_taken_slurl, new Object[]{agentSLURL}) : getString(R.string.screenshot_taken_lumiya);
            Intrinsics.checkNotNull(text);
            Intent intent = new Intent();
            intent.setAction("android.intent.action.SEND");
            intent.putExtra("android.intent.extra.TEXT", text);
            intent.putExtra("android.intent.extra.STREAM", uriForFile);
            intent.putExtra("android.intent.extra.SUBJECT", "Screenshot from Lumiya");
            intent.setType("image/jpeg");
            intent.setFlags(1);
            startActivity(Intent.createChooser(intent, getString(R.string.export_screenshot_to)));
        } catch (Exception e) {
            Toast.makeText(this, R.string.failed_to_make_screenshot, 0).show();
        }
    }

    public final void rendererAdvancedRenderingChanged() {
        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }

    public final void rendererShaderCompileError() {
        /* BUILD 9.5-diag: stage the launch-fallback
         * auto-uncheck (Marcus path) before it happens. */
        Toast.makeText(this, "Advanced rendering is not available on your hardware. Falling back to basic rendering.", 1).show();
        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).edit();
        Intrinsics.checkNotNullExpressionValue(editor, "edit(...)");
        editor.putBoolean("advanced_rendering", false);
        editor.commit();
        finish();
        startActivity(new Intent(this, getClass()));
    }

    public final void rendererSurfaceCreated() {
        SLDrawDistance sLDrawDistance = this.drawDistance;
        if (sLDrawDistance != null) {
            sLDrawDistance.Enable3DView(this.prefDrawDistance);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ScriptDialogHandler
    public void setLastTouchUUID(UUID uuid) {
        this.lastTouchUUID = uuid;
    }

    public final void setTouchedObject(SLObjectInfo objectInfo) {
        if (objectInfo != null) {
            this.lastTouchUUID = objectInfo.getId();
            if (this.lastTouchUUID != null) {
                Debug.Log("Touch: Last touched object set to " + this.lastTouchUUID);
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DetailsActivity
    public Fragment showDetailsFragment(Class<? extends Fragment> cls, Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(cls, "cls");
        Intrinsics.checkNotNullParameter(intent, "intent");
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        if (this.chatPanelOpen) {
            closeChatPanel();
        }
        WorldViewBinding worldViewBinding = this.binding;
        WorldViewBinding worldViewBinding2 = null;
        if (worldViewBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            worldViewBinding = null;
        }
        worldViewBinding.details.setVisibility(0);
        if (!this.isSplitScreen) {
            WorldViewBinding worldViewBinding3 = this.binding;
            if (worldViewBinding3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
                worldViewBinding3 = null;
            }
            worldViewBinding3.worldOverlaysContainer.setVisibility(8);
            WorldViewBinding worldViewBinding4 = this.binding;
            if (worldViewBinding4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("binding");
            } else {
                worldViewBinding2 = worldViewBinding4;
            }
            worldViewBinding2.voiceStatusView3d.disableMic();
        }
        FadingTextViewLog fadingTextViewLog = this.fadingTextViewLog;
        if (fadingTextViewLog != null) {
            fadingTextViewLog.clearChatEvents();
        }
        return super.showDetailsFragment(cls, intent, bundle);
    }
}
