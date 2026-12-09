import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;

/** Diagnostic: attachment matrices at CONSTRUCTOR state (no UpdateGlobalPositions). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AttachMatrixProbe2 {
    @Test
    public void dump() {
        AvatarSkeleton skel = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        // NO UpdateGlobalPositions call: read constructor state.
        for (int i = 0; i < 56; i++) {
            SLAttachmentPoint p = SLAttachmentPoint.attachmentPoints[i];
            float[] m = skel.getAttachmentMatrix$app_debug(i);
            if (p == null || m == null) {
                continue;
            }
            System.out.println("CTOR " + i + " " + p.getName()
                    + " t=(" + m[12] + "," + m[13] + "," + m[14] + ")"
                    + " diag=(" + m[0] + "," + m[5] + "," + m[10] + ")");
        }
    }
}
