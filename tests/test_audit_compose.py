import json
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

    def test_wrapped_and_unprotected_sheets(self):
        self.assertEqual(self.findings("Filter.kt", "AppModalBottomSheet(onDismissRequest = {}) {}"), [])
        result = self.findings("Filter.kt", '''fun FilterSheet() {
    val guard = object : NestedScrollConnection {}
    ModalBottomSheet(contentWindowInsets = { WindowInsets(0.dp) }) {
        Column(Modifier.nestedScroll(guard)) {}
    }
    ModalBottomSheet(onDismissRequest = {}) {}
}''')
        self.assertEqual(result, [("UNPROTECTED_BOTTOM_SHEET", 6)])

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
            ("DATA_LAYER_IN_UI", 1), ("VIEWMODEL_IN_STATELESS_SCREEN", 3), ("COLLECT_WITHOUT_LIFECYCLE", 4),
        ])
        self.assertEqual(self.findings("LibraryRoute.kt", source.replace("collectAsState()", "collectAsStateWithLifecycle()")),
                         [("DATA_LAYER_IN_UI", 1)])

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
        self.assertEqual(payload["summary"], {"ERROR": 2, "WARN": 0, "INFO": 0})
