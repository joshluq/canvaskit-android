#!/usr/bin/env python3
"""
build_plugins.py — Packages core/ and packs/ into Antigravity Agent Plugins 1.1.0 bundles.

Produces self-contained plugin directories (plugin.json, hooks.json, rules/AGENTS.md,
agents/, skills/) under `dist/plugins/` without duplicating source files in git.

Usage:
    python scripts/build_plugins.py [--output dist/plugins] [--install]
"""

import argparse
import json
import shutil
from pathlib import Path
from typing import Dict, List

ROOT_DIR = Path(__file__).resolve().parent.parent

PACK_SKILL_PREFIXES: Dict[str, List[str]] = {
    "android": ["android-"],
    "backend": ["supabase-"],
    "web": ["web-", "legal-"],
}


def _copy_dir_contents(src: Path, dst: Path) -> int:
    if not src.is_dir():
        return 0
    dst.mkdir(parents=True, exist_ok=True)
    count = 0
    for item in src.iterdir():
        target = dst / item.name
        if item.is_dir():
            shutil.copytree(item, target, dirs_exist_ok=True)
            count += 1
        elif item.is_file():
            shutil.copy2(item, target)
            count += 1
    return count


def _is_platform_skill(skill_name: str) -> bool:
    return any(
        skill_name.startswith(prefix)
        for prefixes in PACK_SKILL_PREFIXES.values()
        for prefix in prefixes
    )


def build_core_plugin(out_root: Path) -> Path:
    """Builds the `ecosystem-core` Antigravity Plugin 1.1.0 bundle."""
    plugin_dir = out_root / "ecosystem-core"
    if plugin_dir.exists():
        shutil.rmtree(plugin_dir)
    plugin_dir.mkdir(parents=True, exist_ok=True)

    manifest = {
        "name": "ecosystem-core",
        "displayName": "Agentic Ecosystem — Core SDD",
        "version": "3.1.0",
        "description": (
            "Universal SDD 2-stage lifecycle, Draft-07 handoff gates, FinOps model routing "
            "(Carbon/Neon/Helium), and core PO/Solutions Architect subagents."
        ),
        "suggestedPrompts": [
            "Refina <TICKET> siguiendo SDD Stage 1",
            "Ejecuta una auditoría de ecosistema con /ecosystem-optimizer",
        ],
    }
    (plugin_dir / "plugin.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")

    hooks_src = ROOT_DIR / ".agents" / "hooks.json"
    if hooks_src.is_file():
        shutil.copy2(hooks_src, plugin_dir / "hooks.json")

    rules_dir = plugin_dir / "rules"
    rules_dir.mkdir(parents=True, exist_ok=True)
    shutil.copy2(ROOT_DIR / "AGENTS.md", rules_dir / "AGENTS.md")

    _copy_dir_contents(ROOT_DIR / ".agents" / "agents", plugin_dir / "agents")

    skills_src = ROOT_DIR / ".agents" / "skills"
    if skills_src.is_dir():
        skills_dst = plugin_dir / "skills"
        skills_dst.mkdir(parents=True, exist_ok=True)
        for skill_dir in skills_src.iterdir():
            if skill_dir.is_dir() and not _is_platform_skill(skill_dir.name):
                shutil.copytree(skill_dir, skills_dst / skill_dir.name, dirs_exist_ok=True)

    return plugin_dir


def build_pack_plugin(pack_name: str, out_root: Path) -> Path:
    """Builds a platform pack plugin (`ecosystem-pack-<name>`)."""
    pack_src = ROOT_DIR / "packs" / pack_name
    if not pack_src.is_dir():
        raise FileNotFoundError(f"Pack not found: {pack_src}")

    plugin_dir = out_root / f"ecosystem-pack-{pack_name}"
    if plugin_dir.exists():
        shutil.rmtree(plugin_dir)
    plugin_dir.mkdir(parents=True, exist_ok=True)

    plugin_json = pack_src / "plugin.json"
    if plugin_json.is_file():
        shutil.copy2(plugin_json, plugin_dir / "plugin.json")

    agents_md = pack_src / "AGENTS.md"
    if agents_md.is_file():
        rules_dir = plugin_dir / "rules"
        rules_dir.mkdir(parents=True, exist_ok=True)
        shutil.copy2(agents_md, rules_dir / "AGENTS.md")

    _copy_dir_contents(pack_src / "agents", plugin_dir / "agents")

    prefixes = PACK_SKILL_PREFIXES.get(pack_name, [])
    skills_src = ROOT_DIR / ".agents" / "skills"
    if skills_src.is_dir() and prefixes:
        skills_dst = plugin_dir / "skills"
        skills_dst.mkdir(parents=True, exist_ok=True)
        for skill_dir in skills_src.iterdir():
            if skill_dir.is_dir() and any(skill_dir.name.startswith(p) for p in prefixes):
                shutil.copytree(skill_dir, skills_dst / skill_dir.name, dirs_exist_ok=True)

    return plugin_dir


def build_all_plugins(out_root: Path, install_global: bool = False) -> List[Path]:
    built = [build_core_plugin(out_root)]
    for pack in ("android", "backend", "web"):
        if (ROOT_DIR / "packs" / pack).is_dir():
            built.append(build_pack_plugin(pack, out_root))

    if install_global:
        global_plugins = Path.home() / ".gemini" / "config" / "plugins"
        global_plugins.mkdir(parents=True, exist_ok=True)
        for plugin_path in built:
            shutil.copytree(plugin_path, global_plugins / plugin_path.name, dirs_exist_ok=True)

    return built


def main() -> int:
    parser = argparse.ArgumentParser(description="Build Antigravity Agent Plugins 1.1.0 bundles.")
    parser.add_argument("--output", default=str(ROOT_DIR / "dist" / "plugins"), help="Output directory")
    parser.add_argument("--install", action="store_true", help="Also install into ~/.gemini/config/plugins/")
    args = parser.parse_args()

    out_root = Path(args.output).resolve()
    built = build_all_plugins(out_root, install_global=args.install)
    print(f"Built {len(built)} Antigravity Plugin 1.1.0 bundles in {out_root}:")
    for p in built:
        print(f"  - {p.name}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
