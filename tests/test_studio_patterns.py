from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class StudioPatternTest(unittest.TestCase):
    def test_copy_source_matches_the_compiled_library_pattern(self):
        studio = (ROOT / "docs/compose-studio.html").read_text(encoding="utf-8")
        native = (
            ROOT / "skills/jetpack-compose-antislop/assets/patterns/LibraryFiltersPattern.kt"
        ).read_text(encoding="utf-8")
        embedded = studio.split('<script type="text/plain" id="library-pattern-source">', 1)[1]
        self.assertEqual(embedded.split("</script>", 1)[0].strip(), native.strip())
