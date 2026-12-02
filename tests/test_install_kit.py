from pathlib import Path
import subprocess
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch


ROOT = Path(__file__).resolve().parents[1]
SCRIPT = ROOT / "skills/jetpack-compose-antislop/scripts/install_kit.py"

with patch.object(sys, "path", [str(SCRIPT.parent), *sys.path]):
    from install_kit import rewrite_package, write_plan


class KitInstallerTest(unittest.TestCase):
    def setUp(self):
        workspace = TemporaryDirectory()
        self.addCleanup(workspace.cleanup)
        self.source = Path(workspace.name) / "app/src/main/java"
        self.package = "com.example.sample.designsystem"
        self.destination = self.source.joinpath(*self.package.split("."))

    def install(self, version, *options, package=None):
        return subprocess.run(
            [sys.executable, str(SCRIPT), "--dest", str(self.source),
             "--package", package or self.package, "--material3", version, *options],
            capture_output=True,
            text=True,
        )

    def test_dry_run_lists_the_optional_pattern_without_creating_files(self):
        result = self.install("1.5.0", "--with-pattern", "library-filters", "--dry-run")
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stdout.count("Would write:"), 10)
        self.assertIn("LibraryFiltersPattern.kt", result.stdout)
        self.assertFalse(self.source.exists())

    def test_expressive_install_rewrites_packages_and_can_be_repeated(self):
        first = self.install("1.5", "--with-pattern", "library-filters")
        self.assertEqual(first.returncode, 0, first.stderr)
        installed = sorted(self.destination.glob("*.kt"))
        self.assertEqual(len(installed), 10)
        for file in installed:
            self.assertTrue(file.read_text(encoding="utf-8").startswith(f"package {self.package}\n"))
        repeated = self.install("1.5", "--with-pattern", "library-filters")
        self.assertEqual(repeated.returncode, 0, repeated.stderr)
        self.assertEqual(repeated.stdout.count("Unchanged:"), 10)

    def test_baseline_uses_only_compatible_files(self):
        result = self.install("1.4.2")
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(
            {path.name for path in self.destination.iterdir()},
            {"AppBaselineTheme.kt", "AppBaselineBottomSheet.kt"},
        )

    def test_invalid_options_leave_the_source_root_untouched(self):
        for result in (
            self.install("1.4", "--with-pattern", "library-filters"),
            self.install("1.3.2"),
            self.install("1.5.0", package="com.example.class"),
        ):
            self.assertNotEqual(result.returncode, 0, result.stdout)
        self.assertFalse(self.source.exists())

    def test_conflict_prevents_writing_the_other_files(self):
        self.destination.mkdir(parents=True)
        edited = self.destination / "AppTypographyPresets.kt"
        edited.write_text("package com.example.sample.designsystem\n\nclass MyStyle\n", encoding="utf-8")
        for options in ((), ("--dry-run",)):
            result = self.install("1.5.0", *options)
            self.assertNotEqual(result.returncode, 0, result.stdout)
            self.assertIn("AppTypographyPresets.kt", result.stderr)
        self.assertEqual(list(self.destination.iterdir()), [edited])
        self.assertIn("class MyStyle", edited.read_text(encoding="utf-8"))

    def test_package_rewriting_preserves_other_imports_and_comments(self):
        original = (
            "package core.designsystem\n"
            "import core.designsystem.AppPalettePreset as Preset\n"
            "import core.designsystemother.AppSpacing\n"
            "// import core.designsystem.AppSpacing\n"
        )
        expected = (
            f"package {self.package}\n"
            f"import {self.package}.AppPalettePreset as Preset\n"
            "import core.designsystemother.AppSpacing\n"
            "// import core.designsystem.AppSpacing\n"
        )
        self.assertEqual(rewrite_package(original, self.package), expected)

    def test_write_failure_rolls_back_files_created_during_installation(self):
        first = self.source / "First.kt"
        second = self.source / "Second.kt"
        self.source.mkdir(parents=True)
        second.write_text("existing", encoding="utf-8")
        with self.assertRaises(FileExistsError):
            write_plan([(first, "created", True), (second, "new", True)])
        self.assertFalse(first.exists())
        self.assertEqual(second.read_text(encoding="utf-8"), "existing")
