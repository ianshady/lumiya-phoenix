#!/bin/bash
# Rebuild the dependency state for the Lumiya Phoenix manual APK pipeline,
# durably under ~/workspace/lumiya-rebuild-work (NOT /tmp -- it gets wiped).
# Step 1: dl.py (the original fetch script) with paths rewritten here.
# Step 2: the correction layer -- versions/artifacts the original APK's dex
# proves were in the real build but dl.py got wrong or missed:
#   * kotlin-stdlib 2.0.21 (original dex has kotlin.uuid, ConsistentCopyVisibility)
#   * emoji2/emoji2-views-helper 1.3.0 (1.4.0 lost the shaded flatbuffer classes)
#   * lifecycle-runtime-android 2.8.7 (the plain lifecycle-runtime AAR is an
#     anchor with no classes.jar; the -android AAR carries LifecycleRegistry
#     and the runtime-ktx classes) -- its absence crashed the first test APK
#   * androidx.collection:collection 1.1.0 jar (Java ArrayMap impls; the
#     collection-jvm 1.4.4 Kotlin impls are NOT what the original shipped)
#   * transitive AARs dl.py never fetched: concurrent-futures, slidingpanelayout,
#     legacy-support-core-utils, documentfile, customview-poolingcontainer,
#     localbroadcastmanager, interpolator, annotation-experimental,
#     resourceinspection-annotation, checker-qual, error_prone_annotations,
#     j2objc-annotations
set -e
W=$HOME/workspace/lumiya-rebuild-work
mkdir -p $W/jars $W/aars $W/aarres $W/newdl
cd $W
sed "s|/tmp/verify|$W|g" $HOME/workspace/lumiya-phoenix-project/rebuild/dl.py > dl_local.py
python3 dl_local.py
GM=https://dl.google.com/android/maven2; MC=https://repo1.maven.org/maven2
cd $W/newdl
dl(){ curl -sfL --retry 2 -o "$2" "$1" && echo "OK $2" || echo "FAIL $1"; }
dl $GM/androidx/emoji2/emoji2/1.3.0/emoji2-1.3.0.aar emoji2-1.3.0.aar
dl $GM/androidx/emoji2/emoji2-views-helper/1.3.0/emoji2-views-helper-1.3.0.aar emoji2-views-helper-1.3.0.aar
dl $GM/androidx/lifecycle/lifecycle-runtime-android/2.8.7/lifecycle-runtime-android-2.8.7.aar lifecycle-runtime-android-2.8.7.aar
dl $GM/androidx/lifecycle/lifecycle-runtime-ktx-android/2.8.7/lifecycle-runtime-ktx-android-2.8.7.aar lifecycle-runtime-ktx-android-2.8.7.aar
dl $GM/androidx/collection/collection/1.1.0/collection-1.1.0.jar collection-1.1.0.jar
dl $GM/androidx/concurrent/concurrent-futures/1.1.0/concurrent-futures-1.1.0.jar concurrent-futures-1.1.0.jar
dl $GM/androidx/slidingpanelayout/slidingpanelayout/1.2.0/slidingpanelayout-1.2.0.aar slidingpanelayout-1.2.0.aar
dl $GM/androidx/legacy/legacy-support-core-utils/1.0.0/legacy-support-core-utils-1.0.0.aar legacy-support-core-utils-1.0.0.aar
dl $GM/androidx/documentfile/documentfile/1.0.0/documentfile-1.0.0.aar documentfile-1.0.0.aar
dl $GM/androidx/customview/customview-poolingcontainer/1.0.0/customview-poolingcontainer-1.0.0.aar customview-poolingcontainer-1.0.0.aar
dl $GM/androidx/localbroadcastmanager/localbroadcastmanager/1.0.0/localbroadcastmanager-1.0.0.aar localbroadcastmanager-1.0.0.aar
dl $GM/androidx/interpolator/interpolator/1.0.0/interpolator-1.0.0.aar interpolator-1.0.0.aar
dl $GM/androidx/annotation/annotation-experimental/1.4.1/annotation-experimental-1.4.1.aar annotation-experimental-1.4.1.aar
dl $GM/androidx/resourceinspection/resourceinspection-annotation/1.0.0/resourceinspection-annotation-1.0.0.jar resourceinspection-annotation-1.0.0.jar
dl $MC/org/jetbrains/kotlin/kotlin-stdlib/2.0.21/kotlin-stdlib-2.0.21.jar kotlin-stdlib-2.0.21.jar
dl $MC/org/jetbrains/kotlin/kotlin-stdlib-jdk7/2.0.21/kotlin-stdlib-jdk7-2.0.21.jar kotlin-stdlib-jdk7-2.0.21.jar
dl $MC/org/jetbrains/kotlin/kotlin-stdlib-jdk8/2.0.21/kotlin-stdlib-jdk8-2.0.21.jar kotlin-stdlib-jdk8-2.0.21.jar
dl $MC/org/checkerframework/checker-qual/3.42.0/checker-qual-3.42.0.jar checker-qual-3.42.0.jar
dl $MC/com/google/errorprone/error_prone_annotations/2.27.0/error_prone_annotations-2.27.0.jar error_prone_annotations-2.27.0.jar
dl $MC/com/google/j2objc/j2objc-annotations/3.0.0/j2objc-annotations-3.0.0.jar j2objc-annotations-3.0.0.jar
cd $W
# remove the wrong artifacts dl.py fetched
rm -f jars/collection-jvm-1.4.4.jar jars/emoji2-1.4.0.jar jars/emoji2-views-helper-1.4.0.jar jars/kotlin-stdlib-1.9.24.jar
rm -f aars/emoji2-1.4.0.aar aars/emoji2-views-helper-1.4.0.aar
# plain jars from corrections
cp newdl/collection-1.1.0.jar newdl/concurrent-futures-1.1.0.jar newdl/kotlin-stdlib-2.0.21.jar \
   newdl/kotlin-stdlib-jdk7-2.0.21.jar newdl/kotlin-stdlib-jdk8-2.0.21.jar newdl/checker-qual-3.42.0.jar \
   newdl/error_prone_annotations-2.27.0.jar newdl/j2objc-annotations-3.0.0.jar \
   newdl/resourceinspection-annotation-1.0.0.jar jars/
# AARs from corrections: install + extract classes.jar under the canonical name
install_aar(){ # $1 = downloaded aar, $2 = canonical base name
  cp "newdl/$1" "aars/$2.aar"
  unzip -qo "newdl/$1" classes.jar -d exjar_tmp && cp exjar_tmp/classes.jar "jars/$2.jar" && rm -rf exjar_tmp
}
install_aar emoji2-1.3.0.aar emoji2-1.3.0
install_aar emoji2-views-helper-1.3.0.aar emoji2-views-helper-1.3.0
install_aar slidingpanelayout-1.2.0.aar slidingpanelayout-1.2.0
install_aar legacy-support-core-utils-1.0.0.aar legacy-support-core-utils-1.0.0
install_aar documentfile-1.0.0.aar documentfile-1.0.0
install_aar customview-poolingcontainer-1.0.0.aar customview-poolingcontainer-1.0.0
install_aar localbroadcastmanager-1.0.0.aar localbroadcastmanager-1.0.0
install_aar interpolator-1.0.0.aar interpolator-1.0.0
install_aar annotation-experimental-1.4.1.aar annotation-experimental-1.4.1
install_aar lifecycle-runtime-android-2.8.7.aar lifecycle-runtime-android-2.8.7
# lifecycle-runtime's classes live in the -android AAR; expose them under the plain name too
unzip -qo newdl/lifecycle-runtime-android-2.8.7.aar classes.jar -d exjar_tmp && cp exjar_tmp/classes.jar jars/lifecycle-runtime-2.8.7.jar && rm -rf exjar_tmp
cp newdl/lifecycle-runtime-ktx-android-2.8.7.aar aars/
# extract every AAR into aarres/<name>/ for merge_res + gen_r
for a in aars/*.aar; do b=$(basename "$a" .aar); rm -rf "aarres/$b"; mkdir -p "aarres/$b"; unzip -qo "$a" -d "aarres/$b"; done
echo "jars: $(ls jars | wc -l)  aars: $(ls aars | wc -l)  aarres: $(ls aarres | wc -l)"
