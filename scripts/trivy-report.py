import csv
import html
import json
import sys
from collections import Counter
from pathlib import Path

if len(sys.argv) != 3:
    print("Usage: trivy-report.py input.json output-prefix")
    sys.exit(2)

input_path = Path(sys.argv[1])
output_prefix = Path(sys.argv[2])

if not input_path.exists():
    print(f"Report not found: {input_path}")
    sys.exit(1)

with input_path.open(encoding="utf-8") as file:
    report = json.load(file)

rows = []

for result in report.get("Results", []):
    for vulnerability in result.get("Vulnerabilities") or []:
        rows.append({
            "Vulnerability ID": vulnerability.get("VulnerabilityID", ""),
            "Package": vulnerability.get("PkgName", ""),
            "Installed version": vulnerability.get("InstalledVersion", ""),
            "Fixed version": vulnerability.get("FixedVersion", ""),
            "Severity": vulnerability.get("Severity", ""),
            "Title": vulnerability.get("Title", ""),
            "Target": result.get("Target", ""),
            "Class": result.get("Class", ""),
            "Type": result.get("Type", ""),
            "URL": vulnerability.get("PrimaryURL", ""),
        })

fields = [
    "Vulnerability ID",
    "Package",
    "Installed version",
    "Fixed version",
    "Severity",
    "Title",
    "Target",
    "Class",
    "Type",
    "URL",
]

csv_path = output_prefix.with_suffix(".csv")

with csv_path.open("w", newline="", encoding="utf-8-sig") as file:
    writer = csv.DictWriter(file, fieldnames=fields)
    writer.writeheader()
    writer.writerows(rows)

counts = Counter(row["Severity"] for row in rows)

html_path = output_prefix.with_suffix(".html")

with html_path.open("w", encoding="utf-8") as file:
    file.write("""<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="UTF-8">
<title>Trivy vulnerability report</title>
<style>
body { font-family: Arial, sans-serif; margin: 30px; }
table { border-collapse: collapse; width: 100%; font-size: 13px; }
th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
th { background: #eee; }
tr:nth-child(even) { background: #f7f7f7; }
</style>
</head>
<body>
<h1>Trivy vulnerability report</h1>
""")

    file.write(f"<p>Всего обнаружено уязвимостей: {len(rows)}</p>")
    file.write("<p>Распределение по уровням: ")
    file.write(", ".join(
        f"{html.escape(severity)}: {count}"
        for severity, count in sorted(counts.items())
    ))
    file.write("</p>")

    file.write("<table><thead><tr>")
    for field in fields:
        file.write(f"<th>{html.escape(field)}</th>")
    file.write("</tr></thead><tbody>")

    for row in rows:
        file.write("<tr>")
        for field in fields:
            value = html.escape(str(row[field]))
            if field == "URL" and value:
                file.write(f'<td><a href="{value}">Ссылка</a></td>')
            else:
                file.write(f"<td>{value}</td>")
        file.write("</tr>")

    file.write("</tbody></table></body></html>")

print(f"CSV report: {csv_path}")
print(f"HTML report: {html_path}")
print(f"Total vulnerabilities: {len(rows)}")
print(f"Severity counts: {dict(counts)}")
