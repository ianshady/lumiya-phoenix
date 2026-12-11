#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-97.txt)
for T in VoiceDerivationTest VoiceDiagMilestoneTest VoiceParityTest LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest TeMaterialIDParseTest MaterialApplicationTest MaterialSpecularDropTest MaterialDeliveryTest MediaPhase1Test MediaPhase2Test; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-97 -cp "$CP" org.junit.runner.JUnitCore $T > $T-97.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-97.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-97 -cp "$CP" C31InternTest > C31InternTest-97.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-97.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-97 -cp "$CP" FacingFlipHarness > FacingFlipHarness-97.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-97.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-97.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-97.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-97.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-97.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-97.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-97.log)"
$JDK/java -cp "$CP" MaterialsToggleSettingsTest > MaterialsToggleSettingsTest-97.log 2>&1
echo "== MaterialsToggleSettingsTest exit:$? : $(tail -1 MaterialsToggleSettingsTest-97.log)"
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-97.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-97.log)"
$JDK/java -cp "$CP" MaterialShaderStageTest > MaterialShaderStageTest-97.log 2>&1
echo "== MaterialShaderStageTest exit:$? : $(tail -1 MaterialShaderStageTest-97.log)"
$JDK/java -cp "$CP" ShaderCompileGateTest > ShaderCompileGateTest-97.log 2>&1
echo "== ShaderCompileGateTest exit:$? : $(tail -1 ShaderCompileGateTest-97.log)"
$JDK/java -cp "$CP" GpuTierPrecedenceTest > GpuTierPrecedenceTest-97.log 2>&1
echo "== GpuTierPrecedenceTest exit:$? : $(tail -1 GpuTierPrecedenceTest-97.log)"
