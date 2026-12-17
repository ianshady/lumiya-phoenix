#!/usr/bin/env python3
"""BUILD 9.53 (series 166): gen-166 = gen-165 copy. No resource change,
so symbols-166 must be identical to
symbols-165 (asserted in link-166.sh)."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-166", ignore_errors=True)
shutil.copytree(BT + "/gen-165", BT + "/gen-166")
print("gen-166 copied from gen-165")
