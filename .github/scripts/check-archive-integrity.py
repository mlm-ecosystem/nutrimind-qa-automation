"""Read-only verification of the archived report manifest and latest report."""
import argparse
import hashlib
import json
from pathlib import Path
import re


def digest(path):
    return hashlib.sha256(path.read_bytes()).digest()


def check(archive):
    entries = json.loads((archive / "runs.json").read_text(encoding="utf-8"))
    if not isinstance(entries, list) or not entries:
        raise ValueError("Archive manifest is empty or invalid")
    index = (archive / "index.html").read_text(encoding="utf-8")
    keys = set()
    for entry in entries:
        key = entry["key"]
        if not isinstance(key, str) or not re.fullmatch(r"\d+-\d+", key) or key in keys:
            raise ValueError("Archive manifest has an invalid or duplicate run key")
        keys.add(key)
        if not (archive / "runs" / key / "index.html").is_file():
            raise ValueError(f"Report is missing for run {key}")
        if f'runs/{key}/' not in index:
            raise ValueError(f"Index link is missing for run {key}")
    latest = archive / "latest"
    if digest(latest / "index.html") != digest(archive / "runs" / entries[0]["key"] / "index.html"):
        raise ValueError("Latest report does not match the first manifest entry")
    history = latest / "history" / "history.json"
    if not history.is_file():
        raise ValueError("Latest report history is missing")
    if not isinstance(json.loads(history.read_text(encoding="utf-8")), dict):
        raise ValueError("Latest report history is invalid")
    return len(entries)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive", type=Path)
    arguments = parser.parse_args()
    print(f"Archive verified: {check(arguments.archive)} reports")
