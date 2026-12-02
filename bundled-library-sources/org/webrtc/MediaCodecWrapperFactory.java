package org.webrtc;

import java.io.IOException;

/* JADX INFO: loaded from: classes22.dex */
interface MediaCodecWrapperFactory {
    MediaCodecWrapper createByCodecName(String str) throws IOException;
}
