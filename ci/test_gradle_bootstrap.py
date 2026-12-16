#!/usr/bin/env python3
"""Guard the repository's self-contained Gradle bootstrap security invariants."""
from pathlib import Path
import os
import http.server
import re
import subprocess
import sys
import tempfile
import threading
import time
from unittest.mock import patch

from gradle_download_driver import download

script = Path("AetherAI/gradlew").read_text(encoding="utf-8")
driver = Path("ci/gradle_download_driver.py").read_text(encoding="utf-8")
windows_wrapper = Path("AetherAI/gradlew.bat").read_text(encoding="utf-8")
windows_bootstrap = Path("AetherAI/ci/gradle_download_bootstrap.ps1").read_text(encoding="utf-8")
windows_workflow = Path(".github/workflows/windows-gradle-bootstrap.yml").read_text(encoding="utf-8")
process_death_workflow = Path(".github/workflows/agent-process-death.yml").read_text(encoding="utf-8")
wrapper = Path("AetherAI/gradle/wrapper/gradle-wrapper.properties").read_text(encoding="utf-8")
official_checksums = {
    "9.3.1": "b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06",
    "9.9.4": "b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b",
}
version_match = re.search(r"^distributionUrl=https\\://services\.gradle\.org/distributions/gradle-([0-9][0-9A-Za-z.+-]*)-bin\.zip$", wrapper, re.MULTILINE)
checksum_match = re.search(r"^distributionSha256Sum=([0-9a-fA-F]{64})$", wrapper, re.MULTILINE)
if not version_match or not checksum_match:
    raise SystemExit("Gradle wrapper URL or independent checksum pin is missing/invalid.")
expected_checksum = official_checksums.get(version_match.group(1))
if expected_checksum is None or checksum_match.group(1).lower() != expected_checksum:
    raise SystemExit("Gradle wrapper distribution version/checksum is not in the independently reviewed official allowlist.")
required = {
    "unique temporary archive": 'mktemp "$DIST_DIR/gradle-${GRADLE_VER}-bin.zip.part.XXXXXX"',
    "standard GRADLE_USER_HOME": 'GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"',
    "repository-local Python download driver": 'python3 "$APP_HOME/../ci/gradle_download_driver.py"',
    "distribution checksum": ' "$TMP_ZIP")"',
    "atomic verified archive promotion": 'mv -f "$TMP_ZIP" "$ZIP_FILE"',
    "zip entry count limit": "len(members) > 10000",
    "zip expanded size limit": "sum(x.file_size for x in members) > 1024 * 1024 * 1024",
    "zip traversal rejection": '".." in name.parts',
    "zip symlink rejection": "stat.S_ISLNK(mode)",
    "atomic installer lock": 'while ! mkdir "$LOCK_DIR"',
    "stale installer lock recovery": 'kill -0 "$LOCK_OWNER"',
    "staged extraction": 'mktemp -d "$DIST_DIR/.gradle-${GRADLE_VER}.stage.XXXXXX"',
    "atomic Gradle home promotion": 'mv "$STAGE_GRADLE_HOME" "$GRADLE_HOME"',
    "complete installed launcher check": '[ -s "$GRADLE_LAUNCHER_JAR" ]',
    "lock released before Gradle execution": "trap - EXIT HUP INT TERM",
    "record current installer PID": 'printf \'%s\\n\' "$$" > "$LOCK_DIR/pid"',
}
driver_required = {
    "single monotonic deadline": "deadline = monotonic() + total_budget",
    "three bounded attempts": "for attempt in range(3)",
    "shared child-process deadline": "subprocess.run(command, check=True, timeout=remaining)",
    "streaming urllib transport isolated in child": "def _urllib_child()",
    "streaming response chunks": "response.read(1048576)",
    "streaming byte ceiling": "downloaded_bytes > max_bytes",
    "default 256 MiB download ceiling": "DEFAULT_MAX_DOWNLOAD_BYTES = 268435456",
    "environment-configurable size ceiling": "NOUS_GRADLE_DOWNLOAD_MAX_BYTES",
    "shared retry delay budget": "sleep(min(retry_delay, remaining))",
    "finite deadline validation": "math.isfinite(total_budget)",
    "finite retry delay validation": "math.isfinite(retry_delay)",
}
missing_driver = [name for name, token in driver_required.items() if token not in driver]
if missing_driver:
    raise SystemExit("Gradle download driver is missing security invariants: " + ", ".join(missing_driver))

if "gradle_download_bootstrap.ps1" not in windows_wrapper:
    raise SystemExit("Windows wrapper must delegate downloads to the bounded PowerShell bootstrap.")
bootstrap_call_index = windows_wrapper.index("gradle_download_bootstrap.ps1")
fast_path_index = windows_wrapper.find('if not exist "%GRADLE_BIN%" (')
if fast_path_index >= 0 and fast_path_index < bootstrap_call_index:
    raise SystemExit("Windows warm-cache launches must not bypass the installer lock.")
if bootstrap_call_index > windows_wrapper.index('call "%GRADLE_BIN%"'):
    raise SystemExit("Windows wrapper must acquire the bootstrap lock before launching Gradle.")
if "Invoke-WebRequest" in windows_wrapper or "Invoke-WebRequest" in windows_bootstrap:
    raise SystemExit("Windows bootstrap must not use unbounded Invoke-WebRequest.")
windows_required = {
    "single total deadline": "$deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)",
    "bounded request header wait": "$request.Timeout = $timeoutMilliseconds",
    "bounded synchronous body reads": "$inputStream.ReadTimeout = [Math]::Max(1, [int][Math]::Min([int]::MaxValue, [Math]::Ceiling($remaining * 1000)))",
    "interruptible .NET Framework transport": "[System.Net.HttpWebRequest]::Create($DistributionUrl)",
    "bounded concurrent bootstrap lock": "FileShare]::None",
    "lock wait consumes total deadline": "Timed out waiting for the Windows Gradle bootstrap lock.",
    "TLS 1.2 transport": "SecurityProtocolType]::Tls12",
    "partial archive handle closed before cleanup": "$outputStream.Dispose(); $outputStream = $null",
    "streaming download size cap": "$downloadedBytes -gt $MaxDownloadBytes",
    "synchronous response stream": "$inputStream.Read($buffer, 0, $buffer.Length)",
    "durable temporary archive": "$outputStream.Flush($true)",
    "SHA-256 verification": "[System.Security.Cryptography.SHA256]::Create()",
    "archive entry validation": "ZipFile]::OpenRead($zipPath)",
    "path traversal rejection": "($parts -contains '..')",
    "symlink rejection": "$unixType -eq 0xA000",
    "staged extraction": "staging-",
    "atomic directory promotion": "Move-Item -LiteralPath $stageHome -Destination $finalHome",
    "previous cache rollback": "Move-Item -LiteralPath $backupHome -Destination $finalHome",
    "warm cache requires launcher jar": "gradle-launcher-*.jar",
}
missing_windows = [name for name, token in windows_required.items() if token not in windows_bootstrap]
if missing_windows:
    raise SystemExit("Windows Gradle bootstrap is missing security invariants: " + ", ".join(missing_windows))
if 'set "APP_HOME_FOR_GRADLE=%APP_HOME%"' not in windows_wrapper or "APP_HOME_FOR_GRADLE:~-1%" not in windows_wrapper or "APP_HOME_FOR_GRADLE:~0,-1%" not in windows_wrapper or ' -p "%APP_HOME_FOR_GRADLE%" %*' not in windows_wrapper:
    raise SystemExit("Windows wrapper must pass a quote-safe project path without a trailing slash.")
if "-TimeoutSeconds 300" not in windows_wrapper or "-MaxDownloadBytes 268435456" not in windows_wrapper:
    raise SystemExit("Windows wrapper must pass explicit total timeout and download-size limits.")
if "Verify warm-cache launch waits for the installer lock" not in windows_workflow or "Start-Job -ScriptBlock" not in windows_workflow:
    raise SystemExit("Windows workflow must exercise a warm-cache launch while the installer lock is held.")
for required_path in ("ci/gradle_download_driver.py", "AetherAI/ci/gradle_download_bootstrap.ps1", "AetherAI/gradlew.bat"):
    if required_path not in process_death_workflow:
        raise SystemExit("Process-death workflow must run when Gradle bootstrap code changes: " + required_path)

if "timeout --signal=" in script:
    raise SystemExit("Gradle bootstrap must not require GNU timeout on supported macOS/BSD hosts.")

missing = [name for name, token in required.items() if token not in script]
if missing:
    raise SystemExit("Gradle bootstrap is missing security invariants: " + ", ".join(missing))

checksum_index = script.index('if [ "$ACTUAL_SHA" != "$EXPECTED_SHA" ]')
promotion_index = script.index('mv -f "$TMP_ZIP" "$ZIP_FILE"')
if checksum_index > promotion_index:
    raise SystemExit("Gradle archive is promoted before checksum verification.")
lock_index = script.index('while ! mkdir "$LOCK_DIR"')
warm_cache_index = script.index('if [ -x "$GRADLE_BIN" ]')
if warm_cache_index < lock_index:
    raise SystemExit("POSIX warm-cache launch must acquire the installer lock first.")

def verify_retry_count_with_controlled_clock_and_process_responses():
    clock = [0.0]
    timeouts = []

    def monotonic():
        return clock[0]

    def sleep(seconds):
        clock[0] += seconds

    def failed_process(command, *, check, timeout):
        timeouts.append(timeout)
        clock[0] += 0.1
        raise subprocess.CalledProcessError(1, command)

    with tempfile.TemporaryDirectory() as directory:
        destination = str(Path(directory) / "gradle.zip.part")
        with patch("gradle_download_driver.subprocess.run", side_effect=failed_process):
            try:
                download(
                    "https://services.gradle.org/distributions/gradle-test-bin.zip",
                    destination,
                    deadline_seconds=1.0,
                    retry_delay_seconds=0.1,
                    transport="urllib",
                    monotonic=monotonic,
                    sleep=sleep,
                )
            except RuntimeError as error:
                if "bounded retry window" not in str(error):
                    raise
            else:
                raise SystemExit("Gradle driver unexpectedly accepted failed process responses.")
        if len(timeouts) != 3:
            raise SystemExit("Gradle driver did not perform exactly three bounded attempts.")
        if not (timeouts[0] > timeouts[1] > timeouts[2]):
            raise SystemExit("Gradle retry attempts did not share a decreasing deadline.")
        if os.path.exists(destination):
            raise SystemExit("Failed mocked Gradle attempts left a partial destination behind.")


def verify_empty_download_retries_before_failing():
    attempts = []

    def empty_then_valid_process(command, *, check, timeout):
        destination = command[-2]
        attempts.append(destination)
        with open(destination, "wb") as output:
            if len(attempts) > 1:
                output.write(b"verified-test-payload")

    with tempfile.TemporaryDirectory() as directory:
        destination = str(Path(directory) / "gradle.zip.part")
        with patch("gradle_download_driver.subprocess.run", side_effect=empty_then_valid_process):
            download(
                "https://services.gradle.org/distributions/gradle-test-bin.zip",
                destination,
                deadline_seconds=2.0,
                retry_delay_seconds=0.0,
                transport="urllib",
            )
        if len(attempts) != 2:
            raise SystemExit("Gradle driver did not retry an empty HTTP-200 download.")
        if Path(destination).read_bytes() != b"verified-test-payload":
            raise SystemExit("Gradle driver did not preserve the successful retry payload.")


def verify_production_driver_uses_one_deadline_across_retries():
    class SlowStatusHandler(http.server.BaseHTTPRequestHandler):
        def do_GET(self):
            # Delay response headers so urllib cannot fail fast and consume a
            # fresh full timeout on each retry. A client that enforces its
            # deadline may close the socket while this handler is waiting.
            try:
                time.sleep(0.40)
                self.send_response(503)
                self.end_headers()
            except (BrokenPipeError, ConnectionResetError):
                pass

        def log_message(self, *_args):
            pass

    server = http.server.ThreadingHTTPServer(("127.0.0.1", 0), SlowStatusHandler)
    server.daemon_threads = True
    server_thread = threading.Thread(target=server.serve_forever, daemon=True)
    server_thread.start()
    url = "http://127.0.0.1:%d/slow-status" % server.server_address[1]
    try:
        with tempfile.TemporaryDirectory() as directory:
            destination = str(Path(directory) / "gradle.zip.part")
            started = time.monotonic()
            try:
                # Exercise the production retry loop and force its real urllib
                # transport. A per-attempt deadline would take ~0.8s or more.
                download(
                    url,
                    destination,
                    deadline_seconds=0.50,
                    retry_delay_seconds=0.02,
                    transport="urllib",
                )
            except RuntimeError as error:
                if "bounded retry window" not in str(error):
                    raise
            else:
                raise SystemExit("Gradle driver unexpectedly accepted HTTP 503 responses.")
            elapsed = time.monotonic() - started
            if elapsed >= 0.75:
                raise SystemExit(
                    "Gradle downloader exceeded its single shared deadline across retries: %.3fs"
                    % elapsed
                )
            if os.path.exists(destination):
                raise SystemExit("Failed Gradle download left a partial destination behind.")
    finally:
        server.shutdown()
        server.server_close()
        server_thread.join(timeout=1.0)



def verify_streaming_download_size_limit_is_enforced():
    class OversizedHandler(http.server.BaseHTTPRequestHandler):
        def do_GET(self):
            self.send_response(200)
            self.end_headers()
            try:
                self.wfile.write(b"x" * 8192)
            except (BrokenPipeError, ConnectionResetError):
                pass

        def log_message(self, *_args):
            pass

    server = http.server.ThreadingHTTPServer(("127.0.0.1", 0), OversizedHandler)
    server.daemon_threads = True
    server_thread = threading.Thread(target=server.serve_forever, daemon=True)
    server_thread.start()
    url = "http://127.0.0.1:%d/oversized" % server.server_address[1]
    try:
        with tempfile.TemporaryDirectory() as directory:
            destination = str(Path(directory) / "gradle.zip.part")
            try:
                download(
                    url,
                    destination,
                    deadline_seconds=5.0,
                    retry_delay_seconds=0.0,
                    max_download_bytes=1024,
                    transport="urllib",
                )
            except RuntimeError as error:
                if "size limit" not in str(error):
                    raise
            else:
                raise SystemExit("Gradle downloader accepted an oversized response.")
            if os.path.exists(destination):
                raise SystemExit("Oversized Gradle response left a partial archive behind.")
    finally:
        server.shutdown()
        server.server_close()
        server_thread.join(timeout=1.0)


def verify_non_finite_download_budgets_are_rejected():
    url = "https://services.gradle.org/distributions/gradle-test-bin.zip"
    for raw in ("nan", "inf", "-inf"):
        with patch.dict(os.environ, {"NOUS_GRADLE_DOWNLOAD_TIMEOUT_SECONDS": raw}):
            try:
                download(url, "/tmp/nous-gradle-invalid-deadline.zip", transport="urllib")
            except RuntimeError as error:
                if "finite positive" not in str(error):
                    raise
            else:
                raise SystemExit("Gradle driver accepted a non-finite environment deadline.")

    for raw in ("nan", "inf", "-inf"):
        with patch.dict(os.environ, {
            "NOUS_GRADLE_DOWNLOAD_TIMEOUT_SECONDS": "1",
            "NOUS_GRADLE_DOWNLOAD_RETRY_DELAY_SECONDS": raw,
        }):
            try:
                download(url, "/tmp/nous-gradle-invalid-retry.zip", transport="urllib")
            except RuntimeError as error:
                if "finite positive" not in str(error):
                    raise
            else:
                raise SystemExit("Gradle driver accepted a non-finite environment retry delay.")

    for deadline, retry_delay in ((float("nan"), 0.0), (float("inf"), 0.0), (1.0, float("inf")), (1.0, float("nan")), (1.0, -0.1)):
        try:
            download(
                url,
                "/tmp/nous-gradle-invalid-budget.zip",
                deadline_seconds=deadline,
                retry_delay_seconds=retry_delay,
                transport="urllib",
            )
        except RuntimeError:
            pass
        else:
            raise SystemExit("Gradle driver accepted an invalid explicit deadline/retry delay.")


verify_retry_count_with_controlled_clock_and_process_responses()
verify_empty_download_retries_before_failing()
verify_non_finite_download_budgets_are_rejected()
verify_streaming_download_size_limit_is_enforced()
verify_production_driver_uses_one_deadline_across_retries()
print("Gradle bootstrap portable deadline/retries, streaming byte cap, checksum, atomic promotion and extraction safety verified.")
