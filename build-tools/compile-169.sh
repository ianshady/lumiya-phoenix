#!/bin/bash
# Build 9.56 (series 169): compile-141 with series numbers bumped.
# classes dir. Mirrors compile-port0.sh with the series number bumped;
# gen-169 = gen-165 (= gen-50 + the single added id/button_talk line in the two app
# R classes (stable-ids link: every published symbol value unchanged).
W=$HOME/workspace/lumiya-rebuild-work
PROJ=$HOME/workspace/lumiya-port-line
BT=$PROJ/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
AJ=$HOME/workspace/tools/android-sdk/platforms/android-34/android.jar
CP="$AJ:$(ls $W/jars/*.jar | tr '\n' ':' | sed 's/:$//')"
{ find $PROJ/app/src/main/java -name '*.java' ! -path '*/com/lumiyaviewer/lumiya/R.java'; find $BT/gen-169 -name '*.java'; find $PROJ/bundled-library-sources/com/google/vr $PROJ/bundled-library-sources/com/google/vrtoolkit $PROJ/bundled-library-sources/com/google/common/logging $PROJ/bundled-library-sources/org -name '*.java'; find $PROJ/bundled-library-sources/com/google/protobuf -name '*.java'; } > $BT/sources-169.txt
rm -rf $BT/classes; mkdir -p $BT/classes
$JDK/javac -encoding UTF-8 -proc:none -Xmaxerrs 103000 -cp "$CP" -d $BT/classes @$BT/sources-169.txt > $BT/javac-169.log 2>&1
ec=$?
errs=$(grep -c 'error:' $BT/javac-169.log)
total=$(wc -l < $BT/sources-169.txt)
echo "javac exit:$ec total errors: $errs of $total"
