export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: corsHeaders() });
    }
    const model = env.GEMINI_MODEL || "gemini-3.5-flash-lite";

    if (request.method === "GET") {
      return json({
        status: "ok",
        service: "ustaka-toolbox-gemini-proxy",
        model,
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
    if (!prompt) {
      return json({ error: "Prompt is empty" }, 400);
    }
    if (prompt.length > 8000) {
      return json({ error: "Prompt too long (max 8000 chars)" }, 413);
    }

    const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(env.GEMINI_API_KEY)}`;

    const upstream = await fetch(apiUrl, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        systemInstruction: {
          parts: [{
            text: "Ты практический технический помощник мастера в приложении USTAKA TOOLBOX (Узбекистан). Отвечай кратко, по шагам, на русском языке: 1) вероятные причины, 2) что проверить первым делом, 3) как починить, 4) правила безопасности. Учитывай особенности узбекских авто (UzAuto/Chevrolet, ГБО метан/пропан), бытовой техники (Artel, Shivaki, LG, Samsung, Bosch), двухконтурных котлов и бойлеров."
          }]
        },
        contents: [{ role: "user", parts: [{ text: prompt }] }]
      })
    });

    const data = await upstream.json();
    if (!upstream.ok) {
      return json({ error: data.error?.message || `Gemini HTTP ${upstream.status}` }, upstream.status);
    }

    const answer = data?.candidates?.[0]?.content?.parts?.[0]?.text || "Пустой ответ от модели.";
    return json({ answer, model });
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
