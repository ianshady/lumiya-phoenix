#!/usr/bin/env python3
"""BUILD 9.68: no resource change; merged-181 is merged-180."""
import shutil, os
BT=os.path.dirname(os.path.abspath(__file__))
shutil.copyfile(os.path.join(BT,"merged-180.zip"), os.path.join(BT,"merged-181.zip"))
print("merged-181.zip = merged-180.zip (no res change)")
