#!/bin/bash
# Build 9.86 harness board. Runs each gate class with JUnitCore on the
# build-211 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-211.txt)
mkdir -p rbtmp-211
for T in Build990SeamsTest Build989SeamsTest Build988SeamsTest Build987SeamsTest Build986SeamsTest Build985SeamsTest Build984SeamsTest Build983SeamsTest Build982SeamsTest Build981SeamsTest Build980SeamsTest Build979SeamsTest Build977AlphaSeamsTest Build977GlowSeamsTest Build977SeamsTest Build976SeamsTest Build975SeamsTest Build974SeamsTest Build973SeamsTest Build971SeamsTest Build970SeamsTest Build969SeamsTest com.lumiyaviewer.lumiya.ui.settings.Build968PrivacyFriendsTest Build967WindlightTest com.lumiyaviewer.lumiya.ui.settings.Build967PrivacyTest Build966EnvironmentTest Build965SeamsTest Build965EnvironmentTest Build964SeamsTest Build963SeamsTest Build962SeamsTest Build961SeamsTest Build960SeamsTest Build959SeamsTest Build958SeamsTest Build957SeamsTest Build956SeamsTest Build955SeamsTest Build954SeamsTest Build953SeamsTest Build952SeamsTest Build951SeamsTest Build950SeamsTest Build949SeamsTest Build948SeamsTest Build947SeamsTest Build946SeamsTest Build945SeamsTest Build944SeamsTest Build943SeamsTest Build942SeamsTest Build941SeamsTest com.lumiyaviewer.lumiya.slproto.modules.ParticleFollowRigTest Build940SeamsTest Build939SeamsTest Build938SeamsTest Build937SeamsTest Build936SeamsTest Build935SeamsTest Build934SeamsTest Build933SeamsTest Build932SeamsTest Build931SeamsTest Build930SeamsTest Build929SeamsTest Build928SeamsTest Build927SeamsTest Build926SeamsTest Build925SeamsTest Build924SeamsTest Build923SeamsTest Build922SeamsTest Build921SeamsTest Build920SeamsTest Build918SeamsTest Build917SeamsTest Build916SeamsTest Build915SeamsTest Build914SeamsTest Build913SeamsTest Build912SeamsTest Build910SeamsTest Build99SeamsTest Build98SeamsTest Build97SeamsTest Build96SeamsTest Build95SeamsTest Build94SeamsTest Build93SeamsTest Build92SeamsTest TouchModelTest VoicePositionValuesTest MediaTeCarriedTest MediaInteractionTest VoiceIndicatorTest VoiceDerivationTest VoiceDataChannelAdoptionTest VoiceOfferShapeTest VoiceListenerEstablishTest VoiceParityTest LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest TeMaterialIDParseTest MaterialApplicationTest MaterialSpecularDropTest MaterialDeliveryTest MediaPhase1Test MediaPhase2Test MediaCaptureGateTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-211 -cp "$CP" org.junit.runner.JUnitCore $T > $T-211.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-211.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-211 -cp "$CP" C31InternTest > C31InternTest-211.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-211.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-211 -cp "$CP" FacingFlipHarness > FacingFlipHarness-211.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-211.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-211.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-211.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-211.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-211.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-211.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-211.log)"
$JDK/java -cp "$CP" MaterialsToggleSettingsTest > MaterialsToggleSettingsTest-211.log 2>&1
echo "== MaterialsToggleSettingsTest exit:$? : $(tail -1 MaterialsToggleSettingsTest-211.log)"
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-211.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-211.log)"
$JDK/java -cp "$CP" MaterialShaderStageTest > MaterialShaderStageTest-211.log 2>&1
echo "== MaterialShaderStageTest exit:$? : $(tail -1 MaterialShaderStageTest-211.log)"
$JDK/java -cp "$CP" ShaderCompileGateTest > ShaderCompileGateTest-211.log 2>&1
echo "== ShaderCompileGateTest exit:$? : $(tail -1 ShaderCompileGateTest-211.log)"
$JDK/java -cp "$CP" GpuTierPrecedenceTest > GpuTierPrecedenceTest-211.log 2>&1
echo "== GpuTierPrecedenceTest exit:$? : $(tail -1 GpuTierPrecedenceTest-211.log)"
