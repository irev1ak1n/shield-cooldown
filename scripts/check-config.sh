#!/bin/bash
# Compiles ShieldConfig on its own and runs validation/ConfigCheck.java. No Minecraft involved.
ROOT=/d/mc-dev/shield-cooldown
JDK=/d/mc-dev/tools/jdk25x/jdk-25.0.5.1+2/bin
GSON=$(find /d/mc-dev/gradle-home/caches -name "gson-2.10.1.jar" | head -1)
OUT=$(mktemp -d -p /d/mc-dev/tmp)
$JDK/javac -d "$(cygpath -m "$OUT")" -cp "$(cygpath -m "$GSON")" "$ROOT/src/common/java/dev/shieldstatus/ShieldConfig.java" "$ROOT/validation/ConfigCheck.java" || exit 1
$JDK/java -cp "$(cygpath -m "$OUT");$(cygpath -m "$GSON")" ConfigCheck
rc=$?
rm -rf "$OUT"
exit $rc
