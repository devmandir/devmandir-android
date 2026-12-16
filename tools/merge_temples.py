#!/usr/bin/env python3
"""Merge the temple directory parts into app/src/main/assets/mandir/temples.json.

Usage: python3 -I tools/merge_temples.py [PARTS_DIR] [OUT]
PARTS_DIR defaults to /mnt/project-files/devmandir-work/temples (files part_*.json, schema in SCHEMA.md).
Bad files are skipped and reported; bad entries are dropped or their bad fields blanked; duplicate ids: first wins.
"""
import glob, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
PARTS = sys.argv[1] if len(sys.argv) > 1 else "/mnt/project-files/devmandir-work/temples"
OUT = sys.argv[2] if len(sys.argv) > 2 else os.path.join(HERE, "..", "app", "src", "main", "assets", "mandir", "temples.json")

DEVS = {"शिव", "विष्णु", "देवी", "गणेश", "हनुमान", "राम", "कृष्ण", "मुरुगन", "शनि", "अन्य"}
CIRS = {"ज्योतिर्लिंग", "चार धाम", "छोटा चार धाम", "शक्तिपीठ", "सप्त पुरी", "अष्टविनायक", "पंच केदार", "दिव्य देशम", "पंचभूत स्थल"}
STR = ["n", "en", "deity", "city", "st", "intro", "est", "open", "darshan", "aarti_note", "fee", "dress", "photo",
       "rail", "air", "road", "addr", "best", "web", "live", "live_name", "checked"]
TIME = re.compile(r"^([01]\d|2[0-3]):[0-5]\d$")
ID = re.compile(r"^[a-z0-9_]+$")


def clean(t, where, warn):
    if not isinstance(t, dict):
        warn.append(f"{where}: not an object"); return None
    tid = str(t.get("id", "")).strip()
    if not ID.match(tid):
        warn.append(f"{where}: bad id {tid!r}"); return None
    o = {"id": tid}
    for k in STR:
        v = t.get(k, "")
        if v is None: v = ""
        if not isinstance(v, str):
            warn.append(f"{tid}.{k}: not a string, blanked"); v = ""
        o[k] = v.strip()
    if not o["n"]:
        warn.append(f"{tid}: no Hindi name, dropped"); return None
    dev = str(t.get("dev", "")).strip()
    if dev not in DEVS:
        warn.append(f"{tid}.dev {dev!r} not allowed, set to अन्य"); dev = "अन्य"
    o["dev"] = dev
    try:
        lat, lon = float(t.get("lat")), float(t.get("lon"))
    except (TypeError, ValueError):
        lat = lon = None
        warn.append(f"{tid}: no lat/lon, kept without distance")
    if lat is not None and not (6.0 <= lat <= 37.5 and 68.0 <= lon <= 97.5):
        warn.append(f"{tid}: lat/lon {lat},{lon} outside India, dropped"); return None
    o["lat"], o["lon"] = (round(lat, 5), round(lon, 5)) if lat is not None else (None, None)
    cir = [c for c in (t.get("cir") or []) if isinstance(c, str)]
    bad = [c for c in cir if c not in CIRS]
    if bad: warn.append(f"{tid}.cir dropped {bad}")
    o["cir"] = [c for c in cir if c in CIRS]
    o["fest"] = [f.strip() for f in (t.get("fest") or []) if isinstance(f, str) and f.strip()]
    o["src"] = [s.strip() for s in (t.get("src") or []) if isinstance(s, str) and s.strip().startswith("http")]
    aa = []
    for a in t.get("aarti") or []:
        if isinstance(a, dict) and isinstance(a.get("n"), str) and isinstance(a.get("t"), str) and TIME.match(a["t"].strip()):
            aa.append({"n": a["n"].strip(), "t": a["t"].strip()})
        else:
            warn.append(f"{tid}.aarti bad entry {a!r} dropped")
    o["aarti"] = sorted(aa, key=lambda a: a["t"])
    for k in ("web", "live"):
        if o[k] and not o[k].startswith(("https://", "http://")):
            warn.append(f"{tid}.{k} not https, blanked"); o[k] = ""
    if not o["live"]: o["live_name"] = ""
    return o


def main():
    files = sorted(glob.glob(os.path.join(PARTS, "part_*.json")))
    out, seen, warn = [], set(), []
    for f in files:
        try:
            data = json.load(open(f, encoding="utf-8"))
            if not isinstance(data, list): raise ValueError("not a JSON array")
        except Exception as e:
            print(f"SKIP {os.path.basename(f)}: {e}"); continue
        n0 = len(out)
        for i, t in enumerate(data):
            o = clean(t, f"{os.path.basename(f)}[{i}]", warn)
            if o is None: continue
            if o["id"] in seen:
                warn.append(f"{o['id']}: duplicate in {os.path.basename(f)}, dropped"); continue
            seen.add(o["id"]); out.append(o)
        print(f"{os.path.basename(f)}: {len(out) - n0} temples")
    reg = os.path.join(HERE, "temple_photos.json")  # Commons photos and their credits (tools/add_temple_photos.py)
    if os.path.exists(reg):
        photos = json.load(open(reg, encoding="utf-8"))
        for t in out:
            r = photos.get(t["id"])
            if r: t["pic"], t["pic_by"], t["pic_lic"], t["pic_page"] = r["pic"], r["by"], r["lic"], r["page"]
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as fh:
        json.dump(out, fh, ensure_ascii=False, separators=(",", ":"))
    for w in warn: print("WARN", w)
    print(f"wrote {len(out)} temples ({sum(1 for t in out if t['live'])} with live) -> {os.path.normpath(OUT)}")


if __name__ == "__main__":
    main()
