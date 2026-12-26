# Gemini HTTPS proxy contract

Deploy a Worker with a secret named `GEMINI_API_KEY`. The Android app posts `{ "prompt": "...", "app": "USTAKA_TOOLBOX" }` and expects `{ "answer": "..." }`.

Use the current official Gemini REST API/model endpoint and API version from Google's documentation at deployment time. Enforce authentication/rate limits (for a personal tool, a private token or Cloudflare Access is recommended), validate input size, avoid logging images or sensitive content, and return only the generated text. Do not expose the Gemini key to the client.

This folder intentionally contains no live key or deployable endpoint. Configure the Worker and enter its HTTPS route in the app.
