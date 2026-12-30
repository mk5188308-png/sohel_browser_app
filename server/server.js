import express from "express";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import fs from "fs";
import path from "path";
import { fileURLToPath } from "url";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const app = express();
app.use(helmet({ crossOriginResourcePolicy: false }));
app.use(express.json({ limit: "2mb" }));

// CORS (WebView / Admin Panel থেকে কল করার জন্য)
app.use((req, res, next) => {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "GET,PUT,POST,OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type,Authorization");
  if (req.method === "OPTIONS") return res.sendStatus(204);
  next();
});

app.use("/v1/", rateLimit({ windowMs: 60_000, limit: 60 }));
const PORT = process.env.PORT || 8080;

const ALLOWED_HOSTS = new Set([
  "hgzy36.com", "www.hgzy36.com",
  "dkwin0.com", "www.dkwin0.com",
  "dkwin9.com", "www.dkwin9.com",
  "17bdwin24.com", "www.17bdwin24.com",
  "18bdwin24.com", "www.18bdwin24.com",
  "bdwin24.one", "www.bdwin24.one"
]);

const CONFIG_PATH = path.join(__dirname, "panel-config.json");
const PANEL_JS_PATH = path.join(__dirname, "panel-core.js"); // UserScript header ছাড়া ক্লিন JS
const ASSETS_DIR = path.resolve(__dirname, "../app/src/main/assets");

function readConfig() {
  const fallback = {
    panelName: "SOHEL VAI COMMUNITY",
    subTitle: "PREMIUM TRADING COMMUNITY",
    browserTitle: "SOHEL VAI Browser",
    welcomeTitle: "স্বাগতম SOHEL VAI COMMUNITY",
    welcomeSubtitle: "✦ PREMIUM TRADING COMMUNITY ✦",
    welcomeText: "আমাদের কমিউনিটিতে যুক্ত হয়ে VIP আপডেট, গাইড ও টুলস দেখুন।",
    vipPasscode: "SOHEL-VAI-TOP1",
    wrongPassTg: "TRADER_SOHEL_BDT_TOP",
    tgUrl: "https://t.me/+FL1PM69xGgJlZjQ1",
    tgText: "টেলিগ্রাম জয়েন করুন",
    emblemUrl: "https://i.ibb.co.com/PvVZc2Nc/b9d82ffb-d495-4770-9b60-7fbda6e14cfc.png",
    wrongImgUrl: "https://i.ibb.co.com/Ld6NyTJB/IMG-20261225-151816-842.jpg",
    minStartBalance: 200,
    defaultScale: 80,
    platformButtons: [
      { label: "HGZY", url: "https://www.hgzy36.com/#/register?invitationCode=26522376904", color: "#ff416e", image: "" },
      { label: "DKWIN", url: "https://dkwin9.com/#/register?invitationCode=66214104236", color: "#ffcf32", image: "" },
      { label: "BDWIN24", url: "https://bdwin24.one/", color: "#3f8cff", image: "" }
    ],
    telegramButtons: [
      { label: "JOIN OFFICIAL CHANNEL", url: "https://t.me/SOHEL_VAI_AI_SYSTEM" },
      { label: "JOIN VIP GROUP", url: "https://t.me/+FL1PM69xGgJlZjQ1" },
      { label: "TELEGRAM SUPPORT", url: "https://t.me/TRADER_SOHEL_BDT_TOP" },
      { label: "LATEST UPDATES", url: "https://t.me/SOHEL_VAI_AI_SYSTEM" },
      { label: "CONTACT ADMIN", url: "https://t.me/TRADER_SOHEL_BDT_TOP" }
    ]
  };
  try {
    const raw = JSON.parse(fs.readFileSync(CONFIG_PATH, "utf8"));
    return { ...fallback, ...(raw && typeof raw === "object" ? raw : {}) };
  } catch {
    return fallback;
  }
}

// Assets-ভিত্তিক ব্রাউজার হোম (index.html ছাড়া)
app.get(["/browser_home.html", "/browser-home"], (_req, res) => {
  const filePath = path.join(ASSETS_DIR, "browser_home.html");
  if (!fs.existsSync(filePath)) return res.status(404).send("browser_home.html not found");
  res.set("Cache-Control", "no-store");
  res.type("html").sendFile(filePath);
});

app.get("/sw.js", (_req, res) => {
  const filePath = path.join(ASSETS_DIR, "sw.js");
  if (!fs.existsSync(filePath)) return res.status(404).send("sw.js not found");
  res.set("Cache-Control", "no-store");
  res.set("Service-Worker-Allowed", "/");
  res.type("application/javascript").sendFile(filePath);
});

app.get("/manifest.webmanifest", (_req, res) => {
  const filePath = path.join(ASSETS_DIR, "manifest.webmanifest");
  if (!fs.existsSync(filePath)) return res.status(404).json({ error: "manifest not found" });
  res.set("Cache-Control", "no-store");
  res.type("application/manifest+json").sendFile(filePath);
});

app.use("/icons", express.static(path.join(ASSETS_DIR, "icons")));

// Admin Panel থেকে কনফিগ পড়া
app.get("/api/admin/panel-config", (_req, res) => {
  res.set("Cache-Control", "no-store");
  res.json({ ok: true, config: readConfig() });
});

// Admin Panel থেকে কনফিগ আপডেট
app.put("/api/admin/panel-config", (req, res) => {
  const current = readConfig();
  const patch = req.body && typeof req.body.config === "object" ? req.body.config : (req.body || {});
  const next = { ...current, ...patch };
  fs.writeFileSync(CONFIG_PATH, JSON.stringify(next, null, 2), "utf8");
  res.set("Cache-Control", "no-store");
  res.json({ ok: true, config: next });
});

// Android WebView Bootstrap
app.post("/v1/panel/bootstrap", (req, res) => {
  const { host, pageUrl } = req.body || {};
  const cleanHost = String(host || "").toLowerCase().trim();
  if (!cleanHost || !ALLOWED_HOSTS.has(cleanHost)) {
    return res.status(403).json({ allowed: false, reason: "HOST_NOT_ALLOWED" });
  }

  try {
    const u = new URL(pageUrl);
    if (u.protocol !== "https:" || u.hostname.toLowerCase() !== cleanHost) {
      return res.status(400).json({ allowed: false, reason: "INVALID_PAGE_URL" });
    }
  } catch {
    return res.status(400).json({ allowed: false, reason: "BAD_URL" });
  }

  const cfg = readConfig();
  let coreJs = "";
  try {
    coreJs = fs.readFileSync(PANEL_JS_PATH, "utf8");
  } catch {
    coreJs = "";
  }

  const bootstrapJs = `
    window.SOHEL_VIP_REMOTE_CONFIG = ${JSON.stringify(cfg)};
    ${coreJs}
  `;

  res.set("Cache-Control", "no-store");
  res.json({ allowed: true, config: cfg, bootstrapJs });
});

app.get("/health", (_req, res) => res.json({ ok: true }));
app.listen(PORT, () => console.log(`Panel API listening on ${PORT}`));
