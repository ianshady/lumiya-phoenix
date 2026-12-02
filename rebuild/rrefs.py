import os, re, struct, zipfile, json

W = os.path.expanduser("~/workspace/lumiya-rebuild-work")

def cp_fields(data):
    """Yield (owner, name, desc) for every Fieldref in a class file's constant pool."""
    if data[:4] != b"\xca\xfe\xba\xbe": return
    n = struct.unpack(">H", data[8:10])[0]
    pool = [None] * n
    i = 10; idx = 1
    while idx < n:
        tag = data[i]; i += 1
        if tag == 1:
            ln = struct.unpack(">H", data[i:i + 2])[0]; i += 2
            pool[idx] = data[i:i + ln].decode("utf8", "replace"); i += ln
        elif tag in (7, 8, 16, 19, 20):
            pool[idx] = struct.unpack(">H", data[i:i + 2])[0]; i += 2
        elif tag in (9, 10, 11, 12, 18):
            pool[idx] = (tag, struct.unpack(">H", data[i:i + 2])[0], struct.unpack(">H", data[i + 2:i + 4])[0]); i += 4
        elif tag in (3, 4):
            pool[idx] = 0; i += 4
        elif tag in (5, 6):
            pool[idx] = 0; i += 8; idx += 1
        elif tag == 15:
            pool[idx] = 0; i += 3
        else:
            return
        idx += 1
    for e in pool:
        if isinstance(e, tuple) and e[0] == 9:
            ci, nti = e[1], e[2]
            cls = pool[ci]
            if not isinstance(cls, int): continue
            owner = pool[cls]
            nt = pool[nti]
            if not isinstance(owner, str) or not isinstance(nt, tuple): continue
            nm, ds = pool[nt[1]], pool[nt[2]]
            if isinstance(nm, str) and isinstance(ds, str):
                yield owner, nm, ds

refs = {}
jars_dir = W + "/jars"
for j in sorted(os.listdir(jars_dir)):
    if not j.endswith(".jar"): continue
    try: z = zipfile.ZipFile(os.path.join(jars_dir, j))
    except Exception: continue
    for name in z.namelist():
        if not name.endswith(".class"): continue
        try: data = z.read(name)
        except Exception: continue
        for owner, nm, ds in cp_fields(data):
            if re.search(r"/R(\$.*)?$", owner):
                refs.setdefault(owner, set()).add(nm)
out = {k: sorted(v) for k, v in sorted(refs.items())}
json.dump(out, open(W + "/rrefs.json", "w"), indent=0)
print("R classes referenced by jars:", len(out))
