# Architecture

## Layers

- `app`: Compose navigation and screens.
- `domain`: pure deterministic calculations (offline, unit-testable).
- `camera`: CameraX preview and future image capture/analyzer pipeline.
- `recognition`: planned on-device ML Kit/TFLite detector adapter.
- `measurement`: planned ARCore session, hit testing, depth confidence and calibration.
- `bluetooth`: paired device discovery and ELM327 SPP transport; vendor-specific laser meter adapters are separate.
- `ai`: HTTPS Gemini gateway. Secrets stay on backend.
- `data`: planned Room entities/DAO/repositories for durable measurement/project history.

## Measurement policy

Every result carries a method and confidence: `AR_DEPTH`, `AR_PLANE`, `LASER_BLUETOOTH`, `MANUAL_SCALE`, or `MANUAL_INPUT`. Never label a manual/photo estimate as a precise physical measurement. Show uncertainty and ask for calibration when scale/depth is missing.

## AI policy

Gemini may explain, classify, summarize a drawing and propose checks. Deterministic formulas run locally and remain the source of numeric results. Safety-critical outputs (electrical sizing, PV design, vehicle repair, welding) are advisory and require standards/source references and qualified verification.

## Roadmap modules

1. Room database + durable history and project folders.
2. ARCore session, plane hit-tests, point-to-point distance, area polygon, Depth API availability and confidence.
3. CameraX ImageAnalysis + ML Kit object detection; custom TFLite model for trade-specific objects.
4. Laser meter protocol adapters after device model is known.
5. OBD-II connection UI, adapter compatibility checks, supported PIDs and DTC decoding.
6. Gemini image upload and drawing analysis via protected backend.
7. Trade calculators: electrical, plumbing, HVAC, automotive, woodworking, welding, tiling, painting, doors, PV and roofing.
