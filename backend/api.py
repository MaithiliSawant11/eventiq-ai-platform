from os import getenv
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile

import joblib
import pandas as pd
from fastapi import Depends, FastAPI, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from google.auth.transport.requests import Request
from google.oauth2.id_token import verify_firebase_token
from pydantic import BaseModel, Field
from .ranking import recommend_venues

app = FastAPI(title="EventIQ")
with ZipFile(Path(__file__).with_name("models.zip")) as archive:
    budget = joblib.load(BytesIO(archive.read("event_budget_pipeline.joblib")))
    success = joblib.load(BytesIO(archive.read("event_success_pipeline.joblib")))
    venues = pd.read_csv(archive.open("indian_venues_clean.csv"))

bearer = HTTPBearer(auto_error=False)


def require_verified_account(credentials: HTTPAuthorizationCredentials | None = Depends(bearer)):
    if credentials is None:
        raise HTTPException(401, "Sign in required", headers={"WWW-Authenticate": "Bearer"})
    project = getenv("FIREBASE_PROJECT_ID")
    if not project:
        raise HTTPException(503, "Account verification is not configured")
    try:
        claims = verify_firebase_token(credentials.credentials, Request(), audience=project)
    except (ValueError, TypeError):
        raise HTTPException(401, "Invalid session", headers={"WWW-Authenticate": "Bearer"}) from None
    if claims.get("iss") != f"https://securetoken.google.com/{project}" or not claims.get("sub"):
        raise HTTPException(401, "Invalid session")
    if claims.get("email_verified") is not True:
        raise HTTPException(403, "Verify your email first")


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

@app.post("/predict/budget", dependencies=[Depends(require_verified_account)])
def estimate(event: Event):
    row = pd.DataFrame([{"Event Type": event.event_type, "Attendees": event.attendees}])
    return {"estimate_inr": round(float(budget.predict(row)[0]))}

@app.post("/predict/success", dependencies=[Depends(require_verified_account)])
def classify(event: Outcome):
    row = pd.DataFrame([{"Event Type": event.event_type, "Attendees": event.attendees, "Expenses": event.expenses}])
    return {"experimental_class": int(success.predict(row)[0])}

@app.post("/recommend/venues", dependencies=[Depends(require_verified_account)])
def shortlist(query: VenueQuery):
    matches = recommend_venues(venues, query.city, query.guests, query.max_per_plate_inr, query.preferred_type, query.top_n)
    columns = ["venue_name", "capacity_max_clean", "source_url"]
    return {"venues": matches[columns].to_dict("records")}
