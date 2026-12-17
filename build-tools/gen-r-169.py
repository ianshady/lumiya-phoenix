#!/usr/bin/env python3
"""BUILD 9.56 (series 169): gen-169 = gen-165 copy. No resource change,
so symbols-169 must be identical to
symbols-165 (asserted in link-169.sh)."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-169", ignore_errors=True)
shutil.copytree(BT + "/gen-165", BT + "/gen-169")
print("gen-169 copied from gen-165")
