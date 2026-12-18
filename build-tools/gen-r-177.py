#!/usr/bin/env python3
"""BUILD 9.64: gen-177 = gen-176 unchanged (no new
resources; symbols-177 must equal symbols-176, proven
by link-177.sh). This script (re)creates gen-177 as a
byte copy of gen-176."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-177", ignore_errors=True)
shutil.copytree(BT + "/gen-176", BT + "/gen-177")
print("gen-177 copied from gen-176")
