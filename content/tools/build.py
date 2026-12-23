#!/usr/bin/env python3
"""Pack content/ into the app's assets. Files that fail check.py are left out, loudly."""
import json, pathlib, shutil, sys
sys.path.insert(0, str(pathlib.Path(__file__).parent))
from check import check
C = pathlib.Path(__file__).resolve().parents[1]; OUT = C.parent / "app/src/main/assets"
shutil.rmtree(OUT, ignore_errors=True); (OUT / "t").mkdir(parents=True)
META = ("id","kind","god","also","title","title_en","alt","lang","author","rank","about","about_en","when","days","festivals","jaap","moment","mood","samagri")
index, search, left = [], [], []
for f in sorted((C / "texts").glob("*.json")):
    if check(f)[0]: left.append(f.stem); continue
    d = json.loads(f.read_text()); secs = d["sections"]
    m = {k: d[k] for k in META if d.get(k) not in (None, "", [])}
    m["n"] = len(secs); m["len"] = sum(len(l) for s in secs for l in s.get("lines", []))
    if any(s.get("meaning") for s in secs): m["m"] = 1
    m["src"] = list(dict.fromkeys(s["name"] for s in d["sources"]))[:3]
    if d["checked"] == "one-source": m["one"] = 1
    index.append(m)
    search.append(d["id"] + "\t" + " ".join(l for s in secs for l in [*s.get("lines", []), s.get("title", "")]).replace("\n", " "))
    dump = lambda o: json.dumps(o, ensure_ascii=False, separators=(",", ":"))
    (OUT / "t" / f"{d['id']}.json").write_text(dump(secs))
dump = lambda o: json.dumps(o, ensure_ascii=False, separators=(",", ":"))
(OUT / "index.json").write_text(dump(index)); (OUT / "search.tsv").write_text("\n".join(search))
for n in ("gods", "days", "festivals", "tithi_dates"):
    p = C / "data" / f"{n}.json"; (OUT / f"{n}.json").write_text(dump(json.loads(p.read_text())) if p.exists() else ("{}" if n == "tithi_dates" else "[]"))
print(f"packed {len(index)} texts" + (f", LEFT OUT {len(left)}: {' '.join(left)}" if left else ""))
