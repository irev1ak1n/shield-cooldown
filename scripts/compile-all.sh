#!/bin/bash
# usage: compile-all.sh task v1 v2 ...   (sequential, logs to build-logs/)
export JAVA_HOME=D:/mc-dev/tools/jdk25x/jdk-25.0.5.1+2
GRADLE=D:/mc-dev/tools/gradlex/gradle-9.9.4/bin/gradle
cd "$(dirname "$0")/.."
mkdir -p build-logs
task=$1; shift
for v in "$@"; do
  $GRADLE $task -Pmc=$v --console=plain -q > build-logs/$task-$v.log 2>&1
  echo "$v exit=$?" | tee -a build-logs/summary-$task.txt
done
