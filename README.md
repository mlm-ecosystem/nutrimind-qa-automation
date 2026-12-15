# NutriMind UI Tests

## Technologies and frameworks

| Technology | Version | Purpose |
|---|---|---|
| Java | 17+ | Programming language |
| Maven | 3.9+ | Dependency management and test execution |
| Playwright Java | 1.64.0 | Chromium browser automation |
| TestNG | 7.11.0 | Test framework |
| Allure TestNG | 2.35.5 | Test result collection |
| Allure Report | 2.46.1 | HTML reports and history |
| Allure Maven Plugin | 2.18.0 | Report generation and viewing |
| SLF4J + slf4j-simple | 2.0.20 | Logging |
| GitHub Actions / Pages | — | CI and report hosting |

The tests use Page Objects with an abstract `BasePage`. Pages provide locators, actions, and readiness waits; assertions are defined in the domain test classes. Browser sessions and reporting are separate components. Dependency versions are defined in `pom.xml`.

## Installation and execution

Requires JDK 17+ and Maven 3.9+. Run commands from the project root.

```bash
mvn exec:java -Dexec.args="install chromium"
mvn clean test
```

On Linux, install Chromium with its system dependencies:

```bash
mvn exec:java -Dexec.args="install --with-deps chromium"
```

Run without a browser window:

```bash
mvn clean test -Dheadless=true
```

Run a single test:

```bash
mvn test '-Dtest=AuthAndLocalizationTest#loginWithValidCredentials' -Dheadless=true
```

Set TestNG workers with `-Dthreads=N` or `TEST_THREADS` (default 2). Each worker reuses Chromium and opens a fresh context per test.
The account pool is local to a JVM. Use separate accounts if running locally while CI is active.

## IntelliJ IDEA

1. Open `pom.xml` as a Maven project and load the dependencies.
2. Set Project SDK to JDK 17+ and configure the JDK for Maven Runner.
3. Run the Chromium installation command in the terminal.
4. Run the saved **NutriMind UI** configuration, a TestNG class or method, or `src/test/resources/testng.xml`.

Set the working directory to the project root. For direct TestNG execution, add `-D...` parameters to VM options.
The **NutriMind UI** configuration runs tests with a visible browser window.

## Credentials and configuration

`TEST_EMAIL` and `TEST_PASSWORD` are required only by tests that authenticate. Public login, registration,
recovery, and password-visibility checks can run without them. Configure up to four distinct accounts using complete email/password pairs. One-player tests lease any free account. Two-player tests wait for two available accounts and skip if fewer than two are configured.
Smoke - 9 uses a manually exported Google authentication state. Google credentials are never entered by Playwright.
If the state is absent, expired, or malformed, only Smoke - 9 is skipped with a configuration reason.

Local execution also reads `.secrets/users.properties` using those environment-variable names as property keys. 
This directory is ignored by Git and the local file has owner-only permissions. Environment variables take precedence 
over the file. Keep secrets out of Maven command-line arguments.

Optional overrides: `BASE_URL`, `HEADLESS`, and `TEST_TIMEOUT`.

Smoke 19 and Smoke 20 create their protected room through the UI with one leased account, then use a second account to join it with a valid or invalid password. The room is closed through the UI during
test cleanup, so no pre-created room or `PROTECTED_ROOM_*` secret is required.

### One-time Google session export

Run the manual setup utility locally:

```bash
mvn test-compile exec:java \
  -Dexec.mainClass=expert.nbt.nutrimind.manual.GoogleAuthenticationStateSetupTest
```

The utility opens a separate regular Chrome profile with remote debugging enabled. Complete Google sign-in
manually in that window; Playwright is not connected during password entry. After the English NutriMind
game-type page opens, the utility detects it automatically, connects only to export, and saves
`.secrets/google-storage-state.json` and
`.secrets/google-session-storage.json`. These files contain session credentials and must never be committed,
attached to Allure, or shared. For GitHub Actions, store the two files as the matching repository Secrets;
the workflow accepts raw JSON or Base64-encoded JSON.

## Allure and diagnostics

After running the tests:

```bash
mvn allure:report
mvn allure:serve
```

`allure:serve` opens the report through a local server. Press Ctrl+C to stop it. The Maven plugin downloads the Allure CLI automatically.

| Path | Contents |
|---|---|
| `target/allure-results/` | Allure results |
| `target/allure-report/` | HTML report |
| `target/surefire-reports/` | TestNG / Maven reports |
| `target/artifacts/<method>-<account>/` | Screenshots and traces for failed tests |

Credential objects appear as `primary` or `secondary` in TestNG/Allure parameters. Before credentials are entered, tracing is stopped
and screenshots are disabled for that session. Failure messages are redacted before TestNG/Allure serialize them.

Allure configuration: `src/test/resources/allure.properties`. Running `mvn clean` deletes local results in `target`.

View a Playwright trace:

```bash
mvn exec:java -Dexec.args="show-trace target/artifacts/recoveryNavigation-default/trace.zip"
```

## Logging

Configuration: `src/test/resources/simplelogger.properties`. Project classes use INFO; third-party libraries use WARN.
Logs appear in the IntelliJ IDEA console and GitHub Actions output.

Enable DEBUG logging for project classes:

```bash
mvn test -Dorg.slf4j.simpleLogger.log.expert.nbt.nutrimind=debug
```

## GitHub Actions and Pages

Workflow: `.github/workflows/ui-tests.yml`. Browser-free compilation and utility checks run on pushes and pull
requests; the full browser suite runs manually through **Actions → NutriMind UI tests → Run workflow**. The runner
uses Ubuntu 24.04, Temurin JDK 17, and headless Chromium.

Configure credentials under **Settings → Secrets and variables → Actions**:

- `TEST_EMAIL` and `TEST_PASSWORD` — primary account for authenticated tests; configure both together.
- Optional pairs `TEST_EMAIL2`/`TEST_PASSWORD2`, `TEST_EMAIL3`/`TEST_PASSWORD3`, and `TEST_EMAIL4`/`TEST_PASSWORD4` increase available capacity.
- `GOOGLE_STORAGE_STATE` and `GOOGLE_SESSION_STORAGE` — manually exported state files for Smoke - 9.

Use repository variables for optional `BASE_URL` and `ALLURE_PAGES_URL` overrides.

To enable publishing, select **Settings → Pages → Build and deployment → Source → GitHub Actions**.
The repository and GitHub plan must support Pages. If branch rules are configured, allow GitHub Actions to update the `allure-history` branch.

The `deploy-report` job requires `contents: write`, `actions: read`, `pages: write`, and `id-token: write`;
these permissions are defined in the workflow. Reports are published from `main`, including runs with failed tests.
The `ui-test-results` artifact is retained for 7 days and contains full reports and diagnostics.
The public report includes test errors, steps, screenshots and text logs. ZIP traces are excluded. Screenshots mask password and E-mail fields, and logs are redacted; other page content can still appear in the public report.

## Allure archive

- [All saved runs](https://mlm-ecosystem.github.io/nutrimind-qa-automation/).
- [Latest report](https://mlm-ecosystem.github.io/nutrimind-qa-automation/latest/).
- Individual report: `runs/<run_id>-<attempt>/` relative to the Pages base URL.

The archive in the `allure-history` branch keeps the latest 10 published reports. Each attempt counts as a separate
report. Older report directories are removed from the current archive when a new report is published. Allure
History/Trends can still contain summaries of older runs, even when their full reports are no longer published.

Local runs and runs from other branches or pull requests are not automatically added to this archive.
Running `mvn clean` locally does not affect the GitHub archive.

Run the archive script checks:

```bash
python3 -m unittest discover -s .github/scripts/tests
```
