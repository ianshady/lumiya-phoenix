package com.lumiyaviewer.lumiya.slproto.objects;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UnsupportedObjectTypeException.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0005\n\u0002\b\u0002\b\u0016\u0018\u00002\u00060\u0001j\u0002`\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/UnsupportedObjectTypeException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "type", "", "(B)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UnsupportedObjectTypeException extends Exception {
    /* JADX WARN: Illegal instructions before constructor call */
    public UnsupportedObjectTypeException(byte type) {
        super(String.format("Unsupported object type: 0x%x", Arrays.copyOf(new Object[]{Byte.valueOf(type)}, 1)));
    }
}
