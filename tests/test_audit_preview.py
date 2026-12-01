import json
from pathlib import Path
import subprocess
import sys
import unittest
from unittest.mock import patch


ROOT = Path(__file__).resolve().parents[1]
AUDITOR_SCRIPTS = ROOT / "skills/jetpack-compose-antislop/scripts"


class AuditPreviewTest(unittest.TestCase):
    def test_browser_examples_and_engine_match_the_repository(self):
        result = subprocess.run(
            [sys.executable, "scripts/build_audit_preview.py", "--check"],
            cwd=ROOT,
            capture_output=True,
            text=True,
        )
        self.assertEqual(result.returncode, 0, result.stderr or result.stdout)

    def test_browser_adapter_returns_the_same_report_as_the_cli(self):
        preview = json.loads((ROOT / "docs/audit-preview.json").read_text(encoding="utf-8"))
        with patch.object(sys, "path", [str(AUDITOR_SCRIPTS), *sys.path]):
            from scripts.audit_preview_adapter import audit_source

        for example in preview["examples"].values():
            for version, expected in example["reports"].items():
                with self.subTest(path=example["path"], version=version):
                    actual = audit_source(example["source"], example["path"], version)
                    self.assertEqual(json.loads(actual), expected)
