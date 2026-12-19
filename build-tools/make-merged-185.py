#!/usr/bin/env python3
"""BUILD 9.70 (series 185): no resource change; merged-185 is merged-182."""
import shutil, os
BT=os.path.dirname(os.path.abspath(__file__))
shutil.copyfile(os.path.join(BT,"merged-182.zip"), os.path.join(BT,"merged-185.zip"))
print("merged-185.zip = merged-182.zip (no res change)")
