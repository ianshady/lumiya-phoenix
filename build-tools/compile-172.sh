#!/bin/bash
# Build 9.59 (series 172): compile-141 with series numbers bumped.
# classes dir. Mirrors compile-port0.sh with the series number bumped;
# gen-172 = gen-171 + the 17 friend-permissions symbols
# from symbols-172.txt (stable-ids link: every 9.58
# symbol value unchanged, additions only).
W=$HOME/workspace/lumiya-rebuild-work
PROJ=$HOME/workspace/lumiya-port-line
BT=$PROJ/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
AJ=$HOME/workspace/tools/android-sdk/platforms/android-34/android.jar
CP="$AJ:$(ls $W/jars/*.jar | tr '\n' ':' | sed 's/:$//')"
{ find $PROJ/app/src/main/java -name '*.java' ! -path '*/com/lumiyaviewer/lumiya/R.java'; find $BT/gen-172 -name '*.java'; find $PROJ/bundled-library-sources/com/google/vr $PROJ/bundled-library-sources/com/google/vrtoolkit $PROJ/bundled-library-sources/com/google/common/logging $PROJ/bundled-library-sources/org -name '*.java'; find $PROJ/bundled-library-sources/com/google/protobuf -name '*.java'; } > $BT/sources-172.txt
rm -rf $BT/classes; mkdir -p $BT/classes
$JDK/javac -encoding UTF-8 -proc:none -Xmaxerrs 103000 -cp "$CP" -d $BT/classes @$BT/sources-172.txt > $BT/javac-172.log 2>&1
ec=$?
errs=$(grep -c 'error:' $BT/javac-172.log)
total=$(wc -l < $BT/sources-172.txt)
echo "javac exit:$ec total errors: $errs of $total"
