from decimal import Decimal
from transform_profile import profile_nulls, profile_numeric

def test_numeric_profile_tracks_invalid_values():
    assert profile_numeric(["1,5", "bad", None, 2]) == {"valid": 2, "invalid": 1, "min": Decimal("1.5"), "max": Decimal("2")}

def test_null_profile():
    assert profile_nulls([{"a": None, "b": 1}, {"a": None, "b": None}]) == {"a": 2, "b": 1}

