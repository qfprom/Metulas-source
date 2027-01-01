"""Compares our compiled app with the original, method by method: texts, calls, fields and unusual numbers.

    python tools/compare_code.py <original smali folder> <our smali folder> [METHOD ...]
"""
import collections, re, struct, sys
from pathlib import Path
orig, ours = Path(sys.argv[1]), Path(sys.argv[2]); want = sys.argv[3:]
norm = lambda s: re.sub(r"Lo/[LU]c_", "Lo/", s)
SKIP = re.compile(r"Ljava/lang/(StringBuilder|String;->(valueOf|concat)|Integer;->(valueOf|intValue)|Float;->(valueOf|floatValue)|Long;->(valueOf|longValue)|Boolean;->(valueOf|booleanValue)|Double;->|Object;->(getClass|<init>)|Math;|Throwable;->addSuppressed|AutoCloseable|StringBuffer)|Ljava/util/Objects;|\$r8\$|Lo/Rethrow;")
CONCAT = re.compile(r"Lo/a;->\w+\([^)]*\)Ljava/lang/(String|StringBuilder);")

known = {c.relative_to(orig).as_posix()[:-6].split(".")[0] for c in orig.rglob("*.smali")} | {re.search(r"(?m)^\.class .*?L(\S+);$", c.read_text("utf-8"))[1] for c in orig.rglob("*.smali")}
OWN = {re.search(r"(?m)^\.class .*?L(\S+);$", c.read_text("utf-8"))[1]: set(re.findall(r"(?m)^\.method .*?(\S+)$", c.read_text("utf-8"))) for c in orig.rglob("*.smali")}
own = lambda call: call.split("->")[1] in OWN.get(call.split("->")[0][1:-1], ())
SAME = re.compile(r"C (close\(\)V|hashCode\(\)I|equals\(|iterator\(\)|hasNext\(\)|next\(\)L|size\(\)I|get\(I\)L|length\(\)I|isEmpty\(\)Z|ordinal\(\)I)")
LEFT = ("Steam", "Rift", "Home 1.0")
java = Path(__file__).resolve().parent.parent / "java"
LEFT_OUT = set()
for f in java.rglob("*.java"):
    s = f.read_text("utf-8")
    if "LEFT OUT" in s:
        c = f.parent.name.removesuffix(".1")
        if f.parent.name in ("J4", "R3") and f.parent.parent.name == "o": LEFT_OUT.add(c + "." + f.stem[4:])
        else:
            for part in re.split(r"(?m)^(?=    (?:public|private|protected|static|final|void)[^=;]*\()", s):
                if "LEFT OUT" in part and (m := re.match(r"    [^(]*?(\w+)\(", part)): LEFT_OUT.add(c + "." + ("<init>" if m[1] == c else m[1]))

def methods(path):
    out, cur, name = {}, None, None
    here = re.search(r"(?m)^\.class .*?L(\S+);$", norm(path.read_text("utf-8")))[1]
    for l in norm(path.read_text("utf-8")).split("\n"):
        l = l.strip()
        if l.startswith(".method"): name = l.split()[-1]; cur = collections.Counter(); continue
        if l.startswith(".end method"): out[name] = cur; cur = None; continue
        if cur is None or not l or l[0] in "#.:": continue
        if m := re.match(r'const-string(?:/jumbo)? \w+, (".*")$', l): cur["T " + m[1]] += 1
        elif m := re.match(r"invoke-\S+ \{[^}]*\}, (\S+)$", l):
            if not SKIP.search(m[1]) and not CONCAT.match(m[1]): cur["H " + m[1].split("->")[1] if m[1].startswith("L" + here + ";->") and m[1].split("->")[1] not in OWN.get(here, ()) and here in OWN else "C " + (m[1] if m[1].startswith(("Lo/", "Lcom/storm")) and m[1].split("->")[0][1:-1] in known and own(m[1]) else m[1].split("->")[1])] += 1
        elif m := re.match(r"([is])(get|put)\S* .*, (\S+:\S+)$", l): cur[("R " if m[2] == "get" else "W ") + m[3]] += 1
        elif m := re.match(r"const(?:-wide)?(?:/\S+)? \w+, (-?0x[0-9a-f]+)(L?)", l):
            v = int(m[1], 16)
            if not m[2] and "high16" not in l and abs(v) < 256: continue
            cur["N " + m[1] + m[2]] += 1
    for _ in range(6):          # helpers that only our version has count as part of the method that calls them
        for c in out.values():
            for k in [k for k in c if k[0] == "H"]:
                n = c.pop(k); h = out.get(k[2:])
                if h is None: c["C " + k[2:]] += n          # inherited from Android
                else:
                    for x, v in h.items(): c[x] += n * v
    return out

total = same = 0; rows = []
for p in sorted(orig.rglob("*.smali")):
    rel = p.relative_to(orig).as_posix()
    if rel.startswith("org/"): continue
    cls = re.search(r"(?m)^\.class .*?(\S+);$", p.read_text("utf-8"))[1]
    simple = cls.split("/")[-1]
    q = ours / (cls[1:].replace("o/", "o/" + ("Lc_" if simple[0].islower() else "Uc_"), 1) + ".smali") if cls.startswith("Lo/") else ours / (cls[1:] + ".smali")
    if not q.exists(): print("no class", cls); continue
    a, b = methods(p), methods(q)
    for name, x in a.items():
        y = b.get(name)
        if y is None: continue
        total += 1
        # a field read or a constant may be repeated differently by the compiler: only presence counts there; texts and calls count exactly
        keys = lambda c: {k for k in c if k[0] in "RWN" or SAME.match(k)}
        miss = sorted(keys(x) - keys(y)) + sorted((collections.Counter({k: v for k, v in x.items() if k[0] in "TC" and not SAME.match(k)}) - y).elements())
        more = sorted(keys(y) - keys(x)) + sorted((collections.Counter({k: v for k, v in y.items() if k[0] in "TC" and not SAME.match(k)}) - x).elements())
        if not miss and not more: same += 1; continue
        rows.append((len(miss) + len(more), ("~" if f"{simple}.{name.split(chr(40))[0]}" in LEFT_OUT else "") + f"{simple}.{name}", miss, more, sum(x.values())))
print(f"methods {total}, equal {same}, different {len(rows)}")
if want:
    for n, name, miss, more, size in rows:
        if any(name.lstrip("~").startswith(w) for w in want): print("==", name, "\n  missing", *miss, sep="\n    "); print("  extra", *more, sep="\n    ")
else:
    for n, name, miss, more, size in sorted(rows, key=lambda r: -r[0]): print(n, size, name[:60], "| missing", len(miss), "extra", len(more))
