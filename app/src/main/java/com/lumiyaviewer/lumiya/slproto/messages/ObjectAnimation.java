package com.lumiyaviewer.lumiya.slproto.messages;

import com.lumiyaviewer.lumiya.slproto.SLMessage;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

// ANIMESH (unified4): the ObjectAnimation message (message template:
// High 30, Trusted, Unencoded), the simulator's animation feed for
// animated objects. Absent from the original Lumiya entirely: unknown
// IDs fell to the dynamic catalog, which is inert in production, so
// the message was silently dropped. Structure mirrors AvatarAnimation
// (Sender + AnimationList) minus the avatar-only blocks.
//   Sender Single        { ID LLUUID }      -- the OBJECT's UUID
//   AnimationList Variable { AnimID LLUUID, AnimSequenceID S32 }
// Firestorm: process_object_animation (llviewermessage.cpp) stores the
// list into LLObjectSignaledAnimationMap[sender] and calls
// updateControlAvatar()/updateAnimations() on the object.
public class ObjectAnimation extends SLMessage {
    public final ArrayList<AnimationList> AnimationList_Fields = new ArrayList<>();
    public Sender Sender_Field = new Sender();

    public static class AnimationList {
        public UUID AnimID;
        public int AnimSequenceID;
    }

    public static class Sender {
        public UUID ID;
    }

    public ObjectAnimation() {
        setZeroCoded(false);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public int CalcPayloadSize() {
        return 16 + 1 + (this.AnimationList_Fields.size() * 20);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void Handle(SLMessageHandler messageHandler) {
        Intrinsics.checkNotNullParameter(messageHandler, "messageHandler");
        messageHandler.HandleObjectAnimation(this);
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void PackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        byteBuffer.put((byte) 30);
        packUUID(byteBuffer, this.Sender_Field.ID);
        byteBuffer.put((byte) this.AnimationList_Fields.size());
        for (AnimationList animationList : this.AnimationList_Fields) {
            packUUID(byteBuffer, animationList.AnimID);
            packInt(byteBuffer, animationList.AnimSequenceID);
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.SLMessage
    public void UnpackPayload(ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
        this.Sender_Field.ID = unpackUUID(byteBuffer);
        int i = byteBuffer.get() & 255;
        for (int i2 = 0; i2 < i; i2++) {
            AnimationList animationList = new AnimationList();
            animationList.AnimID = unpackUUID(byteBuffer);
            animationList.AnimSequenceID = unpackInt(byteBuffer);
            this.AnimationList_Fields.add(animationList);
        }
    }
}
