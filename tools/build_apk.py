"""Builds the private 1:1 port as an APK (package com.claude.metaulas).

    (run by tools/build.sh)  python tools/build_apk.py --apk <original APK> --original <the same, unpacked> --smali <its smali folder> --smali32 <same for games32.apk>
                              --assets <extracted pack> --unity <editor> --java <compiled classes> --native <.so> [--step NAME]

Steps: pak (once, 500 MB), res, dex, games32, apk. Each step writes to app/build1to1 and can run alone.
"""
import argparse, hashlib, json, os, re, shutil, struct, subprocess, sys, zipfile, zlib
from pathlib import Path
import numpy as np

ROOT = Path(__file__).resolve().parent.parent
OLD, NEW = "com.stormwiwormpi.metulas", "com.claude.metaulas"
CLASSES = ("MainActivity HostActivity HostStart WindowLink WindowServer PartyService ReturnService CaptureService OverlayActivity "
           "RestartActivity NotifListener AppCloserService ApkProvider BootReceiver PhoneVr vr").split()
OWN = ("libv40shell.so", "libmetulas_xr.so", "libmetulas_menu.so")      # libraries that are built from the source in native/
M, G = (1 << 64) - 1, 0x9E3779B97F4A7C15
TABLE_KEY, FILE_KEY = 0x51A7F3C9D2E8B401, (-0x5AB00AC5A0E2C90F) & M
u = np.uint64


def rename(text: str) -> str:
    """Package name to the new one; names of classes stay."""
    return re.sub(re.escape(OLD) + r"(?!\.(?:" + "|".join(CLASSES) + r")\b)", NEW, text)


def crypt(data: bytes, state: int) -> bytes:
    with np.errstate(all="ignore"):
        i = np.arange(1, (len(data) + 7) // 8 + 1, dtype=u)
        z = u(state & M) + i * u(G)
        z = (z ^ (z >> u(30))) * u((-0x40A7B892E31B1A47) & M)
        z = (z ^ (z >> u(27))) * u((-0x6B2FB644ECCEEE15) & M)
        key = (z ^ (z >> u(31))).tobytes()[:len(data)]
    return (np.frombuffer(data, np.uint8) ^ np.frombuffer(key, np.uint8)).tobytes()


def make_pak(assets: Path, out: Path):
    index = {int(k, 16): assets / v for k, v in json.loads((assets / "index.json").read_text()).items()
             if k not in json.loads((ROOT / "tools/left_out_assets.json").read_text())}
    entries, at = [], 16 + 24 * len(index)
    with open(out, "wb") as f:
        f.seek(at)
        for h, path in sorted(index.items()):      # the readers search the sorted table
            data = library(path.read_bytes(), path.name) if path.suffix == ".so" else path.read_bytes()
            seed = int.from_bytes(hashlib.sha256(struct.pack("<Q", h)).digest()[:4], "little")
            f.write(crypt(data, h ^ ((seed * G) & M) ^ FILE_KEY))
            entries.append((h, at, len(data), seed)); at += len(data)
        seed = 0x6D657461
        f.seek(0); f.write(b"M4P1" + struct.pack("<III", len(entries), seed, 0))
        f.write(crypt(b"".join(struct.pack("<QQII", *e) for e in entries), ((seed * G) & M) ^ TABLE_KEY))
    print(f"pak: {len(entries)} files, {at / 1e6:.0f} MB")


def axml(data: bytes) -> bytes:
    """Renames the package in the string pool of a binary manifest and writes relative class names in full."""
    assert struct.unpack_from("<HH", data, 0) == (3, 8) and struct.unpack_from("<H", data, 8)[0] == 1
    _, _, size, count, styles, flags, start, _ = struct.unpack_from("<HHIIIIII", data, 8)
    assert styles == 0
    strings = []
    for i in range(count):
        p = 8 + start + struct.unpack_from("<I", data, 36 + 4 * i)[0]
        if flags & 256:
            def length(p):
                n = data[p]
                return (((n & 127) << 8) | data[p + 1], p + 2) if n & 128 else (n, p + 1)
            _, p = length(p); n, p = length(p); strings.append(data[p:p + n].decode("utf-8"))
        else:
            n = struct.unpack_from("<H", data, p)[0]; assert n < 0x8000
            strings.append(data[p + 2:p + 2 + 2 * n].decode("utf-16-le"))
    strings = [OLD + s if s[:1] == "." and s[1:] in CLASSES else rename(s) for s in strings]
    offsets, body = [], b""
    for s in strings:
        offsets.append(len(body)); body += struct.pack("<H", len(s.encode("utf-16-le")) // 2) + s.encode("utf-16-le") + b"\0\0"
    body += b"\0" * (-len(body) % 4)
    head = 28 + 4 * count
    pool = struct.pack("<HHIIIIII", 1, 28, head + len(body), count, 0, 0, head, 0) + struct.pack(f"<{count}I", *offsets) + body
    rest = data[8 + size:]
    return struct.pack("<HHI", 3, 8, 8 + len(pool) + len(rest)) + pool + rest


def arsc(data: bytes) -> bytes:
    old, new = OLD.encode("utf-16-le"), NEW.encode("utf-16-le")
    return data.replace(old + b"\0\0", new + b"\0" * (len(old) - len(new)) + b"\0\0")


def embedded_dex(data: bytes) -> bytes:
    """Renames the package in a DEX file and fills it up to its old size with a longer source file name."""
    if OLD.encode() not in data: return data
    jars = Path(os.environ["SMALI"])
    work = ROOT / "app/build1to1/dexwork"; shutil.rmtree(work, ignore_errors=True); work.mkdir(parents=True)
    (work / "in.dex").write_bytes(data)
    run("java", "-Xmx400m", "-jar", jars / "baksmali.jar", "d", "-o", work / "smali", work / "in.dex")
    texts = {p: re.sub(r'"(?:[^"\\\n]|\\.)*"', lambda m: rename(m[0]), p.read_text("utf-8")) for p in (work / "smali").rglob("*.smali")}
    fill = 0
    for _ in range(4):
        for p, text in texts.items(): p.write_text(re.sub(r'(?m)^(\.source ".*?)(\.java")', lambda m: m[1] + "_" * fill + m[2], text), "utf-8", newline="\n")
        run("java", "-Xmx400m", "-jar", jars / "smali.jar", "a", "--api", 29, "-o", work / "out.dex", work / "smali")
        out = (work / "out.dex").read_bytes()
        if len(out) == len(data): break
        fill += len(data) - len(out)
        assert fill >= 0, "the new DEX is larger than the old one"
    assert len(out) == len(data) and zlib.adler32(out[12:]) == struct.unpack_from("<I", out, 8)[0]
    shutil.rmtree(work)
    return out


def library(data: bytes, name: str) -> bytes:
    """The new name is shorter, so text that contains the package name is replaced in place."""
    def fix(m):
        new = rename(m[0].decode()).encode()
        return new + b"\0" * (len(m[0]) - len(new))
    # A DEX inside a library has a checksum, sorted texts and a size fixed in the code: it is built again with the same size.
    parts = {}
    for m in re.finditer(rb"dex\n0\d\d\0", data):
        size = struct.unpack_from("<I", data, m.start() + 32)[0]
        if m.start() + size <= len(data): parts[m.start()] = embedded_dex(data[m.start():m.start() + size])
    out = re.sub(rb"[\x20-\x7e]*" + re.escape(OLD.encode()) + rb"[\x20-\x7e]*", fix, data)
    for at, dex in parts.items(): out = out[:at] + dex + out[at + len(dex):]
    assert len(out) == len(data)
    print(f"{name}: {sum(a != b for a, b in zip(data, out))} bytes changed")
    return out


def run(*command):
    print(">", Path(str(command[0])).name, " ".join(map(str, command[1:]))[:150], flush=True)
    if subprocess.run([str(c) for c in command]).returncode:
        sys.exit("step failed")


def main():
    a = argparse.ArgumentParser()
    for n in "apk original smali smali32 assets unity java native openxr".split(): a.add_argument("--" + n, type=Path)
    a.add_argument("--step", default="all"); a = a.parse_args()
    out = ROOT / "app/build1to1"; out.mkdir(parents=True, exist_ok=True)
    sdk = a.unity / "Data/PlaybackEngines/AndroidPlayer/SDK"
    tools = sorted((sdk / "build-tools").iterdir())[-1]; platform = sdk / "platforms/android-36/android.jar"
    smali = Path(os.environ["SMALI"]) / "smali.jar"
    key = ROOT / "app/debug.keystore"
    step = lambda n: a.step in ("all", n)
    d8 = lambda into, *files: run("java", "-Xmx700m", "-cp", tools / "lib/d8.jar", "com.android.tools.r8.D8", "--release", "--min-api", 29, "--lib", platform, "--output", into, *files)

    def sign(source, target):
        if not key.exists():
            run("keytool", "-genkeypair", "-keystore", key, "-storepass", "android", "-keypass", "android", "-alias", "debug",
                "-keyalg", "RSA", "-keysize", "2048", "-validity", "10000", "-dname", "CN=OldHome debug")
        run(tools / "zipalign.exe", "-f", "-p", 4, source, out / "aligned.tmp")
        run("java", "-Xmx700m", "-jar", tools / "lib/apksigner.jar", "sign", "--v4-signing-enabled", "false", "--ks", key, "--ks-pass", "pass:android", "--out", target, out / "aligned.tmp")
        run("java", "-Xmx700m", "-jar", tools / "lib/apksigner.jar", "verify", "--min-sdk-version", 29, target)
        (out / "aligned.tmp").unlink()

    if step("pak") and not (out / "m.pak").exists(): make_pak(a.assets, out / "m.pak")
    if step("res"):
        (out / "AndroidManifest.xml").write_bytes(axml((a.original / "AndroidManifest.xml").read_bytes()))
        (out / "resources.arsc").write_bytes(arsc((a.original / "resources.arsc").read_bytes()))
    if step("dex"):
        jar = out / "classes.jar"
        with zipfile.ZipFile(jar, "w") as z:
            for p in sorted(a.java.rglob("*.class")): z.write(p, p.relative_to(a.java).as_posix())
        shutil.rmtree(out / "dex", ignore_errors=True); (out / "dex").mkdir()
        d8(out / "dex", jar)
        run("java", "-Xmx700m", "-jar", smali, "a", "--api", 29, "-o", out / "dex/classes2.dex", a.smali / "org")
    if step("games32"):
        work = out / "smali32"; shutil.rmtree(work, ignore_errors=True)
        for p in (a.smali32 / "smali").rglob("*.smali"):
            q = work / p.relative_to(a.smali32 / "smali"); q.parent.mkdir(parents=True, exist_ok=True)
            q.write_text(re.sub(r'"(?:[^"\\\n]|\\.)*"', lambda m: rename(m[0]), p.read_text("utf-8")), "utf-8", newline="\n")
        run("java", "-Xmx700m", "-jar", smali, "a", "--api", 29, "-o", out / "games32.dex", work)
        with zipfile.ZipFile(a.original / "assets/games32.apk") as s, zipfile.ZipFile(out / "games32.tmp", "w", zipfile.ZIP_DEFLATED) as z:
            for i in s.infolist():
                if i.filename.startswith("META-INF"): continue
                d = s.read(i)
                if i.filename == "AndroidManifest.xml": d = axml(d)
                if i.filename == "resources.arsc": d = arsc(d)
                if i.filename == "classes.dex": d = (out / "games32.dex").read_bytes()
                if i.filename.endswith(".so"): d = library(d, i.filename)
                z.writestr(i.filename, d, zipfile.ZIP_STORED if i.filename.endswith(".arsc") else zipfile.ZIP_DEFLATED)
        sign(out / "games32.tmp", out / "games32.apk"); (out / "games32.tmp").unlink()
    if step("apk"):
        with zipfile.ZipFile(out / "unsigned.tmp", "w", zipfile.ZIP_DEFLATED, compresslevel=5) as z:
            z.write(out / "AndroidManifest.xml", "AndroidManifest.xml")
            z.write(out / "resources.arsc", "resources.arsc", zipfile.ZIP_STORED)
            with zipfile.ZipFile(a.apk) as s:      # not from the unpacked folder: Windows merges names that differ only in case
                for i in s.infolist():
                    if i.filename.startswith("res/"): z.writestr(i.filename, s.read(i), i.compress_type)
            for p in sorted((out / "dex").glob("*.dex")): z.write(p, p.name)
            for p in sorted((a.original / "lib/arm64-v8a").glob("*.so")):
                own = a.native.parent / p.name      # built from source; the others are the original files with the new package name
                data = own.read_bytes() if p.name in OWN else library(p.read_bytes(), p.name)
                if p.name in OWN: assert rename(data.decode("latin1")) == data.decode("latin1"), f"old package name in {p.name}"
                z.writestr("lib/arm64-v8a/" + p.name, data, zipfile.ZIP_DEFLATED)
            z.write(out / "games32.apk", "assets/games32.apk", zipfile.ZIP_STORED)
            z.write(out / "m.pak", "assets/m.pak", zipfile.ZIP_STORED)
        sign(out / "unsigned.tmp", out / "Metaulas-1to1.apk"); (out / "unsigned.tmp").unlink()


main()
