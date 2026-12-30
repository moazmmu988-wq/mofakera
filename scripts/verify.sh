#!/usr/bin/env bash
# Runs on a real Android emulator in CI: installs the release APK, writes notes in
# Arabic, searches, edits, pins, deletes, restarts the app, and checks persistence,
# logcat and the permission-free manifest.
PKG=com.moaz.mofakera
mkdir -p screens
FAILED=0

fail() { echo "FAIL: $*"; FAILED=1; }
pass() { echo "PASS: $*"; }
tap() { python3 scripts/ui.py tap "$1" "$2"; sleep 1.3; }
has() { if python3 scripts/ui.py has "$1" "$2" | grep -q FOUND; then pass "visible $2"; else fail "missing $2"; fi; }
gone() { if python3 scripts/ui.py has "$1" "$2" | grep -q FOUND; then fail "still visible $2"; else pass "gone $2"; fi; }
shot() { adb exec-out screencap -p > "screens/$1.png"; }
type_ar() {
  local b64
  b64=$(printf '%s' "$1" | base64 -w0)
  adb shell am broadcast -a ADB_INPUT_B64 --es msg "$b64" > /dev/null
  sleep 1
}

adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

echo "== 1. install the real release APK"
adb install -r out/mofakera.apk || fail "install failed"

echo "== 2. manifest declares no permissions at all"
python3 - <<'PY'
import zipfile, sys
blob = zipfile.ZipFile('out/mofakera.apk').read('AndroidManifest.xml')
hits = blob.count(b'android.permission') + blob.count('android.permission'.encode('utf-16-le'))
print('PERMISSION_STRINGS=%d' % hits)
sys.exit(1 if hits else 0)
PY
if [ $? -eq 0 ]; then pass "no permission in manifest"; else fail "manifest declares permissions"; fi

echo "== 3. helper keyboard that can type Arabic through the IME"
curl -sL -o /tmp/ADBKeyboard.apk https://raw.githubusercontent.com/senzhk/ADBKeyBoard/master/ADBKeyboard.apk
adb install -r /tmp/ADBKeyboard.apk || fail "ADBKeyboard install failed"
adb shell ime enable com.android.adbkeyboard/.AdbIME > /dev/null
DEFAULT_IME=$(adb shell settings get secure default_input_method | tr -d '\r')
echo "DEFAULT_IME=$DEFAULT_IME"

echo "== 4. first launch: empty state"
adb shell am force-stop $PKG
adb logcat -c
adb shell am start -n $PKG/.MainActivity
sleep 6
shot 01-empty
has text "مفكراتك فاضية"
has id fab_new

echo "== 5. new note: the keyboard opens on its own"
tap id fab_new
sleep 2
shot 02-new-note-keyboard
adb shell dumpsys input_method | tr -d '\r' | grep -E 'mInputShown|mCurMethodId' | head -3

echo "== 6. write Arabic notes (through the IME, not a fake tap on text)"
adb shell ime set com.android.adbkeyboard/.AdbIME > /dev/null
sleep 1
tap id editor_field
type_ar "مذاكرة رياضة كل يوم الساعة 6"
adb shell input keyevent 66
type_ar "المكان: النادي، وبعدين فطار"
shot 03-typing
tap id save
sleep 1
has text "مذاكرة رياضة كل يوم الساعة 6"

tap id fab_new
sleep 1
tap id editor_field
type_ar "قايمة مشتريات"
adb shell input keyevent 66
type_ar "لبن وعيش وجبنة وبيض"
tap id save
sleep 1

tap id fab_new
sleep 1
tap id editor_field
type_ar "فكرة تطبيق"
adb shell input keyevent 66
type_ar "تطبيق يحسب المصاريف اليومية"
tap id save
sleep 1
shot 04-three-notes
has text "قايمة مشتريات"
has text "فكرة تطبيق"

echo "== 7. newest note sits on top"
if python3 scripts/ui.py order "فكرة تطبيق" "قايمة مشتريات" | grep -q ABOVE; then pass "newest first"; else fail "order is wrong"; fi

echo "== 8. pin a note to the top"
tap text "قايمة مشتريات"
sleep 1
tap id pin
tap id save
sleep 1
shot 05-pinned
if python3 scripts/ui.py order "قايمة مشتريات" "فكرة تطبيق" | grep -q ABOVE; then pass "pinned on top"; else fail "pin did not move the note"; fi

echo "== 9. search as he types, with a different spelling"
tap id search_row
type_ar "رياضه"
shot 06-search
has text "مذاكرة رياضة كل يوم الساعة 6"
gone text "قايمة مشتريات"
tap id search_clear
sleep 1
has text "قايمة مشتريات"

echo "== 10. edit an existing note"
tap text "مذاكرة رياضة كل يوم الساعة 6"
sleep 1
adb shell input tap 540 1100
sleep 1
type_ar " وبعدين فطار"
tap id save
sleep 1
tap text "مذاكرة رياضة كل يوم الساعة 6"
sleep 1
if python3 scripts/ui.py contains "وبعدين فطار" | grep -q FOUND; then pass "edit saved"; else fail "edit lost"; fi
shot 07-edited
tap id save
sleep 1

echo "== 11. delete asks first"
tap text "فكرة تطبيق"
sleep 1
tap id delete
shot 08-delete-confirm
has text "تحذف المفكرة؟"
tap id cancel_delete
sleep 1
has id editor_field
tap id delete
tap id confirm_delete
sleep 1
shot 09-after-delete
gone text "فكرة تطبيق"

echo "== 12. close the app and open it again"
CRASH1=$(adb logcat -d | grep -c 'FATAL EXCEPTION' || true)
adb logcat -d -s Mofakera:I > /tmp/session1.log
adb shell am force-stop $PKG
sleep 1
adb logcat -c
adb shell am start -n $PKG/.MainActivity
sleep 6
shot 10-reopened
has text "قايمة مشتريات"
has text "مذاكرة رياضة كل يوم الساعة 6"
if python3 scripts/ui.py order "قايمة مشتريات" "مذاكرة رياضة كل يوم الساعة 6" | grep -q ABOVE; then pass "pin survived restart"; else fail "pin lost after restart"; fi
adb logcat -d -s Mofakera:I > /tmp/session2.log
grep 'LOADED' /tmp/session2.log || fail "no LOADED line after restart"

echo "== 13. what the app logged"
cat /tmp/session1.log
cat /tmp/session2.log
SAVED=$(grep -c 'SAVED' /tmp/session1.log || true)
DELETED=$(grep -c 'DELETED' /tmp/session1.log || true)
echo "SAVED_EVENTS=$SAVED DELETED_EVENTS=$DELETED"
[ "$SAVED" -ge 4 ] || fail "too few save events ($SAVED)"
[ "$DELETED" -ge 1 ] || fail "no delete event"

echo "== 14. no crashes"
CRASH2=$(adb logcat -d | grep -c 'FATAL EXCEPTION' || true)
echo "CRASHES_SESSION1=${CRASH1:-0} CRASHES_SESSION2=${CRASH2:-0}"
[ "${CRASH1:-0}" = "0" ] || fail "crash in first session"
[ "$CRASH2" = "0" ] || fail "crash after restart"

if [ "$FAILED" = "0" ]; then echo "VERIFY OK"; else echo "VERIFY FAILED"; exit 1; fi
