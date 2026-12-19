module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") return res.status(200).end();

  const messages = typeof req.body === "string" ? JSON.parse(req.body || "{}").messages : (req.body?.messages || [{ role: "user", content: "قول تمام" }]);

  async function tryGemini() {
    const key = process.env.GEMINI_API_KEY;
    if (!key) throw new Error("no key");
    const r = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${key}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        contents: messages.map(m => ({ role: m.role === "assistant" ? "model" : "user", parts: [{ text: m.content }] }))
      })
    });
    if (!r.ok) throw new Error("HTTP " + r.status);
    const d = await r.json();
    const text = d.candidates?.[0]?.content?.parts?.[0]?.text || "تمام";
    return { choices: [{ message: { content: text } }] };
  }

  const openaiProviders = [
    { name: "Groq", url: "https://api.groq.com/openai/v1/chat/completions", key: process.env.GROQ_API_KEY, model: "openai/gpt-oss-120b" },
    { name: "Mistral", url: "https://api.mistral.ai/v1/chat/completions", key: process.env.MISTRAL_API_KEY, model: "mistral-small-latest" },
    { name: "OpenRouter", url: "https://openrouter.ai/api/v1/chat/completions", key: process.env.OPENROUTER_API_KEY, model: "google/gemma-2-9b-it:free" },
    { name: "Cloudflare", url: `https://api.cloudflare.com/client/v4/accounts/${process.env.CLOUDFLARE_ACCOUNT_ID}/ai/v1/chat/completions`, key: process.env.CLOUDFLARE_API_TOKEN, model: "@cf/meta/llama-3.1-8b-instruct" }
  ];

  async function callOpenAI(p) {
    if (!p.key) throw new Error("no key");
    if (p.name === "Cloudflare" && !process.env.CLOUDFLARE_ACCOUNT_ID) throw new Error("no account id");
    const r = await fetch(p.url, {
      method: "POST",
      headers: { "Authorization": `Bearer ${p.key}`, "Content-Type": "application/json" },
      body: JSON.stringify({ model: p.model, messages })
    });
    if (!r.ok) throw new Error("HTTP " + r.status);
    return await r.json();
  }

  // اختبار
  if (req.method === "GET" && req.query?.test === "1") {
    const out = [];
    for (const p of openaiProviders) {
      try { await callOpenAI(p); out.push({ provider: p.name, status: "✅ شغال" }); }
      catch (e) { out.push({ provider: p.name, status: "❌ " + e.message }); }
    }
    try { await tryGemini(); out.push({ provider: "Gemini", status: "✅ شغال" }); }
    catch (e) { out.push({ provider: "Gemini", status: "❌ " + e.message }); }
    return res.status(200).json(out);
  }

  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

  for (const p of openaiProviders) {
    try { return res.status(200).json(await callOpenAI(p)); } catch (e) {}
  }
  try { return res.status(200).json(await tryGemini()); } catch (e) {}

  return res.status(200).json({ choices: [{ message: { content: "جاري التحديث، تواصل معنا عبر واتساب أو اختر من الأزرار: المقاسات، الباقات، الألوان، حجز معاينة." } }] });
};
