#!/bin/bash
# Build 36 asset-complete ("shape") rig: the asset-dependent
# gate classes, mirroring the unified-line u*shape runs.
# BUILD 46: AnimeshDrawLivenessTest joins them -- its skeleton
# build needs the real avatar asset set.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-175shape.txt)
for T in Build962SeamsTest Build961SeamsTest Build960SeamsTest Build959SeamsTest Build958SeamsTest Build957SeamsTest Build956SeamsTest Build955SeamsTest Build954SeamsTest Build953SeamsTest Build952SeamsTest Build951SeamsTest Build950SeamsTest Build949SeamsTest Build948SeamsTest Build947SeamsTest Build946SeamsTest Build945SeamsTest Build944SeamsTest Build943SeamsTest Build942SeamsTest Build941SeamsTest com.lumiyaviewer.lumiya.slproto.modules.ParticleFollowRigTest Build940SeamsTest Build939SeamsTest Build938SeamsTest Build937SeamsTest Build936SeamsTest Build935SeamsTest Build934SeamsTest Build933SeamsTest Build932SeamsTest Build931SeamsTest Build930SeamsTest Build929SeamsTest Build928SeamsTest Build927SeamsTest Build926SeamsTest Build925SeamsTest Build924SeamsTest Build923SeamsTest Build922SeamsTest Build921SeamsTest Build920SeamsTest Build918SeamsTest Build917SeamsTest Build916SeamsTest Build915SeamsTest Build914SeamsTest Build913SeamsTest Build912SeamsTest Build910SeamsTest Build99SeamsTest Build98SeamsTest Build97SeamsTest Build96SeamsTest Build95SeamsTest Build94SeamsTest Build93SeamsTest Build92SeamsTest TouchModelTest LockScaleSkeletonTest CavLateFoldTest SkeletonAtCreationTest PlacementTest PortPhase0Test AnimeshControlAvatarTest AnimeshDrawLivenessTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest CavObjWorldSubmitTest VoiceBridgeTest VoiceParityTest VoiceDerivationTest VoiceDataChannelAdoptionTest VoiceOfferShapeTest VoiceListenerEstablishTest CavCenterPointTest VoicePositionValuesTest MediaTeCarriedTest MediaInteractionTest VoiceIndicatorTest MaterialDeliveryTest MediaPhase1Test MediaPhase2Test MediaCaptureGateTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-175shape -cp "$CP" org.junit.runner.JUnitCore $T > $T-175shape.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-175shape.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-175shape.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-175shape.log)"
