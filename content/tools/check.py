#!/usr/bin/env python3
"""Check Sanskriti text files. Usage: check.py [ids or files]. No arguments = everything."""
import json, re, sys, unicodedata, collections, pathlib
ROOT = pathlib.Path(__file__).resolve().parents[1] / "texts"
KINDS = {"aarti","chalisa","stotra","shloka","mantra","bhajan","namavali","katha","puja"}
GODS = set("ganesh shiv parvati durga kali lakshmi saraswati vishnu ram sita krishna radha hanuman surya shani chandra mangal budh brihaspati shukra rahu ketu navgrah bhairav kartikeya dattatreya sai santoshi gayatri tulsi ganga yamuna narmada gau khatu-shyam satyanarayan jagannath vitthal ramdev vishwakarma brahma guru vaishno sheetla khodiyar annapurna narasimha kuber yam all".split())
TYPES = {"doha","sortha","chaupai","chhand","verse","refrain","mantra","para","step","name"}
LANGS = {"hi","awa","braj","sa","mr","gu","pa","raj"}
OK = re.compile(r"^[\u0900-\u097F\s,;:!?'\"()\-–—।॥॰.…‘’“”\u200c\u200d]*$")
MATRA = "ािीुूृॄेैोौॅॉॆॊ"
def check(path):
    E, W = [], []
    try: d = json.loads(path.read_text())
    except Exception as e: return [f"not valid JSON: {e}"], []
    for k in ("id","kind","god","title","title_en","lang","rank","about","about_en","sections","sources","checked"):
        if d.get(k) in (None, "", []): E.append(f"missing {k}")
    if E: return E, W
    if d["id"] != path.stem: E.append("id does not match the file name")
    if d["kind"] not in KINDS: E.append(f"kind {d['kind']}")
    for g in [d["god"], *d.get("also", [])]:
        if g not in GODS: E.append(f"god {g}")
    if d["lang"] not in LANGS: E.append(f"lang {d['lang']}")
    if d["rank"] not in (1,2,3): E.append("rank must be 1, 2 or 3")
    if any(x not in range(7) for x in d.get("days", [])): E.append("days must be 0 to 6")
    if d["checked"] not in ("two-source","one-source"): E.append("checked value")
    hosts = {re.sub(r"^https?://(www\.)?([^/]+).*", r"\2", s.get("url","")) for s in d["sources"]}
    if d["checked"] == "two-source" and len(hosts) < 2: E.append("two-source but fewer than two different sites")
    secs = d["sections"]; seen = collections.Counter()
    for i, s in enumerate(secs):
        at = f"section {i+1}"
        if s.get("type") not in TYPES: E.append(f"{at}: type {s.get('type')}")
        L = s.get("lines", [])
        if not L and s.get("type") != "step": E.append(f"{at}: no lines")
        if s.get("type") == "step" and not (s.get("title") and s.get("do")): E.append(f"{at}: step needs title and do")
        for l in L:
            if not l.strip(): E.append(f"{at}: blank line")
            if l != unicodedata.normalize("NFC", l): E.append(f"{at}: not NFC: {l[:40]}")
            if not OK.match(l): E.append(f"{at}: stray characters {sorted(set(c for c in l if not OK.match(c)))}: {l[:50]}")
            if re.search(r"[०-९]", l) and s.get("type") != "para": W.append(f"{at}: digit in line: {l[:50]}")
            if "…" in l or "..." in l: E.append(f"{at}: cut short with dots: {l[:50]}")
            if re.search(f"(^|\\s)[{MATRA}ंःँ्]", l): E.append(f"{at}: loose matra: {l[:50]}")
            if re.search(f"[{MATRA}][{MATRA}]", l) or "््" in l: E.append(f"{at}: double matra: {l[:50]}")
            if "ऊँ" in l or "ऊं" in l: W.append(f"{at}: should this be ॐ? {l[:40]}")
            if len(l) > 170 and s.get("type") not in ("para","step"): W.append(f"{at}: very long line, split it: {l[:40]}")
        if d["kind"] in ("shloka","mantra") and not s.get("meaning"): E.append(f"{at}: needs meaning")
        for k in ("meaning","do","title"):
            if s.get(k) and re.search(r"[A-Za-z]", s[k]): E.append(f"{at}: Latin letters in {k}")
        seen["\n".join(L)] += 1
    body = sum(len(l) for s in secs for l in s.get("lines", []))
    if d["kind"] == "chalisa":
        c = sum(1 for s in secs if s["type"] == "chaupai")
        lines = sum(len(s["lines"]) for s in secs if s["type"] == "chaupai")
        if lines < 76: W.append(f"chalisa has {c} chaupai sections, {lines} lines (40 chaupais usually print as 80 lines)")
        if not any(s["type"] in ("doha","sortha") for s in secs): W.append("chalisa without any doha")
    if d["kind"] == "namavali" and len(secs) not in (108, 1000): W.append(f"namavali has {len(secs)} names")
    if d["kind"] in ("aarti","stotra","chalisa","bhajan") and body < 220: W.append(f"only {body} characters, is it complete?")
    n = [s["n"] for s in secs if isinstance(s.get("n"), int)]
    if n and sorted(set(n)) != list(range(min(n), max(n)+1)): W.append("verse numbers have a gap")
    for k in ("about","when"):
        if re.search(r"[A-Za-z]", d.get(k) or ""): E.append(f"Latin letters in {k}")
    return E, W
def main():
    a = sys.argv[1:]
    files = [pathlib.Path(x) if x.endswith(".json") else ROOT / f"{x}.json" for x in a] or sorted(ROOT.glob("*.json"))
    bad = 0; kinds = collections.Counter(); two = 0
    for f in files:
        E, W = check(f) if f.exists() else (["file not found"], [])
        if E or W: print(f"\n{f.stem}"); [print("  ERROR", e) for e in E[:12]]; [print("  look ", w) for w in W[:8]]
        bad += bool(E)
        if not E: d = json.loads(f.read_text()); kinds[d["kind"]] += 1; two += d["checked"] == "two-source"
    print(f"\n{len(files)} files, {bad} with errors, {two} two-source. {dict(kinds)}")
    sys.exit(bool(bad))
if __name__ == "__main__": main()
