from pathlib import Path
import json
import re

root = Path(__file__).resolve().parents[1]
required = [
    "README.md",
    "settings.gradle.kts",
    "build.gradle.kts",
    "app/build.gradle.kts",
    "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/aaip3/lite/MainActivity.kt",
    "docs/ARCHITECTURE.md",
    "docs/SECURITY.md",
    "docs/API_MODE.md",
    "docs/MODEL_MANIFEST.json",
]
missing = [item for item in required if not (root / item).is_file()]
if missing:
    raise SystemExit("Missing files: " + ", ".join(missing))

json.loads((root / "docs/MODEL_MANIFEST.json").read_text(encoding="utf-8"))

secret_patterns = [
    re.compile(r"hf_[A-Za-z0-9]{20,}"),
    re.compile(r"gh[pousr]_[A-Za-z0-9_]{20,}"),
    re.compile(r"tvly-[A-Za-z0-9_-]{16,}"),
]
for path in root.rglob("*"):
    if not path.is_file() or ".git" in path.parts:
        continue
    text = path.read_text(encoding="utf-8", errors="ignore")
    for pattern in secret_patterns:
        if pattern.search(text):
            raise SystemExit(f"Potential secret found in {path.relative_to(root)}")

print("AAIP3LITE project structure and secret scan passed")
