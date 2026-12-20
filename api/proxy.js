module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") return res.status(200).end();

  const messages = typeof req.body === "string"
    ? JSON.parse(req.body || "{}").messages
    : (req.body?.messages || [{ role: "user", content: "قول تمام" }]);

  async function tryGroq() {
    const key = process.env.GROQ_API_KEY;
    if (!key) throw new Error("no key");
    const r = await fetch("https://api.groq.com/openai/v1/chat/completions", {
      method: "POST",
      headers: { "Authorization": `Bearer ${key}`, "Content-Type": "application/json" },
      body: JSON.stringify({ model: "openai/gpt-oss-120b", messages })
    });
    if (!r.ok) throw new Error("HTTP " + r.status);
    return await r.json();
  }

  async function tryGemini() {
    const key = process.env.GEMINI_API_KEY;
    if (!key) throw new Error("no key");
    const r = await fetch("https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", {
      method: "POST",
      headers: { "Authorization": `Bearer ${key}`, "Content-Type": "application/json" },
      body: JSON.stringify({ model: "gemini-3.5-flash-lite", messages })
    });
    if (!r.ok) throw new Error("HTTP " + r.status);
    return await r.json();
  }

  for (const fn of [tryGroq, tryGemini]) {
    try { return res.status(200).json(await fn()); } catch (e) {}
  }

  return res.status(200).json({
    choices: [{ message: { content: "جاري التحديث، تواصل معنا عبر واتساب أو اختر من الأزرار: المقاسات، الباقات، الألوان، حجز معاينة." } }]
  });
};
