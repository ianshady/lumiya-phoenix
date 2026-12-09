import os, shutil, copy, sys, re
import xml.etree.ElementTree as ET
for prefix, uri in [("android","http://schemas.android.com/apk/res/android"),
                    ("tools","http://schemas.android.com/tools"),
                    ("xliff","urn:oasis:names:tc:xliff:document:1.2"),
                    ("app","http://schemas.android.com/apk/res-auto")]:
    ET.register_namespace(prefix, uri)
PROJ=os.path.expanduser("~/workspace/lumiya-build38-release-line")
AARRES=os.path.expanduser("~/workspace/lumiya-rebuild-work/aarres"); DST=os.path.expanduser("~/workspace/lumiya-build38-release-line/build-tools/merged-res")
PREFERRED=["coordinatorlayout-1.2.0","material-1.12.0","appcompat-1.7.0","appcompat-resources-1.7.0","constraintlayout-2.2.0",
"recyclerview-1.3.2","fragment-1.8.5","activity-1.8.1","core-1.13.1","core-ktx-1.13.1"]
aars=[a for a in PREFERRED if os.path.isdir(os.path.join(AARRES,a))]
aars+=sorted(a for a in os.listdir(AARRES) if a not in aars)
sources=[os.path.join(PROJ,"app/src/main/res")]+[os.path.join(AARRES,a,"res") for a in aars]
if os.path.exists(DST): shutil.rmtree(DST)
os.makedirs(DST)
# ---- file resources: first wins ----
file_collisions=[]
for src in sources:
    for root,dirs,files in os.walk(src):
        rel=os.path.relpath(root,src); base=os.path.basename(root)
        if base.startswith("values"): continue
        for f in files:
            rp=os.path.join(rel,f) if rel!="." else f
            dst=os.path.join(DST,rp)
            if os.path.exists(dst):
                if open(dst,'rb').read()!=open(os.path.join(root,f),'rb').read(): file_collisions.append(rp)
                continue
            os.makedirs(os.path.dirname(dst),exist_ok=True)
            shutil.copy2(os.path.join(root,f),dst)
print("file collisions with differing content:", len(file_collisions), file_collisions[:10])
# ---- values: item-level merge per config dir ----
def key_of(ch):
    name=ch.get("name")
    if ch.tag=="item" and ch.get("type"): return (ch.get("type"), name)
    if ch.tag=="public": return ("public", (ch.get("type") or "")+":"+(name or ""))
    return (ch.tag, name)
def merge_format(a,b):
    if not a: return b
    if not b: return a
    toks=[]
    for t in (a+"|"+b).split("|"):
        if t not in toks: toks.append(t)
    return "|".join(toks)
def union_children(dst, src, keyfn):
    have={keyfn(c) for c in dst}
    for c in list(src):
        k=keyfn(c)
        if k not in have:
            dst.append(copy.deepcopy(c)); have.add(k)
        else:
            # merge into existing child (for attr inside styleable: union enum children + format)
            for e in dst:
                if keyfn(e)==k:
                    if e.get("format") or c.get("format"):
                        mf=merge_format(e.get("format"), c.get("format"))
                        if mf: e.set("format", mf)
                    union_children(e, c, lambda x:(x.tag, x.get("name")))
                    break
def merge_item(existing, new):
    if existing.tag=="declare-styleable":
        union_children(existing, new, lambda c:("attr", c.get("name")) if c.tag=="attr" else (c.tag, c.get("name")))
    elif existing.tag=="attr":
        if existing.get("format") or new.get("format"):
            mf=merge_format(existing.get("format"), new.get("format"))
            if mf: existing.set("format", mf)
        union_children(existing, new, lambda c:(c.tag, c.get("name")))
    elif existing.tag=="style":
        union_children(existing, new, lambda c:("item", c.get("name")))
    # else: higher priority wins whole
def norm_cfg(d):
    parts=d.split("-")
    quals=parts[1:]
    has_swh=any(re.match(r"^(sw|w|h)\d+dp$", q) for q in quals)
    has_ldrtl="ldrtl" in quals
    out=[]
    for q in quals:
        if q=="v13" and has_swh: continue
        if q=="v17" and has_ldrtl: continue
        out.append(q)
    return "-".join([parts[0]]+out)
configs={}
for src in sources:
    if not os.path.isdir(src): continue
    for d in os.listdir(src):
        full=os.path.join(src,d)
        if os.path.isdir(full) and d.startswith("values"):
            for f in os.listdir(full):
                if f.endswith(".xml"): configs.setdefault(norm_cfg(d),[]).append(os.path.join(full,f))
item_collisions=[]
for cfg, files in sorted(configs.items()):
    items={}; order=[]
    for path in files:
        try: tree=ET.parse(path)
        except Exception as e: print("skip unparsable", path, e); continue
        for ch in tree.getroot():
            if ch.tag is ET.Comment or not isinstance(ch.tag,str): continue
            k=key_of(ch)
            if k[1] is None and k[0]!="public": continue
            if k not in items:
                items[k]=copy.deepcopy(ch); order.append(k)
            else:
                old=ET.tostring(items[k],encoding="unicode"); new=ET.tostring(ch,encoding="unicode")
                if old!=new: item_collisions.append((cfg,)+k)
                merge_item(items[k], ch)
    # normalize attrs: union all definitions (standalone + inline in styleables) into standalone attrs,
    # styleable children become bare references
    standalone={k[1]: items[k] for k in order if k[0]=="attr"}
    defs={}
    def union_def(dst, src):
        if dst.get("format") or src.get("format"):
            mf=merge_format(dst.get("format"), src.get("format"))
            if mf: dst.set("format", mf)
        union_children(dst, src, lambda c:(c.tag, c.get("name")))
    for k in list(order):
        if k[0]!="declare-styleable": continue
        st=items[k]
        for child in list(st):
            if child.tag!="attr": continue
            nm=child.get("name")
            if nm and nm.startswith("android:"): continue
            if child.get("format") is None and len(list(child))==0: continue
            if nm not in defs:
                defs[nm]=ET.Element("attr", {"name": nm})
            union_def(defs[nm], child)
            bare=ET.Element("attr", {"name": nm})
            idx=list(st).index(child)
            st.remove(child); st.insert(idx, bare)
    for nm, d in defs.items():
        if nm in standalone:
            union_def(standalone[nm], d)
        else:
            items[("attr",nm)]=d; order.append(("attr",nm)); standalone[nm]=d
    outdir=os.path.join(DST,cfg); os.makedirs(outdir,exist_ok=True)
    root=ET.Element("resources")
    for k in order: root.append(items[k])
    ET.ElementTree(root).write(os.path.join(outdir,"values.xml"), encoding="utf-8", xml_declaration=True)
print("values configs:", len(configs), "item collisions (differing, merged):", len(item_collisions))
for c in item_collisions[:15]: print("   ", c)
