&lt;div align=&quot;center&quot;&gt;

&lt;img src=&quot;assets/crimson-auth-banner.jpg&quot; alt=&quot;CrimsonAuth Banner&quot; width=&quot;100%&quot; /&gt;

&lt;br /&gt;

# ✦ ᴄʀɪᴍꜱᴏɴ ᴀᴜᴛʜ ✦

**Ultra-lightweight, zero-bloat login & registration security engineered for [Crimson Rift](https://crimson-rift.vercel.app/)**

&lt;p&gt;
  &lt;a href=&quot;https://github.com/ibrahim4049/CrimsonAuth/actions/workflows/build.yml&quot;&gt;
    &lt;img src=&quot;https://img.shields.io/github/actions/workflow/status/ibrahim4049/CrimsonAuth/build.yml?branch=main&amp;style=for-the-badge&amp;logo=githubactions&amp;logoColor=white&amp;label=BUILD&amp;color=FF1E42&quot; alt=&quot;Build Status&quot; /&gt;
  &lt;/a&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Paper-1.21.11-FF6B35?style=for-the-badge&amp;logo=minecraft&amp;logoColor=white&quot; alt=&quot;Paper 1.21.11&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Java-21-FFB800?style=for-the-badge&amp;logo=openjdk&amp;logoColor=white&quot; alt=&quot;Java 21&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/Security-PBKDF2--SHA256-38D399?style=for-the-badge&amp;logo=shield&amp;logoColor=white&quot; alt=&quot;PBKDF2 SHA256&quot; /&gt;
  &lt;img src=&quot;https://img.shields.io/badge/RAM-Ultra--Light-1a1a24?style=for-the-badge&quot; alt=&quot;Ultra Lightweight&quot; /&gt;
&lt;/p&gt;

&lt;p&gt;
  &lt;a href=&quot;#-why-crimsonauth&quot;&gt;Features&lt;/a&gt; •
  &lt;a href=&quot;#-auth-flow&quot;&gt;Auth Flow&lt;/a&gt; •
  &lt;a href=&quot;#-commands--permissions&quot;&gt;Commands&lt;/a&gt; •
  &lt;a href=&quot;#-installation--auto-build&quot;&gt;Build &amp; Install&lt;/a&gt; •
  &lt;a href=&quot;#-configuration-preview&quot;&gt;Config&lt;/a&gt;
&lt;/p&gt;

&lt;/div&gt;

---

## ⚔ Why CrimsonAuth?

Built specifically for **Crimson Rift** (`crimsonrift.enderman.cloud` — Paper 1.21.11 on tight FreeMcServer RAM), **CrimsonAuth** skips heavy database drivers, bloated shading, and lag spikes while keeping every player account locked down tight.

| | Feature | What It Does |
| :---: | :--- | :--- |
| **🔐** | **Zero-Dependency Crypto** | Uses native Java 21 `PBKDF2WithHmacSHA256` with random 16-byte per-user salts and `120,000` iterations. |
| **⚡** | **Async Flat-File Engine** | Saves `players.yml` off the main server thread so TPS never dips during joins or logins. |
| **🛡** | **Total Pre-Login Lockdown** | Freezes movement, blocks chat, commands, block break/place, drops, pickups, inventories, and PvP. |
| **🌐** | **Trusted IP Sessions** | Re-logs returning players automatically if the same username & IP reconnect within `30 min`. |
| **🧭** | **No `/l` Alias Conflict** | Uses `/login` (`/log`) and `/register` (`/reg`) so your existing `/l` → `/lobby` shortcut stays intact. |
| **🎨** | **Crimson Rift Styling** | Native Adventure hex formatting (`#FF1E42` • `#FF6B35` • `#FFB800` • `#38D399`) with Small Caps titles & actionbars. |

---

## ◈ Auth Flow

```mermaid
flowchart LR
    A([Player Joins]) --> B{Duplicate Online?}
    B -- Yes --> K1[Kick: Already Online]
    B -- No --> C[Teleport to Lobby]
    C --> D{Valid IP Session?}
    D -- Yes --> E([Auto-Login & Resume])
    D -- No --> F[Freeze + Blindness + Timer]
    F --> G{Registered?}
    G -- No --> H["/register &lt;pass&gt; &lt;confirm&gt;"]
    G -- Yes --> I["/login &lt;pass&gt;"]
    H --> J{Valid & Match?}
    I --> J
    J -- No --> L[Attempts Left / Kick on Timeout]
    J -- Yes --> M([PBKDF2 Verified • Unlocked])
```

---

## ⌘ Commands & Permissions

| Command | Alias | Permission | Description |
| :--- | :---: | :---: | :--- |
| `/register <password> <confirm>` | `/reg` | Everyone | Register a new Crimson Rift account |
| `/login <password>` | `/log` | Everyone | Sign in to your account |
| `/changepassword <old> <new>` | `/cpw` | Everyone | Update your password securely |
| `/authadmin reload` | — | `crimsonauth.admin` | Reload `config.yml` & `players.yml` |
| `/authadmin status` | — | `crimsonauth.admin` | View registered count & online players |
| `/authadmin unregister <player>` | — | `crimsonauth.admin` | Wipe a player's account & kick to re-register |

> **Note:** `/l` is intentionally reserved so Crimson Rift's root `/l` → `/lobby` alias keeps working without conflict.

---

## ⚙ Installation & Auto-Build

### Option A — One-Click GitHub Actions Build *(Recommended)*
1. Push this repository to GitHub (`main` branch).
2. Open the **Actions** tab → **Build CrimsonAuth JAR** *(runs automatically on every push)*.
3. Download **`CrimsonAuth-1.0.0`** from **Artifacts** and drop the `.jar` into your server's `plugins/` folder.
4. Restart the server — `plugins/CrimsonAuth/config.yml` generates automatically.

> **Auto-Release Tip:** Tag a version to publish a permanent GitHub Release with the compiled `.jar` attached:
> ```bash
> git tag v1.0.0 && git push origin v1.0.0
> ```

### Option B — Build Locally (Java 21 + Maven)
```bash
git clone https://github.com/ibrahim4049/CrimsonAuth.git
cd CrimsonAuth
mvn -B clean package
```
Output JAR: `target/CrimsonAuth-1.0.0.jar`

---

## ✎ Configuration Preview

&lt;details&gt;
&lt;summary&gt;&lt;b&gt;Click to expand default &lt;code&gt;config.yml&lt;/code&gt; settings&lt;/b&gt;&lt;/summary&gt;

```yaml
settings:
  auth-timeout-seconds: 60
  max-login-attempts: 5
  min-password-length: 6
  max-password-length: 32
  session-timeout-minutes: 30
  apply-blindness: true
  lobby-world: "lobby"
  prevent-duplicate-login: true
  reminder-interval-seconds: 5
  pbkdf2-iterations: 120000
```

All messages support `&#RRGGBB` hex colors, `&` legacy formatting, and Small Caps out of the box.

&lt;/details&gt;

---

## ▣ Security Notes

- Passwords are **never** stored in plaintext or printed to console logs.
- Constant-time comparison (`MessageDigest.isEqual`) prevents timing attacks.
- `players.yml` and `target/` are excluded in `.gitignore` — **never commit live player hashes** to a public repo.

---

&lt;div align=&quot;center&quot;&gt;

**Part of the Crimson Rift Network**

`crimsonrift.enderman.cloud` &nbsp;•&nbsp; [Web Store](https://crimson-rift.vercel.app/) &nbsp;•&nbsp; Built for Paper 1.21.11

&lt;sub&gt;Crafted with `#FF1E42` obsidian-crimson energy&lt;/sub&gt;

&lt;/div&gt;
