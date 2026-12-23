/**
 * Zero-cost Cloudflare Workers proxy template for Widgetz backend endpoints:
 * - POST /v1/ai/theme-from-text  (Gemini API proxy — keeps GEMINI_API_KEY out of APK)
 * - POST /v1/reports             (AI / Community moderation report ingestion)
 * - POST /v1/billing/verify      (Google Play Billing server-side receipt verification stub)
 *
 * Deploy free:
 *   1. npx wrangler secret put GEMINI_API_KEY
 *   2. npx wrangler deploy
 *   3. Paste the HTTPS worker URL into Studio -> AI proxy settings (optional).
 */
export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method === "POST" && url.pathname === "/v1/ai/theme-from-text") {
      try {
        const body = await request.json();
        const prompt = String(body?.prompt ?? "").slice(0, 200).trim();
        if (!prompt) {
          return Response.json({ error: { code: "BAD_REQUEST", message: "Prompt is required." } }, { status: 400 });
        }
        const blocked = ["nsfw", "nude", "explicit", "gore", "violent", "hate"];
        if (blocked.some((w) => prompt.toLowerCase().includes(w))) {
          return Response.json({ error: { code: "CONTENT_FILTERED", message: "Prompt rejected by safety filter." } }, { status: 422 });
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
      } catch {
        return Response.json({ error: { code: "PROXY_ERROR", message: "Failed to generate theme." } }, { status: 500 });
      }
    }

    if (request.method === "POST" && url.pathname === "/v1/reports") {
      try {
        const body = await request.json();
        // Forward to your moderation store (e.g. Firestore / D1 / email webhook).
        return Response.json({ accepted: true, reason: String(body?.reason ?? "unspecified").slice(0, 80) }, { status: 202 });
      } catch {
        return Response.json({ error: { code: "BAD_REQUEST", message: "Invalid report payload." } }, { status: 400 });
      }
    }

    if (request.method === "POST" && url.pathname === "/v1/billing/verify") {
      // Configure Google Play Developer API service account secret before enabling live sales.
      return Response.json(
        { error: { code: "NOT_CONFIGURED", message: "Play Billing server verifier is not configured yet." } },
        { status: 501 }
      );
    }

    return Response.json({ error: { code: "NOT_FOUND", message: "Endpoint not found." } }, { status: 404 });
  },
};
