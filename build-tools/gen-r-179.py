#!/usr/bin/env python3
"""BUILD 9.66: no new symbols; gen-179 is gen-178."""
import shutil, os
BT=os.path.dirname(os.path.abspath(__file__))
dst=os.path.join(BT,"gen-179")
if os.path.exists(dst): shutil.rmtree(dst)
shutil.copytree(os.path.join(BT,"gen-178"), dst)
print("gen-179 = gen-178 (no new symbols)")
