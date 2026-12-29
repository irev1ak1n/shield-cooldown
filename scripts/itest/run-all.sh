#!/bin/bash
cd /d/mc-dev/shield-cooldown
for x in "$@"; do
  mc=${x%%:*}; jv=${x##*:}
  scripts/itest/run.sh $mc $jv > /d/mc-dev/itest/run-$mc.out 2>&1
  # make sure nothing of this test is left running before the next version
  powershell -c "Get-CimInstance Win32_Process | Where-Object { \$_.CommandLine -match 'mc-dev' -and \$_.CommandLine -match 'server.jar|fabric.dli.config' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }"
  sleep 5
done
