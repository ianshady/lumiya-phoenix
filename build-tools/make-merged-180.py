#!/usr/bin/env python3
"""BUILD 9.67 (series 180): merged-180 from merged-179.
Added: build967 values (Privacy strings) and
xml/preferences_privacy.xml (Privacy settings page)."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-180/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/",
  BT+"/merged-res-180/values/build967_values.xml",
  RES+"/xml/preferences_privacy.xml"],check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-179.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-180.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert replaced==[], replaced
assert added==["values_build967_values.arsc.flat","xml_preferences_privacy.xml.flat"], added
