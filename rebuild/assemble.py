import zipfile, os, shutil, sys

W = os.path.expanduser("~/workspace/lumiya-rebuild-work")
PROJ = os.path.expanduser("~/workspace/lumiya-phoenix-project")

shutil.copy2(W + "/base.apk", W + "/unsigned.apk")
added = {"dex": 0, "so": 0, "assets": 0, "jarres": 0}
skipped_dup = []
with zipfile.ZipFile(W + "/unsigned.apk", "a", zipfile.ZIP_DEFLATED) as z:
    have = set(z.namelist())
    for f in sorted(os.listdir(W + "/dex")):
        z.write(os.path.join(W + "/dex", f), f); added["dex"] += 1; have.add(f)
    jniroot = os.path.join(PROJ, "app/src/main/jniLibs")
    for abi in sorted(os.listdir(jniroot)):
        for f in sorted(os.listdir(os.path.join(jniroot, abi))):
            arc = "lib/%s/%s" % (abi, f)
            z.write(os.path.join(jniroot, abi, f), arc); added["so"] += 1; have.add(arc)
    aroot = os.path.join(PROJ, "app/src/main/assets")
    for root, dirs, files in os.walk(aroot):
        for f in files:
            full = os.path.join(root, f)
            arc = "assets/" + os.path.relpath(full, aroot)
            z.write(full, arc); added["assets"] += 1; have.add(arc)
    # jar resources: everything AGP would package from the dex-input jars --
    # non-class entries (META-INF/services, kotlin_builtins, okhttp suffix
    # list, version files...), excluding signatures and jar manifests.
    for j in sorted(os.listdir(W + "/jars")):
        if not j.endswith(".jar"):
            continue
        zj = zipfile.ZipFile(os.path.join(W + "/jars", j))
        for info in zj.infolist():
            n = info.filename
            if info.is_dir() or n.endswith(".class"):
                continue
            if n == "META-INF/MANIFEST.MF" or n.startswith("META-INF/") and (
                    n.endswith(".SF") or n.endswith(".RSA") or n.endswith(".DSA")):
                continue
            if n in have:
                skipped_dup.append((n, j))
                continue
            z.writestr(n, zj.read(n))
            have.add(n); added["jarres"] += 1
print("added:", added)
print("duplicate jar-resource paths skipped:", len(skipped_dup))
for n, j in skipped_dup[:10]:
    print("   dup:", n, "from", j)
