"""Safe, predefined profiling helpers for offline migration analysis."""
from __future__ import annotations
from collections import Counter
from decimal import Decimal, InvalidOperation
from typing import Iterable

def profile_numeric(values: Iterable[object]) -> dict[str, object]:
    """Return deterministic numeric quality metrics without evaluating input."""
    parsed: list[Decimal] = []
    invalid = 0
    for value in values:
        if value is None or str(value).strip() == "":
            continue
        try:
            parsed.append(Decimal(str(value).strip().replace(",", ".")))
        except InvalidOperation:
            invalid += 1
    return {"valid": len(parsed), "invalid": invalid, "min": min(parsed) if parsed else None, "max": max(parsed) if parsed else None}

def profile_nulls(rows: Iterable[dict[str, object]]) -> dict[str, int]:
    counts: Counter[str] = Counter()
    for row in rows:
        counts.update(key for key, value in row.items() if value is None)
    return dict(counts)

