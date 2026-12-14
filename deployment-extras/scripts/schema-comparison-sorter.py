#!/usr/bin/env python3


"""
schema-comparison-sorter.py

Sort a schema file lexicographically and sort CREATE TABLE fields.
The output name is the input name with ``.sorted`` appended. For example:
python sort_schema.py schema-3.1.sql --> writes schema-3.1.sql.sorted

This script is useful when comparing two schema generation files. It sorts
the lines and sorts the fields in the create table statements making it easier
to view changes in a diff.  The sorted files should NOT be exeuted.
"""

from __future__ import annotations
import argparse
import re
from pathlib import Path


CREATE_TABLE_RE = re.compile(r"^\s*create\s+table\b", re.IGNORECASE)
WARNING_HEADER = [
    "-- WARNING: Do not use this sorted file as an executable database schema.",
    "-- Line order and CREATE TABLE field order were modified to optimize comparison."
]


def split_top_level(text: str) -> list[str]:
    """Split on commas outside nested parentheses and quoted strings."""
    fields: list[str] = []
    start = 0
    depth = 0
    quote: str | None = None
    index = 0

    while index < len(text):
        character = text[index]

        if quote is not None:
            if character == quote:
                # SQL escapes a quote by doubling it.
                if index + 1 < len(text) and text[index + 1] == quote:
                    index += 2
                    continue
                quote = None
        elif character in ("'", '"'):
            quote = character
        elif character == "(":
            depth += 1
        elif character == ")":
            depth -= 1
        elif character == "," and depth == 0:
            fields.append(text[start:index].strip())
            start = index + 1

        index += 1

    fields.append(text[start:].strip())
    return fields


def matching_parenthesis(text: str, opening: int) -> int:
    """Return the closing parenthesis matching ``opening``."""
    depth = 0
    quote: str | None = None
    index = opening

    while index < len(text):
        character = text[index]

        if quote is not None:
            if character == quote:
                if index + 1 < len(text) and text[index + 1] == quote:
                    index += 2
                    continue
                quote = None
        elif character in ("'", '"'):
            quote = character
        elif character == "(":
            depth += 1
        elif character == ")":
            depth -= 1
            if depth == 0:
                return index

        index += 1

    raise ValueError("CREATE TABLE statement has an unmatched parenthesis")


def sort_create_table_fields(line: str) -> str:
    """Sort fields in a CREATE TABLE line by field/definition name."""
    if not CREATE_TABLE_RE.match(line):
        return line

    opening = line.find("(")
    if opening == -1:
        return line

    closing = matching_parenthesis(line, opening)
    fields = split_top_level(line[opening + 1 : closing])
    fields.sort(key=lambda field: field.split(None, 1)[0].lower())

    return line[: opening + 1] + ", ".join(fields) + line[closing:]


def transform(input_path: Path) -> Path:
    """Transform ``input_path`` and return the output path."""
    lines = input_path.read_text().splitlines()
    lines.sort()
    transformed_lines = [sort_create_table_fields(line) for line in lines]
    transformed_lines.sort()
    output_path = Path(str(input_path) + ".sorted")
    output_path.write_text("\n".join(WARNING_HEADER + ["\n\n-- " + str(output_path) + "\n\n"] +  transformed_lines) + "\n")
    return output_path

def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("input_file", type=Path)
    args = parser.parse_args()
    output_path = transform(args.input_file)
    print(output_path)

if __name__ == "__main__":
    main()
