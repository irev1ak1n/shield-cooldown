"""Sets up a vanilla offline-mode test server in D:/mc-dev/itest/servers/<mc>. No mods on the server."""
import hashlib, json, os, sys, urllib.request, uuid

mc = sys.argv[1]
root = f"D:/mc-dev/itest/servers/{mc}"
os.makedirs(root, exist_ok=True)

def get(url):
    return urllib.request.urlopen(url).read()

manifest = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
entry = next(v for v in manifest["versions"] if v["id"] == mc)
meta = json.loads(get(entry["url"]))
jar = os.path.join(root, "server.jar")
if not os.path.exists(jar):
    open(jar, "wb").write(get(meta["downloads"]["server"]["url"]))

def offline_uuid(name):
    h = bytearray(hashlib.md5(("OfflinePlayer:" + name).encode()).digest())
    h[6] = (h[6] & 0x0F) | 0x30
    h[8] = (h[8] & 0x3F) | 0x80
    return str(uuid.UUID(bytes=bytes(h)))

open(os.path.join(root, "eula.txt"), "w").write("eula=true\n")
open(os.path.join(root, "server.properties"), "w").write(
    "online-mode=false\nserver-port=25599\nlevel-type=minecraft\\:flat\ngamemode=survival\ndifficulty=peaceful\n"
    "pvp=true\nspawn-protection=0\nallow-nether=true\nspawn-monsters=false\nspawn-animals=false\n"
    "enable-command-block=false\nview-distance=6\nsimulation-distance=6\nmotd=shieldstatus-itest\n"
    "level-name=world\nenforce-secure-profile=false\nenable-rcon=false\n"
)
ops = [{"uuid": offline_uuid(n), "name": n, "level": 4, "bypassesPlayerLimit": False} for n in ("Defender", "Attacker")]
json.dump(ops, open(os.path.join(root, "ops.json"), "w"))
print(root)
