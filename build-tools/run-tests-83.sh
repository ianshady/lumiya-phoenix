#!/bin/bash
# Build 39 harness board. Runs each gate class with JUnitCore on the
# build-40 classes; C31InternTest is a main-method check.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
CP=$(cat robo-cp-83.txt)
for T in LockScaleAdmissionTest AnimatedClassificationStabilityTest LiveClassificationTest LaunchTest LeakTest WhatsNewTest TextureRefreshTest CameraOffsetTest SoundClassGateTest AnimeshControlAvatarTest OverrideProvenanceTest VaoLayoutGuardTest FaceMaterialMaskTest Unified2FeaturesTest WingDeltaHarnessTest ShapeAnimCompositionHarnessTest BlendUnitDisciplineTest WornMaterialUnpackerTest WorldViewTest TeMaterialIDParseTest MaterialApplicationTest MaterialSpecularDropTest; do
  $JDK/java -Djava.io.tmpdir=$PWD/rbtmp-83 -cp "$CP" org.junit.runner.JUnitCore $T > $T-83.log 2>&1
  echo "== $T exit:$? : $(tail -3 $T-83.log | grep -E 'OK|FAILURES|Tests run' | head -1)"
done
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-83 -cp "$CP" C31InternTest > C31InternTest-83.log 2>&1
echo "== C31InternTest exit:$? : $(tail -2 C31InternTest-83.log | head -1)"
$JDK/java -Djava.io.tmpdir=$PWD/rbtmp-83 -cp "$CP" FacingFlipHarness > FacingFlipHarness-83.log 2>&1
echo "== FacingFlipHarness exit:$? : $(tail -1 FacingFlipHarness-83.log)"
$JDK/java -Djava.library.path=$PWD/hostlib -cp "$CP" OpenJPEGFormatTest > OpenJPEGFormatTest-83.log 2>&1
echo "== OpenJPEGFormatTest exit:$? : $(tail -1 OpenJPEGFormatTest-83.log)"
$JDK/java -cp "$CP" GlPerfControlsTest > GlPerfControlsTest-83.log 2>&1
echo "== GlPerfControlsTest exit:$? : $(tail -1 GlPerfControlsTest-83.log)"
$JDK/java -cp "$CP" TextScaleCompensationTest > TextScaleCompensationTest-83.log 2>&1
echo "== TextScaleCompensationTest exit:$? : $(tail -1 TextScaleCompensationTest-83.log)"
$JDK/java -cp "$CP" MaterialsToggleSettingsTest > MaterialsToggleSettingsTest-83.log 2>&1
echo "== MaterialsToggleSettingsTest exit:$? : $(tail -1 MaterialsToggleSettingsTest-83.log)"
$JDK/java -cp "$CP" MaterialShaderStageTest > MaterialShaderStageTest-83.log 2>&1
echo "== MaterialShaderStageTest exit:$? : $(tail -1 MaterialShaderStageTest-83.log)"
$JDK/java -cp "$CP" ShaderCompileGateTest > ShaderCompileGateTest-83.log 2>&1
echo "== ShaderCompileGateTest exit:$? : $(tail -1 ShaderCompileGateTest-83.log)"
$JDK/java -cp "$CP" GpuTierPrecedenceTest > GpuTierPrecedenceTest-83.log 2>&1
echo "== GpuTierPrecedenceTest exit:$? : $(tail -1 GpuTierPrecedenceTest-83.log)"
