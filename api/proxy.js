module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") return res.status(200).end();

  const providers = [
    { name: "Groq", url: "https://api.groq.com/openai/v1/chat/completions", key: process.env.GROQ_API_KEY, model: "openai/gpt-oss-120b" },
    { name: "Gemini", url: "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", key: process.env.GEMINI_API_KEY, model: "gemini-2.0-flash" },
    { name: "Mistral", url: "https://api.mistral.ai/v1/chat/completions", key: process.env.MISTRAL_API_KEY, model: "mistral-small-latest" },
    { name: "OpenRouter", url: "https://openrouter.ai/api/v1/chat/completions", key: process.env.OPENROUTER_API_KEY, model: "meta-llama/llama-3.3-70b-instruct:free" },
    { name: "Cloudflare", url: `https://api.cloudflare.com/client/v4/accounts/${process.env.CLOUDFLARE_ACCOUNT_ID}/ai/v1/chat/completions`, key: process.env.CLOUDFLARE_API_TOKEN, model: "@cf/openai/gpt-oss-20b" }
  ];

  // وضع الاختبار: افتح الرابط في المتصفح مع ?test=1
  if (req.method === "GET" && req.query && req.query.test === "1") {
    const results = [];
    for (const p of providers) {
      if (!p.key) { results.push({ provider: p.name, status: "❌ مفيش مفتاح" }); continue; }
      try {
        const r = await fetch(p.url, {
          method: "POST",
          headers: { "Authorization": `Bearer ${p.key}`, "Content-Type": "application/json" },
          body: JSON.stringify({ model: p.model, messages: [{ role: "user", content: "قول تمام" }] })
        });
        results.push({ provider: p.name, status: r.ok ? "✅ شغال" : `❌ خطأ ${r.status}` });
      } catch (e) {
        results.push({ provider: p.name, status: "❌ فشل اتصال" });
      }
    }
    return res.status(200).json(results);
  }

  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

  try {
    const body = typeof req.body === "string" ? JSON.parse(req.body) : (req.body || {});
    const messages = body.messages || [];

    for (const p of providers) {
      if (!p.key) continue;
      if (p.name === "Cloudflare" && !process.env.CLOUDFLARE_ACCOUNT_ID) continue;
      try {
        const response = await fetch(p.url, {
          method: "POST",
          headers: { "Authorization": `Bearer ${p.key}`, "Content-Type": "application/json" },
          body: JSON.stringify({ model: p.model, messages })
        });
        if (response.ok) {
          const data = await response.text();
          res.setHeader("Content-Type", "application/json");
          return res.status(response.status).send(data);
        }
      } catch (e) {}
    }
    return res.status(200).json({ choices: [{ message: { content: "جاري التحديث، تواصل معنا عبر واتساب أو اختر من الأزرار: المقاسات، الباقات، الألوان، حجز معاينة." } }] });
  } catch (e) {
    return res.status(200).json({ choices: [{ message: { content: "حدث خطأ مؤقت، تواصل معنا عبر واتساب." } }] });
  }
};
