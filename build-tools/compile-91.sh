#!/bin/bash
# Build 65 (series 81): compiles the port line's sources into its own
# classes dir. Mirrors compile-port0.sh with the series number bumped;
# gen-50 is reused unchanged (symbol table identical to build 37's).
W=$HOME/workspace/lumiya-rebuild-work
PROJ=$HOME/workspace/lumiya-phoenix-project
BT=$PROJ/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
AJ=$HOME/workspace/tools/android-sdk/platforms/android-34/android.jar
CP="$AJ:$(ls $W/jars/*.jar | tr '\n' ':' | sed 's/:$//')"
{ find $PROJ/app/src/main/java -name '*.java' ! -path '*/com/lumiyaviewer/lumiya/R.java'; find $BT/gen-50 -name '*.java'; find $PROJ/bundled-library-sources/com/google/vr $PROJ/bundled-library-sources/com/google/vrtoolkit $PROJ/bundled-library-sources/com/google/common/logging $PROJ/bundled-library-sources/org -name '*.java'; find $PROJ/bundled-library-sources/com/google/protobuf -name '*.java'; } > $BT/sources-91.txt
rm -rf $BT/classes; mkdir -p $BT/classes
$JDK/javac -encoding UTF-8 -proc:none -Xmaxerrs 100000 -cp "$CP" -d $BT/classes @$BT/sources-91.txt > $BT/javac-91.log 2>&1
ec=$?
errs=$(grep -c 'error:' $BT/javac-91.log)
total=$(wc -l < $BT/sources-91.txt)
echo "javac exit:$ec total errors: $errs of $total"
