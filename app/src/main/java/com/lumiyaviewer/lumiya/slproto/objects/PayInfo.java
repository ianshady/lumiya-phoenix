package com.lumiyaviewer.lumiya.slproto.objects;

import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Ints;
import java.util.Arrays;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: PayInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u0010\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0006H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "", "()V", "defaultPayPrice", "", "payPrices", "Lcom/google/common/collect/ImmutableList;", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class PayInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int MAX_PAY_PRICES = 4;

    @JvmStatic
    public static final PayInfo create(int i, int[] iArr) {
        return INSTANCE.create(i, iArr);
    }

    /* JADX INFO: renamed from: defaultPayPrice */
    public abstract int getDefaultPayPriceValue();

    public abstract ImmutableList<Integer> payPrices();

    /* JADX INFO: compiled from: PayInfo.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0015\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo$Companion;", "", "()V", "MAX_PAY_PRICES", "", "create", "Lcom/lumiyaviewer/lumiya/slproto/objects/PayInfo;", "defaultPrice", "prices", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final PayInfo create(int defaultPrice, int[] prices) {
            return new AutoValue_PayInfo(defaultPrice, prices != null ? ImmutableList.copyOf((Collection) Ints.asList(Arrays.copyOf(prices, prices.length))) : null);
        }
    }
}
