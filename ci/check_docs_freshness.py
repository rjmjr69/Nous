#!/usr/bin/env python3
"""Fail when active NOUS checkpoints are stale or disagree on live integration facts."""
from __future__ import annotations

import argparse
import json
import re
import sys
from datetime import date, datetime, timezone
from pathlib import Path

DATE = r"(20\d{2}-\d{2}-\d{2})"
CHECKPOINTS = {
    "docs/ACTIVE_HANDOFF.md": re.compile(rf"^# Live checkpoint\s*[—-]\s*{DATE}"),
    "docs/ROADMAP.md": re.compile(rf"^# Live integration update\s*[—-]\s*{DATE}"),
}


def _first_checkpoint_date(path: Path, pattern: re.Pattern[str]) -> tuple[date | None, int | None, str | None]:
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except OSError as exc:
        return None, None, str(exc)
    for number, line in enumerate(lines[:30], start=1):
        match = pattern.match(line)
        if match:
            try:
                return date.fromisoformat(match.group(1)), number, None
            except ValueError:
                return None, number, "checkpoint heading contains an invalid ISO date"
    return None, None, "no dated live checkpoint heading found in the first 30 lines"


def _line_of(path: Path, token: str) -> int:
    try:
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
            if token in line:
                return number
    except OSError:
        pass
    return 1


def violations(docs: Path, *, today: date | None = None, max_age_days: int = 3) -> list[str]:
    """Return stale, future-dated, missing, or inconsistent active checkpoint errors."""
    today = today or datetime.now(timezone.utc).date()
    errors: list[str] = []
    dates: dict[str, tuple[date, int]] = {}
    markdown: dict[str, str] = {}

    for relative, pattern in CHECKPOINTS.items():
        path = docs / Path(relative).name
        checkpoint, line, error = _first_checkpoint_date(path, pattern)
        try:
            markdown[relative] = path.read_text(encoding="utf-8")
        except OSError:
            markdown[relative] = ""
        if error or checkpoint is None or line is None:
            errors.append(f"{relative}: {error or 'missing live checkpoint date'}")
            continue
        dates[relative] = (checkpoint, line)
        age = (today - checkpoint).days
        if age < 0:
            errors.append(f"{relative}:{line}: live checkpoint date {checkpoint.isoformat()} is in the future")
        elif age > max_age_days:
            errors.append(
                f"{relative}:{line}: live checkpoint is {age} days old "
                f"(maximum {max_age_days}); refresh the active checkpoint"
            )

    state_path = docs / "agent-state.json"
    try:
        state = json.loads(state_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"docs/agent-state.json: cannot read valid JSON ({exc})")
        state = None

    if not isinstance(state, dict):
        return errors

    raw_timestamp = state.get("updated_at_utc")
    try:
        parsed = datetime.fromisoformat(str(raw_timestamp).replace("Z", "+00:00"))
        if parsed.tzinfo is None or parsed.utcoffset() != timezone.utc.utcoffset(parsed):
            raise ValueError("timestamp must include UTC offset")
        state_date = parsed.astimezone(timezone.utc).date()
        age = (today - state_date).days
        if age < 0:
            errors.append("docs/agent-state.json: updated_at_utc is in the future")
        elif age > max_age_days:
            errors.append(
                f"docs/agent-state.json: updated_at_utc is {age} days old "
                f"(maximum {max_age_days}); refresh the active ledger"
            )
        dates["docs/agent-state.json"] = (state_date, 1)
    except (TypeError, ValueError):
        errors.append("docs/agent-state.json: updated_at_utc must be a valid ISO-8601 UTC timestamp")

    if len(dates) == 3 and len({value[0] for value in dates.values()}) != 1:
        detail = ", ".join(f"{name}={value[0].isoformat()}" for name, value in dates.items())
        errors.append(f"active checkpoint dates disagree across handoff, roadmap and agent-state: {detail}")

    main = state.get("main_checkpoint")
    candidate = state.get("active_integration_candidate")
    if not isinstance(main, dict):
        errors.append("docs/agent-state.json: main_checkpoint object is missing")
        main = {}
    if not isinstance(candidate, dict):
        errors.append("docs/agent-state.json: active_integration_candidate object is missing")
        candidate = {}

    facts = (
        ("main SHA", str(main.get("latest_observed_main_sha", ""))),
        ("active PR", f"PR #{candidate.get('pr', '')}"),
        ("active PR head SHA", str(candidate.get("head_sha", ""))),
        ("integrated build", str(main.get("latest_integrated_app_build", ""))),
        ("version name", str(main.get("version_name", ""))),
    )
    for relative, content in markdown.items():
        path = docs / Path(relative).name
        for label, value in facts:
            if not value.strip() or value not in content:
                errors.append(
                    f"{relative}:{_line_of(path, '# Live')}: active checkpoint does not match "
                    f"agent-state {label} ({value or 'missing'})"
                )

    gradle_path = docs.parent / "AetherAI" / "app" / "build.gradle.kts"
    try:
        gradle = gradle_path.read_text(encoding="utf-8")
        code_match = re.search(r"\bversionCode\s*=\s*(\d+)", gradle)
        name_match = re.search(r'\bversionName\s*=\s*"([^"]+)"', gradle)
        if not code_match or int(code_match.group(1)) != main.get("version_code"):
            errors.append("AetherAI/app/build.gradle.kts: versionCode disagrees with agent-state main_checkpoint.version_code")
        if not name_match or name_match.group(1) != main.get("version_name"):
            errors.append("AetherAI/app/build.gradle.kts: versionName disagrees with agent-state main_checkpoint.version_name")
    except OSError as exc:
        errors.append(f"AetherAI/app/build.gradle.kts: cannot read app version metadata ({exc})")

    return errors


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--docs", type=Path, default=Path("docs"))
    parser.add_argument("--today", type=date.fromisoformat, help="UTC date override for deterministic tests")
    parser.add_argument("--max-age-days", type=int, default=3)
    args = parser.parse_args(argv)
    if args.max_age_days < 0:
        parser.error("--max-age-days must be non-negative")
    errors = violations(args.docs, today=args.today, max_age_days=args.max_age_days)
    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        print(f"docs freshness: {len(errors)} violation(s)", file=sys.stderr)
        return 1
    print("docs freshness: OK")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
