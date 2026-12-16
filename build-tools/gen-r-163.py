#!/usr/bin/env python3
"""BUILD 9.51 (series 163): gen-163 = gen-162 copy. The only
resource change is the preferences_chat checkbox (literal
title/key, no new symbol), so symbols-163 must be identical
to symbols-162 (asserted in link-163.sh)."""
import os, shutil
BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-163", ignore_errors=True)
shutil.copytree(BT + "/gen-162", BT + "/gen-163")
print("gen-163 copied from gen-162")
