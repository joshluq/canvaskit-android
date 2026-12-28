#!/usr/bin/env python3
"""
pre_tool_hook.py - Antigravity PreToolUse lifecycle hook.
Validates machine-readable handoff payloads in handoffs/*.json against
canonical Draft-07 schemas BEFORE writing to disk, blocking invalid payloads
with actionable error feedback so the agent self-corrects immediately.
"""

import json
import re
import sys
import threading
from pathlib import Path
from typing import Optional

ROOT = Path(__file__).resolve().parent.parent.parent


def _read_stdin_json(timeout_sec: float = 0.5) -> dict:
    if sys.stdin is None or sys.stdin.isatty():
        return {}
    buf = []

    def _reader():
        try:
            buf.append(sys.stdin.read())
        except Exception:
            pass

    t = threading.Thread(target=_reader, daemon=True)
    t.start()
    t.join(timeout=timeout_sec)
    if buf and buf[0].strip():
        try:
            return json.loads(buf[0])
        except Exception:
            return {}
    return {}

FILENAME_SCHEMA_PREFIXES = [
    ("po_to_architect_", "po_to_architect_handoff"),
    ("architect_to_dev_", "architect_to_dev_handoff"),
    ("dev_to_architect_escalation_", "dev_to_architect_escalation"),
    ("dev_to_qa_", "dev_to_qa_handoff"),
    ("qa_verdict_", "qa_verdict_handoff"),
    ("deployment_", "deployment_handoff"),
]


def _resolve_schema_name(file_name: str, payload: dict) -> Optional[str]:
    explicit = payload.get("handoff_type")
    if isinstance(explicit, str) and explicit.strip():
        name = explicit.strip()
        return name if name.endswith("_handoff") or name.endswith("_escalation") else name
    for prefix, schema_stem in FILENAME_SCHEMA_PREFIXES:
        if file_name.startswith(prefix):
            return schema_stem
    return None


def _find_schema_file(schema_stem: str, workspace_root: Path) -> Optional[Path]:
    fname = schema_stem if schema_stem.endswith(".schema.json") else f"{schema_stem}.schema.json"
    candidates = [
        workspace_root / "core" / "schemas" / fname,
        workspace_root / "schemas" / fname,
        ROOT / "core" / "schemas" / fname,
        ROOT / "schemas" / fname,
    ]
    return next((c for c in candidates if c.is_file()), None)


SECRET_PATTERNS = [
    re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(r"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(r"\bghp_[A-Za-z0-9]{36}\b"),
    re.compile(r"\bsk-[A-Za-z0-9]{32,}\b"),
]


def _reconstruct_candidate_text(tool_name: str, args: dict, target_path: Path) -> Optional[str]:
    if tool_name == "write_file":
        if args.get("Append"):
            existing = target_path.read_text(encoding="utf-8") if target_path.is_file() else ""
            return existing + args.get("Content", "")
        return args.get("Content", "")

    if not target_path.is_file():
        return None

    candidate_text = target_path.read_text(encoding="utf-8")
    edits = args.get("Edits")
    if isinstance(edits, list) and edits:
        for edit_item in edits:
            if not isinstance(edit_item, dict):
                continue
            t_seq = edit_item.get("Target", "")
            r_seq = edit_item.get("Replacement", "")
            if t_seq and t_seq in candidate_text:
                candidate_text = candidate_text.replace(t_seq, r_seq)
        return candidate_text

    target_seq = args.get("Target", "")
    replacement_seq = args.get("Replacement", "")
    if not target_seq or target_seq not in candidate_text:
        return None
    return candidate_text.replace(target_seq, replacement_seq)


def _has_secret_leak(target_path: Path, candidate_text: str) -> Optional[str]:
    parts_lower = [pt.lower() for pt in target_path.parts]
    if any(skip in parts_lower for skip in ("tests", "docs")) or target_path.name.endswith(".schema.json"):
        return None
    for pat in SECRET_PATTERNS:
        if pat.search(candidate_text):
            return f"[Security Guard] Potential hardcoded secret detected before writing '{target_path.name}'."
    return None


def validate_handoff_write(tool_name: str, args: dict, workspace_root: Path) -> dict:
    target_path_str = args.get("Path", "")
    if not target_path_str or tool_name not in ("write_file", "edit_file"):
        return {"decision": "allow"}

    target_path = Path(target_path_str)
    candidate_text = _reconstruct_candidate_text(tool_name, args, target_path)
    if candidate_text is None:
        return {"decision": "allow"}

    secret_err = _has_secret_leak(target_path, candidate_text)
    if secret_err:
        return {"decision": "deny", "reason": secret_err}

    parts_lower = [pt.lower() for pt in target_path.parts]
    if "handoffs" not in parts_lower or target_path.suffix.lower() != ".json":
        return {"decision": "allow"}

    try:
        payload = json.loads(candidate_text)
    except Exception as err:
        return {
            "decision": "deny",
            "reason": f"[Handoff Validator Gate] Invalid JSON syntax in '{target_path.name}': {err}",
        }

    if not isinstance(payload, dict):
        return {
            "decision": "deny",
            "reason": f"[Handoff Validator Gate] Handoff payload in '{target_path.name}' must be a JSON object.",
        }

    schema_stem = _resolve_schema_name(target_path.name, payload)
    if not schema_stem:
        return {"decision": "allow"}

    schema_file = _find_schema_file(schema_stem, workspace_root)
    if not schema_file:
        return {"decision": "allow"}

    for root_cand in (workspace_root, ROOT):
        if str(root_cand) not in sys.path:
            sys.path.insert(0, str(root_cand))

    from scripts.schema_validator import validate_schema, ValidationError

    try:
        schema = json.loads(schema_file.read_text(encoding="utf-8"))
        validate_schema(payload, schema)
    except ValidationError as verr:
        return {
            "decision": "deny",
            "reason": (
                f"[Handoff Validator Gate] '{target_path.name}' failed Draft-07 validation "
                f"against '{schema_file.name}': {verr}"
            ),
        }

    return {"decision": "allow"}


def main():
    try:
        input_data = _read_stdin_json()

        cwd = input_data.get("cwd")
        ws_root = Path(cwd).resolve() if (cwd and Path(cwd).is_dir()) else ROOT
        tool_call = input_data.get("toolCall", {})
        result = validate_handoff_write(
            tool_call.get("name", ""),
            tool_call.get("args", {}) or {},
            ws_root,
        )
        print(json.dumps(result))
    except Exception:
        # Fail-open on unexpected infrastructure errors to avoid locking the session
        print(json.dumps({"decision": "allow"}))


if __name__ == "__main__":
    main()
