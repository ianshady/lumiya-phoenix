#!/usr/bin/env python3
"""BUILD 9.66: no resource change; merged-179 is merged-178."""
import shutil, os
BT=os.path.dirname(os.path.abspath(__file__))
shutil.copyfile(os.path.join(BT,"merged-178.zip"), os.path.join(BT,"merged-179.zip"))
print("merged-179.zip = merged-178.zip (no res change)")
