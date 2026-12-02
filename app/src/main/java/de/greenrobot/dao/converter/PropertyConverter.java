package de.greenrobot.dao.converter;

/* JADX INFO: loaded from: classes22.dex */
public interface PropertyConverter<P, D> {
    D convertToDatabaseValue(P p);

    P convertToEntityProperty(D d);
}
