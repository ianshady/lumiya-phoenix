#!/usr/bin/env python3
"""BUILD 9.62 (series 175): merged-175 from merged-174.
Replaced flats: the four hero layouts (user profile main/first,
pick detail, group profile main) — hero height wrap_content,
group hero container vertical. No resource added, removed or
redefined; stable-ids link keeps every 9.61 ID."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-175/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
layouts=["user_profile_tab_main","user_profile_tab_first",
 "user_pick","group_profile_tab_main"]
files=[RES+"/layout/"+n+".xml" for n in layouts]
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/"]+files,check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-174.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-175.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert len(replaced)==4, replaced
assert added==[], added
