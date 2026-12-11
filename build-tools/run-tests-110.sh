#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-110.txt)
for T in Build95SeamsTest Build94SeamsTest Build93SeamsTest Build92SeamsTest TouchModelTest VoicePositionValuesTest MediaTeCarriedTest MediaInteractionTest VoiceIndicatorTest VoiceDerivationTest VoiceDiagMilestoneTest VoiceDataChannelAdoptionTest VoiceOfferShapeTest VoiceListenerEstablishTest VoiceParityTest LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest TeMaterialIDParseTest MaterialApplicationTest MaterialSpecularDropTest MaterialDeliveryTest MediaPhase1Test MediaPhase2Test MediaCaptureGateTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-110 -cp "$CP" org.junit.runner.JUnitCore $T > $T-110.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-110.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-110 -cp "$CP" C31InternTest > C31InternTest-110.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-110.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-110 -cp "$CP" FacingFlipHarness > FacingFlipHarness-110.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-110.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-110.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-110.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-110.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-110.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-110.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-110.log)"
$JDK/java -cp "$CP" MaterialsToggleSettingsTest > MaterialsToggleSettingsTest-110.log 2>&1
echo "== MaterialsToggleSettingsTest exit:$? : $(tail -1 MaterialsToggleSettingsTest-110.log)"
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-110.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-110.log)"
$JDK/java -cp "$CP" MaterialShaderStageTest > MaterialShaderStageTest-110.log 2>&1
echo "== MaterialShaderStageTest exit:$? : $(tail -1 MaterialShaderStageTest-110.log)"
$JDK/java -cp "$CP" ShaderCompileGateTest > ShaderCompileGateTest-110.log 2>&1
echo "== ShaderCompileGateTest exit:$? : $(tail -1 ShaderCompileGateTest-110.log)"
$JDK/java -cp "$CP" GpuTierPrecedenceTest > GpuTierPrecedenceTest-110.log 2>&1
echo "== GpuTierPrecedenceTest exit:$? : $(tail -1 GpuTierPrecedenceTest-110.log)"
