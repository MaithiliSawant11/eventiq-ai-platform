import re
import numpy as np

def recommend_venues(venues, city, guests, max_per_plate=None, preferred_type=None, top_n=5):
    if not isinstance(city, str) or not city.strip():
        raise ValueError("City is required.")
    if guests is None or int(guests) <= 0:
        raise ValueError("Guest count must be greater than zero.")

    candidates = venues[
        venues['city_clean'].str.casefold().eq(city.strip().casefold())
    ].copy()

    # Capacity constraint: keep unknown capacities as candidates but rank them lower.
    known_capacity = candidates['capacity_max_clean'].notna()
    candidates = candidates[
        (~known_capacity) | (candidates['capacity_max_clean'] >= int(guests))
    ].copy()

    if candidates.empty:
        return candidates

    # Capacity score: best when capacity is reasonably close to guest count.
    cap = candidates['capacity_max_clean']
    candidates['capacity_score'] = np.where(
        cap.notna(),
        np.clip(1 - (cap - guests).abs() / np.maximum(cap, guests), 0, 1),
        0.25
    )

    if preferred_type:
        candidates['type_score'] = candidates['venue_type_clean'].str.contains(
            re.escape(preferred_type), case=False, na=False
        ).astype(float)
    else:
        candidates['type_score'] = 0.5

    if max_per_plate is not None and float(max_per_plate) > 0:
        price = candidates['per_plate_estimate_inr']
        candidates['budget_score'] = np.where(
            price.notna(),
            np.clip(1 - np.maximum(price - float(max_per_plate), 0) /
                    float(max_per_plate), 0, 1),
            0.35
        )
    else:
        candidates['budget_score'] = 0.5

    candidates['match_score'] = (
        0.50*candidates['capacity_score'] +
        0.25*candidates['type_score'] +
        0.25*candidates['budget_score']
    )
    candidates['match_percent'] = (100*candidates['match_score']).round().astype(int)
    return candidates.sort_values('match_score', ascending=False).head(top_n)

