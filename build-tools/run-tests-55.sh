#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-build45-release-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-55.txt)
for T in AnimatedClassificationStabilityTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-55 -cp "$CP" org.junit.runner.JUnitCore $T > $T-55.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-55.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-55 -cp "$CP" C31InternTest > C31InternTest-55.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-55.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-55 -cp "$CP" FacingFlipHarness > FacingFlipHarness-55.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-55.log)"
