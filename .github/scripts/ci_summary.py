"""CI xatolarini job summary va annotatsiyalarga chiqaradi (loglarni ochmasdan ko'rish uchun)."""
import glob
import os
import re
import xml.etree.ElementTree as ET

lines = []
for log in sorted(glob.glob("ci-*.log")):
    text = open(log, encoding="utf-8", errors="replace").read().splitlines()
    picked = [l for l in text if re.match(r"^(e: |w: .*error)|FAILED|> Task .* FAILED", l)]
    m = [i for i, l in enumerate(text) if "What went wrong" in l]
    for i in m:
        picked += text[i:i + 25]
    lines.append(f"### {log}\n```\n" + "\n".join(picked[:200]) + "\n```")

failures = []
per_module = {}
for xml in glob.glob("**/build/test-results/**/*.xml", recursive=True):
    try:
        root = ET.parse(xml).getroot()
    except ET.ParseError:
        continue
    module = xml.split("/build/")[0]
    for case in root.iter("testcase"):
        per_module[module] = per_module.get(module, 0) + 1
        for f in list(case.findall("failure")) + list(case.findall("error")):
            msg = (f.get("message") or "")[:600]
            body = (f.text or "")[:1500]
            failures.append(f"{case.get('classname')}.{case.get('name')}: {msg}\n{body}")
if failures:
    lines.append("### Yiqilgan testlar\n```\n" + "\n\n".join(failures[:30]) + "\n```")

counts = "\n".join(f"| {m} | {n} |" for m, n in sorted(per_module.items()))
lines.insert(0, f"### Testlar: {sum(per_module.values())} ta\n| Modul | Testlar |\n| --- | --- |\n{counts}")
summary = "\n\n".join(lines)
path = os.environ.get("GITHUB_STEP_SUMMARY")
if path:
    with open(path, "a", encoding="utf-8") as fh:
        fh.write(summary + "\n")
blocks = []
for log in sorted(glob.glob("ci-*.log")):
    text = open(log, encoding="utf-8", errors="replace").read().splitlines()
    for i, l in enumerate(text):
        if "What went wrong" in l:
            blocks.append(log + ": " + "\n".join(text[i:i + 30]))
    blocks += [log + ": " + l for l in text if l.startswith("e: ")][:6]
for item in (failures[:4] + blocks)[:10]:
    print("::error::" + item.replace("%", "%25").replace("\r", "").replace("\n", "%0A")[:3000])
