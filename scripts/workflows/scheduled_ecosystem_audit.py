"""
scheduled_ecosystem_audit.py — Periodic Ecosystem Health & Drift Check for Antigravity `schedule`.

Designed to run via `run_workflow` on a recurring cron (`schedule` tool with `IsDaemon: true`)
to catch rule cap (>24KB) regressions, platform domain leaks, or schema drift early.
"""

import json
from pathlib import Path

ws_root = Path(WORKSPACES[0])

phase("Ecosystem Health Audit")
audit_res = call_tool(
    "run_command",
    {
        "CommandLine": "python scripts/workflow.py audit --json --no-spokes",
        "WaitMsBeforeAsync": 10000,
        "toolSummary": "Run scheduled ecosystem audit",
    },
)

agents_md = ws_root / "AGENTS.md"
agents_bytes = agents_md.stat().st_size if agents_md.is_file() else 0

print(
    json.dumps(
        {
            "status": "COMPLETED",
            "agents_md_bytes": agents_bytes,
            "under_24kb_cap": agents_bytes <= 24576,
            "audit_output": audit_res,
        },
        indent=2,
    )
)
