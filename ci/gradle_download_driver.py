#!/usr/bin/env python3
"""Bounded, retry-safe Gradle distribution downloader used by AetherAI/gradlew."""

from __future__ import annotations

import math
import os
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path
from typing import Callable

DEFAULT_DEADLINE_SECONDS = 330.0
DEFAULT_RETRY_DELAY_SECONDS = 2.0


def _positive_float(name: str, default: float) -> float:
    raw = os.environ.get(name)
    if raw is None:
        return default
    try:
        value = float(raw)
    except ValueError as error:
        raise RuntimeError(f"{name} must be a positive number") from error
    if not math.isfinite(value) or value <= 0:
        raise RuntimeError(f"{name} must be a finite positive number")
    return value


def _transport() -> str:
    forced = os.environ.get("NOUS_GRADLE_DOWNLOAD_TRANSPORT", "").strip().lower()
    if forced:
        if forced not in {"curl", "wget", "urllib"}:
            raise RuntimeError("NOUS_GRADLE_DOWNLOAD_TRANSPORT must be curl, wget or urllib")
        if forced in {"curl", "wget"} and not shutil.which(forced):
            raise RuntimeError(f"Forced Gradle downloader is unavailable: {forced}")
        return forced
    if shutil.which("curl"):
        return "curl"
    if shutil.which("wget"):
        return "wget"
    return "urllib"


def _urllib_child() -> str:
    return """import sys
import urllib.request

with urllib.request.urlopen(sys.argv[1], timeout=30) as response:
    with open(sys.argv[2], "wb") as output:
        while True:
            chunk = response.read(1048576)
            if not chunk:
                break
            output.write(chunk)
"""


def download(
    url: str,
    destination: str,
    *,
    deadline_seconds: float | None = None,
    retry_delay_seconds: float | None = None,
    transport: str | None = None,
    monotonic: Callable[[], float] = time.monotonic,
    sleep: Callable[[float], None] = time.sleep,
) -> None:
    """Download within one absolute deadline shared by all attempts."""
    total_budget = (
        deadline_seconds
        if deadline_seconds is not None
        else _positive_float("NOUS_GRADLE_DOWNLOAD_TIMEOUT_SECONDS", DEFAULT_DEADLINE_SECONDS)
    )
    if not math.isfinite(total_budget) or total_budget <= 0:
        raise RuntimeError("Gradle download deadline must be finite and positive")
    retry_delay = retry_delay_seconds if retry_delay_seconds is not None else _positive_float(
        "NOUS_GRADLE_DOWNLOAD_RETRY_DELAY_SECONDS", DEFAULT_RETRY_DELAY_SECONDS
    )
    if not math.isfinite(retry_delay) or retry_delay < 0:
        raise RuntimeError("Gradle download retry delay must be finite and non-negative")
    selected_transport = transport or _transport()
    if selected_transport not in {"curl", "wget", "urllib"}:
        raise RuntimeError("Unsupported Gradle download transport")

    deadline = monotonic() + total_budget
    last_error: BaseException | None = None

    for attempt in range(3):
        remaining = deadline - monotonic()
        if remaining <= 0:
            break
        try:
            if selected_transport == "curl":
                command = [
                    "curl", "--connect-timeout", "15",
                    "--max-time", str(max(1, min(300, int(remaining)))),
                    "--retry", "0", "-fsSL", url, "-o", destination,
                ]
            elif selected_transport == "wget":
                command = [
                    "wget", "--timeout", str(max(1, min(30, int(remaining)))),
                    "--tries", "1", "-q", url, "-O", destination,
                ]
            else:
                command = [
                    sys.executable, "-c", _urllib_child(), url, destination,
                ]

            subprocess.run(command, check=True, timeout=remaining)
            if not os.path.isfile(destination) or os.path.getsize(destination) == 0:
                raise RuntimeError("Gradle download produced an empty archive.")
            return
        except (
            OSError,
            subprocess.SubprocessError,
            TimeoutError,
            urllib.error.URLError,
            RuntimeError,  # Includes an HTTP-200 response that produced an empty archive.
        ) as error:
            last_error = error
            try:
                os.remove(destination)
            except FileNotFoundError:
                pass
            if attempt < 2:
                remaining = deadline - monotonic()
                if remaining > 0:
                    sleep(min(retry_delay, remaining))

    raise RuntimeError(
        f"Gradle download failed within the bounded retry window: {last_error}"
    )


def main() -> int:
    if len(sys.argv) != 3:
        print("Usage: gradle_download_driver.py URL DESTINATION", file=sys.stderr)
        return 2
    try:
        download(sys.argv[1], sys.argv[2])
    except Exception as error:
        print(str(error), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
