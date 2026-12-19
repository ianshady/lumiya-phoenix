#!/usr/bin/env python3
"""BUILD 9.70 (series 185): no resource change; gen-185 is gen-182."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-185", ignore_errors=True)
shutil.copytree(BT + "/gen-182", BT + "/gen-185")
print("gen-185 = gen-182 (no res change)")
