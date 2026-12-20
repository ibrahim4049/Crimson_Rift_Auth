<div align="center"><img src="assets/crimson-auth-banner.jpg" alt="CrimsonAuth Banner" width="100%" /><br />✦ ᴄʀɪᴍꜱᴏɴ ᴀᴜᴛʜ ✦Ultra-lightweight, zero-bloat login & registration security engineered for Crimson Rift<p>
<a href="https://github.com/ibrahim4049/CrimsonAuth/actions/workflows/build.yml">
<img src="https://img.shields.io/github/actions/workflow/status/ibrahim4049/CrimsonAuth/build.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=BUILD&color=FF1E42" alt="Build Status" />
</a>
<img src="https://img.shields.io/badge/Paper-1.21.11-FF6B35?style=for-the-badge&logo=minecraft&logoColor=white" alt="Paper 1.21.11" />
<img src="https://img.shields.io/badge/Java-21-FFB800?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
<img src="https://img.shields.io/badge/Security-PBKDF2--SHA256-38D399?style=for-the-badge&logo=shield&logoColor=white" alt="PBKDF2 SHA256" />
<img src="https://img.shields.io/badge/RAM-Ultra--Light-1a1a24?style=for-the-badge" alt="Ultra Lightweight" />
</p><p>
<a href="#-why-crimsonauth">Features</a> •
<a href="#-auth-flow">Auth Flow</a> •
<a href="#-commands--permissions">Commands</a> •
<a href="#-installation--auto-build">Build & Install</a> •
<a href="#-configuration-preview">Config</a>
</p></div>⚔ Why CrimsonAuth?Built specifically for Crimson Rift (crimsonrift.enderman.cloud — Paper 1.21.11 on tight FreeMcServer RAM), CrimsonAuth skips heavy database drivers, bloated shading, and lag spikes while keeping every player account locked down tight.FeatureWhat It Does🔐Zero-Dependency CryptoUses native Java 21 PBKDF2WithHmacSHA256 with random 16-byte per-user salts and 120,000 iterations.⚡Async Flat-File EngineSaves players.yml off the main server thread so TPS never dips during joins or logins.🛡Total Pre-Login LockdownFreezes movement, blocks chat, commands, block break/place, drops, pickups, inventories, and PvP.🌐Trusted IP SessionsRe-logs returning players automatically if the same username & IP reconnect within 30 min.🧭No /l Alias ConflictUses /login (/log) and /register (/reg) so your existing /l → /lobby shortcut stays intact.🎨Crimson Rift StylingNative Adventure hex formatting (#FF1E42 • #FF6B35 • #FFB800 • #38D399) with Small Caps titles & actionbars.◈ Auth Flowflowchart LR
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
⌘ Commands & PermissionsCommandAliasPermissionDescription/register <password> <confirm>/regEveryoneRegister a new Crimson Rift account/login <password>/logEveryoneSign in to your account/changepassword <old> <new>/cpwEveryoneUpdate your password securely/authadmin reload—crimsonauth.adminReload config.yml & players.yml/authadmin status—crimsonauth.adminView registered count & online players/authadmin unregister <player>—crimsonauth.adminWipe a player's account & kick to re-registerNote: /l is intentionally reserved so Crimson Rift's root /l → /lobby alias keeps working without conflict.⚙ Installation & Auto-BuildOption A — One-Click GitHub Actions Build (Recommended)Push this repository to GitHub (main branch).Open the Actions tab → Build CrimsonAuth JAR (runs automatically on every push).Download CrimsonAuth-1.0.0 from Artifacts and drop the .jar into your server's plugins/ folder.Restart the server — plugins/CrimsonAuth/config.yml generates automatically.Auto-Release Tip: Tag a version to publish a permanent GitHub Release with the compiled .jar attached:git tag v1.0.0 && git push origin v1.0.0
Option B — Build Locally (Java 21 + Maven)git clone https://github.com/ibrahim4049/CrimsonAuth.git
cd CrimsonAuth
mvn -B clean package
Output JAR: target/CrimsonAuth-1.0.0.jar✎ Configuration Preview<details>
<summary><b>Click to expand default <code>config.yml</code> settings</b></summary>settings:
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
All messages support &#RRGGBB hex colors, & legacy formatting, and Small Caps out of the box.</details>▣ Security NotesPasswords are never stored in plaintext or printed to console logs.Constant-time comparison (MessageDigest.isEqual) prevents timing attacks.players.yml and target/ are excluded in .gitignore — never commit live player hashes to a public repo.<div align="center">Part of the Crimson Rift Networkcrimsonrift.enderman.cloud  •  Web Store  •  Built for Paper 1.21.11<sub>Crafted with #FF1E42 obsidian-crimson energy</sub></div>
