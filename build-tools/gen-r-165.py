#!/usr/bin/env python3
"""BUILD 9.52 (series 165): gen-165 = gen-163 copy. The only
change is two opaque fragment shaders (assets, not
resources), so symbols-165 must be identical to
symbols-163 (asserted in link-165.sh)."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-165", ignore_errors=True)
shutil.copytree(BT + "/gen-163", BT + "/gen-165")
print("gen-165 copied from gen-163")
