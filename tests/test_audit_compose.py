import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
SKILL = ROOT / "skills" / "jetpack-compose-antislop"
AUDITOR = SKILL / "scripts" / "audit_compose.py"
STARTERS = SKILL / "assets" / "designsystem"


class ComposeAuditTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.root = Path(directory.name)

    def fixture(self, name, source):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(source, encoding="utf-8")
        return path

    def audit(self, path, *args):
        result = subprocess.run(
            [sys.executable, str(AUDITOR), str(path), "--json", *args],
            cwd=self.root,
            capture_output=True,
            text=True,
            check=False,
        )
        return result.returncode, json.loads(result.stdout)

    def findings(self, name, source):
        _, payload = self.audit(self.fixture(name, source))
        return [(finding["rule"], finding["line"]) for finding in payload["findings"]]

    def test_all_nine_starters_pass_strict_audit(self):
        self.assertEqual(len(list(STARTERS.glob("*.kt"))), 9)
        code, payload = self.audit(STARTERS, "--fail-on-warning")
        self.assertEqual(code, 0)
        self.assertEqual(payload, {"summary": {"ERROR": 0, "WARN": 0, "INFO": 0}, "findings": []})

    def test_emoji_in_text_and_strings_not_comments(self):
        self.assertEqual(self.findings("Header.kt", '''// "🔥" tween(300)
/* outer /* nested */ ModalBottomSheet() "🔥" */
val reference = "https://example.org/tween(300)"
val label = """first line
🔥 on the next line"""
'''), [("UI_EMOJI_BANNED", 5)])

    def test_simple_sheet_ignores_scroll_outside_its_content(self):
        self.assertEqual(self.findings("Filter.kt", '''fun FilterSheet() {
    ModalBottomSheet(onDismissRequest = { refresh() }, dragHandle = {
        Column(Modifier.verticalScroll(scrollState)) {}
    }) {
        Text("LazyColumn() is an example")
        // Column(Modifier.verticalScroll(scrollState)) {}
        Button(onClick = { hideSheet() }) { Text("Done") }
    }
    LazyColumn { item { Text("Outside the sheet") } }
}'''), [])

    def test_scrollable_sheet_checks_its_own_insets_and_guard(self):
        source = '''fun FilterSheet() {
    val guard = object : NestedScrollConnection {}
    Column(Modifier.nestedScroll(guard)) {}
    ModalBottomSheet(onDismissRequest = {}, contentWindowInsets = { WindowInsets(0.dp) }) {
        Column(Modifier.verticalScroll(scrollState)) {}
    }
    ModalBottomSheet(
        onDismissRequest = {},
        content = { LazyVerticalGrid(columns = columns) { item { Text("Filter") } } }
    )
    ModalBottomSheet(onDismissRequest = {}, contentWindowInsets = { WindowInsets(0.dp) }) {
        Column(Modifier.nestedScroll(guard)) { LazyColumn {} }
    }
    AppModalBottomSheet(onDismissRequest = {}) { LazyColumn {} }
}'''
        path = self.fixture("Filter.kt", source)
        status, payload = self.audit(path)
        self.assertEqual(status, 0)
        self.assertEqual(self.audit(path, "--fail-on-warning")[0], 1)
        self.assertEqual([(item["rule"], item["line"], item["severity"]) for item in payload["findings"]], [
            ("UNPROTECTED_BOTTOM_SHEET", 4, "WARN"),
            ("UNPROTECTED_BOTTOM_SHEET", 7, "WARN"),
        ])

    def test_migration_rules(self):
        self.assertEqual(self.findings("Legacy.kt", '''import androidx.compose.material.Text
import androidx.compose.ui.platform.LocalLifecycleOwner
val legacySheet = rememberModalBottomSheetState()
val colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
val width = LocalConfiguration.current.screenWidthDp
SplitButtonLayout()
TonalToggleButton()
'''), [
            ("M2_IMPORT", 1), ("LEGACY_LIFECYCLE_OWNER", 2),
            ("DEPRECATED_MODAL_SHEET_STATE", 3), ("DEPRECATED_CENTER_TOPBAR_COLORS", 4),
            ("LEGACY_SCREEN_METRICS", 5), ("DEPRECATED_SPLIT_BUTTON", 6), ("RENAMED_TONAL_TOGGLE", 7),
        ])

    def test_architecture_and_lifecycle(self):
        source = '''import retrofit2.Retrofit
@Composable
fun Content(vm: LibraryViewModel) {
    val state by vm.state.collectAsState()
}'''
        self.assertEqual(self.findings("LibraryScreen.kt", source), [
            ("DATA_LAYER_IN_UI", 1), ("COLLECT_WITHOUT_LIFECYCLE", 4),
        ])
        self.assertEqual(self.findings("LibraryRoute.kt", source.replace("collectAsState()", "collectAsStateWithLifecycle()")),
                         [("DATA_LAYER_IN_UI", 1)])

    def test_viewmodel_lookups_use_screen_scope_and_handle_generics(self):
        source = '''import androidx.lifecycle.viewmodel.compose.viewModel
import dev.composeantislop.library.LibraryViewModel
@Composable
fun LibraryRoute(vm: LibraryViewModel = hiltViewModel()) {
    LibraryScreen(vm.state)
}
@Composable
fun LibraryScreen(state: LibraryUiState) {
    val display: CardViewModel = state.header
    Text(display.title)
}
@Composable
fun SearchScreen() {
    val model = viewModel<
        SearchStateHolder
    >()
}
@Composable
fun PlayerScreen(state: PlayerStateHolder = hiltViewModel()) = Text(state.title)
@Composable
fun SettingsScreen(): Unit = Render(
    koinViewModel<SettingsStateHolder>()
)
@Composable
fun SettingsRoute() = Render(viewModel<SettingsStateHolder>())
'''
        status, payload = self.audit(self.fixture("Navigation.kt", source))
        self.assertEqual(status, 0)
        self.assertEqual([(item["rule"], item["line"], item["severity"]) for item in payload["findings"]], [
            ("VIEWMODEL_IN_STATELESS_SCREEN", 14, "WARN"),
            ("VIEWMODEL_IN_STATELESS_SCREEN", 19, "WARN"),
            ("VIEWMODEL_IN_STATELESS_SCREEN", 22, "WARN"),
        ])

    def test_fixed_control_height_and_safe_spacers(self):
        result = self.findings("Settings.kt", '''Button(onClick = { Modifier.height(2.dp) },
    modifier = Modifier.height(48.dp)) { Text("Save") }
Row(modifier = Modifier.heightIn(min = 48.dp)) {
    Spacer(modifier = Modifier.height(16.dp))
}
''')
        self.assertEqual(result, [("FIXED_TEXT_CONTAINER_HEIGHT", 2)])

    def test_color_and_shape_exemptions_are_scoped(self):
        source = '''val brand = Color(0xFF9C4228)
val a = MaterialShapes.Arch
val b = MaterialShapes.Sunny
val c = MaterialShapes.Pill
'''
        self.assertEqual(self.findings("feature/AppPalette.kt", source), [
            ("HARDCODED_HEX_COLOR", 1), ("ABSTRACT_SHAPE_OVERUSE", 4),
        ])
        self.assertEqual(self.findings("designsystem/AppPalette.kt", source), [("ABSTRACT_SHAPE_OVERUSE", 4)])
        self.assertEqual(self.findings("designsystem/AppExpressiveHero.kt", source), [("HARDCODED_HEX_COLOR", 1)])

    def test_warning_exit_code_is_opt_in(self):
        path = self.fixture("Motion.kt", "val spec = tween(300)\n")
        default_code, payload = self.audit(path)
        strict_code, _ = self.audit(path, "--fail-on-warning")
        self.assertEqual(default_code, 0)
        self.assertEqual(strict_code, 1)
        self.assertEqual(payload["summary"], {"ERROR": 0, "WARN": 1, "INFO": 0})

    def test_baseline_survives_line_shifts_and_counts_duplicate_findings(self):
        line = "val motion = tween(300)\n"
        path = self.fixture("src/Motion.kt", line * 2)
        baseline = self.root / "baseline.json"
        status, payload = self.audit(self.root / "src", "--write-baseline", str(baseline), "--fail-on-warning")
        self.assertEqual((status, payload["baseline"]), (0, {"recorded": 2}))
        snapshot = baseline.read_bytes()
        entry, = json.loads(snapshot)["findings"]
        self.assertEqual((entry["file"], entry["count"]), ("src/Motion.kt", 2))
        self.assertNotIn(line.strip(), snapshot.decode())

        path.write_text("// Shift the existing findings.\n\n    " + line * 2, encoding="utf-8")
        self.audit(self.root / "src", "--write-baseline", str(baseline))
        self.assertEqual(baseline.read_bytes(), snapshot)
        status, payload = self.audit(self.root / "src", "--baseline", str(baseline), "--fail-on-warning")
        self.assertEqual((status, payload["baseline"], payload["findings"]), (0, {"matched": 2, "stale": 0}, []))

        path.write_text("\n\n" + line * 3, encoding="utf-8")
        status, payload = self.audit(self.root / "src", "--baseline", str(baseline), "--fail-on-warning")
        self.assertEqual(status, 1)
        self.assertEqual(payload["baseline"], {"matched": 2, "stale": 0})
        self.assertEqual([(item["line"], item["rule"]) for item in payload["findings"]], [(5, "HARDCODED_TWEEN")])
        self.assertNotIn("fingerprint", payload["findings"][0])
        self.assertEqual(self.audit(self.root / "src", "--baseline", str(baseline))[0], 0)

    def test_baseline_reports_a_renamed_file_and_stale_entries(self):
        path = self.fixture("src/Legacy.kt", "import androidx.compose.material.Text\n")
        baseline = self.root / "baseline.json"
        self.assertEqual(self.audit(path.parent, "--write-baseline", str(baseline))[0], 0)
        path = path.rename(path.with_name("Renamed.kt"))
        status, payload = self.audit(path.parent, "--baseline", str(baseline))
        self.assertEqual((status, payload["baseline"]), (1, {"matched": 0, "stale": 1}))
        self.assertEqual(Path(payload["findings"][0]["file"]).name, "Renamed.kt")
        path.write_text("import androidx.compose.material3.Text\n", encoding="utf-8")
        status, payload = self.audit(path.parent, "--baseline", str(baseline), "--fail-on-warning")
        self.assertEqual((status, payload["baseline"], payload["findings"]), (0, {"matched": 0, "stale": 1}, []))

    def test_baseline_reports_invalid_and_unused_ignore_directives(self):
        path = self.fixture("src/Legacy.kt", "val duration = tween(300)\n")
        baseline = self.root / "baseline.json"
        self.audit(path.parent, "--write-baseline", str(baseline))
        recorded = baseline.read_bytes()
        self.fixture("src/Other.kt", '''// antislop-ignore: M2_IMPORT -- This directive is no longer needed.
val title = "Library"
// antislop-ignore: WRONG_RULE -- Fix the typo.
val count = 1
''')
        status, payload = self.audit(path.parent, "--write-baseline", str(baseline))
        self.assertEqual(status, 1)
        self.assertEqual(baseline.read_bytes(), recorded)
        self.assertEqual({entry["rule"] for entry in payload["findings"]}, {"INVALID_IGNORE", "UNUSED_IGNORE"})
        self.assertEqual(self.audit(path.parent, "--baseline", str(baseline))[1], {
            **payload, "baseline": {"matched": 1, "stale": 0},
        })

    def test_baseline_config_errors_fail_closed(self):
        path = self.fixture("src/Legacy.kt", "import androidx.compose.material.Text\n")
        baseline = self.root / "baseline.json"
        command = [sys.executable, str(AUDITOR), "src", "--baseline", str(baseline)]

        def assert_invalid(command, message):
            result = subprocess.run(command, cwd=self.root, capture_output=True, text=True)
            self.assertEqual(result.returncode, 2, result.stdout)
            self.assertIn(message, result.stderr)

        assert_invalid(command, "baseline")
        baseline.write_text('{"schema": 99}', encoding="utf-8")
        assert_invalid(command, "unsupported baseline schema")
        assert_invalid([*command[:3], "--write-baseline", str(baseline)], "unsupported baseline schema")
        self.assertEqual(baseline.read_text(encoding="utf-8"), '{"schema": 99}')
        baseline.unlink()
        self.audit(path.parent, "--write-baseline", str(baseline))
        assert_invalid([*command, "--material3", "1.4.0"], "baseline material3")
        assert_invalid([*command[:2], str(path), *command[3:]], "baseline source")
        assert_invalid([*command[:3], "--write-baseline", str(path)], "requires a .json output path")
        self.assertEqual(path.read_text(encoding="utf-8"), "import androidx.compose.material.Text\n")

    def test_directory_excludes_build_output(self):
        self.fixture("build/Generated.kt", "val icon = \"🔥\"\n")
        self.fixture("src/Settings.kt", "val motion = tween(300)\n")
        code, payload = self.audit(self.root)
        self.assertEqual(code, 0)
        self.assertEqual([finding["rule"] for finding in payload["findings"]], ["HARDCODED_TWEEN"])

    def test_real_demo_has_an_error_then_passes(self):
        before, payload = self.audit(ROOT / "examples" / "audit" / "Before.kt")
        after, _ = self.audit(ROOT / "examples" / "audit" / "After.kt", "--fail-on-warning")
        self.assertEqual(before, 1)
        self.assertEqual(after, 0)
        self.assertEqual(payload["summary"], {"ERROR": 1, "WARN": 2, "INFO": 0})
        self.assertEqual({finding["rule"] for finding in payload["findings"]}, {
            "M2_IMPORT", "FIXED_TEXT_CONTAINER_HEIGHT", "UNPROTECTED_BOTTOM_SHEET",
        })

    def test_ignores_apply_only_to_one_rule_and_one_line(self):
        source = '''// antislop-ignore: HARDCODED_TWEEN -- Synchronize with the platform animation.
val motion = tween(300); val color = Color.Red
val other = tween(500)
val playback = tween(100) // antislop-ignore: HARDCODED_TWEEN -- Match the audio cue.
val text = "// antislop-ignore: HARDCODED_TWEEN -- Not a Kotlin comment"
'''
        self.assertEqual(self.findings("Motion.kt", source), [
            ("HARDCODED_RAW_COLOR", 2), ("HARDCODED_TWEEN", 3),
        ])

    def test_invalid_and_unused_ignores_are_reported(self):
        source = '''// antislop-ignore: NOT_A_RULE -- Typo.
val motion = tween(300) // antislop-ignore: HARDCODED_TWEEN
// antislop-ignore: HARDCODED_TWEEN -- Old exemption.
val duration = 100
'''
        self.assertEqual(self.findings("Motion.kt", source), [
            ("INVALID_IGNORE", 1), ("HARDCODED_TWEEN", 2),
            ("INVALID_IGNORE", 2), ("UNUSED_IGNORE", 3),
        ])

    def test_material3_14_accepts_the_baseline_and_rejects_the_new_sheet_state(self):
        baseline = SKILL / "assets" / "designsystem-m3-14"
        code, payload = self.audit(baseline, "--material3", "1.4.0", "--fail-on-warning")
        self.assertEqual(code, 0)
        self.assertEqual(payload["findings"], [])
        source = self.fixture("Sheet.kt", "val sheet = rememberBottomSheetState()\n")
        code, payload = self.audit(source, "--material3", "1.4.0")
        self.assertEqual(code, 1)
        self.assertEqual([item["rule"] for item in payload["findings"]], ["MATERIAL3_VERSION_MISMATCH"])
        self.assertEqual(self.audit(source)[1]["findings"], [])

    def test_github_annotations_have_relative_escaped_paths(self):
        source = self.fixture("ui/Filter, 100%.kt", "val color = Color.Red\n")
        result = subprocess.run(
            [sys.executable, str(AUDITOR), str(source), "--format", "github", "--fail-on-warning"],
            capture_output=True, text=True, check=False,
            env={**os.environ, "GITHUB_WORKSPACE": str(self.root)},
        )
        self.assertEqual(result.returncode, 1)
        self.assertTrue(result.stdout.startswith(
            "::warning file=ui/Filter%2C 100%25.kt,line=1,title=HARDCODED_RAW_COLOR::"
        ), result.stdout)
