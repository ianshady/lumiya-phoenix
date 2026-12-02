package com.firestorm.abusereport.net;

import com.firestorm.abusereport.models.AbuseReportEndpointConfig;
import com.firestorm.abusereport.models.AbuseReportRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: UserReportUdpEncoder.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0012\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bJ\u0018\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0004H\u0002J\u0010\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\u0010H\u0002¨\u0006\u0011"}, d2 = {"Lcom/firestorm/abusereport/net/UserReportUdpEncoder;", "", "()V", "encode", "", "request", "Lcom/firestorm/abusereport/models/AbuseReportRequest;", "config", "Lcom/firestorm/abusereport/models/AbuseReportEndpointConfig;", "putVar1", "", "buffer", "Ljava/nio/ByteBuffer;", "bytes", "uuidToBytes", "uuidStr", "", "abuse-report"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UserReportUdpEncoder {
    public static final UserReportUdpEncoder INSTANCE = new UserReportUdpEncoder();

    private UserReportUdpEncoder() {
    }

    public final byte[] encode(AbuseReportRequest request, AbuseReportEndpointConfig config) {
        Intrinsics.checkNotNullParameter(request, "request");
        Intrinsics.checkNotNullParameter(config, "config");
        byte[] agentIdBytes = uuidToBytes(config.getAgentId());
        byte[] sessionIdBytes = uuidToBytes(config.getSessionId());
        String screenshotId = request.getScreenshotId();
        String str = "00000000-0000-0000-0000-000000000000";
        if (screenshotId == null) {
            screenshotId = "00000000-0000-0000-0000-000000000000";
        }
        byte[] screenshotIdBytes = uuidToBytes(screenshotId);
        String objectId = request.getAbuserTarget().getObjectId();
        if (objectId.length() == 0) {
            objectId = "00000000-0000-0000-0000-000000000000";
        }
        byte[] objectIdBytes = uuidToBytes(objectId);
        String id = request.getAbuserTarget().getId();
        if (id.length() == 0) {
            id = "00000000-0000-0000-0000-000000000000";
        }
        byte[] abuserIdBytes = uuidToBytes(id);
        String regionId = request.getLocation().getRegionId();
        if (!(regionId.length() == 0)) {
            str = regionId;
        }
        byte[] abuseRegionIdBytes = uuidToBytes(str);
        byte[] regionNameBytes = request.getLocation().getRegionName().getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(regionNameBytes, "getBytes(...)");
        byte[] summaryBytes = request.getSummary().getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(summaryBytes, "getBytes(...)");
        byte[] detailsBytes = request.getDetails().getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(detailsBytes, "getBytes(...)");
        byte[] versionBytes = request.getVersionString().getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(versionBytes, "getBytes(...)");
        int totalSize = Math.min(regionNameBytes.length, 255) + 1 + 99 + 16 + Math.min(summaryBytes.length, 255) + 1 + Math.min(detailsBytes.length, 65535) + 2 + Math.min(versionBytes.length, 255) + 1;
        ByteBuffer buffer = ByteBuffer.allocate(totalSize);
        buffer.put((byte) -1);
        buffer.put((byte) -1);
        buffer.put((byte) 0);
        buffer.put((byte) -123);
        buffer.put(agentIdBytes);
        buffer.put(sessionIdBytes);
        buffer.put((byte) request.getReportType().getId());
        buffer.put((byte) request.getCategoryId());
        ByteOrder oldOrder = buffer.order();
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putFloat(request.getLocation().getPosition().getFirst().floatValue());
        buffer.putFloat(request.getLocation().getPosition().getSecond().floatValue());
        buffer.putFloat(request.getLocation().getPosition().getThird().floatValue());
        buffer.order(oldOrder);
        buffer.put((byte) request.getCheckFlags());
        buffer.put(screenshotIdBytes);
        buffer.put(objectIdBytes);
        buffer.put(abuserIdBytes);
        Intrinsics.checkNotNull(buffer);
        putVar1(buffer, regionNameBytes);
        buffer.put(abuseRegionIdBytes);
        putVar1(buffer, summaryBytes);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int detailsLen = Math.min(detailsBytes.length, 65535);
        buffer.putShort((short) detailsLen);
        buffer.order(oldOrder);
        buffer.put(detailsBytes, 0, detailsLen);
        putVar1(buffer, versionBytes);
        byte[] bArrArray = buffer.array();
        Intrinsics.checkNotNullExpressionValue(bArrArray, "array(...)");
        return bArrArray;
    }

    private final void putVar1(ByteBuffer buffer, byte[] bytes) {
        int len = Math.min(bytes.length, 255);
        buffer.put((byte) len);
        buffer.put(bytes, 0, len);
    }

    private final byte[] uuidToBytes(String uuidStr) {
        byte[] bytes = new byte[16];
        if (StringsKt.isBlank(uuidStr)) {
            return bytes;
        }
        try {
            UUID uuid = UUID.fromString(uuidStr);
            ByteBuffer bb = ByteBuffer.allocate(16).order(ByteOrder.BIG_ENDIAN);
            bb.putLong(uuid.getMostSignificantBits());
            bb.putLong(uuid.getLeastSignificantBits());
            byte[] bArrArray = bb.array();
            Intrinsics.checkNotNull(bArrArray);
            return bArrArray;
        } catch (Exception e) {
            return bytes;
        }
    }
}
