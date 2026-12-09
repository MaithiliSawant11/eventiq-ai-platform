from io import BytesIO
from pathlib import Path
from zipfile import ZipFile

import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel, Field
from .ranking import recommend_venues

app = FastAPI(title="EventIQ")
with ZipFile(Path(__file__).with_name("models.zip")) as archive:
    budget = joblib.load(BytesIO(archive.read("event_budget_pipeline.joblib")))
    success = joblib.load(BytesIO(archive.read("event_success_pipeline.joblib")))
    venues = pd.read_csv(archive.open("indian_venues_clean.csv"))

class Event(BaseModel):
    event_type: str = Field(min_length=1, max_length=120)
    attendees: int = Field(gt=0, le=1000000)

class Outcome(Event):
    expenses: float = Field(ge=0, allow_inf_nan=False)

class VenueQuery(BaseModel):
    city: str = Field(min_length=1)
    guests: int = Field(gt=0)
    preferred_type: str | None = None
    max_per_plate_inr: float | None = Field(default=None, gt=0)
    top_n: int = Field(default=5, ge=1, le=50)

@app.get("/health")
def health():
    return {"status": "ready"}

@app.post("/predict/budget")
def estimate(event: Event):
    row = pd.DataFrame([{"Event Type": event.event_type, "Attendees": event.attendees}])
    return {"estimate_inr": round(float(budget.predict(row)[0]))}

@app.post("/predict/success")
def classify(event: Outcome):
    row = pd.DataFrame([{"Event Type": event.event_type, "Attendees": event.attendees, "Expenses": event.expenses}])
    return {"experimental_class": int(success.predict(row)[0])}

@app.post("/recommend/venues")
def shortlist(query: VenueQuery):
    matches = recommend_venues(venues, query.city, query.guests, query.max_per_plate_inr, query.preferred_type, query.top_n)
    columns = ["venue_name", "capacity_max_clean", "source_url"]
    return {"venues": matches[columns].to_dict("records")}
