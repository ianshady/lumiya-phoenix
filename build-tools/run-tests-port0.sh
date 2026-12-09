#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-port0.txt)
for T in LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-port0 -cp "$CP" org.junit.runner.JUnitCore $T > $T-port0.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-port0.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-port0 -cp "$CP" C31InternTest > C31InternTest-port0.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-port0.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-port0 -cp "$CP" FacingFlipHarness > FacingFlipHarness-port0.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-port0.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-port0.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-port0.log)"
