#!/usr/bin/env python3
"""BUILD 9.64 (series 177): merged-177 = merged-176
unchanged (no resource changes in 9.64; permission
display text is hardcoded in SLScriptPermissions,
as the original enum text was)."""
import os, shutil, zipfile
BT = os.path.dirname(os.path.abspath(__file__))
shutil.copy2(BT + "/merged-176.zip", BT + "/merged-177.zip")
z = zipfile.ZipFile(BT + "/merged-177.zip")
print("merged-177 entries", len(z.namelist()),
      "testzip", z.testzip())
assert z.testzip() is None
