package com.lumiyaviewer.lumiya.slproto.llsd;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LLSDInvalidKeyException.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00052\u00020\u0001:\u0001\u0005B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDInvalidKeyException;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDException;", "message", "", "(Ljava/lang/String;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDInvalidKeyException extends LLSDException {
    private static final long serialVersionUID = -885311460302657868L;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LLSDInvalidKeyException(String message) {
        super(message);
        Intrinsics.checkNotNullParameter(message, "message");
    }
}
