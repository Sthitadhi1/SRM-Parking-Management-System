# Smart Parking AI Engine

FastAPI microservice for future availability prediction, congestion scoring, density analysis, and slot recommendation.

Run:

```bash
pip install -r requirements.txt
python generate_dataset.py
python train.py
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Open API docs at `http://localhost:8000/docs`.
