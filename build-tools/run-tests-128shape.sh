#!/bin/bash
# Build 36 asset-complete ("shape") rig: the asset-dependent
# gate classes, mirroring the unified-line u*shape runs.
# BUILD 46: AnimeshDrawLivenessTest joins them -- its skeleton
# build needs the real avatar asset set.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-128shape.txt)
for T in Build923SeamsTest Build922SeamsTest Build921SeamsTest Build920SeamsTest Build918SeamsTest Build917SeamsTest Build916SeamsTest Build915SeamsTest Build914SeamsTest Build913SeamsTest Build912SeamsTest Build910SeamsTest Build99SeamsTest Build98SeamsTest Build97SeamsTest Build96SeamsTest Build95SeamsTest Build94SeamsTest Build93SeamsTest Build92SeamsTest TouchModelTest LockScaleSkeletonTest CavLateFoldTest SkeletonAtCreationTest PlacementTest PortPhase0Test AnimeshControlAvatarTest AnimeshDrawLivenessTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest CavObjWorldSubmitTest VoiceBridgeTest VoiceParityTest VoiceDerivationTest VoiceDataChannelAdoptionTest VoiceOfferShapeTest VoiceListenerEstablishTest CavCenterPointTest VoicePositionValuesTest MediaTeCarriedTest MediaInteractionTest VoiceIndicatorTest MaterialDeliveryTest MediaPhase1Test MediaPhase2Test MediaCaptureGateTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-128 -cp "$CP" org.junit.runner.JUnitCore $T > $T-128shape.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-128shape.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-128shape.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-128shape.log)"
