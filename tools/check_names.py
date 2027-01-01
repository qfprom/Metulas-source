"""Compares every declaration of fn_<address> with its definition: name, parameter types and return type. python -I check_names.py <source folder>"""
import collections, re, sys
from pathlib import Path
T = collections.defaultdict(lambda: collections.defaultdict(list))
def norm(ps):
    out, depth, cur = [], 0, ""
    for ch in ps:
        if ch in "<([": depth += 1
        if ch in ">)]": depth -= 1
        if ch == "," and not depth: out.append(cur); cur = ""
        else: cur += ch
    if cur.strip() and cur.strip() != "void": out.append(cur)
    r = []
    for p in out:
        p = re.sub(r"\s*=.*", "", p.strip()); arr = bool(re.search(r"\[\w*\]$", p)); p = re.sub(r"\[\w*\]$", "", p).strip()
        m = re.match(r"(.*[\s\*&])(\w+)$", p)
        if m and m[1].strip() not in ("const", "struct", "unsigned") and m[2] not in ("int", "char"): p = m[1]
        p = re.sub(r"\s*([\*&])\s*", r"\1", p.strip()).replace("struct ", "")
        if not p.endswith("*"): p = re.sub(r"^const (\w+)$", r"\1", p)
        r.append(p + ("*" if arr else ""))
    return tuple(r)
for f in sorted(Path(sys.argv[1]).rglob("*")):
    if f.suffix not in (".h", ".cpp"): continue
    s = re.sub(r"//[^\n]*", "", f.read_text("utf-8"))
    for m in re.finditer(r"^((?:extern \"C\" |static |inline )?[\w:<>\*& ]+?[\s\*&])(fn_[0-9a-f]{8})(\w*)\(([^;{]*?)\)\s*(;|\{)", s, re.M):
        if not m[1].strip() or m[1].strip().startswith(("return", "else")) or "=" in m[1]: continue
        T[m[2]][(re.sub(r"\s*([\*&])\s*", r"\1", m[1].replace("static ", "").strip()), m[3], norm(m[4]))].append(f.parent.name + "/" + f.name + ("*" if m[5] == "{" else ""))
bad = 0
for a, v in sorted(T.items()):
    defs = [x for fs in v.values() for x in fs if x.endswith("*")]
    if len(v) > 1 or not defs:
        bad += 1; print(a, "NO DEFINITION" if not defs else "")
        for k, fs in v.items(): print("   ", k[0], k[1], k[2], fs)
print(len(T), "functions,", bad, "to fix")
