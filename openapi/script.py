#!/usr/bin/env python3

import re
import shutil

INPUT = "Inventree-511.yaml"
BACKUP = INPUT + ".bak"

# backup
shutil.copy(INPUT, BACKUP)

with open(INPUT, "r", encoding="utf-8") as f:
    lines = f.readlines()


# Trova gli enum
enum_names = set()

in_schemas = False
current_schema = None
schema_indent = None

for i, line in enumerate(lines):
    if line.startswith("components:"):
        in_schemas = True

    if in_schemas:
        m = re.match(r"^    ([A-Za-z0-9_]+):\s*$", line)
        if m:
            current_schema = m.group(1)

        if current_schema and re.match(r"^\s+enum:\s*$", line):
            enum_names.add(current_schema)


print("Enum trovati:")
for e in sorted(enum_names):
    print(" -", e)


# Rimuove allOf verso enum
out = []
i = 0
changes = 0

while i < len(lines):

    line = lines[i]

    # cerca allOf
    if re.match(r"^\s+allOf:\s*$", line):

        indent = len(line) - len(line.lstrip())

        # controlla i prossimi elementi
        block = lines[i:i+10]

        ref_match = None

        for b in block:
            m = re.search(
                r"\$ref:\s*['\"]?#/components/schemas/([^'\"]+)",
                b
            )
            if m:
                ref_match = m.group(1)
                break

        if ref_match in enum_names:

            print("Rimosso allOf enum:", ref_match)
            changes += 1

            # salta:
            # allOf:
            #   - $ref enum
            #   -
            # mantiene il resto del blocco
            i += 1

            while i < len(lines):
                if re.match(r"^\s*-\s+\$ref:", lines[i]):
                    i += 1
                    continue

                if re.match(r"^\s*-\s*$", lines[i]):
                    i += 1
                    continue

                break

            continue

    out.append(line)
    i += 1


with open(INPUT, "w", encoding="utf-8") as f:
    f.writelines(out)

print()
print("Modifiche:", changes)
print("Backup creato:", BACKUP)