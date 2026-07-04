#!/usr/bin/env python3
"""Recover files from a Claude Code JSONL transcript.

Walks tool_use entries chronologically, replaying Write and Edit calls
against the old project prefix, then writes the final contents to the new
project root.
"""
import json
import os
import sys
from pathlib import Path

TRANSCRIPT = "/sessions/zen-eager-noether/mnt/.claude/projects/-sessions-zen-eager-noether/f9b4a026-81b8-4ecc-a15c-d2b56a3c7f7e.jsonl"
OLD_PREFIX = "/sessions/zen-eager-noether/mnt/outputs/ShinobiCore/"
NEW_PREFIX = "/sessions/zen-eager-noether/mnt/ShinobiReborn/ShinobiCore/"


def iter_tool_uses(path):
    """Yield (name, input_dict) for every tool_use block, in file order."""
    with open(path, "r", encoding="utf-8") as f:
        for line_no, line in enumerate(f, 1):
            line = line.strip()
            if not line:
                continue
            try:
                obj = json.loads(line)
            except json.JSONDecodeError as e:
                print(f"WARN: bad JSON at line {line_no}: {e}", file=sys.stderr)
                continue
            msg = obj.get("message")
            if not isinstance(msg, dict):
                continue
            content = msg.get("content")
            if not isinstance(content, list):
                continue
            for block in content:
                if not isinstance(block, dict):
                    continue
                if block.get("type") == "tool_use":
                    yield line_no, block.get("name"), block.get("input") or {}


def main():
    files = {}  # old_path -> current content (str)
    write_count = 0
    edit_count = 0
    edit_fail = 0

    for line_no, name, inp in iter_tool_uses(TRANSCRIPT):
        if name == "Write":
            fp = inp.get("file_path")
            content = inp.get("content")
            if not fp or content is None:
                continue
            if not fp.startswith(OLD_PREFIX):
                continue
            files[fp] = content
            write_count += 1
        elif name == "Edit":
            fp = inp.get("file_path")
            old = inp.get("old_string")
            new = inp.get("new_string")
            replace_all = bool(inp.get("replace_all", False))
            if not fp or old is None or new is None:
                continue
            if not fp.startswith(OLD_PREFIX):
                continue
            if fp not in files:
                print(f"WARN: Edit at line {line_no} for unknown file {fp}", file=sys.stderr)
                edit_fail += 1
                continue
            cur = files[fp]
            if replace_all:
                if old not in cur:
                    print(f"WARN: Edit(replace_all) at line {line_no} old_string not found in {fp}", file=sys.stderr)
                    edit_fail += 1
                    continue
                files[fp] = cur.replace(old, new)
            else:
                count = cur.count(old)
                if count == 0:
                    print(f"WARN: Edit at line {line_no} old_string not found in {fp}", file=sys.stderr)
                    edit_fail += 1
                    continue
                if count > 1:
                    print(f"WARN: Edit at line {line_no} old_string not unique in {fp} (count={count}); replacing first", file=sys.stderr)
                files[fp] = cur.replace(old, new, 1)
            edit_count += 1

    # Write files out.
    written = []
    for old_path, content in files.items():
        rel = old_path[len(OLD_PREFIX):]
        new_path = os.path.join(NEW_PREFIX, rel)
        os.makedirs(os.path.dirname(new_path), exist_ok=True)
        with open(new_path, "w", encoding="utf-8") as f:
            f.write(content)
        written.append(new_path)

    print(f"\n--- Summary ---")
    print(f"Write tool calls captured: {write_count}")
    print(f"Edit tool calls applied:   {edit_count}")
    print(f"Edit failures:             {edit_fail}")
    print(f"Distinct files written:    {len(written)}")
    print()
    print("--- File list (sorted) ---")
    for p in sorted(written):
        size = os.path.getsize(p)
        print(f"{size:8d}  {p}")
    total = sum(os.path.getsize(p) for p in written)
    print(f"\nTotal bytes: {total}")
    print(f"Total files: {len(written)}")


if __name__ == "__main__":
    main()
