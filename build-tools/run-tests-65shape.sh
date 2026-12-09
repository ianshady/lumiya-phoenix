#!/bin/bash
# Build 36 asset-complete ("shape") rig: the asset-dependent
# gate classes, mirroring the unified-line u*shape runs.
# BUILD 46: AnimeshDrawLivenessTest joins them -- its skeleton
# build needs the real avatar asset set.
cd $HOME/workspace/lumiya-build55-diag-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-65shape.txt)
for T in LockScaleSkeletonTest CavLateFoldTest CavSnapProbeTest CavEventProbeTest DrawRoutePartitionTest SkeletonAtCreationTest ReconciliationTest PlacementTest AnimeshControlAvatarTest AnimeshDrawLivenessTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-65 -cp "$CP" org.junit.runner.JUnitCore $T > $T-65shape.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-65shape.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
