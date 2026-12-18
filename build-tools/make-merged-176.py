#!/usr/bin/env python3
"""BUILD 9.63 (series 176): merged-176 from merged-175.
Replaced flats: four profile layouts (scroll boxes),
search_fragment (land/classified chips + filter/history
rows), profile960 values (read more/less removed).
Added flats: classified_info_fragment layout,
build963 values (30 search strings). stable-ids-176 pins
every 9.62 symbol ID; removed symbols are exactly the
four expand-button ids + two read-more/less strings."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-176/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
layouts=["user_profile_tab_main","user_profile_tab_first",
 "user_pick","group_profile_tab_main","search_fragment",
 "classified_info_fragment"]
files=[BT+"/merged-res-176/values/build963_values.xml",
 BT+"/merged-res-176/values/profile960_values.xml"]+[
 RES+"/layout/"+n+".xml" for n in layouts]
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/"]+files,check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-175.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-176.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert len(replaced)==6, replaced
assert sorted(added)==["layout_classified_info_fragment.xml.flat",
 "values_build963_values.arsc.flat"], added
