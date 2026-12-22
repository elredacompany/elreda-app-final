// نسخة محسّنة لتحمل آلاف الزوار (كاش + حماية + تبديل تلقائي)
const cache = new Map(); // تخزين مؤقت للأسئلة المتكررة
const rateLimitMap = new Map(); // حد الرسائل لكل IP
const CACHE_TTL = 6 * 60 * 60 * 1000; // 6 ساعات
const RATE_LIMIT_WINDOW = 60 * 1000; // دقيقة
const RATE_LIMIT_MAX = 20; // 20 رسالة في الدقيقة لكل IP

function getCacheKey(messages) {
  try {
    const last = messages[messages.length - 1]?.content || "";
    if (last.length > 400) return null; // متخبزش الأسئلة الطويلة
    return JSON.stringify(messages.map(m => ({ r: m.role, c: (m.content || "").slice(0, 300) })));
  } catch { return null; }
}

function checkRateLimit(ip) {
  const now = Date.now();
  const entry = rateLimitMap.get(ip) || { count: 0, start: now };
  if (now - entry.start > RATE_LIMIT_WINDOW) {
    entry.count = 0;
    entry.start = now;
  }
  entry.count++;
  rateLimitMap.set(ip, entry);
  if (rateLimitMap.size > 2000) rateLimitMap.clear();
  return entry.count <= RATE_LIMIT_MAX;
}

function trimMessages(messages) {
  if (!Array.isArray(messages)) return [];
  return messages.slice(-8).map(m => ({
    role: m.role || "user",
    content: String(m.content || "").slice(0, 2000)
  }));
}

async function fetchWithTimeout(url, options, timeoutMs = 9000) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } finally {
    clearTimeout(timer);
  }
}

module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");

  if (req.method === "OPTIONS") return res.status(200).end();

  const ip = (req.headers["x-forwarded-for"] || req.headers["x-real-ip"] || "unknown").split(",")[0].trim();

  if (!checkRateLimit(ip)) {
    return res.status(200).json({
      choices: [{ message: { content: "عدد الرسائل كبير، استنى دقيقة وجرب تاني 🙏" } }]
    });
  }

  try {
    const body = typeof req.body === "string" ? JSON.parse(req.body || "{}") : (req.body || {});
    const rawMessages = body.messages || [{ role: "user", content: "قول تمام" }];
    const messages = trimMessages(rawMessages);

    const cacheKey = getCacheKey(messages);
    if (cacheKey && cache.has(cacheKey)) {
      const cached = cache.get(cacheKey);
      if (Date.now() - cached.time < CACHE_TTL) {
        return res.status(200).json(cached.data);
      } else {
        cache.delete(cacheKey);
      }
    }

    async function tryGroq() {
      const key = process.env.GROQ_API_KEY;
      if (!key) throw new Error("no key");
      const r = await fetchWithTimeout("https://api.groq.com/openai/v1/chat/completions", {
        method: "POST",
        headers: { "Authorization": `Bearer ${key}`, "Content-Type": "application/json" },
        body: JSON.stringify({ model: "openai/gpt-oss-120b", messages })
      }, 8000);
      if (!r.ok) throw new Error("Groq HTTP " + r.status);
      return await r.json();
    }

    async function tryGemini() {
      const key = process.env.GEMINI_API_KEY;
      if (!key) throw new Error("no key");
      const r = await fetchWithTimeout("https://generativelanguage.googleapis.com/v1beta/openai/chat/completions", {
        method: "POST",
        headers: { "Authorization": `Bearer ${key}`, "Content-Type": "application/json" },
        body: JSON.stringify({ model: "gemini-3.5-flash-lite", messages })
      }, 8000);
      if (!r.ok) throw new Error("Gemini HTTP " + r.status);
      return await r.json();
    }

    async function tryMistral() {
      const key = process.env.MISTRAL_API_KEY;
      if (!key) throw new Error("no key");
      const r = await fetchWithTimeout("https://api.mistral.ai/v1/chat/completions", {
        method: "POST",
        headers: { "Authorization": `Bearer ${key.trim()}`, "Content-Type": "application/json" },
        body: JSON.stringify({ model: "mistral-small-latest", messages })
      }, 8000);
      if (!r.ok) throw new Error("Mistral HTTP " + r.status);
      return await r.json();
    }

    const providers = [tryGroq, tryGemini, tryMistral];

    for (const fn of providers) {
      try {
        const data = await fn();
        if (data && data.choices && data.choices[0]) {
          if (cacheKey) {
            if (cache.size > 500) cache.delete(cache.keys().next().value);
            cache.set(cacheKey, { data, time: Date.now() });
          }
          return res.status(200).json(data);
        }
      } catch (e) {
        // ننتقل للمزود التالي فوراً
      }
    }

    return res.status(200).json({
      choices: [{ message: { content: "جاري التحديث، تواصل معنا عبر واتساب أو اختر من الأزرار: المقاسات، الباقات، الألوان، حجز معاينة." } }]
    });

  } catch (error) {
    return res.status(200).json({
      choices: [{ message: { content: "حدث خطأ مؤقت، يرجى المحاولة مرة أخرى أو التواصل عبر واتساب." } }]
    });
  }
};
