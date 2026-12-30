package com.lumiyaviewer.lumiya.slproto.objects;

import kotlin.text.KtTextDefaults;

import android.opengl.Matrix;
import androidx.constraintlayout.motion.widget.Key;
import androidx.core.view.MotionEventCompat;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.MatrixStack;
import com.lumiyaviewer.lumiya.render.animesh.ControlAvatars;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatar;
import com.lumiyaviewer.lumiya.render.avatar.DrawableAvatarStub;
import com.lumiyaviewer.lumiya.render.spatial.DrawListObjectEntry;
import com.lumiyaviewer.lumiya.render.spatial.DrawListPrimEntry;
import com.lumiyaviewer.lumiya.render.spatial.SpatialIndex;
import com.lumiyaviewer.lumiya.render.spatial.SpatialObjectIndex;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.messages.ImprovedTerseObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectAnimation;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectProperties;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdate;
import com.lumiyaviewer.lumiya.slproto.messages.ObjectUpdateCompressed;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterial;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import com.lumiyaviewer.lumiya.media.MediaSurfaceManager;
import com.lumiyaviewer.lumiya.media.MediaPolicy;
import com.lumiyaviewer.lumiya.slproto.prims.FaceMedia;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient;
import com.lumiyaviewer.lumiya.slproto.prims.SLMediaEntry;
import com.lumiyaviewer.lumiya.slproto.prims.PartSysData;
import com.lumiyaviewer.lumiya.slproto.prims.PrimDrawParams;
import com.lumiyaviewer.lumiya.slproto.prims.PrimParamsPool;
import com.lumiyaviewer.lumiya.slproto.prims.PrimVolumeParams;
import com.lumiyaviewer.lumiya.slproto.prims.TextureAnimState;
import com.lumiyaviewer.lumiya.slproto.textures.MutableSLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntryFace;
import com.lumiyaviewer.lumiya.slproto.types.LLQuaternion;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLTersePacking;
import com.lumiyaviewer.lumiya.slproto.types.Vector3Array;
import com.lumiyaviewer.lumiya.utils.Identifiable;
import com.lumiyaviewer.lumiya.utils.IdentityMatrix;
import com.lumiyaviewer.lumiya.utils.LinkedTreeNode;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLObjectInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000ü\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0010\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0010\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0005\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0014\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0012\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u0015\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0005\b&\u0018\u0000 ¿\u00012\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u0003:\u0002¿\u0001B\u0005¢\u0006\u0002\u0010\u0004J\u000e\u0010h\u001a\u00020i2\u0006\u0010j\u001a\u00020kJ\u000e\u0010l\u001a\u00020i2\u0006\u0010j\u001a\u00020mJ\u000e\u0010l\u001a\u00020i2\u0006\u0010j\u001a\u00020nJ\u000e\u0010o\u001a\u00020i2\u0006\u0010j\u001a\u00020pJ\u0010\u0010q\u001a\u00020i2\u0006\u0010r\u001a\u00020sH\u0002J\u000e\u0010t\u001a\u00020i2\u0006\u0010u\u001a\u00020\u0000J\u0012\u0010v\u001a\u00020i2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0002J\u0012\u0010w\u001a\u00020i2\b\u0010x\u001a\u0004\u0018\u00010yH\u0002J\u0010\u0010z\u001a\u00020\u00062\u0006\u0010{\u001a\u00020\u0006H\u0002J\u0012\u0010|\u001a\u0004\u0018\u00010c2\u0006\u0010}\u001a\u00020cH\u0002J\u0006\u0010~\u001a\u00020iJ\n\u0010\u007f\u001a\u0004\u0018\u00010\u001aH$J\b\u0010\u0080\u0001\u001a\u00030\u0081\u0001J\t\u0010\u0082\u0001\u001a\u0004\u0018\u00010\u0000J\u0007\u0010\u0083\u0001\u001a\u00020\u0017J\t\u0010\u0084\u0001\u001a\u0004\u0018\u00010\u001aJ\f\u0010\u0085\u0001\u001a\u0005\u0018\u00010\u0086\u0001H\u0002J\t\u0010\u0087\u0001\u001a\u0004\u0018\u00010\u001aJ\t\u0010\u0088\u0001\u001a\u0004\u0018\u00010\u001fJ\t\u0010\u0089\u0001\u001a\u00020\u0002H\u0016J\t\u0010\u008a\u0001\u001a\u00020\u0017H\u0016J\u0007\u0010\u008b\u0001\u001a\u00020>J.\u0010\u008c\u0001\u001a\u00020i2\b\u0010\u008d\u0001\u001a\u00030\u008e\u00012\u0007\u0010\u008f\u0001\u001a\u00020!2\b\u0010\u0090\u0001\u001a\u00030\u0081\u00012\b\u0010\u0091\u0001\u001a\u00030\u0081\u0001J\t\u0010\u0092\u0001\u001a\u0004\u0018\u00010\u0002J\t\u0010\u0093\u0001\u001a\u0004\u0018\u00010\u0000J\t\u0010\u0094\u0001\u001a\u0004\u0018\u00010GJ\t\u0010\u0095\u0001\u001a\u0004\u0018\u00010IJ\u0007\u0010\u0096\u0001\u001a\u00020\u0000J\t\u0010\u0097\u0001\u001a\u0004\u0018\u00010NJ\u0007\u0010\u0098\u0001\u001a\u00020\u0017J(\u0010\u0099\u0001\u001a\u00030\u009a\u00012\b\u0010\u009b\u0001\u001a\u00030\u009a\u00012\b\u0010\u009c\u0001\u001a\u00030\u009a\u00012\b\u0010\u009d\u0001\u001a\u00030\u009e\u0001H\u0002J\u0007\u0010\u009f\u0001\u001a\u00020!J\t\u0010 \u0001\u001a\u00020!H&J\u0007\u0010¡\u0001\u001a\u00020!J\u0007\u0010¢\u0001\u001a\u00020!J\u0007\u0010£\u0001\u001a\u00020!J\u0007\u0010¤\u0001\u001a\u00020!J/\u0010¥\u0001\u001a\u00020!2\u0007\u0010¦\u0001\u001a\u00020s2\u0007\u0010§\u0001\u001a\u00020\u00062\b\u0010¨\u0001\u001a\u00030©\u00012\u0007\u0010ª\u0001\u001a\u00020cH\u0082 J\t\u0010«\u0001\u001a\u00020iH\u0016J\u0015\u0010¬\u0001\u001a\u00020i2\n\u0010\u00ad\u0001\u001a\u0005\u0018\u00010®\u0001H\u0014J\u0012\u0010¯\u0001\u001a\u00020i2\u0007\u0010°\u0001\u001a\u00020\u0017H\u0002J\u000f\u0010±\u0001\u001a\u00020i2\u0006\u0010u\u001a\u00020\u0000J\u0007\u0010²\u0001\u001a\u00020iJ\u000f\u0010³\u0001\u001a\u00020i2\u0006\u0010 \u001a\u00020!J\u000f\u0010´\u0001\u001a\u00020i2\u0006\u0010F\u001a\u00020GJ\u001b\u0010µ\u0001\u001a\u00020\u00062\u0007\u0010¶\u0001\u001a\u00020\u00062\u0007\u0010·\u0001\u001a\u00020cH\u0002J\t\u0010¸\u0001\u001a\u00020iH\u0002J\u001e\u0010¹\u0001\u001a\u00020i2\n\u0010º\u0001\u001a\u0005\u0018\u00010»\u00012\u0007\u0010\u008f\u0001\u001a\u00020!H\u0002J\u0010\u0010¹\u0001\u001a\u00020i2\u0007\u0010\u008f\u0001\u001a\u00020!J\u0010\u0010¼\u0001\u001a\u00020i2\u0007\u0010\u008f\u0001\u001a\u00020!J\u0012\u0010½\u0001\u001a\u00020I2\u0007\u0010¾\u0001\u001a\u00020IH\u0002R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0007\u0010\b\"\u0004\b\t\u0010\nR\u001c\u0010\u000b\u001a\u0004\u0018\u00010\u0002X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR\u001a\u0010\u0010\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\b\"\u0004\b\u0012\u0010\nR\u001c\u0010\u0013\u001a\u0004\u0018\u00010\u0002X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\r\"\u0004\b\u0015\u0010\u000fR\u0012\u0010\u0016\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0018\u001a\n\u0012\u0004\u0012\u00020\u001a\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u001b\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\b\"\u0004\b\u001d\u0010\nR\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010 \u001a\u00020!X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b \u0010\"\"\u0004\b#\u0010$R\u001a\u0010%\u001a\u00020!X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010\"\"\u0004\b&\u0010$R\u001a\u0010'\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010\b\"\u0004\b)\u0010\nR\u0012\u0010*\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010+\u001a\u00020!X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b,\u0010\"\"\u0004\b-\u0010$R\u001a\u0010.\u001a\u00020!X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b/\u0010\"\"\u0004\b0\u0010$R\u001a\u00101\u001a\u000202X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b3\u00104\"\u0004\b5\u00106R\u001a\u00107\u001a\u000208X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b9\u0010:\"\u0004\b;\u0010<R\u000e\u0010=\u001a\u00020>X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010?\u001a\u0004\u0018\u00010\u00028\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u001a\u0010@\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bA\u0010\b\"\u0004\bB\u0010\nR\u0012\u0010C\u001a\u00020\u00068\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010D\u001a\u0004\u0018\u00010E8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0010\u0010F\u001a\u0004\u0018\u00010GX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010H\u001a\u0004\u0018\u00010IX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010J\u001a\u0004\u0018\u00010IX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010K\u001a\b\u0012\u0004\u0012\u00020\u00020LX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010M\u001a\u0004\u0018\u00010NX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010O\u001a\u00020\u0006X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bP\u0010\b\"\u0004\bQ\u0010\nR\u001a\u0010R\u001a\u00020SX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bT\u0010U\"\u0004\bV\u0010WR\u0012\u0010X\u001a\u00020\u00178\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R \u0010Y\u001a\b\u0012\u0004\u0012\u00020\u00000ZX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b[\u0010\\\"\u0004\b]\u0010^R\u001c\u0010_\u001a\u0004\u0018\u00010\u0002X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b`\u0010\r\"\u0004\ba\u0010\u000fR\u001c\u0010b\u001a\u0004\u0018\u00010cX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bd\u0010e\"\u0004\bf\u0010g¨\u0006À\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "Lcom/lumiyaviewer/lumiya/utils/Identifiable;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterialStore$MaterialListener;", "()V", "UpdateFlags", "", "getUpdateFlags", "()I", "setUpdateFlags", "(I)V", "attachedToUUID", "getAttachedToUUID", "()Ljava/util/UUID;", "setAttachedToUUID", "(Ljava/util/UUID;)V", "attachmentID", "getAttachmentID", "setAttachmentID", "creatorUUID", "getCreatorUUID", "setCreatorUUID", "description", "", "drawListEntry", "Ljava/lang/ref/WeakReference;", "Lcom/lumiyaviewer/lumiya/render/spatial/DrawListObjectEntry;", "hierLevel", "getHierLevel", "setHierLevel", "hoverText", "Lcom/lumiyaviewer/lumiya/slproto/objects/HoverText;", "isAttachment", "", "()Z", "setAttachment", "(Z)V", "isDead", "setDead", "localID", "getLocalID", "setLocalID", "name", "nameKnown", "getNameKnown", "setNameKnown", "nameRequested", "getNameRequested", "setNameRequested", "nameRequestedAt", "", "getNameRequestedAt", "()J", "setNameRequestedAt", "(J)V", "objRadius", "", "getObjRadius", "()F", "setObjRadius", "(F)V", "objectCoords", "Lcom/lumiyaviewer/lumiya/slproto/types/Vector3Array;", "ownerUUID", "parentID", "getParentID", "setParentID", "particleBlockCRC", "particleData", "Lcom/lumiyaviewer/lumiya/slproto/prims/PartSysData;", "payInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "primDrawParams", "Lcom/lumiyaviewer/lumiya/slproto/prims/PrimDrawParams;", "rawDrawParams", "registeredMaterialIDs", "", Key.ROTATION, "Lcom/lumiyaviewer/lumiya/slproto/types/LLQuaternion;", "salePrice", "getSalePrice", "setSalePrice", "saleType", "", "getSaleType", "()B", "setSaleType", "(B)V", "touchName", "treeNode", "Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;", "getTreeNode", "()Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;", "setTreeNode", "(Lcom/lumiyaviewer/lumiya/utils/LinkedTreeNode;)V", "uuid", "getUuid", "setUuid", "worldMatrix", "", "getWorldMatrix", "()[F", "setWorldMatrix", "([F)V", "ApplyObjectProperties", "", "objectData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectProperties$ObjectData;", "ApplyObjectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdateCompressed$ObjectData;", "ApplyTerseObjectUpdate", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedTerseObjectUpdate$ObjectData;", "ParseObjectData", "byteBuffer", "Ljava/nio/ByteBuffer;", "addChild", "objectInfo", "applyHoverText", "applyParticleBlock", "psBlock", "", "attachmentIDFromState", "i", "calculateWorldMatrix", "floats3", "clearDrawListEntry", "createDrawListEntry", "getAbsolutePosition", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "getAttachedTo", "getDescription", "getDrawListEntry", "getDrawableObject", "Lcom/lumiyaviewer/lumiya/render/DrawableObject;", "getExistingDrawListEntry", "getHoverText", "getId", "getName", "getObjectCoords", "getObjectExtents", "matrixStack", "Lcom/lumiyaviewer/lumiya/render/MatrixStack;", "z", "vector3", "vector33", "getOwnerUUID", "getParentObject", "getPayInfo", "getPrimDrawParams", "getRootPrim", "getRotation", "getTouchName", "gltfFace", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntryFace;", "source", "defaultFace", "material", "Lcom/lumiyaviewer/lumiya/slproto/prims/GLTFMaterial;", "hasTouchableChildren", "isAvatar", "isAvatarSittingOn", "isMyAttachment", "isPayable", "isTouchable", "nativeApplyObjectUpdate", "dataBuffer", "length", "outInts", "", "outFloats", "onGLTFMaterialChanged", "onTexturesUpdate", "textureEntry", "Lcom/lumiyaviewer/lumiya/slproto/textures/SLTextureEntry;", "parseNameValuePairs", "str", "removeChild", "removeFromSpatialIndex", "setIsAttachmentAll", "setPayInfo", "tintRGBA", "stored", "factor", "updateAttachments", "updateSpatialIndex", "spatialObjectIndex", "Lcom/lumiyaviewer/lumiya/render/spatial/SpatialObjectIndex;", "updateWorldMatrix", "withGLTFMaterials", "raw", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLObjectInfo implements Identifiable<UUID>, GLTFMaterialStore.MaterialListener, SLMaterialStore.MaterialListener, SLMediaDataClient.MediaDataListener {
    private static int OBJ_COORD_POSITION;
    private static boolean isNativeLoaded;
    private int UpdateFlags;
    private UUID attachedToUUID;
    private int attachmentID;
    private UUID creatorUUID;
    private WeakReference<DrawListObjectEntry> drawListEntry;
    private int hierLevel;
    private HoverText hoverText;
    private boolean isAttachment;
    private boolean isDead;
    private int localID;
    private boolean nameKnown;
    private boolean nameRequested;
    private long nameRequestedAt;
    private float objRadius;
    public UUID ownerUUID;
    private int parentID;
    public int particleBlockCRC;
    public PartSysData particleData;
    /* BUILD 9.23: delivery generation of the particle block.
     * Incremented on EVERY delivery of a non-null block (full
     * ObjectUpdate PSBlock, compressed legacy 0x8, compressed
     * new-format 0x400), even when the CRC is unchanged.
     * SLParticleSim's per-frame reconcile creates a source only
     * for a generation it has not already consumed/expired:
     * Firestorm creates sources on unpack (delivery), never on
     * mere continued presence of the block, so a finite-maxAge
     * system (teleport effects) that has expired must not be
     * resurrected by reconcile while no new block arrives. A
     * script re-setting the same system delivers the block
     * again, bumps this, and the effect plays again. */
    public int particleBlockGeneration;
    private PayInfo payInfo;
    private PrimDrawParams primDrawParams;
    private PrimDrawParams rawDrawParams;
    /* BUILD 9.135 allocation round 3: last TE bytes
     * + parsed entry for byte-identical redelivery
     * reuse, and the last withMaterials pass key/
     * result for the unchanged-delivery short-
     * circuit. Both gated by gl_gc_reduction; OFF
     * never reads or writes them. */
    private byte[] lastTeBytes9135;
    private SLTextureEntry lastTeEntry9135;
    private PrimDrawParams lastRaw9135;
    private PrimDrawParams lastEffective9135;
    private boolean lastMaterialsOn9135;
    private boolean lastTerse9135;
    private boolean lastTeCarried9135;
    private SLMediaEntry[] lastMediaEntries9135;
    private int lastMediaSignature9135;
    // BUILD 45: the ANIMATED flag as parsed from THIS object's own
    // update data, recorded at parse time by both ApplyObjectUpdate
    // paths (see recordAnimatedObjectFlag). isAnimatedObject()
    // reads this field and nothing else: the classification that
    // routes a linkset to a control avatar is a property of the
    // object's data, decided when that data is parsed -- it is NOT
    // re-derived from the current pooled draw params, which the
    // full-update, compressed-update and GLTF-poke paths each
    // replace wholesale, and whose value at any later instant made
    // the routing a function of params-replacement timing (the
    // build-43 club capture: a wearer-rigged pelvis linkset with no
    // animesh in the scene classified cav=1 at both landings and
    // split 23/24 at a rebuild). The field changes only when this
    // object's own update data is re-parsed carrying a different
    // flag, so the classification is stable across every rebuild.
    private boolean animatedObjectFlag;
    private LLQuaternion rotation;
    private int salePrice;
    private byte saleType;
    private UUID uuid;
    private float[] worldMatrix;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static int AGENT_ATTACH_MASK = 240;
    private static int AGENT_ATTACH_OFFSET = 4;
    private static int FLAGS_ALLOW_INVENTORY_DROP = 65536;
    private static int FLAGS_ANIM_SOURCE = 2097152;
    private static int FLAGS_CAMERA_DECOUPLED = 1048576;
    private static int FLAGS_CAMERA_SOURCE = 4194304;
    private static int FLAGS_CAST_SHADOWS = 8388608;
    private static int FLAGS_CREATE_SELECTED = 2;
    private static int FLAGS_HANDLE_TOUCH = 128;
    private static int FLAGS_INCLUDE_IN_SEARCH = 32768;
    private static int FLAGS_INVENTORY_EMPTY = 2048;
    private static int FLAGS_JOINT_HINGE = 4096;
    private static int FLAGS_JOINT_LP2P = 16384;
    private static int FLAGS_JOINT_P2P = 8192;
    private static int FLAGS_OBJECT_ANY_OWNER = 16;
    private static int FLAGS_OBJECT_COPY = 8;
    private static int FLAGS_OBJECT_GROUP_OWNED = 262144;
    private static int FLAGS_OBJECT_MODIFY = 4;
    private static int FLAGS_OBJECT_MOVE = 256;
    private static int FLAGS_OBJECT_OWNER_MODIFY = SLMoveEvents.AGENT_CONTROL_LBUTTON_DOWN;
    private static int FLAGS_OBJECT_TRANSFER = 131072;
    private static int FLAGS_OBJECT_YOU_OWNER = 32;
    private static int FLAGS_PHANTOM = 1024;
    private static int FLAGS_SCRIPTED = 64;
    private static int FLAGS_TAKES_MONEY = 512;
    private static int FLAGS_TEMPORARY = 1073741824;
    private static int FLAGS_TEMPORARY_ON_REZ = SLMoveEvents.AGENT_CONTROL_LBUTTON_UP;
    private static int FLAGS_USE_PHYSICS = 1;
    private static int FLAGS_ZLIB_COMPRESSED = Integer.MIN_VALUE;
    private static int OBJ_COORD_SCALE = 1;
    private static int OBJ_COORD_VELOCITY = 2;
    private static int OBJ_COORD_WORLD_CENTER = 3;
    private static int PAY_DEFAULT = -2;
    private static int PAY_HIDE = -1;
    private Set<UUID> registeredMaterialIDs = SetsKt.emptySet();
    /* BUILD 9.103: delivery provenance for the Dev
     * scan -- last route that delivered params to
     * this object (full/compressed/terse/light/
     * extendedMesh/renderMaterial/poke), the
     * extra-params block census of that delivery
     * (types:sizes incl. 128, or absent), and when.
     * This is the field that separates "sim sent no
     * PARAMS_RENDER_MATERIAL block" from "block
     * delivered but IDs lost" for PBR objects whose
     * RenderMaterialIDs is null (kitchen cabinets).
     * Read-only diagnostics; no behaviour reads it. */
    public volatile String lastDeliveryRoute = "none";
    public volatile String lastExtraParamsCensus = "absent";
    public volatile long lastDeliveryAtMillis;
    /* BUILD 9.110: llSetTextureAnim state. Held here,
     * outside pooled PrimDrawParams (anim-only updates
     * must not churn prim rebuilds; DrawableObject
     * reads it at draw time). Null = no anim block
     * held (absent block clears, Firestorm parity).
     * Counters/route are the dev scanner's proof of
     * presence/absence on the wire. */
    public volatile TextureAnimState textureAnim;
    public volatile int texAnimDeliveries;
    public volatile int texAnimClears;
    public volatile int texAnimMalformed;
    public volatile String texAnimLastRoute = "none";
    public volatile long texAnimLastAtMillis;

    public final TextureAnimState getTextureAnim() {
        return this.textureAnim;
    }

    /* Apply a delivered TextureAnim block (full route)
     * or its absence. Absent/short clears held state;
     * a present block replaces it with Firestorm reset
     * semantics (reset unless prior mode SMOOTH). */
    public final void applyTextureAnim(byte[] data,
            String route) {
        TextureAnimState next = TextureAnimState.parse(
                data, this.textureAnim,
                System.nanoTime());
        if (next == null) {
            if (this.textureAnim != null) {
                this.texAnimClears++;
            }
            this.textureAnim = null;
        } else {
            this.textureAnim = next;
            this.texAnimDeliveries++;
        }
        this.texAnimLastRoute = route;
        this.texAnimLastAtMillis =
                System.currentTimeMillis();
    }

    /* Compressed route: flag 0x40 present with a
     * locatable 16-byte block applies it; flag absent
     * clears; flag present but unlocatable (TE length
     * unreadable / truncated) keeps held state and
     * counts malformed -- a misaligned read must not
     * clear a live animation. */
    public final void applyCompressedTextureAnim(
            boolean present, byte[] data) {
        if (!present) {
            applyTextureAnim(null, "compressed-absent");
        } else if (data == null
                || data.length < TextureAnimState
                        .WIRE_LENGTH) {
            this.texAnimMalformed++;
            this.texAnimLastRoute =
                    "compressed-malformed";
            this.texAnimLastAtMillis =
                    System.currentTimeMillis();
        } else {
            applyTextureAnim(data, "compressed");
        }
    }

    /* BUILD 9.121: compressed TextureAnim wire shape.
     * Scan _43 selected '1 Prim Mesh Snow by Felix':
     * mode=16 face=0 size=0x0 start=9.1503E-41
     * length=0 rate=1.0, raw=1000000013ff0000
     * 000000000000803f -- frozen snow. The compressed
     * route read the 16-byte block AT teEnd, but the
     * wire carries a U32 length prefix (16) first:
     * 10 00 00 00 | 13 ff 00 00 (mode 0x13 =
     * ON|LOOP|SMOOTH, face -1, size 0x0) | start 0.0
     * | length 1.0 | rate. Reading at teEnd shifted
     * every field by 4 (mode 0x10 = SMOOTH without
     * ON, length 0), so the animation never ran.
     * Validate the prefix: anything but 16 (or a
     * truncated block) is malformed -- return null so
     * applyCompressedTextureAnim keeps held state
     * instead of clearing/misparsing a live anim.
     * Prefix read little-endian by hand so the check
     * does not depend on buffer order. Full route
     * unaffected (its block arrives length-stripped). */
    public static byte[] compressedTextureAnimBlock(
            ByteBuffer buffer, int teEnd) {
        if (buffer == null || teEnd < 0
                || teEnd + 4 + TextureAnimState.WIRE_LENGTH
                        > buffer.capacity()) {
            return null;
        }
        int len = (buffer.get(teEnd) & 255)
                | ((buffer.get(teEnd + 1) & 255) << 8)
                | ((buffer.get(teEnd + 2) & 255) << 16)
                | ((buffer.get(teEnd + 3) & 255) << 24);
        if (len != TextureAnimState.WIRE_LENGTH) {
            return null;
        }
        byte[] block =
                new byte[TextureAnimState.WIRE_LENGTH];
        for (int k = 0; k < block.length; k++) {
            block[k] = buffer.get(teEnd + 4 + k);
        }
        return block;
    }

    /* BUILD 9.121: the 0x400 new-format particle
     * block follows the TE, plus the whole compressed
     * TextureAnim field when flag 0x40 is present:
     * U32 length prefix + 16-byte block = 20, not the
     * 16 assumed before (that landed the particle
     * validation 4 bytes early whenever both flags
     * were present). Particle-only (no 0x40) is
     * unchanged: block starts at teEnd. The 94-98
     * remaining / getInt==68 validation at the call
     * site is unchanged and now measures from the
     * true particle start. */
    public static int compressedParticleBlockOffset(
            int teEnd, boolean hasTextureAnim) {
        return teEnd + (hasTextureAnim
                ? 4 + TextureAnimState.WIRE_LENGTH : 0);
    }
    /* BUILD 9.108: cabinet PBR recovery. Nessa confirms
     * the cabinets are authored PBR, but no 128 block is
     * held for any cabinet prim. Two defences:
     * (1) preservation -- a delivery whose extra params
     * carry no 128 block must not clobber held
     * RenderMaterialIDs (compressed/full routes replace
     * volume params wholesale; Firestorm merges extra
     * params into the existing prim). An explicit 128
     * block (even empty = authored clear) still wins.
     * (2) selection probe -- a picked prim with no held
     * 128 block is asked for again in full
     * (SLAgentCircuit RequestMultipleObjects cache-miss,
     * Firestorm requestObjectUpdate parity), bounded
     * there by the 60 s probe cooldown. BUILD 9.113:
     * the background sweep that also used (2) is
     * deleted (materials desk P3: 1,017 background
     * sends over two scans, zero landed -- no legacy/
     * shiny signature distinguishes authored legacy
     * from authored PBR with a missing block). */
    public static boolean censusHas128(String census) {
        return census != null && census.contains("128:");
    }

    public static boolean preserveRenderMaterialIDs(
            PrimVolumeParams next,
            PrimVolumeParams stored) {
        if (next == null || stored == null) return false;
        if (next.RenderMaterialIDs != null
                && !next.RenderMaterialIDs.isEmpty()) {
            return false;
        }
        if (censusHas128(next.extraParamsCensus)) {
            return false;
        }
        if (stored.RenderMaterialIDs == null
                || stored.RenderMaterialIDs.isEmpty()) {
            return false;
        }
        next.RenderMaterialIDs = stored.RenderMaterialIDs;
        return true;
    }

    /* BUILD 9.113 (materials desk P4): selection-probe
     * predicate. A prim is probed when it holds no
     * RenderMaterialIDs map (null/empty) and its last
     * extra-params census carried no 128 block. The
     * legacy-or-shiny requirement is dropped: a pure-PBR
     * prim (shiny 0, no legacy ID) was skipped by its
     * own probe, and the cabinets are exactly the prims
     * whose authored state cannot be inferred from
     * legacy/shiny fields. The picked linkset is the
     * bound (cap + 60 s cooldown in SLAgentCircuit), so
     * the broad predicate costs one small message. */
    public static boolean needsRenderMaterialRecoveryForSelection(
            java.util.HashMap<Integer, UUID> map,
            String census) {
        return (map == null || map.isEmpty())
                && !censusHas128(census);
    }

    /* BUILD 9.114: held glTF material IDs (copy), for
     * the selection clear of terminal glTF failures in
     * SLAgentCircuit. Empty when no 128 block is held
     * (cabinets) -- the probe path handles those. */
    public final java.util.List<UUID> heldRenderMaterialIDs() {
        PrimDrawParams current = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (current == null
                || current.getVolumeParams() == null
                || current.getVolumeParams().RenderMaterialIDs
                        == null) {
            return java.util.Collections.emptyList();
        }
        return new java.util.ArrayList<>(
                current.getVolumeParams()
                        .RenderMaterialIDs.values());
    }

    public final boolean needsRenderMaterialRecoveryForSelection() {
        PrimDrawParams current = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (current == null
                || current.getVolumeParams() == null) {
            return false;
        }
        return needsRenderMaterialRecoveryForSelection(
                current.getVolumeParams().RenderMaterialIDs,
                this.lastExtraParamsCensus);
    }

    private void preserveHeldRenderMaterialIDs(
            PrimVolumeParams next) {
        PrimDrawParams stored = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (stored != null) {
            preserveRenderMaterialIDs(next,
                    stored.getVolumeParams());
        }
    }

    public final void noteDelivery(String route,
                                   String census) {
        this.lastDeliveryRoute = route;
        if (census != null) {
            this.lastExtraParamsCensus = census;
        }
        this.lastDeliveryAtMillis =
                System.currentTimeMillis();
    }
    /* BUILD 9.103 (D2) + 9.106: PBR ID resolution with
     * Firestorm TE-expansion inheritance. Firestorm
     * setNumTEs copies the LAST original TE's render-
     * material ID and override into every newly created
     * TE (llviewerobject.cpp:5436-5462). 9.103 inherited
     * face 0 only for single-face TEs, so a 2-TE prim
     * with 8 mesh submeshes shaded faces 2..7 legacy and
     * lost face-0 overrides on expanded faces. Now:
     * exact key wins (zero/override-null exact = authored
     * no material); a face beyond the TE count (highest
     * set faceMask bit + 1, min 1) inherits the last TE's
     * ID, and resolvePbrSourceFace returns that source
     * face so the override lookup inherits too. An absent
     * key inside the TE count stays authored absence. */
    public static int resolvePbrSourceFace(
            java.util.HashMap<Integer, UUID> map,
            long faceMask, int face) {
        if (map == null || map.isEmpty()) {
            return -1;
        }
        if (map.containsKey(Integer.valueOf(face))) {
            UUID id = map.get(Integer.valueOf(face));
            return isNoPbrMaterial(id) ? -1 : face;
        }
        int teCount = faceMask == 0L ? 1
                : 64 - Long.numberOfLeadingZeros(faceMask);
        if (face < teCount) {
            return -1;
        }
        int source = teCount - 1;
        UUID id = map.get(Integer.valueOf(source));
        return isNoPbrMaterial(id) ? -1 : source;
    }
    static boolean isNoPbrMaterial(UUID id) {
        return id == null
                || (id.getMostSignificantBits() == 0
                    && id.getLeastSignificantBits() == 0)
                || (id.getMostSignificantBits() == -1L
                    && id.getLeastSignificantBits() == -1L);
    }
    public static UUID resolvePbrID(
            java.util.HashMap<Integer, UUID> map,
            long faceMask, int face) {
        int source = resolvePbrSourceFace(map, faceMask, face);
        return source < 0 ? null
                : map.get(Integer.valueOf(source));
    }
    /* BUILD 9.116: empty-128 fallback (countertop red).
     * The 9.115-dev scans convicted the shape: census
     * [128:1], RenderMaterialIDs=map{} (count 0), no
     * legacy material, shiny=1, diffuse jp2 212 bytes
     * (blank solid), authored TE tint (127,43,43) muted
     * red. Firestorm renders marble because a glTF
     * material's baseColor replaces TE colour outright
     * (llface.cpp, see gltfFace); the sim serialises no
     * 128 IDs for these prims to Phoenix on any route
     * tried (33/33 replies, 0 with a block), so the
     * legacy tint -- a placeholder the PBR material
     * would have replaced -- is all that showed. An
     * empty-but-present 128 block is the held signal
     * that a render material exists server-side while
     * its IDs are withheld. Fallback, gated narrowly
     * (empty 128 + shiny + no legacy material ID +
     * Materials on): desaturate the tint to its max
     * channel, preserving value and alpha exactly, so
     * the blank diffuse reads pale neutral under the
     * shiny synthesis instead of red. This does NOT
     * recover the marble baseColor texture/factor --
     * that data is not held -- and authored legacy
     * colour on prims with no 128 block, a legacy
     * material, or shiny 0 is untouched. Materials
     * OFF keeps the raw TE (legacy appearance). */
    public static boolean empty128FallbackFace(
            boolean empty128Present, int shinyLevel,
            boolean hasLegacyMaterialID,
            boolean materialsOn) {
        return empty128Present && materialsOn
                && shinyLevel > 0 && !hasLegacyMaterialID;
    }
    /* BUILD 9.117: widen to ABSENT 128. The 9.116-dev
     * scans (_32/_33) showed the counter prims arrive
     * with extraParamsCensus=[] and
     * RenderMaterialIDs=null -- no 128 block at all, not
     * the empty [128:1] the 9.116 gate required -- so
     * the base stayed red while the top went grey.
     * Absent-128 is a far weaker signal than empty-128
     * (most authored legacy prims have no 128), so the
     * absent leg carries guardrails the empty leg does
     * not need: shiny, no legacy material, Materials
     * on, glow 0, opaque, and a MUTED strongly
     * chromatic tint (max-min >= 48, max >= 2*min,
     * max <= 200; counter fixture actual (127,43,43)
     * passes, vivid authored red (255,0,0) and pale
     * tints do not). Diffuse content cannot gate this:
     * the TE rewrite runs before decode, and the
     * counter diffuse (8b5fec65-8d8d-9dc5-cda8-
     * 8fdf2716e361, 128px, loaded, alphaOpaque=false
     * in scan _33) is not a proven blank texture --
     * hardcoding that UUID would fix one kitchen,
     * not the class. Honest tradeoff: an
     * authored muted burgundy/olive/navy shiny face
     * with no legacy material WILL desaturate while
     * Materials is on; Materials off is exact raw TE.
     * That is the price of the counter base without
     * the withheld glTF baseColor, which is still not
     * held and still not recovered by this. */
    public static boolean absent128FallbackFace(
            int shinyLevel, boolean hasLegacyMaterialID,
            boolean materialsOn, float glow,
            int storedRGBA) {
        if (!materialsOn || shinyLevel <= 0
                || hasLegacyMaterialID || glow > 0.0f) {
            return false;
        }
        int r = 255 - (storedRGBA & 255);
        int g = 255 - ((storedRGBA >> 8) & 255);
        int b = 255 - ((storedRGBA >> 16) & 255);
        int a = 255 - ((storedRGBA >> 24) & 255);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return a >= 250 && max - min >= 48
                && max >= 2 * min && max <= 200;
    }
    /* Stored RGBA (inverted bytes, low=R) -> neutral:
     * actual R=G=B=max(actual RGB), alpha byte exact.
     * Countertop fixture: stored 0x00d4d480, actual
     * (127,43,43,255) -> actual (127,127,127,255),
     * stored 0x00808080. Already-neutral and white
     * tints are identity. */
    public static int empty128FallbackTintRGBA(int stored) {
        int r = 255 - (stored & 255);
        int g = 255 - ((stored >> 8) & 255);
        int b = 255 - ((stored >> 16) & 255);
        int v = 255 - Math.max(r, Math.max(g, b));
        return (stored & 0xff000000) | (v << 16)
                | (v << 8) | v;
    }
    /* BUILD 9.106: Materials-toggle sweep registry.
     * Objects holding PBR IDs register weakly; a toggle
     * flip (RenderContext per-frame sampling, so Adaptive
     * poll flip-flop never sweeps) re-runs the existing
     * poke path over live objects on a background thread,
     * generation-guarded so a flip back aborts the stale
     * sweep. Without this, OFF->ON left TE base colour
     * unrewritten and unresolved faces placeholder-less
     * until redelivery; ON->OFF left PBR base colour
     * under classic shading. */
    private static final java.util.Set<SLObjectInfo>
            materialsSweepRegistry =
            java.util.Collections.synchronizedSet(
                    java.util.Collections.newSetFromMap(
                            new java.util.WeakHashMap<>()));
    private static final java.util.concurrent.atomic
            .AtomicInteger materialsSweepGeneration =
            new java.util.concurrent.atomic.AtomicInteger();
    public static void sweepMaterialsToggle() {
        final int generation =
                materialsSweepGeneration.incrementAndGet();
        final java.util.List<SLObjectInfo> snapshot;
        synchronized (materialsSweepRegistry) {
            snapshot = new java.util.ArrayList<>(
                    materialsSweepRegistry);
        }
        if (snapshot.isEmpty()) {
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                for (SLObjectInfo obj : snapshot) {
                    if (materialsSweepGeneration.get()
                            != generation) {
                        return;
                    }
                    try {
                        obj.onGLTFMaterialChanged();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }, "materials-toggle-sweep");
        t.setDaemon(true);
        t.start();
    }
    // BUILD 7.1: the TE field-11 legacy material IDs this
    // object has registered with SLMaterialStore (the
    // legacy twin of registeredMaterialIDs).
    private Set<UUID> registeredLegacyMaterialIDs = SetsKt.emptySet();
    /* BUILD 9.110: drop this object's legacy-material
     * registrations (object death, from SLParcelInfo);
     * without it the store kept notifying dead objects
     * and TTL re-ask stayed alive on stale listeners. */
    public final void unregisterLegacyMaterials() {
        Set<UUID> old = this.registeredLegacyMaterialIDs;
        if (old != null && !old.isEmpty()) {
            SLMaterialStore.INSTANCE.unregisterObject(
                    this, old);
        }
        this.registeredLegacyMaterialIDs = SetsKt.emptySet();
    }
    /* BUILD 9.114: glTF twin of the above, for the
     * region-reset drop path (killObject only dropped
     * the localID binding; listener refs survived
     * until GC and kept re-ask liveness alive). */
    public final void unregisterGLTFMaterials() {
        Set<UUID> old = this.registeredMaterialIDs;
        if (old != null && !old.isEmpty()) {
            GLTFMaterialStore.INSTANCE.unregisterObject(
                    this, old);
        }
        this.registeredMaterialIDs = SetsKt.emptySet();
    }
    // BUILD 8.0-diag (web media, Phase 0): the ObjectMedia
    // entries for this object, one per TE face, as last
    // delivered by SLMediaDataClient (null until the first
    // response lands). mediaMediaSignature is the hash of
    // the (face, texture ID) set the TE's media flags
    // currently name; when it changes, the entries are stale
    // and a fresh fetch is wanted. mediaFetchInFlight tracks
    // the outstanding ask so the application pass does not
    // re-ask on every delivery.
    private SLMediaEntry[] mediaEntries;
    private String mediaVersion;
    private int mediaSignature;
    private boolean mediaFetchInFlight;
    // BUILD 9.133 (webpage sync): the object update's
    // MediaURL version string, last seen. Firestorm
    // checkMediaURL refetches ObjectMedia on any change;
    // Phoenix discarded the field, so script/other-viewer
    // navigation never synced. mediaRefetchPending9133
    // covers a version change landing while a fetch is
    // already in flight (the client dedups asks).
    private String mediaUrl9133;
    private boolean mediaRefetchPending9133;
    // BUILD 9.0-diag (churn round 3, web-media-parity-
    // study.md): the teardown-suspect latch. 0 = clear
    // (armed); 1 = a media-less carried reading against
    // live media state has raised a suspect and the ONE
    // corroboration fetch is outstanding; 2 = corroborated
    // hold (the capability answered faces >= 1; media-less
    // readings hold silently until a media-carrying
    // delivery re-arms the latch). The pre-9.0 gate tore a
    // live, capability-confirmed surface down on a single
    // delivery's self-witnessed reading -- its "raw"
    // witness was the same delivery withMaterials had just
    // stored -- and the teardown erased the state that
    // would have made the next delivery a no-change, so
    // the cycle repeated identically (logs _47/_49).
    private int mediaTeardownSuspect;
    // ANIMESH (unified4): the object's currently signaled animations
    // (animID -> sequence ID), as last reported by an ObjectAnimation
    // message for THIS object. This is Firestorm's
    // LLObjectSignaledAnimationMap entry, stored on the object itself.
    // Replaced wholesale per message; objectAnimationVersion bumps on
    // every replacement so the render-side control avatar can diff
    // without polling the map's contents.
    private volatile Map<UUID, Integer> signaledObjectAnimations = java.util.Collections.emptyMap();
    private volatile int objectAnimationVersion;
    public String name = "(loading)";
    public String description = "";
    public String touchName = "";
    public String groupTitle = "";
    private Vector3Array objectCoords = new Vector3Array(4);
    private LinkedTreeNode<SLObjectInfo> treeNode = new LinkedTreeNode<>(this);

    public static final int getFLAGS_ALLOW_INVENTORY_DROP() {
        return INSTANCE.getFLAGS_ALLOW_INVENTORY_DROP();
    }

    public static final int getFLAGS_ANIM_SOURCE() {
        return INSTANCE.getFLAGS_ANIM_SOURCE();
    }

    public static final int getFLAGS_CAMERA_DECOUPLED() {
        return INSTANCE.getFLAGS_CAMERA_DECOUPLED();
    }

    public static final int getFLAGS_CAMERA_SOURCE() {
        return INSTANCE.getFLAGS_CAMERA_SOURCE();
    }

    public static final int getFLAGS_CAST_SHADOWS() {
        return INSTANCE.getFLAGS_CAST_SHADOWS();
    }

    public static final int getFLAGS_CREATE_SELECTED() {
        return INSTANCE.getFLAGS_CREATE_SELECTED();
    }

    public static final int getFLAGS_HANDLE_TOUCH() {
        return INSTANCE.getFLAGS_HANDLE_TOUCH();
    }

    public static final int getFLAGS_INCLUDE_IN_SEARCH() {
        return INSTANCE.getFLAGS_INCLUDE_IN_SEARCH();
    }

    public static final int getFLAGS_INVENTORY_EMPTY() {
        return INSTANCE.getFLAGS_INVENTORY_EMPTY();
    }

    public static final int getFLAGS_JOINT_HINGE() {
        return INSTANCE.getFLAGS_JOINT_HINGE();
    }

    public static final int getFLAGS_JOINT_LP2P() {
        return INSTANCE.getFLAGS_JOINT_LP2P();
    }

    public static final int getFLAGS_JOINT_P2P() {
        return INSTANCE.getFLAGS_JOINT_P2P();
    }

    public static final int getFLAGS_OBJECT_ANY_OWNER() {
        return INSTANCE.getFLAGS_OBJECT_ANY_OWNER();
    }

    public static final int getFLAGS_OBJECT_COPY() {
        return INSTANCE.getFLAGS_OBJECT_COPY();
    }

    public static final int getFLAGS_OBJECT_GROUP_OWNED() {
        return INSTANCE.getFLAGS_OBJECT_GROUP_OWNED();
    }

    public static final int getFLAGS_OBJECT_MODIFY() {
        return INSTANCE.getFLAGS_OBJECT_MODIFY();
    }

    public static final int getFLAGS_OBJECT_MOVE() {
        return INSTANCE.getFLAGS_OBJECT_MOVE();
    }

    public static final int getFLAGS_OBJECT_OWNER_MODIFY() {
        return INSTANCE.getFLAGS_OBJECT_OWNER_MODIFY();
    }

    public static final int getFLAGS_OBJECT_TRANSFER() {
        return INSTANCE.getFLAGS_OBJECT_TRANSFER();
    }

    public static final int getFLAGS_OBJECT_YOU_OWNER() {
        return INSTANCE.getFLAGS_OBJECT_YOU_OWNER();
    }

    public static final int getFLAGS_PHANTOM() {
        return INSTANCE.getFLAGS_PHANTOM();
    }

    public static final int getFLAGS_SCRIPTED() {
        return INSTANCE.getFLAGS_SCRIPTED();
    }

    public static final int getFLAGS_TAKES_MONEY() {
        return INSTANCE.getFLAGS_TAKES_MONEY();
    }

    public static final int getFLAGS_TEMPORARY() {
        return INSTANCE.getFLAGS_TEMPORARY();
    }

    public static final int getFLAGS_TEMPORARY_ON_REZ() {
        return INSTANCE.getFLAGS_TEMPORARY_ON_REZ();
    }

    public static final int getFLAGS_USE_PHYSICS() {
        return INSTANCE.getFLAGS_USE_PHYSICS();
    }

    public static final int getFLAGS_ZLIB_COMPRESSED() {
        return INSTANCE.getFLAGS_ZLIB_COMPRESSED();
    }

    public static final int getOBJ_COORD_POSITION() {
        return INSTANCE.getOBJ_COORD_POSITION();
    }

    public static final int getOBJ_COORD_SCALE() {
        return INSTANCE.getOBJ_COORD_SCALE();
    }

    public static final int getOBJ_COORD_VELOCITY() {
        return INSTANCE.getOBJ_COORD_VELOCITY();
    }

    public static final int getOBJ_COORD_WORLD_CENTER() {
        return INSTANCE.getOBJ_COORD_WORLD_CENTER();
    }

    public static final int getPAY_DEFAULT() {
        return INSTANCE.getPAY_DEFAULT();
    }

    public static final int getPAY_HIDE() {
        return INSTANCE.getPAY_HIDE();
    }

    private final native boolean nativeApplyObjectUpdate(ByteBuffer dataBuffer, int length, int[] outInts, float[] outFloats);

    public static final void setFLAGS_ALLOW_INVENTORY_DROP(int i) {
        INSTANCE.setFLAGS_ALLOW_INVENTORY_DROP(i);
    }

    public static final void setFLAGS_ANIM_SOURCE(int i) {
        INSTANCE.setFLAGS_ANIM_SOURCE(i);
    }

    public static final void setFLAGS_CAMERA_DECOUPLED(int i) {
        INSTANCE.setFLAGS_CAMERA_DECOUPLED(i);
    }

    public static final void setFLAGS_CAMERA_SOURCE(int i) {
        INSTANCE.setFLAGS_CAMERA_SOURCE(i);
    }

    public static final void setFLAGS_CAST_SHADOWS(int i) {
        INSTANCE.setFLAGS_CAST_SHADOWS(i);
    }

    public static final void setFLAGS_CREATE_SELECTED(int i) {
        INSTANCE.setFLAGS_CREATE_SELECTED(i);
    }

    public static final void setFLAGS_HANDLE_TOUCH(int i) {
        INSTANCE.setFLAGS_HANDLE_TOUCH(i);
    }

    public static final void setFLAGS_INCLUDE_IN_SEARCH(int i) {
        INSTANCE.setFLAGS_INCLUDE_IN_SEARCH(i);
    }

    public static final void setFLAGS_INVENTORY_EMPTY(int i) {
        INSTANCE.setFLAGS_INVENTORY_EMPTY(i);
    }

    public static final void setFLAGS_JOINT_HINGE(int i) {
        INSTANCE.setFLAGS_JOINT_HINGE(i);
    }

    public static final void setFLAGS_JOINT_LP2P(int i) {
        INSTANCE.setFLAGS_JOINT_LP2P(i);
    }

    public static final void setFLAGS_JOINT_P2P(int i) {
        INSTANCE.setFLAGS_JOINT_P2P(i);
    }

    public static final void setFLAGS_OBJECT_ANY_OWNER(int i) {
        INSTANCE.setFLAGS_OBJECT_ANY_OWNER(i);
    }

    public static final void setFLAGS_OBJECT_COPY(int i) {
        INSTANCE.setFLAGS_OBJECT_COPY(i);
    }

    public static final void setFLAGS_OBJECT_GROUP_OWNED(int i) {
        INSTANCE.setFLAGS_OBJECT_GROUP_OWNED(i);
    }

    public static final void setFLAGS_OBJECT_MODIFY(int i) {
        INSTANCE.setFLAGS_OBJECT_MODIFY(i);
    }

    public static final void setFLAGS_OBJECT_MOVE(int i) {
        INSTANCE.setFLAGS_OBJECT_MOVE(i);
    }

    public static final void setFLAGS_OBJECT_OWNER_MODIFY(int i) {
        INSTANCE.setFLAGS_OBJECT_OWNER_MODIFY(i);
    }

    public static final void setFLAGS_OBJECT_TRANSFER(int i) {
        INSTANCE.setFLAGS_OBJECT_TRANSFER(i);
    }

    public static final void setFLAGS_OBJECT_YOU_OWNER(int i) {
        INSTANCE.setFLAGS_OBJECT_YOU_OWNER(i);
    }

    public static final void setFLAGS_PHANTOM(int i) {
        INSTANCE.setFLAGS_PHANTOM(i);
    }

    public static final void setFLAGS_SCRIPTED(int i) {
        INSTANCE.setFLAGS_SCRIPTED(i);
    }

    public static final void setFLAGS_TAKES_MONEY(int i) {
        INSTANCE.setFLAGS_TAKES_MONEY(i);
    }

    public static final void setFLAGS_TEMPORARY(int i) {
        INSTANCE.setFLAGS_TEMPORARY(i);
    }

    public static final void setFLAGS_TEMPORARY_ON_REZ(int i) {
        INSTANCE.setFLAGS_TEMPORARY_ON_REZ(i);
    }

    public static final void setFLAGS_USE_PHYSICS(int i) {
        INSTANCE.setFLAGS_USE_PHYSICS(i);
    }

    public static final void setFLAGS_ZLIB_COMPRESSED(int i) {
        INSTANCE.setFLAGS_ZLIB_COMPRESSED(i);
    }

    public static final void setOBJ_COORD_POSITION(int i) {
        INSTANCE.setOBJ_COORD_POSITION(i);
    }

    public static final void setOBJ_COORD_SCALE(int i) {
        INSTANCE.setOBJ_COORD_SCALE(i);
    }

    public static final void setOBJ_COORD_VELOCITY(int i) {
        INSTANCE.setOBJ_COORD_VELOCITY(i);
    }

    public static final void setOBJ_COORD_WORLD_CENTER(int i) {
        INSTANCE.setOBJ_COORD_WORLD_CENTER(i);
    }

    public static final void setPAY_DEFAULT(int i) {
        INSTANCE.setPAY_DEFAULT(i);
    }

    public static final void setPAY_HIDE(int i) {
        INSTANCE.setPAY_HIDE(i);
    }

    protected abstract DrawListObjectEntry createDrawListEntry();

    public abstract boolean isAvatar();

    /* JADX INFO: compiled from: SLObjectInfo.kt */
    @Metadata(d1 = {"\u00009\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0003\b\u008a\u0001\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0090\u0001\u001a\u00030\u0091\u00012\b\u0010\u0092\u0001\u001a\u00030\u0093\u0001J&\u0010\u0090\u0001\u001a\u00030\u0091\u00012\b\u0010\u0094\u0001\u001a\u00030\u0095\u00012\b\u0010\u0092\u0001\u001a\u00030\u0096\u00012\b\u0010\u0097\u0001\u001a\u00030\u0095\u0001J\u0011\u0010\u0098\u0001\u001a\u00020\u00042\b\u0010\u0092\u0001\u001a\u00030\u0099\u0001J\u0011\u0010\u0098\u0001\u001a\u00020\u00042\b\u0010\u0092\u0001\u001a\u00030\u0093\u0001R\u0018\u0010\u0003\u001a\u00020\u00048\u0002@\u0002X\u0083\u000e¢\u0006\b\n\u0000\u0012\u0004\b\u0005\u0010\u0002R\u0018\u0010\u0006\u001a\u00020\u00048\u0002@\u0002X\u0083\u000e¢\u0006\b\n\u0000\u0012\u0004\b\u0007\u0010\u0002R$\u0010\b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\t\u0010\u0002\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR$\u0010\u000e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u000f\u0010\u0002\u001a\u0004\b\u0010\u0010\u000b\"\u0004\b\u0011\u0010\rR$\u0010\u0012\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u0013\u0010\u0002\u001a\u0004\b\u0014\u0010\u000b\"\u0004\b\u0015\u0010\rR$\u0010\u0016\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u0017\u0010\u0002\u001a\u0004\b\u0018\u0010\u000b\"\u0004\b\u0019\u0010\rR$\u0010\u001a\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u001b\u0010\u0002\u001a\u0004\b\u001c\u0010\u000b\"\u0004\b\u001d\u0010\rR$\u0010\u001e\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b\u001f\u0010\u0002\u001a\u0004\b \u0010\u000b\"\u0004\b!\u0010\rR$\u0010\"\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b#\u0010\u0002\u001a\u0004\b$\u0010\u000b\"\u0004\b%\u0010\rR$\u0010&\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b'\u0010\u0002\u001a\u0004\b(\u0010\u000b\"\u0004\b)\u0010\rR$\u0010*\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b+\u0010\u0002\u001a\u0004\b,\u0010\u000b\"\u0004\b-\u0010\rR$\u0010.\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b/\u0010\u0002\u001a\u0004\b0\u0010\u000b\"\u0004\b1\u0010\rR$\u00102\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b3\u0010\u0002\u001a\u0004\b4\u0010\u000b\"\u0004\b5\u0010\rR$\u00106\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b7\u0010\u0002\u001a\u0004\b8\u0010\u000b\"\u0004\b9\u0010\rR$\u0010:\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b;\u0010\u0002\u001a\u0004\b<\u0010\u000b\"\u0004\b=\u0010\rR$\u0010>\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b?\u0010\u0002\u001a\u0004\b@\u0010\u000b\"\u0004\bA\u0010\rR$\u0010B\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bC\u0010\u0002\u001a\u0004\bD\u0010\u000b\"\u0004\bE\u0010\rR$\u0010F\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bG\u0010\u0002\u001a\u0004\bH\u0010\u000b\"\u0004\bI\u0010\rR$\u0010J\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bK\u0010\u0002\u001a\u0004\bL\u0010\u000b\"\u0004\bM\u0010\rR$\u0010N\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bO\u0010\u0002\u001a\u0004\bP\u0010\u000b\"\u0004\bQ\u0010\rR$\u0010R\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bS\u0010\u0002\u001a\u0004\bT\u0010\u000b\"\u0004\bU\u0010\rR$\u0010V\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bW\u0010\u0002\u001a\u0004\bX\u0010\u000b\"\u0004\bY\u0010\rR$\u0010Z\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b[\u0010\u0002\u001a\u0004\b\\\u0010\u000b\"\u0004\b]\u0010\rR$\u0010^\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b_\u0010\u0002\u001a\u0004\b`\u0010\u000b\"\u0004\ba\u0010\rR$\u0010b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bc\u0010\u0002\u001a\u0004\bd\u0010\u000b\"\u0004\be\u0010\rR$\u0010f\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bg\u0010\u0002\u001a\u0004\bh\u0010\u000b\"\u0004\bi\u0010\rR$\u0010j\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bk\u0010\u0002\u001a\u0004\bl\u0010\u000b\"\u0004\bm\u0010\rR$\u0010n\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bo\u0010\u0002\u001a\u0004\bp\u0010\u000b\"\u0004\bq\u0010\rR$\u0010r\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bs\u0010\u0002\u001a\u0004\bt\u0010\u000b\"\u0004\bu\u0010\rR$\u0010v\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\bw\u0010\u0002\u001a\u0004\bx\u0010\u000b\"\u0004\by\u0010\rR$\u0010z\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0014\n\u0000\u0012\u0004\b{\u0010\u0002\u001a\u0004\b|\u0010\u000b\"\u0004\b}\u0010\rR&\u0010~\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0016\n\u0000\u0012\u0004\b\u007f\u0010\u0002\u001a\u0005\b\u0080\u0001\u0010\u000b\"\u0005\b\u0081\u0001\u0010\rR(\u0010\u0082\u0001\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0017\n\u0000\u0012\u0005\b\u0083\u0001\u0010\u0002\u001a\u0005\b\u0084\u0001\u0010\u000b\"\u0005\b\u0085\u0001\u0010\rR(\u0010\u0086\u0001\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0017\n\u0000\u0012\u0005\b\u0087\u0001\u0010\u0002\u001a\u0005\b\u0088\u0001\u0010\u000b\"\u0005\b\u0089\u0001\u0010\rR(\u0010\u008a\u0001\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0017\n\u0000\u0012\u0005\b\u008b\u0001\u0010\u0002\u001a\u0005\b\u008c\u0001\u0010\u000b\"\u0005\b\u008d\u0001\u0010\rR\u0010\u0010\u008e\u0001\u001a\u00030\u008f\u0001X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u009a\u0001"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo$Companion;", "", "()V", "AGENT_ATTACH_MASK", "", "getAGENT_ATTACH_MASK$annotations", "AGENT_ATTACH_OFFSET", "getAGENT_ATTACH_OFFSET$annotations", "FLAGS_ALLOW_INVENTORY_DROP", "getFLAGS_ALLOW_INVENTORY_DROP$annotations", "getFLAGS_ALLOW_INVENTORY_DROP", "()I", "setFLAGS_ALLOW_INVENTORY_DROP", "(I)V", "FLAGS_ANIM_SOURCE", "getFLAGS_ANIM_SOURCE$annotations", "getFLAGS_ANIM_SOURCE", "setFLAGS_ANIM_SOURCE", "FLAGS_CAMERA_DECOUPLED", "getFLAGS_CAMERA_DECOUPLED$annotations", "getFLAGS_CAMERA_DECOUPLED", "setFLAGS_CAMERA_DECOUPLED", "FLAGS_CAMERA_SOURCE", "getFLAGS_CAMERA_SOURCE$annotations", "getFLAGS_CAMERA_SOURCE", "setFLAGS_CAMERA_SOURCE", "FLAGS_CAST_SHADOWS", "getFLAGS_CAST_SHADOWS$annotations", "getFLAGS_CAST_SHADOWS", "setFLAGS_CAST_SHADOWS", "FLAGS_CREATE_SELECTED", "getFLAGS_CREATE_SELECTED$annotations", "getFLAGS_CREATE_SELECTED", "setFLAGS_CREATE_SELECTED", "FLAGS_HANDLE_TOUCH", "getFLAGS_HANDLE_TOUCH$annotations", "getFLAGS_HANDLE_TOUCH", "setFLAGS_HANDLE_TOUCH", "FLAGS_INCLUDE_IN_SEARCH", "getFLAGS_INCLUDE_IN_SEARCH$annotations", "getFLAGS_INCLUDE_IN_SEARCH", "setFLAGS_INCLUDE_IN_SEARCH", "FLAGS_INVENTORY_EMPTY", "getFLAGS_INVENTORY_EMPTY$annotations", "getFLAGS_INVENTORY_EMPTY", "setFLAGS_INVENTORY_EMPTY", "FLAGS_JOINT_HINGE", "getFLAGS_JOINT_HINGE$annotations", "getFLAGS_JOINT_HINGE", "setFLAGS_JOINT_HINGE", "FLAGS_JOINT_LP2P", "getFLAGS_JOINT_LP2P$annotations", "getFLAGS_JOINT_LP2P", "setFLAGS_JOINT_LP2P", "FLAGS_JOINT_P2P", "getFLAGS_JOINT_P2P$annotations", "getFLAGS_JOINT_P2P", "setFLAGS_JOINT_P2P", "FLAGS_OBJECT_ANY_OWNER", "getFLAGS_OBJECT_ANY_OWNER$annotations", "getFLAGS_OBJECT_ANY_OWNER", "setFLAGS_OBJECT_ANY_OWNER", "FLAGS_OBJECT_COPY", "getFLAGS_OBJECT_COPY$annotations", "getFLAGS_OBJECT_COPY", "setFLAGS_OBJECT_COPY", "FLAGS_OBJECT_GROUP_OWNED", "getFLAGS_OBJECT_GROUP_OWNED$annotations", "getFLAGS_OBJECT_GROUP_OWNED", "setFLAGS_OBJECT_GROUP_OWNED", "FLAGS_OBJECT_MODIFY", "getFLAGS_OBJECT_MODIFY$annotations", "getFLAGS_OBJECT_MODIFY", "setFLAGS_OBJECT_MODIFY", "FLAGS_OBJECT_MOVE", "getFLAGS_OBJECT_MOVE$annotations", "getFLAGS_OBJECT_MOVE", "setFLAGS_OBJECT_MOVE", "FLAGS_OBJECT_OWNER_MODIFY", "getFLAGS_OBJECT_OWNER_MODIFY$annotations", "getFLAGS_OBJECT_OWNER_MODIFY", "setFLAGS_OBJECT_OWNER_MODIFY", "FLAGS_OBJECT_TRANSFER", "getFLAGS_OBJECT_TRANSFER$annotations", "getFLAGS_OBJECT_TRANSFER", "setFLAGS_OBJECT_TRANSFER", "FLAGS_OBJECT_YOU_OWNER", "getFLAGS_OBJECT_YOU_OWNER$annotations", "getFLAGS_OBJECT_YOU_OWNER", "setFLAGS_OBJECT_YOU_OWNER", "FLAGS_PHANTOM", "getFLAGS_PHANTOM$annotations", "getFLAGS_PHANTOM", "setFLAGS_PHANTOM", "FLAGS_SCRIPTED", "getFLAGS_SCRIPTED$annotations", "getFLAGS_SCRIPTED", "setFLAGS_SCRIPTED", "FLAGS_TAKES_MONEY", "getFLAGS_TAKES_MONEY$annotations", "getFLAGS_TAKES_MONEY", "setFLAGS_TAKES_MONEY", "FLAGS_TEMPORARY", "getFLAGS_TEMPORARY$annotations", "getFLAGS_TEMPORARY", "setFLAGS_TEMPORARY", "FLAGS_TEMPORARY_ON_REZ", "getFLAGS_TEMPORARY_ON_REZ$annotations", "getFLAGS_TEMPORARY_ON_REZ", "setFLAGS_TEMPORARY_ON_REZ", "FLAGS_USE_PHYSICS", "getFLAGS_USE_PHYSICS$annotations", "getFLAGS_USE_PHYSICS", "setFLAGS_USE_PHYSICS", "FLAGS_ZLIB_COMPRESSED", "getFLAGS_ZLIB_COMPRESSED$annotations", "getFLAGS_ZLIB_COMPRESSED", "setFLAGS_ZLIB_COMPRESSED", "OBJ_COORD_POSITION", "getOBJ_COORD_POSITION$annotations", "getOBJ_COORD_POSITION", "setOBJ_COORD_POSITION", "OBJ_COORD_SCALE", "getOBJ_COORD_SCALE$annotations", "getOBJ_COORD_SCALE", "setOBJ_COORD_SCALE", "OBJ_COORD_VELOCITY", "getOBJ_COORD_VELOCITY$annotations", "getOBJ_COORD_VELOCITY", "setOBJ_COORD_VELOCITY", "OBJ_COORD_WORLD_CENTER", "getOBJ_COORD_WORLD_CENTER$annotations", "getOBJ_COORD_WORLD_CENTER", "setOBJ_COORD_WORLD_CENTER", "PAY_DEFAULT", "getPAY_DEFAULT$annotations", "getPAY_DEFAULT", "setPAY_DEFAULT", "PAY_HIDE", "getPAY_HIDE$annotations", "getPAY_HIDE", "setPAY_HIDE", "isNativeLoaded", "", "create", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "objectData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdateCompressed$ObjectData;", "uuid", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/messages/ObjectUpdate$ObjectData;", "uuid2", "getLocalID", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImprovedTerseObjectUpdate$ObjectData;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        private static /* synthetic */ void getAGENT_ATTACH_MASK$annotations() {
        }

        @JvmStatic
        private static /* synthetic */ void getAGENT_ATTACH_OFFSET$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_ALLOW_INVENTORY_DROP$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_ANIM_SOURCE$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_CAMERA_DECOUPLED$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_CAMERA_SOURCE$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_CAST_SHADOWS$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_CREATE_SELECTED$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_HANDLE_TOUCH$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_INCLUDE_IN_SEARCH$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_INVENTORY_EMPTY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_JOINT_HINGE$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_JOINT_LP2P$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_JOINT_P2P$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_ANY_OWNER$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_COPY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_GROUP_OWNED$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_MODIFY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_MOVE$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_OWNER_MODIFY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_TRANSFER$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_OBJECT_YOU_OWNER$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_PHANTOM$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_SCRIPTED$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_TAKES_MONEY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_TEMPORARY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_TEMPORARY_ON_REZ$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_USE_PHYSICS$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getFLAGS_ZLIB_COMPRESSED$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getOBJ_COORD_POSITION$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getOBJ_COORD_SCALE$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getOBJ_COORD_VELOCITY$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getOBJ_COORD_WORLD_CENTER$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getPAY_DEFAULT$annotations() {
        }

        @JvmStatic
        public static /* synthetic */ void getPAY_HIDE$annotations() {
        }

        private Companion() {
        }

        public final int getFLAGS_ALLOW_INVENTORY_DROP() {
            return SLObjectInfo.FLAGS_ALLOW_INVENTORY_DROP;
        }

        public final void setFLAGS_ALLOW_INVENTORY_DROP(int i) {
            SLObjectInfo.FLAGS_ALLOW_INVENTORY_DROP = i;
        }

        public final int getFLAGS_ANIM_SOURCE() {
            return SLObjectInfo.FLAGS_ANIM_SOURCE;
        }

        public final void setFLAGS_ANIM_SOURCE(int i) {
            SLObjectInfo.FLAGS_ANIM_SOURCE = i;
        }

        public final int getFLAGS_CAMERA_DECOUPLED() {
            return SLObjectInfo.FLAGS_CAMERA_DECOUPLED;
        }

        public final void setFLAGS_CAMERA_DECOUPLED(int i) {
            SLObjectInfo.FLAGS_CAMERA_DECOUPLED = i;
        }

        public final int getFLAGS_CAMERA_SOURCE() {
            return SLObjectInfo.FLAGS_CAMERA_SOURCE;
        }

        public final void setFLAGS_CAMERA_SOURCE(int i) {
            SLObjectInfo.FLAGS_CAMERA_SOURCE = i;
        }

        public final int getFLAGS_CAST_SHADOWS() {
            return SLObjectInfo.FLAGS_CAST_SHADOWS;
        }

        public final void setFLAGS_CAST_SHADOWS(int i) {
            SLObjectInfo.FLAGS_CAST_SHADOWS = i;
        }

        public final int getFLAGS_CREATE_SELECTED() {
            return SLObjectInfo.FLAGS_CREATE_SELECTED;
        }

        public final void setFLAGS_CREATE_SELECTED(int i) {
            SLObjectInfo.FLAGS_CREATE_SELECTED = i;
        }

        public final int getFLAGS_HANDLE_TOUCH() {
            return SLObjectInfo.FLAGS_HANDLE_TOUCH;
        }

        public final void setFLAGS_HANDLE_TOUCH(int i) {
            SLObjectInfo.FLAGS_HANDLE_TOUCH = i;
        }

        public final int getFLAGS_INCLUDE_IN_SEARCH() {
            return SLObjectInfo.FLAGS_INCLUDE_IN_SEARCH;
        }

        public final void setFLAGS_INCLUDE_IN_SEARCH(int i) {
            SLObjectInfo.FLAGS_INCLUDE_IN_SEARCH = i;
        }

        public final int getFLAGS_INVENTORY_EMPTY() {
            return SLObjectInfo.FLAGS_INVENTORY_EMPTY;
        }

        public final void setFLAGS_INVENTORY_EMPTY(int i) {
            SLObjectInfo.FLAGS_INVENTORY_EMPTY = i;
        }

        public final int getFLAGS_JOINT_HINGE() {
            return SLObjectInfo.FLAGS_JOINT_HINGE;
        }

        public final void setFLAGS_JOINT_HINGE(int i) {
            SLObjectInfo.FLAGS_JOINT_HINGE = i;
        }

        public final int getFLAGS_JOINT_LP2P() {
            return SLObjectInfo.FLAGS_JOINT_LP2P;
        }

        public final void setFLAGS_JOINT_LP2P(int i) {
            SLObjectInfo.FLAGS_JOINT_LP2P = i;
        }

        public final int getFLAGS_JOINT_P2P() {
            return SLObjectInfo.FLAGS_JOINT_P2P;
        }

        public final void setFLAGS_JOINT_P2P(int i) {
            SLObjectInfo.FLAGS_JOINT_P2P = i;
        }

        public final int getFLAGS_OBJECT_ANY_OWNER() {
            return SLObjectInfo.FLAGS_OBJECT_ANY_OWNER;
        }

        public final void setFLAGS_OBJECT_ANY_OWNER(int i) {
            SLObjectInfo.FLAGS_OBJECT_ANY_OWNER = i;
        }

        public final int getFLAGS_OBJECT_COPY() {
            return SLObjectInfo.FLAGS_OBJECT_COPY;
        }

        public final void setFLAGS_OBJECT_COPY(int i) {
            SLObjectInfo.FLAGS_OBJECT_COPY = i;
        }

        public final int getFLAGS_OBJECT_GROUP_OWNED() {
            return SLObjectInfo.FLAGS_OBJECT_GROUP_OWNED;
        }

        public final void setFLAGS_OBJECT_GROUP_OWNED(int i) {
            SLObjectInfo.FLAGS_OBJECT_GROUP_OWNED = i;
        }

        public final int getFLAGS_OBJECT_MODIFY() {
            return SLObjectInfo.FLAGS_OBJECT_MODIFY;
        }

        public final void setFLAGS_OBJECT_MODIFY(int i) {
            SLObjectInfo.FLAGS_OBJECT_MODIFY = i;
        }

        public final int getFLAGS_OBJECT_MOVE() {
            return SLObjectInfo.FLAGS_OBJECT_MOVE;
        }

        public final void setFLAGS_OBJECT_MOVE(int i) {
            SLObjectInfo.FLAGS_OBJECT_MOVE = i;
        }

        public final int getFLAGS_OBJECT_OWNER_MODIFY() {
            return SLObjectInfo.FLAGS_OBJECT_OWNER_MODIFY;
        }

        public final void setFLAGS_OBJECT_OWNER_MODIFY(int i) {
            SLObjectInfo.FLAGS_OBJECT_OWNER_MODIFY = i;
        }

        public final int getFLAGS_OBJECT_TRANSFER() {
            return SLObjectInfo.FLAGS_OBJECT_TRANSFER;
        }

        public final void setFLAGS_OBJECT_TRANSFER(int i) {
            SLObjectInfo.FLAGS_OBJECT_TRANSFER = i;
        }

        public final int getFLAGS_OBJECT_YOU_OWNER() {
            return SLObjectInfo.FLAGS_OBJECT_YOU_OWNER;
        }

        public final void setFLAGS_OBJECT_YOU_OWNER(int i) {
            SLObjectInfo.FLAGS_OBJECT_YOU_OWNER = i;
        }

        public final int getFLAGS_PHANTOM() {
            return SLObjectInfo.FLAGS_PHANTOM;
        }

        public final void setFLAGS_PHANTOM(int i) {
            SLObjectInfo.FLAGS_PHANTOM = i;
        }

        public final int getFLAGS_SCRIPTED() {
            return SLObjectInfo.FLAGS_SCRIPTED;
        }

        public final void setFLAGS_SCRIPTED(int i) {
            SLObjectInfo.FLAGS_SCRIPTED = i;
        }

        public final int getFLAGS_TAKES_MONEY() {
            return SLObjectInfo.FLAGS_TAKES_MONEY;
        }

        public final void setFLAGS_TAKES_MONEY(int i) {
            SLObjectInfo.FLAGS_TAKES_MONEY = i;
        }

        public final int getFLAGS_TEMPORARY() {
            return SLObjectInfo.FLAGS_TEMPORARY;
        }

        public final void setFLAGS_TEMPORARY(int i) {
            SLObjectInfo.FLAGS_TEMPORARY = i;
        }

        public final int getFLAGS_TEMPORARY_ON_REZ() {
            return SLObjectInfo.FLAGS_TEMPORARY_ON_REZ;
        }

        public final void setFLAGS_TEMPORARY_ON_REZ(int i) {
            SLObjectInfo.FLAGS_TEMPORARY_ON_REZ = i;
        }

        public final int getFLAGS_USE_PHYSICS() {
            return SLObjectInfo.FLAGS_USE_PHYSICS;
        }

        public final void setFLAGS_USE_PHYSICS(int i) {
            SLObjectInfo.FLAGS_USE_PHYSICS = i;
        }

        public final int getFLAGS_ZLIB_COMPRESSED() {
            return SLObjectInfo.FLAGS_ZLIB_COMPRESSED;
        }

        public final void setFLAGS_ZLIB_COMPRESSED(int i) {
            SLObjectInfo.FLAGS_ZLIB_COMPRESSED = i;
        }

        public final int getOBJ_COORD_POSITION() {
            return SLObjectInfo.OBJ_COORD_POSITION;
        }

        public final void setOBJ_COORD_POSITION(int i) {
            SLObjectInfo.OBJ_COORD_POSITION = i;
        }

        public final int getOBJ_COORD_SCALE() {
            return SLObjectInfo.OBJ_COORD_SCALE;
        }

        public final void setOBJ_COORD_SCALE(int i) {
            SLObjectInfo.OBJ_COORD_SCALE = i;
        }

        public final int getOBJ_COORD_VELOCITY() {
            return SLObjectInfo.OBJ_COORD_VELOCITY;
        }

        public final void setOBJ_COORD_VELOCITY(int i) {
            SLObjectInfo.OBJ_COORD_VELOCITY = i;
        }

        public final int getOBJ_COORD_WORLD_CENTER() {
            return SLObjectInfo.OBJ_COORD_WORLD_CENTER;
        }

        public final void setOBJ_COORD_WORLD_CENTER(int i) {
            SLObjectInfo.OBJ_COORD_WORLD_CENTER = i;
        }

        public final int getPAY_DEFAULT() {
            return SLObjectInfo.PAY_DEFAULT;
        }

        public final void setPAY_DEFAULT(int i) {
            SLObjectInfo.PAY_DEFAULT = i;
        }

        public final int getPAY_HIDE() {
            return SLObjectInfo.PAY_HIDE;
        }

        public final void setPAY_HIDE(int i) {
            SLObjectInfo.PAY_HIDE = i;
        }

        public final SLObjectInfo create(ObjectUpdateCompressed.ObjectData objectData) throws UnsupportedObjectTypeException {
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            SLObjectPrimInfo objectPrimInfo = new SLObjectPrimInfo();
            objectPrimInfo.ApplyObjectUpdate(objectData);
            return objectPrimInfo;
        }

        public final SLObjectInfo create(UUID uuid, ObjectUpdate.ObjectData objectData, UUID uuid2) {
            SLObjectInfo sLObjectPrimInfo;
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            Intrinsics.checkNotNullParameter(uuid2, "uuid2");
            if (objectData.PCode == 47) {
                UUIDPool.Companion companion = UUIDPool.INSTANCE;
                UUID uuid3 = objectData.FullID;
                Intrinsics.checkNotNull(uuid3);
                sLObjectPrimInfo = new SLObjectAvatarInfo(uuid, companion.getUUID(uuid3), uuid2.equals(objectData.FullID));
            } else {
                sLObjectPrimInfo = new SLObjectPrimInfo();
            }
            SLObjectInfo objectInfo = sLObjectPrimInfo;
            objectInfo.ApplyObjectUpdate(objectData);
            return objectInfo;
        }

        public final int getLocalID(ImprovedTerseObjectUpdate.ObjectData objectData) {
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            ByteBuffer wrap = ByteBuffer.wrap(objectData.Data);
            wrap.order(ByteOrder.LITTLE_ENDIAN);
            return wrap.getInt();
        }

        public final int getLocalID(ObjectUpdateCompressed.ObjectData objectData) {
            Intrinsics.checkNotNullParameter(objectData, "objectData");
            ByteBuffer wrap = ByteBuffer.wrap(objectData.Data);
            wrap.position(16);
            wrap.order(ByteOrder.LITTLE_ENDIAN);
            return wrap.getInt();
        }
    }

    static {
        try {
            System.loadLibrary("rust_mirror");
            isNativeLoaded = true;
        } catch (Throwable th) {
            Debug.Log("SLObjectInfo: librust_mirror.so not loaded, using JVM fallback");
            isNativeLoaded = false;
        }
    }

    public final int getUpdateFlags() {
        return this.UpdateFlags;
    }

    public final void setUpdateFlags(int i) {
        this.UpdateFlags = i;
    }

    public final int getLocalID() {
        return this.localID;
    }

    public final void setLocalID(int i) {
        this.localID = i;
    }

    public final float getObjRadius() {
        return this.objRadius;
    }

    public final void setObjRadius(float f) {
        this.objRadius = f;
    }

    public final int getSalePrice() {
        return this.salePrice;
    }

    public final void setSalePrice(int i) {
        this.salePrice = i;
    }

    protected final UUID getUuid() {
        return this.uuid;
    }

    protected final void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public final float[] getWorldMatrix() {
        return this.worldMatrix;
    }

    public final void setWorldMatrix(float[] fArr) {
        this.worldMatrix = fArr;
    }

    public final int getParentID() {
        return this.parentID;
    }

    public final void setParentID(int i) {
        this.parentID = i;
    }

    public final UUID getAttachedToUUID() {
        return this.attachedToUUID;
    }

    public final void setAttachedToUUID(UUID uuid) {
        this.attachedToUUID = uuid;
    }

    public final UUID getCreatorUUID() {
        return this.creatorUUID;
    }

    public final void setCreatorUUID(UUID uuid) {
        this.creatorUUID = uuid;
    }

    public final byte getSaleType() {
        return this.saleType;
    }

    public final void setSaleType(byte b) {
        this.saleType = b;
    }

    public final int getAttachmentID() {
        return this.attachmentID;
    }

    public final void setAttachmentID(int i) {
        this.attachmentID = i;
    }

    /* JADX INFO: renamed from: isDead, reason: from getter */
    public final boolean getIsDead() {
        return this.isDead;
    }

    public final void setDead(boolean z) {
        this.isDead = z;
    }

    /* JADX INFO: renamed from: isAttachment, reason: from getter */
    public final boolean getIsAttachment() {
        return this.isAttachment;
    }

    public final void setAttachment(boolean z) {
        this.isAttachment = z;
    }

    public final boolean getNameKnown() {
        return this.nameKnown;
    }

    public final void setNameKnown(boolean z) {
        this.nameKnown = z;
    }

    public final boolean getNameRequested() {
        return this.nameRequested;
    }

    public final void setNameRequested(boolean z) {
        this.nameRequested = z;
    }

    public final long getNameRequestedAt() {
        return this.nameRequestedAt;
    }

    public final void setNameRequestedAt(long j) {
        this.nameRequestedAt = j;
    }

    public final int getHierLevel() {
        return this.hierLevel;
    }

    public final void setHierLevel(int i) {
        this.hierLevel = i;
    }

    public final LinkedTreeNode<SLObjectInfo> getTreeNode() {
        return this.treeNode;
    }

    public final void setTreeNode(LinkedTreeNode<SLObjectInfo> linkedTreeNode) {
        Intrinsics.checkNotNullParameter(linkedTreeNode, "<set-?>");
        this.treeNode = linkedTreeNode;
    }

    /* BUILD 9.133 allocation hunt: parse a vector
     * straight into objectCoords. The LLVector3
     * parse helpers allocated a vector per call
     * whose components were copied into the coords
     * array and the object discarded -- two per
     * object/terse update. ON: identical float
     * conversion (same LLTersePacking calls, same
     * buffer order/positions), no vector object.
     * OFF: exact 9.132. Quaternion allocation is
     * deliberately left alone: holders may retain
     * the rotation reference, and LLQuaternion
     * component setters do not invalidate its
     * cached matrices. */
    private final void parseCoords9133(int slot,
            ByteBuffer buf, int kind, float lo,
            float hi, float loZ, float hiZ) {
        if (!com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            if (kind == 0) {
                this.objectCoords.set(slot, LLVector3
                        .INSTANCE.parseU8Vec(buf, lo, hi,
                                loZ, hiZ));
            } else if (kind == 1) {
                this.objectCoords.set(slot, LLVector3
                        .INSTANCE.parseU16Vec(buf, lo, hi,
                                loZ, hiZ));
            } else {
                this.objectCoords.set(slot, LLVector3
                        .INSTANCE.parseFloatVec(buf));
            }
            return;
        }
        float x;
        float y;
        float z;
        if (kind == 0) {
            x = LLTersePacking.U8_to_float(
                    buf.get() & 255, lo, hi);
            y = LLTersePacking.U8_to_float(
                    buf.get() & 255, lo, hi);
            z = LLTersePacking.U8_to_float(
                    buf.get() & 255, loZ, hiZ);
        } else if (kind == 1) {
            x = LLTersePacking.U16_to_float(
                    buf.getShort() & 0xFFFF, lo, hi);
            y = LLTersePacking.U16_to_float(
                    buf.getShort() & 0xFFFF, lo, hi);
            z = LLTersePacking.U16_to_float(
                    65535 & buf.getShort(), loZ, hiZ);
        } else {
            x = buf.getFloat();
            y = buf.getFloat();
            z = buf.getFloat();
        }
        this.objectCoords.set(slot, x, y, z);
        com.lumiyaviewer.lumiya.render.Perf9133
                .parseVectorsAvoided++;
    }

    private final void ParseObjectData(ByteBuffer byteBuffer) {
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        switch (byteBuffer.limit()) {
            case 16:
                parseCoords9133(0, byteBuffer, 0, 384.0f, 384.0f, -256.0f, 4096.0f);
                parseCoords9133(2, byteBuffer, 0, -256.0f, 256.0f, -256.0f, 256.0f);
                byteBuffer.position(byteBuffer.position() + 3);
                this.rotation = LLQuaternion.INSTANCE.parseU8Vec3(byteBuffer, -1.0f, 1.0f);
                break;
            case 32:
            case 48:
                if (byteBuffer.limit() == 48) {
                    byteBuffer.position(byteBuffer.position() + 16);
                }
                parseCoords9133(0, byteBuffer, 1, -128.0f, 384.0f, -256.0f, 4096.0f);
                parseCoords9133(2, byteBuffer, 1, -256.0f, 256.0f, -256.0f, 256.0f);
                byteBuffer.position(byteBuffer.position() + 6);
                this.rotation = LLQuaternion.INSTANCE.parseU16Vec3(byteBuffer, -1.0f, 1.0f);
                break;
            case 60:
            case 76:
                if (byteBuffer.limit() == 76) {
                    byteBuffer.position(byteBuffer.position() + 16);
                }
                parseCoords9133(0, byteBuffer, 2, 0.0f, 0.0f, 0.0f, 0.0f);
                parseCoords9133(2, byteBuffer, 2, 0.0f, 0.0f, 0.0f, 0.0f);
                byteBuffer.position(byteBuffer.position() + 12);
                this.rotation = LLQuaternion.INSTANCE.parseFloatVec3(byteBuffer);
                break;
        }
    }

    private final void applyHoverText(HoverText hoverText) {
        if (Objects.equal(this.hoverText, hoverText)) {
            return;
        }
        this.hoverText = hoverText;
        DrawableObject drawableObject = getDrawableObject();
        /* BUILD 9.174: forward clears too. A null
         * hoverText (llSetText("") / empty Text in a
         * full or compressed update) was dropped here,
         * so the drawable kept drawing the previous
         * text live; Firestorm applies the latest
         * text including empty. setHoverText(null)
         * already clears the drawable text. */
        if (drawableObject != null) {
            drawableObject.setHoverText(hoverText);
        }
    }

    private final int attachmentIDFromState(int i) {
        return (((i & 255) & AGENT_ATTACH_MASK) >> 4) | (((i & 255) & (-241)) << 4);
    }

    /* BUILD 9.133 allocation hunt: per-thread
     * world-matrix scratch. calculateWorldMatrix
     * allocated two float[16] per object update;
     * when the result equalled the current matrix
     * (static objects re-sent by terse updates)
     * both were garbage, and when it changed one
     * was. ON: compute into scratch; the caller
     * copies only on change (one allocation) and
     * allocates nothing when unchanged. Recursion
     * into children happens after the copy/compare,
     * so scratch reuse cannot alias a retained
     * matrix. OFF: exact 9.132. */
    private static final ThreadLocal<float[][]>
            WORLD_SCRATCH9133 =
            new ThreadLocal<float[][]>() {
                @Override
                protected float[][] initialValue() {
                    return new float[][]{new float[16],
                            new float[16]};
                }
            };

    /* gc is read once by the caller: the retain
     * decision must match the allocation decision
     * even if the toggle flips mid-update. */
    private final float[] calculateWorldMatrix(
            float[] floats3, boolean gc9133) {
        LLQuaternion rot = this.rotation;
        if (rot == null) {
            return null;
        }
        if (gc9133) {
            float[][] scratch = WORLD_SCRATCH9133.get();
            this.objectCoords.MatrixTranslate(scratch[1],
                    0, floats3, 0, 0);
            Matrix.multiplyMM(scratch[0], 0, scratch[1],
                    0, rot.getInverseMatrix(), 0);
            return scratch[0];
        }
        float[] floats = new float[16];
        float[] floats2 = new float[16];
        this.objectCoords.MatrixTranslate(floats2, 0, floats3, 0, 0);
        Matrix.multiplyMM(floats, 0, floats2, 0, rot.getInverseMatrix(), 0);
        return floats;
    }

    /* BUILD 9.133: child traversal without a
     * LinkedTreeIterator allocation per node per
     * update. Order is the iterator's order
     * (first child, then nextChild chain); the
     * next sibling is captured before the body
     * runs, so a body that unlinks its own node
     * cannot derail the walk. Ungated order-
     * identical conversion (counted). */
    /* Mode dispatch instead of a visitor object:
     * an anonymous visitor would allocate exactly
     * what the iterator did. 0 = child
     * updateWorldMatrix(true); 1 = child
     * updateSpatialIndex(z). */
    private final void forEachChild9133(int mode,
            boolean z) {
        LinkedTreeNode<SLObjectInfo> node =
                this.treeNode.getFirstChild();
        while (node != null) {
            LinkedTreeNode<SLObjectInfo> next =
                    node.getNextChild();
            com.lumiyaviewer.lumiya.render.Perf9133
                    .treeIteratorsAvoided++;
            SLObjectInfo child = node.getDataObject();
            if (mode == 0) {
                child.updateWorldMatrix(true);
            } else {
                child.updateSpatialIndex(z);
            }
            node = next;
        }
    }

    private final DrawableObject getDrawableObject() {
        DrawListObjectEntry existingDrawListEntry = getExistingDrawListEntry();
        if (existingDrawListEntry instanceof DrawListPrimEntry) {
            return ((DrawListPrimEntry) existingDrawListEntry).getDrawableObject();
        }
        return null;
    }

    private final void parseNameValuePairs(String str) {
        String prevGroupTitle = this.groupTitle;
        this.groupTitle = "";
        for (String line : KtTextDefaults.split$default((CharSequence) str, new String[]{"\n"}, false, 0, 6, (Object) null)) {
            String part = line;
            if (KtTextDefaults.startsWith$default(part, "AttachItemID ", false, 2, (Object) null)) {
                int i = 0;
                String part2 = part;
                while (i < 4) {
                    int indexOf = KtTextDefaults.indexOf$default((CharSequence) part2, ' ', 0, false, 6, (Object) null);
                    if (indexOf >= 0) {
                        String strSubstring = part2.substring(indexOf + 1);
                        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                        part2 = strSubstring;
                    }
                    i++;
                    part2 = StringsKt.trim((CharSequence) part2).toString();
                }
                try {
                    UUIDPool.Companion companion = UUIDPool.INSTANCE;
                    UUID uuidFromString = UUID.fromString(part2);
                    Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
                    this.attachedToUUID = companion.getUUID(uuidFromString);
                } catch (Exception e) {
                    this.attachedToUUID = null;
                }
            } else if (KtTextDefaults.startsWith$default(part, "DisplayName ", false, 2, (Object) null)) {
                int i2 = 0;
                while (i2 < 4) {
                    int index = KtTextDefaults.indexOf$default((CharSequence) part, ' ', 0, false, 6, (Object) null);
                    if (index >= 0) {
                        String strSubstring2 = part.substring(index + 1);
                        Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                        part = strSubstring2;
                    }
                    i2++;
                    part = StringsKt.trim((CharSequence) part).toString();
                }
                this.name = part;
                this.nameKnown = true;
            } else if (KtTextDefaults.startsWith$default(part, "Title ", false, 2, (Object) null)) {
                int i3 = 0;
                while (i3 < 4) {
                    int index3 = KtTextDefaults.indexOf$default((CharSequence) part, ' ', 0, false, 6, (Object) null);
                    if (index3 >= 0) {
                        String strSubstring3 = part.substring(index3 + 1);
                        Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
                        part = strSubstring3;
                    } else if (i3 > 0) {
                        part = "";
                        break;
                    }
                    i3++;
                    part = StringsKt.trim((CharSequence) part).toString();
                }
                this.groupTitle = part;
            }
        }
        if (!prevGroupTitle.equals(this.groupTitle)) {
            refreshNameTag();
        }
    }

    private final void updateAttachments() {
        DrawableAvatar it;
        if (isAvatar() && (it = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this)) != null && it != null) {
            it.updateAttachments();
        }
    }

    public final void refreshNameTag() {
        DrawableAvatar it;
        DrawableAvatarStub it2;
        if (isAvatar()) {
            if ((it = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(this)) != null) {
                it.refreshNameTag();
            }
            if ((it2 = SpatialIndex.INSTANCE.getInstance().getDrawableAvatarStub(this)) != null) {
                it2.refreshNameTag();
            }
        }
    }

    private final void updateSpatialIndex(SpatialObjectIndex spatialObjectIndex, boolean z) {
        updateWorldMatrix(false);
        if (z) {
            synchronized (this) {
                this.drawListEntry = null;
                Unit unit = Unit.INSTANCE;
            }
        }
        if (spatialObjectIndex != null && !this.isDead) {
            DrawListObjectEntry drawListEntry = getDrawListEntry();
            Intrinsics.checkNotNull(drawListEntry);
            spatialObjectIndex.updateObject(drawListEntry);
        }
        if (isAvatar()) {
            forEachChild9133(0, z);
        } else {
            forEachChild9133(1, z);
        }
    }

    public final void ApplyObjectProperties(ObjectProperties.ObjectData objectData) {
        Intrinsics.checkNotNullParameter(objectData, "objectData");
        this.name = SLMessage.INSTANCE.stringFromVariableOEM(objectData.Name);
        this.description = SLMessage.INSTANCE.stringFromVariableUTF(objectData.Description);
        this.touchName = SLMessage.INSTANCE.stringFromVariableUTF(objectData.TouchName);
        this.creatorUUID = objectData.CreatorID;
        this.ownerUUID = objectData.OwnerID;
        this.saleType = (byte) objectData.SaleType;
        this.salePrice = objectData.SalePrice;
        this.nameKnown = true;
        this.nameRequested = false;
    }

    private final void applyParticleBlock(byte[] psBlock) {
        if (psBlock != null) {
            if (!(psBlock.length == 0)) {
                int crc = PartSysData.INSTANCE.blockCRC(psBlock);
                if (crc == 0) {
                    this.particleData = null;
                    this.particleBlockCRC = 0;
                    return;
                } else {
                    // BUILD 9.23: a delivered non-null block is a
                    // new generation even at the same CRC (see
                    // particleBlockGeneration).
                    this.particleBlockGeneration++;
                    if (crc == this.particleBlockCRC) {
                        return;
                    }
                    PartSysData.ParseOutcome outcome = PartSysData.INSTANCE.parse(psBlock);
                    this.particleData = outcome.data;
                    this.particleBlockCRC = crc;
                    return;
                }
            }
        }
        this.particleData = null;
        this.particleBlockCRC = 0;
    }

    /* BUILD 9.165 stale-echo guard: while this prim
     * is the active edit target and steps are still
     * landing, a sim ObjectUpdate echo carries an
     * older transform (hold sends are 500 ms apart;
     * with the pre-9.165 raw-xyz pack it could carry
     * a flipped one). Re-assert the live local edit
     * transform over it -- position/rotation only;
     * every other field of the update (scale, TE,
     * materials, hover, particles) has already
     * applied normally above. Outside the guard
     * window / after Done, updates apply untouched,
     * so a refused edit still snaps back. */
    private final void reassertEditTransform9165() {
        try {
            if (!com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.echoGuard9165(
                            com.lumiyaviewer.lumiya
                                    .render
                                    .ObjectEdit9158
                                    .active9158,
                            com.lumiyaviewer.lumiya
                                    .render
                                    .ObjectEdit9158
                                    .targetLocalID9158,
                            this.localID,
                            System.currentTimeMillis(),
                            com.lumiyaviewer.lumiya
                                    .render
                                    .ObjectEdit9158
                                    .lastStepMs9165)) {
                return;
            }
            float[] c = com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.centre9158;
            float[] q = com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.editQuat9165;
            this.objectCoords.set(0, c[0], c[1], c[2]);
            /* BUILD 9.188: re-assert the predicted
             * size too, once a size step armed it. */
            if (com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.sizeGuard9188) {
                float[] sc = com.lumiyaviewer.lumiya
                        .render.ObjectEdit9158
                        .editScale9188;
                this.objectCoords.set(1, sc[0],
                        sc[1], sc[2]);
            }
            if (this.rotation != null) {
                this.rotation.setComponents9134(
                        q[0], q[1], q[2], q[3]);
            } else {
                this.rotation = new LLQuaternion(
                        q[0], q[1], q[2], q[3]);
            }
            com.lumiyaviewer.lumiya.render
                    .ObjectEdit9158.echoGuarded9165++;
            updateSpatialIndex(false);
        } catch (Throwable ignored9165) {
            /* Guard is cosmetic; never break an update. */
        }
    }

    public final void ApplyObjectUpdate(ObjectUpdate.ObjectData objectData) {
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_OBJECT_UPDATE);
        try {
            applyObjectUpdateFull9136(objectData);
            reassertEditTransform9165();
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private final void applyObjectUpdateFull9136(ObjectUpdate.ObjectData objectData) {
        int i;
        HoverText hover;
        Intrinsics.checkNotNullParameter(objectData, "objectData");
        this.localID = objectData.ID;
        applyParticleBlock(objectData.PSBlock);
        // BUILD 9.110: TextureAnim block (was dropped).
        applyTextureAnim(objectData.TextureAnim, "full");
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        UUID uuid = objectData.FullID;
        Intrinsics.checkNotNull(uuid);
        this.uuid = companion.getUUID(uuid);
        this.UpdateFlags = objectData.UpdateFlags;
        this.parentID = objectData.ParentID;
        this.attachmentID = attachmentIDFromState(objectData.State);
        UUID ownerID = objectData.OwnerID;
        if (ownerID != null && (ownerID.getLeastSignificantBits() != 0 || ownerID.getMostSignificantBits() != 0)) {
            this.ownerUUID = UUIDPool.INSTANCE.getUUID(ownerID);
        }
        Vector3Array vector3Array = this.objectCoords;
        LLVector3 lLVector3 = objectData.Scale;
        Intrinsics.checkNotNull(lLVector3);
        vector3Array.set(1, lLVector3);
        /* BUILD 9.180: hover wire text is UTF-8;
         * OEM/ISO-8859-1 turned hearts and
         * other symbols into junk glyphs. */
        String stringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableUTF(objectData.Text);
        com.lumiyaviewer.lumiya.render.Perf9180
                .noteHoverUtf9180(stringFromVariableOEM);
        byte[] textColor = objectData.TextColor;
        if (Strings.isNullOrEmpty(stringFromVariableOEM)) {
            hover = null;
        } else {
            HoverText.Companion companion2 = HoverText.INSTANCE;
            if (textColor == null || textColor.length < 4) {
                i = 0;
            } else {
                i = ((textColor[1] << 8) & MotionEventCompat.ACTION_POINTER_INDEX_MASK) | (textColor[0] & 255) | ((textColor[2] << 16) & 16711680) | ((textColor[3] & 255) << 24);
            }
            hover = companion2.create(stringFromVariableOEM, i);
        }
        applyHoverText(hover);
        PrimVolumeParams createFromObjectUpdate = PrimVolumeParams.INSTANCE.createFromObjectUpdate(objectData);
        if (createFromObjectUpdate != null && objectData.ExtraParams != null) {
            ByteBuffer byteBufferOrder = ByteBuffer.wrap(objectData.ExtraParams).order(ByteOrder.LITTLE_ENDIAN);
            Intrinsics.checkNotNullExpressionValue(byteBufferOrder, "order(...)");
            createFromObjectUpdate.unpackExtraParams(byteBufferOrder);
        }
        if (createFromObjectUpdate != null) {
            preserveHeldRenderMaterialIDs(
                    createFromObjectUpdate);
        }
        recordAnimatedObjectFlag(createFromObjectUpdate);
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(objectData.ObjectData);
        Intrinsics.checkNotNullExpressionValue(byteBufferWrap, "wrap(...)");
        ParseObjectData(byteBufferWrap);
        PrimParamsPool.Companion companion3 = PrimParamsPool.INSTANCE;
        PrimVolumeParams primVolumeParams = createFromObjectUpdate != null ? PrimParamsPool.INSTANCE.get(createFromObjectUpdate) : null;
        SLTextureEntry.Companion companion4 = SLTextureEntry.INSTANCE;
        byte[] bArr = objectData.TextureEntry;
        Intrinsics.checkNotNull(bArr);
        ByteBuffer byteBufferWrap2 = ByteBuffer.wrap(bArr);
        Intrinsics.checkNotNullExpressionValue(byteBufferWrap2, "wrap(...)");
        byte[] bArr2 = objectData.TextureEntry;
        Intrinsics.checkNotNull(bArr2);
        // BUILD 8.9-diag (churn round 2): a zero-length
        // TextureEntry block is the reference's explicit
        // "no TE change" case (llprimitive.cpp's size==0
        // early-outs) -- the delivery carries NO texture
        // entry, so it may not judge TE state. The pass is
        // built from the STORED entry plus this delivery's
        // new volume params, and teCarried=false makes
        // withMedia hold all TE-derived state (see there).
        // The pre-8.9 code parsed the empty block into a
        // synthetic media-less TE and tore live media down.
        int teLength = bArr2.length;
        boolean teCarried = teLength > 0;
        SLTextureEntry passTextures;
        if (teCarried) {
            passTextures = parseTextureEntry9135(byteBufferWrap2, teLength);
        } else {
            PrimDrawParams stored = this.rawDrawParams;
            passTextures = stored != null ? stored.getTextures() : null;
        }
        PrimDrawParams rawDrawParams = companion3.get(new PrimDrawParams(primVolumeParams, passTextures));
        // BUILD 9.133: full update carries MediaURL.
        noteMediaUrl9133(SLMessage.INSTANCE.stringFromVariableUTF(objectData.MediaURL));
        onTexturesUpdate(rawDrawParams.getTextures());
        noteDelivery("full", createFromObjectUpdate != null
                && createFromObjectUpdate.extraParamsCensus != null
                ? createFromObjectUpdate.extraParamsCensus
                : "absent");
        PrimDrawParams primDrawParams = withMaterials(rawDrawParams, false, teCarried);
        deliverPrimDrawParams(primDrawParams, "full");
        // BUILD 7.6 (F1): canonicalise through the material-aware
        // rule, not a bare pool get -- the pooled twin of a
        // material-carrying delivery is material-less (equals
        // ignores faceMaterials) and must not overwrite it.
        this.primDrawParams = canonicalPrimDrawParams(primDrawParams);
        parseNameValuePairs(SLMessage.INSTANCE.stringFromVariableUTF(objectData.NameValue));
        updateSpatialIndex(false);
    }

    public final void ApplyObjectUpdate(ObjectUpdateCompressed.ObjectData objectData) throws UnsupportedObjectTypeException {
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_OBJECT_UPDATE);
        try {
            applyObjectUpdateCompressed9136(objectData);
            reassertEditTransform9165();
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private final void applyObjectUpdateCompressed9136(ObjectUpdateCompressed.ObjectData objectData) throws UnsupportedObjectTypeException {
        SLTextureEntry textureEntry;
        String str;
        HoverText hoverTextCreate;
        Intrinsics.checkNotNullParameter(objectData, "objectData");
        byte[] compressedData = objectData.Data;
        /* BUILD 9.135 allocation: the native apply is
         * dead work -- every field it writes (localID,
         * attachmentID, parentID, UpdateFlags, coords,
         * rotation) is unconditionally overwritten by
         * the JVM parse below, which always runs. It
         * cost allocateDirect + int[5] + float[10] +
         * JNI per compressed update for nothing.
         * Gated: ON skips it, OFF is the exact 9.134
         * path. */
        if (isNativeLoaded && compressedData != null
                && com.lumiyaviewer.lumiya.render.Perf9131
                        .gcEnabled()) {
            com.lumiyaviewer.lumiya.render.Perf9135
                    .nativeCompressedSkipped++;
        }
        if (isNativeLoaded && compressedData != null
                && !com.lumiyaviewer.lumiya.render.Perf9131
                        .gcEnabled()) {
            try {
                ByteBuffer buf = ByteBuffer.allocateDirect(compressedData.length);
                buf.put(compressedData);
                buf.flip();
                int[] outInts = new int[5];
                float[] outFloats = new float[10];
                Intrinsics.checkNotNull(buf);
                if (nativeApplyObjectUpdate(buf, compressedData.length, outInts, outFloats)) {
                    this.localID = outInts[0];
                    this.attachmentID = outInts[2];
                    this.parentID = outInts[3];
                    this.UpdateFlags = outInts[4];
                    /* BUILD 9.134 allocation: coords
                     * straight into objectCoords and
                     * rotation mutated in place under
                     * gl_gc_reduction (was 2x LLVector3
                     * + 1x LLQuaternion per compressed
                     * update, both paths). Rotation
                     * holders read live fields; matrix
                     * caches invalidated by
                     * setComponents9134. */
                    if (com.lumiyaviewer.lumiya.render
                            .Perf9131.gcEnabled()
                            && this.rotation != null) {
                        this.objectCoords.set(0, outFloats[0],
                                outFloats[1], outFloats[2]);
                        this.objectCoords.set(1, outFloats[3],
                                outFloats[4], outFloats[5]);
                        this.rotation.setComponents9134(
                                outFloats[6], outFloats[7],
                                outFloats[8], outFloats[9]);
                        com.lumiyaviewer.lumiya.render
                                .Perf9134
                                .compressedCoordsDirect++;
                    } else {
                        this.objectCoords.set(0, new LLVector3(outFloats[0], outFloats[1], outFloats[2]));
                        this.objectCoords.set(1, new LLVector3(outFloats[3], outFloats[4], outFloats[5]));
                        this.rotation = new LLQuaternion(outFloats[6], outFloats[7], outFloats[8], outFloats[9]);
                    }
                }
            } catch (Throwable e) {
                Debug.Log("SLObjectInfo: nativeApplyObjectUpdate failed, using JVM fallback: " + e.getMessage());
            }
        }
        this.UpdateFlags = objectData.UpdateFlags;
        ByteBuffer byteBuffer = ByteBuffer.wrap(objectData.Data);
        byteBuffer.order(ByteOrder.BIG_ENDIAN);
        this.uuid = UUIDPool.INSTANCE.setUUID(this.uuid, byteBuffer.getLong(), byteBuffer.getLong());
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        this.localID = byteBuffer.getInt();
        byte b = byteBuffer.get();
        if (b != 9) {
            throw new UnsupportedObjectTypeException(b);
        }
        this.attachmentID = attachmentIDFromState(byteBuffer.get());
        byteBuffer.position(byteBuffer.position() + 4 + 1 + 1);
        Intrinsics.checkNotNull(byteBuffer);
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled() && this.rotation != null) {
            /* BUILD 9.134 allocation: same values,
             * read straight into storage (parseFloatVec
             * order preserved: first vec is scale
             * slot 1, second is position slot 0;
             * rotation w derived exactly as
             * parseFloatVec3). */
            float sx = byteBuffer.getFloat();
            float sy = byteBuffer.getFloat();
            float sz = byteBuffer.getFloat();
            this.objectCoords.set(1, sx, sy, sz);
            float px = byteBuffer.getFloat();
            float py = byteBuffer.getFloat();
            float pz = byteBuffer.getFloat();
            this.objectCoords.set(0, px, py, pz);
            float qx = byteBuffer.getFloat();
            float qy = byteBuffer.getFloat();
            float qz = byteBuffer.getFloat();
            float qw2 = 1.0f - ((qx * qx) + (qy * qy)
                    + (qz * qz));
            this.rotation.setComponents9134(qx, qy, qz,
                    qw2 > 0.0f ? (float) Math.sqrt(qw2)
                            : 0.0f);
            com.lumiyaviewer.lumiya.render.Perf9134
                    .compressedCoordsDirect++;
        } else {
            LLVector3.Companion companion = LLVector3.INSTANCE;
            LLVector3 floatVec = companion.parseFloatVec(byteBuffer);
            LLVector3 floatVec2 = LLVector3.INSTANCE.parseFloatVec(byteBuffer);
            this.objectCoords.set(1, floatVec);
            this.objectCoords.set(0, floatVec2);
            this.rotation = LLQuaternion.INSTANCE.parseFloatVec3(byteBuffer);
        }
        int i = byteBuffer.getInt();
        byteBuffer.order(ByteOrder.BIG_ENDIAN);
        long j = byteBuffer.getLong();
        long j2 = byteBuffer.getLong();
        if (this.ownerUUID == null || (j != 0 && j2 != 0)) {
            this.ownerUUID = UUIDPool.INSTANCE.setUUID(this.ownerUUID, j, j2);
        }
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
        if ((i & 128) != 0) {
            byteBuffer.position(byteBuffer.position() + 12);
        }
        if ((i & 32) != 0) {
            this.parentID = byteBuffer.getInt();
        } else {
            // BUILD 9.97: Firestorm defaults parent_id to 0 when
            // flag 0x20 is absent (llviewerobject.cpp). Retaining
            // the old value kept a child-turned-root composed
            // under its old parent: region-absolute position
            // drawn displaced/rotated by the parent matrix,
            // coherent linkset floating, never healed by later
            // compressed/terse updates.
            this.parentID = 0;
        }
        if ((i & 2) != 0) {
            byteBuffer.position(byteBuffer.position() + 1);
        } else if ((i & 1) != 0) {
            /* BUILD 9.115: scratchpad is U32 size + that
             * many bytes (Firestorm llviewerobject.cpp
             * ScratchPadSize/PartData). Phoenix skipped a
             * U8 length and no data, misaligning every
             * field after it (hover, particles, extra
             * params incl. 128, TE) on any prim carrying
             * scratchpad data. Clamp to the buffer so a
             * corrupt size cannot throw here. */
            int scratchSize = byteBuffer.getInt();
            int skip = Math.max(0, Math.min(scratchSize,
                    byteBuffer.remaining()));
            byteBuffer.position(
                    byteBuffer.position() + skip);
        }
        if ((i & 4) != 0) {
            int iPosition = byteBuffer.position();
            int i2 = 0;
            while (iPosition + i2 < byteBuffer.capacity() && byteBuffer.get(iPosition + i2) != 0) {
                i2++;
            }
            if (i2 != 0) {
                byte[] bytes = new byte[i2];
                byteBuffer.get(bytes, 0, i2);
                try {
                    /* BUILD 9.180: UTF-8, see full route. */
                    Charset charsetForName = Charset.forName("UTF-8");
                    Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                    str = new String(bytes, charsetForName);
                } catch (RuntimeException e2) {
                    str = null;
                }
            } else {
                str = null;
            }
            byteBuffer.position(i2 + iPosition + 1);
            /* BUILD 9.115: the 4-byte hover colour follows
             * the string unconditionally (Firestorm
             * unpacks it even for empty text). Phoenix
             * consumed it only for non-empty text, so an
             * empty-text prim misaligned everything after
             * (particles, extra params incl. 128, TE). */
            int hoverColor = byteBuffer.getInt();
            if (Strings.isNullOrEmpty(str)) {
                hoverTextCreate = null;
            } else {
                HoverText.Companion companion2 = HoverText.INSTANCE;
                Intrinsics.checkNotNull(str);
                hoverTextCreate = companion2.create(str, hoverColor);
            }
            com.lumiyaviewer.lumiya.render.Perf9180
                    .noteHoverUtf9180(str);
            applyHoverText(hoverTextCreate);
        }
        if ((i & 512) != 0) {
            // BUILD 9.133 (webpage sync): flag 0x200 is the
            // MediaURL version string (Firestorm
            // llviewerobject.cpp compressed unpack). It was
            // skipped unread, so the steady-state compressed
            // stream's media version bumps -- script or
            // another viewer navigating the page -- never
            // refetched ObjectMedia and the face kept the
            // old page. Capture it; absence means empty,
            // exactly as Firestorm's checkMediaURL("").
            int mediaUrlStart9133 = byteBuffer.position();
            while (byteBuffer.get() != 0) {
            }
            int mediaUrlLen9133 = byteBuffer.position() - mediaUrlStart9133 - 1;
            byte[] mediaUrlBytes9133 = new byte[Math.max(0, mediaUrlLen9133)];
            if (mediaUrlLen9133 > 0) {
                byteBuffer.position(mediaUrlStart9133);
                byteBuffer.get(mediaUrlBytes9133);
                byteBuffer.position(mediaUrlStart9133 + mediaUrlLen9133 + 1);
            }
            noteMediaUrl9133(new String(mediaUrlBytes9133,
                    java.nio.charset.StandardCharsets.UTF_8));
        } else {
            noteMediaUrl9133("");
        }
        if ((i & 8) != 0) {
            // BUILD 9.20: flag 0x8 is the legacy particle
            // system block (86 bytes). This was skipped
            // unread, so emitters arriving by compressed
            // update -- the steady-state stream -- never
            // produced particles; only a full ObjectUpdate
            // PSBlock did. Firestorm unpacks it here
            // (llviewerobject.cpp unpackParticleSource
            // legacy) and deletes the source when neither
            // 0x8 nor 0x400 (new system, after the TE) is
            // present.
            byte[] psBlock = new byte[86];
            byteBuffer.get(psBlock);
            applyParticleBlock(psBlock);
        } else if ((i & 1024) == 0) {
            this.particleData = null;
            this.particleBlockCRC = 0;
        }
        int iPosition2 = byteBuffer.position();
        int i3 = byteBuffer.get() & 255;
        for (int k = 0; k < i3; k++) {
            byteBuffer.getShort();
            byteBuffer.position(byteBuffer.getInt() + byteBuffer.position());
        }
        int k2 = i & 16;
        if (k2 != 0) {
            byteBuffer.position(byteBuffer.position() + 16);
            byteBuffer.position(byteBuffer.position() + 4 + 1 + 4);
        }
        if ((i & 256) != 0) {
            while (byteBuffer.get() != 0) {
            }
        }
        PrimVolumeParams fromPackedData = PrimVolumeParams.INSTANCE.createFromPackedData(byteBuffer);
        // BUILD 8.9-diag (churn round 2): the U32 length is
        // read on its own so a ZERO-length TE block -- the
        // reference's explicit "no TE change" case
        // (llprimitive.cpp's size==0 early-outs), and the
        // steady state of the compressed stream for an
        // object whose TE has not changed -- is detected
        // BEFORE create() can synthesise an empty TE from
        // it. A no-TE delivery's pass is built from the
        // STORED entry plus the new volume params, and
        // teCarried=false makes withMedia hold all
        // TE-derived state. (Skipping create() is
        // buffer-safe: the only later read rewinds to
        // iPosition2 for the extra params.)
        int teLength = -1;
        int teEnd = -1;
        try {
            teLength = byteBuffer.getInt();
            teEnd = byteBuffer.position() + Math.max(teLength, 0);
            textureEntry = teLength > 0
                    ? parseTextureEntry9135(byteBuffer, teLength) : null;
        } catch (Exception e3) {
            textureEntry = null;
        }
        boolean teCarried = teLength > 0;
        // BUILD 9.20: after the TE, flag 0x40 carries a
        // 16-byte texture-anim block and flag 0x400 the
        // new-format particle system (Firestorm
        // llvovolume.cpp). Both were ignored, so
        // new-format emitters in compressed updates
        // never produced particles either. Validate the
        // block shape before applying so a misaligned
        // read cannot clear a live system.
        // BUILD 9.110: flag 0x40's TextureAnim block
        // sits between the TE and the 0x400 particle
        // block; it was skipped unread. Absent flag
        // clears held anim (Firestorm); present-but-
        // unlocatable keeps it (see
        // applyCompressedTextureAnim).
        // BUILD 9.121: the field is U32 length (16) +
        // 16-byte block (snow scan _43); reading the
        // block at teEnd froze the animation. See
        // compressedTextureAnimBlock.
        if ((i & 64) != 0) {
            byte[] animBlock = null;
            try {
                animBlock = compressedTextureAnimBlock(
                        byteBuffer, teEnd);
            } catch (Exception eAnim) {
                animBlock = null;
            }
            applyCompressedTextureAnim(true, animBlock);
        } else {
            applyCompressedTextureAnim(false, null);
        }
        if ((i & 1024) != 0) {
            try {
                int pos = compressedParticleBlockOffset(
                        teEnd, (i & 64) != 0);
                int remaining = byteBuffer.capacity() - pos;
                if (pos >= 0 && remaining >= 94 && remaining <= 98
                        && byteBuffer.getInt(pos) == 68) {
                    byte[] psBlock = new byte[remaining];
                    byteBuffer.position(pos);
                    byteBuffer.get(psBlock);
                    applyParticleBlock(psBlock);
                }
            } catch (Exception e5) {
                Debug.Log("Failed to retrieve particles in compressed update");
            }
        }
        SLTextureEntry passTextures = textureEntry;
        if (!teCarried) {
            PrimDrawParams stored = this.rawDrawParams;
            passTextures = stored != null ? stored.getTextures() : null;
        }
        try {
            onTexturesUpdate(passTextures);
        } catch (Exception e4) {
            Debug.Log("Failed to retrieve textures in compressed update");
        }
        if (fromPackedData != null) {
            byteBuffer.position(iPosition2);
            fromPackedData.unpackExtraParams(byteBuffer);
            preserveHeldRenderMaterialIDs(fromPackedData);
        }
        recordAnimatedObjectFlag(fromPackedData);
        noteDelivery("compressed", fromPackedData != null
                && fromPackedData.extraParamsCensus != null
                ? fromPackedData.extraParamsCensus : "absent");
        PrimDrawParams primDrawParams = withMaterials(PrimParamsPool.INSTANCE.get(new PrimDrawParams(fromPackedData != null ? PrimParamsPool.INSTANCE.get(fromPackedData) : null, passTextures)), false, teCarried);
        deliverPrimDrawParams(primDrawParams, "compressed");
        updateSpatialIndex(false);
    }

    public final void ApplyTerseObjectUpdate(ImprovedTerseObjectUpdate.ObjectData objectData) {
        int sampleToken9136 = com.lumiyaviewer.lumiya
                .render.Perf9136.begin(
                com.lumiyaviewer.lumiya.render.Perf9136
                        .CAT_OBJECT_UPDATE);
        try {
            applyTerseObjectUpdate9136(objectData);
            reassertEditTransform9165();
        } finally {
            com.lumiyaviewer.lumiya.render.Perf9136
                    .end(sampleToken9136);
        }
    }

    private final void applyTerseObjectUpdate9136(ImprovedTerseObjectUpdate.ObjectData objectData) {
        Intrinsics.checkNotNullParameter(objectData, "objectData");
        ByteBuffer wrap = ByteBuffer.wrap(objectData.Data);
        wrap.order(ByteOrder.LITTLE_ENDIAN);
        wrap.getInt();
        this.attachmentID = attachmentIDFromState(wrap.get());
        if (wrap.get() != 0) {
            wrap.position(wrap.position() + 16);
        }
        Intrinsics.checkNotNull(wrap);
        parseCoords9133(0, wrap, 2, 0.0f, 0.0f, 0.0f, 0.0f);
        parseCoords9133(2, wrap, 1, -128.0f, 128.0f, -128.0f, 128.0f);
        wrap.position(wrap.position() + 6);
        this.rotation = LLQuaternion.INSTANCE.parseU16Vec3(wrap, -1.0f, 1.0f);
        wrap.position(wrap.position() + 6);
        byte[] bArr = objectData.TextureEntry;
        Intrinsics.checkNotNull(bArr);
        if (bArr.length > 4) {
            byte[] bArr2 = objectData.TextureEntry;
            Intrinsics.checkNotNull(bArr2);
            ByteBuffer byteBuffer = ByteBuffer.wrap(bArr2);
            byteBuffer.position(4);
            SLTextureEntry.Companion companion2 = SLTextureEntry.INSTANCE;
            Intrinsics.checkNotNull(byteBuffer);
            SLTextureEntry create = parseTextureEntry9135(byteBuffer, byteBuffer.remaining());
            onTexturesUpdate(create);
            PrimDrawParams currentPrimDrawParams = this.primDrawParams;
            if (currentPrimDrawParams != null && (!create.equals(currentPrimDrawParams.getTextures())
                    || textureMaterialIDsChanged(currentPrimDrawParams.getTextures(), create))) {
                noteDelivery("terse", "terse-no-extra-params");
                PrimDrawParams primDrawParams2 = withMaterials(PrimParamsPool.INSTANCE.get(new PrimDrawParams(currentPrimDrawParams.getVolumeParams(), create)), true, true);
                deliverPrimDrawParams(primDrawParams2, "terse");
            }
        }
        updateSpatialIndex(false);
    }

    public final void addChild(SLObjectInfo objectInfo) {
        SLObjectInfo attachedTo;
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        this.treeNode.addChild(objectInfo.treeNode);
        if (objectInfo.isAttachment && (attachedTo = objectInfo.getAttachedTo()) != null) {
            attachedTo.updateAttachments();
        }
        // BUILD 37: every reparent funnels through here. The hook is
        // kept as the registry's documented reparent point, but it no
        // longer tears anything down: a linkset's control avatar
        // persists across attach/detach (see ControlAvatars).
        ControlAvatars.reevaluateRoot(objectInfo);
    }

    public final void clearDrawListEntry() {
        synchronized (this) {
            this.drawListEntry = null;
            Unit unit = Unit.INSTANCE;
        }
    }

    public final LLVector3 getAbsolutePosition() {
        SLObjectInfo parentObject = getParentObject();
        LLVector3 vector3 = this.objectCoords.get(0);
        if (parentObject == null) {
            return vector3;
        }
        while (parentObject != null) {
            parentObject.objectCoords.addToVector(0, vector3);
            parentObject = parentObject.getParentObject();
        }
        return vector3;
    }

    public final SLObjectInfo getAttachedTo() {
        SLObjectInfo parentObject = getParentObject();
        if (parentObject != null) {
            return parentObject.isAvatar() ? parentObject : parentObject.getAttachedTo();
        }
        return null;
    }

    public final String getDescription() {
        return this.description;
    }

    public final DrawListObjectEntry getDrawListEntry() {
        WeakReference<DrawListObjectEntry> weakReference = this.drawListEntry;
        DrawListObjectEntry drawListObjectEntryCreateDrawListEntry = weakReference != null ? weakReference.get() : null;
        if (drawListObjectEntryCreateDrawListEntry == null) {
            synchronized (this) {
                WeakReference<DrawListObjectEntry> weakReference2 = this.drawListEntry;
                drawListObjectEntryCreateDrawListEntry = weakReference2 != null ? weakReference2.get() : null;
                if (drawListObjectEntryCreateDrawListEntry == null) {
                    drawListObjectEntryCreateDrawListEntry = createDrawListEntry();
                    this.drawListEntry = new WeakReference<>(drawListObjectEntryCreateDrawListEntry);
                }
                Unit unit = Unit.INSTANCE;
            }
        }
        return drawListObjectEntryCreateDrawListEntry;
    }

    public final DrawListObjectEntry getExistingDrawListEntry() {
        WeakReference<DrawListObjectEntry> weakReference = this.drawListEntry;
        if (weakReference != null) {
            return weakReference.get();
        }
        return null;
    }

    public final HoverText getHoverText() {
        return this.hoverText;
    }

    /* BUILD 9.44 (FPS audit #3): whether any face of this
     * prim carries web media, from the state withMedia
     * maintains -- mediaSignature is the hash of the
     * (face, texture ID) media set (0 = no media faces) and
     * mediaEntries lands when the ObjectMedia response does.
     * Read by the draw-list cull exemption: a media surface
     * must never be culled out of the draw list. */
    public final boolean hasMediaFace() {
        return this.mediaSignature != 0 || this.mediaEntries != null;
    }

    @Override // com.lumiyaviewer.lumiya.utils.Identifiable
    public UUID getId() {
        UUID uuid = this.uuid;
        return uuid == null ? UUIDPool.ZeroUUID : uuid;
    }

    public String getName() {
        return this.name;
    }

    public final String getGroupTitle() {
        return this.groupTitle;
    }

    public final Vector3Array getObjectCoords() {
        return this.objectCoords;
    }

    public final void getObjectExtents(MatrixStack matrixStack, boolean z, LLVector3 vector3, LLVector3 vector33) {
        Intrinsics.checkNotNullParameter(matrixStack, "matrixStack");
        Intrinsics.checkNotNullParameter(vector3, "vector3");
        Intrinsics.checkNotNullParameter(vector33, "vector33");
        int elementOffset = this.objectCoords.getElementOffset(0);
        int elementOffset2 = this.objectCoords.getElementOffset(1);
        float[] data = this.objectCoords.getData();
        matrixStack.glPushMatrix();
        matrixStack.glTranslatef(data[elementOffset + 0], data[elementOffset + 1], data[elementOffset + 2]);
        LLQuaternion rot = this.rotation;
        if (rot != null) {
            matrixStack.glMultMatrixf(rot.getInverseMatrix(), 0);
        }
        float[] floats = {(-data[elementOffset2 + 0]) / 2.0f, (-data[elementOffset2 + 1]) / 2.0f, (-data[elementOffset2 + 2]) / 2.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f};
        Matrix.multiplyMV(floats, 4, matrixStack.getMMatrix(), matrixStack.getMTop(), floats, 0);
        if (z) {
            vector3.setX(floats[4]);
            vector3.setY(floats[5]);
            vector3.setZ(floats[6]);
            vector33.setX(floats[4]);
            vector33.setY(floats[5]);
            vector33.setZ(floats[6]);
        } else {
            vector3.setX(Math.min(vector3.getX(), floats[4]));
            vector3.setY(Math.min(vector3.getY(), floats[5]));
            vector3.setZ(Math.min(vector3.getZ(), floats[6]));
            vector33.setX(Math.max(vector33.getX(), floats[4]));
            vector33.setY(Math.max(vector33.getY(), floats[5]));
            vector33.setZ(Math.max(vector33.getZ(), floats[6]));
        }
        floats[0] = data[elementOffset2 + 0] / 2.0f;
        floats[1] = data[elementOffset2 + 1] / 2.0f;
        floats[2] = data[elementOffset2 + 2] / 2.0f;
        floats[3] = 1.0f;
        Matrix.multiplyMV(floats, 4, matrixStack.getMMatrix(), matrixStack.getMTop(), floats, 0);
        vector3.setX(Math.min(vector3.getX(), floats[4]));
        vector3.setY(Math.min(vector3.getY(), floats[5]));
        vector3.setZ(Math.min(vector3.getZ(), floats[6]));
        vector33.setX(Math.max(vector33.getX(), floats[4]));
        vector33.setY(Math.max(vector33.getY(), floats[5]));
        vector33.setZ(Math.max(vector33.getZ(), floats[6]));
        try {
            Iterator<SLObjectInfo> it = this.treeNode.iterator();
            while (it.hasNext()) {
                it.next().getObjectExtents(matrixStack, false, vector3, vector33);
            }
        } catch (NoSuchElementException e) {
            e.printStackTrace();
        }
        matrixStack.glPopMatrix();
    }

    public final UUID getOwnerUUID() {
        UUID owner = this.ownerUUID;
        return (owner != null && owner.getLeastSignificantBits() == 0 && owner.getMostSignificantBits() == 0) ? this.creatorUUID : owner;
    }

    public final SLObjectInfo getParentObject() {
        return this.treeNode.getParent();
    }

    public final PayInfo getPayInfo() {
        return this.payInfo;
    }

    public final PrimDrawParams getPrimDrawParams() {
        return this.primDrawParams;
    }

    /* BUILD 9.182: the raw (pre-material-override)
     * draw params, for colour/texture editing --
     * editing from the effective params would bake
     * PBR tint into the legacy texture entry. */
    public final PrimDrawParams
            getRawDrawParams9182() {
        return this.rawDrawParams != null
                ? this.rawDrawParams
                : this.primDrawParams;
    }

    /* BUILD 9.183: every prim in this linkset
     * (root first, then descendants, avatars
     * excluded). Colour/texture/PBR act on the
     * whole linkset like Firestorm's selection;
     * 9.182 acted on the root only, which is
     * invisible when the visible prims are
     * children. */
    public final java.util.List<SLObjectInfo>
            linksetPrims9183() {
        java.util.List<SLObjectInfo> out =
                new java.util.ArrayList<>();
        out.add(this);
        try {
            java.util.ArrayDeque<SLObjectInfo> queue =
                    new java.util.ArrayDeque<>();
            queue.add(this);
            while (!queue.isEmpty()) {
                SLObjectInfo cur = queue.poll();
                for (SLObjectInfo child
                        : cur.treeNode) {
                    if (child == null
                            || child.isAvatar()
                            || out.contains(child)) {
                        continue;
                    }
                    out.add(child);
                    queue.add(child);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /* BUILD 9.183: local prediction for a
     * colour/texture edit (Firestorm setTE
     * locally, then sendTEUpdate): parse the
     * exact bytes being sent and deliver them
     * through the same materials path a sim
     * echo takes, so the change is visible at
     * once and the echo lands as a no-op.
     * Cancel re-applies the original bytes the
     * same way. Fail-open: false leaves the
     * current appearance untouched. */
    public final boolean
            applyLocalTextureEntry9183(
                    byte[] textureEntry) {
        try {
            if (textureEntry == null
                    || textureEntry.length == 0) {
                return false;
            }
            PrimDrawParams current =
                    getRawDrawParams9182();
            if (current == null) {
                return false;
            }
            java.nio.ByteBuffer buf =
                    java.nio.ByteBuffer.wrap(
                            textureEntry);
            com.lumiyaviewer.lumiya.slproto
                    .textures.SLTextureEntry te =
                    parseTextureEntry9135(buf,
                            textureEntry.length);
            if (te == null) {
                return false;
            }
            PrimDrawParams raw =
                    PrimParamsPool.INSTANCE.get(
                            new PrimDrawParams(
                                    current
                                            .getVolumeParams(),
                                    te));
            /* BUILD 9.185: store the predicted
             * raw params explicitly. The next
             * colour/texture build reads
             * getRawDrawParams9182(); it must
             * start from this latest predicted
             * entry, never a pre-edit one, or
             * the other change is clobbered. */
            this.rawDrawParams = raw;
            com.lumiyaviewer.lumiya.render.Perf9185
                    .tePredictRaw9185++;
            onTexturesUpdate(te);
            PrimDrawParams effective =
                    withMaterials(raw, false, true);
            deliverPrimDrawParams(effective,
                    "local9183");
            this.primDrawParams =
                    canonicalPrimDrawParams(
                            effective);
            com.lumiyaviewer.lumiya.render.Perf9183
                    .localPredict9183++;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    // BUILD 7.6 (F1, build7.5-draw-audit.md): material-aware
    // delivery. PrimDrawParams.equals/hashCode ignore the
    // faceMaterials array, so every delivery gate that keyed on
    // equals() alone swallowed exactly the updates that change
    // only material records: the legacy-material poke could
    // never deliver, the full-parse interning restored the
    // material-less pooled twin over the delivered instance,
    // and PrimCache kept serving the first-built material-less
    // DrawablePrim for the equal key. The helpers below compare
    // material records directly (record presence per face, then
    // field-by-field) WITHOUT touching equals/hashCode, keep a
    // material-carrying instance canonical over its pooled
    // twin, and invalidate the stale cache entry on a
    // material-only delivery. Rebuild churn stays bounded:
    // invalidation fires only when records actually appear,
    // disappear, or change for this object.
    private static boolean faceMaterialRecordsEqual(FaceMaterial a, FaceMaterial b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.pbr == b.pbr
                && a.fromLegacy == b.fromLegacy
                && Float.compare(a.metallicFactor, b.metallicFactor) == 0
                && Float.compare(a.roughnessFactor, b.roughnessFactor) == 0
                && Intrinsics.areEqual(a.metallicRoughnessTexture, b.metallicRoughnessTexture)
                && Arrays.equals(a.metallicRoughnessMatrix, b.metallicRoughnessMatrix)
                && Intrinsics.areEqual(a.emissiveTexture, b.emissiveTexture)
                && Arrays.equals(a.emissiveMatrix, b.emissiveMatrix)
                && Arrays.equals(a.emissiveFactor, b.emissiveFactor)
                && a.alphaMode == b.alphaMode
                && Float.compare(a.alphaCutoff, b.alphaCutoff) == 0
                && a.doubleSided == b.doubleSided
                && Intrinsics.areEqual(a.normalTexture, b.normalTexture)
                && Arrays.equals(a.normalMatrix, b.normalMatrix)
                && Float.compare(a.normalScale, b.normalScale) == 0
                && Intrinsics.areEqual(a.specularTexture, b.specularTexture)
                && Arrays.equals(a.specularMatrix, b.specularMatrix)
                && Arrays.equals(a.specularColor, b.specularColor)
                && Float.compare(a.specularExponent, b.specularExponent) == 0
                && Float.compare(a.envIntensity, b.envIntensity) == 0
                && Float.compare(a.specularIntensity, b.specularIntensity) == 0
                && Arrays.equals(a.baseColorFactor, b.baseColorFactor)
                && Intrinsics.areEqual(a.baseColorTexture, b.baseColorTexture)
                && Intrinsics.areEqual(a.pbrMaterialID, b.pbrMaterialID)
                && a.pbrResolved == b.pbrResolved;
    }

    private static boolean faceMaterialsChanged(PrimDrawParams current, PrimDrawParams next) {
        if (current == next) {
            return false;
        }
        FaceMaterial[] a = current != null ? current.getFaceMaterials() : null;
        FaceMaterial[] b = next != null ? next.getFaceMaterials() : null;
        if (a == b) {
            return false;
        }
        int n = Math.max(a != null ? a.length : 0, b != null ? b.length : 0);
        for (int i = 0; i < n; i++) {
            FaceMaterial x = a != null && i < a.length ? a[i] : null;
            FaceMaterial y = b != null && i < b.length ? b[i] : null;
            if (!faceMaterialRecordsEqual(x, y)) {
                return true;
            }
        }
        return false;
    }

    // BUILD 8.0-diag (web media): the media twin of
    // faceMaterialsChanged. PrimDrawParams.equals ignores
    // faceMedia exactly as it ignores faceMaterials, so a
    // media record landing changes nothing equals() can see;
    // delivery, canonicalisation and cache invalidation gate
    // on this comparison as well (the F1 lesson, applied to
    // the media records). Records compare by entry identity
    // plus texture ID: the client delivers a fresh entry set
    // per response, so a re-fetch with new entries counts as
    // a change and re-registers the bindings.
    private static boolean faceMediaChanged(PrimDrawParams current, PrimDrawParams next) {
        if (current == next) {
            return false;
        }
        FaceMedia[] a = current != null ? current.getFaceMedia() : null;
        FaceMedia[] b = next != null ? next.getFaceMedia() : null;
        if (a == b) {
            return false;
        }
        int n = Math.max(a != null ? a.length : 0, b != null ? b.length : 0);
        for (int i = 0; i < n; i++) {
            FaceMedia x = a != null && i < a.length ? a[i] : null;
            FaceMedia y = b != null && i < b.length ? b[i] : null;
            if (x == y) {
                continue;
            }
            if (x == null || y == null) {
                return true;
            }
            if (x.entry != y.entry || !Intrinsics.areEqual(x.mediaTextureID, y.mediaTextureID)) {
                return true;
            }
        }
        return false;
    }

    /** Delivery-relevant record change of either kind:
     *  material records (7.1/7.6) or media records (8.0). */
    private static boolean deliveryRecordsChanged(PrimDrawParams current, PrimDrawParams next) {
        return faceMaterialsChanged(current, next) || faceMediaChanged(current, next);
    }

    /* The instance this object's field must hold for candidate:
     * the pooled canonical instance, UNLESS the candidate
     * carries material records the pooled twin lacks or holds
     * differently -- then the candidate itself stays canonical,
     * so later DrawableObject creation reads the records from
     * getPrimDrawParams() instead of the material-less twin. */
    /* BUILD 9.95: ObjectExtraParams PARAMS_LIGHT update.
     * Copies the volume params (pooled instances are
     * shared), applies or clears the light, and delivers
     * through the same withMaterials/canonical path as a
     * full update so raw state cannot resurrect it. */
    public final void applyLightExtraParams(byte[] paramData, boolean inUse) {
        PrimDrawParams current = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (current == null || current.getVolumeParams() == null) {
            return;
        }
        PrimVolumeParams copy = current.getVolumeParams().copyParams();
        if (inUse) {
            if (paramData == null || paramData.length < 16) {
                return;
            }
            java.nio.ByteBuffer buf = java.nio.ByteBuffer.wrap(paramData)
                    .order(java.nio.ByteOrder.LITTLE_ENDIAN);
            if (!copy.parseLightParams(buf)) {
                return;
            }
        } else {
            copy.clearLightParams();
        }
        PrimDrawParams raw = PrimParamsPool.INSTANCE.get(
                new PrimDrawParams(PrimParamsPool.INSTANCE.get(copy),
                        current.getTextures()));
        /* BUILD 9.106: stamp this route's own census;
         * the copy carried the previous delivery's census,
         * misattributing which delivery carried 128. */
        copy.extraParamsCensus = "[32:"
                + (paramData == null ? 0 : paramData.length)
                + (inUse ? "]" : "-cleared]");
        PrimDrawParams effective = withMaterials(raw, false, true);
        noteDelivery("light", copy.extraParamsCensus);
        deliverPrimDrawParams(effective, "light");
        this.primDrawParams = canonicalPrimDrawParams(effective);
    }

    /* BUILD 9.98: ObjectExtraParams PARAMS_EXTENDED_MESH
     * (0x70/112) route. Firestorm parameterChanged(
     * PARAMS_EXTENDED_MESH) -> onSetExtendedMeshFlags; Lumiya
     * dropped the block, so a flag delivered only on this
     * route never classified the linkset animated. Records
     * the flag exactly like the full/compressed parse
     * (recordAnimatedObjectFlag, builds 45/46 gates intact:
     * only a present block moves it -- here the block IS the
     * message; ParamInUse=false is a present block carrying
     * no flags, i.e. 0) and mirrors the flags into the pooled
     * draw params like applyLightExtraParams, so pooled state
     * and the recorded flag cannot disagree. Payload is one
     * little-endian U32 (LLExtendedMeshParams). */
    public final void applyExtendedMeshExtraParams(byte[] paramData, boolean inUse) {
        int flags = 0;
        if (inUse) {
            if (paramData == null || paramData.length < 4) {
                return;
            }
            flags = java.nio.ByteBuffer.wrap(paramData)
                    .order(java.nio.ByteOrder.LITTLE_ENDIAN).getInt();
        }
        PrimVolumeParams parsed = new PrimVolumeParams();
        parsed.ExtendedMeshFlags = flags;
        parsed.ExtendedMeshFlagsPresent = true;
        recordAnimatedObjectFlag(parsed);
        PrimDrawParams current = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (current == null || current.getVolumeParams() == null) {
            return;
        }
        if (current.getVolumeParams().ExtendedMeshFlags == flags
                && current.getVolumeParams().ExtendedMeshFlagsPresent) {
            return;
        }
        PrimVolumeParams copy = current.getVolumeParams().copyParams();
        copy.ExtendedMeshFlags = flags;
        copy.ExtendedMeshFlagsPresent = true;
        PrimDrawParams raw = PrimParamsPool.INSTANCE.get(
                new PrimDrawParams(PrimParamsPool.INSTANCE.get(copy),
                        current.getTextures()));
        copy.extraParamsCensus = "[112:"
                + (paramData == null ? 0 : paramData.length)
                + (inUse ? "]" : "-cleared]");
        PrimDrawParams effective = withMaterials(raw, false, true);
        noteDelivery("extendedMesh", copy.extraParamsCensus);
        deliverPrimDrawParams(effective, "extendedMesh");
        this.primDrawParams = canonicalPrimDrawParams(effective);
    }

    /* BUILD 9.103 (D8): ObjectExtraParams
     * PARAMS_RENDER_MATERIAL (128) route. Firestorm
     * has no receiver for this message (render-
     * material changes echo through object updates),
     * so this is completeness, not a convicted
     * carrier -- but a 128 block delivered only on
     * this route was silently dropped pre-9.103.
     * Payload shape is the case-128 body (U8 count,
     * then face U8 + BE UUID per entry);
     * ParamInUse=false clears the map. Mirrors
     * applyLightExtraParams. */
    public final void applyRenderMaterialExtraParams(
            byte[] paramData, boolean inUse) {
        PrimDrawParams current = this.rawDrawParams != null
                ? this.rawDrawParams : this.primDrawParams;
        if (current == null || current.getVolumeParams() == null) {
            return;
        }
        PrimVolumeParams copy =
                current.getVolumeParams().copyParams();
        if (inUse) {
            if (paramData == null || paramData.length < 1) {
                return;
            }
            int count = paramData[0] & 255;
            java.util.HashMap<Integer, UUID> map =
                    new java.util.HashMap<>();
            copy.RenderMaterialIDs = map;
            java.nio.ByteBuffer buf =
                    java.nio.ByteBuffer.wrap(paramData);
            buf.position(1);
            for (int e = 0; e < count; e++) {
                if (buf.remaining() < 17) {
                    break;
                }
                int face = buf.get() & 255;
                buf.order(java.nio.ByteOrder.BIG_ENDIAN);
                UUID id = UUIDPool.INSTANCE.getUUID(
                        new UUID(buf.getLong(), buf.getLong()));
                buf.order(java.nio.ByteOrder.LITTLE_ENDIAN);
                /* BUILD 9.106: zero / override-null entry
                 * = no material (legacy fallback), never
                 * a pinned placeholder. */
                if (!isNoPbrMaterial(id)) {
                    map.put(Integer.valueOf(face), id);
                }
            }
            copy.extraParamsCensus =
                    "[128:" + paramData.length + "]";
        } else {
            copy.RenderMaterialIDs = null;
            copy.extraParamsCensus = "[128:0-cleared]";
        }
        noteDelivery("renderMaterial",
                copy.extraParamsCensus);
        PrimDrawParams raw = PrimParamsPool.INSTANCE.get(
                new PrimDrawParams(
                        PrimParamsPool.INSTANCE.get(copy),
                        current.getTextures()));
        PrimDrawParams effective = withMaterials(raw, false, true);
        deliverPrimDrawParams(effective, "renderMaterial");
        this.primDrawParams =
                canonicalPrimDrawParams(effective);
    }

    private final PrimDrawParams canonicalPrimDrawParams(PrimDrawParams candidate) {
        if (candidate == null) {
            return null;
        }
        PrimDrawParams pooled = PrimParamsPool.INSTANCE.get(candidate);
        return deliveryRecordsChanged(pooled, candidate) ? candidate : pooled;
    }

    /* Deliver next if it differs by equals() OR by material
     * records; on a material change, invalidate the cached
     * DrawablePrim (under the same key the delivery is about
     * to request with) BEFORE delivering, so the request
     * rebuilds from the material-carrying params. */
    private final boolean deliverPrimDrawParams(PrimDrawParams next, String callerTag) {
        /* BUILD 9.187 ring: every TE delivery
         * for the watched edit prim, with its
         * route (full/compressed/terse/local
         * prediction), so a revert names who
         * overwrote the applied entry. */
        if (this.localID == com.lumiyaviewer
                .lumiya.render.Perf9187
                .watchLocalID9187
                && this.localID != 0
                && next != null
                && next.getTextures() != null
                && (this.primDrawParams == null
                        || this.primDrawParams
                                .getTextures() == null
                        || !next.getTextures().equals(
                                this.primDrawParams
                                        .getTextures()))) {
            com.lumiyaviewer.lumiya.render.Perf9187
                    .ring9187("teDeliver",
                            this.localID,
                            callerTag + " "
                            + com.lumiyaviewer.lumiya
                                    .render.Perf9187
                                    .teSummary9187(next
                                            .getTextures()));
        }
        boolean materialChanged = deliveryRecordsChanged(this.primDrawParams, next);
        boolean equal = Objects.equal(this.primDrawParams, next);
        if (!materialChanged && equal) {
            return false;
        }
        this.primDrawParams = next;
        DrawableObject drawableObject = getDrawableObject();
        if (drawableObject != null) {
            if (materialChanged) {
                drawableObject.invalidatePrimCacheEntry(next);
            }
            drawableObject.setPrimDrawParams(next, callerTag);
        }
        return true;
    }

    /* Terse updates carry a fresh TE but no volume data; the
     * only material-relevant change they can introduce is a
     * per-face material ID change, which the TE-equality gate
     * alone must not be trusted to see. */
    private static boolean textureMaterialIDsChanged(SLTextureEntry current, SLTextureEntry next) {
        if (current == next || current == null || next == null) {
            return false;
        }
        SLTextureEntryFace currentDefault = current.getDefaultTexture();
        SLTextureEntryFace nextDefault = next.getDefaultTexture();
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLTextureEntryFace currentFace = current.GetFace(f);
            SLTextureEntryFace nextFace = next.GetFace(f);
            UUID currentID = currentFace != null ? currentFace.getMaterialID(currentDefault) : null;
            UUID nextID = nextFace != null ? nextFace.getMaterialID(nextDefault) : null;
            if (!Intrinsics.areEqual(currentID, nextID)) {
                return true;
            }
        }
        return false;
    }

    private final PrimDrawParams withGLTFMaterials(PrimDrawParams raw) {
        return withGLTFMaterials(raw, true);
    }

    // BUILD 9.34: rewriteTE false registers the object's
    // glTF materials (so their alphaMode is available for
    // face classification) without applying the material's
    // base colour to the texture entry -- the Materials
    // shading toggle is off, so appearance stays the raw
    // TE exactly; only classification data is retained.
    private final PrimDrawParams withGLTFMaterials(PrimDrawParams raw,
            boolean rewriteTE) {
        GLTFMaterial material;
        this.rawDrawParams = raw;
        PrimVolumeParams volumeParams = raw.getVolumeParams();
        HashMap<Integer, UUID> map = volumeParams != null ? volumeParams.RenderMaterialIDs : null;
        /* BUILD 9.103 (D3/D7): even with no base IDs,
         * register once so a pending override for this
         * localID is adopted and the localID->UUID
         * binding exists for later override messages
         * (override-only state sat in pendingOverrides
         * forever pre-9.103); clear the registered set
         * so a map->null transition cannot leave stale
         * registrations. PBR application itself is
         * universal -- placed objects, worn linksets,
         * animesh and HUD attachments all arrive here;
         * there is no avatar/attachment gate. */
        if (map == null || map.isEmpty()) {
            /* BUILD 9.112 diff-register: a map->empty
             * transition unregisters the removed IDs
             * (listener refs lingered before, keeping
             * re-ask alive for dead IDs); binding +
             * pending-override adoption still runs. */
            if (this.registeredMaterialIDs != null
                    && !this.registeredMaterialIDs.isEmpty()) {
                GLTFMaterialStore.INSTANCE.unregisterObject(
                        this, this.registeredMaterialIDs);
                this.registeredMaterialIDs =
                        SetsKt.emptySet();
            }
            GLTFMaterialStore.INSTANCE.bindObject(
                    this.localID, getId());
            /* BUILD 9.116: empty-but-present 128 (map
             * non-null, count 0) gets the neutral-tint
             * fallback. BUILD 9.117: absent 128 (map
             * null) gets the guardrailed absent leg --
             * the counter prims arrive that way.
             * Materials off (rewriteTE false) is raw. */
            if (rewriteTE) {
                return withEmpty128Fallback(raw,
                        map == null);
            }
            return raw;
        }
        materialsSweepRegistry.add(this);
        Collection<UUID> collectionValues = map.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        Set<UUID> set = new HashSet<>();
        for (UUID v : collectionValues) {
            if (!isNoPbrMaterial(v)) {
                set.add(v);
            }
        }
        /* BUILD 9.112 diff-register (legacy twin):
         * register only added IDs, unregister removed
         * IDs; an unchanged set pays only bindObject
         * (binding/pending adoption, correctness) +
         * requestMaterials (fetch gate for a failed-due
         * ID, no listener dedup scan). Before, every
         * pass paid addListenerDedup's identity scan per
         * PBR ID. */
        Set<UUID> oldIDs = this.registeredMaterialIDs;
        if (oldIDs == null) {
            oldIDs = SetsKt.emptySet();
        }
        if (!set.equals(oldIDs)) {
            HashSet<UUID> removedIDs = new HashSet<>(oldIDs);
            removedIDs.removeAll(set);
            HashSet<UUID> addedIDs = new HashSet<>(set);
            addedIDs.removeAll(oldIDs);
            if (!removedIDs.isEmpty()) {
                GLTFMaterialStore.INSTANCE.unregisterObject(
                        this, removedIDs);
            }
            GLTFMaterialStore.INSTANCE.registerAddedObject(
                    this.localID, getId(), this, addedIDs);
            this.registeredMaterialIDs = set;
        } else {
            GLTFMaterialStore.INSTANCE.bindObject(
                    this.localID, getId());
        }
        if (!set.isEmpty()) {
            GLTFMaterialStore.INSTANCE.requestMaterials(set);
        }
        if (!rewriteTE) {
            return raw;
        }
        SLTextureEntry textures = raw.getTextures();
        if (textures == null) {
            return raw;
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        /* BUILD 9.103 (D2): faces 0..MAX_FACES-1 (45,
         * Firestorm MAX_TES; was 32, so faces 32..44
         * never got a record) with single-face default
         * inheritance of face 0's PBR ID across
         * submeshes. Unresolved bases now yield the
         * store's placeholder material (D1), so the TE
         * rewrite keeps the authored diffuse/tint/UV
         * until the real base colour lands. */
        /* BUILD 9.106: last-TE inheritance incl. the
         * override source face (see resolvePbrID). */
        long faceMask = textures.getFaceMask();
        SLTextureEntryFace[] faces = null;
        for (int faceIndex = 0;
                faceIndex < SLTextureEntry.MAX_FACES;
                faceIndex++) {
            int sourceFace = resolvePbrSourceFace(map,
                    faceMask, faceIndex);
            if (sourceFace < 0) {
                continue;
            }
            UUID assetID = map.get(
                    Integer.valueOf(sourceFace));
            material = GLTFMaterialStore.INSTANCE
                    .effectiveMaterial(getId(), sourceFace,
                            assetID);
            if (material == null) {
                continue;
            }
            if (faces == null) {
                faces = new SLTextureEntryFace[
                        SLTextureEntry.MAX_FACES];
                for (int i = 0;
                        i < SLTextureEntry.MAX_FACES; i++) {
                    faces[i] = textures.GetFace(i);
                }
            }
            SLTextureEntryFace source =
                    textures.GetFace(faceIndex);
            if (source == null) {
                source = defaultFace;
            }
            faces[faceIndex] = gltfFace(source, defaultFace,
                    material);
        }
        if (faces == null) {
            return raw;
        }
        SLTextureEntry effective = SLTextureEntry.INSTANCE.create(defaultFace, faces);
        return Intrinsics.areEqual(effective, textures) ? raw : new PrimDrawParams(raw.getVolumeParams(), effective, raw.getBakes());
    }

    // BUILD 7.1 (materials-specular-audit.md S5): the unified
    // material application pass, wrapping withGLTFMaterials.
    // It attaches the per-face FaceMaterial records (step 1)
    // that carry the PBR quantities past application, the
    // legacy LLMaterial records (step 3) and the shiny-byte
    // synthesis (step 2) to the draw.
    //
    // Precedence per face is Firestorm's: a glTF material
    // (the volume's RenderMaterialIDs) wins; else the face's
    // legacy material (TE field 11) if it has one; else the
    // shiny byte. A face whose material is still unresolved
    // gets no record yet -- the store's listener re-runs this
    // pass when it lands.
    //
    // Toggle OFF: BUILD 9.34 narrows step 0 -- the raw
    // params' texture entry stays untouched (no gltfFace
    // rewrite, no shiny synthesis, shading mode 0 at the
    // draw), but resolved legacy/glTF material records are
    // retained for face classification alone. Firestorm
    // has no Materials toggle: alphaMode always decides
    // the pool, and discarding it put a mesh body's skin
    // in the blended pass with a sheer clothing layer,
    // which then depth-erased the skin (LaraX stockings).
    // Registration therefore runs either way; an object
    // with no resolved material still returns the raw
    // params object-for-object.

    /* BUILD 9.135: texture-entry parse reuse. Every
     * full/compressed/terse update re-parsed the TE
     * (up to 45 faces, mutable face objects, intern
     * probe) even when the bytes were identical to
     * this object's previous delivery -- and the
     * parse result was then interned to the same
     * instance anyway. Byte-identical redelivery now
     * returns the previous entry instance directly
     * (which also makes the pooled raw params
     * instance identical, feeding the withMaterials
     * short-circuit below). Gated: OFF is the exact
     * 9.134 create() call. Buffer position advances
     * past the block exactly as a parse leaves the
     * callers expecting (they rewind/compute teEnd
     * independently, but keep the contract). */
    private final SLTextureEntry parseTextureEntry9135(
            ByteBuffer byteBuffer, int teLength) {
        if (!com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()
                || teLength <= 0
                || teLength > byteBuffer.remaining()) {
            return SLTextureEntry.INSTANCE.create(
                    byteBuffer, teLength);
        }
        int start = byteBuffer.position();
        byte[] last = this.lastTeBytes9135;
        if (last != null && last.length == teLength
                && this.lastTeEntry9135 != null) {
            boolean same = true;
            for (int i = 0; i < teLength; i++) {
                if (byteBuffer.get(start + i) != last[i]) {
                    same = false;
                    break;
                }
            }
            if (same) {
                byteBuffer.position(start + teLength);
                com.lumiyaviewer.lumiya.render.Perf9135
                        .teParseReuse++;
                return this.lastTeEntry9135;
            }
        }
        byte[] copy = new byte[teLength];
        for (int i = 0; i < teLength; i++) {
            copy[i] = byteBuffer.get(start + i);
        }
        SLTextureEntry entry = SLTextureEntry.INSTANCE
                .create(byteBuffer, teLength);
        this.lastTeBytes9135 = copy;
        this.lastTeEntry9135 = entry;
        return entry;
    }

    private final PrimDrawParams withMaterials(PrimDrawParams raw) {
        /* BUILD 9.135: the 1-arg entry is the material/
         * media poke path -- never short-circuited, a
         * poke means store state changed. */
        return withMaterials9135(raw, false, true, false);
    }

    private final PrimDrawParams withMaterials(PrimDrawParams raw, boolean terseDelivery) {
        return withMaterials(raw, terseDelivery, true);
    }

    /* BUILD 9.135 allocation: unchanged-delivery
     * short-circuit. An update delivery whose pooled
     * raw params are the identical instance as the
     * last pass, with the same Materials toggle,
     * delivery kind and media state, deterministically
     * reproduces the last effective params -- the
     * full pass (45-face arrays, legacy/PBR ID sets,
     * FaceMaterial records + UV matrices, media
     * signature scan) was pure allocation churn per
     * update. The side effects that are NOT pure
     * functions of the raw params still run: the
     * localID->UUID binding / pending-override
     * adoption (bindObject) and the failure-TTL
     * re-ask (requestMaterials on both stores, the
     * 9.106/9.110 contract). Material/media pokes
     * (updateDelivery false) always run the full
     * pass, so a landed material or media entry is
     * applied exactly as 9.134; a toggle flip or a
     * media-state change misses the key and runs
     * full. Gated by gl_gc_reduction; OFF is the
     * exact 9.134 pass every time. */
    private final PrimDrawParams withMaterials9135(
            PrimDrawParams raw, boolean terseDelivery,
            boolean teCarried, boolean updateDelivery) {
        boolean materialsOn =
                GlobalOptions.INSTANCE.getInstance()
                        .materialsEnabled;
        /* BUILD 9.136 allocation: the 9.135
         * short-circuit read 0 in every Sunshine Bay
         * scan while teParseReuse moved thousands, so
         * its identity+kind key never matched on
         * device. Two widenings, both gated (OFF is
         * the exact 9.135 key, which is a subset):
         *  1. raw.equals(lastRaw) instead of identity
         *     alone -- the intern pool can hand back
         *     an equal-but-distinct instance (weak
         *     pool eviction, terse-merged TE), and the
         *     full pass is a deterministic function of
         *     the raw value + toggle + media state, so
         *     an equal raw reproduces the last
         *     effective params. Material/media pokes
         *     still never short-circuit and still
         *     refresh lastEffective, so a landed
         *     material is never masked.
         *  2. delivery-kind (terse/teCarried) mismatch
         *     is ignored when there is no media state
         *     at all (entries null, signature 0):
         *     withMedia then only signature-scans and
         *     returns effective unchanged either way,
         *     with no teardown/fetch side effect to
         *     lose. With media state present the kind
         *     still keys exactly as 9.135 (the terse
         *     hold vs authoritative teardown split).
         * Miss reasons are counted so the next scan
         * says which key field still fails. */
        boolean gcOn9136 = com.lumiyaviewer.lumiya
                .render.Perf9131.gcEnabled();
        boolean rawSame9136 = raw != null
                && this.lastEffective9135 != null
                && (raw == this.lastRaw9135
                        || (gcOn9136 && this.lastRaw9135 != null
                                && raw.equals(
                                        this.lastRaw9135)));
        boolean kindSame9136 =
                terseDelivery == this.lastTerse9135
                        && teCarried
                                == this.lastTeCarried9135;
        boolean noMediaState9136 =
                this.mediaEntries == null
                        && this.mediaSignature == 0;
        if (updateDelivery
                && gcOn9136
                && rawSame9136
                && materialsOn == this.lastMaterialsOn9135
                && (kindSame9136 || noMediaState9136)
                && this.mediaEntries
                        == this.lastMediaEntries9135
                && this.mediaSignature
                        == this.lastMediaSignature9135) {
            if (raw != this.lastRaw9135) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .shortCircuitEquals9136++;
                this.lastRaw9135 = raw;
            }
            if (!kindSame9136) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .shortCircuitKindIgnored9136++;
                this.lastTerse9135 = terseDelivery;
                this.lastTeCarried9135 = teCarried;
            }
            this.rawDrawParams = raw;
            GLTFMaterialStore.INSTANCE.bindObject(
                    this.localID, getId());
            if (this.registeredMaterialIDs != null
                    && !this.registeredMaterialIDs
                            .isEmpty()) {
                materialsSweepRegistry.add(this);
                GLTFMaterialStore.INSTANCE
                        .requestMaterials(
                                this.registeredMaterialIDs);
            }
            if (this.registeredLegacyMaterialIDs != null
                    && !this.registeredLegacyMaterialIDs
                            .isEmpty()) {
                SLMaterialStore.INSTANCE.requestMaterials(
                        this.registeredLegacyMaterialIDs);
            }
            com.lumiyaviewer.lumiya.render.Perf9135
                    .withMaterialsShortCircuit++;
            return this.lastEffective9135;
        }
        if (updateDelivery && gcOn9136) {
            if (this.lastEffective9135 == null) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .missFirstDelivery++;
            } else if (!rawSame9136) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .missRawIdentity++;
            } else if (materialsOn
                    != this.lastMaterialsOn9135) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .missMaterialsToggle++;
            } else if (this.mediaEntries
                            != this.lastMediaEntries9135
                    || this.mediaSignature
                            != this.lastMediaSignature9135) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .missMediaState++;
            } else if (!kindSame9136) {
                com.lumiyaviewer.lumiya.render.Perf9136
                        .missDeliveryKind++;
            }
        }
        PrimDrawParams effective = withMaterialsFull9135(
                raw, terseDelivery, teCarried);
        if (com.lumiyaviewer.lumiya.render.Perf9131
                .gcEnabled()) {
            this.lastRaw9135 = raw;
            this.lastEffective9135 = effective;
            this.lastMaterialsOn9135 = materialsOn;
            this.lastTerse9135 = terseDelivery;
            this.lastTeCarried9135 = teCarried;
            this.lastMediaEntries9135 = this.mediaEntries;
            this.lastMediaSignature9135 =
                    this.mediaSignature;
        }
        return effective;
    }

    // BUILD 8.6-diag: terseDelivery marks a pass entry from
    // ApplyTerseObjectUpdate. A terse update is not an
    // authoritative texture-entry delivery (see withMedia):
    // the reference applies its TE block, when one is
    // present at all, as a per-face merge into the existing
    // TE, so a terse delivery can never by itself mean "the
    // media is gone". Every other entry -- the full and
    // compressed ObjectUpdate paths (both parse the complete
    // TE) and the material/media pokes (which re-present the
    // stored raw params) -- is authoritative and passes
    // false.
    private final PrimDrawParams withMaterials(PrimDrawParams raw, boolean terseDelivery,
            boolean teCarried) {
        return withMaterials9135(raw, terseDelivery,
                teCarried, true);
    }

    private final PrimDrawParams withMaterialsFull9135(
            PrimDrawParams raw, boolean terseDelivery,
            boolean teCarried) {
        boolean materialsOn =
                GlobalOptions.INSTANCE.getInstance().materialsEnabled;
        // BUILD 8.0-diag: media is a SEPARATE setting from
        // Materials (the media toggle, not gl_materials);
        // the media pass runs either way (below).
        PrimDrawParams effective = withGLTFMaterials(raw, materialsOn);
        SLTextureEntry textures = raw.getTextures();
        if (textures == null) {
            return materialsOn ? effective
                    : withMedia(effective, terseDelivery, teCarried);
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        PrimVolumeParams volumeParams = raw.getVolumeParams();
        HashMap<Integer, UUID> pbrIDs = volumeParams != null ? volumeParams.RenderMaterialIDs : null;
        HashSet<UUID> legacyIDs = new HashSet<>();
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            UUID mid = textures.GetFace(f).getMaterialID(defaultFace);
            if (mid != null && !Intrinsics.areEqual(mid, UUIDPool.ZeroUUID)) {
                legacyIDs.add(mid);
            }
        }
        /* BUILD 9.110 diff registration (legacy desk
         * L1): register only added IDs, unregister
         * removed IDs (incl. all when the set empties,
         * the 9.103 D7 case) -- the old unconditional
         * register never unregistered, so an object
         * stayed a listener for every ID it had ever
         * carried and paid an O(listeners-per-ID)
         * identity scan per pass. The 9.106 same-set
         * re-ask after failure TTL/eviction is preserved
         * by requestMaterials below (fetch only, no
         * listener scan). */
        Set<UUID> oldLegacyIDs =
                this.registeredLegacyMaterialIDs;
        if (oldLegacyIDs == null) {
            oldLegacyIDs = SetsKt.emptySet();
        }
        if (!legacyIDs.equals(oldLegacyIDs)) {
            HashSet<UUID> removedLegacyIDs =
                    new HashSet<>(oldLegacyIDs);
            removedLegacyIDs.removeAll(legacyIDs);
            HashSet<UUID> addedLegacyIDs =
                    new HashSet<>(legacyIDs);
            addedLegacyIDs.removeAll(oldLegacyIDs);
            if (!removedLegacyIDs.isEmpty()) {
                SLMaterialStore.INSTANCE.unregisterObject(
                        this, removedLegacyIDs);
            }
            if (!addedLegacyIDs.isEmpty()) {
                SLMaterialStore.INSTANCE.registerAddedObject(
                        this, addedLegacyIDs);
            }
            this.registeredLegacyMaterialIDs =
                    legacyIDs.isEmpty() ? SetsKt.emptySet()
                            : legacyIDs;
        }
        if (!legacyIDs.isEmpty()) {
            SLMaterialStore.INSTANCE.requestMaterials(
                    legacyIDs);
        }
        FaceMaterial[] faceMaterials = null;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            FaceMaterial fm = null;
            /* BUILD 9.103 (D2): single-face default
             * inheritance across submeshes (see
             * resolvePbrID); placeholder record while
             * unresolved (D1, via effectiveMaterial). */
            int pbrSource = resolvePbrSourceFace(pbrIDs,
                    textures.getFaceMask(), f);
            UUID pbrID = pbrSource < 0 ? null
                    : pbrIDs.get(Integer.valueOf(pbrSource));
            SLTextureEntryFace face = textures.GetFace(f);
            if (pbrID != null) {
                GLTFMaterial m = GLTFMaterialStore.INSTANCE.effectiveMaterial(getId(), pbrSource, pbrID);
                /* BUILD 9.103 (D1/D4): the unresolved
                 * placeholder shades only while Materials
                 * is ON. Toggle OFF keeps the 9.34 rule:
                 * resolved records retained for
                 * classification, unresolved faces get no
                 * record, and an object with nothing
                 * resolved returns raw object-for-object. */
                if (m != null && (materialsOn
                        || GLTFMaterialStore.INSTANCE
                                .isResolved(pbrID))) {
                    fm = FaceMaterial.fromPBR(m, pbrID,
                            GLTFMaterialStore.INSTANCE
                                    .isResolved(pbrID));
                }
            } else {
                UUID mid = face.getMaterialID(defaultFace);
                if (mid != null && !Intrinsics.areEqual(mid, UUIDPool.ZeroUUID)) {
                    SLMaterial legacy = SLMaterialStore.INSTANCE.material(mid);
                    if (legacy != null) {
                        fm = FaceMaterial.fromLegacy(legacy,
                                (face.getMaterial(defaultFace) >> 6) & 3);
                    }
                }
            }
            if (fm == null) {
                /* BUILD 9.106 shiny fallback, unconditional:
                 * Firestorm has no Materials toggle and
                 * shiny synthesis is unconditional there.
                 * Gating synthesis on materialsOn left
                 * shiny-only faces record-less after an
                 * OFF->ON toggle until redelivery (1,184
                 * faces in the 9.105-dev scan), and an
                 * unresolved/failed legacy ID got no shiny
                 * fallback at all. Shiny records are
                 * classification-neutral (AlphaMaskPolicy
                 * -1 / not disqualifying, 9.29 HUD fence
                 * untouched) and shading stays gated at
                 * draw by materialsEnabled, so OFF
                 * rendering is unchanged. */
                int shiny = (face.getMaterial(defaultFace) >> 6) & 3;
                fm = FaceMaterial.fromShiny(shiny);
            }
            if (fm != null) {
                if (faceMaterials == null) {
                    faceMaterials = new FaceMaterial[SLTextureEntry.MAX_FACES];
                }
                faceMaterials[f] = fm;
            }
        }
        if (faceMaterials == null) {
            return withMedia(effective, terseDelivery, teCarried);
        }
        return withMedia(effective.withFaceMaterials(faceMaterials), terseDelivery,
                teCarried);
    }

    // BUILD 8.0-diag (web-media-parity-study.md, Phase 0/1):
    // the media application pass, wrapping the material pass.
    // A face carries media when its TE media byte has the
    // reference's MF_HAS_MEDIA bit (0x1); such faces ask
    // SLMediaDataClient for the object's entries (the
    // reference fetches at volume setup when a TE with
    // hasMedia is set; Phoenix has no MediaURL version field
    // on its object properties, so the fetch is keyed to the
    // media-face signature instead -- a changed set of media
    // faces or media texture IDs re-fetches, an unchanged one
    // does not). Once entries have landed, each face with an
    // entry gets a FaceMedia record keyed by the face's
    // EFFECTIVE diffuse texture ID (the ID the drawable will
    // bind, so the texture-ID substitution at the bind seam
    // lines up even when a material rewrote the face), and
    // the binding is registered with MediaSurfaceManager.
    // BUILD 8.3-diag: the media-face signature of a texture
    // entry -- the hash of its (face, texture ID) media set,
    // 0 when the entry carries no media faces. Factored out
    // of withMedia so the anti-churn gate can judge a
    // delivery's raw texture entry with the same measure.
    private static int mediaSignatureOf(SLTextureEntry textures) {
        if (textures == null) {
            return 0;
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        int signature = 0;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLTextureEntryFace face = textures.GetFace(f);
            if (face == null) {
                continue;
            }
            if ((face.getMedia(defaultFace) & 1) != 0) {
                UUID texID = face.getTextureID(defaultFace);
                signature = 31 * signature + f;
                signature = 31 * signature + (texID != null ? texID.hashCode() : 0);
            }
        }
        return signature;
    }

    // BUILD 9.0-diag (churn round 3): the 32-bit mask of a
    // texture entry's media-flag-carrying faces -- the
    // signature's sibling, staged on the gate lines so the
    // next log can separate "the delivery's TE names no
    // media face" (carriedMask=0x0) from a signature/binding
    // fault (carriedMask non-zero while effSig=0).
    private static int mediaMaskOf(SLTextureEntry textures) {
        if (textures == null) {
            return 0;
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        int mask = 0;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLTextureEntryFace face = textures.GetFace(f);
            if (face == null) {
                continue;
            }
            if ((face.getMedia(defaultFace) & 1) != 0) {
                mask |= (1 << f);
            }
        }
        return mask;
    }

    private final PrimDrawParams withMedia(PrimDrawParams effective) {
        return withMedia(effective, false);
    }

    private final PrimDrawParams withMedia(PrimDrawParams effective, boolean terseDelivery) {
        return withMedia(effective, terseDelivery, true);
    }

    private final PrimDrawParams withMedia(PrimDrawParams effective, boolean terseDelivery,
            boolean teCarried) {
        // BUILD 8.9-diag (churn round 2, web-media-parity-
        // study.md): RULE 1 -- a delivery that carried NO
        // texture entry may not judge TE state. The
        // reference treats a zero-length TE block as "no TE
        // change" on both transports (llprimitive.cpp:
        // parseTEMessage's size==0 arm yields face_count=0;
        // unpackTEMessage returns early on size==0), so the
        // entries, the stored signature, the live surface
        // and the stored raw entry are left EXACTLY as they
        // are; the caller built this pass from the stored
        // entry plus the delivery's new volume params, and
        // it is simply re-presented. The pre-8.9 code parsed
        // the empty block into a synthetic media-less TE,
        // so every steady-state compressed delivery of the
        // rotating screen computed "no media" and tore the
        // surface down (log _43: 5 stops, 7 starts; the 8.6
        // terse-hold never engaged -- the tearing deliveries
        // were compressed, and its raw witness was the
        // delivery itself).
        if (!teCarried) {
            return effective;
        }
        SLTextureEntry textures = effective.getTextures();
        if (textures == null) {
            return effective;
        }
        SLTextureEntryFace defaultFace = textures.getDefaultTexture();
        int signature = 0;
        boolean anyMedia = false;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLTextureEntryFace face = textures.GetFace(f);
            if (face == null) {
                continue;
            }
            if ((face.getMedia(defaultFace) & 1) != 0) {
                anyMedia = true;
                UUID texID = face.getTextureID(defaultFace);
                signature = 31 * signature + f;
                signature = 31 * signature + (texID != null ? texID.hashCode() : 0);
            }
        }
        if (!anyMedia) {
            if (this.mediaEntries != null || this.mediaSignature != 0) {
                if (terseDelivery) {
                    // BUILD 8.6-diag (FAULT 1, convicted by
                    // the 8.4 staging in Nessa's log _40):
                    // "MEDIA gate obj=36b6cca8... teardown
                    // effSig=0 rawSig=0 storedSig=-223456796"
                    // -> "MEDIA stop ... reason=unregister",
                    // cycling start/stop on the rotating
                    // thundr screen. The tearing-down
                    // delivery was a TERSE update. A terse
                    // update's TE state is not authoritative
                    // for removal: the sim streams terse
                    // updates for movement, and the reference
                    // applies a terse TE block only when it
                    // is non-empty (llvovolume.cpp's
                    // OUT_TERSE_IMPROVED branch gates on
                    // texture_length) and then as a per-face
                    // merge into the existing TE
                    // (LLPrimitive::unpackTEMessage lands
                    // through per-face setTE* setters,
                    // llprimitive.cpp:1487+) -- it never
                    // replaces TE state wholesale, so a media
                    // flag cannot be removed by one. Phoenix's
                    // terse path instead re-runs this pass on
                    // a standalone parse of the blob, and that
                    // parse can compute no media faces (raw
                    // signature 0) while the object's media
                    // configuration is untouched. HOLD: the
                    // entries, the stored signature and the
                    // live surface are left exactly as they
                    // are. Only an authoritative delivery --
                    // full/compressed, or a poke against the
                    // stored raw params -- may tear down.
                    return effective;
                }
                // BUILD 8.3-diag (playback conviction SS4,
                // anti-churn gate): tear down ONLY on an
                // actual media-signature change. The change
                // is judged on the delivery's RAW texture
                // entry -- the object's media configuration --
                // not on the effective params this pass was
                // handed: the material application above
                // rebuilds faces (and can rebuild the default
                // face) into a fresh TE, and a redelivery
                // whose effective TE computes no media faces
                // while the raw TE's signature is unchanged
                // has not lost its media. Tearing down on that
                // reading unregistered the object, destroyed
                // the live surface, and the next delivery
                // restarted the page from scratch (the bare
                // stop in the 8.1 device log). Only when the
                // raw signature is empty too has the media
                // actually gone.
                PrimDrawParams raw = this.rawDrawParams;
                int rawSignature = raw != null
                        ? mediaSignatureOf(raw.getTextures()) : 0;
                if (rawSignature == 0) {
                    // BUILD 9.0-diag (churn round 3): the
                    // pre-9.0 code tore the surface down HERE,
                    // on this delivery's own reading -- but
                    // rawDrawParams at this point IS this
                    // delivery (withMaterials stored it above),
                    // so rawSig was the same carried TE read a
                    // second time, never an independent
                    // witness, and the stored TE state and the
                    // capability's own faces=1 answer were
                    // discarded unconsulted. A media-less
                    // reading is now a SUSPECT, not a verdict:
                    // hold everything and put the question to
                    // the only independent witness, the
                    // ObjectMedia capability, with ONE fresh
                    // fetch (issued directly, bypassing the
                    // entries==null fetch guard below).
                    // onObjectMediaData delivers the verdict:
                    // faces >= 1 -> hold-corroborated (state
                    // stands, latch closes at 2); faces = 0 ->
                    // teardown-confirmed (the deferred
                    // teardown runs there, and only there). A
                    // failed corroboration fetch never answers,
                    // so it holds -- never tears down. While
                    // the latch is set (1 or 2), further
                    // media-less readings hold silently.
                    if (this.mediaTeardownSuspect == 0) {
                        this.mediaTeardownSuspect = 1;
                        this.mediaFetchInFlight = true;
                        SLMediaDataClient.INSTANCE.fetchMedia(this, getId());
                    }
                }
            }
            return effective;
        }
        // BUILD 9.0-diag (churn round 3): a media-carrying
        // delivery re-arms the teardown-suspect latch.
        this.mediaTeardownSuspect = 0;
        if (signature != this.mediaSignature) {
            this.mediaSignature = signature;
            this.mediaEntries = null;
            this.mediaVersion = null;
            this.mediaFetchInFlight = false;
        }
        SLMediaEntry[] entries = this.mediaEntries;
        if (entries == null) {
            if (!this.mediaFetchInFlight) {
                this.mediaFetchInFlight = true;
                SLMediaDataClient.INSTANCE.fetchMedia(this, getId());
            }
            return effective;
        }
        FaceMedia[] faceMedia = null;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLMediaEntry entry = f < entries.length ? entries[f] : null;
            if (entry == null) {
                continue;
            }
            SLTextureEntryFace face = textures.GetFace(f);
            if (face == null || (face.getMedia(defaultFace) & 1) == 0) {
                continue;
            }
            UUID texID = face.getTextureID(defaultFace);
            if (texID == null) {
                continue;
            }
            if (faceMedia == null) {
                faceMedia = new FaceMedia[SLTextureEntry.MAX_FACES];
            }
            faceMedia[f] = new FaceMedia(entry, texID);
            MediaSurfaceManager.INSTANCE.registerFaceBinding(this, f, texID, entry);
        }
        if (faceMedia == null) {
            return effective;
        }
        return effective.withFaceMedia(faceMedia);
    }

    /* BUILD 9.133 (webpage sync): record the MediaURL
     * version string from an object update and, on change
     * against an object that already has media state,
     * refetch ObjectMedia (Firestorm checkMediaURL ->
     * requestMediaDataUpdate). First sighting does not
     * fetch here: withMedia's signature path owns the
     * initial fetch. Entries are NOT cleared -- the face
     * keeps its page until fresh entries land and the
     * manager navigates the live surface. */
    private void noteMediaUrl9133(String mediaUrl) {
        String next = mediaUrl == null ? "" : mediaUrl;
        boolean changed = MediaPolicy.mediaUrlVersionChanged9133(
                this.mediaUrl9133, next);
        boolean hadState = this.mediaSignature != 0
                || this.mediaEntries != null;
        boolean firstSighting = this.mediaUrl9133 == null;
        this.mediaUrl9133 = next;
        if (!changed || firstSighting || !hadState) {
            return;
        }
        if (this.mediaFetchInFlight) {
            this.mediaRefetchPending9133 = true;
            return;
        }
        this.mediaFetchInFlight = true;
        SLMediaDataClient.INSTANCE.fetchMedia(this, getId());
    }

    // BUILD 8.0-diag: the ObjectMedia response for this
    // object landed. Store the entries and re-run the
    // application pass, delivering on a media-record change
    // exactly as the material pokes deliver on theirs.
    @Override // com.lumiyaviewer.lumiya.slproto.prims.SLMediaDataClient.MediaDataListener
    public void onObjectMediaData(UUID objectID, SLMediaEntry[] entries, String mediaVersion) {
        if (!Intrinsics.areEqual(objectID, getId())) {
            return;
        }
        // BUILD 9.0-diag (churn round 3): a response that
        // lands while the teardown-suspect latch is awaiting
        // corroboration IS the verdict on the media-less
        // reading that raised it. faces >= 1: the delivery's
        // reading was wrong or stale -- state stands, the
        // latch closes (2) until a media-carrying delivery
        // re-arms it, and the normal pass below proceeds.
        // faces = 0: the removal is genuine -- run the
        // deferred teardown here and return (the empty
        // entries must NOT be stored: an empty array is
        // non-null and would re-arm the gate against a
        // zeroed signature). With the latch clear (or already
        // corroborated), behaviour is exactly 8.9's.
        if (this.mediaTeardownSuspect == 1) {
            int faces = 0;
            if (entries != null) {
                for (SLMediaEntry entry : entries) {
                    if (entry != null) {
                        faces++;
                    }
                }
            }
            if (faces >= 1) {
                this.mediaTeardownSuspect = 2;
            } else {
                this.mediaTeardownSuspect = 0;
                this.mediaEntries = null;
                this.mediaVersion = null;
                this.mediaSignature = 0;
                this.mediaFetchInFlight = false;
                MediaSurfaceManager.INSTANCE.unregisterObject(getId());
                return;
            }
        }
        this.mediaEntries = entries;
        this.mediaVersion = mediaVersion;
        this.mediaFetchInFlight = false;
        // BUILD 9.133: a MediaURL version change landed
        // while this fetch was in flight -- ask once more
        // so the newest page wins.
        if (this.mediaRefetchPending9133) {
            this.mediaRefetchPending9133 = false;
            this.mediaFetchInFlight = true;
            SLMediaDataClient.INSTANCE.fetchMedia(this, getId());
        }
        // BUILD 9.133: fresh entries naming no media face
        // (media removed / URL cleared) must not leave a
        // stale live surface bound -- Firestorm
        // syncMediaData removeMediaImpl per empty face.
        // Entries stay stored (non-null) so withMedia does
        // not refetch-loop; signature stays so a later
        // media-carrying delivery re-registers normally.
        boolean anyEntry9133 = false;
        if (entries != null) {
            for (SLMediaEntry entry9133 : entries) {
                if (entry9133 != null) {
                    anyEntry9133 = true;
                    break;
                }
            }
        }
        if (!anyEntry9133) {
            MediaSurfaceManager.INSTANCE.unregisterObject(getId());
        }
        PrimDrawParams raw = this.rawDrawParams;
        if (raw == null) {
            return;
        }
        PrimDrawParams effective = withMaterials(raw);
        synchronized (this) {
            boolean recordsChanged = deliveryRecordsChanged(this.primDrawParams, effective);
            if (recordsChanged || !Objects.equal(this.primDrawParams, effective)) {
                this.primDrawParams = canonicalPrimDrawParams(effective);
                DrawableObject drawableObject = getDrawableObject();
                if (drawableObject != null) {
                    if (recordsChanged) {
                        drawableObject.invalidatePrimCacheEntry(this.primDrawParams);
                    }
                    drawableObject.setPrimDrawParams(this.primDrawParams, "media");
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    /* BUILD 9.116: rewrite only gated faces' tint;
     * diffuse, UV, glow, material/media bytes carry
     * over resolved, exactly as gltfFace copies them.
     * No gated face (or tint already neutral) returns
     * raw object-for-object. */
    private final PrimDrawParams withEmpty128Fallback(
            PrimDrawParams raw, boolean absent128) {
        SLTextureEntry textures = raw.getTextures();
        if (textures == null) {
            return raw;
        }
        SLTextureEntryFace defaultFace =
                textures.getDefaultTexture();
        SLTextureEntryFace[] faces = null;
        for (int f = 0; f < SLTextureEntry.MAX_FACES; f++) {
            SLTextureEntryFace face = textures.GetFace(f);
            if (face == null) {
                continue;
            }
            int shiny = (face.getMaterial(defaultFace)
                    >> 6) & 3;
            UUID legacyID = face.getMaterialID(defaultFace);
            boolean hasLegacy = legacyID != null
                    && !Intrinsics.areEqual(legacyID,
                            UUIDPool.ZeroUUID);
            int stored = face.getRGBA(defaultFace);
            boolean gated = absent128
                    ? absent128FallbackFace(shiny,
                            hasLegacy, true,
                            face.getGlow(defaultFace),
                            stored)
                    : empty128FallbackFace(true, shiny,
                            hasLegacy, true);
            if (!gated) {
                continue;
            }
            int neutral = empty128FallbackTintRGBA(stored);
            if (neutral == stored) {
                continue;
            }
            if (faces == null) {
                faces = new SLTextureEntryFace[
                        SLTextureEntry.MAX_FACES];
                for (int i = 0;
                        i < SLTextureEntry.MAX_FACES; i++) {
                    faces[i] = textures.GetFace(i);
                }
            }
            MutableSLTextureEntryFace mutable =
                    new MutableSLTextureEntryFace(-1);
            mutable.setTextureID(
                    face.getTextureID(defaultFace));
            mutable.setRGBA(neutral);
            mutable.setRepeatU(face.getRepeatU(defaultFace));
            mutable.setRepeatV(face.getRepeatV(defaultFace));
            mutable.setOffsetU(face.getOffsetU(defaultFace));
            mutable.setOffsetV(face.getOffsetV(defaultFace));
            mutable.setRotation(
                    face.getRotation(defaultFace));
            mutable.setGlow(face.getGlow(defaultFace));
            mutable.setMaterial(face.getMaterial(defaultFace));
            mutable.setMedia(face.getMedia(defaultFace));
            faces[f] = SLTextureEntryFace.INSTANCE
                    .create(mutable);
        }
        if (faces == null) {
            return raw;
        }
        SLTextureEntry effective = SLTextureEntry.INSTANCE
                .create(defaultFace, faces);
        return Intrinsics.areEqual(effective, textures)
                ? raw
                : new PrimDrawParams(raw.getVolumeParams(),
                        effective, raw.getBakes());
    }

    private final SLTextureEntryFace gltfFace(SLTextureEntryFace source, SLTextureEntryFace defaultFace, GLTFMaterial material) {
        MutableSLTextureEntryFace mutable = new MutableSLTextureEntryFace(-1);
        if (material.getHasBaseColorTexture()) {
            UUID baseColorTexture = material.getBaseColorTexture();
            if (baseColorTexture == null) {
                baseColorTexture = UUIDPool.ZeroUUID;
            }
            mutable.setTextureID(baseColorTexture);
        } else {
            mutable.setTextureID(source.getTextureID(defaultFace));
        }
        /* BUILD 9.110: baseColorFactor REPLACES the TE
         * colour, it does not multiply it. Firestorm
         * llface.cpp: colour = tep->getColor(), then
         * "if (tep->getGLTFRenderMaterial()) color =
         * mBaseColor" -- TE tint/alpha are ignored under
         * PBR, and creators author TE alpha 0 to hide
         * the legacy diffuse. Phoenix multiplied TE x
         * factor, so every such face got effective tint
         * alpha 0, classified mask 0 (9.105), never drew,
         * and its base-colour texture was never
         * re-requested after unload -- the Yoshidino
         * green tail (19:18 scan: 23 worn MASK faces
         * cutoff 1.0 tintAlpha 0 holder unloaded/
         * suppressed; only the 3 TE-alpha-255 OPAQUE
         * faces loaded). Correction 30 (build 31) kept:
         * glTF OPAQUE ignores factor alpha, forced 1.0;
         * BLEND/MASK keep the factor alpha. */
        mutable.setRGBA(pbrEffectiveTintRGBA(
                material.getBaseColorFactor(),
                material.getAlphaMode()));
        GLTFMaterial.TextureTransform transform = material.getBaseColorTransform();
        if (transform != null) {
            mutable.setRepeatU(transform.getScaleU());
            mutable.setRepeatV(transform.getScaleV());
            mutable.setOffsetU(transform.getOffsetU());
            mutable.setOffsetV((1.0f - transform.getOffsetV()) - transform.getScaleV());
            mutable.setRotation(-transform.getRotation());
        } else {
            mutable.setRepeatU(source.getRepeatU(defaultFace));
            mutable.setRepeatV(source.getRepeatV(defaultFace));
            mutable.setOffsetU(source.getOffsetU(defaultFace));
            mutable.setOffsetV(source.getOffsetV(defaultFace));
            mutable.setRotation(source.getRotation(defaultFace));
        }
        mutable.setGlow(source.getGlow(defaultFace));
        mutable.setMaterial(source.getMaterial(defaultFace));
        mutable.setMedia(source.getMedia(defaultFace));
        // BUILD 7.1: carry the face's legacy material ID
        // into the effective face, so the effective TE stays
        // truthful about the face's material assignment.
        UUID legacyMaterialID = source.getMaterialID(defaultFace);
        if (legacyMaterialID != null) {
            mutable.setMaterialID(legacyMaterialID);
        }
        SLTextureEntryFace sLTextureEntryFaceCreate = SLTextureEntryFace.INSTANCE.create(mutable);
        Intrinsics.checkNotNull(sLTextureEntryFaceCreate);
        return sLTextureEntryFaceCreate;
    }

    private static final int tintRGBA$channel(int i, float f) {
        float actual = (255 - i) / 255.0f;
        float out = RangesKt.coerceIn(actual * f, 0.0f, 1.0f);
        return 255 - ((int) ((255.0f * out) + 0.5f));
    }

    /* BUILD 9.110 seam: stored-RGBA (inverted bytes)
     * for a PBR face = baseColorFactor alone, OPAQUE
     * alpha forced 1.0 (Correction 30). tintRGBA(0, f)
     * is f exactly: stored byte 0 is actual 1.0, the
     * multiplicative identity -- passing the TE stored
     * colour here was the multiply defect. The factor
     * array is never mutated. */
    public static int pbrEffectiveTintRGBA(float[] factor,
            int alphaMode) {
        float[] f = factor;
        if (alphaMode == GLTFMaterial.ALPHA_MODE_OPAQUE
                && f[3] != 1.0f) {
            f = f.clone();
            f[3] = 1.0f;
        }
        return tintRGBA(0, f);
    }

    private static final int tintRGBA(int stored, float[] factor) {
        int r = tintRGBA$channel(stored & 255, factor[0]);
        int g = tintRGBA$channel((stored >> 8) & 255, factor[1]);
        int b = tintRGBA$channel((stored >> 16) & 255, factor[2]);
        int a = tintRGBA$channel((stored >> 24) & 255, factor[3]);
        return (g << 8) | r | (b << 16) | (a << 24);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.prims.GLTFMaterialStore.MaterialListener
    public void onGLTFMaterialChanged() {
        PrimDrawParams raw = this.rawDrawParams;
        if (raw == null) {
            return;
        }
        PrimDrawParams effective = withMaterials(raw);
        synchronized (this) {
            // BUILD 7.6 (F1): deliver on a material-record change
            // even when equals() sees none, and keep the
            // material-carrying instance canonical (the bare
            // pool get used here WAS the interning trap).
            // BUILD 8.0-diag: media records gate delivery the
            // same way (deliveryRecordsChanged).
            boolean materialChanged = deliveryRecordsChanged(this.primDrawParams, effective);
            if (materialChanged || !Objects.equal(this.primDrawParams, effective)) {
                this.primDrawParams = canonicalPrimDrawParams(effective);
                DrawableObject drawableObject = getDrawableObject();
                if (drawableObject != null) {
                    if (materialChanged) {
                        drawableObject.invalidatePrimCacheEntry(this.primDrawParams);
                    }
                    drawableObject.setPrimDrawParams(this.primDrawParams, "poke");
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    // BUILD 7.1: the legacy twin of onGLTFMaterialChanged --
    // a RenderMaterials fetch landed; re-run the unified
    // application pass against the stored raw params.
    @Override // com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore.MaterialListener
    public void onLegacyMaterialChanged() {
        PrimDrawParams raw = this.rawDrawParams;
        if (raw == null) {
            return;
        }
        PrimDrawParams effective = withMaterials(raw);
        synchronized (this) {
            // BUILD 7.6 (F1): as in onGLTFMaterialChanged above --
            // a legacy material changes ONLY faceMaterials, so
            // the old equals-only gate made this poke a permanent
            // no-op; it now delivers, invalidates the stale
            // cached drawable, and keeps the record-carrying
            // instance canonical.
            // BUILD 8.0-diag: media records gate delivery the
            // same way (deliveryRecordsChanged).
            boolean materialChanged = deliveryRecordsChanged(this.primDrawParams, effective);
            if (materialChanged || !Objects.equal(this.primDrawParams, effective)) {
                this.primDrawParams = canonicalPrimDrawParams(effective);
                DrawableObject drawableObject = getDrawableObject();
                if (drawableObject != null) {
                    if (materialChanged) {
                        drawableObject.invalidatePrimCacheEntry(this.primDrawParams);
                    }
                    drawableObject.setPrimDrawParams(this.primDrawParams, "poke");
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final SLObjectInfo getRootPrim() {
        SLObjectInfo parent = this.treeNode.getParent();
        return (parent == null || parent.isAvatar()) ? this : parent.getRootPrim();
    }

    // BUILD 45: record the ANIMATED flag from the volume params a
    // parse of THIS object's own update data just produced. Called
    // by both ApplyObjectUpdate paths at the exact point where the
    // parse is complete, before the params are pooled. This is the
    // ONLY writer of animatedObjectFlag: terse updates carry no
    // volume params, and the GLTF material poke derives its params
    // from the existing ones, so neither can move the classification
    // -- it tracks the object's parsed data and nothing else.
    // BUILD 46: the record is gated on the parse actually carrying
    // the extended-mesh block (PrimVolumeParams.
    // ExtendedMeshFlagsPresent). Firestorm's flag is persistent
    // volume state that changes only on a parameter transition
    // (onSetExtendedMeshFlags, was_enabled): a full or compressed
    // update whose extra params do not mention the block says
    // nothing about the flag, and build 45's unconditional record
    // read its absence as "flags 0" and cleared a recorded true
    // (build45-animesh-regression-audit.md SS2.3.1). A genuine block
    // carrying 0 still records false -- the transition is real.
    private void recordAnimatedObjectFlag(PrimVolumeParams parsedVolumeParams) {
        if (parsedVolumeParams == null || !parsedVolumeParams.ExtendedMeshFlagsPresent) {
            return;
        }
        boolean newFlag = (parsedVolumeParams.ExtendedMeshFlags & PrimVolumeParams.EXTENDED_MESH_ANIMATED_FLAG) != 0;
        if (newFlag == this.animatedObjectFlag) {
            return;
        }
        this.animatedObjectFlag = newFlag;
        onAnimatedObjectFlagFlipped();
    }

    // BUILD 46: a recorded-flag flip on a WORN object must re-run
    // the host avatar's attachment fold. DrawableAvatar.
    // doShapeParamsUpdate reads isAnimatedObject() to exclude (or
    // re-admit) an animesh linkset's joint translations from the
    // wearer skeleton, but it is gated on shapeParams equality plus
    // riggedMeshesVersion, and nothing bumped that version when a
    // worn object's flag changed -- a late false->true flip left
    // the animesh folded into the wearer until the next unrelated
    // shape/mesh change, and true->false left it excluded
    // (build45-animesh-regression-audit.md SS2.3.2). Route the flip
    // to the wearer, resolved exactly as the private
    // updateAttachments() above resolves it; the host bumps its
    // fold epoch and re-runs its attachments update. Not worn (no
    // wearer up the tree): nothing to re-fold -- the attach itself
    // re-runs updateAttachments when the object lands.
    private void onAnimatedObjectFlagFlipped() {
        SLObjectInfo wearer = getAttachedTo();
        if (wearer == null || !wearer.isAvatar()) {
            return;
        }
        DrawableAvatar host = SpatialIndex.INSTANCE.getInstance().getDrawableAvatar(wearer);
        if (host != null) {
            host.onWornAnimatedFlagChanged();
        }
    }

    // ANIMESH (unified4): Firestorm LLVOVolume::isAnimatedObject() --
    // this volume's extended-mesh flags carry the ANIMATED bit. The
    // flag lives on the ROOT volume for linkset purposes (creation of
    // the control avatar keys on the root; children belong to the signal set
    // via the root flag (BUILD 9.98, ControlAvatar.managesPrim)).
    // BUILD 45: reads the flag RECORDED AT PARSE TIME from this
    // object's own update data (animatedObjectFlag), not the current
    // draw params. The pre-45 read consulted primDrawParams -- a
    // pooled value replaced wholesale by every full update,
    // compressed update and GLTF poke -- so two classifications of
    // the same unchanged linkset could disagree purely on which
    // params object happened to be installed (club capture,
    // 2026-12-05: cav=1 at both landings of a wearer-rigged pelvis
    // linkset, split 23/24 at the detach rebuild, in a scene with
    // no animesh at all). A genuine flag change still takes effect:
    // it arrives as a re-parse of the object's own update data,
    // which re-records the field, like Firestorm's
    // onSetExtendedMeshFlags path.
    public final boolean isAnimatedObject() {
        return this.animatedObjectFlag;
    }

    // BUILD 53 (structural rebuild, change 1 -- live root-level
    // classification): Firestorm's LLVOVolume::isAnimatedObject()
    // walks to the root volume and answers from the ROOT's
    // extended-mesh flags every time it is asked: the
    // classification is a property of the LINKSET, read live, so
    // it cannot go stale and cannot disagree with itself inside
    // one linkset. This is that read. The answer derives from the
    // root object's OWN recorded flag field (the root's own parsed
    // volume state, builds 45/46) -- never from any prim's pooled
    // primDrawParams, whose wholesale replacement was the original
    // freeze mechanism, and never from the asked prim's own flag:
    // a child's own bit is data (the animation-signal set consults
    // it via ControlAvatar.getAnimatedVolumes), not a verdict. A
    // root flag flip re-classifies the whole linkset at the next
    // ask, for every prim at once. Routing (DrawableAttachments),
    // registry resolution (ControlAvatars) and the wearer-fold
    // exclusion (DrawableAvatar) all consume THIS answer, so at
    // every instant a linkset is wholly control-avatar-owned or
    // wholly wearer-folded, never split.
    public final boolean isAnimatedLinkset() {
        return getRootPrim().isAnimatedObject();
    }

    // ANIMESH (unified4): store the signaled animation list from an
    // ObjectAnimation message addressed to this object. Firestorm
    // replaces the object's LLObjectSignaledAnimationMap entry with
    // the message's contents; the control avatar for the linkset root
    // later unions these maps across the animated volumes.
    public final void ApplyObjectAnimation(ObjectAnimation objectAnimation) {
        Intrinsics.checkNotNullParameter(objectAnimation, "objectAnimation");
        HashMap<UUID, Integer> signaled = new HashMap<>();
        for (ObjectAnimation.AnimationList entry : objectAnimation.AnimationList_Fields) {
            if (entry.AnimID != null) {
                signaled.put(entry.AnimID, Integer.valueOf(entry.AnimSequenceID));
            }
        }
        this.signaledObjectAnimations = signaled;
        this.objectAnimationVersion++;
    }

    public final Map<UUID, Integer> getSignaledObjectAnimations() {
        return this.signaledObjectAnimations;
    }

    public final int getObjectAnimationVersion() {
        return this.objectAnimationVersion;
    }

    public final LLQuaternion getRotation() {
        return this.rotation;
    }

    public final String getTouchName() {
        return this.touchName;
    }

    public final boolean hasTouchableChildren() {
        try {
            Iterator<SLObjectInfo> it = this.treeNode.iterator();
            while (it.hasNext()) {
                if (it.next().isTouchable()) {
                    return true;
                }
            }
            return false;
        } catch (NoSuchElementException e) {
            e.printStackTrace();
            return false;
        }
    }

    public final boolean isAvatarSittingOn() {
        try {
            for (SLObjectInfo objectInfo : this.treeNode) {
                if ((objectInfo instanceof SLObjectAvatarInfo) && ((SLObjectAvatarInfo) objectInfo).getIsMyAvatarField()) {
                    return true;
                }
            }
            return false;
        } catch (NoSuchElementException e) {
            e.printStackTrace();
            return false;
        }
    }

    public final boolean isMyAttachment() {
        SLObjectInfo parentObject = getParentObject();
        if (parentObject instanceof SLObjectAvatarInfo) {
            return ((SLObjectAvatarInfo) parentObject).getIsMyAvatarField();
        }
        return false;
    }

    public final boolean isPayable() {
        return (this.UpdateFlags & 512) != 0;
    }

    public final boolean isTouchable() {
        return (this.UpdateFlags & 128) != 0;
    }

    protected void onTexturesUpdate(SLTextureEntry textureEntry) {
    }

    public final void removeChild(SLObjectInfo objectInfo) {
        SLObjectInfo attachedTo;
        Intrinsics.checkNotNullParameter(objectInfo, "objectInfo");
        if (objectInfo.isAttachment && (attachedTo = objectInfo.getAttachedTo()) != null) {
            attachedTo.updateAttachments();
        }
        this.treeNode.removeChild(objectInfo.treeNode);
        // BUILD 37: see addChild -- the registry hook is a no-op;
        // control avatars persist across detach as across attach.
        ControlAvatars.reevaluateRoot(objectInfo);
    }

    public final void removeFromSpatialIndex() {
        DrawListObjectEntry existingDrawListEntry = getExistingDrawListEntry();
        if (existingDrawListEntry != null) {
            existingDrawListEntry.requestEntryRemoval();
        }
        if (isAvatar()) {
            return;
        }
        Iterator<SLObjectInfo> it = this.treeNode.iterator();
        while (it.hasNext()) {
            it.next().removeFromSpatialIndex();
        }
    }

    public final void setIsAttachmentAll(boolean isAttachment) {
        this.isAttachment = isAttachment;
        try {
            for (SLObjectInfo objectInfo : this.treeNode) {
                if (!objectInfo.isAvatar()) {
                    objectInfo.setIsAttachmentAll(isAttachment);
                }
            }
        } catch (NoSuchElementException e) {
            e.printStackTrace();
        }
    }

    public final void setPayInfo(PayInfo payInfo) {
        Intrinsics.checkNotNullParameter(payInfo, "payInfo");
        this.payInfo = payInfo;
    }

    public final void updateSpatialIndex(boolean z) {
        updateSpatialIndex(SpatialIndex.INSTANCE.getInstance().getObjectIndex(), z);
    }

    public final void updateWorldMatrix(boolean z) {
        SLObjectInfo parentObject = getParentObject();
        // BUILD 9.97: orphan (parentID set, tree parent not yet
        // arrived) must not draw. Its position is a local offset;
        // composing against identity rendered the whole linkset
        // displaced at local-as-region coordinates. Firestorm
        // flags orphans invisible until the parent lands
        // (llviewerobjectlist.cpp). Null matrix is the existing
        // draw-skip signal; adoption re-indexes and recomputes.
        // Avatars exempt: sitting/attachment parentage is handled
        // by the avatar path, not this matrix.
        if (parentObject == null && this.parentID != 0 && !isAvatar()) {
            this.worldMatrix = null;
            forEachChild9133(0, true);
            return;
        }
        float[] matrix = (parentObject == null || parentObject.isAvatar()) ? IdentityMatrix.INSTANCE.getMatrix() : parentObject.worldMatrix;
        if (matrix == null) {
            // BUILD 9.97: parent has no valid matrix (orphan
            // ancestor): hide subtree instead of retaining a
            // stale matrix from before the orphaning.
            this.worldMatrix = null;
            forEachChild9133(0, true);
            return;
        }
        if (matrix != null) {
            this.objRadius = this.objectCoords.getMaxComponent(1) / 2.0f;
            final boolean gc9133 = com.lumiyaviewer
                    .lumiya.render.Perf9131.gcEnabled();
            float[] calculateWorldMatrix = calculateWorldMatrix(matrix, gc9133);
            float[] currentWorldMatrix = this.worldMatrix;
            if (calculateWorldMatrix != null) {
                if (currentWorldMatrix == null || !Arrays.equals(calculateWorldMatrix, currentWorldMatrix)) {
                    /* BUILD 9.133: ON, calculateWorldMatrix
                     * is per-thread scratch -- retain a
                     * copy (the one allocation a changed
                     * matrix needs; reference-swap
                     * publication exactly as 9.132, no
                     * in-place tearing). OFF it is the
                     * fresh array, retained as before. */
                    if (gc9133) {
                        float[] retained =
                                new float[16];
                        System.arraycopy(
                                calculateWorldMatrix, 0,
                                retained, 0, 16);
                        this.worldMatrix = retained;
                        com.lumiyaviewer.lumiya.render
                                .Perf9133
                                .worldMatrixChanged++;
                    } else {
                        this.worldMatrix = calculateWorldMatrix;
                    }
                    this.objectCoords.set(3, calculateWorldMatrix[12], calculateWorldMatrix[13], calculateWorldMatrix[14]);
                    if (z) {
                        forEachChild9133(0, true);
                    }
                } else if (gc9133) {
                    com.lumiyaviewer.lumiya.render.Perf9133
                            .worldMatrixUnchanged++;
                }
            }
        }
    }
}
