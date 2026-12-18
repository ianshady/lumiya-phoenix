#!/usr/bin/env python3
"""BUILD 9.60 (series 173): merged-173 from merged-172.
Replaced flats: profile layouts (user/group profile tabs,
pick detail, group list item). Added flats:
values_profile960_values (2 strings + 3 styles),
layout_profile_pick_list_item. No resource removed or
redefined; stable-ids link keeps every 9.59 ID."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-173/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
layouts=["user_profile_new","group_profile_new",
 "user_profile_tab_main","user_profile_tab_first",
 "user_profile_tab_picks","user_profile_tab_groups",
 "user_pick","group_profile_tab_main",
 "profile_group_list_item","profile_pick_list_item"]
files=[BT+"/merged-res-173/values/profile960_values.xml"]+[
 RES+"/layout/"+n+".xml" for n in layouts]
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/"]+files,check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-172.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-173.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert sorted(replaced)==sorted("layout_"+n+".xml.flat" for n in layouts
    if n!="profile_pick_list_item"), replaced
assert sorted(added)==["layout_profile_pick_list_item.xml.flat",
    "values_profile960_values.arsc.flat"], added
