#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-build46-release-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-56.txt)
for T in AnimatedClassificationStabilityTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-56 -cp "$CP" org.junit.runner.JUnitCore $T > $T-56.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-56.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-56 -cp "$CP" C31InternTest > C31InternTest-56.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-56.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-56 -cp "$CP" FacingFlipHarness > FacingFlipHarness-56.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-56.log)"
