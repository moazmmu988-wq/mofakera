#!/usr/bin/env python3
"""Find and act on UI nodes on the emulator through uiautomator.

Usage:
  ui.py tap   id|text|desc <value>     tap the centre of the first match
  ui.py has   id|text|desc <value>     exit 0 when a match exists
  ui.py order <text A> <text B>        exit 0 when A sits above B
  ui.py count id|text|desc <value>     print how many matches exist
  ui.py contains <substring>           exit 0 when any node text contains it
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

REMOTE = "/sdcard/window_dump.xml"
LOCAL = "/tmp/window_dump.xml"
ATTR = {"id": "resource-id", "text": "text", "desc": "content-desc"}


def dump():
    for _ in range(5):
        subprocess.run(["adb", "shell", "uiautomator", "dump", REMOTE],
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        r = subprocess.run(["adb", "pull", REMOTE, LOCAL],
                           stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        if r.returncode == 0:
            try:
                return ET.parse(LOCAL).getroot()
            except Exception:
                pass
        time.sleep(1.5)
    return None


def find(root, kind, value):
    if root is None:
        return []
    attr = ATTR[kind]
    return [n for n in root.iter("node") if (n.get(attr) or "") == value]


def center(node):
    nums = [int(x) for x in re.findall(r"-?\d+", node.get("bounds", "[0,0][0,0]"))]
    return (nums[0] + nums[2]) // 2, (nums[1] + nums[3]) // 2


def main():
    if len(sys.argv) < 2:
        print("no command")
        return 2
    cmd = sys.argv[1]
    root = dump()
    if root is None:
        print("DUMP_FAILED")
        return 3

    if cmd == "tap":
        hits = find(root, sys.argv[2], sys.argv[3])
        if not hits:
            print("NOT_FOUND " + sys.argv[3])
            return 2
        x, y = center(hits[0])
        print("TAP %s %d,%d" % (sys.argv[3], x, y))
        subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)], check=False)
        return 0

    if cmd == "has":
        hits = find(root, sys.argv[2], sys.argv[3])
        print("FOUND" if hits else "MISSING")
        return 0 if hits else 1

    if cmd == "count":
        print(len(find(root, sys.argv[2], sys.argv[3])))
        return 0

    if cmd == "contains":
        want = sys.argv[2]
        for n in root.iter("node"):
            for attr in ("text", "content-desc"):
                if want in (n.get(attr) or ""):
                    print("FOUND")
                    return 0
        print("MISSING")
        return 1

    if cmd == "order":
        a = find(root, "text", sys.argv[2])
        b = find(root, "text", sys.argv[3])
        if not a or not b:
            print("ORDER_MISSING a=%d b=%d" % (len(a), len(b)))
            return 2
        ya = center(a[0])[1]
        yb = center(b[0])[1]
        print("ABOVE" if ya < yb else "BELOW")
        return 0 if ya < yb else 1

    print("unknown command " + cmd)
    return 2


if __name__ == "__main__":
    sys.exit(main())
