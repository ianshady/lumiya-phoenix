import re
rec=open("/home/hatch/workspace/lumiya-phoenix-project/app/src/main/java/com/lumiyaviewer/lumiya/R.java").read()
glob=set()
for line in open("/tmp/verify/symbols.txt"):
    m=re.match(r"int\[\] (\w+) (\S+) ", line) or re.match(r"int (\w+) (\S+) ", line)
    if m: glob.add((m.group(1), m.group(2)))
# styleable arrays in recovered R
arrays={}
for m in re.finditer(r"public static final int\[\] (\w+) = \{([^}]*)\};", rec):
    name, body = m.group(1), m.group(2)
    attrs=[]
    for e in body.split(","):
        e=e.strip()
        if not e: continue
        mm=re.match(r"(?:([\w.]+)\.)?R\.attr\.(\w+)$", e)
        if mm:
            pkg, an = mm.group(1) or "", mm.group(2)
            attrs.append(("android:"+an) if pkg=="android" else an)
        else:
            attrs.append(("RAW", e))
    arrays[name]=attrs
missing={n:a for n,a in arrays.items() if ("styleable",n) not in glob}
print("recovered styleables:", len(arrays), "missing from table:", len(missing))
out=['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
unres=[]
for n, attrs in sorted(missing.items()):
    out.append('    <declare-styleable name="%s">'%n)
    for a in attrs:
        if isinstance(a, tuple): unres.append((n,a)); continue
        out.append('        <attr name="%s"/>'%a)
        if not a.startswith("android:") and ("attr",a) not in glob: unres.append((n,a))
    out.append("    </declare-styleable>")
out.append("</resources>")
open("/tmp/verify/merged-res/values/recovered_styleables.xml","w").write("\n".join(out)+"\n")
print("unresolvable entries:", unres)
