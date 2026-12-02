package com.lumiyaviewer.lumiya.slproto;

import com.lumiyaviewer.lumiya.slproto.template.MessageTemplateParser;
import com.lumiyaviewer.lumiya.slproto.template.MessageTemplateSchema;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: DynamicMessageCatalog.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0006\u0010\r\u001a\u00020\u0004J\u0006\u0010\u000e\u001a\u00020\u000fJ\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0004J\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u0012\u001a\u00020\u0004J\u000e\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u0016J\u000e\u0010\u0017\u001a\u00020\u000f2\u0006\u0010\u0018\u001a\u00020\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/DynamicMessageCatalog;", "", "()V", "MAX_CACHE_SIZE", "", "idToSchemaMap", "", "Lcom/lumiyaviewer/lumiya/slproto/template/MessageTemplateSchema;", "isMasterCatalogLoaded", "", "nameToSchemaMap", "", "schemaCache", "cacheSize", "clearCache", "", "getDynamicMessage", "Lcom/lumiyaviewer/lumiya/slproto/DynamicSLMessage;", "messageID", "getSchema", "loadMasterCatalog", "inputStream", "Ljava/io/InputStream;", "registerTemplate", "schema", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class DynamicMessageCatalog {
    public static final DynamicMessageCatalog INSTANCE = new DynamicMessageCatalog();
    private static final int MAX_CACHE_SIZE = 1000;
    private static final Map<Integer, MessageTemplateSchema> idToSchemaMap;
    private static boolean isMasterCatalogLoaded;
    private static final Map<String, MessageTemplateSchema> nameToSchemaMap;
    private static final Map<Integer, MessageTemplateSchema> schemaCache;

    private DynamicMessageCatalog() {
    }

    static {
        Map<Integer, MessageTemplateSchema> mapSynchronizedMap = Collections.synchronizedMap(new LinkedHashMap<Integer, MessageTemplateSchema>() {
            @Override // java.util.LinkedHashMap
            protected boolean removeEldestEntry(Map.Entry<Integer, MessageTemplateSchema> eldest) {
                return size() > 1000;
            }
        });
        Intrinsics.checkNotNullExpressionValue(mapSynchronizedMap, "synchronizedMap(...)");
        schemaCache = mapSynchronizedMap;
        nameToSchemaMap = new HashMap();
        idToSchemaMap = new HashMap();
    }

    public final synchronized void loadMasterCatalog(InputStream inputStream) {
        Intrinsics.checkNotNullParameter(inputStream, "inputStream");
        if (isMasterCatalogLoaded) {
            return;
        }
        for (MessageTemplateSchema schema : MessageTemplateParser.parseStream(inputStream)) {
            nameToSchemaMap.put(schema.getName(), schema);
            idToSchemaMap.put(Integer.valueOf(schema.getMessageID()), schema);
        }
        isMasterCatalogLoaded = true;
    }

    public final synchronized void registerTemplate(MessageTemplateSchema schema) {
        Intrinsics.checkNotNullParameter(schema, "schema");
        nameToSchemaMap.put(schema.getName(), schema);
        idToSchemaMap.put(Integer.valueOf(schema.getMessageID()), schema);
        schemaCache.put(Integer.valueOf(schema.getMessageID()), schema);
    }

    public final DynamicSLMessage getDynamicMessage(int messageID) {
        MessageTemplateSchema schema = getSchema(messageID);
        if (schema == null) {
            return null;
        }
        return new DynamicSLMessage(schema);
    }

    public final MessageTemplateSchema getSchema(int messageID) {
        Object schema = schemaCache.get(Integer.valueOf(messageID));
        if (schema != null) {
            return (MessageTemplateSchema) schema;
        }
        synchronized (this) {
            MessageTemplateSchema messageTemplateSchema = idToSchemaMap.get(Integer.valueOf(messageID));
            if (messageTemplateSchema != null) {
                schemaCache.put(Integer.valueOf(messageID), messageTemplateSchema);
                return messageTemplateSchema;
            }
            Unit unit = Unit.INSTANCE;
            if (!isMasterCatalogLoaded) {
                synchronized (this) {
                    if (!isMasterCatalogLoaded) {
                        File refFile = new File("recovered/reference/message_template.msg");
                        if (refFile.exists()) {
                            try {
                            FileInputStream fileInputStream = new FileInputStream(refFile);
                            try {
                                FileInputStream it = fileInputStream;
                                INSTANCE.loadMasterCatalog(it);
                                Unit unit2 = Unit.INSTANCE;
                                CloseableKt.closeFinally(fileInputStream, null);
                                MessageTemplateSchema messageTemplateSchema2 = idToSchemaMap.get(Integer.valueOf(messageID));
                                if (messageTemplateSchema2 != null) {
                                    schemaCache.put(Integer.valueOf(messageID), messageTemplateSchema2);
                                    return messageTemplateSchema2;
                                }
                            } catch (Throwable th) {
                                try {
                                    throw th;
                                } catch (Throwable th2) {
                                    CloseableKt.closeFinally(fileInputStream, th);
                                    throw th2;
                                }
                            }
                            } catch (FileNotFoundException e) {
                            }
                        }
                    }
                    Unit unit3 = Unit.INSTANCE;
                }
            }
            return null;
        }
    }

    public final synchronized void clearCache() {
        schemaCache.clear();
    }

    public final int cacheSize() {
        return schemaCache.size();
    }
}
