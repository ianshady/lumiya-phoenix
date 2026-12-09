#!/bin/bash
# Build 36 harness board. Runs each gate class with JUnitCore on the
# build-36 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-build36/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-36.txt)
for T in LaunchTest LeakTest WhatsNewTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-36 -cp "$CP" org.junit.runner.JUnitCore $T > $T-36.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-36.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-36 -cp "$CP" C31InternTest > C31InternTest-36.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-36.log | head -1)"
