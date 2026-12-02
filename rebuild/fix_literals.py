import os, re, sys

W = os.path.expanduser("~/workspace/lumiya-rebuild-work")
PROJ = os.path.expanduser("~/workspace/lumiya-phoenix-project")

# original id -> (type, name)
orig = {}
for line in open(W + "/orig-dump.txt", encoding="utf8", errors="replace"):
    m = re.search(r"resource 0x([0-9a-f]+) (\w+)/(\S+)$", line.strip())
    if m:
        orig[int(m.group(1), 16)] = (m.group(2), m.group(3).replace(".", "_"))
print("original resources:", len(orig))

# my (type, name) set from symbols.txt
mine = set()
for line in open(W + "/symbols.txt", encoding="utf8"):
    m = re.match(r"int\[\] (\w+) (\S+) ", line) or re.match(r"int (\w+) (\S+) ", line)
    if m:
        mine.add((m.group(1), m.group(2).replace(".", "_")))
print("my symbols:", len(mine))

def san(n):
    n = re.sub(r"[^A-Za-z0-9_$]", "_", n)
    if n and n[0].isdigit():
        n = "_" + n
    return n

LIT = re.compile(r"\b213[0-9]{7}\b|\b0x7f[0-9a-fA-F]{6}\b")
roots = [PROJ + "/app/src/main/java",
         PROJ + "/bundled-library-sources/com/google/vr",
         PROJ + "/bundled-library-sources/com/google/vrtoolkit",
         PROJ + "/bundled-library-sources/com/google/common/logging",
         PROJ + "/bundled-library-sources/org",
         PROJ + "/bundled-library-sources/com/google/protobuf"]
report_only = "--apply" not in sys.argv
unresolved = []
notmine = []
patched_files = 0
total = 0
for root in roots:
    for dirpath, dirs, files in os.walk(root):
        for f in files:
            if not f.endswith(".java"):
                continue
            p = os.path.join(dirpath, f)
            if p.endswith("/com/lumiyaviewer/lumiya/R.java"):
                continue
            src = open(p, encoding="utf8", errors="replace").read()
            hits = list(LIT.finditer(src))
            if not hits:
                continue
            def repl(m):
                global total
                total += 1
                tok = m.group(0)
                val = int(tok, 16) if tok.startswith("0x") else int(tok)
                if val not in orig:
                    unresolved.append((p, tok))
                    return tok
                typ, nm = orig[val]
                if (typ, nm) not in mine:
                    notmine.append((p, tok, typ, nm))
                    return tok
                return "com.lumiyaviewer.lumiya.R.%s.%s" % (typ, san(nm))
            new = LIT.sub(repl, src)
            if new != src:
                patched_files += 1
                if not report_only:
                    open(p, "w", encoding="utf8").write(new)
print("literal sites:", total, "| files patched:", patched_files)
print("unresolved (not an original resource id):", len(unresolved))
for p, t in unresolved[:15]:
    print("  ", t, p.replace(PROJ, ""))
print("resolved in original but MISSING from my table:", len(notmine))
for p, t, typ, nm in notmine[:15]:
    print("  ", t, typ + "/" + nm, p.replace(PROJ, ""))
