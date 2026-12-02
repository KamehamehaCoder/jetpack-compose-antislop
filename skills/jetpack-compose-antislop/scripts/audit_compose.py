#!/usr/bin/env python3
"""
jetpack-compose-antislop static auditor
Scans Kotlin/Compose files for AI UI slop, emojis in UI strings, bottom sheet
nested-scroll flicker risks, deprecated M2/icon imports, and motion/color leaks.
Zero external dependencies (Python 3.8+).
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from bisect import bisect_right
from pathlib import Path

KOTLIN_TOKEN_RE = re.compile(
    r'(?P<block>/\*)|(?P<comment>//[^\n]*)|(?P<string>"""[\s\S]*?(?:"""|\Z)|"(?:\\[^\n]|[^"\\\n])*")'
    r"|(?P<char>'(?:\\[^\n]|[^'\\\n])')"
)
BLOCK_DELIMITER_RE = re.compile(r"/\*|\*/")
EMOJI_RE = re.compile(
    "["
    "\U0001F300-\U0001F5FF"  # symbols & pictographs
    "\U0001F600-\U0001F64F"  # emoticons
    "\U0001F680-\U0001F6FF"  # transport & map
    "\U0001F700-\U0001F77F"
    "\U0001F900-\U0001F9FF"  # supplemental symbols
    "\U0001FA70-\U0001FAFF"  # extended-A
    "\u2600-\u26FF"          # misc symbols
    "\u2700-\u27BF"          # dingbats
    "]+"
)

LINE_RULES = [
    (
        "M2_IMPORT",
        "ERROR",
        re.compile(r"^\s*import\s+androidx\.compose\.material\.(?!icons\.)"),
        "Deprecated Material 2 import. Migrate exclusively to androidx.compose.material3.*",
    ),
    (
        "DEPRECATED_MATERIAL_ICONS",
        "WARN",
        re.compile(r"^\s*import\s+androidx\.compose\.material\.icons\."),
        "Deprecated Material Icons artifact import. Prefer managed Material Symbols VectorDrawables (AppIcons).",
    ),
    (
        "DEPRECATED_SPLIT_BUTTON",
        "ERROR",
        re.compile(r"\bSplitButtonLayout\b"),
        "SplitButtonLayout is deprecated in material3 1.5.0. Use SplitButton.",
    ),
    (
        "RENAMED_TONAL_TOGGLE",
        "ERROR",
        re.compile(r"\bTonalToggleButton\b"),
        "TonalToggleButton was renamed to FilledTonalToggleButton in material3 1.5.0.",
    ),
    (
        "DEPRECATED_MODAL_SHEET_STATE", "WARN", re.compile(r"\brememberModalBottomSheetState\b"),
        "Use rememberBottomSheetState() and choose the enabled SheetValues explicitly.",
    ),
    (
        "DEPRECATED_CENTER_TOPBAR_COLORS", "WARN", re.compile(r"\bcenterAlignedTopAppBarColors\b"),
        "Use TopAppBarDefaults.topAppBarColors().",
    ),
    (
        "LEGACY_LIFECYCLE_OWNER", "ERROR", re.compile(r"^\s*import\s+androidx\.compose\.ui\.platform\.LocalLifecycleOwner\b"),
        "Import androidx.lifecycle.compose.LocalLifecycleOwner instead.",
    ),
    (
        "LEGACY_SCREEN_METRICS", "WARN", re.compile(r"\bLocalConfiguration\s*\.\s*current\s*\.\s*screen(?:Width|Height)Dp\b"),
        "Use LocalWindowInfo.current.containerSize for window-aware sizing.",
    ),
    (
        "HARDCODED_TWEEN",
        "WARN",
        re.compile(r"\btween\s*\("),
        "Hardcoded tween() found. Use MaterialTheme.motionScheme spatial or effects spring specs.",
    ),
    (
        "HARDCODED_HEX_COLOR",
        "WARN",
        re.compile(r"Color\s*\(\s*0x[0-9A-Fa-f]{6,8}\s*\)"),
        "Hardcoded hex Color() in UI file. Use semantic MaterialTheme.colorScheme tokens.",
    ),
    (
        "HARDCODED_RAW_COLOR",
        "WARN",
        re.compile(r"\bColor\.(White|Black|Gray|LightGray|DarkGray|Red|Blue|Green)\b"),
        "Raw Color constant detected. Use semantic MaterialTheme.colorScheme roles for Light/Dark & Dynamic Color safety.",
    ),
    (
        "LEGACY_MATERIAL_THEME",
        "INFO",
        re.compile(r"\bMaterialTheme\s*\("),
        "Plain MaterialTheme() detected. Upgrade root theme to MaterialExpressiveTheme() with MotionScheme.",
    ),
    (
        "UNKEYED_LAZY_ITEMS",
        "WARN",
        re.compile(r"\bitems\s*\(\s*[a-zA-Z0-9_.]+\s*\)\s*\{"),
        "Lazy items() without a stable key. Add key = { it.id } and contentType.",
    ),
    (
        "COLLECT_WITHOUT_LIFECYCLE",
        "WARN",
        re.compile(r"\.collectAsState\s*\("),
        "collectAsState() is not lifecycle-aware on Android. Use collectAsStateWithLifecycle().",
    ),
]

COLOR_EXEMPT_FILES = {"Color.kt", "Theme.kt", "Type.kt", "Shape.kt", "Palette.kt"}
COLOR_RULES = {"HARDCODED_HEX_COLOR", "HARDCODED_RAW_COLOR"}
IGNORED_DIRS = {"build", ".gradle", ".git", ".idea"}
DATA_IMPORT_RE = re.compile(r"^\s*import\s+(?:androidx\.room\.|retrofit2\.|okhttp3\.|android\.content\.SharedPreferences\b)")
COMPOSABLE_RE = re.compile(r"@(?:androidx\.compose\.runtime\.)?Composable\b")
SCREEN_FUNCTION_RE = re.compile(r"\bfun\s+(?:\w+\.)*\w*Screen\s*\(")
SCREEN_BODY_RE = re.compile(r"\s*(?::\s*(?:kotlin\.)?Unit\s*)?(?P<start>\{|=\s*)")
VIEWMODEL_FACTORY_RE = re.compile(r"\b(?:hiltViewModel|koinViewModel|viewModel)\s*(?:<[^<>{}()]+>\s*)?\(")
SHEET_RE = re.compile(r"\bModalBottomSheet\s*\(")
ZERO_INSETS_RE = re.compile(r"\s*contentWindowInsets\s*=\s*\{\s*WindowInsets\s*\(\s*0(?:\.dp)?\s*\)")
SHEET_CONTENT_RE = re.compile(r"\s*content\s*=")
VERTICAL_SCROLL_RE = re.compile(
    r"\.\s*verticalScroll\s*\(|\b(?:LazyColumn|LazyVerticalGrid|LazyVerticalStaggeredGrid|VerticalPager)\s*[({]"
)
NESTED_SCROLL_RE = re.compile(r"\.\s*nestedScroll\s*\(")
BRACE_RE = re.compile(r"[{}]")
TRAILING_LAMBDA_RE = re.compile(r"\s*\{")
EXPRESSION_DELIMITER_RE = re.compile(r"[()\[\]{};\n]")
TEXT_CONTAINER_RE = re.compile(r"\b(?:Row|Button|FilledTonalButton|OutlinedButton|TextButton|ListItem)\s*\(")
MODIFIER_ARGUMENT_RE = re.compile(r"\s*modifier\s*=")
FIXED_HEIGHT_RE = re.compile(r"\.\s*height\s*\(")
MATERIAL_SHAPE_RE = re.compile(r"\bMaterialShapes\s*\.\s*\w+")
ARGUMENT_DELIMITER_RE = re.compile(r"[()\[\]{},]")
IGNORE_RE = re.compile(r"//\s*antislop-ignore\s*:\s*([A-Z][A-Z_0-9]*)\s+--\s+(\S.*)")
RULE_IDS = {rule for rule, _, _, _ in LINE_RULES} | {
    "UI_EMOJI_BANNED", "DATA_LAYER_IN_UI", "VIEWMODEL_IN_STATELESS_SCREEN",
    "UNPROTECTED_BOTTOM_SHEET", "FIXED_TEXT_CONTAINER_HEIGHT", "ABSTRACT_SHAPE_OVERUSE",
    "MATERIAL3_VERSION_MISMATCH",
}
MATERIAL3_15_RULES = {
    "DEPRECATED_SPLIT_BUTTON", "RENAMED_TONAL_TOGGLE", "DEPRECATED_MODAL_SHEET_STATE",
    "LEGACY_MATERIAL_THEME",
}
UNSUPPORTED_SHEET_STATE_RE = re.compile(r"\brememberBottomSheetState\s*\(")


def _block_end(source: str, start: int) -> int:
    depth = 1
    for token in BLOCK_DELIMITER_RE.finditer(source, start):
        depth += 1 if token.group() == "/*" else -1
        if depth == 0:
            return token.end()
    return len(source)


def _tokenize(source: str) -> tuple[str, list[tuple[int, str]], list[tuple[int, str]]]:
    """Replace non-code with spaces while preserving line and character offsets."""
    parts = []
    strings = []
    comments = []
    cursor = 0
    while match := KOTLIN_TOKEN_RE.search(source, cursor):
        parts.append(source[cursor:match.start()])
        end = _block_end(source, match.end()) if match.lastgroup == "block" else match.end()
        if match.lastgroup == "string":
            strings.append((match.start(), match.group()))
        elif match.lastgroup == "comment":
            comments.append((match.start(), match.group()))
        parts.append(re.sub(r"[^\n]", " ", source[match.start():end]))
        cursor = end
    parts.append(source[cursor:])
    return "".join(parts), strings, comments


def _arguments(code: str, start: int):
    """Yield offsets and text for arguments in a Kotlin call."""
    depth = 0
    argument_start = start
    for delimiter in ARGUMENT_DELIMITER_RE.finditer(code, start):
        symbol = delimiter.group()
        index = delimiter.start()
        if depth == 0 and symbol in {",", ")"}:
            yield argument_start, code[argument_start:index]
            if symbol == ")":
                return
            argument_start = index + 1
        elif symbol in "([{":
            depth += 1
        elif symbol in ")]}":
            depth -= 1


def _closing_brace(code: str, start: int) -> int:
    depth = 1
    for brace in BRACE_RE.finditer(code, start):
        depth += 1 if brace.group() == "{" else -1
        if depth == 0:
            return brace.start()
    return len(code)


def _expression_end(code: str, start: int) -> int:
    depth = 0
    for delimiter in EXPRESSION_DELIMITER_RE.finditer(code, start):
        symbol = delimiter.group()
        if depth == 0 and symbol in ")]};\n":
            return delimiter.start()
        if symbol in "([{":
            depth += 1
        elif symbol in ")]}":
            depth -= 1
    return len(code)


def scan_file(file_path: Path, material3: tuple[int, int, int] = (1, 5, 0)) -> list[dict]:
    try:
        source = file_path.read_text(encoding="utf-8", errors="replace")
    except OSError:
        return []

    findings = []
    code, strings, comments = _tokenize(source)
    newline_offsets = [match.start() for match in re.finditer("\n", source)]
    design_system = "designsystem" in file_path.parts
    exempt_colors = file_path.name in COLOR_EXEMPT_FILES or (
        design_system and file_path.name.endswith(("Color.kt", "Theme.kt", "Type.kt", "Shape.kt", "Palette.kt"))
    )
    composable_file = bool(COMPOSABLE_RE.search(code))

    def line_at(offset: int) -> int:
        return bisect_right(newline_offsets, offset) + 1

    def report(line: int, rule: str, severity: str, message: str) -> None:
        findings.append(dict(file=str(file_path), line=line, rule=rule, severity=severity, message=message))

    suppressions = {}
    for offset, comment in comments:
        if not re.match(r"//\s*antislop-ignore\b", comment):
            continue
        number = line_at(offset)
        directive = IGNORE_RE.fullmatch(comment)
        if directive is None or directive[1] not in RULE_IDS:
            report(number, "INVALID_IGNORE", "ERROR", "Use // antislop-ignore: RULE_ID -- reason with a known rule.")
            continue
        line_start = newline_offsets[number - 2] + 1 if number > 1 else 0
        target = number + int(not source[line_start:offset].strip())
        key = (target, directive[1])
        if key in suppressions:
            report(number, "INVALID_IGNORE", "ERROR", "This rule is already suppressed on the targeted line.")
            continue
        suppressions[key] = number

    emoji_lines = set()
    for start, literal in strings:
        emoji_lines.update(line_at(start + match.start()) for match in EMOJI_RE.finditer(literal))
    for line in sorted(emoji_lines):
        report(line, "UI_EMOJI_BANNED", "ERROR", "Use a Material Symbols icon in place of Unicode emoji.")

    for number, line in enumerate(code.splitlines(), start=1):
        if material3 < (1, 5, 0) and UNSUPPORTED_SHEET_STATE_RE.search(line):
            report(number, "MATERIAL3_VERSION_MISMATCH", "ERROR",
                   "rememberBottomSheetState requires Material 3 1.5. Use the baseline sheet wrapper.")
        for rule_id, severity, pattern, message in LINE_RULES:
            if material3 < (1, 5, 0) and rule_id in MATERIAL3_15_RULES:
                continue
            if not (exempt_colors and rule_id in COLOR_RULES) and pattern.search(line):
                report(number, rule_id, severity, message)
        if composable_file and DATA_IMPORT_RE.search(line):
            report(number, "DATA_LAYER_IN_UI", "ERROR", "Pass UI state into composables and access data in the data layer.")

    if composable_file:
        lookup_lines = set()
        for screen in SCREEN_FUNCTION_RE.finditer(code):
            parameters = list(_arguments(code, screen.end()))
            if not parameters:
                continue
            last_start, last_parameter = parameters[-1]
            close = last_start + len(last_parameter)
            if code[close:close + 1] != ")":
                continue
            body = SCREEN_BODY_RE.match(code, close + 1)
            end = close
            if body:
                end_body = _closing_brace if body["start"] == "{" else _expression_end
                end = end_body(code, body.end())
            lookup_lines.update(
                line_at(match.start()) for match in VIEWMODEL_FACTORY_RE.finditer(code, screen.end(), end)
            )
        for line in sorted(lookup_lines):
            report(line, "VIEWMODEL_IN_STATELESS_SCREEN", "WARN",
                   "For a stateless screen, obtain the ViewModel in the route and pass state and callbacks in.")

    for sheet in SHEET_RE.finditer(code):
        arguments = list(_arguments(code, sheet.end()))
        if not arguments:
            continue
        last_start, last_argument = arguments[-1]
        close = last_start + len(last_argument)
        if code[close:close + 1] != ")":
            continue
        content = next((arg for _, arg in arguments if SHEET_CONTENT_RE.match(arg)), None)
        if content is None:
            opening = TRAILING_LAMBDA_RE.match(code, close + 1)
            content = code[opening.end():_closing_brace(code, opening.end())] if opening else ""
        if not VERTICAL_SCROLL_RE.search(content):
            continue
        has_zero_insets = any(ZERO_INSETS_RE.match(arg) for _, arg in arguments)
        if not (has_zero_insets and NESTED_SCROLL_RE.search(content)):
            report(line_at(sheet.start()), "UNPROTECTED_BOTTOM_SHEET", "WARN",
                   "Review inset ownership and nested scrolling in this sheet. "
                   "The design kit includes a sheet wrapper for this.")

    for container in TEXT_CONTAINER_RE.finditer(code):
        for start, argument in _arguments(code, container.end()):
            height = FIXED_HEIGHT_RE.search(argument) if MODIFIER_ARGUMENT_RE.match(argument) else None
            if height:
                report(line_at(start + height.start()), "FIXED_TEXT_CONTAINER_HEIGHT", "WARN",
                       "Use heightIn(min = ...) so the control can grow with large text.")

    shape_uses = list(MATERIAL_SHAPE_RE.finditer(code))
    shape_registry = design_system and file_path.name.endswith(("Shapes.kt", "ExpressiveHero.kt"))
    if len(shape_uses) > 2 and not shape_registry:
        report(line_at(shape_uses[2].start()), "ABSTRACT_SHAPE_OVERUSE", "WARN",
               "Reserve expressive shapes for a focal element and an optional functional control.")

    visible = []
    used = set()
    for item in findings:
        key = (item["line"], item["rule"])
        if key in suppressions:
            used.add(key)
        else:
            visible.append(item)
    for key in suppressions.keys() - used:
        visible.append(dict(file=str(file_path), line=suppressions[key], rule="UNUSED_IGNORE",
                            severity="WARN", message=f"No {key[1]} finding on the targeted line."))
    return sorted(visible, key=lambda item: (item["line"], item["rule"]))


def _material3_version(value: str) -> tuple[int, int, int]:
    match = re.fullmatch(r"(\d+)\.(\d+)\.(\d+)", value)
    if match is None:
        raise argparse.ArgumentTypeError("expected a stable Material 3 version such as 1.4.0")
    return tuple(int(part) for part in match.groups())


def _annotation_escape(value: str, property_value: bool = False) -> str:
    value = value.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
    return value.replace(",", "%2C").replace(":", "%3A") if property_value else value


def _print_annotations(findings: list[dict]) -> None:
    workspace = Path(os.environ.get("GITHUB_WORKSPACE") or Path.cwd()).resolve()
    levels = {"ERROR": "error", "WARN": "warning", "INFO": "notice"}
    for item in findings:
        path = Path(item["file"]).resolve()
        try:
            path = path.relative_to(workspace)
        except ValueError:
            pass
        file_name = _annotation_escape(path.as_posix(), property_value=True)
        message = _annotation_escape(item["message"])
        print(f"::{levels[item['severity']]} file={file_name},line={item['line']},title={item['rule']}::{message}")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Audit Kotlin sources for Compose UI issues.")
    parser.add_argument("source", nargs="?", default=Path("."), type=Path, help="Kotlin file or directory")
    formats = parser.add_mutually_exclusive_group()
    formats.add_argument("--format", dest="output_format", choices=("text", "json", "github"), default="text")
    formats.add_argument("--json", dest="output_format", action="store_const", const="json",
                         help="Emit a JSON summary and findings")
    parser.add_argument("--material3", type=_material3_version, default=(1, 5, 0), metavar="VERSION",
                        help="Audit for a stable Material 3 version (default: 1.5.0)")
    parser.add_argument("--fail-on-warning", action="store_true", help="Return status 1 for warnings as well as errors")
    args = parser.parse_args(argv)
    target = args.source
    if not target.exists():
        print(f"Error: path '{target}' does not exist.", file=sys.stderr)
        return 2
    if target.is_file() and target.suffix != ".kt":
        print(f"Error: expected a Kotlin (.kt) file or directory, got '{target}'.", file=sys.stderr)
        return 2

    kt_files = [target] if target.is_file() else sorted(target.rglob("*.kt"))
    findings = [finding for path in kt_files if IGNORED_DIRS.isdisjoint(path.parts)
                for finding in scan_file(path, args.material3)]
    counts = {"ERROR": 0, "WARN": 0, "INFO": 0}
    for item in findings:
        counts[item["severity"]] += 1

    if args.output_format == "json":
        print(json.dumps(dict(summary=counts, findings=findings), indent=2))
    elif args.output_format == "github":
        _print_annotations(findings)
        print(f"Compose audit: {counts['ERROR']} error(s), {counts['WARN']} warning(s), {counts['INFO']} info.")
    elif findings:
        for item in findings:
            print(f"[{item['severity']}] {item['file']}:{item['line']} ({item['rule']}) -> {item['message']}")
        print(f"\nSummary: {counts['ERROR']} error(s), {counts['WARN']} warning(s), {counts['INFO']} info.")
    else:
        print("jetpack-compose-antislop audit: CLEAN (0 issues found).")
    return int(counts["ERROR"] > 0 or (args.fail_on_warning and counts["WARN"] > 0))


if __name__ == "__main__":
    raise SystemExit(main())
