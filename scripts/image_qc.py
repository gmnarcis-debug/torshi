#!/usr/bin/env python3
"""
Torshi World Image Processing & Quality Control System
- Converts raw generated images to 1080x1080 WebP (< 200 KB) inside app/src/main/assets/images/{pickles,steps}/
- Audits all 60 pickles + steps for:
  * Missing files / empty paths
  * SHA-256 exact duplicates
  * Perceptual hash (dHash 64-bit) visual similarity
  * Aspect ratio (1:1), dimensions (>= 1080x1080), WebP format, size (< 200 KB)
  * Corrupt image detection
"""

import glob
import hashlib
import json
import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DRAWABLE_DIR = ROOT / "app/src/main/res/drawable"
ASSETS_PICKLES_DIR = ROOT / "app/src/main/assets/images/pickles"
ASSETS_STEPS_DIR = ROOT / "app/src/main/assets/images/steps"
ASSETS_TIPS_DIR = ROOT / "app/src/main/assets/images/tips"
SEED_DIR = ROOT / "app/src/main/java/com/example/data/seed"


def convert_to_webp_1080(src_path: Path, dst_path: Path, max_kb: int = 200) -> dict:
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    for quality in (86, 82, 78, 74, 68, 60):
        cmd = [
            "convert",
            str(src_path),
            "-auto-orient",
            "-resize", "1080x1080^",
            "-gravity", "center",
            "-extent", "1080x1080",
            "-strip",
            "-quality", str(quality),
            f"webp:{dst_path}",
        ]
        subprocess.run(cmd, check=True)
        size_bytes = dst_path.stat().st_size
        if size_bytes <= max_kb * 1024:
            return {"dst": str(dst_path), "bytes": size_bytes, "quality": quality}
    return {"dst": str(dst_path), "bytes": dst_path.stat().st_size, "quality": 60}


def process_pending_generated_images():
    ASSETS_PICKLES_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_STEPS_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_TIPS_DIR.mkdir(parents=True, exist_ok=True)

    # Upgrade original drawable pickles and tips into 1080x1080 WebP assets without deleting originals
    legacy_pickle_map = {
        "img_torshi_liteh.jpg": "torshi_liteh.webp",
        "img_torshi_anbeh.jpg": "torshi_mango.webp",
        "img_sir_torshi.jpg": "torshi_sir.webp",
        "img_kimchi.jpg": "torshi_kimchi.webp",
    }
    legacy_tip_map = {
        "img_tip_sterilize_jars.jpg": "tip_sterilize_jars.webp",
        "img_tip_fresh_crispy_veggies.jpg": "tip_fresh_crispy_veggies.webp",
        "img_tip_vinegar_types.jpg": "tip_choose_vinegar.webp",
        "img_tip_pickle_storage.jpg": "tip_fridge_storage.webp",
    }
    converted = []
    for src_name, dst_name in legacy_pickle_map.items():
        src = DRAWABLE_DIR / src_name
        dst = ASSETS_PICKLES_DIR / dst_name
        if src.exists() and not dst.exists():
            converted.append(convert_to_webp_1080(src, dst))
    for src_name, dst_name in legacy_tip_map.items():
        src = DRAWABLE_DIR / src_name
        dst = ASSETS_TIPS_DIR / dst_name
        if src.exists() and not dst.exists():
            converted.append(convert_to_webp_1080(src, dst))

    # Move & convert generated timestamped images from res/drawable to assets/images/{pickles,steps,tips}/
    for src in sorted(DRAWABLE_DIR.glob("*_[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9].*")):
        base = re.sub(r"_[0-9]{10,16}$", "", src.stem)
        if base.startswith("step_"):
            dst = ASSETS_STEPS_DIR / f"{base}.webp"
        elif base.startswith("tip_"):
            dst = ASSETS_TIPS_DIR / f"{base}.webp"
        else:
            dst = ASSETS_PICKLES_DIR / f"{base}.webp"
        res = convert_to_webp_1080(src, dst)
        converted.append(res)
        src.unlink()  # Remove temporary generated file from res/drawable

    return converted


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def dhash_64(path: Path) -> int:
    # 9x8 grayscale pixels via ImageMagick
    out = subprocess.check_output(
        ["convert", str(path), "-colorspace", "Gray", "-resize", "9x8!", "-depth", "8", "txt:-"],
        text=True,
    )
    grid = [[0] * 9 for _ in range(8)]
    for line in out.splitlines():
        m = re.match(r"^(\d+),(\d+):\s+\((\d+)", line.strip())
        if m:
            x, y, val = int(m.group(1)), int(m.group(2)), int(m.group(3))
            if 0 <= x < 9 and 0 <= y < 8:
                grid[y][x] = val
    bits = 0
    for y in range(8):
        for x in range(8):
            bits = (bits << 1) | (1 if grid[y][x] > grid[y][x + 1] else 0)
    return bits


def hamming_distance(a: int, b: int) -> int:
    return (a ^ b).bit_count()


def inspect_image(path: Path) -> dict:
    out = subprocess.check_output(
        ["identify", "-format", "%m %w %h", str(path)],
        text=True,
    ).strip()
    fmt, w_str, h_str = out.split()
    w, h = int(w_str), int(h_str)
    return {
        "format": fmt,
        "width": w,
        "height": h,
        "size_bytes": path.stat().st_size,
        "sha256": sha256_file(path),
        "dhash": dhash_64(path),
    }


def extract_seed_pickles() -> list:
    pickles = []
    seed_files = [
        "TraditionalSeedData.kt",
        "EggplantSeedData.kt",
        "VegetableSeedData.kt",
        "FruitSeedData.kt",
        "LocalSpecialSeedData.kt",
        "InternationalSeedData.kt",
    ]
    pattern = re.compile(
        r'PickleEntity\(\s*id\s*=\s*(\d+)L,\s*title\s*=\s*"([^"]+)",\s*englishTitle\s*=\s*"([^"]+)",.*?imagePath\s*=\s*"([^"]*)"',
        re.DOTALL,
    )
    for fname in seed_files:
        content = (SEED_DIR / fname).read_text(encoding="utf-8")
        for m in pattern.finditer(content):
            pickles.append({
                "id": int(m.group(1)),
                "title": m.group(2),
                "englishTitle": m.group(3),
                "imagePath": m.group(4),
                "seedFile": fname,
            })
    return sorted(pickles, key=lambda x: x["id"])


def extract_seed_tips() -> list:
    tips = []
    block_pattern = re.compile(
        r'^\s*tip\(\s*(\d+),\s*"([^"]+)",.*?^\s*\)',
        re.MULTILINE | re.DOTALL,
    )
    img_pattern = re.compile(r'imagePath\s*=\s*"([^"]*)"')
    for fname in ("GeneralTipsPart1.kt", "GeneralTipsPart2.kt"):
        content = (SEED_DIR / fname).read_text(encoding="utf-8")
        # Limit search after fun getTips()
        body = content.split("fun getTips()", 1)[-1]
        for m in block_pattern.finditer(body):
            block = m.group(0)
            img_m = img_pattern.search(block)
            tips.append({
                "id": int(m.group(1)),
                "title": m.group(2),
                "imagePath": img_m.group(1) if img_m else "",
                "seedFile": fname,
            })
    return sorted(tips, key=lambda x: x["id"])


def resolve_asset_or_drawable(image_path: str) -> Path | None:
    if not image_path:
        return None
    if image_path.startswith("asset:"):
        rel = image_path[len("asset:"):]
        p = ROOT / "app/src/main/assets" / rel
        return p if p.exists() else None
    if image_path.startswith("drawable:"):
        name = image_path[len("drawable:"):]
        for ext in (".jpg", ".jpeg", ".png", ".webp"):
            p = DRAWABLE_DIR / f"{name}{ext}"
            if p.exists():
                return p
    return None


def audit_collection(records: list) -> dict:
    missing = []
    corrupt = []
    spec_warnings = []
    sha_map = {}
    dhash_list = []
    valid_records = []

    for item in records:
        fpath = resolve_asset_or_drawable(item["imagePath"])
        if fpath is None:
            missing.append({
                "id": item["id"],
                "title": item["title"],
                "imagePath": item["imagePath"],
                "reason": "empty_path" if not item["imagePath"] else "file_not_found",
            })
            continue
        try:
            meta = inspect_image(fpath)
        except Exception as e:
            corrupt.append({"id": item["id"], "title": item["title"], "path": str(fpath), "error": str(e)})
            continue

        if meta["format"] != "WEBP" or meta["width"] < 1080 or meta["height"] < 1080 or meta["width"] != meta["height"] or meta["size_bytes"] > 200 * 1024:
            spec_warnings.append({"id": item["id"], "title": item["title"], **meta})

        sha_map.setdefault(meta["sha256"], []).append((item["id"], item["title"], str(fpath)))
        dhash_list.append((item["id"], item["title"], meta["dhash"]))
        valid_records.append({"id": item["id"], "title": item["title"], "imagePath": item["imagePath"], **meta})

    exact_dups = {k: v for k, v in sha_map.items() if len(v) > 1}
    near_dups = []
    for i in range(len(dhash_list)):
        for j in range(i + 1, len(dhash_list)):
            dist = hamming_distance(dhash_list[i][2], dhash_list[j][2])
            if dist <= 5:
                near_dups.append({
                    "a": (dhash_list[i][0], dhash_list[i][1]),
                    "b": (dhash_list[j][0], dhash_list[j][1]),
                    "hamming": dist,
                })

    return {
        "total": len(records),
        "valid_dedicated_images": len(valid_records),
        "missing_count": len(missing),
        "broken_path_count": sum(1 for m in missing if m["reason"] == "file_not_found"),
        "empty_path_count": sum(1 for m in missing if m["reason"] == "empty_path"),
        "corrupt_count": len(corrupt),
        "exact_duplicate_groups": len(exact_dups),
        "perceptual_near_duplicates": near_dups,
        "spec_warnings": spec_warnings,
        "missing": missing,
    }


def run_audit():
    pickle_report = audit_collection(extract_seed_pickles())
    tips_report = audit_collection(extract_seed_tips())
    return {
        "pickles": pickle_report,
        "general_tips": tips_report,
        "available_asset_pickle_webp_files": sorted(p.name for p in ASSETS_PICKLES_DIR.glob("*.webp")) if ASSETS_PICKLES_DIR.exists() else [],
        "available_asset_tip_webp_files": sorted(p.name for p in ASSETS_TIPS_DIR.glob("*.webp")) if ASSETS_TIPS_DIR.exists() else [],
        "available_step_webp_files": sorted(p.name for p in ASSETS_STEPS_DIR.glob("*.webp")) if ASSETS_STEPS_DIR.exists() else [],
    }


if __name__ == "__main__":
    if "--process" in sys.argv:
        conv = process_pending_generated_images()
        print(f"Converted {len(conv)} images:")
        for c in conv:
            print(f"  {c['dst']} -> {c['bytes'] / 1024:.1f} KB (q={c['quality']})")
    if "--audit" in sys.argv or "--process" not in sys.argv:
        rep = run_audit()
        print(json.dumps(rep, ensure_ascii=False, indent=2))
