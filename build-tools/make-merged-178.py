#!/usr/bin/env python3
"""BUILD 9.65 (series 178): merged-178 from merged-177.
Replaced flat: layout/world_view.xml (bottom-row spacer
width fill_parent -> 0px). Added: build965 values
(nav_windlight string, item_windlight id)."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-178/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/",
  BT+"/merged-res-178/values/build965_values.xml",
  RES+"/layout/world_view.xml"],check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-177.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-178.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert replaced==["layout_world_view.xml.flat"], replaced
assert added==["values_build965_values.arsc.flat"], added
