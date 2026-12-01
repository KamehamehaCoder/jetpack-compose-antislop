"""Generate the browser auditor's source, examples, and setup commands."""

import argparse
import json
from pathlib import Path, PureWindowsPath
import re
import subprocess
import sys


ROOT = Path(__file__).resolve().parents[1]
AUDITOR = ROOT / "skills/jetpack-compose-antislop/scripts/audit_compose.py"
OUTPUT = ROOT / "docs/audit-preview.json"
VERSIONS = ("1.5.0", "1.4.0")


def documented_block(readme, section, language):
    _, marker, remainder = readme.partition(section + "\n")
    if not marker:
        raise ValueError(f"Missing section {section}")
    match = re.search(r"```" + language + r"\n(.+?)\n```", remainder, re.DOTALL)
    heading = r"(?m)^#{1,%d} " % len(section.split()[0])
    if not match or re.search(heading, remainder[:match.start()]):
        raise ValueError(f"Missing {language} block in {section}")
    return match.group(1)


def build_payload():
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    examples = {}
    for fixture in sorted((ROOT / "examples/audit").glob("*.kt")):
        relative = fixture.relative_to(ROOT).as_posix()
        reports = {}
        for version in VERSIONS:
            result = subprocess.run(
                [sys.executable, str(AUDITOR), relative, "--json", "--material3", version],
                cwd=ROOT,
                check=False,
                capture_output=True,
                text=True,
                encoding="utf-8",
            )
            if result.returncode not in (0, 1):
                raise RuntimeError(result.stderr or f"Audit failed for {relative}")
            report = json.loads(result.stdout)
            for finding in report["findings"]:
                finding["file"] = PureWindowsPath(finding["file"]).as_posix()
            reports[version] = report
        examples[fixture.stem.lower()] = {
            "path": relative,
            "source": fixture.read_text(encoding="utf-8"),
            "reports": reports,
        }
    return {
        "examples": examples,
        "install": documented_block(readme, "## Quick start", "sh"),
        "workflow": documented_block(readme, "### Add it to a GitHub Actions workflow", "yaml"),
        "auditor": AUDITOR.read_text(encoding="utf-8"),
        "adapter": (ROOT / "scripts/audit_preview_adapter.py").read_text(encoding="utf-8"),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Fail if the committed browser data is stale.")
    args = parser.parse_args()
    generated = json.dumps(build_payload(), indent=2) + "\n"
    if args.check:
        if not OUTPUT.is_file() or OUTPUT.read_text(encoding="utf-8") != generated:
            parser.exit(1, "Audit preview data is stale. Run python scripts/build_audit_preview.py.\n")
    else:
        with OUTPUT.open("w", encoding="utf-8", newline="\n") as output:
            output.write(generated)


if __name__ == "__main__":
    main()
