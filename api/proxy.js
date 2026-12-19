module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") {
    return res.status(200).end();
  }

  if (req.method !== "POST") {
    return res.status(405).json({ error: "Method not allowed" });
  }

  try {
    const body = typeof req.body === "string" ? JSON.parse(req.body) : (req.body || {});
    const messages = body.messages || [];

    const providers = [
      {
        name: "Groq",
        url: "https://api.groq.com/openai/v1/chat/completions",
        key: process.env.GROQ_API_KEY,
        model: "openai/gpt-oss-120b"
      },
      {
        name: "Google Gemini",
        url: "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions",
        key: process.env.GEMINI_API_KEY,
        model: "gemini-2.0-flash"
      },
      {
        name: "Mistral AI",
        url: "https://api.mistral.ai/v1/chat/completions",
        key: process.env.MISTRAL_API_KEY,
        model: "mistral-small-latest"
      },
      {
        name: "OpenRouter",
        url: "https://openrouter.ai/api/v1/chat/completions",
        key: process.env.OPENROUTER_API_KEY,
        model: "meta-llama/llama-3.3-70b-instruct:free"
      },
      {
        name: "Cloudflare Workers AI",
        url: `https://api.cloudflare.com/client/v4/accounts/${process.env.CLOUDFLARE_ACCOUNT_ID}/ai/v1/chat/completions`,
        key: process.env.CLOUDFLARE_API_TOKEN,
        model: "@cf/openai/gpt-oss-20b"
      }
    ];

    for (const provider of providers) {
      if (!provider.key) continue;
      if (provider.name === "Cloudflare Workers AI" && !process.env.CLOUDFLARE_ACCOUNT_ID) continue;

      try {
        const response = await fetch(provider.url, {
          method: "POST",
          headers: {
            "Authorization": `Bearer ${provider.key}`,
            "Content-Type": "application/json"
          },
          body: JSON.stringify({
            model: provider.model,
            messages: messages
          })
        });

        if (response.ok) {
          const data = await response.text();
          res.setHeader("Content-Type", "application/json");
          return res.status(response.status).send(data);
        }

        console.warn(`${provider.name} failed with status: ${response.status}`);
      } catch (error) {
        console.warn(`${provider.name} error:`, error.message);
      }
    }

    return res.status(200).json({
      choices: [{
        message: {
          content: "جاري التحديث، تواصل معنا عبر واتساب أو اختر من الأزرار: المقاسات، الباقات، الألوان، حجز معاينة."
        }
      }]
    });

  } catch (error) {
    console.error("Proxy error:", error);
    return res.status(200).json({
      choices: [{
        message: {
          content: "حدث خطأ مؤقت، يرجى المحاولة مرة أخرى أو التواصل عبر واتساب."
        }
      }]
    });
  }
};
