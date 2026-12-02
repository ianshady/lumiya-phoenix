#!/bin/bash
cd /tmp/verify
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
PROJ=$HOME/workspace/lumiya-phoenix-project
SRCJ=$HOME/workspace/lumiya-phoenix-source/jadx-source/sources
AJ=$HOME/workspace/tools/android-sdk/platforms/android-34/android.jar
CP="$AJ:$(ls jars/*.jar | tr '\n' ':' | sed 's/:$//')"
{ find $PROJ/app/src/main/java -name '*.java' ! -path '*/com/lumiyaviewer/lumiya/R.java'; find gen2 -name '*.java'; find $PROJ/bundled-library-sources/com/google/vr $PROJ/bundled-library-sources/com/google/vrtoolkit $PROJ/bundled-library-sources/com/google/common/logging $PROJ/bundled-library-sources/org -name '*.java'; find $PROJ/bundled-library-sources/com/google/protobuf -name '*.java'; } > sources2.txt
rm -rf classes2; mkdir -p classes2
$JDK/javac -encoding UTF-8 -proc:none -Xmaxerrs 100000 -cp "$CP" -d classes2 @sources2.txt > /tmp/javac2.log 2>&1
ec=$?
errs=$(grep -c 'error:' /tmp/javac2.log)
total=$(wc -l < sources2.txt)
echo "javac exit:$ec total errors: $errs of $total"
