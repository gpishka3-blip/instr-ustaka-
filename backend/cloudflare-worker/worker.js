export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders() });
    }
    const model = env.GEMINI_MODEL || "gemini-3.5-flash-lite";

    if (request.method === "GET") {
      return json({
        status: "ok",
        service: "instro-pro-gemini-proxy",
        model,
        vision: true,
        configured: Boolean(env.GEMINI_API_KEY)
      });
    }
    if (request.method !== "POST") {
      return json({ error: "Method not allowed" }, 405);
    }

    if (env.APP_SHARED_TOKEN) {
      const auth = request.headers.get("Authorization") || "";
      if (auth !== `Bearer ${env.APP_SHARED_TOKEN}`) {
        return json({ error: "Unauthorized" }, 401);
      }
    }

    if (!env.GEMINI_API_KEY) {
      return json({ error: "GEMINI_API_KEY secret is not configured in Cloudflare Worker" }, 500);
    }

    let payload;
    try {
      payload = await request.json();
    } catch {
      return json({ error: "Invalid JSON body" }, 400);
    }

    const prompt = String(payload.prompt || "").trim();
    const lang = payload.lang === "uz" ? "uz" : "ru";
    const imageBase64 = typeof payload.imageBase64 === "string" ? payload.imageBase64.trim() : "";
    const imageMimeType = typeof payload.imageMimeType === "string" ? payload.imageMimeType.trim() : "image/jpeg";

    if (!prompt && !imageBase64) {
      return json({ error: "Prompt and image are empty" }, 400);
    }
    if (prompt.length > 8000) {
      return json({ error: "Prompt too long (max 8000 chars)" }, 413);
    }
    if (imageBase64.length > 6_000_000) {
      return json({ error: "Image too large" }, 413);
    }

    const userParts = [];
    if (prompt) {
      userParts.push({ text: prompt });
    } else {
      userParts.push({
        text: lang === "uz"
          ? "Rasmdagi obyekt, brend, model, detal yoki xato kodini aniq aniqlang, qisqa sababini va birinçi tekşiriladigan joyini yozing."
          : "Определи точно, что на фото (бренд, модель, деталь или код ошибки), кратко объясни причину и что проверить первым делом."
      });
    }
    if (imageBase64) {
      userParts.push({
        inlineData: {
          mimeType: imageMimeType,
          data: imageBase64
        }
      });
    }

    const systemText = lang === "uz"
      ? "Siz Instro PRO ilovasidagi usta uçun amaliy texnik maslahatçisiz (Özbekiston). Faqat yangi takomillaştirilgan özbek lotin alifbosida javob bering: Gʻ/gʻ örniga Ğ/ğ, Oʻ/oʻ örniga Ö/ö, Sh/sh örniga Ş/ş, Ch/ch örniga Ç/ç işlating! Qisqa va bosqiçma-bosqiç yozing: 1) bu nima / ehtimoliy sabablar, 2) birinçi tekşiriş, 3) ta’mirlaş, 4) xavfsizlik qoidalari. UzAuto/Chevrolet (metan/propan GBO), Artel, Shivaki, LG, Samsung, Bosch, qozon, boyler, muzlatgiç va konditsionerlar xususiyatlarini hisobga oling."
      : "Ты практический технический помощник мастера в приложении Instro PRO (Узбекистан). Отвечай кратко, по шагам, на русском языке: 1) что это / вероятные причины, 2) что проверить первым делом, 3) как починить, 4) правила безопасности. Учитывай особенности узбекских авто (UzAuto/Chevrolet, ГБО метан/пропан), бытовой техники (Artel, Shivaki, LG, Samsung, Bosch), двухконтурных котлов, бойлеров, холодильников и кондиционеров.";

    const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(env.GEMINI_API_KEY)}`;

    const upstream = await fetch(apiUrl, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        systemInstruction: { parts: [{ text: systemText }] },
        contents: [{ role: "user", parts: userParts }]
      })
    });

    const data = await upstream.json();
    if (!upstream.ok) {
      return json({ error: data.error?.message || `Gemini HTTP ${upstream.status}` }, upstream.status);
    }

    const answer = data?.candidates?.[0]?.content?.parts?.[0]?.text || (lang === "uz" ? "Modeldan böş javob keldi." : "Пустой ответ от модели.");
    return json({ answer, model, lang });
  }
};

function corsHeaders() {
  return {
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization"
  };
}

function json(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8", ...corsHeaders() }
  });
}
