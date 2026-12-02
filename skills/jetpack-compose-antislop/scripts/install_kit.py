#!/usr/bin/env python3
"""Install the Compose design kit into an existing Android source set."""

import argparse
from pathlib import Path
import re
import sys


ASSETS = Path(__file__).resolve().parent.parent / "assets"
HARD_KEYWORDS = frozenset(
    "as break class continue do else false for fun if in interface is null object package "
    "return super this throw true try typealias typeof val var when while".split()
)
PACKAGE_REFERENCE = re.compile(r"^(\s*(?:package|import)[ \t]+)core\.designsystem\b", re.MULTILINE)


def kotlin_package(value):
    for part in value.split("."):
        if (
            not re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", part)
            or part in HARD_KEYWORDS
            or not part.strip("_")
        ):
            raise argparse.ArgumentTypeError("expected a plain Kotlin package, such as com.example.app.designsystem")
    return value


def material3_version(value):
    match = re.fullmatch(r"1\.(\d+)(?:\.\d+)?", value)
    if not match or int(match[1]) < 4:
        raise argparse.ArgumentTypeError("expected a stable Material 3 1.4 or newer 1.x version")
    return int(match[1])


def rewrite_package(source, package):
    return PACKAGE_REFERENCE.sub(lambda match: match[1] + package, source)


def install_plan(destination, package, material3_minor, pattern):
    if pattern and material3_minor == 4:
        raise ValueError("The library-filters pattern requires the Material 3 Expressive kit (1.5 or newer).")
    directory_name = "designsystem-m3-14" if material3_minor == 4 else "designsystem"
    assets = sorted((ASSETS / directory_name).glob("*.kt"))
    if not assets:
        raise ValueError(f"No Kotlin sources found in {ASSETS / directory_name}. Keep the scripts and assets together.")
    if pattern:
        assets.append(ASSETS / "patterns/LibraryFiltersPattern.kt")

    root = destination.resolve()
    if root.exists() and not root.is_dir():
        raise ValueError(f"Destination is not a source directory: {root}")
    directory = root.joinpath(*package.split("."))
    if root not in directory.resolve().parents:
        raise ValueError(f"The Kotlin package resolves outside the destination: {directory}")
    plan = []
    conflicts = []
    for asset in assets:
        target = directory / asset.name
        content = rewrite_package(asset.read_text(encoding="utf-8"), package)
        if target.is_symlink() or (target.exists() and not target.is_file()):
            conflicts.append(target)
        elif target.exists():
            if target.read_bytes().replace(b"\r\n", b"\n") == content.encode("utf-8"):
                plan.append((target, content, False))
            else:
                conflicts.append(target)
        else:
            plan.append((target, content, True))
    if conflicts:
        raise ValueError("Existing files differ:\n" + "\n".join(f"  {path}" for path in conflicts))
    return plan


def write_plan(plan):
    created = []
    try:
        for target, content, needs_write in plan:
            if not needs_write:
                continue
            target.parent.mkdir(parents=True, exist_ok=True)
            with target.open("x", encoding="utf-8", newline="\n") as output:
                created.append(target)
                output.write(content)
    except OSError:
        for target in reversed(created):
            target.unlink(missing_ok=True)
        raise


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dest", required=True, type=Path, help="Android Kotlin source root, such as app/src/main/java")
    parser.add_argument("--package", required=True, type=kotlin_package, help="Full Kotlin package for installed files")
    parser.add_argument("--material3", required=True, type=material3_version, metavar="VERSION",
                        help="Resolved Material 3 version, such as 1.4.0 or 1.5.0")
    parser.add_argument("--with-pattern", choices=("library-filters",), help="Include an Expressive pattern")
    parser.add_argument("--dry-run", action="store_true", help="Show the plan without writing files")
    args = parser.parse_args(argv)

    try:
        plan = install_plan(args.dest, args.package, args.material3, args.with_pattern)
        if not args.dry_run:
            write_plan(plan)
    except (OSError, ValueError) as error:
        print(f"Installation stopped: {error}", file=sys.stderr)
        return 1

    for path, _, needs_write in plan:
        action = ("Would write" if args.dry_run else "Wrote") if needs_write else "Unchanged"
        print(f"{action}: {path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
