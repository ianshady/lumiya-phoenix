#!/usr/bin/env python3
"""BUILD 9.68: no new symbols; gen-181 is gen-180."""
import shutil, os
BT=os.path.dirname(os.path.abspath(__file__))
dst=os.path.join(BT,"gen-181")
if os.path.exists(dst): shutil.rmtree(dst)
shutil.copytree(os.path.join(BT,"gen-180"), dst)
print("gen-181 = gen-180 (no new symbols)")
