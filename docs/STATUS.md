# Project status (development paused)

Paused on request. No Minecraft clients, servers, Gradle daemons or build processes from this project are running. Nothing has been published to Modrinth or CurseForge.

## Done

- Shared logic in `core/` (shield state, cooldown from item-cooldown fraction, opponent tracking, durability, config model, HUD visibility rules, session reset) with **41 unit tests, all passing** (`cd core && gradle test`).
- Mod code in `src/common` (HUD renderer, config screen rows, config file store, mixin for entity event 30, attack hook) plus small per-version adapters in `src/compat/g1..g6`:
  - g1 1.20 - 1.21.1, g2 1.21.2 - 1.21.4, g2b 1.21.5, g3 1.21.6 - 1.21.8, g4 1.21.9 - 1.21.10, g6 1.21.11, g5 26.3
- Config screen (key K), 3 styles, colors, position, scale, opacity, durability, low-durability warning, sound, opponent tracking, reset, validation, persistence.
- Dev-only integration driver (`src/itest`, not in the jar) and scripts in `scripts/`.
- Release tooling: `scripts/make-release.py` (manifest, checksums, README table, duplicate and metadata checks), `scripts/check-refs.py` (headless check that a remapped jar only references classes/members that exist in that Minecraft version; written, **not yet run successfully**).
- Docs: README, CHANGELOG, Modrinth/CurseForge text in `docs/`, manual checklist for 26.3 in `docs/MANUAL_TEST_26.3.md`.

## Compatibility status (be careful what this means)

| Level | Versions |
|---|---|
| Compiled and jar built, all 20 | 1.20, 1.20.1 - 1.20.6, 1.21 - 1.21.11, 26.3 |
| Clean final build with the build marker (latest source) | 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.11, 26.3 (jars in `D:\mc-dev\final\<mc>\`) |
| Real client launched in the dev environment, mixin applied, config screen opened and closed, no errors from this mod | all 20 (one run each) |
| Scripted two-client PvP scenario on real clients against a vanilla server with no mod on it | 1.20.1 only. Results seen during the run: states HIDDEN/READY/BLOCKING/DISABLED, ~99-tick cooldown, offhand, durability and low warning, respawn, dimension change, opponent timer started only after a disabling axe hit. The raw logs of that run were not kept, so it should be treated as seen, not archived. |
| Production (remapped) jar launched | none |
| Hand-tested | none (owner will test 26.3) |

Not verified at all: multiple opponents on a real client (only unit tests), GUI scale / resolution beyond a few screenshots on 1.20.1, memory and performance measurements, reconnect, any version other than 1.20.1 for the scripted scenario.

## Known issues found

- C: drive is almost full. Gradle home for this project is now `D:\mc-dev\gradle-home`; temp is `D:\mc-dev\tmp`. Per-version Loom caches I created on C: were removed; the other project's entries were left alone.
- Two copies of the 1.21.11 jar existed in work folders (different builds). Final jars now go to one folder per version and `make-release.py` fails on duplicates. No evidence was found of a wrong-version jar in this project: every jar's metadata is locked to its own Minecraft version.
- The attacker/defender scenario needs two clients and is heavy; the machine stalled when other builds ran at the same time.

## To resume (headless first)

All commands use `D:\mc-dev` tooling: JDK 17/21/25 in `tools\`, Gradle 9.9.4 (needs JDK 25 as JAVA_HOME).

1. Unit tests: `cd core && gradle test`
2. Clean builds for all 20 into `D:\mc-dev\final\<mc>\` (four lanes, no game launches):
   `scripts/build-final.sh a 1.21.6 1.21.9 1.21.2 1.20.1 1.20.5`, `b 1.21.7 1.21.10 1.21.3 1.20.2 1.21`, `c 26.3 1.21.8 1.21.4 1.20.3 1.21.1`, `d 1.21.11 1.21.5 1.20.4 1.20 1.20.6`
   (run them with `GRADLE_USER_HOME=D:/mc-dev/gradle-home`; check `D:\mc-dev\work\<lane>\logs\final-summary.txt` for `exit=0`)
3. Headless remap check per jar: `python scripts/check-refs.py <mc> <jar>` (fix the script if it reports false problems; it has not been run to completion yet).
4. Assemble the release: `python scripts/make-release.py D:/mc-dev/final/1.20 D:/mc-dev/final/1.20.1 ...` (one folder per version). It writes `dist/` (jars, `release-manifest.json`, `SHA256SUMS`, docs) and refreshes the README table from `validation/validation.json`. Do not commit `dist/jars` unless wanted.
5. Update `validation/validation.json` only with what was really run.
6. Final coordinated session, only with the owner's permission: client-side visual tests (26.3 checklist, optionally the scripted run via `scripts/itest/run-all.sh`).
7. Publishing to Modrinth / CurseForge has not been done and needs explicit approval.
