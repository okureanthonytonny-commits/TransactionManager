#!/usr/bin/env python3
import json
import re
import sys
from pathlib import Path

from jsonschema import Draft202012Validator, FormatChecker

ROOT = Path(__file__).resolve().parent.parent
SCHEMA = ROOT / "docs/schemas/session_summary.schema.json"
SUMMARIES = ROOT / "docs/session_summaries"


def check(path, validator):
    # File name, JSON syntax, then schema
    if not re.fullmatch(r"session-\d{4}\.json", path.name):
        return ["name must be session-NNNN.json"]
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except ValueError as error:
        return [f"invalid JSON: {error}"]
    return [
        f"{'/'.join(map(str, e.path)) or '(root)'}: {e.message}"
        for e in validator.iter_errors(data)
    ]


def main():
    schema = json.loads(SCHEMA.read_text(encoding="utf-8"))
    Draft202012Validator.check_schema(schema)
    validator = Draft202012Validator(schema, format_checker=FormatChecker())
    files = sorted(p for p in SUMMARIES.iterdir() if p.is_file())
    failed = not files
    for path in files:
        for error in check(path, validator):
            print(f"{path.name}: {error}")
            failed = True
    print("FAILED" if failed else f"OK: {len(files)} summaries")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
