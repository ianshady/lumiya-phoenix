package com.lumiyaviewer.lumiya.slproto.modules.texfetcher;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLCircuitInfo;
import com.lumiyaviewer.lumiya.slproto.messages.ImageData;
import com.lumiyaviewer.lumiya.slproto.messages.ImagePacket;
import com.lumiyaviewer.lumiya.slproto.messages.RequestImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TextureUDPTransfer.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u0000 +2\u00020\u0001:\u0001+B\u0017\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0018\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\n2\u0006\u0010\u001a\u001a\u00020\u0011H\u0002J\u000e\u0010\u001b\u001a\u00020\u00182\u0006\u0010\u001c\u001a\u00020\u001dJ\u000e\u0010\u001e\u001a\u00020\u00182\u0006\u0010\u001f\u001a\u00020 J\u0010\u0010!\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0011H\u0002J\u0016\u0010\"\u001a\u00020\b2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&J\u0016\u0010'\u001a\u00020\u00182\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&J\b\u0010(\u001a\u0004\u0018\u00010\u0003J\u0006\u0010)\u001a\u00020\bJ\u0006\u0010*\u001a\u00020\bR\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00110\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006,"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/TextureUDPTransfer;", "", "outputFile", "Ljava/io/File;", "fetchReq", "Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;", "(Ljava/io/File;Lcom/lumiyaviewer/lumiya/slproto/modules/texfetcher/SLTextureFetchRequest;)V", "completed", "", "gotSize", "", "headerReceived", "lastReceivedPacket", "", "nextExpectedPacket", "outOfOrderPackets", "", "", "outputStream", "Ljava/io/FileOutputStream;", "packets", "retries", "size", "HandleDataPacket", "", "i", "bArr", "HandleImageData", "imageData", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImageData;", "HandleImagePacket", "imagePacket", "Lcom/lumiyaviewer/lumiya/slproto/messages/ImagePacket;", "HandleNextDataPacket", "RetryTransfer", "sLAgentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "sLCircuitInfo", "Lcom/lumiyaviewer/lumiya/slproto/SLCircuitInfo;", "StartTransfer", "getOutputFile", "hasStalled", "isCompleted", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TextureUDPTransfer {
    private static final int MAX_RETRIES = 2;
    private static final long PACKET_TIMEOUT = 15000;
    private boolean completed;
    public SLTextureFetchRequest fetchReq;
    private int gotSize;
    private boolean headerReceived;
    private long lastReceivedPacket;
    private int nextExpectedPacket;
    private Map<Integer, byte[]> outOfOrderPackets;
    private File outputFile;
    private FileOutputStream outputStream;
    private int packets;
    private int retries;
    private int size;

    public TextureUDPTransfer(File outputFile, SLTextureFetchRequest fetchReq) {
        Intrinsics.checkNotNullParameter(fetchReq, "fetchReq");
        this.outputFile = outputFile;
        this.fetchReq = fetchReq;
        this.outOfOrderPackets = new HashMap();
    }

    private final void HandleDataPacket(int i, byte[] bArr) {
        this.lastReceivedPacket = System.currentTimeMillis();
        if (!this.headerReceived || this.nextExpectedPacket != i) {
            this.outOfOrderPackets.put(Integer.valueOf(i), bArr);
            return;
        }
        HandleNextDataPacket(bArr);
        while (true) {
            byte[] remove = this.outOfOrderPackets.remove(Integer.valueOf(this.nextExpectedPacket));
            if (remove == null) {
                return;
            } else {
                HandleNextDataPacket(remove);
            }
        }
    }

    private final void HandleNextDataPacket(byte[] bArr) {
        this.lastReceivedPacket = System.currentTimeMillis();
        try {
            if (this.nextExpectedPacket == 0 && this.outputStream == null) {
                /* BUILD 9.31: write to .part, rename on
                 * completion -- the HTTP fetch's discipline.
                 * Writing incrementally to the final .jp2
                 * path meant a stalled transfer left a
                 * truncated codestream that the compressed
                 * cache thereafter returned as-is and the
                 * decoder baked into the raw cache
                 * permanently (sculpt maps included). */
                this.outputStream = new FileOutputStream(
                        new File(this.outputFile.getAbsolutePath() + ".part"));
            }
            if (this.outputStream != null) {
                FileOutputStream fileOutputStream = this.outputStream;
                Intrinsics.checkNotNull(fileOutputStream);
                fileOutputStream.write(bArr);
            }
            this.gotSize += bArr.length;
            if (this.gotSize >= this.size) {
                FileOutputStream fileOutputStream2 = this.outputStream;
                if (fileOutputStream2 != null) {
                    fileOutputStream2.close();
                }
                new File(this.outputFile.getAbsolutePath() + ".part")
                        .renameTo(this.outputFile);
                this.completed = true;
                Debug.Log("TextureUDP: completed download, size = " + this.gotSize);
            }
            this.nextExpectedPacket++;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public final void HandleImageData(ImageData imageData) {
        Intrinsics.checkNotNullParameter(imageData, "imageData");
        this.lastReceivedPacket = System.currentTimeMillis();
        this.headerReceived = true;
        this.size = imageData.ImageID_Field.Size;
        this.packets = imageData.ImageID_Field.Packets;
        StringBuilder sbAppend = new StringBuilder().append("TextureUDP: header received, size = ").append(this.size).append(", packets = ").append(this.packets).append(", initial size = ");
        byte[] bArr = imageData.ImageDataData_Field.Data;
        Intrinsics.checkNotNull(bArr);
        Debug.Log(sbAppend.append(bArr.length).toString());
        byte[] bArr2 = imageData.ImageDataData_Field.Data;
        Intrinsics.checkNotNull(bArr2);
        HandleDataPacket(0, bArr2);
    }

    public final void HandleImagePacket(ImagePacket imagePacket) {
        Intrinsics.checkNotNullParameter(imagePacket, "imagePacket");
        int i = imagePacket.ImageID_Field.Packet;
        byte[] bArr = imagePacket.ImageData_Field.Data;
        Intrinsics.checkNotNull(bArr);
        HandleDataPacket(i, bArr);
    }

    public final boolean RetryTransfer(SLAgentCircuit sLAgentCircuit, SLCircuitInfo sLCircuitInfo) {
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "sLCircuitInfo");
        this.retries++;
        if (this.retries > 2) {
            return false;
        }
        StartTransfer(sLAgentCircuit, sLCircuitInfo);
        return true;
    }

    public final void StartTransfer(SLAgentCircuit sLAgentCircuit, SLCircuitInfo sLCircuitInfo) {
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        Intrinsics.checkNotNullParameter(sLCircuitInfo, "sLCircuitInfo");
        Debug.Log("TextureUDP: starting transfer, image ID = " + this.fetchReq.textureID);
        this.lastReceivedPacket = System.currentTimeMillis();
        RequestImage requestImage = new RequestImage();
        requestImage.AgentData_Field.AgentID = sLCircuitInfo.agentID;
        requestImage.AgentData_Field.SessionID = sLCircuitInfo.sessionID;
        RequestImage.RequestImageData requestImageData = new RequestImage.RequestImageData();
        requestImageData.Image = this.fetchReq.textureID;
        requestImageData.DiscardLevel = 0;
        requestImageData.DownloadPriority = 1013000.0f;
        requestImageData.Packet = 0;
        requestImageData.Type = this.fetchReq.textureClass == TextureClass.Baked ? 1 : 0;
        requestImage.RequestImageData_Fields.add(requestImageData);
        requestImage.setReliable(true);
        sLAgentCircuit.SendMessage(requestImage);
    }

    public final File getOutputFile() {
        return this.outputFile;
    }

    public final boolean hasStalled() {
        return System.currentTimeMillis() > this.lastReceivedPacket + PACKET_TIMEOUT;
    }

    /* JADX INFO: renamed from: isCompleted, reason: from getter */
    public final boolean getCompleted() {
        return this.completed;
    }
}
