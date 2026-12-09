#!/bin/bash
# Build 36 asset-complete ("shape") rig: the four asset-dependent
# gate classes, mirroring the unified-line u*shape runs.
cd $HOME/workspace/lumiya-build38-release-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-48shape.txt)
for T in AnimeshControlAvatarTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-48 -cp "$CP" org.junit.runner.JUnitCore $T > $T-48shape.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-48shape.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
