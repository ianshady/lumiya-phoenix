package com.google.vr.sdk.base.testing.sensors;

import android.hardware.SensorEvent;

/* JADX INFO: loaded from: classes12.dex */
public class SensorEventAndTime {
    public SensorEvent event;
    public long timeNs;

    public SensorEventAndTime(SensorEvent sensorEvent, long timeNs) {
        this.event = sensorEvent;
        this.timeNs = timeNs;
    }
}
