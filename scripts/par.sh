#!/bin/bash
# usage: par.sh <workdir-name> task v1 v2 ...  -- runs in a synced copy so builds can run in parallel
ROOT=/d/mc-dev/shield-cooldown
W=/d/mc-dev/work/$1; shift
mkdir -p $W
for f in src core/src core/build.gradle versions.json build.gradle settings.gradle gradle.properties LICENSE; do
  mkdir -p $W/$(dirname $f); rm -rf $W/$f; cp -r $ROOT/$f $W/$f
done
export JAVA_HOME=D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2
export GRADLE_USER_HOME=D:/mc-dev/gradle-home
export TEMP=D:/mc-dev/tmp TMP=D:/mc-dev/tmp
export GRADLE_OPTS="-Djava.io.tmpdir=D:/mc-dev/tmp"
GRADLE=D:/mc-dev/tools/gradlex/gradle-9.9.4/bin/gradle
cd $W; mkdir -p logs
task=$1; shift
for v in "$@"; do
  $GRADLE $task -Pmc=$v --console=plain -q > logs/$task-$v.log 2>&1
  echo "$v exit=$?" | tee -a logs/summary-$task.txt
done
