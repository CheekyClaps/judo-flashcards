#!/usr/bin/env python3
"""Replace the sliced Gokyo cells with the artist's individual illustrations.

The Wikipedia technique articles carry the same artist's illustrations
(Michael Hultström, CC BY-SA 3.0) as the Gokyo-no-waza sheet — but without the
name printed under them, so they can sit on the flashcard front without
spoiling the answer. This script resolves every technique id in Techniques.kt
to its article, checks the infobox image's artist and license on Commons, and
downloads the Hultström ones into app/src/main/assets/techniques/<id>.jpg,
overwriting the sliced cells where they exist.

Usage: python3 scripts/fetch_wiki_illustrations.py [out-dir]
"""
import json
import pathlib
import re
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
TECHNIQUES = ROOT / "app/src/main/java/dev/judocards/app/data/Techniques.kt"
UA = {"User-Agent": "judo-cards/0.1 (illustration fetch, personal project)"}
ARTIST = re.compile(r"hultstr", re.IGNORECASE)
LICENSES = re.compile(r"CC BY-SA|CC BY ", re.IGNORECASE)

# Techniques whose Commons illustration is the artist's own upload but not the
# infobox image of any article (filename doesn't match the id either).
EXTRA_FILES = {
    "kesa-gatame": "Hon-kesa-gatame.jpg",
    "ude-hishigi-juji-gatame": "Juji-gatame.jpg",
}


def api(base, params, retries=6):
    """Wikimedia rate-limits bursts; back off and retry on 429/503."""
    url = base + "?" + urllib.parse.urlencode(params)
    for attempt in range(retries):
        req = urllib.request.Request(url, headers=UA)
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            if e.code in (429, 503) and attempt < retries - 1:
                wait = float(e.headers.get("Retry-After") or 0) or 2 ** attempt
                print(f"  {e.code}, waiting {wait}s", file=sys.stderr)
                time.sleep(wait)
                continue
            raise
    raise RuntimeError("unreachable")


def chunks(seq, n):
    for i in range(0, len(seq), n):
        yield seq[i:i + n]


def ids_from_techniques():
    return re.findall(r'add\(t\("([^"]+)"', TECHNIQUES.read_text())


def title_candidates(tid):
    cap = tid[0].upper() + tid[1:]
    return [cap, cap.replace("-", " ")]


def resolve_articles(ids):
    """id -> Commons file title of its article's infobox image."""
    wanted = {}
    for tid in ids:
        wanted[tid] = title_candidates(tid)
    all_titles = [t for c in wanted.values() for t in c]

    found = {}
    for chunk in chunks(all_titles, 50):
        data = api(
            "https://en.wikipedia.org/w/api.php",
            {
                "action": "query",
                "titles": "|".join(chunk),
                "redirects": 1,
                "prop": "pageimages",
                "piprop": "name",
                "format": "json",
            },
        )
        pages = data.get("query", {}).get("pages", {})
        by_title = {p.get("title", ""): p for p in pages.values()}
        # redirects map "from" -> "to"; a candidate that redirects still counts
        redirect_to = {r["from"]: r["to"] for r in data.get("query", {}).get("redirects", [])}
        for tid, cands in wanted.items():
            if tid in found:
                continue
            for c in cands:
                page = by_title.get(c) or by_title.get(redirect_to.get(c, ""))
                if page and not page.get("missing") and page.get("pageimage"):
                    found[tid] = page["pageimage"]
                    break
        time.sleep(1.5)
    return found


def check_commons(files):
    """file title -> (url, artist, license) for the ones we may use."""
    ok = {}
    for chunk in chunks(sorted(files), 50):
        data = api(
            "https://commons.wikimedia.org/w/api.php",
            {
                "action": "query",
                "titles": "|".join("File:" + f for f in chunk),
                "prop": "imageinfo",
                "iiprop": "url|extmetadata",
                "format": "json",
            },
        )
        for p in data.get("query", {}).get("pages", {}).values():
            if p.get("missing"):
                continue
            ii = p.get("imageinfo", [{}])[0]
            md = ii.get("extmetadata", {})
            artist = re.sub("<[^>]+>", "", str(md.get("Artist", {}).get("value", "")))
            license_ = str(md.get("LicenseShortName", {}).get("value", ""))
            if ARTIST.search(artist) and LICENSES.search(license_):
                # Commons titles use spaces where pageimage returns underscores
                # ("O-goshi (cropped).jpg" vs "O-goshi_(cropped).jpg") — normalise.
                ok[p["title"][5:].replace(" ", "_")] = (ii.get("url"), artist, license_)
        time.sleep(1.5)
    return ok


def download(url, dest):
    """curl with backoff: upload.wikimedia.org 429s bursts, and curl's traffic
    profile gets through where urllib's did not."""
    ua = UA["User-Agent"]
    for attempt in range(6):
        r = subprocess.run(
            ["curl", "-fsS", "--retry", "2", "--max-time", "60", "-A", ua, "-o", str(dest), url],
            capture_output=True,
        )
        if r.returncode == 0 and dest.exists() and dest.stat().st_size > 0:
            return
        time.sleep(3 * (attempt + 1))
    raise RuntimeError(f"could not download {url}")


def main():
    outdir = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / "app/src/main/assets/techniques"
    ids = ids_from_techniques()
    if len(sys.argv) > 2:  # optional: comma-separated ids to limit the run to
        only = set(sys.argv[2].split(","))
        ids = [i for i in ids if i in only]
    articles = resolve_articles(ids)
    for tid, f in EXTRA_FILES.items():
        if tid in ids:
            articles[tid] = f  # the artist's own upload wins over the infobox
    usable = check_commons(articles.values())

    outdir.mkdir(parents=True, exist_ok=True)
    got, skipped = [], []
    for tid in ids:
        f = articles.get(tid)
        if f not in usable:
            skipped.append(tid)
            continue
        url, artist, license_ = usable[f]
        download(url, outdir / f"{tid}.jpg")
        got.append((tid, f, license_))
        time.sleep(1.0)  # upload.wikimedia.org 429s bursts; stay gentle

    for tid, f, license_ in got:
        print(f"  {tid}.jpg  <- {f}  ({license_})")
    print(f"downloaded {len(got)} illustrations, {len(skipped)} without one:")
    print("  " + ", ".join(skipped))


if __name__ == "__main__":
    main()