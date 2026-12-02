package com.lumiyaviewer.lumiya.ui.inventory;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import com.google.common.net.HttpHeaders;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.caps.SLCaps;
import com.lumiyaviewer.lumiya.slproto.https.LLSDXMLRequest;
import com.lumiyaviewer.lumiya.slproto.https.SLHTTPSConnection;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDString;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDUUID;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/* JADX INFO: compiled from: UploadImageAsyncTask.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 \u00142\u0014\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00040\u0001:\u0002\u0014\u0015B\u0015\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ!\u0010\f\u001a\u00020\u00042\u0012\u0010\r\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00020\u000e\"\u00020\u0002H\u0014¢\u0006\u0002\u0010\u000fJ\u0012\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0004H\u0014J\b\u0010\u0013\u001a\u00020\u0011H\u0014R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageAsyncTask;", "Landroid/os/AsyncTask;", "Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageParams;", "Ljava/lang/Void;", "Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageAsyncTask$UploadImageResult;", "context", "Landroid/content/Context;", "agentUUID", "Ljava/util/UUID;", "(Landroid/content/Context;Ljava/util/UUID;)V", "progressDialog", "Landroid/app/ProgressDialog;", "doInBackground", "uploads", "", "([Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageParams;)Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageAsyncTask$UploadImageResult;", "onPostExecute", "", "result", "onPreExecute", "Companion", "UploadImageResult", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UploadImageAsyncTask extends AsyncTask<UploadImageParams, Void, UploadImageAsyncTask.UploadImageResult> {
    private static final MediaType MEDIA_TYPE_JP2;
    private final UUID agentUUID;
    private final Context context;
    private ProgressDialog progressDialog;

    public UploadImageAsyncTask(Context context, UUID agentUUID) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        this.context = context;
        this.agentUUID = agentUUID;
    }

    /* JADX INFO: compiled from: UploadImageAsyncTask.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/UploadImageAsyncTask$UploadImageResult;", "", "success", "", "errorMessage", "", "(ZLjava/lang/String;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class UploadImageResult {
        public final String errorMessage;
        public final boolean success;

        public UploadImageResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 10 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 5 */
    @Override // android.os.AsyncTask
    public UploadImageResult doInBackground(UploadImageParams... uploads) {
        Bitmap scaled;
        boolean uploaded;
        SLAgentCircuit agentCircuit = null;
        SLCaps caps;
        UploadImageParams[] uploads2 = uploads;
        Intrinsics.checkNotNullParameter(uploads2, "uploads");
        int length = uploads2.length;
        String uploaderURL = null;
        int i = 0;
        boolean success = true;
        Exception eShared = null;
        Throwable thShared = null;
        while (i < length) {
            UploadImageParams upload = uploads2[i];
            Bitmap bitmap = upload.bitmap;
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int textureWidth = Integer.highestOneBit(width);
            int textureHeight = Integer.highestOneBit(height);
            if (textureWidth != width) {
                textureWidth *= 2;
            }
            int textureHeight2 = textureHeight != height ? textureHeight * 2 : textureHeight;
            while (true) {
                if (textureWidth <= 1024 && textureHeight2 <= 1024) {
                    break;
                }
                textureWidth /= 2;
                textureHeight2 /= 2;
                length = length;
                width = width;
                height = height;
                bitmap = bitmap;
                uploaderURL = uploaderURL;
                i = i;
            }
            if (textureWidth == bitmap.getWidth() && textureHeight2 == bitmap.getHeight()) {
                scaled = bitmap;
            } else {
                Debug.Printf("UploadImage: scaled bitmap from %d x %d to %d x %d", Integer.valueOf(bitmap.getWidth()), Integer.valueOf(bitmap.getHeight()), Integer.valueOf(textureWidth), Integer.valueOf(textureHeight2));
                scaled = Bitmap.createScaledBitmap(bitmap, textureWidth, textureHeight2, true);
                Intrinsics.checkNotNullExpressionValue(scaled, "createScaledBitmap(...)");
            }
            int scaledWidth = scaled.getWidth();
            int scaledHeight = scaled.getHeight();
            int components = scaled.hasAlpha() ? 4 : 3;
            OpenJPEG encoder = new OpenJPEG(scaledWidth, scaledHeight, components, components, 0, 0);
            int[] row = new int[scaledWidth];
            int y = 0;
            while (y < scaledHeight) {
                scaled.getPixels(row, 0, scaledWidth, 0, y, scaledWidth, 1);
                encoder.putPixelRow((scaledHeight - 1) - y, row, scaledWidth);
                y++;
                scaledHeight = scaledHeight;
                scaled = scaled;
            }
            try {
                File encodedFile = File.createTempFile("uploadtex", "j2k", this.context.getCacheDir());
                Intrinsics.checkNotNull(encodedFile);
                encoder.SaveJPEG2K(encodedFile);
                UserManager userManager = UserManager.INSTANCE.getUserManager(upload.agentUUID);
                if (userManager != null) {
                    try {
                        agentCircuit = userManager.getActiveAgentCircuit();
                    } catch (LLSDException e) {
                        eShared = e;
                        i = i;
                    }
                } else {
                    agentCircuit = null;
                }
                String capabilityURL = (agentCircuit == null || (caps = agentCircuit.getCaps()) == null) ? null : caps.getCapability(SLCaps.SLCapability.NewFileAgentInventory);
                if (agentCircuit == null || capabilityURL == null) {
                    uploaded = false;
                    uploaderURL = uploaderURL;
                    try {
                        encodedFile.delete();
                    } catch (LLSDException e3) {
                        eShared = e3;
                        Debug.Warning(eShared);
                        uploaded = false;
                    }
                    success = uploaded;
                    i++;
                    uploads2 = uploads;
                    length = length;
                } else {
                    LLSDXMLRequest lLSDXMLRequest = new LLSDXMLRequest();
                    try {
                        try {
                            LLSDMap.LLSDMapEntry[] lLSDMapEntryArr = new LLSDMap.LLSDMapEntry[5];
                            String errorMessage = uploaderURL;
                            try {
                                try {
                                    lLSDMapEntryArr[0] = new LLSDMap.LLSDMapEntry("asset_type", new LLSDString("texture"));
                                    i = i;
                                    try {
                                        lLSDMapEntryArr[1] = new LLSDMap.LLSDMapEntry("description", new LLSDString("(No description)"));
                                        lLSDMapEntryArr[2] = new LLSDMap.LLSDMapEntry("folder_id", new LLSDUUID(upload.folderID));
                                        lLSDMapEntryArr[3] = new LLSDMap.LLSDMapEntry("inventory_type", new LLSDString("texture"));
                                        lLSDMapEntryArr[4] = new LLSDMap.LLSDMapEntry("name", new LLSDString(upload.name));
                                        LLSDNode uploadTicket = lLSDXMLRequest.PerformRequest(capabilityURL, new LLSDMap(lLSDMapEntryArr));
                                        if (uploadTicket == null) {
                                            throw new IOException("Upload request refused");
                                        }
                                        String uploaderURL2 = uploadTicket.byKey("uploader").asString();
                                        Response response = SLHTTPSConnection.INSTANCE.getOkHttpClient().newCall(new Request.Builder().url(uploaderURL2).header(HttpHeaders.ACCEPT, "application/llsd+xml").post(RequestBody.Companion.create(encodedFile, MEDIA_TYPE_JP2)).build()).execute();
                                        try {
                                            if (!response.isSuccessful()) {
                                                throw new IOException("Invalid HTTP response");
                                            }
                                            LLSDNode.Companion companion = LLSDNode.INSTANCE;
                                            ResponseBody responseBodyBody = response.body();
                                            Intrinsics.checkNotNull(responseBodyBody);
                                            LLSDNode reply = companion.parseXML(responseBodyBody.byteStream(), null);
                                            Debug.Log("upload reply: " + reply.serializeToXML());
                                            uploaded = success;
                                            try {
                                                if (reply.keyExists("error")) {
                                                    LLSDNode error = reply.byKey("error");
                                                    if (error.keyExists("message") && error.keyExists("success") && !error.byKey("success").asBoolean()) {
                                                        uploaded = false;
                                                        errorMessage = error.byKey("message").asString();
                                                    }
                                                }
                                                Intrinsics.checkNotNull(userManager);
                                                userManager.getInventoryManager().requestFolderUpdate(upload.folderID);
                                                try {
                                                    response.close();
                                                    uploaderURL = errorMessage;
                                                    encodedFile.delete();
                                                } catch (LLSDException e5) {
                                                    eShared = e5;
                                                    uploaderURL = errorMessage;
                                                }
                                                success = uploaded;
                                                i++;
                                                uploads2 = uploads;
                                                length = length;
                                            } catch (Throwable th) {
                                                th = th;
                                            }
                                        } catch (Throwable th2) {
                                            thShared = th2;
                                        }
                                        response.close();
                                        throw new RuntimeException(thShared);
                                    } catch (LLSDException e7) {
                                        eShared = e7;
                                        uploaderURL = errorMessage;
                                    } catch (IOException e8) {
                                        eShared = e8;
                                        uploaderURL = errorMessage;
                                    }
                                } catch (LLSDException e9) {
                                    eShared = e9;
                                    i = i;
                                    uploaderURL = errorMessage;
                                }
                            } catch (LLSDException e11) {
                                eShared = e11;
                                i = i;
                                uploaderURL = errorMessage;
                            }
                        } catch (LLSDException e13) {
                            eShared = e13;
                            i = i;
                        }
                    } catch (LLSDException e15) {
                        eShared = e15;
                        i = i;
                    }
                }
            } catch (LLSDException e17) {
                eShared = e17;
                i = i;
            } catch (IOException e18) {
                eShared = e18;
                i = i;
            }
            Debug.Warning(eShared);
            uploaded = false;
            success = uploaded;
            i++;
            uploads2 = uploads;
            length = length;
        }
        return new UploadImageResult(success, uploaderURL);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(UploadImageResult result) {
        SLModules modules;
        SLInventory inventory;
        UUID uuidFindSpecialFolder;
        super.onPostExecute(result);
        if (this.progressDialog != null) {
            ProgressDialog progressDialog = this.progressDialog;
            Intrinsics.checkNotNull(progressDialog);
            progressDialog.cancel();
            this.progressDialog = null;
        }
        if (!(result != null ? result.success : false)) {
            String string = result != null ? result.errorMessage : null;
            AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
            if (string == null) {
                string = this.context.getString(R.string.failed_to_upload_picture);
            }
            builder.setMessage(string).setCancelable(true).setNegativeButton("Dismiss", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.UploadImageAsyncTask$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            }).create().show();
            return;
        }
        UserManager userManager = UserManager.INSTANCE.getUserManager(this.agentUUID);
        SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
        if (activeAgentCircuit == null || (modules = activeAgentCircuit.getModules()) == null || (inventory = modules.getInventory()) == null || (uuidFindSpecialFolder = inventory.findSpecialFolder(0)) == null) {
            return;
        }
        Intrinsics.checkNotNull(userManager);
        userManager.getInventoryManager().requestFolderUpdate(uuidFindSpecialFolder);
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        ProgressDialog dialog = new ProgressDialog(this.context);
        dialog.setMessage(this.context.getString(R.string.uploading_picture));
        dialog.setIndeterminate(true);
        dialog.show();
        this.progressDialog = dialog;
    }

    static {
        MediaType mediaType = MediaType.parse("image/jp2");
        Intrinsics.checkNotNull(mediaType);
        MEDIA_TYPE_JP2 = mediaType;
    }
}
