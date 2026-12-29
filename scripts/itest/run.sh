#!/bin/bash
# usage: run.sh <mc> <java-major>   runs vanilla server + defender + attacker clients, waits for both to finish
MC=$1; JV=$2
ROOT=/d/mc-dev/shield-cooldown
E=/d/mc-dev/work/e
OUT=/d/mc-dev/itest/out/$MC; mkdir -p $OUT
case $JV in 17) JH=D:/mc-dev/tools/jdk17x/jdk-17.0.21.1+2;; 21) JH=D:/mc-dev/tools/jdk21x/jdk-21.0.13.1+2;; 25) JH=D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2;; esac
python $ROOT/scripts/itest/prepare_server.py $MC >/dev/null
S=/d/mc-dev/itest/servers/$MC; rm -rf $S/world $S/logs
for f in src build.gradle versions.json; do rm -rf $E/$f; cp -r $ROOT/$f $E/$f; done
mkdir -p $E/core; rm -rf $E/core/src; cp -r $ROOT/core/src $E/core/src
rm -rf $ROOT/run-itest-* $E/run-itest-*
(cd $S && nohup $JH/bin/java -Xmx1G -jar server.jar nogui > $OUT/server.out 2>&1 &)
for i in $(seq 1 60); do grep -q "Done (" $OUT/server.out 2>/dev/null && break; sleep 2; done
export JAVA_HOME=D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2
export GRADLE_USER_HOME=D:/mc-dev/gradle-home
export TEMP=D:/mc-dev/tmp TMP=D:/mc-dev/tmp
export GRADLE_OPTS="-Djava.io.tmpdir=D:/mc-dev/tmp"
G=D:/mc-dev/tools/gradlex/gradle-9.9.4/bin/gradle
(cd $ROOT && $G compileItestJava -Pmc=$MC -Pitest=attacker --console=plain -q > $OUT/warm-attacker.log 2>&1)
(cd $E && $G compileItestJava -Pmc=$MC -Pitest=defender --console=plain -q > $OUT/warm-defender.log 2>&1)
(cd $ROOT && nohup $G runClient -Pmc=$MC -Pitest=attacker --console=plain > $OUT/attacker.gradle.log 2>&1 &)
sleep 20
(cd $E && nohup $G runClient -Pmc=$MC -Pitest=defender --console=plain > $OUT/defender.gradle.log 2>&1 &)
# wait until both logs contain DONE or timeout (12 min)
for i in $(seq 1 360); do
  d=$(grep -c "ITEST\[defender\].*DONE" $E/run-itest-defender/logs/latest.log 2>/dev/null)
  a=$(grep -c "ITEST\[attacker\].*DONE" $ROOT/run-itest-attacker/logs/latest.log 2>/dev/null)
  [ "$d" -ge 1 ] 2>/dev/null && [ "$a" -ge 1 ] && break
  sleep 2
done
sleep 5
mkdir -p $OUT/shots; cp $E/run-itest-defender/screenshots/*.png $OUT/shots/ 2>/dev/null; cp $ROOT/run-itest-attacker/screenshots/*.png $OUT/shots/ 2>/dev/null
cp $E/run-itest-defender/logs/latest.log $OUT/defender.latest.log 2>/dev/null
cp $ROOT/run-itest-attacker/logs/latest.log $OUT/attacker.latest.log 2>/dev/null
echo finished d=$d a=$a
