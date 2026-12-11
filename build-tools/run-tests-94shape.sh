#!/bin/bash
# Build 36 asset-complete ("shape") rig: the asset-dependent
# gate classes, mirroring the unified-line u*shape runs.
# BUILD 46: AnimeshDrawLivenessTest joins them -- its skeleton
# build needs the real avatar asset set.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-94shape.txt)
for T in LockScaleSkeletonTest CavLateFoldTest SkeletonAtCreationTest PlacementTest PortPhase0Test AnimeshControlAvatarTest AnimeshDrawLivenessTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest CavObjWorldSubmitTest VoiceBridgeTest VoiceParityTest VoiceDiagMilestoneTest CavCenterPointTest MaterialDeliveryTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-94 -cp "$CP" org.junit.runner.JUnitCore $T > $T-94shape.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-94shape.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-94shape.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-94shape.log)"
