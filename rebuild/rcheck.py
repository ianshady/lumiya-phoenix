import json, os, re

W = os.path.expanduser("~/workspace/lumiya-rebuild-work")
refs = json.load(open(W + "/rrefs.json"))
defined = {}
for root, dirs, files in os.walk(W + "/gen2"):
    for f in files:
        if f != "R.java":
            continue
        p = os.path.join(root, f)
        pkg = None
        cur = None
        for line in open(p):
            m = re.match(r"package ([\w.]+);", line)
            if m:
                pkg = m.group(1).replace(".", "/")
            m = re.match(r"\s*public static final class (\w+) \{", line)
            if m:
                cur = pkg + "/R$" + m.group(1)
                defined.setdefault(cur, set())
            m = re.match(r"\s*public static final int(\[\])? (\w+) =", line)
            if m and cur:
                defined[cur].add(m.group(2))
missing = {}
for owner, fields in refs.items():
    have = defined.get(owner, set())
    gap = [f for f in fields if f not in have]
    if gap:
        missing[owner] = gap
print("R classes referenced:", len(refs), "| with missing fields:", len(missing))
for k, v in missing.items():
    print(k, "missing", len(v), v[:8])
