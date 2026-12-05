#!/usr/bin/env bash
set -euo pipefail

test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1

for attempt in {1..18}; do
    if timeout 15 adb shell cmd package path android >/dev/null &&
       timeout 15 adb shell cmd connectivity airplane-mode enable &&
       timeout 15 adb shell svc wifi disable &&
       [[ "$(timeout 15 adb shell settings get global airplane_mode_on | tr -d '\r')" == 1 ]]; then
        echo "Airplane mode is on and Wi-Fi is disabled on the test emulator."
        exec gradle :app:connectedPlayDebugAndroidTest
    fi
    echo "Waiting for emulator services before enabling offline mode ($attempt/18)."
    sleep 5
done

echo "Android emulator services did not confirm offline mode." >&2
exit 1
