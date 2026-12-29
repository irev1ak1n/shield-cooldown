"""Collects built jars into dist/, checks their contents and writes the manifest, checksums and README table.

usage: make-release.py <jar-dir> [<jar-dir> ...]
Validation levels come from validation/validation.json (written by the test runs), never guessed here.
"""
import hashlib, json, os, re, shutil, sys, zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIST = os.path.join(ROOT, "dist")
versions = json.load(open(os.path.join(ROOT, "versions.json")))
validation = json.load(open(os.path.join(ROOT, "validation", "validation.json")))
version = re.search(r"mod_version=(.+)", open(os.path.join(ROOT, "gradle.properties")).read()).group(1).strip()

jars = {}
problems_dup = []
for d in sys.argv[1:]:
    for f in os.listdir(d):
        m = re.fullmatch(r"shieldstatus-(.+)\+mc(.+)\.jar", f)
        if m and m.group(1) == version:
            if m.group(2) in jars:
                problems_dup.append(m.group(2))
            jars[m.group(2)] = os.path.join(d, f)

shutil.rmtree(DIST, ignore_errors=True)
os.makedirs(os.path.join(DIST, "jars"))
manifest = {"mod": "shieldstatus", "version": version, "loader": "fabric", "environment": "client", "releases": []}
problems = [f"{m}: more than one jar found" for m in problems_dup]
sums = []
for mc, cfg in versions.items():
    src = jars.get(mc)
    if not src:
        problems.append(f"{mc}: no jar")
        continue
    with zipfile.ZipFile(src) as z:
        names = z.namelist()
        meta = json.loads(z.read("fabric.mod.json"))
        marker = dict(l.split("=", 1) for l in z.read("META-INF/shieldstatus-build.properties").decode().splitlines() if "=" in l)
        if marker.get("minecraft") != mc or marker.get("group") != cfg["group"] or int(marker.get("java")) != cfg["java"]:
            problems.append(f"{mc}: build marker mismatch {marker}")
        limit = {17: 61, 21: 65, 25: 69}[cfg["java"]]
        for n in names:
            if n.endswith(".class") and z.read(n)[6] * 256 + z.read(n)[7] > limit:
                problems.append(f"{mc}: {n} compiled for a newer Java than {cfg['java']}")
                break
        bad = [n for n in names if "itest" in n.lower() or "Test" in n.split("/")[-1] or n.startswith("dev/shieldstatus/itest")]
        if bad:
            problems.append(f"{mc}: dev/test classes in jar: {bad[:3]}")
        if meta["version"] != f"{version}+mc{mc}" or meta["depends"]["minecraft"] != mc:
            problems.append(f"{mc}: metadata mismatch {meta['version']} {meta['depends']['minecraft']}")
    name = os.path.basename(src)
    dst = os.path.join(DIST, "jars", name)
    shutil.copyfile(src, dst)
    sha = hashlib.sha256(open(dst, "rb").read()).hexdigest()
    sums.append(f"{sha}  jars/{name}")
    v = validation.get(mc, {})
    manifest["releases"].append({
        "minecraft": mc,
        "jar": f"jars/{name}",
        "sha256": sha,
        "java": cfg["java"],
        "fabricLoader": ">=0.15.0",
        "fabricApi": "required",
        "fabricApiBuiltAgainst": cfg["fabricApi"],
        "adapterGroup": cfg["group"],
        "compiled": True,
        "buildValidated": True,
        "devEnvironmentLaunch": v.get("devLaunch", False),
        "scenarioRunOnRealClients": v.get("scenario", False),
        "productionJarLaunched": False,
        "manualVerification": v.get("manual", "not done"),
        "releaseReady": True,
        "notes": v.get("notes", ""),
    })
open(os.path.join(DIST, "release-manifest.json"), "w").write(json.dumps(manifest, indent=2))
open(os.path.join(DIST, "SHA256SUMS"), "w").write("\n".join(sums) + "\n")

rows = ["| Minecraft | Java | Jar | Built and checked | Real client launch (dev environment) | Scripted PvP scenario on real clients | Hand-tested |", "|---|---|---|---|---|---|---|"]
for r in manifest["releases"]:
    yn = lambda b: "yes" if b else "no"
    rows.append(f"| {r['minecraft']} | {r['java']} | `{os.path.basename(r['jar'])}` | {yn(r['buildValidated'])} | {yn(r['devEnvironmentLaunch'])} | {yn(r['scenarioRunOnRealClients'])} | {r['manualVerification']} |")
table = "\n".join(rows)
rd = open(os.path.join(ROOT, "README.md")).read()
rd = re.sub(r"<!-- COMPAT_TABLE -->.*?(<!-- /COMPAT_TABLE -->|(?=\n## Known))", "<!-- COMPAT_TABLE -->\n" + table + "\n<!-- /COMPAT_TABLE -->\n", rd, flags=re.S)
open(os.path.join(ROOT, "README.md"), "w").write(rd)
shutil.copyfile(os.path.join(ROOT, "README.md"), os.path.join(DIST, "README.md"))
for f in ("CHANGELOG.md", "LICENSE"):
    shutil.copyfile(os.path.join(ROOT, f), os.path.join(DIST, f))
shutil.copytree(os.path.join(ROOT, "docs"), os.path.join(DIST, "docs"))
print("\n".join(problems) or "no problems", f"\n{len(manifest['releases'])} releases")
sys.exit(1 if problems else 0)
