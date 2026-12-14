import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("integrity", Path(__file__).parents[1] / "check-archive-integrity.py")
integrity = importlib.util.module_from_spec(spec)
spec.loader.exec_module(integrity)


class ArchiveIntegrityTest(unittest.TestCase):
    def test_reports_links_latest_and_history_must_exist(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "runs/1-1").mkdir(parents=True)
            (root / "latest/history").mkdir(parents=True)
            (root / "runs.json").write_text(json.dumps([{"key": "1-1"}]))
            (root / "index.html").write_text('<a href="runs/1-1/">run</a>')
            (root / "runs/1-1/index.html").write_text("report")
            (root / "latest/index.html").write_text("report")
            (root / "latest/history/history.json").write_text("{}")
            self.assertEqual(integrity.check(root), 1)
            (root / "latest/index.html").write_text("different")
            with self.assertRaises(ValueError):
                integrity.check(root)
            (root / "latest/index.html").write_text("report")
            (root / "latest/history/history.json").write_text("[]")
            with self.assertRaises(ValueError):
                integrity.check(root)
            (root / "latest/history/history.json").write_text("{}")
            (root / "runs.json").write_text(json.dumps([{"key": "../secret"}]))
            with self.assertRaises(ValueError):
                integrity.check(root)


if __name__ == "__main__":
    unittest.main()
