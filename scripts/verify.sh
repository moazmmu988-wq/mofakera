#!/usr/bin/env bash
# Runs on a real Android emulator in CI.
#   Part 1: installs the signed release APK, launches it, checks it asks for no
#           permissions at all, screenshots the empty state, checks for crashes.
#   Part 2: runs the instrumented UI test on the emulator, which types Arabic into
#           the real app, saves, searches with a different spelling, edits, pins,
#           deletes with the confirm dialog, reopens the app and screenshots each step.
PKG=com.moaz.mofakera
mkdir -p screens
FAILED=0

fail() { echo "FAIL: $*"; FAILED=1; }
pass() { echo "PASS: $*"; }

adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

echo "== 1. install the signed release APK"
adb install -r out/mofakera.apk || fail "install failed"

echo "== 2. the release APK declares no permissions at all"
python3 - <<'PY'
import sys, zipfile
blob = zipfile.ZipFile('out/mofakera.apk').read('AndroidManifest.xml')
hits = blob.count(b'android.permission') + blob.count('android.permission'.encode('utf-16-le'))
print('PERMISSION_STRINGS=%d' % hits)
sys.exit(1 if hits else 0)
PY
if [ $? -eq 0 ]; then pass "zero permissions in the release manifest"; else fail "release manifest declares a permission"; fi

echo "== 3. launch the release APK"
adb shell am force-stop $PKG
adb logcat -c
adb shell am start -n $PKG/.MainActivity
sleep 6
adb exec-out screencap -p > screens/01-release-empty.png
if python3 scripts/ui.py has text "مفكراتك فاضية" | grep -q FOUND; then
  pass "release build shows the empty state"
else
  fail "release build did not show the empty state"
fi
CRASH_A=$(adb logcat -d | grep -c 'FATAL EXCEPTION' || true)
echo "CRASHES_AFTER_RELEASE_LAUNCH=$CRASH_A"

echo "== 4. instrumented UI flow on the emulator"
# الـAPK اللي اتثبت فوق موقّع بمفتاح الإصدار، ونسخة الاختبار موقعة بمفتاح الديبج،
# فلازم نشيله الأول قبل تثبيت نسخة الاختبار.
adb uninstall $PKG || true
gradle :app:connectedDebugAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true --no-daemon --stacktrace || fail "instrumented test failed"

echo "== 5. screenshots the test took on the device"
mkdir -p screens/device
adb pull /data/local/tmp/mofakera-shots screens/device > /dev/null 2>&1 || true
for f in $(adb shell run-as $PKG ls files/shots 2>/dev/null | tr -d '\r'); do
  adb exec-out run-as $PKG cat "files/shots/$f" > "screens/device/$f" 2>/dev/null || rm -f "screens/device/$f"
done
adb pull /sdcard/Android/data/$PKG/files/shots screens/device > /dev/null 2>&1 || true
COUNT=$(ls screens/device/*.png 2>/dev/null | wc -l | tr -d ' ')
echo "DEVICE_SCREENSHOTS=$COUNT"
ls -l screens/device || true
[ "$COUNT" -ge 5 ] && pass "device screenshots ($COUNT)" || fail "few device screenshots ($COUNT)"

echo "== 6. what the app logged on the device"
adb logcat -d | grep -E 'Mofakera|FATAL EXCEPTION' | tail -60
CRASH=$(adb logcat -d | grep -c 'FATAL EXCEPTION' || true)
echo "CRASHES=${CRASH}"
[ "${CRASH_A:-0}" = "0" ] || fail "crash after launching the release build"
[ "${CRASH:-0}" = "0" ] || fail "crash in logcat"

if [ "$FAILED" = "0" ]; then echo "VERIFY OK"; else echo "VERIFY FAILED"; exit 1; fi
