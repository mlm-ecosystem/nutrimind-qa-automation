"""Keep the latest ten Allure reports and recover available main-branch runs."""
import html
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import zipfile

REPORT_LIMIT = 10


def command(*args, **kwargs):
    return subprocess.run(args, check=True, **kwargs)


def read_json(path, fallback):
    return json.loads(path.read_text()) if path.exists() else fallback


PUBLIC_RESULT_FIELDS = {
    "uuid", "historyId", "testCaseId", "name", "fullName", "status", "stage", "start", "stop",
}
PUBLIC_LABEL_NAMES = {
    "framework", "language", "package", "testClass", "testMethod", "parentSuite", "suite", "subSuite",
    "epic", "feature", "story", "severity", "tag",
}


def public_result(result):
    if not isinstance(result, dict):
        raise ValueError("Allure result must be a JSON object")
    sanitized = {field: result[field] for field in PUBLIC_RESULT_FIELDS if field in result}
    labels = result.get("labels", [])
    if not isinstance(labels, list):
        raise ValueError("Allure result labels must be a list")
    safe_labels = [
        {"name": label["name"], "value": label["value"]}
        for label in labels
        if isinstance(label, dict)
        and label.get("name") in PUBLIC_LABEL_NAMES
        and isinstance(label.get("value"), str)
    ]
    if safe_labels:
        sanitized["labels"] = safe_labels
    return sanitized


def public_results(source, target):
    result_paths = list(source.glob("*-result.json"))
    if not result_paths:
        raise ValueError(f"No test results in {source}")
    if target.exists():
        shutil.rmtree(target)
    target.mkdir(parents=True)
    for path in result_paths:
        result = public_result(json.loads(path.read_text()))
        (target / path.name).write_text(json.dumps(result, ensure_ascii=False))


def generate(source, report):
    executor = read_json(source / "executor.json", {})
    command("mvn", "-B", "-Pallure-archive", "io.qameta.allure:allure-maven:2.18.0:report",
            f"-Dallure.executor.url={executor['url']}",
            f"-Dallure.build.order={executor['buildOrder']}",
            f"-Dallure.build.name={executor['buildName']}",
            f"-Dallure.build.url={executor['buildUrl']}",
            f"-Dallure.archive.report.url={executor['reportUrl']}",
            f"-Dallure.archive.report.name={executor['reportName']}",
            f"-Dallure.results.directory={source.resolve()}",
            f"-Dallure.report.directory={report.resolve()}")
    if not (report / "index.html").is_file():
        raise RuntimeError("Allure did not generate index.html")


def add_run(archive, source, run, base_url):
    run_id, attempt, number = int(run["id"]), int(run["run_attempt"]), int(run["run_number"])
    key = f"{run_id}-{attempt}"
    manifest = read_json(archive / "runs.json", [])
    if any(item["key"] == key for item in manifest):
        print(f"Already archived: {key}", flush=True)
        return
    with tempfile.TemporaryDirectory() as temp:
        results = Path(temp) / "results"
        report = Path(temp) / "report"
        public_results(source, results)
        history = archive / "latest" / "history"
        if history.exists():
            shutil.copytree(history, results / "history")
        report_url = f"{base_url.rstrip('/')}/runs/{key}/"
        executor = {
            "name": "GitHub Actions", "type": "github",
            "url": f"https://github.com/{os.environ['GITHUB_REPOSITORY']}",
            "buildOrder": number * 1000 + attempt,
            "buildName": f"Run #{number}, attempt {attempt}",
            "buildUrl": run["html_url"], "reportUrl": report_url,
            "reportName": f"NutriMind #{number}.{attempt}",
        }
        (results / "executor.json").write_text(json.dumps(executor))
        generate(results, report)
        summary = read_json(report / "widgets" / "summary.json", {})
        destination = archive / "runs" / key
        shutil.copytree(report, destination)
        manifest.append({
            "key": key, "number": number, "attempt": attempt,
            "commit": run["head_sha"][:7], "branch": run["head_branch"],
            "date": run["created_at"], "actions_url": run["html_url"],
            "statistic": summary["statistic"],
        })
        manifest.sort(key=lambda item: (item["number"], item["attempt"]), reverse=True)
        (archive / "runs.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2))
        latest = archive / "latest"
        shutil.rmtree(latest, ignore_errors=True)
        shutil.copytree(archive / "runs" / manifest[0]["key"], latest)
    print(f"Archived #{number}.{attempt}: {key}", flush=True)


def build_index(archive):
    rows = []
    manifest = read_json(archive / "runs.json", [])
    for item in manifest:
        stats = item["statistic"]
        rows.append(
            f'<tr><td><a href="runs/{html.escape(item["key"])}/">#{item["number"]}.{item["attempt"]}</a></td>'
            f'<td>{html.escape(item["date"])}</td><td>{html.escape(item["commit"])}</td>'
            f'<td>{stats["passed"]}</td><td>{stats["failed"] + stats["broken"]}</td>'
            f'<td>{stats["skipped"]}</td><td><a href="{html.escape(item["actions_url"], quote=True)}">Actions</a></td></tr>'
        )
    (archive / "index.html").write_text('''<!doctype html><html lang="uk"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1"><title>NutriMind — архів Allure</title>
<style>body{font:16px system-ui;max-width:1100px;margin:40px auto;padding:0 20px;color:#202124}a{color:#1263bd}table{border-collapse:collapse;width:100%}th,td{padding:12px;text-align:left;border-bottom:1px solid #ddd}nav{margin:24px 0}small{color:#555}</style>
<h1>NutriMind — архів Allure</h1><nav><a href="latest/">Відкрити останній звіт</a></nav>
<p>Збережених запусків: ''' + str(len(manifest)) + '''. Кожна спроба має окремий звіт.</p>
<small>В архіві зберігаються останні 10 звітів. Історія Allure може містити дані старіших прогонів.</small>
<table><thead><tr><th>Запуск</th><th>Дата (UTC)</th><th>Commit</th><th>Passed</th><th>Failed / Broken</th><th>Skipped</th><th>Логи</th></tr></thead><tbody>'''
        + "".join(rows) + "</tbody></table></html>")
    (archive / ".nojekyll").touch()


def retain_latest_reports(archive):
    manifest_path = archive / "runs.json"
    manifest = read_json(manifest_path, [])
    manifest.sort(key=lambda item: (item["number"], item["attempt"]), reverse=True)
    kept, removed = manifest[:REPORT_LIMIT], manifest[REPORT_LIMIT:]
    for item in removed:
        key = item["key"]
        if not isinstance(key, str) or not re.fullmatch(r"\d+-\d+", key):
            raise ValueError("Archive manifest contains an invalid run key")
        directory = archive / "runs" / key
        if directory.is_symlink():
            raise ValueError("Archive report directory must not be a symlink")
    for item in removed:
        directory = archive / "runs" / item["key"]
        if directory.exists():
            shutil.rmtree(directory)
    manifest_path.write_text(json.dumps(kept, ensure_ascii=False, indent=2))
    return len(removed)


def api(path):
    return json.loads(subprocess.check_output(["gh", "api", path], text=True))


def backfill(archive, current_id, base_url):
    repository = os.environ["GITHUB_REPOSITORY"]
    artifacts = []
    page = 1
    while True:
        batch = api(f"repos/{repository}/actions/artifacts?name=ui-test-results&per_page=100&page={page}")["artifacts"]
        artifacts.extend(batch)
        if len(batch) < 100:
            break
        page += 1
    candidates = {}
    for artifact in artifacts:
        run = artifact.get("workflow_run", {})
        if artifact["expired"] or run.get("head_branch") != "main" or run.get("id") == current_id:
            continue
        # Only the newest available artifact per run can identify its current attempt.
        run_id = run["id"]
        if run_id not in candidates or artifact["id"] > candidates[run_id]["id"]:
            candidates[run_id] = artifact
    existing = read_json(archive / "runs.json", [])
    archived_keys = {item["key"] for item in existing}
    oldest_number = min((item["number"] for item in existing), default=0) if len(existing) >= REPORT_LIMIT else 0
    runs = []
    for run_id, artifact in candidates.items():
        run = api(f"repos/{repository}/actions/runs/{run_id}")
        key = f"{run_id}-{run['run_attempt']}"
        if (key not in archived_keys and run["run_number"] >= oldest_number and run["status"] == "completed"
                and run["event"] in ("push", "workflow_dispatch")
                and run["path"] == ".github/workflows/ui-tests.yml"):
            runs.append((run, artifact))
    for run, artifact in sorted(runs, key=lambda pair: (pair[0]["run_number"], pair[0]["run_attempt"])):
        with tempfile.TemporaryDirectory() as temp:
            bundle = Path(temp) / "artifact.zip"
            with bundle.open("wb") as output:
                command("gh", "api", f"repos/{repository}/actions/artifacts/{artifact['id']}/zip", stdout=output)
            results = Path(temp) / "results"
            results.mkdir()
            with zipfile.ZipFile(bundle) as zipped:
                for entry in zipped.infolist():
                    parts = Path(entry.filename).parts
                    # Only flat Allure result files, no filesystem paths or symlinks.
                    if len(parts) >= 2 and parts[-2] == "allure-results" and not entry.is_dir():
                        name = parts[-1]
                        if re.fullmatch(r"[A-Za-z0-9_.-]+", name):
                            (results / name).write_bytes(zipped.read(entry))
            if not list(results.glob("*-result.json")):
                print(f"Artifact {artifact['id']} has no Allure results; skipped", flush=True)
                continue
            metadata = read_json(results / "github-run.json", {})
            if metadata.get("id") == run["id"] and metadata.get("head_sha") == run["head_sha"]:
                run = {**run, **metadata}
            elif run["run_attempt"] > 1:
                # Legacy artifacts predate metadata: do not mistake a deploy-only retry for new tests.
                from datetime import datetime
                artifact_time = datetime.fromisoformat(artifact["created_at"].replace("Z", "+00:00"))
                while run["run_attempt"] > 1:
                    attempt = api(f"repos/{repository}/actions/runs/{run['id']}/attempts/{run['run_attempt']}")
                    started = datetime.fromisoformat(attempt["run_started_at"].replace("Z", "+00:00"))
                    if artifact_time >= started:
                        break
                    run = {**run, "run_attempt": run["run_attempt"] - 1}
            add_run(archive, results, run, base_url)


def main():
    archive = Path("target/allure-archive")
    base_url = os.environ.get("ALLURE_PAGES_URL") or (
        f"https://{os.environ['GITHUB_REPOSITORY_OWNER']}.github.io/"
        f"{os.environ['GITHUB_REPOSITORY'].split('/')[1]}/")
    backfill(archive, int(os.environ["GITHUB_RUN_ID"]), base_url)
    current = {
        "id": os.environ["GITHUB_RUN_ID"], "run_attempt": os.environ.get("TEST_RUN_ATTEMPT", os.environ["GITHUB_RUN_ATTEMPT"]),
        "run_number": os.environ["GITHUB_RUN_NUMBER"], "head_sha": os.environ["GITHUB_SHA"],
        "head_branch": "main", "created_at": os.environ["RUN_CREATED_AT"],
        "html_url": f"https://github.com/{os.environ['GITHUB_REPOSITORY']}/actions/runs/{os.environ['GITHUB_RUN_ID']}",
    }
    add_run(archive, Path("target/allure-public-results"), current, base_url)
    retain_latest_reports(archive)
    build_index(archive)


if __name__ == "__main__":
    main()
