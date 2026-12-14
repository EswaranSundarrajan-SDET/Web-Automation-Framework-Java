"""Validate the published trees, Java packages, test runner names and local links."""
from pathlib import Path
import re


def tree(root, paths):
    entries = {}
    for path in sorted(paths):
        node = entries
        for part in path.parts:
            node = node.setdefault(part, {})
    lines = [root]

    def draw(nodes, prefix=""):
        for index, (part, children) in enumerate(nodes.items()):
            last = index == len(nodes) - 1
            lines.append(prefix + ("└── " if last else "├── ") + part)
            draw(children, prefix + ("    " if last else "│   "))

    draw(entries)
    return "\n".join(lines)


guide = Path("AUTOMATION_FRAMEWORK.md").read_text(encoding="utf-8")
sources = []
for source_set in ("main", "test"):
    java = Path("src", source_set, "java")
    for file in java.rglob("*.java"):
        package = ".".join(file.parent.relative_to(java).parts)
        if f"package {package};" not in file.read_text(encoding="utf-8"):
            raise SystemExit(f"Wrong Java package in {file}")
        sources.append(file.relative_to(java / "com/automation"))
resources = Path("src/test/resources")
paths = [p.relative_to(resources) for p in resources.rglob("*") if p.is_file()]
for block in (tree("com.automation", sources), tree("src/test/resources", paths)):
    if f"```text\n{block}\n```" not in guide:
        raise SystemExit(f"Update the documented tree to match the repository\n{block}")

names = {path.stem for path in sources}
for document in ("README.md", "AUTOMATION_FRAMEWORK.md", "ACCEPTANCE.md", "docs/review/README.md"):
    file = Path(document)
    text = file.read_text(encoding="utf-8")
    for link in re.findall(r"\]\(([^)]+)\)", text):
        if not link.startswith(("https://", "http://", "#")) and not (file.parent / link.split("#")[0]).exists():
            raise SystemExit(f"Invalid link in {document} to {link}")
    for runners in re.findall(r"-Dtest=([A-Za-z0-9_,]+)", text):
        for name in runners.split(","):
            if name not in names:
                raise SystemExit(f"Unknown test class {name} in {document}")
print(f"Verified {len(sources)} Java paths, {len(paths)} resources, test names and local links.")
