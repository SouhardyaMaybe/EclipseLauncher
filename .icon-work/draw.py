#!/usr/bin/env python3
"""Draw the EclipseLauncher icon set by hand and emit icons.json.

Every icon is composed here from the geometry helpers in geom.py. Nothing is
copied from Material, Lucide, Feather or any other icon package: the family
rule is 45-degree chamfered container corners + two tones (detail = identity,
body = mass).
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from geom import (arc, arc_bar, bar, ch, chp, circle, doc, ellipse, ellipse_ring,
                  fold_tri, gear, head, octagon, path, poly, rect, ring, sheet,
                  sine_bar)

D = "detail"
B = "body"

ICONS = []


def icon(name, label, group, tags, shapes, note=None):
    entry = {"name": name, "label": label, "group": group, "tags": tags, "shapes": shapes}
    if note:
        entry["note"] = note
    ICONS.append(entry)


# =============================================================== actions

icon("add", "Add", "actions", ["plus", "new", "create"],
     [path(ch(6, 6, 12, 12, 2.6), tone=B),
      bar("M8.6,12H15.4", w=2.6, tone=D),
      bar("M12,8.6V15.4", w=2.6, tone=D)])

icon("cancel", "Cancel", "actions", ["stop", "abort", "dismiss"],
     [circle(12, 12, 8.6, tone=B),
      bar("M8,8L16,16", w=2.6, tone=D),
      bar("M16,8L8,16", w=2.6, tone=D)])

icon("clear", "Clear", "actions", ["reset", "erase", "field"],
     [path(ch(4, 6, 16, 12, 2.6), tone=B),
      bar("M8.4,8.4L15.6,15.6", w=2.4, tone=D),
      bar("M15.6,8.4L8.4,15.6", w=2.4, tone=D)])

icon("close", "Close", "actions", ["x", "dismiss", "exit"],
     [bar("M6.6,6.6L17.4,17.4", w=2.8, tone=D),
      bar("M17.4,6.6L6.6,17.4", w=2.8, tone=D)])

icon("check", "Check", "actions", ["tick", "done", "selected"],
     [bar("M5,12.6L9.6,17L19,7", w=3.0, tone=D)])

icon("check-circle", "Check circle", "actions", ["tick", "verified", "ok"],
     [ring(12, 12, 8.8, 6.6, tone=B),
      bar("M7.8,12.2L10.8,15.2L16.4,9.6", w=2.6, tone=D)])

icon("delete", "Delete", "actions", ["trash", "remove", "bin"],
     [poly([(6.2, 8.4), (17.8, 8.4), (16.8, 20.2), (7.2, 20.2)], tone=B),
      bar("M4.4,6.6H19.6", w=2.6, tone=D),
      bar("M9.4,6.6V4.4H14.6V6.6", w=2.2, tone=D)])

icon("duplicate", "Duplicate", "actions", ["copy", "clone", "repeat"],
     [path(ch(2.8, 2.8, 11.2, 13.4, 2.2), tone=B),
      doc(x=8.6, y=7.4, w=12.6, h=13.8, c=2.4, fold=5.0, tone=D)])

icon("edit", "Edit", "actions", ["pencil", "create", "modify"],
     [bar("M4.6,20.4H11.6", w=2.2, tone=B),
      poly([(8.01, 13.31), (14.59, 6.73), (17.27, 9.41), (10.69, 15.99)], tone=D),
      poly([(6.8, 17.2), (10.69, 15.99), (8.01, 13.31)], tone=B),
      poly([(14.59, 6.73), (15.86, 5.46), (18.54, 8.14), (17.27, 9.41)], tone=B)])

icon("refresh", "Refresh", "actions", ["reload", "sync", "update"],
     [arc(12, 12, 7.6, 60, 330, w=2.6, tone=D),
      head(18.8, 8.2, 0.5, 0.866, size=3.4, half=2.3, tone=D)])

icon("cached", "Cached", "actions", ["cache", "cycle", "metadata"],
     [arc(12, 12, 7.6, 210, 330, w=2.6, tone=D),
      head(18.49, 8.25, 0.5, 0.866, size=3.2, half=2.2, tone=D),
      arc(12, 12, 7.6, 30, 150, w=2.6, tone=D),
      head(5.51, 15.75, -0.5, -0.866, size=3.2, half=2.2, tone=D)])

icon("rotate", "Rotate", "actions", ["turn", "spin", "orientation"],
     [poly([(12, 6.6), (17.4, 12), (12, 17.4), (6.6, 12)], tone=B),
      arc_bar(12, 12, 8.6, 320, 40, large=1, sweep=0, w=2.4, tone=D),
      head(18.59, 6.53, 0.866, -0.5, size=2.9, half=1.9, tone=D)])

icon("restore", "Restore", "actions", ["history", "undo", "reset"],
     [circle(12, 12, 6.4, tone=B),
      bar("M12,8.2V12", w=2.4, tone=D),
      bar("M12,12L14.8,13.4", w=2.4, tone=D),
      arc_bar(12, 12, 8.0, 340, 205, large=0, sweep=0, w=2.4, tone=D),
      head(4.75, 8.62, -0.423, 0.906, size=2.8, half=1.9, tone=D)])

icon("search", "Search", "actions", ["find", "magnifier", "query"],
     [ring(10, 10, 6.6, 4.4, tone=D),
      bar("M14.9,14.9L19.8,19.8", w=2.8, tone=D)])

icon("filter", "Filter", "actions", ["funnel", "scale", "refine"],
     [poly([(3.5, 5.5), (20.5, 5.5), (13.5, 12.5), (13.5, 20), (10.5, 18), (10.5, 12.5)], tone=D)])

icon("zoom-in", "Zoom in", "actions", ["magnify", "scale", "bigger"],
     [ring(10, 10, 6.6, 4.4, tone=D),
      bar("M7.6,10H12.4", w=2.2, tone=D),
      bar("M10,7.6V12.4", w=2.2, tone=D),
      bar("M14.9,14.9L19.8,19.8", w=2.8, tone=B)])

icon("play", "Play", "actions", ["start", "launch", "run"],
     [poly([(8.5, 5.5), (18.8, 10.2), (19, 12), (18.8, 13.8), (8.5, 18.5)], tone=D)])

icon("pause", "Pause", "actions", ["hold", "stop", "suspend"],
     [rect(6.5, 5, 4, 14, rx=1.5, tone=D),
      rect(13.5, 5, 4, 14, rx=1.5, tone=D)])

icon("swap-horizontal", "Swap horizontal", "actions", ["invert", "x axis", "flip"],
     [bar("M4,9H16", w=2.4, tone=D),
      head(16.5, 9, 1, 0, size=3.2, half=2.2, tone=D),
      bar("M20,15H8", w=2.4, tone=D),
      head(7.5, 15, -1, 0, size=3.2, half=2.2, tone=D)])

icon("swap-vertical", "Swap vertical", "actions", ["invert", "y axis", "flip"],
     [bar("M9,4V16", w=2.4, tone=D),
      head(9, 16.5, 0, 1, size=3.2, half=2.2, tone=D),
      bar("M15,20V8", w=2.4, tone=D),
      head(15, 7.5, 0, -1, size=3.2, half=2.2, tone=D)])

icon("block", "Block", "actions", ["forbid", "disable", "stop"],
     [octagon(12, 12, 9, tone=B),
      bar("M7.4,7.4L16.6,16.6", w=2.8, tone=D)])

icon("touch", "Touch", "actions", ["tap", "gesture", "double tap"],
     [rect(9.8, 2.6, 4.4, 13.2, rx=2.2, tone=D),
      bar("M3.8,18.4H20.2", w=2.4, tone=B),
      bar("M5.6,13L6.9,15.1", w=2.2, tone=B),
      bar("M18.4,13L17.1,15.1", w=2.2, tone=B)])

# =============================================================== navigation

icon("arrow-back", "Arrow back", "navigation", ["back", "previous", "return"],
     [bar("M19.5,12H7.5", w=2.8, tone=D),
      head(7.2, 12, -1, 0, size=3.8, half=2.6, tone=D)])

icon("caret-down", "Caret down", "navigation", ["dropdown", "selector", "instance"],
     [poly([(6.6, 8.6), (17.4, 8.6), (12, 16.4)], tone=D)])

icon("chevron-down", "Chevron down", "navigation", ["arrow", "dropdown", "menu"],
     [bar("M7,9.6L12,14.6L17,9.6", w=2.6, tone=D)])

icon("chevron-up", "Chevron up", "navigation", ["arrow", "collapse", "menu"],
     [bar("M7,14.4L12,9.4L17,14.4", w=2.6, tone=D)])

icon("chevron-left", "Chevron left", "navigation", ["arrow", "previous", "page"],
     [bar("M15,7L10,12L15,17", w=2.6, tone=D)])

icon("chevron-right", "Chevron right", "navigation", ["arrow", "next", "page"],
     [bar("M9,7L14,12L9,17", w=2.6, tone=D)])

icon("expand-more", "Expand more", "navigation", ["expand", "open", "group"],
     [bar("M6,9L12,14.6L18,9", w=2.4, tone=D),
      bar("M6,13.4L12,19L18,13.4", w=2.4, tone=D)])

icon("expand-less", "Expand less", "navigation", ["collapse", "close", "group"],
     [bar("M6,10.6L12,5L18,10.6", w=2.4, tone=D),
      bar("M6,15L12,20.6L18,15", w=2.4, tone=D)])

icon("task-list", "Task list", "navigation", ["tasks", "queue", "jobs"],
     [chp(3.8, 6, 2.6, 2.6, c=0.7, t=1.0, tone=D),
      chp(3.8, 11, 2.6, 2.6, c=0.7, t=1.0, tone=D),
      chp(3.8, 16, 2.6, 2.6, c=0.7, t=1.0, tone=D),
      bar("M8.6,7.3H20", w=2.2, tone=B),
      bar("M8.6,12.3H20", w=2.2, tone=B),
      bar("M8.6,17.3H20", w=2.2, tone=B)])

icon("dashboard", "Dashboard", "navigation", ["content", "grid", "home"],
     [path(ch(3.5, 3.5, 7.2, 7.2, 1.6), tone=D),
      path(ch(13.3, 3.5, 7.2, 7.2, 1.6), tone=B),
      path(ch(3.5, 13.3, 7.2, 7.2, 1.6), tone=B),
      path(ch(13.3, 13.3, 7.2, 7.2, 1.6), tone=B)])

# =============================================================== files

icon("file", "File", "files", ["document", "page", "entry"],
     [doc(5, 3, 14, 18, c=3, fold=5, tone=B),
      fold_tri(5, 3, 14, 18, 5, tone=D)])

icon("document", "Document", "files", ["text", "arguments", "readme"],
     [doc(5, 3, 14, 18, c=3, fold=5, tone=B),
      fold_tri(5, 3, 14, 18, 5, tone=D),
      bar("M8.4,13H15.6", w=2.2, tone=D),
      bar("M8.4,16.6H13.4", w=2.2, tone=D)])

icon("article", "Article", "files", ["news", "post", "logs"],
     [doc(5, 3, 14, 18, c=3, fold=5, tone=B),
      fold_tri(5, 3, 14, 18, 5, tone=D),
      rect(8, 8, 8, 4.6, rx=0.8, tone=D),
      bar("M8,15.2H15.8", w=2.2, tone=D),
      bar("M8,18.2H12.8", w=2.2, tone=D)])

icon("folder", "Folder", "files", ["directory", "browse", "runtime"],
     [poly([(3, 7), (4.6, 5.4), (9.6, 5.4), (11.6, 8), (21, 8), (21, 18), (19.4, 19.6), (4.6, 19.6), (3, 18)], tone=B),
      bar("M3.2,12.6H20.8", w=2.2, tone=D)])

icon("folder-zip", "Folder zip", "files", ["archive", "modpack", "compress"],
     [poly([(3, 7), (4.6, 5.4), (9.6, 5.4), (11.6, 8), (21, 8), (21, 18), (19.4, 19.6), (4.6, 19.6), (3, 18)], tone=B),
      bar("M15.4,6.6V15.8", w=2.4, tone=D),
      rect(17.4, 7.6, 1.8, 1.8, tone=D),
      rect(17.4, 10.2, 1.8, 1.8, tone=D),
      rect(17.4, 12.8, 1.8, 1.8, tone=D),
      rect(14.3, 15.8, 2.2, 2.6, tone=D)])

icon("file-download", "File download", "files", ["import", "modpack", "fetch"],
     [path(ch(3.5, 3, 10.5, 14, 2.5), tone=B),
      bar("M16,12V17", w=2.4, tone=D),
      head(16, 18.2, 0, 1, size=3.0, half=2.1, tone=D)])

icon("download", "Download", "files", ["save", "install", "get"],
     [bar("M12,4V13", w=2.8, tone=D),
      head(12, 14.4, 0, 1, size=3.6, half=2.4, tone=D),
      bar("M5,18.6H19", w=2.4, tone=B)])

icon("cloud-download", "Cloud download", "files", ["remote", "modpack", "server"],
     [path("M5,17.6C2.8,17.6 2.8,12.2 5.8,11.6C6.4,7.6 11.4,6.2 13.4,8.8"
           "C14.6,7.2 19.4,8.2 19.8,12.2C21.8,12.8 21.8,17.6 18.6,17.6Z", tone=B),
      bar("M12,9.6V14.4", w=2.4, tone=D),
      head(12, 15.6, 0, 1, size=3.0, half=2.1, tone=D)])

icon("package", "Package", "files", ["box", "inventory", "archive"],
     [path(ch(4, 6.8, 16, 13.2, 2.6), tone=B),
      path(ch(2.8, 3.4, 18.4, 4.8, 1.4), tone=D),
      rect(9.8, 12.4, 4.4, 3, rx=1, tone=D)])

icon("texture", "Texture", "files", ["pattern", "swatch", "material"],
     [path(ch(3, 3, 18, 18, 2), tone=B),
      bar("M6.6,15.4L13.4,8.6", w=2.2, tone=D),
      bar("M10.6,17.4L17.4,10.6", w=2.2, tone=D),
      bar("M6.6,9.4L10.6,5.4", w=2.2, tone=D)])

icon("image", "Image", "files", ["picture", "resource pack", "photo"],
     [chp(3, 5, 18, 14, c=2.5, t=2.2, tone=B),
      circle(8, 9.6, 1.7, tone=D),
      poly([(6.2, 17), (11, 11.8), (15, 17)], tone=D)])

icon("map", "Map", "files", ["world map", "location", "utility"],
     [poly([(3, 6), (8.6, 3.8), (15.4, 6.4), (21, 4.2), (21, 18), (15.4, 20.2), (8.6, 17.6), (3, 19.8)], tone=B),
      circle(12, 10.4, 2.4, tone=D),
      poly([(10.2, 11.6), (13.8, 11.6), (12, 15.6)], tone=D)])

# =============================================================== content

icon("layers", "Layers", "content", ["mods", "stack", "overlays"],
     [poly([(12, 13), (20.5, 17.5), (12, 22), (3.5, 17.5)], tone=B),
      poly([(12, 8), (20.5, 12.5), (12, 17), (3.5, 12.5)], tone=B),
      poly([(12, 3), (20.5, 7.5), (12, 12), (3.5, 7.5)], tone=D)])

icon("shader", "Shader", "content", ["sun", "graphics", "render"],
     [circle(12, 12, 4, tone=D),
      bar("M12,6.5V3.5", w=2.2, tone=D),
      bar("M12,20.5V17.5", w=2.2, tone=D),
      bar("M3.5,12H6.5", w=2.2, tone=D),
      bar("M20.5,12H17.5", w=2.2, tone=D),
      bar("M7.4,7.4L9.5,9.5", w=2.2, tone=D),
      bar("M16.6,16.6L14.5,14.5", w=2.2, tone=D),
      bar("M16.6,7.4L14.5,9.5", w=2.2, tone=D),
      bar("M7.4,16.6L9.5,14.5", w=2.2, tone=D)])

icon("globe", "Globe", "content", ["worlds", "internet", "public"],
     [ring(12, 12, 9, 6.8, tone=B),
      ellipse_ring(12, 12, 3.9, 9, 1.1, tone=D),
      bar("M3.6,12H20.4", w=2.2, tone=D)])

icon("skin", "Skin", "content", ["character", "avatar", "customize"],
     [poly([(4.6, 21), (6.2, 15.4), (12, 13), (17.8, 15.4), (19.4, 21)], tone=B),
      circle(12, 7.6, 3.5, tone=D)])

icon("javascript", "JavaScript", "content", ["script", "js", "file type"],
     [path(ch(4, 4, 16, 16, 3), tone=B),
      bar("M10.5,7.6C9,7.6 8.8,9.1 8.8,10.3C8.8,11.3 8.2,12 7.2,12.1C8.2,12.2 8.8,12.9 8.8,13.9C8.8,15.1 9,16.4 10.5,16.4", w=2.2, tone=D),
      bar("M13.5,7.6C15,7.6 15.2,9.1 15.2,10.3C15.2,11.3 15.8,12 16.8,12.1C15.8,12.2 15.2,12.9 15.2,13.9C15.2,15.1 15,16.4 13.5,16.4", w=2.2, tone=D)])

icon("code", "Code", "content", ["java", "programming", "source"],
     [bar("M9.6,7L5.4,12L9.6,17", w=2.4, tone=D),
      bar("M14.4,7L18.6,12L14.4,17", w=2.4, tone=D),
      bar("M13.2,5.4L10.8,18.6", w=2.2, tone=D)])

icon("flask", "Flask", "content", ["experiment", "science", "lab"],
     [poly([(9.6, 3), (14.4, 3), (14.4, 8.6), (19, 19.6), (5, 19.6), (9.6, 8.6)], tone=B),
      poly([(7.3, 13.6), (16.7, 13.6), (18.4, 18.8), (5.6, 18.8)], tone=D),
      bar("M9,9.6H15", w=2.2, tone=D)])

icon("palette", "Palette", "content", ["theme", "colour", "appearance"],
     [circle(12, 12, 9, tone=B),
      path("M12,12V3A9,9 0 0 1 19.36,15.64Z", tone=D),
      circle(7.6, 15.4, 1.4, tone=D)])

# =============================================================== system

icon("settings", "Settings", "system", ["gear", "preferences", "options"],
     [gear(12, 12, 9.6, 7.4, 3.2, teeth=8, tone=D)])

icon("gamepad", "Gamepad", "system", ["controller", "console", "pad"],
     [path(ch(2.5, 8.4, 19, 8.8, 2.6), tone=B),
      bar("M7,10.6V14.6", w=2.2, tone=D),
      bar("M5,12.6H9", w=2.2, tone=D),
      circle(16.4, 11.4, 1.3, tone=D),
      circle(18.6, 13.6, 1.3, tone=D)])

icon("keyboard", "Keyboard", "system", ["type", "keys", "typing"],
     [path(ch(2, 7, 20, 10, 2), tone=B),
      rect(4.6, 9.2, 1.9, 1.9, tone=D),
      rect(7.8, 9.2, 1.9, 1.9, tone=D),
      rect(11, 9.2, 1.9, 1.9, tone=D),
      rect(14.2, 9.2, 1.9, 1.9, tone=D),
      rect(17.4, 9.2, 1.9, 1.9, tone=D),
      rect(6.2, 12.6, 1.9, 1.9, tone=D),
      rect(9.4, 12.6, 1.9, 1.9, tone=D),
      rect(12.6, 12.6, 1.9, 1.9, tone=D),
      rect(15.8, 12.6, 1.9, 1.9, tone=D),
      rect(7.4, 15.4, 9.2, 1.4, tone=D)])

icon("mouse", "Mouse", "system", ["pointer", "scale", "input"],
     [rect(8, 3, 8, 18, rx=4, tone=B),
      bar("M12,6.4V9.6", w=2.2, tone=D),
      bar("M12,12V16.6", w=2.2, tone=D)])

icon("microphone", "Microphone", "system", ["voice", "record", "permission"],
     [rect(9.5, 2.8, 5, 10, rx=2.5, tone=B),
      bar("M6.5,10V12A5.5,5.5 0 0 0 17.5,12V10", w=2.2, tone=D),
      bar("M12,17.5V19.8", w=2.2, tone=D),
      bar("M8.8,20.2H15.2", w=2.2, tone=D)])

icon("notifications", "Notifications", "system", ["bell", "alert", "permission"],
     [path("M12,3C9,3 7,5.2 7,8.2V13.4L4.6,17H19.4L17,13.4V8.2C17,5.2 15,3 12,3Z", tone=B),
      bar("M10.2,18.3H13.8", w=2.2, tone=D)])

icon("video", "Video", "system", ["camera", "renderer", "record"],
     [path(ch(2.5, 7, 13, 10, 2.5), tone=B),
      poly([(16.6, 11), (21.4, 8), (21.4, 16), (16.6, 13)], tone=D)])

icon("phone", "Phone", "system", ["mobile", "notch", "device"],
     [path(ch(7, 2.6, 10, 18.8, 2.2), tone=B),
      rect(10.5, 3.4, 3, 1.5, tone=D),
      rect(9, 5.6, 6, 11.4, tone=D),
      circle(12, 18.4, 1.2, tone=D)])

icon("android", "Android", "system", ["system driver", "mobile os", "vulkan"],
     [path(ch(6, 4.6, 12, 10, 2.6), tone=B),
      circle(9.4, 9, 1.2, tone=D),
      circle(14.6, 9, 1.2, tone=D),
      bar("M8.6,4.6V3.2", w=2.2, tone=D),
      bar("M15.4,4.6V3.2", w=2.2, tone=D)])

icon("memory", "Memory", "system", ["ram", "allocation", "angle"],
     [path(ch(7, 7, 10, 10, 2), tone=B),
      rect(10, 10, 4, 4, tone=D),
      rect(4.2, 7.6, 1.6, 1.6, tone=D),
      rect(4.2, 11.2, 1.6, 1.6, tone=D),
      rect(4.2, 14.8, 1.6, 1.6, tone=D),
      rect(18.2, 7.6, 1.6, 1.6, tone=D),
      rect(18.2, 11.2, 1.6, 1.6, tone=D),
      rect(18.2, 14.8, 1.6, 1.6, tone=D)])

icon("storage", "Storage", "system", ["disk", "drive", "misc"],
     [ellipse(12, 6, 7.5, 2.8, tone=B),
      rect(4.5, 6, 15, 10, tone=B),
      ellipse(12, 16, 7.5, 2.8, tone=B),
      bar("M6.6,9.6H17.4", w=2.2, tone=D),
      bar("M6.6,13H13.4", w=2.2, tone=D)])

icon("sd-card", "SD card", "system", ["driver", "vulkan", "storage"],
     [poly([(6, 3), (15, 3), (18, 6), (18, 21), (6, 21)], tone=B),
      rect(7.6, 16, 1.5, 5, tone=D),
      rect(10.2, 16, 1.5, 5, tone=D),
      rect(12.8, 16, 1.5, 5, tone=D)])

icon("timer", "Timer", "system", ["stopwatch", "delay", "rate"],
     [circle(12, 13.6, 7.2, tone=B),
      rect(9.6, 2.6, 4.8, 2.2, tone=D),
      bar("M12,4.8V6.4", w=2.2, tone=D),
      bar("M12,13.6V9.2", w=2.4, tone=D),
      bar("M12,13.6L15.2,11.6", w=2.2, tone=D)])

icon("clock", "Clock", "system", ["time", "updated", "date"],
     [circle(12, 12, 8.6, tone=B),
      bar("M12,6.6V12.2", w=2.4, tone=D),
      bar("M12,12.2L15.8,14", w=2.4, tone=D)])

icon("gauge", "Gauge", "system", ["speed", "performance", "sensitivity"],
     [arc(12, 13, 8, 190, 350, w=2.6, tone=B),
      bar("M12,13L17,8.4", w=2.6, tone=D),
      circle(12, 13, 1.6, tone=D)])

icon("opacity", "Opacity", "system", ["transparency", "alpha", "faded"],
     [circle(12, 12, 8.6, tone=B),
      path("M12,3.4A8.6,8.6 0 0 1 12,20.6Z", tone=D)])

icon("text", "Text", "system", ["uppercase", "label", "caption"],
     [bar("M6,18L12,6", w=2.6, tone=D),
      bar("M12,6L18,18", w=2.6, tone=D),
      bar("M8.6,14H15.4", w=2.4, tone=D)])

icon("desktop", "Desktop", "system", ["mouse start", "pc", "display"],
     [path(ch(3, 4, 18, 12.4, 2.4), tone=B),
      bar("M12,16.4V19.4", w=2.2, tone=D),
      bar("M7.6,19.8H16.4", w=2.2, tone=D)])

icon("waves", "Waves", "system", ["smoothing", "filter", "signal"],
     [sine_bar(3.4, 20.6, 6.8, 2.1, w=2.2, tone=D),
      sine_bar(3.4, 20.6, 12, 2.1, w=2.2, tone=D),
      sine_bar(3.4, 20.6, 17.2, 2.1, w=2.2, tone=D)])

icon("verified", "Verified", "system", ["manifest", "secure", "badge"],
     [octagon(12, 12, 9.4, tone=B),
      bar("M8,12.3L11,15.3L16,9.6", w=2.6, tone=D)])

icon("rules", "Rules", "system", ["gavel", "warning", "memory guard"],
     [poly([(16.12, 14.88), (19.38, 11.62), (12.88, 5.12), (9.62, 8.38)], tone=D),
      bar("M5.4,19.1L12.8,11.7", w=2.6, tone=D)])

icon("key", "Key", "system", ["api", "token", "curseforge"],
     [ring(7, 12, 4.4, 2.5, tone=D),
      bar("M10.8,12H20.6", w=2.6, tone=D),
      bar("M17.2,12V15", w=2.4, tone=D),
      bar("M20,12V15", w=2.4, tone=D)])

icon("flash", "Flash", "system", ["fast startup", "bolt", "quick"],
     [poly([(13.6, 2.2), (6.8, 12.6), (11.4, 12.6), (10.4, 21.8), (17.2, 10.8), (12.6, 10.8)], tone=D)])


def main():
    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "icons.json")
    src = {
        "package": {"name": "@eclipse/launcher-icons", "version": "1.0.0"},
        "framework": "svg",
        "style": "./icon-style.json",
        "description": "Hand-drawn icon set for EclipseLauncher (style: eclipse-chamfer).",
        "icons": ICONS,
    }
    with open(out, "w", encoding="utf-8") as fh:
        json.dump(src, fh, indent=2, ensure_ascii=False)
        fh.write("\n")
    names = [i["name"] for i in ICONS]
    assert len(names) == len(set(names)), "duplicate icon name"
    print("wrote %d icons to %s" % (len(ICONS), out))


if __name__ == "__main__":
    main()
