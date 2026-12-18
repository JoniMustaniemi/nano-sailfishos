# Nano SailfishOS

This repository is part of the **Nano** project:

| Project | What it is |
|---------|------------|
| [**Nano Core**](https://github.com/JoniMustaniemi/nano-core) | The assistant on your Raspberry Pi: chat, voice, timers, calendar, and the HTTP API all clients use. |
| [**Nano UI**](https://github.com/JoniMustaniemi/nano-ui) | The browser front end for Nano Core (REST + live activity stream). |
| [**Nano Watch**](https://github.com/JoniMustaniemi/nano-watch-companion) | Windows tray app: watch displays, run screen rules, optionally forward matches to Core. |
| [**Nano SailfishOS**](https://github.com/JoniMustaniemi/nano-sailfishOS) | **This repo.** Thin Android chat client for the Commodore Callback 8020 — text and quick commands over HTTP, **no browser**. |

Native Android app (sideloaded on Callback via Sailfish **AppSupport**). Nano Core stays on the Pi; this app only stores your connection, local chat scrollback, and sends agent requests.

## How it works

```mermaid
flowchart LR
  phone[Nano SailfishOS on Callback]
  pi[Nano Core on Raspberry Pi]
  phone -->|REST| pi
```

You type on the flip phone (or tap a quick command). The app calls `POST /api/chat` on the Pi. Nano runs tools, memory, and the model on the device — same brain as Nano UI, without a web stack on the phone.

## What you can do from the phone

### Chat

- Send **free text** in agent mode — timers, calendar questions, lights, capabilities, and the rest of Nano’s toolset on the Pi.
- See replies in a simple thread; history is kept **on the phone** (Nano Core still remembers conversation on the Pi).

### Quick commands

- Load presets from `GET /api/tool-commands` (same catalog Nano UI uses for command buttons).
- Tap a row to send its message to the agent — including system actions that need confirmation on the Pi side.

### Connection

- Save **API URL** and **API key** in encrypted storage.
- **Test & save** runs `GET /api/health` and `GET /api/chat/wake` before unlocking Chat and Commands.

### What this app does not include (v1)

No browser, no voice upload, no calendar/Drive views, no live SSE status strip — use [**Nano UI**](https://github.com/JoniMustaniemi/nano-ui) when you want the full surface. The Pi API is the same; see [Nano Core docs](https://github.com/JoniMustaniemi/nano-core/blob/main/docs/README.md).

## Connection settings

Open **Settings** in the app:

| Field | Value |
|-------|-------|
| **API URL** | `http://<PI-IP>:8080` at home, or your **HTTPS** tunnel URL (Tailscale, Cloudflare, etc.) when away |
| **API key** | Same value as `API_KEY` in `/home/nano/nano-core/.env` on the Pi |

Do **not** use:

- `http://localhost:8080` on the phone — that is the phone itself, not the Pi
- `http://<PI-IP>:8000` — that is hailo-ollama, not Nano Core

Get the Pi IP on the Pi:

```bash
hostname -I
```

Test before opening the app:

```bash
curl -s http://<PI-IP>:8080/api/health
curl -s -H "Authorization: Bearer YOUR_KEY" http://<PI-IP>:8080/api/chat/wake
```

| Symptom | Likely cause |
|---------|----------------|
| Invalid API key | Wrong key or `nano-core` not restarted after `.env` change |
| Could not reach Nano | URL scheme, firewall, or tunnel down |
| Slow reply | Normal for agent mode (client allows up to ~120s); Pi may be busy |

Native apps do not need **CORS** on the Pi (unlike Nano UI in a browser).

## Commodore Callback 8020

1. Build or download an APK (see below) and sideload via Commostore, Aurora, USB, or microSD.
2. Complete **Settings → Test & save**.
3. If typing is awkward with touch off, enable the **inner touchscreen** in Callback system settings (Commodore ships touch disabled by default for keypad-first use).
4. Prefer **HTTPS** for remote API URLs; HTTP cleartext is allowed for typical home LAN Pi addresses.

## Build and install

**Requirements:** JDK 17+, Android SDK (Android Studio recommended).

1. Copy `local.properties.example` to `local.properties` and set `sdk.dir`.
2. From the repo root:

```bash
# Windows
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Release (minify off in v1):

```bash
.\gradlew.bat assembleRelease
```

Unit tests (URL normalization, command mapping):

```bash
.\gradlew.bat test
```

## Technical

| Piece | Choice |
|-------|--------|
| UI | Jetpack Compose, Material 3 |
| HTTP | Ktor client, 120s read timeout |
| Secrets | Encrypted `SharedPreferences` |
| Local chat log | Room (pruned to 200 messages) |

**API surface used in v1:**

| Method | Path | Auth |
|--------|------|------|
| `GET` | `/api/health` | No |
| `GET` | `/api/chat/wake` | Bearer |
| `GET` | `/api/tool-commands` | Bearer |
| `POST` | `/api/chat` | Bearer |

Chat body: `{"message":"…","mode":"agent"}`. Response: `{"content":"…","speak":true}`.

Auth header: `Authorization: Bearer <API_KEY>` (see [nano-core `app/api/auth.py`](https://github.com/JoniMustaniemi/nano-core/blob/main/app/api/auth.py)).

## Project layout

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for layers, dependency rules, and how to add features.

| Path | Role |
|------|------|
| `di/` | `NanoAppContainer`, ViewModel factory |
| `domain/` | Models, mappers, use cases |
| `data/local/` | Room |
| `data/remote/` | Ktor `NanoClient`, DTOs |
| `data/repository/` | Settings, chat log, Nano API gateway |
| `ui/<feature>/` | Compose screens + ViewModels |

## Related repos

- Pi deployment and env: [nano-core `deploy/README.md`](https://github.com/JoniMustaniemi/nano-core/blob/main/deploy/README.md)
- Full HTTP API: [nano-core `docs/README.md`](https://github.com/JoniMustaniemi/nano-core/blob/main/docs/README.md)
- Web client behavior reference: [nano-ui `static/home-chat.js`](https://github.com/JoniMustaniemi/nano-ui/blob/main/static/home-chat.js)