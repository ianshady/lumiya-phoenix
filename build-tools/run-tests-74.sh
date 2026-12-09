#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-74.txt)
for T in LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-74 -cp "$CP" org.junit.runner.JUnitCore $T > $T-74.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-74.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-74 -cp "$CP" C31InternTest > C31InternTest-74.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-74.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-74 -cp "$CP" FacingFlipHarness > FacingFlipHarness-74.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-74.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-74.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-74.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-74.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-74.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-74.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-74.log)"
$JDK/java --add-opens java.base/java.io=ALL-UNNAMED -Djava.io.tmpdir=$PWD/rbtmp-74 -cp "$CP" org.junit.runner.JUnitCore DiagLogDownloadsTest > DiagLogDownloadsTest-74.log 2>&1
echo "== DiagLogDownloadsTest exit:$? : $(tail -3 DiagLogDownloadsTest-74.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
