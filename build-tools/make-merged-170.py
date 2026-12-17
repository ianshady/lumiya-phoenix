#!/usr/bin/env python3
"""BUILD 9.57 (series 170): merged-170 from merged-169.
Replaced flat: layout_user_profile_tab_main (friend
permissions card). Added flat: values_friend957_values
(new strings). New ids come from the layout. No resource
removed/redefined; stable-ids link keeps every 9.56 ID."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-170/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
files=[BT+"/merged-res-170/values/friend957_values.xml",
       RES+"/layout/user_profile_tab_main.xml"]
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/"]+files,check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-169.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-170.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert replaced==["layout_user_profile_tab_main.xml.flat"], replaced
assert added==["values_friend957_values.arsc.flat"], added
