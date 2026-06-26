#!/usr/bin/env python3
"""Reorder @Test/@ParameterizedTest above @DisplayName, with DisplayName directly above method."""

from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

DISPLAY_TEST_PATTERN = re.compile(
    r"^(\s*)@DisplayName\((\"(?:\\.|[^\"])*\")\)\s*\n\s*\n\s*@Test\s*\n(\s*)void\s+",
    re.MULTILINE,
)

DISPLAY_PARAM_PATTERN = re.compile(
    r"^(\s*)@DisplayName\((\"(?:\\.|[^\"])*\")\)\s*\n\s*\n\s*(@ParameterizedTest\s*\n(?:\s*@\w+(?:\([^)]*\))?\s*\n)*)",
    re.MULTILINE,
)

BLANK_BETWEEN_TEST_AND_DISPLAY = re.compile(
    r"^(\s*)@Test\s*\n\s*\n(\s*)@DisplayName",
    re.MULTILINE,
)


def reorder_file(content: str) -> tuple[str, int]:
    changes = 0

    def replace_test(match: re.Match[str]) -> str:
        nonlocal changes
        changes += 1
        indent, display, method_indent = match.groups()
        return f"{indent}@Test\n{indent}@DisplayName({display})\n{method_indent}void "

    content = DISPLAY_TEST_PATTERN.sub(replace_test, content)

    def replace_param(match: re.Match[str]) -> str:
        nonlocal changes
        changes += 1
        indent, display, param_block = match.groups()
        block = param_block.rstrip("\n")
        return f"{indent}{block}\n{indent}@DisplayName({display})\n"

    content = DISPLAY_PARAM_PATTERN.sub(replace_param, content)

    def remove_blank(match: re.Match[str]) -> str:
        nonlocal changes
        changes += 1
        indent, display_indent = match.groups()
        return f"{indent}@Test\n{display_indent}@DisplayName"

    content, blank_fixes = BLANK_BETWEEN_TEST_AND_DISPLAY.subn(remove_blank, content)
    return content, changes + blank_fixes


def main() -> int:
    total = 0
    files_changed = 0
    for path in sorted(ROOT.rglob("*.java")):
        if "src/test" not in str(path) and not path.name.endswith("IT.java"):
            continue
        if "@DisplayName" not in path.read_text(encoding="utf-8"):
            continue
        content = path.read_text(encoding="utf-8")
        new_content, count = reorder_file(content)
        if new_content != content:
            path.write_text(new_content, encoding="utf-8")
            if count:
                print(f"{path.relative_to(ROOT)}: {count}")
            files_changed += 1
            total += count
    print(f"\nUpdated {files_changed} files ({total} replacements)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
