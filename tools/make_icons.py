#!/usr/bin/env python3
"""Generate launcher icons (legacy PNG + adaptive foreground) without external assets."""
import os

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")

ORANGE = (255, 90, 45, 255)
WHITE = (255, 255, 255, 255)


def draw_icon(size, background, foreground=False):
    scale = 4
    canvas = size * scale
    image = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)

    if background == "square":
        draw.rounded_rectangle((0, 0, canvas - 1, canvas - 1), radius=int(canvas * 0.22), fill=ORANGE)
    elif background == "circle":
        draw.ellipse((0, 0, canvas - 1, canvas - 1), fill=ORANGE)

    cx = canvas / 2
    cy = canvas * 0.545
    radius = canvas * (0.24 if foreground else 0.255)
    stroke = max(3, int(canvas * 0.052))

    draw.ellipse((cx - radius, cy - radius, cx + radius, cy + radius),
                 outline=WHITE, width=stroke)

    crown_width = canvas * 0.095
    crown_height = canvas * 0.075
    draw.rounded_rectangle(
        (cx - crown_width / 2, cy - radius - crown_height * 1.05,
         cx + crown_width / 2, cy - radius + crown_height * 0.12),
        radius=int(crown_width * 0.28), fill=WHITE)

    draw.line((cx, cy, cx, cy - radius * 0.56), fill=WHITE, width=stroke)
    draw.line((cx, cy, cx + radius * 0.40, cy + radius * 0.18), fill=WHITE, width=stroke)
    dot = stroke * 0.72
    draw.ellipse((cx - dot, cy - dot, cx + dot, cy + dot), fill=WHITE)

    return image.resize((size, size), Image.LANCZOS)


def save(image, folder, name):
    directory = os.path.join(RES, folder)
    os.makedirs(directory, exist_ok=True)
    image.save(os.path.join(directory, name), "PNG")


def main():
    legacy = {"mipmap-mdpi": 48, "mipmap-hdpi": 72, "mipmap-xhdpi": 96,
              "mipmap-xxhdpi": 144, "mipmap-xxxhdpi": 192}
    foreground = {"mipmap-mdpi": 108, "mipmap-hdpi": 162, "mipmap-xhdpi": 216,
                  "mipmap-xxhdpi": 324, "mipmap-xxxhdpi": 432}

    for folder, size in legacy.items():
        save(draw_icon(size, "square"), folder, "ic_launcher.png")
        save(draw_icon(size, "circle"), folder, "ic_launcher_round.png")
    for folder, size in foreground.items():
        save(draw_icon(size, None, foreground=True), folder, "ic_launcher_foreground.png")

    adaptive = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(adaptive, exist_ok=True)
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/primary" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
</adaptive-icon>
"""
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(adaptive, name), "w", encoding="utf-8") as handle:
            handle.write(xml)

    print("icons written to", RES)


if __name__ == "__main__":
    main()
