# ✦ CrimsonAuth

Ultra-lightweight custom login & registration plugin for **Crimson Rift** (`crimsonrift.enderman.cloud`, Paper 1.21.11, Java 21, 1736 MB RAM on FreeMcServer).

![CrimsonAuth Banner](assets/crimson-auth-banner.jpg)

## Features
- **Zero-Bloat Security:** Built-in Java `PBKDF2WithHmacSHA256` salted password hashing (no external DB drivers).
- **Async Disk Save:** Writes `plugins/CrimsonAuth/players.yml` asynchronously so gameplay stays lag-free.
- **No `/l` Conflict:** Uses `/login` (`/log`) and `/register` (`/reg`) so `/l` continues routing to `/lobby`.
- **Trusted IP Session Cache:** Auto-resumes session if the same player & IP rejoin within 30 minutes (`session-timeout-minutes: 30`).
- **Pre-Login Lockdown:** Blocks movement, chat, commands, break/place, drops/pickups, inventory clicks, and PvP until signed in.
- **Crimson Rift Theme:** `#FF1E42` / `#FF6B35` / `#FFB800` / `#38D399` Small Caps titles, actionbar countdown, and kick screens.

## Commands
| Command | Alias | Permission | Description |
| :--- | :--- | :--- | :--- |
| `/register <password> <confirm>` | `/reg` | Everyone | Register a new account |
| `/login <password>` | `/log` | Everyone | Log into your account |
| `/changepassword <old> <new>` | `/cpw` | Everyone | Change your password |
| `/authadmin reload` | — | `crimsonauth.admin` | Reload config & `players.yml` |
| `/authadmin status` | — | `crimsonauth.admin` | Show account count & online players |
| `/authadmin unregister <player>` | — | `crimsonauth.admin` | Reset a player's account |

## How to Push to GitHub & Build `.jar`
```bash
git init
git add .
git commit -m "Initial CrimsonAuth Paper 1.21.11 plugin"
git branch -M main
git remote add origin https://github.com/ibrahim4049/CrimsonAuth.git
git push -u origin main
```

1. Push korar sathe sathe GitHub **Actions** tab-e **Build CrimsonAuth JAR** automatically run hobe.
2. Build seshe **Artifacts → `CrimsonAuth-1.0.0`** theke `.jar` download kore FreeMcServer-er `plugins/` folder-e upload koro.
3. Optional Release banate: `git tag v1.0.0 && git push origin v1.0.0` (automatic GitHub Release-e `.jar` attach hoye jabe).
