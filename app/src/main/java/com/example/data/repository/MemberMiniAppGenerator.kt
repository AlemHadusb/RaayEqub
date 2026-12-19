package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.R
import java.io.ByteArrayOutputStream

object MemberMiniAppGenerator {

    fun loadLogoDataUri(context: Context): String {
        return try {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.raay_equb_logo)
                ?: return ""
            val scaled = Bitmap.createScaledBitmap(raw, 192, 192, true)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.PNG, 90, baos)
            val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            "data:image/png;base64,$b64"
        } catch (_: Exception) {
            ""
        }
    }

    fun generateHtml(webAppUrl: String, logoDataUri: String): String {
        val safeUrlJson = escapeJsString(webAppUrl.trim())
        val safeLogoJson = escapeJsString(logoDataUri)

        return """
<!DOCTYPE html>
<html lang="ti">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <meta name="theme-color" content="#1B5E20" />
  <meta name="apple-mobile-web-app-capable" content="yes" />
  <meta name="apple-mobile-web-app-title" content="ራኣይ ዕቁብ" />
  <title>ራኣይ ዕቁብ — ተሳታፊ</title>
  <style>
    :root {
      --bg: #FAF8F2;
      --surface: #FFFFFF;
      --soft: #F0F4EE;
      --green: #1B5E20;
      --green-deep: #0D3B12;
      --green-soft: #E8F5E9;
      --pos: #2E7D32;
      --red: #D32F2F;
      --red-soft: #FFEBEE;
      --gold: #D4A017;
      --gold-soft: #FFF8E1;
      --border: #D6E0D5;
      --text: #152019;
      --muted: #4F5D54;
    }
    * { box-sizing: border-box; font-family: system-ui, -apple-system, "Noto Sans Ethiopic", sans-serif; }
    body { margin: 0; background: var(--bg); color: var(--text); min-height: 100vh; }
    .wrap { max-width: 560px; margin: 0 auto; padding: 16px; }
    .topbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; gap: 8px; }
    .brand { display: flex; align-items: center; gap: 10px; }
    .logo { width: 52px; height: 52px; border-radius: 50%; border: 2px solid var(--gold); object-fit: contain; padding: 3px; background: #fff; }
    .logo-lg { width: 96px; height: 96px; border-radius: 50%; border: 3px solid var(--gold); object-fit: contain; padding: 5px; background: #fff; display: block; margin: 0 auto 10px; }
    .pill { font-size: 12px; font-weight: 700; padding: 5px 10px; border-radius: 999px; border: 1px solid var(--border); background: var(--surface); }
    .pill.online { background: var(--green-soft); color: var(--green); border-color: rgba(27,94,32,0.25); }
    .pill.offline { background: #FFF3E0; color: #E65100; border-color: rgba(230,81,0,0.25); }
    .card { background: var(--surface); border: 1px solid var(--border); border-radius: 18px; padding: 16px; margin-bottom: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
    h1 { font-size: 22px; margin: 0; color: var(--green); }
    h2 { font-size: 17px; margin: 0 0 8px; }
    .sub { font-size: 13px; color: var(--muted); margin: 4px 0 0; }
    label { display: block; font-size: 13px; font-weight: 700; margin: 12px 0 6px; }
    input { width: 100%; padding: 13px 12px; border: 1.5px solid var(--border); border-radius: 12px; font-size: 16px; background: #fff; color: var(--text); }
    input:focus { outline: none; border-color: var(--green); }
    .btn { width: 100%; padding: 14px; border: none; border-radius: 14px; background: var(--green); color: #fff; font-size: 16px; font-weight: 700; cursor: pointer; margin-top: 14px; }
    .btn:disabled { opacity: 0.6; }
    .btn-sm { padding: 8px 12px; border-radius: 10px; border: 1px solid var(--border); background: #fff; color: var(--green); font-weight: 700; cursor: pointer; font-size: 13px; }
    .err { background: var(--red-soft); color: var(--red); border: 1px solid rgba(211,47,47,0.35); border-radius: 12px; padding: 10px 12px; font-size: 13px; font-weight: 600; margin-top: 10px; display: none; }
    .readonly-banner { background: var(--gold-soft); color: var(--green-deep); border: 1px solid rgba(212,160,23,0.45); border-radius: 12px; padding: 10px 12px; font-size: 12px; font-weight: 700; margin-bottom: 12px; }
    .balance-box { border-radius: 14px; padding: 14px; display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
    .balance-box.neg { background: var(--red-soft); color: var(--red); }
    .balance-box.pos { background: var(--green-soft); color: var(--pos); }
    .balance-box.zero { background: var(--soft); color: var(--text); }
    .balance-val { font-size: 21px; font-weight: 800; }
    .stats { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
    .stat { background: var(--soft); border: 1px solid var(--border); border-radius: 12px; padding: 10px 12px; }
    .stat-lbl { font-size: 12px; color: var(--muted); }
    .stat-val { font-size: 15px; font-weight: 800; margin-top: 3px; }
    .days-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(72px, 1fr)); gap: 7px; margin-top: 10px; }
    .day-cell { border: 1px solid var(--border); border-radius: 10px; padding: 8px 4px; text-align: center; background: #fff; }
    .day-cell.paid { background: var(--green-soft); border-color: var(--green); }
    .day-num { font-size: 11px; font-weight: 700; color: var(--muted); }
    .day-cell.paid .day-num { color: var(--green); }
    .day-amt { font-size: 12px; font-weight: 800; margin-top: 2px; color: var(--green-deep); }
    .dev-card { background: var(--soft); border: 1px solid rgba(212,160,23,0.45); border-radius: 16px; padding: 14px; margin-top: 12px; }
    .dev-lbl { font-size: 12px; font-weight: 700; color: var(--green-deep); }
    .dev-name { font-size: 15px; font-weight: 800; color: var(--green); margin-top: 2px; }
    .dev-links { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px; }
    .dev-chip { display: inline-flex; align-items: center; gap: 6px; padding: 10px 12px; border-radius: 12px; border: 1px solid var(--border); background: #fff; color: var(--text); font-size: 13px; font-weight: 700; text-decoration: none; min-height: 44px; }
    .dev-chip.tg { background: var(--green-soft); border-color: rgba(27,94,32,0.3); color: var(--green); }
    .hidden { display: none; }
  </style>
</head>
<body>
  <div class="wrap">
    <div id="loginView">
      <div class="topbar">
        <span class="pill" style="background:var(--gold-soft);color:var(--green-deep);">180 መዓልታዊ ዕቁብ</span>
        <span id="netPillLogin" class="pill">...</span>
      </div>
      <div class="card" style="text-align:center;">
        <img id="loginLogo" class="logo-lg" alt="ኣርማ ራኣይ ዕቁብ" />
        <h1>ራኣይ ዕቁብ</h1>
        <p class="sub">ናይ ተሳታፊ / ዓሚል ሚኒ ኣፕ (ንባብ ጥራይ)</p>
        <div style="margin-top:8px;">
          <span id="ethDateLogin" class="pill" style="background:var(--soft);color:var(--green-deep);">...</span>
        </div>
      </div>
      <div class="card">
        <h2>መዝገበይ ክፈት</h2>
        <p class="sub">መፍለይ ቁፅርኹምን ስልክኹምን ብምእታው ዝተኣከበ ብር፣ ዝወሰድኩምዎን Balanceን ክትርእዩ ትኽእሉ።</p>
        <label for="memberIdInput">መፍለይ ቁፅሪ (Member ID)</label>
        <input id="memberIdInput" type="text" placeholder="ንኣብነት፡ RQ-01" autocomplete="off" />
        <label for="phoneInput">ስልኪ (Phone)</label>
        <input id="phoneInput" type="tel" placeholder="09..." autocomplete="tel" />
        <div id="loginError" class="err"></div>
        <button id="loginBtn" class="btn">መዝገበይ ክፈት</button>
      </div>
    </div>

    <div id="profileView" class="hidden">
      <div class="topbar">
        <div class="brand">
          <img id="headerLogo" class="logo" alt="ኣርማ ራኣይ ዕቁብ" />
          <div>
            <div id="memberTitle" style="font-weight:800;font-size:17px;"></div>
            <div id="memberSub" class="sub"></div>
          </div>
        </div>
        <div style="display:flex;gap:6px;align-items:center;">
          <span id="netPillProfile" class="pill">...</span>
          <button id="refreshBtn" class="btn-sm">ኣሐድስ</button>
          <button id="logoutBtn" class="btn-sm" style="color:var(--red);">ውፃእ</button>
        </div>
      </div>

      <div class="readonly-banner">
        <div>ናይ ተሳታፊ ገፅ (ንባብ ጥራይ) — ክፍሊት ንምምሕያሽ ምስ ኣመሓዳሪ ተራኸቡ።</div>
        <div id="ethDateProfile" style="margin-top:4px;font-weight:700;color:var(--green);">...</div>
      </div>

      <div class="card">
        <div id="balanceBox" class="balance-box zero">
          <span style="font-weight:800;">Balance ብር</span>
          <span id="balanceVal" class="balance-val">0 ብር</span>
        </div>
        <div class="stats">
          <div class="stat">
            <div class="stat-lbl">ዝተኣከበ ብር</div>
            <div id="collectedVal" class="stat-val" style="color:var(--green);">0 ብር</div>
          </div>
          <div class="stat">
            <div class="stat-lbl">ማዓልታዊ ክፍሊት</div>
            <div id="rateVal" class="stat-val">0 ብር</div>
          </div>
          <div class="stat">
            <div class="stat-lbl">መጠን ብር ዝወሰዶ</div>
            <div id="takenVal" class="stat-val">0 ብር</div>
          </div>
          <div class="stat">
            <div class="stat-lbl">ግልጋሎት ክፍሊት</div>
            <div id="feeVal" class="stat-val">0 ብር</div>
          </div>
        </div>
      </div>

      <div class="card">
        <h2 id="daysHeader">መዝገብ 180 መዓልታት (0/180)</h2>
        <div id="daysGrid" class="days-grid"></div>
      </div>
    </div>

    <div class="dev-card">
      <div class="dev-lbl">ደቨሎፐር ናይዚ ኣፕሊከሽን (ኣበልፃጊ)</div>
      <div class="dev-name">ሽም፡ ኣለም ሓዱሽ</div>
      <div class="dev-links">
        <a class="dev-chip" href="tel:0985005583">☎️ 0985 00 5583</a>
        <a class="dev-chip" href="tel:0707665583">☎️ 0707 66 5583</a>
        <a class="dev-chip tg" href="https://t.me/AlemHadush" target="_blank" rel="noopener noreferrer">Telegram: t.me/AlemHadush</a>
      </div>
    </div>
  </div>

  <script>
    const SHEET_URL = $safeUrlJson;
    const LOGO_URI = $safeLogoJson;
    const STORAGE_PREFIX = "raay_mini_member_";

    const loginLogo = document.getElementById("loginLogo");
    const headerLogo = document.getElementById("headerLogo");
    if (LOGO_URI) {
      loginLogo.src = LOGO_URI;
      headerLogo.src = LOGO_URI;
    } else {
      loginLogo.style.display = "none";
      headerLogo.style.display = "none";
    }

    const ETH_MONTHS = ["መስከረም","ጥቅምቲ","ሕዳር","ታሕሳስ","ጥሪ","ለካቲት","መጋቢት","ሚያዝያ","ግንቦት","ሰነ","ሓምለ","ነሓሰ","ጳጉሜን"];
    function formatEthiopianNow() {
      const now = new Date();
      const gY = now.getFullYear(), gM = now.getMonth() + 1, gD = now.getDate();
      const a = Math.floor((14 - gM) / 12);
      const y = gY + 4800 - a;
      const m = gM + 12 * a - 3;
      const jdn = gD + Math.floor((153 * m + 2) / 5) + 365 * y + Math.floor(y / 4) - Math.floor(y / 100) + Math.floor(y / 400) - 32045;
      const offset = jdn - 1723856;
      const r = offset % 1461;
      const n = (r % 365) + 365 * Math.floor(r / 1460);
      const eY = 4 * Math.floor(offset / 1461) + Math.floor(r / 365) - Math.floor(r / 1460);
      const eM = Math.floor(n / 30) + 1;
      const eD = (n % 30) + 1;
      const h24 = now.getHours();
      const min = String(now.getMinutes()).padStart(2, "0");
      const hRaw = (h24 + 6) % 12;
      const hEth = hRaw === 0 ? 12 : hRaw;
      const period = (h24 >= 6 && h24 <= 11) ? "ንግሆ" : (h24 >= 12 && h24 <= 17) ? "ቀትሪ" : (h24 >= 18) ? "ምሸት" : "ለይቲ";
      return ETH_MONTHS[eM - 1] + " " + eD + ", " + eY + " ዓ.ም • " + hEth + ":" + min + " " + period;
    }
    function updateEthiopianClock() {
      const text = formatEthiopianNow();
      const el1 = document.getElementById("ethDateLogin");
      const el2 = document.getElementById("ethDateProfile");
      if (el1) el1.textContent = text;
      if (el2) el2.textContent = text;
    }
    updateEthiopianClock();
    setInterval(updateEthiopianClock, 30000);

    function updateOnlinePills() {
      const online = navigator.onLine;
      ["netPillLogin", "netPillProfile"].forEach(id => {
        const el = document.getElementById(id);
        el.textContent = online ? "ኦንላይን" : "ኦፍላይን";
        el.className = "pill " + (online ? "online" : "offline");
      });
    }
    window.addEventListener("online", updateOnlinePills);
    window.addEventListener("offline", updateOnlinePills);
    updateOnlinePills();

    function normalizePhone(p) {
      const d = String(p || "").trim().replace(/[\s-]/g, "");
      if (d.startsWith("+251")) return "0" + d.slice(4);
      if (d.startsWith("251") && d.length >= 12) return "0" + d.slice(3);
      if (d.startsWith("+291")) return "0" + d.slice(4);
      return d;
    }

    function formatNum(n) {
      return Math.abs(Number(n) || 0).toLocaleString("en-US");
    }

    function formatBirr(n, showPlus) {
      const num = Number(n) || 0;
      if (num < 0) return "-" + formatNum(num) + " ብር";
      if (num > 0 && showPlus) return "+" + formatNum(num) + " ብር";
      return formatNum(num) + " ብር";
    }

    function computeStats(m) {
      const days = m.days || {};
      let collected = 0;
      let paidCount = 0;
      for (let d = 1; d <= 180; d++) {
        const amt = Number(days[String(d)] || days[d] || 0);
        if (amt > 0) {
          collected += amt;
          paidCount++;
        }
      }
      const taken = Number(m.taken || 0);
      const fee = Number(m.serviceFee || 0);
      const balance = (collected - taken) - fee;
      return { collected, taken, fee, balance, paidCount, days };
    }

    async function fetchAllFromSheet() {
      const sep = SHEET_URL.includes("?") ? "&" : "?";
      const res = await fetch(SHEET_URL + sep + "action=getAll&t=" + Date.now());
      if (!res.ok) throw new Error("HTTP " + res.status);
      const data = await res.json();
      return Array.isArray(data) ? data : (data.members || []);
    }

    let activeCreds = null;

    function showError(msg) {
      const el = document.getElementById("loginError");
      el.textContent = msg;
      el.style.display = "block";
    }

    function clearError() {
      const el = document.getElementById("loginError");
      el.style.display = "none";
    }

    function renderProfile(member) {
      const stats = computeStats(member);
      document.getElementById("memberTitle").textContent = member.name || "";
      document.getElementById("memberSub").textContent = "ተራ #" + (member.serial || "") + " • " + (member.memberId || "") + " • " + (member.phone || "");

      const balBox = document.getElementById("balanceBox");
      balBox.className = "balance-box " + (stats.balance < 0 ? "neg" : (stats.balance > 0 ? "pos" : "zero"));
      document.getElementById("balanceVal").textContent = formatBirr(stats.balance, true);
      document.getElementById("collectedVal").textContent = formatBirr(stats.collected, false);
      document.getElementById("rateVal").textContent = formatBirr(member.dailyRate || 0, false);
      document.getElementById("takenVal").textContent = formatBirr(stats.taken, false);
      document.getElementById("feeVal").textContent = formatBirr(stats.fee, false);
      document.getElementById("daysHeader").textContent = "መዝገብ 180 መዓልታት (" + stats.paidCount + "/180)";

      const grid = document.getElementById("daysGrid");
      grid.innerHTML = "";
      for (let d = 1; d <= 180; d++) {
        const amt = Number(stats.days[String(d)] || stats.days[d] || 0);
        const cell = document.createElement("div");
        cell.className = "day-cell" + (amt > 0 ? " paid" : "");
        const numDiv = document.createElement("div");
        numDiv.className = "day-num";
        numDiv.textContent = "መ-" + d;
        const amtDiv = document.createElement("div");
        amtDiv.className = "day-amt";
        amtDiv.textContent = amt > 0 ? formatNum(amt) : "—";
        cell.appendChild(numDiv);
        cell.appendChild(amtDiv);
        grid.appendChild(cell);
      }

      document.getElementById("loginView").classList.add("hidden");
      document.getElementById("profileView").classList.remove("hidden");
    }

    async function doLogin(memberIdRaw, phoneRaw) {
      clearError();
      const mId = memberIdRaw.trim().toUpperCase();
      const phoneNorm = normalizePhone(phoneRaw);
      if (!mId || !phoneNorm) {
        showError("በጃኹም መፍለይ ቁፅርን ስልክን የእትዉ።");
        return;
      }
      const btn = document.getElementById("loginBtn");
      btn.disabled = true;
      const cacheKey = STORAGE_PREFIX + mId;

      let matched = null;
      if (navigator.onLine && SHEET_URL) {
        try {
          const members = await fetchAllFromSheet();
          matched = members.find(m =>
            String(m.memberId || "").trim().toUpperCase() === mId &&
            normalizePhone(m.phone) === phoneNorm
          );
          if (matched) {
            localStorage.setItem(cacheKey, JSON.stringify(matched));
          }
        } catch (e) {
          // Fall back to offline cache
        }
      }

      if (!matched) {
        try {
          const cached = localStorage.getItem(cacheKey);
          if (cached) {
            const parsed = JSON.parse(cached);
            if (normalizePhone(parsed.phone) === phoneNorm) {
              matched = parsed;
            }
          }
        } catch (e) {}
      }

      btn.disabled = false;
      if (matched) {
        activeCreds = { mId, phoneNorm };
        renderProfile(matched);
      } else {
        showError("ዝተኣተወ መፍለይ ቁፅሪ ወይ ስልኪ ኣይተረኸበን።");
      }
    }

    document.getElementById("loginBtn").addEventListener("click", () => {
      doLogin(document.getElementById("memberIdInput").value, document.getElementById("phoneInput").value);
    });

    document.getElementById("refreshBtn").addEventListener("click", async () => {
      if (!activeCreds || !navigator.onLine) return;
      try {
        const members = await fetchAllFromSheet();
        const matched = members.find(m =>
          String(m.memberId || "").trim().toUpperCase() === activeCreds.mId &&
          normalizePhone(m.phone) === activeCreds.phoneNorm
        );
        if (matched) {
          localStorage.setItem(STORAGE_PREFIX + activeCreds.mId, JSON.stringify(matched));
          renderProfile(matched);
        }
      } catch (e) {}
    });

    document.getElementById("logoutBtn").addEventListener("click", () => {
      activeCreds = null;
      document.getElementById("profileView").classList.add("hidden");
      document.getElementById("loginView").classList.remove("hidden");
    });
  </script>
</body>
</html>
        """.trimIndent()
    }

    private fun escapeJsString(value: String): String {
        val sb = StringBuilder("\"")
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '<' -> sb.append("\\u003C")
                '>' -> sb.append("\\u003E")
                else -> sb.append(ch)
            }
        }
        sb.append("\"")
        return sb.toString()
    }
}
