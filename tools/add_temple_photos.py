#!/usr/bin/env python3
"""Add freely licensed temple photos (Wikimedia Commons) to the app.

Usage: python3 -I tools/add_temple_photos.py [PHOTOS_DIR]
PHOTOS_DIR (default /mnt/project-files/temple-photos-sample) holds <temple id>.jpg|jpeg|png|webp and credits.json:
  {"<temple id>": {"author": "...", "license": "CC BY-SA 4.0", "commons_url": "https://commons.wikimedia.org/wiki/File:..."}}

For each temple id in credits.json that is in temples.json, has its photo file and an allowed licence:
  - writes app/src/main/assets/ui/mp/<id>.webp (at most 800 px wide),
  - records the credit in tools/temple_photos.json (kept by merge_temples.py on a re-merge),
  - sets pic / pic_by / pic_lic / pic_page in assets/mandir/temples.json.
Anything else is skipped and reported. Temples without a photo keep their icon.
"""
import glob, html, json, os, re, sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..")
SRC = sys.argv[1] if len(sys.argv) > 1 else "/mnt/project-files/temple-photos-sample"
TEMPLES = os.path.join(ROOT, "app", "src", "main", "assets", "mandir", "temples.json")
OUTDIR = os.path.join(ROOT, "app", "src", "main", "assets", "ui", "mp")
REG = os.path.join(HERE, "temple_photos.json")
LIC = re.compile(r"^(Public domain|PD|CC0( 1\.0)?|CC BY( \d\.\d)?|CC BY-SA( \d\.\d)?)$", re.I)
PAGE = re.compile(r"^https://commons\.wikimedia\.org/wiki/File:[^\s?#]+$")
MAXW = 800


def plain(s):
    s = html.unescape(re.sub(r"<[^>]*>", "", str(s or "")))
    return re.sub(r"\s+", " ", s).strip()[:80]


def apply(temples, reg):
    """Sets the photo fields of every temple in reg (and clears none). Returns how many were set."""
    n = 0
    for t in temples:
        r = reg.get(t["id"])
        if r:
            t["pic"], t["pic_by"], t["pic_lic"], t["pic_page"] = r["pic"], r["by"], r["lic"], r["page"]
            n += 1
    return n


def main():
    credits = json.load(open(os.path.join(SRC, "credits.json"), encoding="utf-8"))
    temples = json.load(open(TEMPLES, encoding="utf-8"))
    ids = {t["id"] for t in temples}
    reg = json.load(open(REG, encoding="utf-8")) if os.path.exists(REG) else {}
    os.makedirs(OUTDIR, exist_ok=True)
    added, skipped = [], []
    for tid, c in sorted(credits.items()):
        if tid not in ids:
            skipped.append(f"{tid}: not in temples.json"); continue
        files = [f for f in glob.glob(os.path.join(SRC, tid + ".*")) if f.lower().endswith((".jpg", ".jpeg", ".png", ".webp"))]
        if not files:
            skipped.append(f"{tid}: no photo file"); continue
        lic, by, page = plain(c.get("license")), plain(c.get("author")), str(c.get("commons_url", "")).strip()
        if not LIC.match(lic):
            skipped.append(f"{tid}: licence {lic!r} not allowed"); continue
        if not PAGE.match(page):
            skipped.append(f"{tid}: source page {page!r} not a Commons file page"); continue
        if not by and not lic.upper().startswith(("PD", "PUBLIC", "CC0")):
            skipped.append(f"{tid}: no author for {lic}"); continue
        im = Image.open(files[0]).convert("RGB")
        if im.width > MAXW:
            im = im.resize((MAXW, round(im.height * MAXW / im.width)), Image.LANCZOS)
        im.save(os.path.join(OUTDIR, tid + ".webp"), "WEBP", quality=80, method=6)
        reg[tid] = {"pic": tid + ".webp", "by": by or "—", "lic": lic, "page": page}
        added.append(tid)
    json.dump(reg, open(REG, "w", encoding="utf-8"), ensure_ascii=False, indent=1, sort_keys=True)
    n = apply(temples, reg)
    json.dump(temples, open(TEMPLES, "w", encoding="utf-8"), ensure_ascii=False, separators=(",", ":"))
    print(f"added {len(added)}: {', '.join(added)}")
    for s in skipped: print("SKIP", s)
    print(f"temples with a photo now: {n} of {len(temples)}")


if __name__ == "__main__":
    main()
