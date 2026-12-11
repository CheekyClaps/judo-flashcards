#!/usr/bin/env python3
"""Fill the remaining picture gaps with Kodokan video stills.

For every technique that has a Kodokan x IJF Academy video but no picture yet,
grab the video thumbnail and crop off the burned-in technique-name label
(white band, bottom-left, below ~78% of the height) so the still can double
as a flashcard / test prompt without giving the answer away. The corner
logos (Kodokan, IJF Academy) stay; they don't name the technique.

Credits go to the Kodokan in scripts/credits.json -> Credits.kt.

Usage: python3 scripts/fetch_kodokan_thumbnails.py [--dry-run]
"""
import json
import pathlib
import re
import subprocess
import sys
import time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import fetch_wiki_illustrations as f  # noqa: E402  (ids_from_techniques)
import fetch_wiki_pictures as wp  # noqa: E402  (ASSETS, STATE, write_credits)

# The name label sits in the bottom band; keep everything above this fraction.
KEEP = 0.78


def video_ids():
    """id -> YouTube id, from the generated Links.kt video map."""
    src = (wp.ROOT / "app/src/main/java/dev/judocards/app/data/Links.kt").read_text()
    block = src.split("val video: Map<String, String> = mapOf(")[1]
    return dict(re.findall(r'"([\w-]+)" to "([\w-]{11})",', block))


def fetch(url, dest):
    r = subprocess.run(
        ["curl", "-fsS", "--max-time", "60", "-A", f.UA["User-Agent"], "-o", str(dest), url],
        capture_output=True,
    )
    return r.returncode == 0 and dest.exists() and dest.stat().st_size > 0


def credit(tid, vid):
    return {
        "author": "KODOKAN × IJF Academy",
        "license": "video still (© Kodokan)",
        "url": f"https://www.youtube.com/watch?v={vid}",
    }


def crop_label(path):
    from PIL import Image

    im = Image.open(path).convert("RGB")
    w, h = im.size
    im.crop((0, 0, w, int(h * KEEP))).save(path, quality=90)


def main():
    dry = "--dry-run" in sys.argv
    state = json.loads(wp.STATE.read_text()) if wp.STATE.exists() else {}
    videos = video_ids()
    ids = [i for i in f.ids_from_techniques() if not (wp.ASSETS / f"{i}.jpg").exists()]
    print(f"{len(ids)} techniques without a picture, {sum(1 for i in ids if i in videos)} with a video")

    for tid in ids:
        vid = videos.get(tid)
        if not vid:
            continue
        if dry:
            # Count only; never touch the network or the assets in dry mode.
            state[tid] = credit(tid, vid)
            print(f"  would add {tid}.jpg  <- {vid}")
            continue
        # maxresdefault is 1280x720; hqdefault (480x360) when there is no max.
        for name in ("maxresdefault", "hqdefault"):
            url = f"https://i.ytimg.com/vi/{vid}/{name}.jpg"
            if fetch(url, wp.ASSETS / f"{tid}.jpg"):
                break
        else:
            print(f"  skip {tid}: no thumbnail for {vid}")
            continue
        crop_label(wp.ASSETS / f"{tid}.jpg")
        state[tid] = credit(tid, vid)
        print(f"  {tid}.jpg  <- {name} of {vid}")
        time.sleep(0.5)

    if dry:
        print(f"dry run: {len(state)} credits in total")
        return
    wp.write_credits(state)


if __name__ == "__main__":
    main()