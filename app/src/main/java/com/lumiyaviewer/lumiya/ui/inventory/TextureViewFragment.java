package com.lumiyaviewer.lumiya.ui.inventory;

import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import com.github.chrisbanes.photoview.PhotoViewAttacher;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.StateAwareFragment;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TextureViewFragment.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00162\u00020\u0001:\u0002\u0016\u0017B\u0005¢\u0006\u0002\u0010\u0002J&\u0010\u000b\u001a\u0004\u0018\u00010\f2\u0006\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\b\u0010\u0013\u001a\u00020\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0014H\u0016R\u0014\u0010\u0003\u001a\b\u0018\u00010\u0004R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/TextureViewFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/StateAwareFragment;", "()V", "loadAssetImageTask", "Lcom/lumiyaviewer/lumiya/ui/inventory/TextureViewFragment$LoadAssetImageTask;", "loadingLayout", "Lcom/lumiyaviewer/lumiya/ui/common/LoadingLayout;", "photoViewAttacher", "Lcom/github/chrisbanes/photoview/PhotoViewAttacher;", "textureImageView", "Landroid/widget/ImageView;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onStart", "", "onStop", "Companion", "LoadAssetImageTask", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TextureViewFragment extends StateAwareFragment {
    private static final String ASSET_UUID_KEY = "assetUUID";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private LoadAssetImageTask loadAssetImageTask;
    private LoadingLayout loadingLayout;
    private PhotoViewAttacher photoViewAttacher;
    private ImageView textureImageView;

    @JvmStatic
    public static final Bundle makeArguments(UUID uuid, UUID uuid2) {
        return INSTANCE.makeArguments(uuid, uuid2);
    }

    /* JADX INFO: compiled from: TextureViewFragment.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0005\b\u0082\u0004\u0018\u00002\u0016\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0006\u0012\u0004\u0018\u00010\u00040\u00012\u00020\u0005B\u0005¢\u0006\u0002\u0010\u0006J\u001a\u0010\u000b\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J#\u0010\u0011\u001a\u0004\u0018\u00010\u00042\u0012\u0010\u0012\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00020\u0013\"\u00020\u0002H\u0014¢\u0006\u0002\u0010\u0014J\u0012\u0010\u0015\u001a\u00020\f2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0004H\u0014J\b\u0010\u0017\u001a\u00020\fH\u0014R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/TextureViewFragment$LoadAssetImageTask;", "Landroid/os/AsyncTask;", "Ljava/util/UUID;", "Ljava/lang/Void;", "Landroid/graphics/Bitmap;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", "(Lcom/lumiyaviewer/lumiya/ui/inventory/TextureViewFragment;)V", "texture", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "textureReady", "Ljava/lang/Object;", "OnResourceReady", "", "obj", "", "z", "", "doInBackground", "uuidArr", "", "([Ljava/util/UUID;)Landroid/graphics/Bitmap;", "onPostExecute", "bitmap", "onPreExecute", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class LoadAssetImageTask extends AsyncTask<UUID, Void, Bitmap> implements ResourceConsumer {
        private volatile OpenJPEG texture;
        private final Object textureReady = new Object();

        public LoadAssetImageTask() {
        }

        @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
        public void OnResourceReady(Object obj, boolean z) {
            if (obj instanceof OpenJPEG) {
                this.texture = (OpenJPEG) obj;
            }
            synchronized (this.textureReady) {
                Object obj2 = this.textureReady;
                Intrinsics.checkNotNull(obj2, "null cannot be cast to non-null type java.lang.Object");
                obj2.notify();
                Unit unit = Unit.INSTANCE;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(UUID... uuidArr) {
            Intrinsics.checkNotNullParameter(uuidArr, "uuidArr");
            Debug.Printf("loading asset ID %s", uuidArr[0].toString());
            TextureCache.INSTANCE.getInstance().RequestResource(DrawableTextureParams.INSTANCE.create(uuidArr[0], TextureClass.Asset), this);
            synchronized (this.textureReady) {
                if (this.texture == null) {
                    Debug.Printf("asset ID %s is not available, waiting", uuidArr[0].toString());
                    try {
                        Object obj = this.textureReady;
                        Intrinsics.checkNotNull(obj, "null cannot be cast to non-null type java.lang.Object");
                        obj.wait();
                        Debug.Printf("done waiting for asset ID %s", uuidArr[0].toString());
                    } catch (InterruptedException e) {
                        Debug.Printf("interrupted while waiting for asset ID %s", uuidArr[0].toString());
                        return null;
                    }
                } else {
                    Debug.Printf("asset ID %s is already available", uuidArr[0].toString());
                }
                Unit unit = Unit.INSTANCE;
            }
            OpenJPEG texture = this.texture;
            if (texture != null) {
                return texture.getAsBitmap();
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            if (TextureViewFragment.this.getFragmentStarted() && TextureViewFragment.this.textureImageView != null && TextureViewFragment.this.loadingLayout != null) {
                if (bitmap != null) {
                    LoadingLayout loadingLayout = TextureViewFragment.this.loadingLayout;
                    Intrinsics.checkNotNull(loadingLayout);
                    loadingLayout.showContent(null);
                    ImageView imageView = TextureViewFragment.this.textureImageView;
                    Intrinsics.checkNotNull(imageView);
                    imageView.setImageBitmap(bitmap);
                    PhotoViewAttacher photoViewAttacher = TextureViewFragment.this.photoViewAttacher;
                    if (photoViewAttacher != null) {
                        photoViewAttacher.update();
                    }
                } else {
                    LoadingLayout loadingLayout2 = TextureViewFragment.this.loadingLayout;
                    Intrinsics.checkNotNull(loadingLayout2);
                    String string = TextureViewFragment.this.getString(R.string.failed_to_download_texture);
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    loadingLayout2.showMessage(string);
                    ImageView imageView2 = TextureViewFragment.this.textureImageView;
                    Intrinsics.checkNotNull(imageView2);
                    imageView2.setImageBitmap(null);
                    PhotoViewAttacher photoViewAttacher2 = TextureViewFragment.this.photoViewAttacher;
                    if (photoViewAttacher2 != null) {
                        photoViewAttacher2.update();
                    }
                }
            }
            TextureViewFragment.this.loadAssetImageTask = null;
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            if (TextureViewFragment.this.getFragmentStarted() && TextureViewFragment.this.loadingLayout != null) {
                LoadingLayout loadingLayout = TextureViewFragment.this.loadingLayout;
                Intrinsics.checkNotNull(loadingLayout);
                loadingLayout.showLoading();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.texture_view_fragment, viewGroup, false);
        View viewFindViewById = inflate.findViewById(R.id.loading_layout);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.common.LoadingLayout");
        this.loadingLayout = (LoadingLayout) viewFindViewById;
        View viewFindViewById2 = inflate.findViewById(R.id.texture_image_view);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.ImageView");
        this.textureImageView = (ImageView) viewFindViewById2;
        this.photoViewAttacher = new PhotoViewAttacher(this.textureImageView);
        return inflate;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        UUIDPool.Companion companion = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        UUID uuid = companion.getUUID(arguments != null ? arguments.getString(ASSET_UUID_KEY) : null);
        if (uuid != null) {
            if (this.loadAssetImageTask != null) {
                LoadAssetImageTask loadAssetImageTask = this.loadAssetImageTask;
                Intrinsics.checkNotNull(loadAssetImageTask);
                loadAssetImageTask.cancel(true);
                this.loadAssetImageTask = null;
            }
            LoadAssetImageTask task = new LoadAssetImageTask();
            this.loadAssetImageTask = task;
            task.execute(uuid);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        if (this.loadAssetImageTask != null) {
            LoadAssetImageTask loadAssetImageTask = this.loadAssetImageTask;
            Intrinsics.checkNotNull(loadAssetImageTask);
            loadAssetImageTask.cancel(true);
            this.loadAssetImageTask = null;
        }
        super.onStop();
    }

    /* JADX INFO: compiled from: TextureViewFragment.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/TextureViewFragment$Companion;", "", "()V", "ASSET_UUID_KEY", "", "makeArguments", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeArguments(UUID uuid, UUID uuid2) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(uuid2, "uuid2");
            Bundle bundle = new Bundle();
            bundle.putString("activeAgentUUID", uuid.toString());
            bundle.putString(TextureViewFragment.ASSET_UUID_KEY, uuid2.toString());
            return bundle;
        }
    }
}
