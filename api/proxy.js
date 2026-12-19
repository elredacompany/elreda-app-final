module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  if (req.method === "OPTIONS") return res.status(200).end();

  const key = process.env.MISTRAL_API_KEY;
  if (!key) return res.status(200).json({ provider: "Mistral", status: "❌ مفيش مفتاح في Vercel" });

  try {
    const r = await fetch("https://api.mistral.ai/v1/chat/completions", {
      method: "POST",
      headers: { "Authorization": `Bearer ${key.trim()}`, "Content-Type": "application/json" },
      body: JSON.stringify({
        model: "mistral-small-latest",
        messages: [{ role: "user", content: "قول تمام" }]
      })
    });
    const text = await r.text();
    return res.status(200).json({
      provider: "Mistral",
      status: r.ok ? "✅ شغال" : `❌ خطأ ${r.status}`,
      raw: r.ok ? undefined : text
    });
  } catch (e) {
    return res.status(200).json({ provider: "Mistral", status: "❌ فشل اتصال" });
  }
};
