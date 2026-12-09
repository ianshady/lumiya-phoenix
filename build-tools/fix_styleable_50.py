import os, re, sys, zipfile

W = os.path.expanduser("~/workspace/lumiya-rebuild-work")
GEN = "/home/hatch/workspace/lumiya-build39-release-line/build-tools/gen-50"

# global attr field-name -> id, from all gen2 R.java attr classes
attr_id = {}
RJAVA = re.compile(r"public static final int (\w+) = (\d+);")
for dirpath, dirs, files in os.walk(GEN):
    for f in files:
        if f != "R.java":
            continue
        src = open(os.path.join(dirpath, f), encoding="utf8").read()
        m = re.search(r"public static final class attr \{(.*?)\n  \}", src, re.S)
        if m:
            for name, val in RJAVA.findall(m.group(1)):
                attr_id[name] = int(val)
print("app attr fields:", len(attr_id))

# framework attrs from android.jar
import subprocess
AJ = os.path.expanduser("~/workspace/tools/android-sdk/platforms/android-34/android.jar")
out = subprocess.run([os.path.expanduser("~/workspace/tools/jdk-17.0.21.1+2/bin/javap"),
                      "-constants", "-cp", AJ, "android.R$attr"],
                     capture_output=True, text=True).stdout
fw = 0
for name, val in re.findall(r"public static final int (\w+) = (\d+);", out):
    attr_id.setdefault("android_" + name, int(val))
    fw += 1
print("framework attrs added:", fw)

# styleable arrays from symbols.txt (authoritative order)
arrays = {}
for line in open("/home/hatch/workspace/lumiya-runtoggle-build/build-tools/symbols-rt.txt", encoding="utf8"):
    m = re.match(r"int\[\] styleable (\S+) \{([^}]*)\}", line)
    if m:
        body = m.group(2).strip()
        arrays[m.group(1)] = [int(x.strip(), 16) for x in body.split(",")] if body else []
print("styleables in symbols:", len(arrays))

IDX = re.compile(r"(public static final int (\w+) = )(\d+)(;)")
fixed = 0
wrong = 0
unresolved = []
for dirpath, dirs, files in os.walk(GEN):
    for f in files:
        if f != "R.java":
            continue
        p = os.path.join(dirpath, f)
        src = open(p, encoding="utf8").read()
        m = re.search(r"(public static final class styleable \{)(.*?)(\n  \})", src, re.S)
        if not m:
            continue
        body = m.group(2)
        def repl(mm):
            global fixed, wrong
            field = mm.group(2)
            cands = []
            for sname, arr in arrays.items():
                if field.startswith(sname + "_"):
                    afield = field[len(sname) + 1:]
                    if afield in attr_id and attr_id[afield] in arr:
                        cands.append((len(sname), arr.index(attr_id[afield])))
            if cands:
                cands.sort()
                pos = cands[-1][1]
                if pos != int(mm.group(3)):
                    wrong += 1
                fixed += 1
                return mm.group(1) + str(pos) + mm.group(4)
            unresolved.append((p, field))
            return mm.group(0)
        newbody = IDX.sub(repl, body)
        if newbody != body:
            open(p, "w", encoding="utf8").write(src[:m.start(2)] + newbody + src[m.end(2):])
print("index constants processed:", fixed, "| values changed:", wrong)
print("unresolved:", len(unresolved))
for p, f in unresolved[:20]:
    print("   ", f, p.replace(GEN, ""))
