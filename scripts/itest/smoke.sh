#!/bin/bash
# usage: smoke.sh <workdir> <mc>   launches a real client on the title screen, opens the config screen, exits
W=/d/mc-dev/work/$1; MC=$2
ROOT=/d/mc-dev/shield-cooldown
for f in src build.gradle versions.json; do rm -rf $W/$f; cp -r $ROOT/$f $W/$f; done
mkdir -p $W/core; rm -rf $W/core/src; cp -r $ROOT/core/src $W/core/src
rm -rf $W/run-itest-smoke
export JAVA_HOME=D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2
export GRADLE_USER_HOME=D:/mc-dev/gradle-home
export TEMP=D:/mc-dev/tmp TMP=D:/mc-dev/tmp
export GRADLE_OPTS="-Djava.io.tmpdir=D:/mc-dev/tmp"
mkdir -p /d/mc-dev/itest/smoke
cd $W && timeout 600 D:/mc-dev/tools/gradlex/gradle-9.9.4/bin/gradle runClient -Pmc=$MC -Pitest=smoke --console=plain > /d/mc-dev/itest/smoke/$MC.gradle.log 2>&1
echo "$MC gradle-exit=$?"
cp $W/run-itest-smoke/logs/latest.log /d/mc-dev/itest/smoke/$MC.latest.log 2>/dev/null
