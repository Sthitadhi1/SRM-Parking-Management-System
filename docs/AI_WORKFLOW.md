# AI Workflow

The AI engine generates SRM-style parking logs with zone, hour, weekday, exam-day, event-day, and class-density signals. A RandomForest model predicts occupancy percentage. The backend also includes a deterministic recommendation policy so the demo remains useful if the AI engine is offline.

Signals supported:

- Parking logs and entry/exit timings
- Department and zone usage
- Hostel movement patterns
- Class, exam, and event density
- EV and faculty priority

Future production extension points:

- Replace simulated ANPR with YOLOv8 plate detection and EasyOCR/Tesseract extraction.
- Store model metrics and drift scores in `ai_predictions`.
- Schedule retraining from live `parking_logs` and `gate_events`.
