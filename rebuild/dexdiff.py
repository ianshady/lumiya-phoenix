import os, re, sys
from collections import defaultdict

ORIG_ROOT = os.path.expanduser("~/workspace/lumiya-phoenix-source/apktool-source")
MY_ROOT = os.path.expanduser("~/workspace/lumiya-rebuild-work/my-apktool")

INV = re.compile(r"invoke-\S+\s+\{[^}]*\},\s*(L[^;\s]+;)->(\S+)")
FLD = re.compile(r"[is](?:get|put)\S*\s+\S+,\s*(L[^;\s]+;)->(\S+)")
NEW = re.compile(r"(?:new-instance|check-cast|instance-of|const-class)\s+\S+,\s*(L[^;\s]+;)")
STR = re.compile(r'const-string\S*\s+\S+,\s+"(.*)"')
METH = re.compile(r"\.method\s+(.*)$")

def load(root):
    classes = {}
    SMALI_DIR = re.compile(r"^smali(_classes\d+)?$")
    for dirpath, dirs, files in os.walk(root):
        for f in files:
            if not f.endswith(".smali"):
                continue
            p = os.path.join(dirpath, f)
            parts = p.split(os.sep)
            idx = None
            for i, c in enumerate(parts):
                if SMALI_DIR.match(c):
                    idx = i
            if idx is None:
                continue
            rel = os.sep.join(parts[idx + 1:])
            desc = "L" + rel[:-6].replace(os.sep, "/") + ";"
            methods = {}
            cur = None
            for line in open(p, encoding="utf8", errors="replace"):
                m = METH.match(line)
                if m:
                    sig = m.group(1).strip()
                    parts2 = sig.split()
                    key = parts2[-1]
                    cur = key
                    methods.setdefault(cur, {"inv": set(), "fld": set(), "typ": set(), "str": set(),
                                             "throw": 0, "catch": 0, "switch": 0})
                    continue
                if line.startswith(".end method"):
                    cur = None
                    continue
                if cur is None:
                    continue
                fp = methods[cur]
                mm = INV.search(line)
                if mm:
                    fp["inv"].add(mm.group(1) + "->" + mm.group(2))
                mm = FLD.search(line)
                if mm:
                    fp["fld"].add(mm.group(1) + "->" + mm.group(2))
                mm = NEW.search(line)
                if mm:
                    fp["typ"].add(mm.group(1))
                mm = STR.search(line)
                if mm:
                    fp["str"].add(mm.group(1))
                if line.strip().startswith("throw"):
                    fp["throw"] += 1
                if line.strip().startswith(".catch"):
                    fp["catch"] += 1
            classes[desc] = methods
    return classes

orig = load(ORIG_ROOT)
mine = load(MY_ROOT)
print("classes: orig=%d mine=%d" % (len(orig), len(mine)))

only_orig = sorted(set(orig) - set(mine))
only_mine = sorted(set(mine) - set(orig))
app_only_orig = [c for c in only_orig if c.startswith("Lcom/lumiyaviewer/")]
print("app classes missing from mine:", len(app_only_orig))
for c in app_only_orig:
    print("  MISSING CLASS:", c)

# per-method damage: things the original does that mine does not
rows = []
for desc in sorted(set(orig) & set(mine)):
    om, mm_ = orig[desc], mine[desc]
    for key in om:
        if key not in mm_:
            rows.append((desc, key, "METHOD MISSING", om[key], None))
            continue
        o, n = om[key], mm_[key]
        miss = []
        for kind in ("inv", "fld", "typ", "str"):
            d = o[kind] - n[kind]
            if d:
                miss.append((kind, d))
        if miss:
            rows.append((desc, key, miss, o, n))

def score(r):
    if r[2] == "METHOD MISSING":
        return 1000
    return sum(len(d) for _, d in r[2])

app_rows = [r for r in rows if r[0].startswith("Lcom/lumiyaviewer/lumiya/")]
app_rows.sort(key=score, reverse=True)
print("app methods with original-only elements:", len(app_rows))
out = open(os.path.expanduser("~/workspace/lumiya-rebuild-work/dexdiff-app.txt"), "w")
for desc, key, miss, o, n in app_rows:
    out.write("%s %s\n" % (desc, key))
    if miss == "METHOD MISSING":
        out.write("   !! METHOD ABSENT IN REBUILD; original invokes: %s\n" % sorted(o["inv"])[:12])
    else:
        for kind, d in miss:
            for x in sorted(d)[:12]:
                out.write("   - %s %s\n" % (kind, x))
out.close()
print("wrote dexdiff-app.txt")
# launch-path focus
LAUNCH = ("LumiyaApp", "GlobalOptions", "GridConnectionService", "LoginActivity", "ThemedActivity",
          "EventBus", "Debug", "GridList", "AccountList", "SLGridConnection", "NotificationSound",
          "NotificationType", "ThemeMapper", "DaoManager", "PlatformCompat")
for desc, key, miss, o, n in app_rows:
    if any(s in desc for s in LAUNCH):
        print("LAUNCH:", desc, key, "score", score((desc, key, miss, o, n)))
