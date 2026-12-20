#!/usr/bin/env python3
"""BUILD 9.77 (series 194): merged-194 from merged-192.
Changed: xml/preferences_3d (avatar physics rows);
added values/physics977_values strength arrays."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-194/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/",
  RES+"/xml/preferences_3d.xml",
  BT+"/merged-res-194/values/physics977_values.xml"],check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-192.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-194.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert replaced==["xml_preferences_3d.xml.flat"], replaced
assert added==["values_physics977_values.arsc.flat"], added
