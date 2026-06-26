#!/usr/bin/env python3
"""Rename test methods to Sonar pattern (test + camelCase) and add @DisplayName."""

from __future__ import annotations

import re
import sys
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

EXCLUDE_FILES = {
    "UnitTest.java",
    "UseCaseTest.java",
    "IntegrationTest.java",
    "PostgreSQLGatewayTest.java",
    "E2ETest.java",
    "ControllerTest.java",
    "JacksonTest.java",
    "AmqpTest.java",
    "E2EPostgreSQLExtension.java",
}

METHOD_PATTERN = re.compile(
    r"^(\s*)((?:@\w+(?:\([^)]*\))?\s*\n\s*)*)"
    r"(void|public void)\s+([a-zA-Z][a-zA-Z0-9_]*)\s*\(",
    re.MULTILINE,
)

DISPLAY_NAME_IMPORT = "import org.junit.jupiter.api.DisplayName;"

PARAMETERIZED_METHODS_WITH_TEMPLATES: dict[str, str] = {
    "givenAValidTerm_whenCallsFindAll_shouldReturnFiltered": (
        "Given valid term {0}, when calls find all, should return filtered"
    ),
    "givenAValidSortAndDirection_whenCallsFindAll_shouldReturnOrdered": (
        "Given valid sort {0} and direction {1}, when calls find all, should return ordered"
    ),
    "givenAValidPaging_whenCallsFindAll_shouldReturnPaged": (
        "Given page {0} and per page {1}, when calls find all, should return paged"
    ),
}

TEST_METHOD_DISPLAY_NAMES: dict[str, str] = {
    "testMarshall": "should marshall to JSON",
    "testUnmarshall": "should unmarshall from JSON",
    "testDependenciesInjected": "should inject dependencies",
    "testMain": "should run main without error",
}


def humanize(camel: str) -> str:
    if not camel:
        return ""
    spaced = re.sub(r"([A-Z])", r" \1", camel).strip()
    return spaced.lower()


def bdd_display_name(method_name: str) -> str:
    if method_name == "givenWhenCallsListWorshipDepartments_shouldReturnWorshipDepartments":
        when_part, should_part = "CallsListWorshipDepartments", "ReturnWorshipDepartments"
        return f"When {humanize(when_part)}, should {humanize(should_part)}"

    when_idx = method_name.find("_when")
    should_idx = method_name.find("_should")
    if when_idx >= 0 and should_idx > when_idx:
        given_part = method_name[:when_idx]
        when_part = method_name[when_idx + len("_when") : should_idx]
        should_part = method_name[should_idx + len("_should") :]
        if given_part == "given":
            return f"When {humanize(when_part)}, should {humanize(should_part)}"
        given_text = humanize(given_part.removeprefix("given"))
        return (
            f"Given {given_text}, when {humanize(when_part)}, should {humanize(should_part)}"
        )

    raise ValueError(f"Cannot derive BDD display name for {method_name}")


def e2e_display_name(method_name: str) -> str:
    text = humanize(method_name)
    if text:
        text = text[0].upper() + text[1:]
    return text.replace(" i ", " I ")


def merge_bdd_parts(old_name: str) -> str:
    parts = old_name.split("_")
    if len(parts) == 1:
        return parts[0]
    merged = parts[0]
    for part in parts[1:]:
        if part:
            merged += part[0].upper() + part[1:]
    return merged


def new_method_name(old_name: str) -> str:
    if old_name.startswith("test") and "_" not in old_name:
        if len(old_name) == 4:
            return old_name
        if len(old_name) > 4 and old_name[4].isupper():
            return old_name
    if old_name.startswith("asA"):
        merged = merge_bdd_parts(old_name)
        return "test" + merged[0].upper() + merged[1:]
    if old_name.startswith("given") or "_when" in old_name or "_should" in old_name:
        merged = merge_bdd_parts(old_name)
        return "test" + merged[0].upper() + merged[1:]
    if old_name.startswith("test"):
        return old_name
    return "test" + old_name[0].upper() + old_name[1:]


def display_name_for(old_name: str, is_parameterized: bool) -> str:
    if old_name in PARAMETERIZED_METHODS_WITH_TEMPLATES:
        return PARAMETERIZED_METHODS_WITH_TEMPLATES[old_name]
    if old_name in TEST_METHOD_DISPLAY_NAMES:
        return TEST_METHOD_DISPLAY_NAMES[old_name]
    if old_name.startswith("asA"):
        return e2e_display_name(old_name)
    if old_name.startswith("given"):
        return bdd_display_name(old_name)
    if old_name.startswith("test"):
        remainder = old_name[4:]
        return humanize(remainder) if remainder else old_name
    return humanize(old_name)


@dataclass
class MethodChange:
    old_name: str
    new_name: str
    display_name: str
    indent: str
    annotations: str
    visibility: str
    is_parameterized: bool


def find_test_files() -> list[Path]:
    files: list[Path] = []
    for pattern in ("**/src/test/**/*.java", "**/*IT.java"):
        for path in ROOT.glob(pattern):
            if path.name in EXCLUDE_FILES:
                continue
            if path.name.endswith("Test.java") or path.name.endswith("IT.java"):
                files.append(path)
    return sorted(set(files))


def parse_methods(content: str) -> list[tuple[re.Match[str], MethodChange]]:
    changes: list[tuple[re.Match[str], MethodChange]] = []
    for match in METHOD_PATTERN.finditer(content):
        indent, annotations, visibility, method_name = match.groups()
        if "@Test" not in annotations and "@ParameterizedTest" not in annotations:
            continue
        if "@DisplayName" in annotations:
            continue

        is_parameterized = "@ParameterizedTest" in annotations
        old_name = method_name
        computed_name = new_method_name(old_name)
        display = display_name_for(old_name, is_parameterized)

        changes.append(
            (
                match,
                MethodChange(
                    old_name=old_name,
                    new_name=computed_name,
                    display_name=display,
                    indent=indent,
                    annotations=annotations,
                    visibility=visibility,
                    is_parameterized=is_parameterized,
                ),
            )
        )
    return changes


def resolve_collisions(changes: list[MethodChange]) -> list[MethodChange]:
    seen: dict[str, int] = {}
    resolved: list[MethodChange] = []
    for change in changes:
        name = change.new_name
        if name not in seen:
            seen[name] = 0
            resolved.append(change)
            continue
        seen[name] += 1
        suffix = str(seen[name] + 1)
        change.new_name = name + suffix
        resolved.append(change)
    return resolved


def ensure_display_name_import(content: str) -> str:
    if DISPLAY_NAME_IMPORT in content:
        return content
    junit_import = re.search(r"^import org\.junit\.jupiter\.api\.(\w+);", content, re.MULTILINE)
    if junit_import:
        insert_at = junit_import.end()
        return content[:insert_at] + "\n" + DISPLAY_NAME_IMPORT + content[insert_at:]
    package_match = re.search(r"^package .+;\n", content, re.MULTILINE)
    if package_match:
        insert_at = package_match.end()
        return content[:insert_at] + "\n" + DISPLAY_NAME_IMPORT + "\n" + content[insert_at:]
    return DISPLAY_NAME_IMPORT + "\n" + content


def apply_changes(content: str, method_changes: list[tuple[re.Match[str], MethodChange]]) -> str:
    if not method_changes:
        return content

    resolved = resolve_collisions([c for _, c in method_changes])
    resolved_by_old = {c.old_name: c for c in resolved}

    parts: list[str] = []
    last_end = 0
    for match, change in method_changes:
        change = resolved_by_old[change.old_name]
        parts.append(content[last_end : match.start()])

        indent = change.indent
        annotations = change.annotations.rstrip("\n")
        if "@ParameterizedTest" in annotations:
            new_signature = (
                f"{indent}{annotations}\n"
                f'{indent}@DisplayName("{change.display_name}")\n'
                f"{indent}{change.visibility} {change.new_name}("
            )
        else:
            new_signature = (
                f"{indent}@Test\n"
                f'{indent}@DisplayName("{change.display_name}")\n'
                f"{indent}{change.visibility} {change.new_name}("
            )
        parts.append(new_signature)
        last_end = match.end()

    parts.append(content[last_end:])
    result = "".join(parts)
    return ensure_display_name_import(result)


def process_file(path: Path, dry_run: bool = False) -> tuple[int, list[str]]:
    content = path.read_text(encoding="utf-8")
    method_changes = parse_methods(content)
    if not method_changes:
        return 0, []

    collisions: list[str] = []
    names = [c.new_name for _, c in method_changes]
    old_to_new = {c.old_name: new_method_name(c.old_name) for _, c in method_changes}
    for old, new in old_to_new.items():
        if list(names).count(new) > 1:
            collisions.append(f"{path.name}: {old} -> {new} (collision)")

    if dry_run:
        for _, change in method_changes:
            print(f"  {change.old_name} -> {change.new_name}")
            print(f'    @DisplayName("{change.display_name}")')
        return len(method_changes), collisions

    new_content = apply_changes(content, method_changes)
    path.write_text(new_content, encoding="utf-8")
    return len(method_changes), collisions


def main() -> int:
    dry_run = "--dry-run" in sys.argv
    files = find_test_files()
    total = 0
    all_collisions: list[str] = []
    changed_files = 0

    print(f"Scanning {len(files)} test files...")
    for path in files:
        count, collisions = process_file(path, dry_run=dry_run)
        if count:
            rel = path.relative_to(ROOT)
            print(f"{rel}: {count} method(s)")
            changed_files += 1
            total += count
            all_collisions.extend(collisions)

    print(f"\nTotal: {total} methods in {changed_files} files")
    if all_collisions:
        print("\nCollisions detected (auto-resolved with suffix):")
        for c in all_collisions:
            print(f"  {c}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
