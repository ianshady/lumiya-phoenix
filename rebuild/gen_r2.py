import os, re, zipfile, shutil
AARS="/tmp/verify/aars"; GEN="/tmp/verify/gen2"; SYM="/tmp/verify/symbols.txt"
if os.path.exists(GEN): shutil.rmtree(GEN)
os.makedirs(GEN)
glob={}   # (type,name) -> int value or list of ints
for line in open(SYM, encoding="utf8"):
    line=line.strip()
    m=re.match(r"int\[\] (\w+) (\S+) \{ ([^}]*) \}", line)
    if m:
        glob[(m.group(1), m.group(2))]=[int(x.strip(),16) for x in m.group(3).split(",") if x.strip()]
        continue
    m=re.match(r"int (\w+) (\S+) (\S+)$", line)
    if m: glob[(m.group(1), m.group(2))]=int(m.group(3),16)
print("global symbols:", len(glob))
def san(n):
    n=re.sub(r"[^A-Za-z0-9_$]","_",n)
    if n and n[0].isdigit(): n="_"+n
    return n
def emit(pkg, store, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out=["package %s;"%pkg, "public final class R {"]
    for typ in sorted(store):
        out.append("  public static final class %s {"%san(typ))
        for name in sorted(store[typ]):
            v=store[typ][name]
            fn=san(name)
            if isinstance(v, list):
                out.append("    public static final int[] %s = { %s };"%(fn, ", ".join(str(x) for x in v)))
            else:
                out.append("    public static final int %s = %s;"%(fn, v))
        out.append("  }")
    out.append("}")
    open(path,"w").write("\n".join(out)+"\n")
missing=0; emitted=0
for a in sorted(os.listdir(AARS)):
    if not a.endswith(".aar"): continue
    z=zipfile.ZipFile(os.path.join(AARS,a))
    names=z.namelist()
    if "R.txt" not in names or "AndroidManifest.xml" not in names: continue
    man=z.read("AndroidManifest.xml").decode("utf8","replace")
    m=re.search(r'package="([^"]+)"', man)
    if not m: continue
    pkg=m.group(1); store={}
    for line in z.read("R.txt").decode("utf8","replace").splitlines():
        isarr = line.startswith("int[]")
        m2=re.match(r"int\[\] (\w+) (\S+) ", line) or re.match(r"int (\w+) (\S+) ", line)
        if not m2: continue
        typ, nm = m2.group(1), m2.group(2)
        if (typ,nm) in glob:
            store.setdefault(typ,{})[nm]=glob[(typ,nm)]
        else:
            missing+=1
            store.setdefault(typ,{})[nm]=[] if isarr else 0
    emit(pkg, store, os.path.join(GEN, pkg.replace(".","/"), "R.java")); emitted+=1
print("library R packages:", emitted, "owned symbols missing from global table:", missing)
# app R: all symbols, in both app packages
store={}
for (typ,nm),v in glob.items(): store.setdefault(typ,{})[nm]=v
for pkg in ["com.lumiyaviewer.lumiya.phoenix","com.lumiyaviewer.lumiya"]:
    emit(pkg, store, os.path.join(GEN, pkg.replace(".","/"), "R.java"))
print("app R packages emitted")
