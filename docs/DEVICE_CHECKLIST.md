# TECNO CI8n device verification checklist

Run these checks on the actual phone before promising AR features:

- [ ] Android version and API level (`Settings > About phone`).
- [ ] Google Play Store present and Play Services updated.
- [ ] Install/update Google Play Services for AR if Play Store offers it.
- [ ] ARCore runtime availability check returns supported.
- [ ] Depth API reports supported separately.
- [ ] Camera permission and CameraX preview work.
- [ ] Motion sensors available and stable tracking indoors.
- [ ] Bluetooth Classic pairing works with chosen ELM327.
- [ ] BLE scan works with the exact laser meter model.
- [ ] Compare 1 m, 2 m and room measurements against a certified tape/laser meter.

Do not infer device support from the marketing name alone. Record `ro.product.device`, Android build and exact model identifier when diagnosing ARCore certification.
