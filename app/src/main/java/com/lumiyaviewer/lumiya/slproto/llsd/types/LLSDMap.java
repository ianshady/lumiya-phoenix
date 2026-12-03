package com.lumiyaviewer.lumiya.slproto.llsd.types;

import androidx.exifinterface.media.ExifInterface;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.google.vr.cardboard.VrSettingsProviderContract;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDInvalidKeyException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNodeFactory;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDSerialized;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDValueTypeException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDXMLException;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Typography;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

/* JADX INFO: compiled from: LLSDMap.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0010&\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\"B\u001b\b\u0016\u0012\u0012\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00010\u0003¢\u0006\u0002\u0010\u0005B\u000f\b\u0016\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bB\u001b\b\u0016\u0012\u0012\u0010\t\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u000b0\n\"\u00020\u000b¢\u0006\u0002\u0010\fJ\u0010\u0010\u000f\u001a\u00020\u00012\u0006\u0010\u0010\u001a\u00020\u0004H\u0016J\u0018\u0010\u0011\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00010\u00130\u0012J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0010\u001a\u00020\u0004H\u0016J\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J#\u0010\u001a\u001a\u0002H\u001b\"\u0004\b\u0000\u0010\u001b2\u000e\u0010\u001c\u001a\n\u0012\u0006\b\u0001\u0012\u0002H\u001b0\u001dH\u0016¢\u0006\u0002\u0010\u001eJ\u0010\u0010\u001f\u001a\u00020\u00172\u0006\u0010 \u001a\u00020!H\u0016R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00010\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDMap;", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "map", "", "", "(Ljava/util/Map;)V", "xmlPullParser", "Lorg/xmlpull/v1/XmlPullParser;", "(Lorg/xmlpull/v1/XmlPullParser;)V", "lsdMapEntryArr", "", "Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDMap$LLSDMapEntry;", "([Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDMap$LLSDMapEntry;)V", "items", "Lcom/google/common/collect/ImmutableMap;", "byKey", "str", "entrySet", "", "", "keyExists", "", "toBinary", "", "dataOutputStream", "Ljava/io/DataOutputStream;", "toObject", ExifInterface.GPS_DIRECTION_TRUE, "cls", "Ljava/lang/Class;", "(Ljava/lang/Class;)Ljava/lang/Object;", "toXML", "xmlSerializer", "Lorg/xmlpull/v1/XmlSerializer;", "LLSDMapEntry", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LLSDMap extends LLSDNode {
    private final ImmutableMap<String, LLSDNode> items;

    /* JADX INFO: compiled from: LLSDMap.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/llsd/types/LLSDMap$LLSDMapEntry;", "", "key", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;)V", "getKey", "()Ljava/lang/String;", "getValue", "()Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class LLSDMapEntry {
        private final String key;
        private final LLSDNode value;

        public LLSDMapEntry(String key, LLSDNode value) {
            Intrinsics.checkNotNullParameter(key, "key");
            Intrinsics.checkNotNullParameter(value, "value");
            this.key = key;
            this.value = value;
        }

        public final String getKey() {
            return this.key;
        }

        public final LLSDNode getValue() {
            return this.value;
        }
    }

    public LLSDMap(Map<String, ? extends LLSDNode> map) {
        Intrinsics.checkNotNullParameter(map, "map");
        ImmutableMap<String, LLSDNode> immutableMapCopyOf = ImmutableMap.copyOf((Map) map);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        this.items = immutableMapCopyOf;
    }

    public LLSDMap(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException, LLSDXMLException {
        Intrinsics.checkNotNullParameter(xmlPullParser, "xmlPullParser");
        HashMap hashMap = new HashMap();
        while (xmlPullParser.nextTag() != 3) {
            xmlPullParser.require(2, null, "key");
            String nextText = xmlPullParser.nextText();
            Intrinsics.checkNotNullExpressionValue(nextText, "nextText(...)");
            xmlPullParser.nextTag();
            hashMap.put(nextText, LLSDNodeFactory.parseNode(xmlPullParser));
        }
        ImmutableMap<String, LLSDNode> immutableMapCopyOf = ImmutableMap.copyOf((Map) hashMap);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        this.items = immutableMapCopyOf;
    }

    public LLSDMap(LLSDMapEntry... lsdMapEntryArr) {
        Intrinsics.checkNotNullParameter(lsdMapEntryArr, "lsdMapEntryArr");
        HashMap hashMap = new HashMap(lsdMapEntryArr.length);
        for (LLSDMapEntry llsdMapEntry : lsdMapEntryArr) {
            hashMap.put(llsdMapEntry.getKey(), llsdMapEntry.getValue());
        }
        ImmutableMap<String, LLSDNode> immutableMapCopyOf = ImmutableMap.copyOf((Map) hashMap);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        this.items = immutableMapCopyOf;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public LLSDNode byKey(String str) throws LLSDInvalidKeyException {
        Intrinsics.checkNotNullParameter(str, "str");
        LLSDNode lsdNode = this.items.get(str);
        if (lsdNode != null) {
            return lsdNode;
        }
        throw new LLSDInvalidKeyException("Map key not found, requested \"" + str + Typography.quote);
    }

    public final Set<Map.Entry<String, LLSDNode>> entrySet() {
        Set<Map.Entry<String, LLSDNode>> setEntrySet = this.items.entrySet();
        Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
        return setEntrySet;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public boolean keyExists(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        return this.items.containsKey(str);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toBinary(DataOutputStream dataOutputStream) throws IOException {
        Intrinsics.checkNotNullParameter(dataOutputStream, "dataOutputStream");
        dataOutputStream.writeByte(123);
        Set setEntrySet = this.items.entrySet();
        Intrinsics.checkNotNullExpressionValue(setEntrySet, "<get-entries>(...)");
        ImmutableSet entrySet = (ImmutableSet) setEntrySet;
        dataOutputStream.writeInt(entrySet.size());
        UnmodifiableIterator it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            dataOutputStream.writeByte(107);
            byte[] stringToVariableUTF = SLMessage.INSTANCE.stringToVariableUTF((String) entry.getKey());
            dataOutputStream.writeInt(stringToVariableUTF.length);
            dataOutputStream.write(stringToVariableUTF);
            ((LLSDNode) entry.getValue()).toBinary(dataOutputStream);
        }
        dataOutputStream.writeByte(125);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public <T> T toObject(Class<? extends T> cls) throws LLSDException {
        String str;
        String str2 = "";
        Intrinsics.checkNotNullParameter(cls, "cls");
        Exception eShared = null;
        Exception e2Shared = null;
        try {
            T tNewInstance = cls.newInstance();
            Field[] declaredFields = cls.getDeclaredFields();
            Intrinsics.checkNotNullExpressionValue(declaredFields, "getDeclaredFields(...)");
            int length = declaredFields.length;
            int i = 0;
            while (i < length) {
                Field field = declaredFields[i];
                LLSDSerialized annotation = (LLSDSerialized) field.getAnnotation(LLSDSerialized.class);
                if (annotation == null) {
                    str = str2;
                } else {
                    String name = annotation.name();
                    if (Strings.isNullOrEmpty(name)) {
                        String name2 = field.getName();
                        Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                        name = name2;
                    }
                    Class<?> type = field.getType();
                    Intrinsics.checkNotNullExpressionValue(type, "getType(...)");
                    if (keyExists(name)) {
                        LLSDNode byKey = byKey(name);
                        field.setAccessible(true);
                        if (Intrinsics.areEqual(type, Boolean.TYPE)) {
                            field.setBoolean(tNewInstance, byKey.asBoolean());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, Integer.TYPE)) {
                            field.setInt(tNewInstance, byKey.asInt());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, Double.TYPE)) {
                            field.setDouble(tNewInstance, byKey.asDouble());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, Long.TYPE)) {
                            field.setLong(tNewInstance, byKey.asLong());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, String.class)) {
                            field.set(tNewInstance, byKey.asString());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, UUID.class)) {
                            field.set(tNewInstance, byKey.asUUID());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, URI.class)) {
                            field.set(tNewInstance, byKey.asURI());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, Date.class)) {
                            field.set(tNewInstance, byKey.asDate());
                            str = str2;
                        } else if (Intrinsics.areEqual(type, byte[].class)) {
                            field.set(tNewInstance, byKey.asBinary());
                            str = str2;
                        } else if (type.isAssignableFrom(List.class)) {
                            Type genericType = field.getGenericType();
                            if (!(genericType instanceof ParameterizedType)) {
                                String name3 = type.getName();
                                Intrinsics.checkNotNullExpressionValue(name3, "getName(...)");
                                throw new LLSDValueTypeException(name3, byKey);
                            }
                            Type[] actualTypeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
                            if (actualTypeArguments.length != 1) {
                                String name4 = type.getName();
                                Intrinsics.checkNotNullExpressionValue(name4, "getName(...)");
                                throw new LLSDValueTypeException(name4, byKey);
                            }
                            Type type2 = actualTypeArguments[0];
                            if (type2 instanceof WildcardType) {
                                Type[] upperBounds = ((WildcardType) type2).getUpperBounds();
                                if (upperBounds.length == 1) {
                                    type2 = upperBounds[0];
                                }
                            }
                            if (!(type2 instanceof Class)) {
                                String name5 = type.getName();
                                Intrinsics.checkNotNullExpressionValue(name5, "getName(...)");
                                throw new LLSDValueTypeException(name5, byKey);
                            }
                            int count = byKey.getCount();
                            ArrayList arrayList = new ArrayList(count);
                            str = str2;
                            int i2 = 0;
                            while (i2 < count) {
                                int count2 = count;
                                {
                                    arrayList.add(byKey.byIndex(i2).toObject((Class) type2));
                                    i2++;
                                    count = count2;
                                }
                            }
                            field.set(tNewInstance, arrayList);
                        } else {
                            str = str2;
                        }
                    } else {
                        str = str2;
                    }
                }
                i++;
                str2 = str;
            }
            return tNewInstance;
        } catch (IllegalAccessException e3) {
            String message = e3.getMessage();
            if (message == null) {
                message = str2;
            }
            throw new LLSDException(message);
        } catch (InstantiationException e4) {
            String message = e4.getMessage();
            if (message == null) {
                message = str2;
            }
            throw new LLSDException(message);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode
    public void toXML(XmlSerializer xmlSerializer) throws IOException {
        Intrinsics.checkNotNullParameter(xmlSerializer, "xmlSerializer");
        xmlSerializer.startTag("", "map");
        UnmodifiableIterator it = ((ImmutableSet) this.items.entrySet()).iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            xmlSerializer.startTag("", "key");
            xmlSerializer.text((String) entry.getKey());
            xmlSerializer.endTag("", "key");
            ((LLSDNode) entry.getValue()).toXML(xmlSerializer);
        }
        xmlSerializer.endTag("", "map");
    }
}
