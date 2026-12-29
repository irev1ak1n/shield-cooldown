import glob, os, re, sys
d = "D:/mc-dev/itest/smoke"
for f in sorted(glob.glob(d + "/*.latest.log")):
    v = os.path.basename(f)[:-len(".latest.log")]
    t = open(f, errors="replace").read()
    ok = all(s in t for s in ("SMOKE mixin target loaded", "SMOKE config screen opened", "config screen closed, DONE"))
    ours = [l for l in t.splitlines() if "shieldstatus" in l.lower() and re.search(r"ERROR|WARN|FATAL", l) and "ITEST" not in l]
    crash = "ITEST SMOKE FAILED" in t or "Crash" in t and "crash-reports" in t
    print(f"{v:8} pass={ok and not ours and not crash} ours_errors={len(ours)}")
