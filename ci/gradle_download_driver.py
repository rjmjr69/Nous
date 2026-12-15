#!/usr/bin/env python3
"""Bounded, retry-safe Gradle distribution downloader used by AetherAI/gradlew."""

from __future__ import annotations

import math
import os
import subprocess
import sys
import time
from typing import Callable

DEFAULT_DEADLINE_SECONDS = 330.0
DEFAULT_RETRY_DELAY_SECONDS = 2.0
DEFAULT_MAX_DOWNLOAD_BYTES = 268435456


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


def _positive_int(name: str, default: int) -> int:
    raw = os.environ.get(name)
    if raw is None:
        return default
    try:
        value = int(raw, 10)
    except ValueError as error:
        raise RuntimeError(f"{name} must be a positive integer") from error
    if value <= 0:
        raise RuntimeError(f"{name} must be a positive integer")
    return value


def _urllib_child() -> str:
    # The child streams the response and enforces the byte ceiling while data is
    # arriving. The parent independently enforces the shared wall-clock deadline.
    return """import sys
import urllib.request

url, destination = sys.argv[1], sys.argv[2]
max_bytes = int(sys.argv[3])
downloaded_bytes = 0
with urllib.request.urlopen(url, timeout=30) as response:
    content_length = response.headers.get("Content-Length")
    if content_length is not None and int(content_length) > max_bytes:
        print("Gradle download exceeds configured size limit.", file=sys.stderr)
        raise SystemExit(3)
    with open(destination, "wb") as output:
        while True:
            chunk = response.read(1048576)
            if not chunk:
                break
            downloaded_bytes += len(chunk)
            if downloaded_bytes > max_bytes:
                print("Gradle download exceeds configured size limit.", file=sys.stderr)
                raise SystemExit(3)
            output.write(chunk)
"""


def download(
    url: str,
    destination: str,
    *,
    deadline_seconds: float | None = None,
    retry_delay_seconds: float | None = None,
    max_download_bytes: int | None = None,
    transport: str | None = None,
    monotonic: Callable[[], float] = time.monotonic,
    sleep: Callable[[float], None] = time.sleep,
) -> None:
    """Download within one absolute deadline and a streaming byte ceiling."""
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
    byte_limit = max_download_bytes if max_download_bytes is not None else _positive_int(
        "NOUS_GRADLE_DOWNLOAD_MAX_BYTES", DEFAULT_MAX_DOWNLOAD_BYTES
    )
    if type(byte_limit) is not int or byte_limit <= 0:
        raise RuntimeError("Gradle download size limit must be a positive integer")
    if transport not in (None, "urllib"):
        raise RuntimeError("Only the bounded streaming urllib transport is supported.")

    deadline = monotonic() + total_budget
    last_error: BaseException | None = None

    for attempt in range(3):
        remaining = deadline - monotonic()
        if remaining <= 0:
            break
        command = [
            sys.executable, "-c", _urllib_child(), url, destination, str(byte_limit),
        ]
        try:
            subprocess.run(command, check=True, timeout=remaining)
            if not os.path.isfile(destination) or os.path.getsize(destination) == 0:
                raise RuntimeError("Gradle download produced an empty archive.")
            if os.path.getsize(destination) > byte_limit:
                raise RuntimeError("Gradle download exceeded configured size limit.")
            return
        except subprocess.CalledProcessError as error:
            if error.returncode == 3:
                try:
                    os.remove(destination)
                except FileNotFoundError:
                    pass
                raise RuntimeError("Gradle download exceeded configured size limit.") from error
            last_error = error
        except (OSError, subprocess.SubprocessError, TimeoutError, RuntimeError) as error:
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
