#!/usr/bin/env python3.11
"""Dump a few days straight from the kundli-engine (day_panchang) into a test fixture for
panchang-data's EngineCrossCheckTest. Independent of the app-data generator: times are written as
local ISO "YYYY-MM-DDTHH:MM" (seconds cut), names from the engine's numbers via index.json tables.

Run (python3.11 only; -I ignores PYTHONPATH, so the paths are added below):
  python3.11 -I tools/dump_engine_fixture.py [out.json]
"""
import json, os, sys
KE = "/mnt/project-files/kundli-engine"
sys.path[:0] = [KE + "/pylibs", KE + "/engine_src"]
from kundli_engine.day_panchang import day_panchang  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", "src", "test", "resources", "engine_fixture.json")
IDX = json.load(open(os.environ.get("PANCHANG_DIR", KE + "/app_data/assets/panchang") + "/index.json", encoding="utf-8"))
CITY = {c["id"]: c for c in IDX["cities"]}
HORA_CODE = ["Su", "Mo", "Ma", "Me", "Ju", "Ve", "Sa"]
CHOG_EN = ["Amrit", "Shubh", "Labh", "Char", "Rog", "Kaal", "Udveg"]

CASES = [
    ("delhi", "2027-01-01"), ("delhi", "2027-01-06"), ("delhi", "2027-08-25"), ("varanasi", "2026-06-21"),
    ("chennai", "2028-02-29"), ("mumbai", "2029-10-17"), ("leh", "2030-12-31"), ("portblair", "2026-01-01"),
    ("kolkata", "2027-03-22"), ("srinagar", "2026-12-20"), ("thiruvananthapuram", "2029-07-04"),
]


def t(iso):
    return None if iso is None else iso[:16]


def tithi_hi(no):
    if no == 15: return IDX["tithi"][14]
    if no == 30: return IDX["tithi"][15]
    if no < 15: return IDX["paksha"][0] + " " + IDX["tithi"][no - 1]
    return IDX["paksha"][1] + " " + IDX["tithi"][no - 16]


def span(d):
    return None if d is None else [t(d["start"]), t(d["end"])]


out = []
for cid, ds in CASES:
    y, m, d = map(int, ds.split("-"))
    c = CITY[cid]
    p = day_panchang(y, m, d, c["lat"], c["lon"], 5.5)
    mu = p["muhurta"]
    out.append({
        "city": cid, "date": ds,
        "sunrise": t(p["sunrise"]), "sunset": t(p["sunset"]), "next_sunrise": t(p["next_sunrise"]),
        "moonrise": t(p["moonrise"]), "moonset": t(p["moonset"]),
        "tithi": [[tithi_hi(s["no"]), t(s["start"]), t(s["end"])] for s in p["tithi"]],
        "nakshatra": [[IDX["nakshatra"][s["no"] - 1], t(s["start"]), t(s["end"])] for s in p["nakshatra"]],
        "yoga": [[IDX["yoga"][s["no"] - 1], t(s["start"]), t(s["end"])] for s in p["yoga"]],
        "rahu_kaal": span(p["rahu_kaal"]), "yamaganda": span(p["yamaganda"]), "gulika": span(p["gulika_kaal"]),
        "abhijit": span(mu["abhijit"]), "brahma": span(mu["brahma"]),
        "choghadiya": [[IDX["choghadiya"][CHOG_EN.index(s["name"])], t(s["start"]), t(s["end"])] for s in p["choghadiya"]],
        "hora": [[IDX["hora"][HORA_CODE.index(s["lord"])], t(s["start"]), t(s["end"])] for s in p["hora"]],
        "vara": p["vara"]["name_hi"],
    })
with open(OUT, "w", encoding="utf-8") as f:
    json.dump({"source": "kundli-engine day_panchang, dumped by tools/dump_engine_fixture.py", "days": out},
              f, ensure_ascii=False, indent=1)
print(f"{len(out)} days -> {OUT}")
