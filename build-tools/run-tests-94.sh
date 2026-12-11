#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-94.txt)
for T in VoiceDiagMilestoneTest VoiceParityTest LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest TeMaterialIDParseTest MaterialApplicationTest MaterialSpecularDropTest MaterialDeliveryTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-94 -cp "$CP" org.junit.runner.JUnitCore $T > $T-94.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-94.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-94 -cp "$CP" C31InternTest > C31InternTest-94.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-94.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-94 -cp "$CP" FacingFlipHarness > FacingFlipHarness-94.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-94.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-94.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-94.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-94.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-94.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-94.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-94.log)"
$JDK/java -cp "$CP" MaterialsToggleSettingsTest > MaterialsToggleSettingsTest-94.log 2>&1
echo "== MaterialsToggleSettingsTest exit:$? : $(tail -1 MaterialsToggleSettingsTest-94.log)"
$JDK/java -cp "$CP" MaterialsDefaultTest > MaterialsDefaultTest-94.log 2>&1
echo "== MaterialsDefaultTest exit:$? : $(tail -1 MaterialsDefaultTest-94.log)"
$JDK/java -cp "$CP" MaterialShaderStageTest > MaterialShaderStageTest-94.log 2>&1
echo "== MaterialShaderStageTest exit:$? : $(tail -1 MaterialShaderStageTest-94.log)"
$JDK/java -cp "$CP" ShaderCompileGateTest > ShaderCompileGateTest-94.log 2>&1
echo "== ShaderCompileGateTest exit:$? : $(tail -1 ShaderCompileGateTest-94.log)"
$JDK/java -cp "$CP" GpuTierPrecedenceTest > GpuTierPrecedenceTest-94.log 2>&1
echo "== GpuTierPrecedenceTest exit:$? : $(tail -1 GpuTierPrecedenceTest-94.log)"
