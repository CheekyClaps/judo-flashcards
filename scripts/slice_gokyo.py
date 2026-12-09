#!/usr/bin/env python3
"""Slice Gokyo-no-waza.jpg into one card per technique.

The source sheet (Wikimedia Commons, CC BY-SA 3.0, Mhultstrom) is an 8x5 grid:
the 40 Gokyo-no-waza, each cell an illustration plus its romaji label. This
script finds the grid automatically (ink profiles on a 10x downscale), crops
every cell from the full-resolution original and writes them as
<out-dir>/<id>.jpg, ready to drop into app/src/main/assets/techniques/.

Usage: python3 scripts/slice_gokyo.py <source.jpg> <out-dir>
"""
import os
import sys

from PIL import Image

# Row-major order of the 40 cells, read off the sheet's own labels.
IDS = [
    # Dai Ikkyo row
    "de-ashi-barai", "hiza-guruma", "sasae-tsurikomi-ashi", "o-goshi",
    "o-soto-gari", "uki-goshi", "o-uchi-gari", "seoi-nage",
    # Dai Nikyo row
    "ko-soto-gari", "ko-uchi-gari", "koshi-guruma", "tsurikomi-goshi",
    "okuri-ashi-barai", "tai-otoshi", "harai-goshi", "uchi-mata",
    # Dai Sankyo row
    "ko-soto-gake", "tsuri-goshi", "yoko-otoshi", "ashi-guruma",
    "hane-goshi", "harai-tsurikomi-ashi", "tomoe-nage", "kata-guruma",
    # Dai Yonkyo row
    "sumi-gaeshi", "tani-otoshi", "hane-makikomi", "sukui-nage",
    "utsuri-goshi", "o-guruma", "soto-makikomi", "uki-otoshi",
    # Dai Gokyo row
    "o-soto-guruma", "uki-waza", "yoko-wakare", "yoko-guruma",
    "ushiro-goshi", "ura-nage", "sumi-otoshi", "yoko-gake",
]

SCALE = 10          # profiles are computed on the image at 1/SCALE size
INK = 245           # anything darker than this counts as ink (the gi is light blue)
PAD = 40            # px of breathing room around each cell, full-res
LABEL_CUT = 8       # small-px cut at the band bottom: drops the printed name so
                    # the crop is illustration-only and safe on the card front
OUT_WIDTH = 640     # crops are downscaled to this width for the app


def runs(profile, thresh):
    """Contiguous > thresh stretches of a 1-D ink profile, as (start, end)."""
    out, start = [], None
    for i, v in enumerate(profile):
        if v > thresh and start is None:
            start = i
        elif v <= thresh and start is not None:
            out.append((start, i))
            start = None
    if start is not None:
        out.append((start, len(profile)))
    return out


def merge(bands, min_gap):
    """Join bands separated by less than min_gap (illustration vs. its label)."""
    out = []
    for b in bands:
        if out and b[0] - out[-1][1] < min_gap:
            out[-1] = (out[-1][0], b[1])
        else:
            out.append(b)
    return out


def main():
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    src, outdir = sys.argv[1], sys.argv[2]
    img = Image.open(src).convert("RGB")
    gray = img.convert("L")
    small = gray.resize((gray.width // SCALE, gray.height // SCALE))
    px = small.load()
    w, h = small.size

    def row_profile():
        return [sum(1 for x in range(w) if px[x, y] < INK) for y in range(h)]

    def col_profile(y0, y1):
        return [sum(1 for y in range(y0, y1) if px[x, y] < INK) for x in range(w)]

    # Rows: the title banner is the first ink band, the grid is the next five.
    # The scan carries a license caption line hugging the bottom edge, below the
    # last row's labels; drop any band that touches the image bottom so it never
    # joins a row band (attribution lives in the repo and the app credits).
    raw_rows = [b for b in runs(row_profile(), 1) if b[1] < h]
    row_bands = merge(raw_rows, 5)
    title, rows = row_bands[0], row_bands[1:]
    if len(rows) != 5:
        sys.exit(f"expected 5 row bands, found {len(rows)}: {rows}")

    # Columns: ink profile over the grid area only (title excluded).
    col_bands = merge(runs(col_profile(rows[0][0], rows[-1][1]), 1), 4)
    if len(col_bands) != 8:
        sys.exit(f"expected 8 column bands, found {len(col_bands)}: {col_bands}")

    os.makedirs(outdir, exist_ok=True)
    for r, (ry0, ry1) in enumerate(rows):
        # The printed name lives in the bottom LABEL_CUT small-px of the band;
        # cut it so the crop is illustration-only.
        ry1 = ry1 - LABEL_CUT
        for c, (cx0, cx1) in enumerate(col_bands):
            # Tight ink box inside this cell, so padding is even on all sides.
            box = None
            for y in range(ry0, ry1):
                for x in range(cx0, cx1):
                    if px[x, y] < INK:
                        if box is None:
                            box = [x, y, x, y]
                        else:
                            box[0] = min(box[0], x)
                            box[1] = min(box[1], y)
                            box[2] = max(box[2], x)
                            box[3] = max(box[3], y)
            if box is None:
                sys.exit(f"empty cell at row {r} col {c}")
            x0 = max(0, box[0] * SCALE - PAD)
            y0 = max(0, box[1] * SCALE - PAD)
            x1 = min(img.width, (box[2] + 1) * SCALE + PAD)
            # Bottom padding must not reach into the next row — or, on the last
            # row, into the license caption that sits ~10px below the labels.
            bottom_lim = rows[r + 1][0] * SCALE - 4 if r + 1 < len(rows) else ry1 * SCALE + 8
            y1 = min(img.height, (box[3] + 1) * SCALE + PAD, bottom_lim, (ry1) * SCALE)
            crop = img.crop((x0, y0, x1, y1))
            ratio = OUT_WIDTH / crop.width
            crop = crop.resize((OUT_WIDTH, max(1, round(crop.height * ratio))), Image.LANCZOS)
            name = IDS[r * 8 + c]
            crop.save(os.path.join(outdir, name + ".jpg"), quality=82)
            print(f"{name}.jpg  {x1 - x0}x{y1 - y0} -> {crop.width}x{crop.height}")

    print(f"slice of the title band at y={title[0] * SCALE}..{title[1] * SCALE} (kept out)")


if __name__ == "__main__":
    main()