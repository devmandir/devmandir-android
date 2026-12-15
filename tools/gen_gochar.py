"""Write app/src/main/assets/gochar.json from the kundli engine (Swiss Ephemeris, Lahiri, as the panchang data).

Run:  cd /mnt/project-files/kundli-engine/engine_src &&
      PYTHONPATH=/mnt/project-files/kundli-engine/pylibs:. python3.11 /home/claude/devmandir-android/tools/gen_gochar.py OUT.json

Times are India time (UTC+5:30). Contents:
  lon:   sidereal longitude at 05:30 IST (00:00 UTC) per day, one decimal, planets Su..Ke (Mo left out)
  ing:   sign changes [time, planet, from_sign, to_sign] (sign 0 = मेष), refined by bisection to < 1 minute
  retro: retrograde stations [time, planet, "R" (turns retrograde) / "D" (turns direct)] for Ma Me Ju Ve Sa
  asta:  combust spans [first_day, last_day, planet] for Ju (11°) and Ve (10°, 8° when retrograde), from avastha.combust
"""
import json, sys
from datetime import datetime, timedelta
from kundli_engine import core
from kundli_engine.avastha import COMBUST_ORB, COMBUST_ORB_RETRO

TZ = 5.5
START, END = datetime(2025, 12, 1), datetime(2031, 2, 1)
PL = ["Su", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke"]


def pos(p, t): return core.planet(core.jd_from_local(t, TZ), p)


def bisect(f, lo, hi, n=22):
    a = f(lo)
    for _ in range(n):
        mid = lo + (hi - lo) / 2
        if f(mid) == a: lo = mid
        else: hi = mid
    return hi


def iso(t): return t.strftime("%Y-%m-%dT%H:%M")


def main(out):
    days = (END - START).days
    lon = {p: [] for p in PL}
    ing, retro, asta = [], [], []
    prev = {}
    cmb_start = {}
    for k in range(days + 1):
        t = START + timedelta(days=k, hours=5.5)
        sun = pos("Su", t)["lon"]
        for p in PL:
            x = pos(p, t)
            lon[p].append(round(x["lon"], 1))
            if p in prev:
                t0, x0 = prev[p]
                if x["sign"] != x0["sign"]:
                    when = bisect(lambda s: pos(p, s)["sign"], t0, t)
                    ing.append([iso(when), p, x0["sign"], x["sign"]])
                if p in ("Ma", "Me", "Ju", "Ve", "Sa") and (x["speed"] < 0) != (x0["speed"] < 0):
                    when = bisect(lambda s: pos(p, s)["speed"] < 0, t0, t)
                    retro.append([iso(when), p, "R" if x["speed"] < 0 else "D"])
            prev[p] = (t, x)
            if p in ("Ju", "Ve"):
                orb = COMBUST_ORB_RETRO.get(p, COMBUST_ORB[p]) if x["retro"] else COMBUST_ORB[p]
                c = abs((x["lon"] - sun + 180) % 360 - 180) < orb
                d = t.date().isoformat()
                if c and p not in cmb_start: cmb_start[p] = d
                if not c and p in cmb_start:
                    asta.append([cmb_start.pop(p), (t.date() - timedelta(days=1)).isoformat(), p])
    for p, d in cmb_start.items(): asta.append([d, END.date().isoformat(), p])
    ing.sort(); retro.sort(); asta.sort()
    data = {"v": 1, "src": "kundli-engine (Swiss Ephemeris, Lahiri)", "start": START.date().isoformat(),
            "lon": lon, "ing": ing, "retro": retro, "asta": asta}
    with open(out, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, separators=(",", ":"))


if __name__ == "__main__":
    main(sys.argv[1])
