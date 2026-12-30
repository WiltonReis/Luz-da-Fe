#!/usr/bin/env python3
"""Keeps each subagent inside its own folders.

Usage (from the agent frontmatter): guard-paths.py <backend|mobile|qa|review>

Edit/Write: blocked before they happen.
Bash: cannot be predicted, so files are fingerprinted before and after the
command and any change outside the agent's area is reported back to it.
"""
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile

TEST_DIRS = re.compile(r"^(backend/src/(test|integrationTest)|mobile/[^/]+/src/[^/]*Test)/")

# Production areas of each implementer. Test folders are always excluded.
AREAS = {
    "backend": ("backend/", "docs/api.md", "docs/database.md", "docs/privacy.md",
                "docs/decisions.md", "docs/architecture.md", "docs/adr/"),
    "mobile": ("mobile/", "docs/privacy.md", "docs/architecture.md"),
    "review": (),  # read only
}

RULES = {
    "backend": "backend-engineer não edita pastas de teste (isso é do qa-engineer) nem arquivos fora do backend e das docs dele.",
    "mobile": "mobile-engineer não edita pastas de teste (isso é do qa-engineer) nem arquivos fora de mobile/ e das docs dele.",
    "qa": "qa-engineer só edita pastas de teste (backend/src/test, backend/src/integrationTest, mobile/*/src/*Test).",
    "review": "este agente é somente leitura: não edita nenhum arquivo do projeto.",
}


def allowed(role, path):
    is_test = bool(TEST_DIRS.match(path))
    if role == "qa":
        return is_test
    return not is_test and path.startswith(AREAS[role])


def repo_root(cwd):
    for start in (cwd, os.environ.get("CLAUDE_PROJECT_DIR")):
        if not start:
            continue
        result = subprocess.run(["git", "-C", start, "rev-parse", "--show-toplevel"],
                                capture_output=True, text=True)
        if result.returncode == 0:
            return os.path.realpath(result.stdout.strip())
    raise RuntimeError("repository root not found")


def fingerprint(root):
    listing = subprocess.run(["git", "-C", root, "ls-files", "-z", "-co", "--exclude-standard"],
                             capture_output=True, check=True).stdout
    files = {}
    for name in listing.decode().split("\0"):
        full = os.path.join(root, name)
        if name and os.path.isfile(full):
            with open(full, "rb") as handle:
                files[name] = hashlib.sha1(handle.read()).hexdigest()
    return files


def block(message):
    print(message, file=sys.stderr)
    sys.exit(2)


def main():
    role = sys.argv[1]
    if role not in RULES:
        raise ValueError(f"unknown role: {role}")
    data = json.load(sys.stdin)
    root = repo_root(data.get("cwd"))
    event = data["hook_event_name"]

    if data["tool_name"] != "Bash":
        target = os.path.realpath(data["tool_input"]["file_path"])
        path = os.path.relpath(target, root)
        # Files outside the repository (scratchpad, temp) are not part of the rule.
        if not path.startswith("..") and not allowed(role, path):
            block(f"Bloqueado: {path}. {RULES[role]} Descreva no relatório o que precisa mudar.")
        return

    snapshot = os.path.join(tempfile.gettempdir(), f"guard-paths-{data['tool_use_id']}.json")
    if event == "PreToolUse":
        with open(snapshot, "w") as handle:
            json.dump(fingerprint(root), handle)
        return

    if not os.path.exists(snapshot):
        return
    with open(snapshot) as handle:
        before = json.load(handle)
    os.remove(snapshot)
    after = fingerprint(root)
    wrong = sorted(path for path in before.keys() | after.keys()
                   if before.get(path) != after.get(path) and not allowed(role, path))
    if wrong:
        block(f"Este comando alterou arquivos fora da sua área: {', '.join(wrong)}. {RULES[role]} "
              "Desfaça só o que o seu comando mudou (não use git checkout/restore/reset: há trabalho "
              "não commitado) e informe isso no relatório.")


if __name__ == "__main__":
    try:
        main()
    except Exception as error:  # fail closed: a broken guard must not let edits through
        block(f"guard-paths falhou: {error!r}")
