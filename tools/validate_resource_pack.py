#!/usr/bin/env python3
"""Validate BolsRPG's Minecraft 26.4 resource pack with only Python's stdlib."""

from __future__ import annotations

import argparse
import json
import struct
import sys
import zlib
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PACK = ROOT / "resourcepacks" / "bolsrpg-resource-pack"
EXPECTED = ("relic", "talisman", "ring")
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"


def read_json(path: Path) -> dict:
    with path.open("r", encoding="utf-8") as handle:
        value = json.load(handle)
    if not isinstance(value, dict):
        raise ValueError(f"{path}: root JSON value must be an object")
    return value


def validate_png(path: Path) -> tuple[int, int]:
    raw = path.read_bytes()
    if not raw.startswith(PNG_SIGNATURE):
        raise ValueError(f"{path}: invalid PNG signature")
    offset = len(PNG_SIGNATURE)
    width = height = 0
    saw_ihdr = saw_iend = False
    while offset + 12 <= len(raw):
        length = struct.unpack(">I", raw[offset : offset + 4])[0]
        chunk_type = raw[offset + 4 : offset + 8]
        end = offset + 8 + length
        if end + 4 > len(raw):
            raise ValueError(f"{path}: truncated PNG chunk")
        chunk_data = raw[offset + 8 : end]
        expected_crc = struct.unpack(">I", raw[end : end + 4])[0]
        actual_crc = zlib.crc32(chunk_type + chunk_data) & 0xFFFFFFFF
        if expected_crc != actual_crc:
            raise ValueError(f"{path}: CRC mismatch in {chunk_type!r}")
        if chunk_type == b"IHDR":
            if saw_ihdr or length != 13:
                raise ValueError(f"{path}: invalid IHDR chunk")
            width, height = struct.unpack(">II", chunk_data[:8])
            if width < 1 or height < 1 or width > 1024 or height > 1024:
                raise ValueError(f"{path}: unexpected dimensions {width}x{height}")
            saw_ihdr = True
        if chunk_type == b"IEND":
            if length != 0:
                raise ValueError(f"{path}: invalid IEND chunk")
            saw_iend = True
            offset = end + 4
            break
        offset = end + 4
    if not saw_ihdr or not saw_iend or offset != len(raw):
        raise ValueError(f"{path}: missing IHDR/IEND or trailing data")
    return width, height


def validate_pack() -> None:
    meta = read_json(PACK / "pack.mcmeta")["pack"]
    if meta.get("min_format") != 104 or meta.get("max_format") != 104:
        raise ValueError("pack.mcmeta must target resource-pack format 104 exactly")

    for item_id in EXPECTED:
        item_path = PACK / "assets" / "bolsrpg" / "items" / f"{item_id}.json"
        item = read_json(item_path)
        model_ref = item.get("model", {}).get("model")
        if model_ref != f"bolsrpg:item/{item_id}":
            raise ValueError(f"{item_path}: unexpected model reference {model_ref!r}")

        model_path = PACK / "assets" / "bolsrpg" / "models" / "item" / f"{item_id}.json"
        model = read_json(model_path)
        textures = model.get("textures")
        layer0 = textures.get("layer0") if isinstance(textures, dict) else None
        if not isinstance(layer0, str) or not layer0.startswith("bolsrpg:item/"):
            raise ValueError(f"{model_path}: missing BolsRPG layer0 texture")
        texture_id = layer0.split(":", 1)[1]
        texture_path = PACK / "assets" / "bolsrpg" / "textures" / f"{texture_id}.png"
        width, height = validate_png(texture_path)
        print(f"OK: {item_id} model + texture ({width}x{height})")

    print("Resource pack JSON and PNG validation passed.")


def validate_zip(zip_path: Path) -> None:
    with zipfile.ZipFile(zip_path) as archive:
        bad_entry = archive.testzip()
        if bad_entry is not None:
            raise ValueError(f"{zip_path}: corrupt ZIP entry {bad_entry}")
        names = set(archive.namelist())
        required = {
            "pack.mcmeta",
            *(f"assets/bolsrpg/items/{item}.json" for item in EXPECTED),
            *(f"assets/bolsrpg/models/item/{item}.json" for item in EXPECTED),
            *(f"assets/bolsrpg/textures/item/{item}.png" for item in EXPECTED),
        }
        missing = sorted(required - names)
        if missing:
            raise ValueError(f"{zip_path}: missing entries: {', '.join(missing)}")
    print(f"ZIP validation passed: {zip_path}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--zip", type=Path, help="built resource-pack ZIP to validate")
    args = parser.parse_args()
    try:
        validate_pack()
        if args.zip:
            validate_zip(args.zip)
    except (OSError, ValueError, KeyError, TypeError, json.JSONDecodeError, zipfile.BadZipFile) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
