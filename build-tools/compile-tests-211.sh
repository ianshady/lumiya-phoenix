#!/bin/bash
# Build 9.86 (series 211): compile the gate test sources into testclasses-211.
# Source selection mirrors the build-37/38 boards: most classes from
# lumiya-rebuild-work/robo/{src,tests}; Unified2FeaturesTest,
# C31InternTest and ShapeAnimCompositionHarnessTest from the newer
# unified12 build-tools copies (per build-38 notes); the animesh,
# sound and what's-new tests from this tree's build-tools.
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
W=$HOME/workspace/lumiya-rebuild-work
U12=$HOME/workspace/lumiya-unified12-build/build-tools
CP=$(cat robo-cp-211.txt)
rm -rf testclasses-211; mkdir -p testclasses-211
$JDK/javac -encoding UTF-8 -proc:none -cp "$CP" -d testclasses-211 \
  CredentialMigrateHelper.java Build990SeamsTest.java Build989SeamsTest.java Build988SeamsTest.java Build987SeamsTest.java Build986SeamsTest.java Build985SeamsTest.java Build984SeamsTest.java Build983SeamsTest.java Build982SeamsTest.java Build981SeamsTest.java Build980SeamsTest.java Build979SeamsTest.java Build977AlphaSeamsTest.java Build977GlowSeamsTest.java Build977SeamsTest.java Build976SeamsTest.java Build975SeamsTest.java Build974SeamsTest.java Build973SeamsTest.java Build971SeamsTest.java Build970SeamsTest.java Build969SeamsTest.java Build968PrivacyFriendsTest.java Build967WindlightTest.java Build967PrivacyTest.java Build966EnvironmentTest.java Build965SeamsTest.java Build965EnvironmentTest.java Build964SeamsTest.java Build963SeamsTest.java Build962SeamsTest.java Build961SeamsTest.java Build960SeamsTest.java Build959SeamsTest.java Build958SeamsTest.java Build957SeamsTest.java Build956SeamsTest.java Build955SeamsTest.java Build954SeamsTest.java Build953SeamsTest.java Build952SeamsTest.java Build951SeamsTest.java Build950SeamsTest.java Build949SeamsTest.java \
  Build948SeamsTest.java \
  Build947SeamsTest.java \
  Build946SeamsTest.java \
  Build945SeamsTest.java \
  Build944SeamsTest.java \
  Build943SeamsTest.java \
  Build942SeamsTest.java \
  Build941SeamsTest.java \
  ParticleFollowRigTest.java \
  Build940SeamsTest.java \
  $W/robo/src/LaunchTest.java \
  $W/robo/src/WorldViewTest.java \
  $W/robo/tests/LeakTest.java \
  $W/robo/tests/OverrideProvenanceTest.java \
  $W/robo/tests/OverrideWinnerFixtures.java \
  $W/robo/tests/VaoLayoutGuardTest.java \
  FaceMaterialMaskTest.java \
  $W/robo/tests/WornMaterialUnpackerTest.java \
  $W/robo/tests/WingDeltaHarnessTest.java \
  $W/robo/tests/BlendUnitDisciplineTest.java \
  $U12/Unified2FeaturesTest.java \
  $U12/C31InternTest.java \
  $U12/ShapeAnimCompositionHarnessTest.java \
  AnimeshControlAvatarTest.java \
  AnimatedClassificationStabilityTest.java \
  AnimeshDrawLivenessTest.java \
  SoundClassGateTest.java \
  WhatsNewTest.java \
  TextureRefreshTest.java \
  CameraOffsetTest.java \
  LockScaleAdmissionTest.java \
  LockScaleSkeletonTest.java \
  CavLateFoldTest.java \
  SkeletonAtCreationTest.java \
  LiveClassificationTest.java \
  ReconciliationTest.java \
  PlacementTest.java \
  PortPhase0Test.java \
  OpenJPEGFormatTest.java \
  GlPerfControlsTest.java \
  TextScaleCompensationTest.java \
  CavObjWorldSubmitTest.java \
  VoiceBridgeTest.java \
  VoiceParityTest.java \
  VoiceDataChannelAdoptionTest.java \
  VoiceOfferShapeTest.java \
  VoiceListenerEstablishTest.java \
  VoiceDerivationTest.java \
  VoicePositionValuesTest.java \
  MediaTeCarriedTest.java \
  MediaInteractionTest.java \
  TouchModelTest.java \
  Build92SeamsTest.java \
  Build93SeamsTest.java \
  Build94SeamsTest.java \
  Build95SeamsTest.java \
  Build96SeamsTest.java \
  Build99SeamsTest.java \
  Build910SeamsTest.java \
  Build915SeamsTest.java \
  Build916SeamsTest.java \
  Build939SeamsTest.java Build938SeamsTest.java Build937SeamsTest.java Build936SeamsTest.java Build935SeamsTest.java Build934SeamsTest.java Build933SeamsTest.java Build932SeamsTest.java Build931SeamsTest.java Build930SeamsTest.java Build929SeamsTest.java Build928SeamsTest.java Build927SeamsTest.java Build926SeamsTest.java Build925SeamsTest.java \
  Build924SeamsTest.java \
  Build923SeamsTest.java \
  Build922SeamsTest.java \
  Build921SeamsTest.java \
  Build920SeamsTest.java \
  Build918SeamsTest.java \
  Build917SeamsTest.java \
  Build914SeamsTest.java \
  Build913SeamsTest.java \
  Build912SeamsTest.java \
  Build98SeamsTest.java \
  Build97SeamsTest.java \
  VoiceIndicatorTest.java \
  CavCenterPointTest.java \
  TeMaterialIDParseTest.java \
  MaterialApplicationTest.java \
  MaterialDeliveryTest.java \
  MediaPhase1Test.java \
  MediaPhase2Test.java \
  MediaCaptureGateTest.java \
  MaterialsDefaultTest.java \
  MaterialSpecularDropTest.java \
  MaterialsToggleSettingsTest.java \
  MaterialShaderStageTest.java \
  ShaderCompileGateTest.java \
  GpuTierPrecedenceTest.java \
  FacingFlipHarness.java \
  > javac-tests-211.log 2>&1
echo "javac-tests exit:$? errors:$(grep -c 'error:' javac-tests-211.log)"
