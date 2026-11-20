#!/usr/bin/env bash
# Capture Conta Conjunta demo screenshots into docs/screenshots/.
# Requires a connected device/emulator with API 34+ and adb on PATH.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/docs/screenshots"
PKG="com.contaconjunta"
ACTIVITY="$PKG/.MainActivity"
SERIAL="${ANDROID_SERIAL:-}"
UI_XML="/tmp/contaconjunta-ui.xml"

if [[ -z "$SERIAL" ]]; then
  SERIAL="$(adb devices | awk '/\tdevice$/{print $1; exit}')"
fi
if [[ -z "$SERIAL" ]]; then
  echo "No adb device found. Connect a device/emulator and retry." >&2
  exit 1
fi

adb -s "$SERIAL" wait-for-device
mkdir -p "$OUT"

# Keep Conta Conjunta in the foreground during capture.
adb -s "$SERIAL" shell am force-stop com.remdionahora >/dev/null 2>&1 || true
adb -s "$SERIAL" shell am force-stop com.meidebolso >/dev/null 2>&1 || true

echo "Installing debug APK on $SERIAL..."
(
  cd "$ROOT"
  ./gradlew :app:installDebug
)

ensure_app() {
  adb -s "$SERIAL" shell am start -W -n "$ACTIVITY" >/dev/null
  sleep 1
}

adb -s "$SERIAL" shell pm clear "$PKG" >/dev/null
ensure_app
sleep 1

dump_ui() {
  adb -s "$SERIAL" shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb -s "$SERIAL" pull /sdcard/ui.xml "$UI_XML" >/dev/null
}

tap_text() {
  local needle="$1"
  dump_ui
  local coords
  coords="$(python3 - "$needle" "$UI_XML" <<'PY'
import re, sys
from pathlib import Path
needle = sys.argv[1]
xml = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")

def center(groups):
    x1, y1, x2, y2 = map(int, groups)
    return f"{(x1 + x2) // 2} {(y1 + y2) // 2}"

patterns = [
    r'text="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(needle),
    r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*text="%s"' % re.escape(needle),
    r'content-desc="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"' % re.escape(needle),
    r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*content-desc="%s"' % re.escape(needle),
]
for pattern in patterns:
    match = re.search(pattern, xml)
    if match:
        print(center(match.groups()[-4:]))
        raise SystemExit(0)

pattern = re.compile(
    r'text="([^"]*%s[^"]*)"[^>]*clickable="true"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'
    % re.escape(needle)
)
match = pattern.search(xml)
if match:
    print(center(match.groups()[1:]))
    raise SystemExit(0)
pattern = re.compile(
    r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*clickable="true"[^>]*text="([^"]*%s[^"]*)"'
    % re.escape(needle)
)
match = pattern.search(xml)
if match:
    print(center(match.groups()[:4]))
    raise SystemExit(0)
sys.exit(2)
PY
)" || {
    echo "Could not find on-screen text: $needle" >&2
    exit 1
  }
  # shellcheck disable=SC2086
  adb -s "$SERIAL" shell input tap $coords
  sleep 1.5
}

has_text() {
  local needle="$1"
  dump_ui
  python3 - "$needle" "$UI_XML" <<'PY'
import sys
from pathlib import Path
needle = sys.argv[1]
xml = Path(sys.argv[2]).read_text(encoding="utf-8", errors="ignore")
sys.exit(0 if needle in xml else 1)
PY
}

swipe_up() {
  # Keep the gesture inside the content area (avoid system gesture bar).
  adb -s "$SERIAL" shell input swipe 670 1600 670 750 400
  sleep 1.0
}

swipe_down() {
  adb -s "$SERIAL" shell input swipe 670 750 670 1600 400
  sleep 1.0
}

shot() {
  local name="$1"
  adb -s "$SERIAL" exec-out screencap -p > "$OUT/$name"
  echo "Wrote $OUT/$name"
}

scroll_until() {
  local needle="$1"
  local attempts="${2:-14}"
  local i
  for ((i = 0; i < attempts; i++)); do
    if has_text "$needle"; then
      return 0
    fi
    # If another app stole focus, bring Conta Conjunta back.
    if ! has_text "Conta Conjunta" && ! has_text "Despesas da casa" && ! has_text "Fechamento do mês" && ! has_text "Escolha o perfil"; then
      ensure_app
    fi
    swipe_up
  done
  echo "Could not scroll to text: $needle" >&2
  exit 1
}

scroll_to_top() {
  local marker="$1"
  local i
  for ((i = 0; i < 16; i++)); do
    if has_text "$marker"; then
      return 0
    fi
    swipe_down
  done
  echo "Could not scroll back to: $marker" >&2
  exit 1
}

rm -f "$OUT"/*.png
touch "$OUT/.gitkeep"

# Wait until the profile chooser is interactive (post DataStore load).
scroll_until "Membro" 25

shot "01-profile-selection.png"

tap_text "Membro"
sleep 1.5
shot "02-member-add-expense.png"

swipe_up
swipe_up
shot "03-member-totals-balances.png"

swipe_up
swipe_up
shot "04-member-filters.png"

swipe_up
swipe_up
swipe_up
shot "05-member-expense-list.png"

# Fresh launch for Organizador (avoids brittle scroll-to-top on the long member list).
adb -s "$SERIAL" shell am force-stop "$PKG" >/dev/null
adb -s "$SERIAL" shell pm clear "$PKG" >/dev/null
adb -s "$SERIAL" shell am start -W -n "$ACTIVITY" >/dev/null
sleep 2
scroll_until "Organizador" 25
tap_text "Organizador"
sleep 1.5
shot "06-organizer-home.png"

swipe_up
swipe_up
shot "07-organizer-members-ledger.png"

swipe_up
swipe_up
swipe_up
swipe_up
shot "08-organizer-settlement-close.png"

adb -s "$SERIAL" shell am force-stop "$PKG" >/dev/null
adb -s "$SERIAL" shell pm clear "$PKG" >/dev/null
adb -s "$SERIAL" shell am start -W -n "$ACTIVITY" >/dev/null
sleep 2
scroll_until "Resetar demonstração" 25
# Toggle demo controls so this frame is distinct from profile selection.
tap_text "Forçar falha de rede"
sleep 0.8
tap_text "Latência demo: 250 ms"
sleep 0.8
shot "09-demo-controls.png"

echo "Done. Screenshots are in $OUT"
ls -1 "$OUT"
