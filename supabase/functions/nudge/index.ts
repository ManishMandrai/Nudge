const MODEL = Deno.env.get("GROQ_MODEL") ?? "openai/gpt-oss-20b";
const STYLES = ["motivational", "caring", "playful tease", "honest truth", "hype", "gentle reminder"];

const clean = (v: unknown, max: number): string[] =>
  Array.isArray(v) ? v.slice(0, max).map((x) => String(x).slice(0, 100)) : [];

Deno.serve(async (req) => {
  const token = Deno.env.get("APP_TOKEN");
  if (req.method !== "POST" || !token || req.headers.get("x-app-token") !== token) {
    return new Response("Unauthorized", { status: 401 });
  }

  const input = await req.json().catch(() => null);
  if (!input) return new Response("Bad request", { status: 400 });

  const name = String(input.name ?? "friend").slice(0, 40);
  const habits = clean(input.habits, 10);
  const done = clean(input.done, 10);
  const recent = clean(input.recent, 15);
  const style = STYLES[Math.floor(Math.random() * STYLES.length)];

  const res = await fetch("https://api.groq.com/openai/v1/chat/completions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${Deno.env.get("GROQ_API_KEY")}`,
    },
    signal: AbortSignal.timeout(4000),
    body: JSON.stringify({
      model: MODEL,
      reasoning_effort: "low",
      max_completion_tokens: 300,
      temperature: 1,
      messages: [
        {
          role: "system",
          content: "You are the user's future self. Write one evening nudge, max 12 words. " +
            "No emojis, hashtags or quotes. Sound human. Never repeat or closely rephrase a previous line.",
        },
        {
          role: "user",
          content: JSON.stringify({ name, style, habits, doneToday: done, previousLines: recent }),
        },
      ],
    }),
  });

  if (!res.ok) {
    console.error("Groq", res.status, await res.text());
    return new Response("Upstream error", { status: 502 });
  }

  const data = await res.json();
  const message = data.choices?.[0]?.message?.content?.trim();
  if (!message) return new Response("Empty reply", { status: 502 });
  return Response.json({ message });
});
