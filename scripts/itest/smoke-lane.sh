#!/bin/bash
# usage: smoke-lane.sh dir:ver dir:ver ...
for x in "$@"; do
  d=${x%%:*}; v=${x##*:}
  /d/mc-dev/shield-cooldown/scripts/itest/smoke.sh $d $v
done
