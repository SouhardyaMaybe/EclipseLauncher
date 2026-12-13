#!/usr/bin/env python3
"""Assemble the delivery folder for the eclipse-chamfer icon set."""
import json
import os
import shutil
import subprocess
import sys

SRC = "/root/Launcher/EclipseLauncher/.icon-work"
PKG = "/tmp/opencode/eclipse-icons"
QA = "/tmp/opencode/qa"
DEST = "/storage/emulated/0/Documents/eclipse-launcher-icons"

SKILL = "/root/.config/opencode/skills/generate-icons/scripts"


def run(cmd):
    subprocess.run(cmd, check=True, stdout=subprocess.DEVNULL)


def main():
    if os.path.exists(DEST):
        shutil.rmtree(DEST)
    os.makedirs(DEST)

    # 1. SVG package (regenerated from scratch so the delivery is reproducible)
    run(["python3", SKILL + "/build.py", SRC + "/icons.json", "--out", PKG,
         "--framework", "svg", "--name", "@eclipse/launcher-icons"])

    # 2. Copy the package in
    for name in ("svg", "sprite.svg", "icons.css", "manifest.json", "catalog.html",
                 "package.json"):
        s = os.path.join(PKG, name)
        d = os.path.join(DEST, name)
        if os.path.isdir(s):
            shutil.copytree(s, d)
        else:
            shutil.copy2(s, d)
    shutil.copy2(os.path.join(PKG, "README.md"), os.path.join(DEST, "PACKAGE.md"))

    # 3. Android VectorDrawables
    run(["python3", SRC + "/vector.py", SRC + "/icons.json", os.path.join(DEST, "android")])

    # 4. Concept list + hand-written delivery readme
    shutil.copy2(SRC + "/CONCEPTS.md", os.path.join(DEST, "CONCEPTS.md"))
    shutil.copy2(SRC + "/README-delivery.md", os.path.join(DEST, "README.md"))

    # 5. PNG contact sheets (light + dark)
    for theme, bg in (("light", "#F5F5F5"), ("dark", "#121212")):
        svg = "%s/sheet_%s.svg" % (QA, theme)
        png = os.path.join(DEST, "preview-%s.png" % theme)
        env = dict(os.environ)
        env["LABEL"] = "1"
        subprocess.run(["python3", QA + "/sheet.py", SRC + "/icons.json", svg, "110", "13",
                        theme, "default", bg], check=True, env=env, stdout=subprocess.DEVNULL)
        subprocess.run(["node", QA + "/topng.js", svg, png], check=True, stdout=subprocess.DEVNULL)

    print("delivery assembled at %s" % DEST)


if __name__ == "__main__":
    main()
