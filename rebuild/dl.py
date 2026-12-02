import subprocess, os, sys, zipfile
JARS="/tmp/verify/jars"; AARS="/tmp/verify/aars"
GM="https://dl.google.com/dl/android/maven2"
MC="https://repo1.maven.org/maven2"
def get(url, dest):
    if os.path.exists(dest) and os.path.getsize(dest)>1000: return True
    r=subprocess.run(["curl","-sfL","--retry","2","-o",dest,url],capture_output=True)
    if r.returncode!=0 or not os.path.exists(dest) or os.path.getsize(dest)==0:
        print("FAIL", url); return False
    return True
def jar(base, path, art, ver):
    url=f"{base}/{path}/{art}/{ver}/{art}-{ver}.jar"
    get(url, f"{JARS}/{art}-{ver}.jar")
def aar(base, path, art, ver):
    dest=f"{AARS}/{art}-{ver}.aar"
    if get(f"{base}/{path}/{art}/{ver}/{art}-{ver}.aar", dest):
        try:
            z=zipfile.ZipFile(dest)
            if "classes.jar" in z.namelist():
                open(f"{JARS}/{art}-{ver}.jar","wb").write(z.read("classes.jar"))
        except Exception as e: print("BADZIP", dest, e)
g="androidx/core"; jar(GM,g,"core-ktx","1.13.1") if False else aar(GM,g,"core-ktx","1.13.1"); aar(GM,g,"core","1.13.1")
aar(GM,"androidx/appcompat","appcompat","1.7.0"); aar(GM,"androidx/appcompat","appcompat-resources","1.7.0")
aar(GM,"androidx/activity","activity-ktx","1.8.1"); aar(GM,"androidx/activity","activity","1.8.1")
aar(GM,"androidx/fragment","fragment-ktx","1.8.5"); aar(GM,"androidx/fragment","fragment","1.8.5")
L="androidx/lifecycle"
aar(GM,L,"lifecycle-runtime-ktx","2.8.7"); aar(GM,L,"lifecycle-runtime","2.8.7")
aar(GM,L,"lifecycle-viewmodel-ktx","2.8.7"); aar(GM,L,"lifecycle-viewmodel-android","2.8.7")
aar(GM,L,"lifecycle-viewmodel-savedstate","2.8.7"); aar(GM,L,"lifecycle-livedata-core-ktx","2.8.7")
aar(GM,L,"lifecycle-livedata-core","2.8.7"); aar(GM,L,"lifecycle-livedata","2.8.7")
jar(GM,L,"lifecycle-common-jvm","2.8.7"); aar(GM,L,"lifecycle-process","2.8.7"); aar(GM,L,"lifecycle-service","2.8.7")
aar(GM,"com/google/android/material","material","1.12.0")
aar(GM,"androidx/constraintlayout","constraintlayout","2.2.0"); jar(GM,"androidx/constraintlayout","constraintlayout-core","1.1.0")
aar(GM,"androidx/preference","preference","1.2.1")
aar(GM,"androidx/recyclerview","recyclerview","1.3.2")
aar(GM,"androidx/cardview","cardview","1.0.0")
aar(GM,"androidx/swiperefreshlayout","swiperefreshlayout","1.1.0")
aar(GM,"androidx/viewpager2","viewpager2","1.1.0-beta02")
aar(GM,"androidx/exifinterface","exifinterface","1.3.7")
aar(GM,"androidx/room","room-runtime","2.6.1"); jar(GM,"androidx/room","room-common","2.6.1")
aar(GM,"androidx/databinding","viewbinding","8.7.3")
jar(GM,"androidx/annotation","annotation-jvm","1.8.2")
jar(GM,"androidx/collection","collection-jvm","1.4.4"); jar(GM,"androidx/collection","collection-ktx","1.4.4")
aar(GM,"androidx/vectordrawable","vectordrawable","1.2.0"); aar(GM,"androidx/vectordrawable","vectordrawable-animated","1.2.0")
aar(GM,"androidx/cursoradapter","cursoradapter","1.0.0")
aar(GM,"androidx/drawerlayout","drawerlayout","1.2.0")
aar(GM,"androidx/customview","customview","1.1.0")
aar(GM,"androidx/loader","loader","1.0.0")
aar(GM,"androidx/viewpager","viewpager","1.0.0")
aar(GM,"androidx/savedstate","savedstate","1.2.1"); aar(GM,"androidx/savedstate","savedstate-ktx","1.2.1")
jar(GM,"androidx/arch/core","core-common","2.2.0"); aar(GM,"androidx/arch/core","core-runtime","2.2.0")
aar(GM,"androidx/sqlite","sqlite","2.4.0"); aar(GM,"androidx/sqlite","sqlite-framework","2.4.0")
aar(GM,"androidx/transition","transition","1.5.0")
aar(GM,"androidx/dynamicanimation","dynamicanimation","1.0.0")
aar(GM,"androidx/emoji2","emoji2","1.4.0"); aar(GM,"androidx/emoji2","emoji2-views-helper","1.4.0")
aar(GM,"androidx/startup","startup-runtime","1.1.1")
aar(GM,"androidx/tracing","tracing","1.0.0")
aar(GM,"androidx/profileinstaller","profileinstaller","1.3.1")
jar(MC,"org/jetbrains/kotlin/kotlin-stdlib","kotlin-stdlib","1.9.24")
jar(MC,"org/jetbrains/kotlinx","kotlinx-coroutines-android","1.8.0")
jar(MC,"org/jetbrains/kotlinx","kotlinx-coroutines-core-jvm","1.8.0")
jar(MC,"com/squareup/okhttp3","okhttp","4.12.0")
jar(MC,"com/squareup/okio","okio-jvm","3.6.0")
jar(MC,"com/google/code/gson","gson","2.11.0")
jar(MC,"com/google/guava","guava","33.2.1-android")
jar(MC,"com/google/guava","failureaccess","1.0.2")
jar(MC,"com/google/guava","listenablefuture","9999.0-empty-to-avoid-conflict-with-guava")
jar(MC,"com/google/code/findbugs","jsr305","3.0.2")
jar(MC,"org/jetbrains","annotations","13.0")
get("https://jitpack.io/com/github/chrisbanes/PhotoView/2.3.0/PhotoView-2.3.0.aar", f"{AARS}/PhotoView-2.3.0.aar")
try:
    z=zipfile.ZipFile(f"{AARS}/PhotoView-2.3.0.aar")
    if "classes.jar" in z.namelist(): open(f"{JARS}/PhotoView-2.3.0.jar","wb").write(z.read("classes.jar"))
except Exception as e: print("BADZIP PhotoView", e)
print("jars:", len(os.listdir(JARS)))
