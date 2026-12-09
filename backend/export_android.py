"""Export the fitted budget forest and venue inputs for the Android portfolio build."""
import gzip
import json
import struct
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile

import joblib
import pandas as pd

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets"


def export():
    ASSETS.mkdir(parents=True, exist_ok=True)
    with ZipFile(ROOT / "backend/models.zip") as archive:
        budget = joblib.load(BytesIO(archive.read("event_budget_pipeline.joblib")))
        venues = pd.read_csv(archive.open("indian_venues_clean.csv"))
    preprocess = budget.named_steps["preprocess"].named_transformers_
    categories = preprocess["categorical"].categories_[0]
    scaler = preprocess["numeric"].named_steps["scaler"]
    trees = budget.named_steps["model"].estimators_
    # Keep the gzip stream intact when Android packages the asset.
    with (ASSETS / "budget.forest").open("wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0) as output:
        output.write(struct.pack(">i", len(categories)))
        for category in categories:
            value = category.encode("ascii")
            output.write(struct.pack(">H", len(value)) + value)
        output.write(struct.pack(">ddi", scaler.mean_[0], scaler.scale_[0], len(trees)))
        for estimator in trees:
            tree = estimator.tree_
            output.write(struct.pack(">i", tree.node_count))
            for i, left in enumerate(tree.children_left):
                if left == -1:
                    output.write(struct.pack(">id", -1, tree.value[i, 0, 0]))
                else:
                    output.write(struct.pack(">idii", tree.feature[i], tree.threshold[i], left, tree.children_right[i]))
    columns = ["venue_name", "city_clean", "capacity_max_clean", "source_url"]
    (ASSETS / "venues.json").write_text(venues[columns].to_json(orient="records", force_ascii=False), encoding="utf-8")
    print(json.dumps(categories.tolist()))


if __name__ == "__main__":
    export()
