from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]


class StudioPatternTest(unittest.TestCase):
    def test_studio_tracks_have_local_audio_and_credits(self):
        docs = ROOT / "docs"
        studio = (docs / "compose-studio.html").read_text(encoding="utf-8")
        tracks = re.findall(r"src: '(studio-audio/[a-z-]+\.mp3)'", studio)
        self.assertEqual(len(set(tracks)), 3)
        for track in tracks:
            with self.subTest(track=track):
                self.assertGreater((docs / track).stat().st_size, 0)
        credits = (docs / "studio-audio/credits.html").read_text(encoding="utf-8")
        self.assertEqual(credits.count("Original recording</a>"), len(tracks))

    def test_copy_source_matches_the_compiled_library_pattern(self):
        studio = (ROOT / "docs/compose-studio.html").read_text(encoding="utf-8")
        native = (
            ROOT / "skills/jetpack-compose-antislop/assets/patterns/LibraryFiltersPattern.kt"
        ).read_text(encoding="utf-8")
        embedded = studio.split('<script type="text/plain" id="library-pattern-source">', 1)[1]
        self.assertEqual(embedded.split("</script>", 1)[0].strip(), native.strip())
