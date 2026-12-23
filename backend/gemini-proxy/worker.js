/**
 * Zero-cost Cloudflare Workers proxy template for Widgetz Gemini Theme Generation (FR-601).
 * Keeps GEMINI_API_KEY strictly on the server side — NEVER inside the Android APK.
 *
 * Deploy free:
 *   1. npx wrangler secret put GEMINI_API_KEY
 *   2. npx wrangler deploy
 *   3. Paste the HTTPS worker URL into Studio -> AI Theme Proxy (optional).
 */
export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "POST" && url.pathname === "/v1/ai/theme-from-text") {
      try {
        const body = await request.json();
        const prompt = String(body?.prompt ?? "").slice(0, 200);
        if (!prompt.trim()) {
          return Response.json({ error: { code: "BAD_REQUEST", message: "Prompt is required." } }, { status: 400 });
        }
        const geminiResp = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${env.GEMINI_API_KEY}`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              contents: [{
                parts: [{
                  text: `Return strict JSON only with keys: title, mood, primaryHex (number e.g. 4284173281), secondaryHex, surfaceHex, recommendedWidgetStyle. Style prompt: ${prompt}`
                }]
              }],
              generationConfig: { responseMimeType: "application/json" }
            }),
          }
        );
        const data = await geminiResp.json();
        const text = data?.candidates?.[0]?.content?.parts?.[0]?.text ?? "{}";
        return new Response(text, { status: 200, headers: { "Content-Type": "application/json" } });
      } catch (err) {
        return Response.json({ error: { code: "PROXY_ERROR", message: "Failed to generate theme." } }, { status: 500 });
      }
    }
    return Response.json({ error: { code: "NOT_FOUND", message: "Endpoint not found." } }, { status: 404 });
  },
};
