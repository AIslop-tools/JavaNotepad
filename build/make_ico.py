#!/usr/bin/env python3
"""
Build a proper multi-resolution Windows .ico from a set of PNG files.
No third-party libraries needed – uses only stdlib struct / zlib.
"""
import struct, os, sys

# ICO supports these sizes; 256 is stored as 0 in the directory entry
SIZES = [16, 32, 48, 64, 128, 256]
ICONSET = os.path.join(os.path.dirname(__file__), "JavaNotepad.iconset")
OUT     = os.path.join(os.path.dirname(__file__), "JavaNotepad.ico")

images = []
for sz in SIZES:
    path = os.path.join(ICONSET, f"icon_{sz}x{sz}.png")
    if not os.path.exists(path):
        print(f"  skipping {sz}x{sz} (not found)")
        continue
    with open(path, "rb") as f:
        data = f.read()
    images.append((sz, data))
    print(f"  loaded {sz}x{sz}  ({len(data):,} bytes)")

if not images:
    print("ERROR: no PNG files found")
    sys.exit(1)

# ICO header: reserved=0, type=1 (icon), count
ico = struct.pack("<HHH", 0, 1, len(images))

# Directory entries come first, then raw PNG blobs
offset = 6 + len(images) * 16  # 6 = header, 16 = per entry
directory = b""
blobs     = b""
for sz, data in images:
    w = 0 if sz == 256 else sz   # 0 means 256 in ICO spec
    directory += struct.pack("<BBBBHHII",
        w, w,          # width, height (0 = 256)
        0, 0,          # colour count, reserved
        1,             # colour planes
        32,            # bits per pixel
        len(data),     # size of image data
        offset,        # offset to image data
    )
    blobs  += data
    offset += len(data)

with open(OUT, "wb") as f:
    f.write(ico + directory + blobs)

print(f"\nWritten: {OUT}  ({os.path.getsize(OUT):,} bytes, {len(images)} resolutions)")
