#!/usr/bin/env bash
#
# Install an iTerm2 profile named "OpenCode" that uses an Ubuntu Mono font,
# plus zsh helpers that launch OpenCode in a new tab with that profile.
# iTerm's default profile/font is left untouched. Safe to re-run.
#
# Usage:
#   scripts/install-iterm-opencode.sh
#
# Then open a new shell (or `source ~/.zshrc`) and run `opencode`.

set -euo pipefail

PROFILE_NAME="OpenCode"
PROFILE_GUID="6711233D-BE89-4706-9C26-D8BE3226F7D6"
PROFILE_DIR="$HOME/Library/Application Support/iTerm2/DynamicProfiles"
PROFILE_PATH="$PROFILE_DIR/OpenCode.json"
ZSHRC="$HOME/.zshrc"
MARK_BEGIN="# >>> opencode-iterm-profile >>>"
MARK_END="# <<< opencode-iterm-profile <<<"

if [[ ! -d "/Applications/iTerm.app" ]]; then
  echo "iTerm2 not found at /Applications/iTerm.app; install it first." >&2
  exit 1
fi

# Pick an Ubuntu font that is actually installed. Prefer the monospace
# Powerline derivative used on the original machine, then plain Ubuntu Mono,
# then proportional Ubuntu (with a warning: it breaks TUI alignment).
FONT_DB="$(system_profiler SPFontsDataType 2>/dev/null || true)"
has_font() { grep -q "[[:space:]]$1:" <<<"$FONT_DB"; }

if has_font "UbuntuMonoDerivativePowerline-Bold" &&
   has_font "UbuntuMonoDerivativePowerline-Regular"; then
  NORMAL_FONT="UbuntuMonoDerivativePowerline-Bold 20"
  NONASCII_FONT="UbuntuMonoDerivativePowerline-Regular 18"
elif has_font "UbuntuMono-Regular"; then
  NORMAL_FONT="UbuntuMono-Regular 20"
  NONASCII_FONT="UbuntuMono-Regular 20"
elif has_font "UbuntuMonoDerivativePowerline-Regular"; then
  NORMAL_FONT="UbuntuMonoDerivativePowerline-Regular 20"
  NONASCII_FONT="UbuntuMonoDerivativePowerline-Regular 20"
elif has_font "Ubuntu-Regular"; then
  echo "Warning: only proportional Ubuntu is installed; the TUI will misalign." >&2
  echo "         Install a monospace variant: brew install --cask font-ubuntu-mono" >&2
  NORMAL_FONT="Ubuntu-Regular 20"
  NONASCII_FONT="Ubuntu-Regular 20"
else
  echo "No Ubuntu font found." >&2
  echo "Install one first, for example:" >&2
  echo "  brew install --cask font-ubuntu-mono" >&2
  exit 1
fi

echo "Using font: $NORMAL_FONT"

mkdir -p "$PROFILE_DIR"

python3 - "$PROFILE_PATH" "$PROFILE_NAME" "$PROFILE_GUID" "$NORMAL_FONT" "$NONASCII_FONT" <<'PY'
import json
import os
import sys

path, name, guid, normal, nonascii = sys.argv[1:6]

data = {"Profiles": []}
if os.path.exists(path):
    try:
        with open(path, encoding="utf-8") as f:
            data = json.load(f)
    except Exception:
        os.replace(path, path + ".bak")
        print(f"Backed up unreadable profile to {path}.bak", file=sys.stderr)

if not isinstance(data, dict):
    data = {}

profiles = [p for p in data.get("Profiles", []) if p.get("Name") != name]
profiles.append({
    "Name": name,
    "Guid": guid,
    "Dynamic Profile Parent Name": "Default",
    "Normal Font": normal,
    "Non Ascii Font": nonascii,
    "Rewritable": True,
})
data["Profiles"] = profiles

os.makedirs(os.path.dirname(path), exist_ok=True)
with open(path, "w", encoding="utf-8") as f:
    json.dump(data, f, indent=2)
    f.write("\n")
PY

echo "Wrote $PROFILE_PATH"

if grep -qF "$MARK_BEGIN" "$ZSHRC" 2>/dev/null; then
  echo "zsh helpers already installed in $ZSHRC; leaving them as-is."
elif grep -qE '^oc[[:space:]]*\(\)' "$ZSHRC" 2>/dev/null; then
  echo "An existing oc() was found in $ZSHRC; not adding a duplicate block."
else
  cat >> "$ZSHRC" <<'ZSH'

# >>> opencode-iterm-profile >>>
# Launch OpenCode in a new iTerm2 tab using the Ubuntu "OpenCode" profile.
oc() {
  local dir="$PWD" args=""
  (( $# )) && printf -v args ' %q' "$@"
  osascript - "$dir" "$args" <<'APPLESCRIPT'
on run argv
  set dir to item 1 of argv
  set extra to item 2 of argv
  tell application "iTerm2"
    activate
    set w to current window
    set t to (create tab w with profile "OpenCode")
    set s to current session of t
    write s text "cd " & quoted form of dir & " && opencode" & extra
  end tell
end run
APPLESCRIPT
}

# Plain `opencode`: runs in place when the session already uses the OpenCode
# profile or when the current pane is part of a split; otherwise it opens a new
# Ubuntu-font tab.
opencode() {
  if [[ "$TERM_PROGRAM" != "iTerm.app" || "$ITERM_PROFILE" == "OpenCode" ]]; then
    command opencode "$@"
    return
  fi
  local guid="${ITERM_SESSION_ID##*:}" split=""
  if [[ -n "$guid" ]]; then
    split=$(osascript -e '
on run argv
  set g to item 1 of argv
  tell application "iTerm2"
    repeat with w in windows
      repeat with t in tabs of w
        repeat with s in sessions of t
          if (id of s) is g then
            if (count of sessions of t) > 1 then return "1"
            return "0"
          end if
        end repeat
      end repeat
    end repeat
  end tell
  return "0"
end run' "$guid" 2>/dev/null)
  fi
  if [[ "$split" == "1" ]]; then
    command opencode "$@"
  else
    oc "$@"
  fi
}
# <<< opencode-iterm-profile <<<
ZSH
  echo "Added oc()/opencode() helpers to $ZSHRC"
fi

echo
echo "Done. Open a new shell (or run: source ~/.zshrc), then run: opencode"
echo "It opens a new \"$PROFILE_NAME\" tab, unless you're already in an OpenCode"
echo "session or a split pane — in those cases it runs in the current pane."
echo "Other iTerm tabs keep your default font."
