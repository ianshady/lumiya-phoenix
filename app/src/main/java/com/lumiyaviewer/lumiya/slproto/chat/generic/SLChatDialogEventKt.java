package com.lumiyaviewer.lumiya.slproto.chat.generic;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import kotlin.Metadata;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLChatDialogEvent.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u001a\u0010\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0001H\u0002¨\u0006\u0003"}, d2 = {"sanitizeDialogText", "", "str", "app_debug"}, k = 2, mv = {1, 9, 0}, xi = 48)
public final class SLChatDialogEventKt {
    /* JADX INFO: Access modifiers changed from: private */
    public static final String sanitizeDialogText(String str) {
        String result = str;
        while (KtTextDefaults.contains$default((CharSequence) result, (CharSequence) "\n\n", false, 2, (Object) null)) {
            result = KtTextDefaults.replace$default(result, "\n\n", "\n", false, 4, (Object) null);
        }
        return StringsKt.trim((CharSequence) result).toString();
    }
}
