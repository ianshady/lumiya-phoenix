package com.lumiyaviewer.lumiya.slproto.assets;

import kotlin.text.KtTextDefaults;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.ReplacementSpan;
import android.view.View;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLSaleType;
import com.lumiyaviewer.lumiya.utils.SimpleStringParser;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;
import okio.Utf8;

/* JADX INFO: compiled from: SLNotecard.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u0000 \u001f2\u00020\u0001:\u0006\u001d\u001e\u001f !\"B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B\u000f\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0007B\u0017\b\u0016\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\nJ\u0012\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J\u0016\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\r0\f2\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0006\u0010\u0017\u001a\u00020\tJ\u0018\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u00052\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cR\u0016\u0010\u000b\u001a\n\u0012\u0004\u0012\u00020\r\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard;", "", "spanned", "Landroid/text/Spanned;", "isScript", "", "(Landroid/text/Spanned;Z)V", "(Z)V", "bytes", "", "([BZ)V", "attachments", "", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$NotecardAttachment;", "notecardText", "", "findAttachmentByCode", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "i", "", "parseEmbeddedItems", "simpleStringParser", "Lcom/lumiyaviewer/lumiya/utils/SimpleStringParser;", "toLindenText", "toSpannableString", "Landroid/text/SpannableStringBuilder;", "z", "onAttachmentClickListener", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$OnAttachmentClickListener;", "AttachmentClickableSpan", "AttachmentSpan", "Companion", "InventoryEntrySpan", "NotecardAttachment", "OnAttachmentClickListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLNotecard {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String DELIM_ANY = " \t\n";
    private static final String DELIM_EOL = "\n";
    private List<NotecardAttachment> attachments;
    private boolean isScript;
    private String notecardText;

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\bb\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$InventoryEntrySpan;", "", "getEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private interface InventoryEntrySpan {
        SLInventoryEntry getEntry();
    }

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$OnAttachmentClickListener;", "", "onAttachmentClick", "", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnAttachmentClickListener {
        void onAttachmentClick(SLInventoryEntry inventoryEntry);
    }

    @JvmStatic
    public static final Spanned createSingleEditableAttachment(SLInventoryEntry sLInventoryEntry) {
        return INSTANCE.createSingleEditableAttachment(sLInventoryEntry);
    }

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\u0017\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\b\u001a\u00020\u0004H\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$AttachmentClickableSpan;", "Landroid/text/style/ClickableSpan;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$InventoryEntrySpan;", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "clickListener", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$OnAttachmentClickListener;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$OnAttachmentClickListener;)V", "getEntry", "onClick", "", "view", "Landroid/view/View;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AttachmentClickableSpan extends ClickableSpan implements InventoryEntrySpan {
        private final OnAttachmentClickListener clickListener;
        private final SLInventoryEntry entry;

        public AttachmentClickableSpan(SLInventoryEntry entry, OnAttachmentClickListener clickListener) {
            Intrinsics.checkNotNullParameter(entry, "entry");
            this.entry = entry;
            this.clickListener = clickListener;
        }

        @Override // com.lumiyaviewer.lumiya.slproto.assets.SLNotecard.InventoryEntrySpan
        public SLInventoryEntry getEntry() {
            return this.entry;
        }

        @Override // android.text.style.ClickableSpan
        public void onClick(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            if (this.clickListener != null) {
                this.clickListener.onAttachmentClick(this.entry);
            }
        }
    }

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\r\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005JR\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J\b\u0010\u0018\u001a\u00020\u0004H\u0016J4\u0010\u0019\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000f2\b\u0010\u001a\u001a\u0004\u0018\u00010\u001bH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$AttachmentSpan;", "Landroid/text/style/ReplacementSpan;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$InventoryEntrySpan;", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "(Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;)V", "linkText", "", "draw", "", "canvas", "Landroid/graphics/Canvas;", "text", "", "start", "", "end", "x", "", "top", "y", "bottom", "paint", "Landroid/graphics/Paint;", "getEntry", "getSize", "fm", "Landroid/graphics/Paint$FontMetricsInt;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AttachmentSpan extends ReplacementSpan implements InventoryEntrySpan {
        private final SLInventoryEntry entry;
        private final String linkText;

        public AttachmentSpan(SLInventoryEntry entry) {
            Intrinsics.checkNotNullParameter(entry, "entry");
            this.entry = entry;
            this.linkText = this.entry.getReadableTextForLink();
        }

        @Override // android.text.style.ReplacementSpan
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Intrinsics.checkNotNullParameter(canvas, "canvas");
            Intrinsics.checkNotNullParameter(paint, "paint");
            if (start != end) {
                Paint paint2 = new Paint(paint);
                paint2.setUnderlineText(true);
                paint2.setColor(Color.rgb(0, 50, 100));
                canvas.drawText(this.linkText, 0, this.linkText.length(), x, y, paint2);
            }
        }

        @Override // com.lumiyaviewer.lumiya.slproto.assets.SLNotecard.InventoryEntrySpan
        public SLInventoryEntry getEntry() {
            return this.entry;
        }

        @Override // android.text.style.ReplacementSpan
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            Intrinsics.checkNotNullParameter(paint, "paint");
            if (fm != null) {
                Paint.FontMetricsInt fontMetricsInt2 = paint.getFontMetricsInt();
                fm.ascent = fontMetricsInt2.ascent;
                fm.bottom = fontMetricsInt2.bottom;
                fm.descent = fontMetricsInt2.descent;
                fm.leading = fontMetricsInt2.leading;
                fm.top = fontMetricsInt2.top;
            }
            if (start != end) {
                return (int) paint.measureText(this.linkText, 0, this.linkText.length());
            }
            return 0;
        }
    }

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0012\u0010\u0004\u001a\u00020\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u00020\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$NotecardAttachment;", "", "extCharIndex", "", "entry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "(ILcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class NotecardAttachment {
        public SLInventoryEntry entry;
        public int extCharIndex;

        public NotecardAttachment(int extCharIndex, SLInventoryEntry entry) {
            Intrinsics.checkNotNullParameter(entry, "entry");
            this.extCharIndex = extCharIndex;
            this.entry = entry;
        }
    }

    public SLNotecard(Spanned spanned, boolean isScript) {
        Intrinsics.checkNotNullParameter(spanned, "spanned");
        this.notecardText = "";
        this.isScript = isScript;
        StringBuilder sb = new StringBuilder();
        this.attachments = new ArrayList(0);
        Object[] spans = spanned.getSpans(0, spanned.length(), InventoryEntrySpan.class);
        Intrinsics.checkNotNullExpressionValue(spans, "getSpans(...)");
        InventoryEntrySpan[] inventoryEntrySpanArr = (InventoryEntrySpan[]) spans;
        int[] iArr = new int[inventoryEntrySpanArr.length];
        int[] iArr2 = new int[inventoryEntrySpanArr.length];
        int length = inventoryEntrySpanArr.length;
        for (int i = 0; i < length; i++) {
            iArr[i] = spanned.getSpanStart(inventoryEntrySpanArr[i]);
            iArr2[i] = spanned.getSpanEnd(inventoryEntrySpanArr[i]);
        }
        int i2 = 0;
        int i3 = 0;
        while (i3 < spanned.length()) {
            int i4 = 0;
            while (true) {
                if (i4 >= inventoryEntrySpanArr.length) {
                    i4 = -1;
                    break;
                } else if (iArr[i4] >= i3) {
                    break;
                } else {
                    i4++;
                }
            }
            int length2 = i4 != -1 ? iArr[i4] : spanned.length();
            sb.append(spanned.subSequence(i3, length2));
            if (i4 != -1) {
                List<NotecardAttachment> list = this.attachments;
                Intrinsics.checkNotNull(list);
                list.add(new NotecardAttachment(i2, inventoryEntrySpanArr[i4].getEntry()));
                sb.append((char) 56256);
                sb.append((char) (Utf8.LOG_SURROGATE_HEADER + i2));
                i2++;
                i3 = iArr2[i4];
            } else {
                i3 = length2;
            }
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        this.notecardText = string;
    }

    public SLNotecard(boolean isScript) {
        this.notecardText = "";
        this.isScript = isScript;
        this.attachments = new ArrayList(0);
        this.notecardText = "";
    }

    public SLNotecard(byte[] bytes, boolean isScript) throws SimpleStringParser.StringParsingException {
        Intrinsics.checkNotNullParameter(bytes, "bytes");
        this.notecardText = "";
        String stringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(bytes);
        this.isScript = isScript;
        if (!isScript) {
            SimpleStringParser simpleStringParser = new SimpleStringParser(stringFromVariableUTF, DELIM_ANY);
            simpleStringParser.expectToken("Linden text version 2", DELIM_EOL);
            simpleStringParser.expectToken("{", DELIM_EOL);
            while (true) {
                String nextToken = simpleStringParser.nextToken(DELIM_ANY);
                if (Intrinsics.areEqual(nextToken, "}")) {
                    break;
                }
                if (Intrinsics.areEqual(nextToken, "LLEmbeddedItems")) {
                    simpleStringParser.nextToken(DELIM_EOL);
                    this.attachments = parseEmbeddedItems(simpleStringParser);
                } else {
                    if (!Intrinsics.areEqual(nextToken, "Text")) {
                        throw new SimpleStringParser.StringParsingException("Unknown tag type: " + nextToken);
                    }
                    simpleStringParser.expectToken("length", DELIM_ANY);
                    int intToken = simpleStringParser.getIntToken(DELIM_EOL);
                    simpleStringParser.skipOneDelimiter(DELIM_EOL);
                    this.notecardText = simpleStringParser.getSubstring(intToken);
                }
            }
        } else {
            this.notecardText = stringFromVariableUTF;
        }
        if (this.attachments == null) {
            this.attachments = new ArrayList(0);
        }
    }

    private final SLInventoryEntry findAttachmentByCode(int i) {
        List<NotecardAttachment> list = this.attachments;
        if (list != null) {
            for (NotecardAttachment notecardAttachment : list) {
                if (notecardAttachment.extCharIndex == i) {
                    return notecardAttachment.entry;
                }
            }
            return null;
        }
        return null;
    }

    private final List<NotecardAttachment> parseEmbeddedItems(SimpleStringParser simpleStringParser) throws SimpleStringParser.StringParsingException {
        simpleStringParser.expectToken("{", DELIM_EOL);
        simpleStringParser.expectToken("count", DELIM_ANY);
        int intToken = simpleStringParser.getIntToken(DELIM_EOL);
        ArrayList arrayList = new ArrayList(intToken);
        for (int i = 0; i < intToken; i++) {
            simpleStringParser.expectToken("{", DELIM_EOL);
            simpleStringParser.expectToken("ext", DELIM_ANY).expectToken("char", DELIM_ANY).expectToken("index", DELIM_ANY);
            int intToken2 = simpleStringParser.getIntToken(DELIM_EOL);
            simpleStringParser.expectToken("inv_item", DELIM_ANY);
            simpleStringParser.getIntToken(DELIM_EOL);
            arrayList.add(new NotecardAttachment(intToken2, SLInventoryEntry.INSTANCE.parseString(simpleStringParser)));
            simpleStringParser.expectToken("}", DELIM_EOL);
        }
        simpleStringParser.expectToken("}", DELIM_EOL);
        return arrayList;
    }

    public final byte[] toLindenText() {
        StringBuilder sb = new StringBuilder();
        if (this.isScript) {
            sb.append(this.notecardText);
        } else {
            sb.append("Linden text version 2\n{\n");
            sb.append("LLEmbeddedItems version 1\n{\n");
            StringBuilder sbAppend = sb.append("count ");
            List<NotecardAttachment> list = this.attachments;
            Intrinsics.checkNotNull(list);
            sbAppend.append(list.size()).append(DELIM_EOL);
            List<NotecardAttachment> list2 = this.attachments;
            Intrinsics.checkNotNull(list2);
            for (NotecardAttachment notecardAttachment : list2) {
                sb.append("{\n").append("ext char index ").append(notecardAttachment.extCharIndex).append(DELIM_EOL);
                sb.append("\tinv_item\t0\n").append("\t{\n");
                StringBuilder sbAppend2 = sb.append("\t\t").append("item_id").append("\t");
                UUID uuid = notecardAttachment.entry.uuid;
                Intrinsics.checkNotNull(uuid);
                sbAppend2.append(uuid.toString()).append(DELIM_EOL);
                if (notecardAttachment.entry.parentUUID != null) {
                    StringBuilder sbAppend3 = sb.append("\t\t").append("parent_id").append("\t");
                    UUID uuid2 = notecardAttachment.entry.parentUUID;
                    Intrinsics.checkNotNull(uuid2);
                    sbAppend3.append(uuid2.toString()).append(DELIM_EOL);
                }
                sb.append("\t").append("permissions").append(" 0\n");
                sb.append("\t").append("{\n");
                StringBuilder sbAppend4 = sb.append("\t\t").append("base_mask").append("\t");
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                String str = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.baseMask)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                sbAppend4.append(str).append(DELIM_EOL);
                StringBuilder sbAppend5 = sb.append("\t\t").append("owner_mask").append("\t");
                StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                String str2 = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.ownerMask)}, 1));
                Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                sbAppend5.append(str2).append(DELIM_EOL);
                StringBuilder sbAppend6 = sb.append("\t\t").append("group_mask").append("\t");
                StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
                String str3 = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.groupMask)}, 1));
                Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                sbAppend6.append(str3).append(DELIM_EOL);
                StringBuilder sbAppend7 = sb.append("\t\t").append("everyone_mask").append("\t");
                StringCompanionObject stringCompanionObject4 = StringCompanionObject.INSTANCE;
                String str4 = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.everyoneMask)}, 1));
                Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                sbAppend7.append(str4).append(DELIM_EOL);
                StringBuilder sbAppend8 = sb.append("\t\t").append("next_owner_mask").append("\t");
                StringCompanionObject stringCompanionObject5 = StringCompanionObject.INSTANCE;
                String str5 = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.nextOwnerMask)}, 1));
                Intrinsics.checkNotNullExpressionValue(str5, "format(...)");
                sbAppend8.append(str5).append(DELIM_EOL);
                if (notecardAttachment.entry.creatorUUID != null) {
                    StringBuilder sbAppend9 = sb.append("\t\t").append("creator_id").append("\t");
                    UUID uuid3 = notecardAttachment.entry.creatorUUID;
                    Intrinsics.checkNotNull(uuid3);
                    sbAppend9.append(uuid3.toString()).append(DELIM_EOL);
                }
                if (notecardAttachment.entry.ownerUUID != null) {
                    StringBuilder sbAppend10 = sb.append("\t\t").append("owner_id").append("\t");
                    UUID uuid4 = notecardAttachment.entry.ownerUUID;
                    Intrinsics.checkNotNull(uuid4);
                    sbAppend10.append(uuid4.toString()).append(DELIM_EOL);
                }
                if (notecardAttachment.entry.lastOwnerUUID != null) {
                    StringBuilder sbAppend11 = sb.append("\t\t").append("last_owner_id").append("\t");
                    UUID uuid5 = notecardAttachment.entry.lastOwnerUUID;
                    Intrinsics.checkNotNull(uuid5);
                    sbAppend11.append(uuid5.toString()).append(DELIM_EOL);
                }
                if (notecardAttachment.entry.groupUUID != null) {
                    StringBuilder sbAppend12 = sb.append("\t\t").append("group_id").append("\t");
                    UUID uuid6 = notecardAttachment.entry.groupUUID;
                    Intrinsics.checkNotNull(uuid6);
                    sbAppend12.append(uuid6.toString()).append(DELIM_EOL);
                }
                sb.append("\t").append("}\n");
                if (notecardAttachment.entry.assetUUID != null) {
                    StringBuilder sbAppend13 = sb.append("\t\t").append("asset_id").append("\t");
                    UUID uuid7 = notecardAttachment.entry.assetUUID;
                    Intrinsics.checkNotNull(uuid7);
                    sbAppend13.append(uuid7.toString()).append(DELIM_EOL);
                }
                sb.append("\t\t").append("type").append("\t").append(SLAssetType.INSTANCE.getByType(notecardAttachment.entry.assetType).getStringCode()).append(DELIM_EOL);
                sb.append("\t\t").append("inv_type").append("\t").append(SLInventoryType.INSTANCE.getByType(notecardAttachment.entry.invType).getStringCode()).append(DELIM_EOL);
                StringBuilder sbAppend14 = sb.append("\t\t").append("flags").append("\t");
                StringCompanionObject stringCompanionObject6 = StringCompanionObject.INSTANCE;
                String str6 = String.format("%08x", Arrays.copyOf(new Object[]{Integer.valueOf(notecardAttachment.entry.flags)}, 1));
                Intrinsics.checkNotNullExpressionValue(str6, "format(...)");
                sbAppend14.append(str6).append(DELIM_EOL);
                sb.append("\t").append("sale_info").append("\t0\n");
                sb.append("\t").append("{\n");
                sb.append("\t\t").append("sale_type").append("\t").append(SLSaleType.INSTANCE.getByType(notecardAttachment.entry.saleType).getStringCode()).append(DELIM_EOL);
                sb.append("\t\t").append("sale_price").append("\t").append(notecardAttachment.entry.salePrice).append(DELIM_EOL);
                sb.append("\t").append("}\n");
                sb.append("\t\t").append("name").append("\t").append(notecardAttachment.entry.name).append("|\n");
                sb.append("\t\t").append("desc").append("\t").append(notecardAttachment.entry.description).append("|\n");
                sb.append("\t\t").append("creation_date").append("\t").append(notecardAttachment.entry.creationDate).append(DELIM_EOL);
                sb.append("\t}\n");
                sb.append("}\n");
            }
            sb.append("}\n");
            {
                StringBuilder sbAppend15 = sb.append("Text length ");
                String str7 = this.notecardText;
                Charset charsetForName = Charset.forName("UTF-8");
                Intrinsics.checkNotNullExpressionValue(charsetForName, "forName(...)");
                byte[] bytes = str7.getBytes(charsetForName);
                Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                sbAppend15.append(bytes.length).append(DELIM_EOL);
                sb.append(this.notecardText);
            }
            sb.append("}\n");
        }
        return SLMessage.INSTANCE.stringToVariableUTF(sb.toString());
    }

    public final SpannableStringBuilder toSpannableString(boolean z, OnAttachmentClickListener onAttachmentClickListener) {
        Object attachmentClickableSpan;
        String readableTextForLink;
        int i = 0;
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        if (this.isScript) {
            spannableStringBuilder.append((CharSequence) this.notecardText);
            return spannableStringBuilder;
        }
        while (i < this.notecardText.length()) {
            int indexOf = KtTextDefaults.indexOf$default((CharSequence) this.notecardText, (char) 56256, i, false, 4, (Object) null);
            if (indexOf < 0) {
                indexOf = this.notecardText.length();
            }
            String strSubstring = this.notecardText.substring(i, indexOf);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            spannableStringBuilder.append((CharSequence) strSubstring);
            if (indexOf < this.notecardText.length()) {
                int i2 = indexOf + 1;
                if (i2 >= this.notecardText.length()) {
                    break;
                }
                SLInventoryEntry findAttachmentByCode = findAttachmentByCode(this.notecardText.charAt(i2) - Utf8.LOG_SURROGATE_HEADER);
                if (findAttachmentByCode != null) {
                    if (z) {
                        attachmentClickableSpan = new AttachmentSpan(findAttachmentByCode);
                        readableTextForLink = "⟹";
                    } else {
                        attachmentClickableSpan = new AttachmentClickableSpan(findAttachmentByCode, onAttachmentClickListener);
                        readableTextForLink = findAttachmentByCode.getReadableTextForLink();
                    }
                    int length = spannableStringBuilder.length();
                    spannableStringBuilder.append((CharSequence) readableTextForLink);
                    spannableStringBuilder.setSpan(attachmentClickableSpan, length, spannableStringBuilder.length(), 33);
                }
                i = i2 + 1;
            } else {
                i = indexOf;
            }
        }
        return spannableStringBuilder;
    }

    /* JADX INFO: compiled from: SLNotecard.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLNotecard$Companion;", "", "()V", "DELIM_ANY", "", "DELIM_EOL", "createSingleEditableAttachment", "Landroid/text/Spanned;", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Spanned createSingleEditableAttachment(SLInventoryEntry inventoryEntry) {
            Intrinsics.checkNotNullParameter(inventoryEntry, "inventoryEntry");
            SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
            spannableStringBuilder.append((CharSequence) "⟹");
            spannableStringBuilder.setSpan(new AttachmentSpan(inventoryEntry), 0, spannableStringBuilder.length(), 33);
            return spannableStringBuilder;
        }
    }
}
