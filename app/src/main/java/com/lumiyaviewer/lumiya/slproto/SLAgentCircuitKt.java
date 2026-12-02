package com.lumiyaviewer.lumiya.slproto;

import kotlin.Metadata;
import kotlin.text.Regex;
import kotlin.text.RegexOption;

/* JADX INFO: compiled from: SLAgentCircuit.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0018\u0002\n\u0000\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0002"}, d2 = {"RELAY_CHAT_REGEX", "Lkotlin/text/Regex;", "app_debug"}, k = 2, mv = {1, 9, 0}, xi = 48)
public final class SLAgentCircuitKt {
    static final Regex RELAY_CHAT_REGEX = new Regex("^:?\\s*\\[secondlife:///app/agent/([0-9a-fA-F-]{36})/about ([^\\]]*)\\]:\\s*(.*)$", RegexOption.DOT_MATCHES_ALL);
}
