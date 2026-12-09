import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.lumiyaviewer.lumiya.render.animesh.ControlAvatar;
import com.lumiyaviewer.lumiya.render.avatar.AnimationSkeletonData;
import com.lumiyaviewer.lumiya.render.avatar.AvatarSkeleton;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAttachmentPoint;
import com.lumiyaviewer.lumiya.slproto.mesh.MeshJointTranslations;

/** Diagnostic: dump every attachment-point matrix of a neutral bind-pose skeleton. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AttachMatrixProbe {
    @Test
    public void dump() {
        AvatarSkeleton skel = new AvatarSkeleton(
                ControlAvatar.defaultShapeParams(), new MeshJointTranslations(), false);
        skel.UpdateGlobalPositions(new AnimationSkeletonData());
        for (int i = 0; i < 56; i++) {
            SLAttachmentPoint p = SLAttachmentPoint.attachmentPoints[i];
            float[] m = skel.getAttachmentMatrix$app_debug(i);
            if (p == null) {
                System.out.println("PROBE " + i + " <no point def>");
                continue;
            }
            if (m == null) {
                System.out.println("PROBE " + i + " " + p.getName() + " bone=" + p.getBone() + " <null matrix>");
                continue;
            }
            float len = (float) Math.sqrt(m[12] * m[12] + m[13] * m[13] + m[14] * m[14]);
            System.out.println("PROBE " + i + " " + p.getName() + " bone=" + p.getBone()
                    + " t=(" + m[12] + "," + m[13] + "," + m[14] + ") |t|=" + len
                    + " diag=(" + m[0] + "," + m[5] + "," + m[10] + ")");
        }
    }
}
