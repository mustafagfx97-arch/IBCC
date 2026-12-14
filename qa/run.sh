set -eu
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell svc wifi disable
adb shell svc data disable
adb shell am instrument -w org.personal.ibcclibrary/.Smoke | tee report
grep IBCC_SMOKE_PASSED report || { adb logcat -d -t 400 | grep -E 'AndroidRuntime|SQLite|Smoke' || true; exit 1; }
