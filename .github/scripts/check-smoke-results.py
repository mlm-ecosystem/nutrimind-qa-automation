"""Check that a full CI run produced a passing result for every required Smoke ID."""
import json
from pathlib import Path
import re
import sys


def check_results(directory):
    statuses = {}
    for path in directory.glob("*-result.json"):
        result = json.loads(path.read_text(encoding="utf-8"))
        match = re.match(r"^Smoke\s*-\s*(\d+):", result.get("name", ""))
        if match:
            number = int(match.group(1))
            if 1 <= number <= 100:
                statuses.setdefault(number, []).append(result.get("status", "unknown"))
    missing = [number for number in range(1, 101) if number not in statuses]
    unsuccessful = {number: values for number, values in statuses.items()
                    if any(value != "passed" for value in values)}
    return missing, unsuccessful


def main():
    missing, unsuccessful = check_results(Path("target/allure-results"))
    if missing:
        print("Missing Smoke IDs:", ", ".join(map(str, missing)))
    if unsuccessful:
        for number, statuses in sorted(unsuccessful.items()):
            print(f"Smoke - {number}: {', '.join(statuses)}")
    if missing or unsuccessful:
        print("The complete smoke suite did not pass.")
        return 1
    print("All 100 Smoke IDs have passing results.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
