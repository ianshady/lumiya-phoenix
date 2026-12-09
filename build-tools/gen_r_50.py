import os, re, zipfile, shutil
import xml.etree.ElementTree as ET
W = os.path.expanduser("~/workspace/lumiya-rebuild-work")
AARS = W + "/aars"; AARRES = W + "/aarres"; GEN = "/home/hatch/workspace/lumiya-build39-release-line/build-tools/gen-50"; SYM = "/home/hatch/workspace/lumiya-build39-release-line/build-tools/symbols-50.txt"
if os.path.exists(GEN): shutil.rmtree(GEN)
os.makedirs(GEN)
glob = {}   # (type,name) -> int value or list of ints
for line in open(SYM, encoding="utf8"):
    line = line.strip()
    m = re.match(r"int\[\] (\w+) (\S+) \{ ([^}]*) \}", line)
    if m:
        glob[(m.group(1), m.group(2))] = [int(x.strip(), 16) for x in m.group(3).split(",") if x.strip()]
        continue
    m = re.match(r"int (\w+) (\S+) (\S+)$", line)
    if m: glob[(m.group(1), m.group(2))] = int(m.group(3), 16)
print("global symbols:", len(glob))

def san(n):
    n = re.sub(r"[^A-Za-z0-9_$]", "_", n)
    if n and n[0].isdigit(): n = "_" + n
    return n

def emit(pkg, store, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out = ["package %s;" % pkg, "public final class R {"]
    for typ in sorted(store):
        out.append("  public static final class %s {" % san(typ))
        for name in sorted(store[typ]):
            v = store[typ][name]
            fn = san(name)
            if isinstance(v, list):
                out.append("    public static final int[] %s = { %s };" % (fn, ", ".join(str(x) for x in v)))
            else:
                out.append("    public static final int %s = %s;" % (fn, v))
        out.append("  }")
    out.append("}")
    open(path, "w").write("\n".join(out) + "\n")

VALTAG = {"string": "string", "plurals": "plurals", "string-array": "array", "integer-array": "array",
          "array": "array", "style": "style", "attr": "attr", "dimen": "dimen", "color": "color",
          "integer": "integer", "bool": "bool", "fraction": "fraction", "declare-styleable": "styleable",
          "id": "id", "layout": "layout", "drawable": "drawable", "anim": "anim", "animator": "animator",
          "interpolator": "interpolator", "menu": "menu", "mipmap": "mipmap", "raw": "raw", "xml": "xml",
          "font": "font", "transition": "transition"}

def res_symbols(resdir):
    """(type,name) pairs declared by an extracted res/ tree (aapt2 symbol naming: dots -> underscores)."""
    syms = set()
    if not os.path.isdir(resdir): return syms
    for d in os.listdir(resdir):
        full = os.path.join(resdir, d)
        if not os.path.isdir(full): continue
        base = d.split("-")[0]
        if base == "values":
            for f in os.listdir(full):
                if not f.endswith(".xml"): continue
                try: root = ET.parse(os.path.join(full, f)).getroot()
                except Exception: continue
                for el in root.iter():
                    nm = el.get("name")
                    if not nm or ":" in nm: continue
                    nm = nm.replace(".", "_")
                    if el.tag == "item":
                        t = el.get("type")
                        if t: syms.add((t, nm))
                    elif el.tag in VALTAG:
                        syms.add((VALTAG[el.tag], nm))
        else:
            for f in os.listdir(full):
                nm = os.path.splitext(f)[0]
                if nm: syms.add((base, nm.replace(".", "_")))
    return syms

missing = 0; emitted = 0
for a in sorted(os.listdir(AARS)):
    if not a.endswith(".aar"): continue
    z = zipfile.ZipFile(os.path.join(AARS, a))
    names = z.namelist()
    if "AndroidManifest.xml" not in names: continue
    man = z.read("AndroidManifest.xml").decode("utf8", "replace")
    m = re.search(r'package="([^"]+)"', man)
    if not m: continue
    pkg = m.group(1); owned = set()
    if "R.txt" in names:
        for line in z.read("R.txt").decode("utf8", "replace").splitlines():
            m2 = re.match(r"int\[\] (\w+) (\S+) ", line) or re.match(r"int (\w+) (\S+) ", line)
            if m2: owned.add((m2.group(1), m2.group(2)))
    owned |= res_symbols(os.path.join(AARRES, a[:-4], "res"))
    if not owned: continue
    sty = [nm for (t, nm) in owned if t == "styleable"]
    for (t, nm) in list(glob):
        if t == "styleable" and any(nm.startswith(s + "_") for s in sty):
            owned.add((t, nm))
    store = {}
    for (typ, nm) in sorted(owned):
        if (typ, nm) in glob:
            store.setdefault(typ, {})[nm] = glob[(typ, nm)]
        else:
            missing += 1
            store.setdefault(typ, {})[nm] = [] if typ == "styleable" else 0
    emit(pkg, store, os.path.join(GEN, pkg.replace(".", "/"), "R.java")); emitted += 1
print("library R packages:", emitted, "owned symbols missing from global table:", missing)
store = {}
for (typ, nm), v in glob.items(): store.setdefault(typ, {})[nm] = v
for pkg in ["com.lumiyaviewer.lumiya.phoenix", "com.lumiyaviewer.lumiya"]:
    emit(pkg, store, os.path.join(GEN, pkg.replace(".", "/"), "R.java"))
print("app R packages emitted")
