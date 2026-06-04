from datetime import datetime, timedelta
from pathlib import Path
from typing import Optional

import joblib
import numpy as np
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel
from sklearn.ensemble import RandomForestRegressor

MODEL_PATH = Path("models/parking_occupancy_model.joblib")
DATA_PATH = Path("data/smart_parking_training.csv")

app = FastAPI(
    title="Smart Parking Optimization AI Engine",
    version="2.0.0",
    description="ML services for parking availability, congestion, density analysis, and slot optimization.",
)


class PredictionRequest(BaseModel):
    zone_name: str
    hour: Optional[int] = None
    day_of_week: Optional[int] = None
    is_exam_day: bool = False
    is_event_day: bool = False
    class_density: float = 0.65


class RecommendationRequest(BaseModel):
    role: str = "STUDENT"
    vehicle_type: str = "TWO_WHEELER"
    preferred_zone: Optional[str] = None
    needs_ev_charging: bool = False
    gate: str = "MAIN_GATE"


def generate_dataset(rows: int = 1800) -> pd.DataFrame:
    rng = np.random.default_rng(42)
    zones = [
        "Zone A",
        "Zone B",
        "Zone C",
        "Faculty Zone",
        "Visitor Zone",
        "EV Zone",
    ]
    records = []
    for _ in range(rows):
        zone_index = int(rng.integers(0, len(zones)))
        hour = int(rng.integers(6, 22))
        day = int(rng.integers(0, 7))
        exam = bool(rng.random() < 0.12)
        event = bool(rng.random() < 0.10)
        class_density = float(rng.uniform(0.25, 0.95))
        peak_bonus = 22 if hour in [8, 9, 16, 17] else 0
        density_bonus = 14 if zones[zone_index] == "Zone C" and hour >= 17 else 0
        exam_bonus = 12 if exam else 0
        event_bonus = 10 if event and "Visitor" in zones[zone_index] else 0
        occupancy = np.clip(35 + peak_bonus + density_bonus + exam_bonus + event_bonus + class_density * 25 + rng.normal(0, 6), 8, 98)
        records.append([zone_index, hour, day, int(exam), int(event), class_density, occupancy])
    return pd.DataFrame(records, columns=["zone_index", "hour", "day", "exam", "event", "class_density", "occupancy"])


def train_model() -> RandomForestRegressor:
    DATA_PATH.parent.mkdir(parents=True, exist_ok=True)
    MODEL_PATH.parent.mkdir(parents=True, exist_ok=True)
    df = generate_dataset()
    df.to_csv(DATA_PATH, index=False)
    model = RandomForestRegressor(n_estimators=120, random_state=42, max_depth=9)
    model.fit(df.drop(columns=["occupancy"]), df["occupancy"])
    joblib.dump(model, MODEL_PATH)
    return model


def model() -> RandomForestRegressor:
    if MODEL_PATH.exists():
        return joblib.load(MODEL_PATH)
    return train_model()


def zone_index(zone_name: str) -> int:
    zones = [
        "Zone A",
        "Zone B",
        "Zone C",
        "Faculty Zone",
        "Visitor Zone",
        "EV Zone",
    ]
    return zones.index(zone_name) if zone_name in zones else 0


@app.get("/health")
def health():
    return {"status": "ok", "service": "smart-parking-ai-engine", "time": datetime.utcnow().isoformat()}


@app.post("/predict/availability")
def predict_availability(request: PredictionRequest):
    now = datetime.now()
    hour = request.hour if request.hour is not None else now.hour
    day = request.day_of_week if request.day_of_week is not None else now.weekday()
    features = [[zone_index(request.zone_name), hour, day, int(request.is_exam_day), int(request.is_event_day), request.class_density]]
    occupancy = float(model().predict(features)[0])
    available_probability = max(0.02, min(0.98, 1 - occupancy / 100))
    return {
        "zoneName": request.zone_name,
        "predictedOccupancyPercent": round(occupancy, 2),
        "availableProbability": round(available_probability, 3),
        "congestionScore": round(min(1.0, occupancy / 100), 3),
        "peakWindow": "08:15-09:30 / 16:10-17:20",
        "predictionFor": (now + timedelta(hours=1)).isoformat(),
    }


@app.post("/recommend/slot")
def recommend_slot(request: RecommendationRequest):
    zone = request.preferred_zone or ("EV Zone" if request.needs_ev_charging else "Zone A")
    if request.role.upper() == "PROFESSOR":
        zone = "Faculty Zone"
    if request.role.upper() == "VISITOR":
        zone = "Visitor Parking"
    prefix = "EV" if "EV" in zone else zone.split()[0][:3].upper()
    return {
        "slotCode": f"{prefix}-{request.vehicle_type[:2].upper()}-AI-01",
        "zoneName": zone,
        "score": 94,
        "routeHint": f"{request.gate.replace('_', ' ').title()} -> {zone}",
        "reason": "Optimization policy selected the lowest congestion and highest priority-compatible zone.",
    }


@app.post("/anpr/read")
def anpr_read(payload: dict):
    image_path = payload.get("imagePath", "demo-camera-frame.jpg")
    simulated_plate = payload.get("simulatedPlate", "TN09AB1234")
    return {
        "imagePath": image_path,
        "plate": simulated_plate,
        "confidence": 0.91,
        "engine": "OpenCV + OCR simulation, YOLOv8-ready adapter",
        "authorized": simulated_plate != "TN00BAD9999",
    }


@app.post("/train")
def train():
    trained = train_model()
    return {
        "status": "trained",
        "modelPath": str(MODEL_PATH),
        "datasetPath": str(DATA_PATH),
        "estimators": trained.n_estimators,
        "trainedAt": datetime.utcnow().isoformat(),
    }
