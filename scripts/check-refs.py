"""Headless check of a remapped jar: every net/minecraft class, method and field it references must exist
(possibly inherited) in that Minecraft version's runtime jar (intermediary names, or the unobfuscated jar for 26.x).
usage: check-refs.py <mc> <jar>"""
import glob, re, subprocess, sys, os

mc, jar = sys.argv[1], sys.argv[2]
JP = "D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2/bin/javap"
home = "D:/mc-dev/gradle-home/caches/fabric-loom"
if mc.startswith("26."):
    mcjar = f"{home}/{mc}/minecraft-merged.jar"
else:
    c = [p for p in glob.glob(f"{home}/minecraftMaven/net/minecraft/minecraft-merged-intermediary/**/*.jar", recursive=True) if f"/{mc}-" in p.replace("\\", "/") or f"/{mc}/" in p.replace("\\", "/")]
    c = [p for p in c if "sources" not in p]
    mcjar = c[0] if c else None
if not mcjar or not os.path.exists(mcjar):
    print("NO-REFERENCE-JAR", mc); sys.exit(2)

import zipfile
names = [n[:-6] for n in zipfile.ZipFile(jar).namelist() if n.endswith(".class") and n.startswith("dev/")]
out = subprocess.run([JP, "-v", "-p", "-cp", jar] + [n.replace("/", ".") for n in names], capture_output=True, text=True).stdout
refs = set()
for m in re.finditer(r"(?:Methodref|InterfaceMethodref|Fieldref)\s+#\d+\.#\d+\s+// ([^\s]+)\.([^\s.:]+):(\S+)", out):
    owner, name, desc = m.groups()
    if owner.startswith("net/minecraft/") or owner.startswith("com/mojang/"):
        refs.add((owner, name, desc))
classes = set(re.findall(r"= Class\s+#\d+\s+// (net/minecraft/[\w/$]+|com/mojang/[\w/$]+)", out))

cache = {}
def info(cls):
    if cls in cache:
        return cache[cls]
    r = subprocess.run([JP, "-p", "-s", "-cp", mcjar, cls.replace("/", ".")], capture_output=True, text=True)
    if r.returncode != 0 or not r.stdout.strip():
        cache[cls] = None
        return None
    txt = r.stdout
    supers = []
    h = re.search(r"(?:class|interface|enum|record)\s+\S+(?:<[^{]*?>)?(?:\s+extends\s+([^{]+?))?(?:\s+implements\s+([^{]+?))?\s*\{", txt, re.S)
    if h:
        for g in h.groups():
            if g:
                supers += [re.sub(r"<.*", "", x.strip()).replace(".", "/") for x in re.split(r",\s*(?![^<]*>)", g)]
    members = set()
    lines = txt.splitlines()
    for i, l in enumerate(lines):
        d = re.search(r"descriptor:\s*(\S+)", l)
        if d and i > 0:
            nm = re.search(r"([\w$<>]+)(?:\(.*\))?;\s*$", lines[i - 1].strip())
            if nm:
                members.add((nm.group(1), d.group(1)))
    cache[cls] = (supers, members)
    return cache[cls]

def has(cls, name, desc, seen=None):
    seen = seen or set()
    if cls in seen or cls.startswith("java/"):
        return True if cls.startswith("java/") else False
    seen.add(cls)
    i = info(cls)
    if not i:
        return False
    if (name, desc) in i[1]:
        return True
    return any(has(s, name, desc, seen) for s in i[0])

bad = []
for c in sorted(classes):
    if info(c.replace(".", "/")) is None:
        bad.append(f"missing class {c}")
for owner, name, desc in sorted(refs):
    if info(owner) is None:
        continue
    if not has(owner, name, desc):
        bad.append(f"missing member {owner}.{name}{desc}")
print(f"{mc}: {len(classes)} classes, {len(refs)} member refs checked against {os.path.basename(os.path.dirname(mcjar))}/{os.path.basename(mcjar)}")
print("\n".join(bad) if bad else "OK")
sys.exit(1 if bad else 0)
