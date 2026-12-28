import json
import sys
import tempfile
import unittest
from pathlib import Path

ROOT_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT_DIR / "scripts"))

import build_plugins
import workflow
from hooks import pre_tool_hook
import schema_validator


class TestAntigravityUpgrades(unittest.TestCase):
    def test_models_routing_dec_2026_fields(self):
        po = workflow.get_model_routing_for_stage("po")
        dev = workflow.get_model_routing_for_stage("dev")
        worker = workflow.get_model_routing_for_stage("worker")

        self.assertEqual(po["agy_model_tier"], "pro")
        self.assertEqual(po["agy_native_model"], "Gemini Neon (Medium)")
        self.assertEqual(dev["agy_model_tier"], "flash")
        self.assertEqual(dev["agy_native_model"], "Gemini Helium (High)")
        self.assertEqual(dev["orchestrator_pair"], "Orchestrator (Neon)")
        self.assertEqual(worker["agy_model_tier"], "flash_lite")
        self.assertEqual(worker["agy_native_model"], "Gemini Helium (Low)")

    def test_build_plugins_1_1_0_bundles(self):
        with tempfile.TemporaryDirectory() as tmp:
            out_dir = Path(tmp) / "plugins"
            built = build_plugins.build_all_plugins(out_dir, install_global=False)
            names = sorted(p.name for p in built)
            self.assertEqual(
                names,
                [
                    "ecosystem-core",
                    "ecosystem-pack-android",
                    "ecosystem-pack-backend",
                    "ecosystem-pack-web",
                ],
            )
            core_dir = out_dir / "ecosystem-core"
            self.assertTrue((core_dir / "plugin.json").is_file())
            self.assertTrue((core_dir / "hooks.json").is_file())
            self.assertTrue((core_dir / "rules" / "AGENTS.md").is_file())
            manifest = json.loads((core_dir / "plugin.json").read_text(encoding="utf-8"))
            self.assertEqual(manifest["name"], "ecosystem-core")

    def test_hitl_card_generation(self):
        with tempfile.TemporaryDirectory() as tmp:
            out_html = Path(tmp) / "HITL-REVIEW.html"
            result_path = workflow.cmd_workflow_hitl_card("FEAT-999", str(out_html))
            self.assertTrue(result_path.is_file())
            html_text = result_path.read_text(encoding="utf-8")
            self.assertIn("FEAT-999", html_text)
            self.assertIn("HITL", html_text)

    def test_security_reviewer_and_blast_radius(self):
        cfg = workflow.load_models_config()
        sec_role = cfg["roles"]["security_code_reviewer"]
        self.assertEqual(sec_role["subagent_type"], "security-code-reviewer")
        self.assertEqual(sec_role["agy_native_model"], "Gemini Neon (High)")

        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            change_dir = root / "openspec" / "changes" / "FEAT-CROSS"
            change_dir.mkdir(parents=True)
            (change_dir / "design.md").write_text(
                "Implement Supabase RLS migration and Jetpack Compose ViewModel.",
                encoding="utf-8",
            )
            blast = workflow.detect_blast_radius("FEAT-CROSS", root_dir=root)
            self.assertTrue(blast["cross_platform"])
            self.assertEqual(blast["recommended_orchestrator"], "/swarm")
            self.assertIn("android", blast["impacted_platforms"])
            self.assertIn("backend", blast["impacted_platforms"])

            single_dir = root / "openspec" / "changes" / "FEAT-WEB"
            single_dir.mkdir(parents=True)
            (single_dir / "design.md").write_text("Add Astro SSG landing page with Tailwind.", encoding="utf-8")
            blast_web = workflow.detect_blast_radius("FEAT-WEB", root_dir=root)
            self.assertFalse(blast_web["cross_platform"])
            self.assertEqual(blast_web["recommended_orchestrator"], "run_workflow")

    def test_pre_tool_hook_edits_array_and_secret_guard(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            handoffs = root / "handoffs"
            handoffs.mkdir()
            target_file = handoffs / "dev_to_qa_FEAT-100.json"
            target_file.write_text('{"handoff_id": "HANDOFF-DEV-QA-100"}', encoding="utf-8")

            # Editing via Edits[] that leaves payload schema-invalid must be denied
            res_invalid = pre_tool_hook.validate_handoff_write(
                "edit_file",
                {
                    "Path": str(target_file),
                    "Edits": [{"Target": "HANDOFF-DEV-QA-100", "Replacement": "BAD"}],
                },
                ROOT_DIR,
            )
            self.assertEqual(res_invalid["decision"], "deny")

            # Secret leak guard blocks hardcoded keys in source files
            src_file = root / "app.py"
            res_secret = pre_tool_hook.validate_handoff_write(
                "write_file",
                {
                    "Path": str(src_file),
                    "Content": "TOKEN = 'ghp_123456789012345678901234567890123456'\n",
                },
                ROOT_DIR,
            )
            self.assertEqual(res_secret["decision"], "deny")

    def test_dev_to_qa_schema_accepts_security_and_swarm(self):
        schema_path = ROOT_DIR / "core" / "schemas" / "dev_to_qa_handoff.schema.json"
        schema = json.loads(schema_path.read_text(encoding="utf-8"))
        payload = {
            "handoff_id": "HANDOFF-DEV-QA-100",
            "schema_version": "1.0.0",
            "timestamp": "2026-12-27T21:00:00Z",
            "sender": {"role": "Senior Developer", "agent_id": "dev-1"},
            "recipient": {"role": "QA Engineer", "agent_id": "qa-1"},
            "feature_id": "FEAT-100",
            "architect_handoff_ref": "HANDOFF-ARCH-DEV-100",
            "remediation_cycle": 0,
            "implementation_manifest": {"module": "app"},
            "code_changes": [{"file_path": "app/Main.kt", "action": "MODIFIED", "language": "kotlin", "line_count": 42}],
            "developer_test_summary": {
                "unit_tests_run": 3,
                "unit_tests_passed": 3,
                "unit_tests_failed": 0,
                "test_frameworks_used": ["JUnit5"],
                "test_files": ["app/MainTest.kt"],
            },
            "lint_and_sanity": {"compilation_clean": True},
            "security_review": {
                "status": "PASS",
                "reviewer": "security-code-reviewer",
                "findings_count": 0,
                "summary": "No OWASP or secret issues found.",
            },
            "swarm_metadata": {
                "worktree_branch": "swarm/feat-100-android",
                "swarm_worker_id": "android-dev",
            },
        }
        schema_validator.validate_schema(payload, schema)


if __name__ == "__main__":
    unittest.main()
