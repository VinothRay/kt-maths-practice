#!/usr/bin/env python3
"""Runs the installed app on an emulator the way a child would.

Finishes 20 problems in airplane mode (18 right, 2 wrong), restarts the phone,
and checks that the result is still there. Usage: phone_check.py APK SCREENSHOT_DIR
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

APP = "io.github.vinothray.mathspractice"
apk, shots = sys.argv[1], Path(sys.argv[2])
shots.mkdir(parents=True, exist_ok=True)


def adb(*args, binary=False):
    out = subprocess.run(["adb", *args], check=True, capture_output=True, timeout=180).stdout
    return out if binary else out.decode()


def screen():
    """Maps each tag on screen to its (text, centre)."""
    for _ in range(10):
        try:
            adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
            tree = ET.fromstring(adb("exec-out", "cat", "/sdcard/ui.xml"))
            break
        except (subprocess.SubprocessError, ET.ParseError):
            time.sleep(1)
    else:
        raise SystemExit("Could not read the screen")
    found = {}
    for node in tree.iter("node"):
        tag = node.get("resource-id")
        if tag:
            text = " ".join(filter(None, (n.get("text") for n in node.iter("node"))))
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
            found[tag] = (text, ((x1 + x2) // 2, (y1 + y2) // 2))
    return found


def wait_for(tag, text=""):
    for _ in range(30):
        found = screen()
        if tag in found and text in found[tag][0]:
            return found
        time.sleep(0.5)
    photo("failure")
    raise SystemExit(f"Never saw {tag!r} with {text!r}. On screen: {found}")


def tap(found, tag):
    x, y = found[tag][1]
    adb("shell", "input", "tap", str(x), str(y))


def photo(name):
    (shots / f"{name}.png").write_bytes(adb("exec-out", "screencap", "-p", binary=True))


def launch():
    adb("shell", "am", "start", "-W", "-n", f"{APP}/mathspractice.app.MainActivity")


def solve(question):
    words, amount = re.fullmatch(r"(Half|A quarter|A tenth) of (\d+)", question).groups()
    return int(amount) // {"Half": 2, "A quarter": 4, "A tenth": 10}[words]


adb("install", "-r", apk)
adb("shell", "cmd", "connectivity", "airplane-mode", "enable")
assert "enabled" in adb("shell", "cmd", "connectivity", "airplane-mode")

launch()
found = wait_for("start", "Start today's practice")
photo("1-home")
tap(found, "start")
for number in range(1, 21):
    found = wait_for("position", f"{number} of 20")
    answer = solve(found["question"][0]) + (1 if number <= 2 else 0)
    if number == 1:
        photo("2-practice")
    for digit in str(answer):
        tap(found, f"key-{digit}")
    tap(found, "key-ok")
    found = wait_for("verdict", "Not quite" if number <= 2 else "That's right!")
    if number in (2, 3):
        photo(f"3-feedback-{number}")
    tap(found, "next")
found = wait_for("score", "18 out of 20")
photo("4-results")
tap(found, "done")
wait_for("streak", "1 day in a row")

adb("reboot")
time.sleep(10)
adb("wait-for-device")
while adb("shell", "getprop", "sys.boot_completed").strip() != "1":
    time.sleep(2)
time.sleep(10)
adb("shell", "input", "keyevent", "82")
adb("shell", "wm", "dismiss-keyguard")
launch()
found = wait_for("start", "Practise again")
assert "1 day in a row" in found["streak"][0]
photo("5-after-restart")

# Parent area: choose a PIN, look at progress, then switch to Level 2.
tap(found, "parent")
for title in ("Choose", "again"):
    found = wait_for("pin-title", title)
    for digit in "4821":
        tap(found, f"key-{digit}")
wait_for("chart")
photo("6-progress")
tap(screen(), "tab-settings")
found = wait_for("level-2")
tap(found, "level-2")
photo("7-settings")
tap(screen(), "save")
wait_for("saved")
tap(screen(), "close")
tap(wait_for("start", "Practise again"), "start")
for number in range(1, 21):
    found = wait_for("position", f"{number} of 20")
    is_money = " rs" in found["question"][0]
    if is_money:
        photo("8-money")
    tap(found, "key-0")
    tap(found, "key-ok")
    found = wait_for("verdict", "Not quite")
    if is_money:
        assert "Step 2" in found["working"][0]
        photo("9-money-working")
        break
    tap(found, "next")
else:
    raise SystemExit("No money problem at Level 2")
print("Phone check passed")
