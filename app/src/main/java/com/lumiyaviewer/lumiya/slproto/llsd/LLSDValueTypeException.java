package com.lumiyaviewer.lumiya.slproto.llsd;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LLSDValueTypeException.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 \b2\u00020\u0001:\u0001\bB\u0007\b\u0016¢\u0006\u0002\u0010\u0002B\u0017\b\u0016\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDValueTypeException;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDException;", "()V", "requested", "", "node", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDValueTypeException extends LLSDException {
    private static final long serialVersionUID = -1831477542961670453L;

    public LLSDValueTypeException() {
        super("Invalid value type");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public LLSDValueTypeException(String requested, LLSDNode node) {
        super("Invalid value type: requested " + requested + ", actual " + node.getClass().getSimpleName());
        Intrinsics.checkNotNullParameter(requested, "requested");
        Intrinsics.checkNotNullParameter(node, "node");
    }
}
