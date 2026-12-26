#!/usr/bin/env python3
"""Safe read-only SQLite query tool for the Car4U cars database."""

from pathlib import Path
import json
import re
import sqlite3
import sys
from typing import Any

DEFAULT_DB_PATH = Path(__file__).resolve().parent / "cars.db"

FORBIDDEN_KEYWORDS = re.compile(
    r"\b(INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|REPLACE|ATTACH|DETACH|VACUUM|PRAGMA|REINDEX|BEGIN|COMMIT|ROLLBACK)\b",
    re.IGNORECASE,
)


def validate_readonly_sql(sql: str) -> str:
    """Validate that sql is a single read-only SELECT or WITH statement."""
    if not isinstance(sql, str):
        raise ValueError("SQL query must be a string")
    cleaned = sql.strip()
    # Strip trailing semicolon only; reject multi-statement queries.
    if cleaned.endswith(";"):
        cleaned = cleaned[:-1].strip()
    if not cleaned:
        raise ValueError("SQL query is empty")
    if ";" in cleaned:
        raise ValueError("Multiple SQL statements are not allowed")
    if "--" in cleaned or "/*" in cleaned or "*/" in cleaned:
        raise ValueError("SQL comments are not allowed")
    upper = cleaned.upper()
    if not (upper.startswith("SELECT ") or upper.startswith("WITH ")):
        raise ValueError("Only SELECT/WITH read-only queries are allowed")
    if FORBIDDEN_KEYWORDS.search(cleaned):
        raise ValueError("Forbidden SQL keyword detected")
    return cleaned


def run_readonly_query(sql: str, db_path: Path = DEFAULT_DB_PATH, max_rows: int = 50) -> dict[str, Any]:
    """Execute a validated read-only SQLite query and return a JSON-serializable dict."""
    safe_sql = validate_readonly_sql(sql)
    if not db_path.exists():
        raise FileNotFoundError(f"Database not found: {db_path}")

    uri = f"file:{db_path.resolve()}?mode=ro"
    conn = sqlite3.connect(uri, uri=True, timeout=5.0)
    try:
        conn.row_factory = sqlite3.Row
        cur = conn.execute(safe_sql)
        rows_raw = cur.fetchmany(max_rows)
        columns = [desc[0] for desc in cur.description] if cur.description else []
        rows = [dict(row) for row in rows_raw]
        return {
            "sql": safe_sql,
            "columns": columns,
            "rows": rows,
            "row_count": len(rows),
        }
    finally:
        conn.close()


def get_schema_summary(db_path: Path = DEFAULT_DB_PATH) -> str:
    """Return a concise text description of the cars table schema for the LLM prompt."""
    return (
        "Table: cars\n"
        "Columns:\n"
        "- id (INTEGER PRIMARY KEY)\n"
        "- brand (TEXT: Toyota, Hyundai, Kia, Tesla, Skoda)\n"
        "- name (TEXT, e.g. 'Toyota Corolla Hybrid')\n"
        "- price_ils (INTEGER, numeric price in NIS, e.g. 145000)\n"
        "- price_display (TEXT, e.g. '₪145,000')\n"
        "- fuel_type (TEXT, Hebrew: 'היברידי', 'פלאג-אין היברידי', 'חשמלי', 'בנזין', 'בנזין / דיזל')\n"
        "- horsepower (INTEGER or NULL)\n"
        "- range_km (INTEGER or NULL, electric range in km)\n"
        "- seats (INTEGER, 5 or 7)\n"
        "- body_type (TEXT, Hebrew: 'משפחתי', 'קרוסאובר', 'SUV עירוני', 'סדאן', 'עירוני', 'SUV משפחתי')\n"
        "- specs (TEXT, Hebrew summary)\n"
        "- description (TEXT, Hebrew description)\n"
    )


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python3 car_db_tool.py \"SELECT ...\"", file=sys.stderr)
        sys.exit(2)
    result = run_readonly_query(sys.argv[1])
    print(json.dumps(result, ensure_ascii=False, indent=2))
