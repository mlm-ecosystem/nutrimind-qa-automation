import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("smoke_results", Path(__file__).parents[1] / "check-smoke-results.py")
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


class SmokeResultsTest(unittest.TestCase):
    def test_missing_skipped_and_failed_results_do_not_pass(self):
        with tempfile.TemporaryDirectory() as temp:
            directory = Path(temp)
            for number in range(1, 103):
                status = "skipped" if number == 9 else "failed" if number == 16 else "passed"
                (directory / f"{number}-result.json").write_text(json.dumps({
                    "name": f"Smoke - {number}: example", "status": status}))
            missing, unsuccessful = module.check_results(directory)
            self.assertEqual(missing, [103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114])
            self.assertEqual(unsuccessful, {9: ["skipped"], 16: ["failed"]})

    def test_all_passing_results_satisfy_gate(self):
        with tempfile.TemporaryDirectory() as temp:
            directory = Path(temp)
            for number in range(1, 115):
                (directory / f"{number}-result.json").write_text(json.dumps({
                    "name": f"Smoke - {number}: example", "status": "passed"}))
            self.assertEqual(module.check_results(directory), ([], {}))


if __name__ == "__main__":
    unittest.main()
