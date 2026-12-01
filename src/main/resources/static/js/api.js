// Small helpers shared by every part of the page.

// Safety net: every form is handled by JavaScript, so never let the browser reload the page.
document.addEventListener("submit", (e) => e.preventDefault());

const $ = (selector, root = document) => root.querySelector(selector);

// Escape text before putting it in HTML, so user-typed text can't inject markup.
const esc = (s) => String(s ?? "").replace(/[&<>"']/g,
  (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

const money = (n) => "$" + Number(n).toFixed(2);

// Talks to your Spring Boot API. Returns the data, or throws an Error with a readable message.
async function api(method, url, body) {
  const res = await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let data;
  try { data = JSON.parse(text); } catch { data = text; } // some endpoints reply with plain text
  if (!res.ok) {
    throw new Error(Array.isArray(data) ? data.join(" ") : (typeof data === "string" && data) || "Something went wrong.");
  }
  return data;
}
