#!/bin/bash
# usage: build-final.sh <workdir-name> v1 v2 ...   clean headless build per version; jar copied to D:/mc-dev/final/<mc>/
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
G=D:/mc-dev/tools/gradlex/gradle-9.9.4/bin/gradle
cd $W; mkdir -p logs
for v in "$@"; do
  rm -rf build/libs
  $G clean build -Pmc=$v --console=plain -q > logs/final-$v.log 2>&1
  rc=$?
  mkdir -p /d/mc-dev/final/$v; rm -f /d/mc-dev/final/$v/*.jar
  [ $rc -eq 0 ] && cp build/libs/shieldstatus-*+mc$v.jar /d/mc-dev/final/$v/
  echo "$v exit=$rc" >> logs/final-summary.txt
done
