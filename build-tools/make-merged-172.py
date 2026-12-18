#!/usr/bin/env python3
"""BUILD 9.59 (series 172): merged-172 from merged-171.
Replaced flats: layout_search_fragment (chips/maturity/
count), layout_search_result_item (cards). Added flats:
values_search958_values (new strings),
layout_search_load_more_item, layout_event_info.
No resource removed/redefined; stable-ids link keeps
every 9.58 ID."""
import os, shutil, subprocess, zipfile
BT=os.path.dirname(os.path.abspath(__file__)); PROJ=os.path.dirname(BT)
RES=PROJ+"/app/src/main/res"
SDK=os.path.expanduser("~/workspace/tools/android-sdk")
AAPT2=SDK+"/build-tools/34.0.0/aapt2"
OUTDIR=BT+"/merged-res-172/flats"
shutil.rmtree(OUTDIR,ignore_errors=True); os.makedirs(OUTDIR)
files=[BT+"/merged-res-172/values/search958_values.xml",
       RES+"/layout/search_fragment.xml",
       RES+"/layout/search_result_item.xml",
       RES+"/layout/search_load_more_item.xml",
       RES+"/layout/event_info.xml"]
subprocess.run([AAPT2,"compile","-o",OUTDIR+"/"]+files,check=True)
flats=sorted(os.listdir(OUTDIR)); print("compiled flats:",flats)
src=zipfile.ZipFile(BT+"/merged-171.zip"); have=set(src.namelist())
replaced=[]; added=[]
with zipfile.ZipFile(BT+"/merged-172.zip","w",zipfile.ZIP_DEFLATED) as out:
    for info in src.infolist():
        if info.filename in flats:
            out.write(os.path.join(OUTDIR,info.filename),info.filename); replaced.append(info.filename)
        else:
            out.writestr(info,src.read(info.filename))
    for f in flats:
        if f not in have:
            out.write(os.path.join(OUTDIR,f),f); added.append(f)
print("replaced:",replaced); print("added:",added)
assert sorted(replaced)==["layout_search_fragment.xml.flat",
    "layout_search_result_item.xml.flat"], replaced
assert sorted(added)==["layout_event_info.xml.flat",
    "layout_search_load_more_item.xml.flat",
    "values_search958_values.arsc.flat"], added
