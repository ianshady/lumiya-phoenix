#!/bin/bash
# Build 39: compiles the build37 copy's sources into its own classes dir.
# Mirrors compile-u12.sh with PROJ pointed at the build37 copy; gen-rt is
# reused unchanged because the build-40 link produced a symbol table
# identical to build 37's (verified: symbols-37.txt == symbols-rt.txt).
W=$HOME/workspace/lumiya-rebuild-work
PROJ=$HOME/workspace/lumiya-build36-release-line
BT=$PROJ/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
AJ=$HOME/workspace/tools/android-sdk/platforms/android-34/android.jar
CP="$AJ:$(ls $W/jars/*.jar | tr '\n' ':' | sed 's/:$//')"
{ find $PROJ/app/src/main/java -name '*.java' ! -path '*/com/lumiyaviewer/lumiya/R.java'; find $BT/gen-rt -name '*.java'; find $PROJ/bundled-library-sources/com/google/vr $PROJ/bundled-library-sources/com/google/vrtoolkit $PROJ/bundled-library-sources/com/google/common/logging $PROJ/bundled-library-sources/org -name '*.java'; find $PROJ/bundled-library-sources/com/google/protobuf -name '*.java'; } > $BT/sources-46.txt
rm -rf $BT/classes; mkdir -p $BT/classes
$JDK/javac -encoding UTF-8 -proc:none -Xmaxerrs 100000 -cp "$CP" -d $BT/classes @$BT/sources-46.txt > $BT/javac-46.log 2>&1
ec=$?
errs=$(grep -c 'error:' $BT/javac-46.log)
total=$(wc -l < $BT/sources-46.txt)
echo "javac exit:$ec total errors: $errs of $total"
