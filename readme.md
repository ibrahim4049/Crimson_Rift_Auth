<div align="center"><img src="assets/crimson-auth-banner.jpg" alt="CrimsonAuth Banner" width="100%" /><br />✦ ᴄʀɪᴍꜱᴏɴ ᴀᴜᴛʜ ✦<a href="https://crimson-rift.vercel.app/">
<img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&weight=700&size=20&duration=2800&pause=900&color=FF1E42&center=true&vCenter=true&width=680&lines=Ultra-Lightweight+Auth+for+Crimson+Rift;Zero+Bloat+%E2%80%A2+PBKDF2-SHA256+%E2%80%A2+Async+Storage;Paper+1.21.11+%E2%80%A2+Java+21+%E2%80%A2+Built+for+Low+RAM" alt="Typing SVG" />
</a><br /><p>
<a href="https://github.com/ibrahim4049/CrimsonAuth/actions/workflows/build.yml">
<img src="https://img.shields.io/github/actions/workflow/status/ibrahim4049/CrimsonAuth/build.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=BUILD&color=FF1E42" alt="Build Status" />
</a>
<a href="https://github.com/ibrahim4049/CrimsonAuth/releases">
<img src="https://img.shields.io/github/v/release/ibrahim4049/CrimsonAuth?style=for-the-badge&label=RELEASE&color=FF6B35" alt="Latest Release" />
</a>
<img src="https://img.shields.io/badge/Paper-1.21.11-FFB800?style=for-the-badge&logo=minecraft&logoColor=white" alt="Paper 1.21.11" />
<img src="https://img.shields.io/badge/Java-21-38D399?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
<img src="https://img.shields.io/badge/Crypto-PBKDF2--SHA256-1E1E2E?style=for-the-badge&logo=shield&logoColor=FF1E42" alt="PBKDF2 SHA256" />
</p><p>
<a href="#-features">Features</a> &nbsp;•&nbsp;
<a href="#-crimsonauth-vs-heavy-plugins">Benchmark</a> &nbsp;•&nbsp;
<a href="#-auth-flow">Auth Flow</a> &nbsp;•&nbsp;
<a href="#-commands--permissions">Commands</a> &nbsp;•&nbsp;
<a href="#-build--install">Build & Install</a> &nbsp;•&nbsp;
<a href="#-configuration">Config</a>
</p></div>⚔ FeaturesEngineered specifically for Crimson Rift (crimsonrift.enderman.cloud) — delivering bank-grade password security with practically zero memory footprint.<table>
<tr>
<td width="50%" valign="top">
<h3>🔐 Zero-Dependency Crypto</h3>
Built-in Java 21 <code>PBKDF2WithHmacSHA256</code> with random 16-byte per-player salts, <b>120,000 iterations</b>, and constant-time hash checks (<code>MessageDigest.isEqual</code>).
</td>
<td width="50%" valign="top">
<h3>⚡ Async Flat-File Engine</h3>
All writes to <code>players.yml</code> happen off the main tick thread — zero TPS drops, zero SQLite/MySQL connection pools eating RAM.
</td>
</tr>
<tr>
<td width="50%" valign="top">
<h3>🛡 Total Pre-Login Lockdown</h3>
Freezes movement and blocks chat, commands, break/place, drops, pickups, inventory clicks, and PvP damage until authenticated.
</td>
<td width="50%" valign="top">
<h3>🌐 Trusted IP Sessions</h3>
Returning players auto-resume seamlessly when joining from the same IP within <code>30 minutes</code> — configurable or toggleable.
</td>
</tr>
<tr>
<td width="50%" valign="top">
<h3>🧭 Zero Alias Conflicts</h3>
Uses <code>/login</code> (<code>/log</code>) and <code>/register</code> (<code>/reg</code>) — intentionally keeping <code>/l</code> free for Crimson Rift's <code>/l → /lobby</code> alias.
</td>
<td width="50%" valign="top">
<h3>🎨 Native Adventure Hex UI</h3>
Full <code>&#RRGGBB</code> gradient & Small Caps styling across chat prompts, titles, actionbar countdowns, and kick screens.
</td>
</tr>
</table><div align="center">
<img src="https://img.shields.io/badge/Crimson-%23FF1E42-FF1E42?style=flat-square" alt="Crimson" />
<img src="https://img.shields.io/badge/Ember-%23FF6B35-FF6B35?style=flat-square" alt="Ember" />
<img src="https://img.shields.io/badge/Gold-%23FFB800-FFB800?style=flat-square" alt="Gold" />
<img src="https://img.shields.io/badge/Emerald-%2338D399-38D399?style=flat-square" alt="Emerald" />
<img src="https://img.shields.io/badge/Slate-%23A0A0B0-A0A0B0?style=flat-square" alt="Slate" />
</div>⚡ CrimsonAuth vs Heavy PluginsMetric✦ CrimsonAuthTypical Heavy Auth PluginExternal LibrariesNone (0)Multiple shaded drivers & poolsDatabase OverheadAsync players.ymlEmbedded H2 / SQLite / MySQLMemory ProfileUltra-light (ideal for 1–2 GB RAM)Heavier startup & runtime footprint/l Alias ConflictNone (/l stays /lobby)Often hijacks /lCrimson Rift BrandingBuilt-in (#FF1E42 Small Caps)Manual lang file overhaul◈ Auth Flowflowchart LR
    classDef obsidian fill:#151520,stroke:#FF1E42,stroke-width:2px,color:#FFFFFF
    classDef ember fill:#231418,stroke:#FF6B35,stroke-width:2px,color:#FFE4D6
    classDef ok fill:#0E261E,stroke:#38D399,stroke-width:2px,color:#D1FAE5
    classDef kick fill:#2B0F16,stroke:#FF1E42,stroke-width:2px,color:#FFC2CD

    A([Player Joins]):::obsidian --> B{Already Online?}:::obsidian
    B -- Yes --> K1[Kick: Duplicate Session]:::kick
    B -- No --> C[Teleport to Lobby]:::obsidian
    C --> D{Valid IP Session?}:::obsidian
    D -- Yes --> E([Auto-Login & Resume]):::ok
    D -- No --> F[Lock • Blindness • Timer]:::ember
    F --> G{Registered?}:::ember
    G -- No --> H["/register &lt;pass&gt; &lt;confirm&gt;"]:::ember
    G -- Yes --> I["/login &lt;pass&gt;"]:::ember
    H --> J{Verified?}:::obsidian
    I --> J
    J -- No --> K2[Attempts Left / Timeout Kick]:::kick
    J -- Yes --> M([PBKDF2 OK • Unlocked]):::ok
⌘ Commands & PermissionsCommandAliasPermissionAction/register <password> <confirm>/regdefaultRegister a new Crimson Rift account/login <password>/logdefaultLog into your account/changepassword <old> <new>/cpwdefaultUpdate your account password/authadmin reload—crimsonauth.adminReload config.yml & players.yml/authadmin status—crimsonauth.adminShow total registered & online players/authadmin unregister <player>—crimsonauth.adminWipe account & kick player to re-register⚙ Build & InstallOption A — Automated GitHub Actions Build (Recommended)Push this repo to main.Open Actions → Build CrimsonAuth JAR (runs automatically on every push).Download CrimsonAuth-1.0.0 from Artifacts and drop the .jar into your server's plugins/ folder.Restart the server — plugins/CrimsonAuth/config.yml generates automatically.Publish a Permanent Release:git tag v1.0.0 && git push origin v1.0.0
GitHub Actions automatically compiles and attaches CrimsonAuth-1.0.0.jar to the Releases page.Option B — Build Locally (Java 21 + Maven)git clone https://github.com/ibrahim4049/CrimsonAuth.git
cd CrimsonAuth
mvn -B clean package
# Output: target/CrimsonAuth-1.0.0.jar
✎ Configuration<details>
<summary><b>Click to view default <code>config.yml</code></b></summary>settings:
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
Every message in messages: supports &#RRGGBB hex colors, & legacy codes, and Small Caps out of the box.</details><details>
<summary><b>Click to view repository structure (5 Java classes)</b></summary>CrimsonAuth/
├── .github/workflows/build.yml          # Auto Maven build + GitHub Release
├── assets/crimson-auth-banner.jpg       # Showcase banner
├── src/main/java/cloud/enderman/crimsonrift/auth/
│   ├── CrimsonAuth.java                 # Main plugin lifecycle & auth state
│   ├── AuthStorage.java                 # PBKDF2-SHA256 hashing & async YAML I/O
│   ├── AuthListener.java                # Pre-login lockdown, session & countdown
│   ├── AuthCommands.java                # /register, /login, /changepassword, /authadmin
│   └── ColorUtil.java                   # Adventure &#RRGGBB hex serializer
├── src/main/resources/
│   ├── config.yml                       # Crimson Rift themed messages & rules
│   └── plugin.yml                       # Paper 1.21 manifest
├── .gitignore                           # Excludes target/ & players.yml
└── pom.xml                              # Java 21 + Paper API Maven config
</details>▣ Security GuaranteeZero plaintext storage — passwords are hashed with unique 16-byte salts before touching memory cache or disk.Zero console leaks — passwords are never logged during commands or errors.Constant-time verification — blocks timing side-channel checks via MessageDigest.isEqual.Safe repo defaults — players.yml and target/ are blocked in .gitignore.<div align="center">✦ Play on Crimson Rift ✦<p>
<a href="https://crimson-rift.vercel.app/">
<img src="https://img.shields.io/badge/WEB_STORE-crimson--rift.vercel.app-FF1E42?style=for-the-badge" alt="Web Store" />
</a>
<img src="https://img.shields.io/badge/SERVER_IP-crimsonrift.enderman.cloud-1E1E2E?style=for-the-badge" alt="Server IP" />
</p><sub>Built with #FF1E42 obsidian-crimson energy • Paper 1.21.11 • Java 21</sub></div>
