package com.lumiyaviewer.lumiya.render.glres;

import android.opengl.GLES30;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.RenderContext;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GLQuery.kt */
/* JADX INFO: loaded from: classes17.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 \u00142\u00020\u0001:\u0003\u0014\u0015\u0016B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u0003H\u0014J\u000e\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fJ\u0006\u0010\u0010\u001a\u00020\rJ\u0006\u0010\u0011\u001a\u00020\u0006J\u0006\u0010\u0012\u001a\u00020\bJ\u0006\u0010\u0013\u001a\u00020\u0006R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLQuery;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;)V", "isQueryRunningState", "", "queryResultState", "Lcom/lumiyaviewer/lumiya/render/glres/GLQuery$OcclusionQueryResult;", "Allocate", "", "manager", "BeginOcclusionQuery", "", "renderContext", "Lcom/lumiyaviewer/lumiya/render/RenderContext;", "EndOcclusionQuery", "checkResult", "getOcclusionQueryResult", "isQueryRunning", "Companion", "GLQueryReference", "OcclusionQueryResult", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GLQuery extends GLResource {
    private static final int GL_ANY_SAMPLES_PASSED = 35887;
    private boolean isQueryRunningState;
    private OcclusionQueryResult queryResultState;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final ThreadLocal<int[]> idQuery = new ThreadLocal<int[]>() { // from class: com.lumiyaviewer.lumiya.render.glres.GLQuery$Companion$idQuery$1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // java.lang.ThreadLocal
        public int[] initialValue() {
            return new int[1];
        }
    };

    /* JADX INFO: compiled from: GLQuery.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLQuery$OcclusionQueryResult;", "", "(Ljava/lang/String;I)V", "NotReady", "Visible", "Invisible", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum OcclusionQueryResult {
        NotReady,
        Visible,
        Invisible;

        private static final /* synthetic */ OcclusionQueryResult[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        public static EnumEntries<OcclusionQueryResult> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GLQuery(GLResourceManager glResourceManager) {
        super(glResourceManager);
        Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
        this.queryResultState = OcclusionQueryResult.NotReady;
        new GLQueryReference(this, this.handle, glResourceManager);
    }

    /* JADX INFO: compiled from: GLQuery.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010\t\u001a\u00020\nH\u0016¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLQuery$GLQueryReference;", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager$GLResourceReference;", "glResource", "Lcom/lumiyaviewer/lumiya/render/glres/GLResource;", "handle", "", "glResourceManager", "Lcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;", "(Lcom/lumiyaviewer/lumiya/render/glres/GLResource;ILcom/lumiyaviewer/lumiya/render/glres/GLResourceManager;)V", "GLFree", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GLQueryReference extends GLResourceManager.GLResourceReference {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GLQueryReference(GLResource glResource, int handle, GLResourceManager glResourceManager) {
            super(glResource, handle, glResourceManager);
            Intrinsics.checkNotNullParameter(glResource, "glResource");
            Intrinsics.checkNotNullParameter(glResourceManager, "glResourceManager");
        }

        @Override // com.lumiyaviewer.lumiya.render.glres.GLResourceManager.GLGenericResourceReference
        public void GLFree() {
            int[] ints = GLQuery.INSTANCE.queryScratch();
            ints[0] = this.handle;
            Debug.Printf("GLBuffer: deleted buffer %d", Integer.valueOf(ints[0]));
            GLES30.glDeleteQueries(1, ints, 0);
        }
    }

    @Override // com.lumiyaviewer.lumiya.render.glres.GLResource
    protected int Allocate(GLResourceManager manager) {
        Intrinsics.checkNotNullParameter(manager, "manager");
        int[] ints = INSTANCE.queryScratch();
        GLES30.glGenQueries(1, ints, 0);
        return ints[0];
    }

    public final void BeginOcclusionQuery(RenderContext renderContext) {
        Intrinsics.checkNotNullParameter(renderContext, "renderContext");
        GLES30.glBeginQuery(GL_ANY_SAMPLES_PASSED, this.handle);
        this.isQueryRunningState = true;
        this.queryResultState = OcclusionQueryResult.NotReady;
        renderContext.enqueueOcclusionQuery(this);
    }

    public final void EndOcclusionQuery() {
        GLES30.glEndQuery(GL_ANY_SAMPLES_PASSED);
    }

    public final boolean checkResult() {
        if (!this.isQueryRunningState) {
            this.queryResultState = OcclusionQueryResult.NotReady;
            return true;
        }
        int[] ints = INSTANCE.queryScratch();
        GLES30.glGetQueryObjectuiv(this.handle, 34919, ints, 0);
        if (ints[0] == 0) {
            return false;
        }
        this.isQueryRunningState = false;
        GLES30.glGetQueryObjectuiv(this.handle, 34918, ints, 0);
        this.queryResultState = ints[0] != 0 ? OcclusionQueryResult.Visible : OcclusionQueryResult.Invisible;
        return true;
    }

    /* JADX INFO: renamed from: getOcclusionQueryResult, reason: from getter */
    public final OcclusionQueryResult getQueryResultState() {
        return this.queryResultState;
    }

    /* JADX INFO: renamed from: isQueryRunning, reason: from getter */
    public final boolean getIsQueryRunningState() {
        return this.isQueryRunningState;
    }

    /* JADX INFO: compiled from: GLQuery.kt */
    @Metadata(d1 = {"\u0000\u001f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0015\n\u0000*\u0001\u0006\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\tH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0007¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/glres/GLQuery$Companion;", "", "()V", "GL_ANY_SAMPLES_PASSED", "", "idQuery", "com/lumiyaviewer/lumiya/render/glres/GLQuery$Companion$idQuery$1", "Lcom/lumiyaviewer/lumiya/render/glres/GLQuery$Companion$idQuery$1;", "queryScratch", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final int[] queryScratch() {
            int[] iArr = GLQuery.idQuery.get();
            if (iArr != null) {
                return iArr;
            }
            throw new IllegalArgumentException("Required value was null.".toString());
        }
    }
}
