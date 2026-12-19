module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") return res.status(200).end();

  const key = process.env.GEMINI_API_KEY;
  if (!key) {
    return res.status(200).json({ provider: "Gemini", status: "❌ مفيش مفتاح GEMINI_API_KEY في Vercel" });
  }

  const messages = req.method === "GET"
    ? [{ role: "user", content: "قول تمام" }]
    : (typeof req.body === "string" ? JSON.parse(req.body || "{}").messages : (req.body?.messages || []));

  try {
    const r = await fetch("https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${key}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: "gemini-3.5-flash-lite",
        messages: messages
      })
    });

    const text = await r.text();
    return res.status(200).json({
      provider: "Gemini",
      status: r.ok ? "✅ شغال" : `❌ خطأ ${r.status}`,
      raw: r.ok ? undefined : text
    });
  } catch (e) {
    return res.status(200).json({ provider: "Gemini", status: "❌ فشل اتصال", error: e.message });
  }
};
