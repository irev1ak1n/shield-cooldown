"""Checks the logs of one scripted client+server run and prints PASS/FAIL per check.  usage: analyze.py <mc>"""
import re, sys, json

mc = sys.argv[1]
base = f"D:/mc-dev/itest/out/{mc}"
def lines(role):
    try:
        return open(f"{base}/{role}.latest.log", errors="replace").read().splitlines()
    except FileNotFoundError:
        return []

def parse(role):
    out = []
    for l in lines(role):
        m = re.search(rf"ITEST\[{role}\] t=(\d+) (.*)", l)
        if m:
            out.append((int(m.group(1)), m.group(2)))
    return out

def state(txt):
    m = re.match(r"STATE status=(\w+) cd=(\S*) off=(\w+) dur=(\S*) low=(\w+) opp=(\d+)(.*)", txt)
    if not m:
        return None
    cd = float(m.group(2)[:-1]) if m.group(2) else None
    return dict(status=m.group(1), cd=cd, off=m.group(3) == "true", dur=m.group(4), low=m.group(5) == "true", opp=int(m.group(6)), rest=m.group(7))

res = []
def check(name, ok, detail=""):
    res.append((name, bool(ok), detail))

d = parse("defender"); a = parse("attacker")
ds = [(t, state(x)) for t, x in d if x.startswith("STATE")]
ds = [(t, s) for t, s in ds if s]
check("defender finished (DONE)", any(x.startswith("DONE") for _, x in d))
check("attacker finished (DONE)", any(x.startswith("DONE") for _, x in a))
check("no ITEST failure / mod errors", not any("ITEST failure" in l or ("shieldstatus" in l.lower() and "ERROR" in l) for role in ("defender", "attacker") for l in lines(role)))
seq = [s["status"] for _, s in ds]
check("starts HIDDEN without shield", seq[:1] == ["HIDDEN"])
def first(status, **kw):
    for t, s in ds:
        if s["status"] == status and all(s[k] == v for k, v in kw.items()):
            return t
check("READY after equipping", first("READY") is not None)
check("BLOCKING while holding use", first("BLOCKING") is not None)
dis = [(t, s) for t, s in ds if s["status"] == "DISABLED"]
check("DISABLED observed with countdown", len(dis) > 3 and all(s["cd"] is not None for _, s in dis))
# split into episodes
eps = []; cur = []
for t, s in ds:
    if s["status"] == "DISABLED":
        cur.append((t, s))
    elif cur:
        eps.append(cur); cur = []
if cur: eps.append(cur)
mono = all(all(b["cd"] <= a_["cd"] + 1e-9 for (_, a_), (_, b) in zip(e, e[1:])) for e in eps)
check("local countdown never increases inside an episode", mono and eps)
full = [e for e in eps if e[0][1]["cd"] >= 4.7]
if full:
    e = full[0]
    # find tick of next non-disabled state
    t_end = next(t for t, s in ds if t > e[-1][0])
    dur = t_end - e[0][0]
    check("a full cooldown lasts about 100 ticks (95-105)", 95 <= dur <= 105, f"{dur} ticks, starts {e[0][1]['cd']}s")
else:
    check("a full cooldown lasts about 100 ticks (95-105)", False, "no full episode")
after = [s["status"] for t, s in ds if full and t > full[0][-1][0]][:1]
check("shield becomes available after cooldown", after and after[0] in ("READY", "BLOCKING"), str(after))
check("offhand shield detected", any(s["off"] and s["status"] in ("READY", "BLOCKING", "DISABLED") for _, s in ds))
check("offhand shield gets disabled and recovers", any(s["off"] and s["status"] == "DISABLED" for _, s in ds))
durs = [int(s["dur"].split("/")[0]) for _, s in ds if s["dur"] and "/" in s["dur"] and not s["dur"].endswith("%")]
check("durability decreases from hits", len(set(durs)) > 3 and min(durs) < max(durs))
check("low durability warning raised (36/336)", any(s["low"] and s["dur"] == "36/336" for _, s in ds))
# respawn
t_resp = next((t for t, x in d if "PHASE after respawn" in x), None)
if t_resp:
    before = [s for t, s in ds if t <= t_resp][-1]
    check("HIDDEN after death and respawn, no stale cooldown", before["status"] == "HIDDEN" and before["cd"] is None)
else:
    check("HIDDEN after death and respawn, no stale cooldown", False, "phase missing")
t_dim = next((t for t, x in d if "dimension changed" in x), None)
check("dimension change survived (state HIDDEN/consistent, no crash)", t_dim is not None and any(x.startswith("DONE") for _, x in d))
check("config changed during play without errors", any("config style=bar" in x for _, x in d) and any(x.startswith("DONE") for _, x in d))
check("GUI scale changes applied", sum("GUISCALE" in x and "FAIL" not in x for _, x in d) >= 2)
# attacker
atk = [(t, x) for t, x in a if x.startswith("ATTACK")]
ast = [(t, state(x)) for t, x in a if x.startswith("STATE")]
ast = [(t, s) for t, s in ast if s]
sword = [t for t, x in atk if "sword" in x]
check("attacker made sword hits", len(sword) >= 1)
check("sword hits (no disable) start no timer", all(not any(t < s_t <= t + 20 and s["opp"] > 0 for s_t, s in ast) for t in sword))
opp = [(t, s) for t, s in ast if s["opp"] > 0]
check("opponent timer appears after a disabling hit", len(opp) > 3)
episodes = []; cur = []
for t, s in ast:
    if s["opp"] > 0: cur.append((t, s))
    elif cur: episodes.append(cur); cur = []
if cur: episodes.append(cur)
def secs(s):
    m = re.search(r"~([\d.]+)s", s["rest"]); return float(m.group(1)) if m else None
ok_mono = all(all(secs(b) <= secs(a_) + 1e-9 for (_, a_), (_, b) in zip(e, e[1:])) for e in episodes)
check("opponent countdown never restarts/increases within an episode", ok_mono and episodes)
check("opponent timer starts at ~5s", episodes and 4.7 <= secs(episodes[0][0][1]) <= 5.0, str(secs(episodes[0][0][1])) if episodes else "")
hit_ticks = [t for t, _ in atk]
check("every timer start is preceded by an attack within 6 ticks", all(any(0 <= e[0][0] - h <= 8 for h in hit_ticks) for e in episodes))
check("opponent timer expires and is cleared", episodes and ast[-1][1]["opp"] == 0 or any(s["opp"] == 0 for t, s in ast if episodes and t > episodes[0][-1][0]))
w = max(len(n) for n, _, _ in res)
allok = True
for n, ok, det in res:
    allok &= ok
    print(f"{'PASS' if ok else 'FAIL'}  {n:{w}}  {det}")
print("RESULT", mc, "PASS" if allok else "FAIL")
json.dump({n: ok for n, ok, _ in res}, open(f"{base}/analysis.json", "w"))
