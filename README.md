# Nano SailfishOS

Text client for [Nano Core](https://github.com/JoniMustaniemi/nano-core) on the Commodore Callback 8020. Install the app on the phone, connect once to your Pi, and talk to Nano without a browser.

This repository is part of the **Nano** project:

| Project | What it is |
|---------|------------|
| [**Nano Core**](https://github.com/JoniMustaniemi/nano-core) | The assistant on your Raspberry Pi: chat, voice, timers, calendar, and the API other clients call. |
| [**Nano UI**](https://github.com/JoniMustaniemi/nano-ui) | Browser front end for Nano Core. |
| [**Nano Watch**](https://github.com/JoniMustaniemi/nano-watch-companion) | Windows tray app: watch displays, run screen rules, optionally forward matches to Core. |
| [**Nano SailfishOS**](https://github.com/JoniMustaniemi/nano-sailfishos) | **This repo.** Chat and quick commands on the Callback flip phone. |

Nano SailfishOS runs on the phone. Nano Core runs on the Raspberry Pi. You type or tap a command; Nano does the work on the Pi — timers, calendar, lights, files, and the rest of what you already get from Nano.

## How it works

```mermaid
flowchart LR
  phone[Nano SailfishOS on Callback]
  pi[Nano Core on Raspberry Pi]
  phone --> pi
```

## What you can do

### Chat

- **Text** — write a message and send; Nano replies in a simple thread on the phone
- **History on the phone** — scroll back through what you sent and what Nano answered locally on the Callback
- **Everything Nano handles in chat** — ask for timers, calendar, capabilities, room light, or anything else Nano supports on the Pi

### Quick commands

- **Shortcuts from Nano** — load the same quick commands Nano UI gets from the Pi
- **One tap** — send a preset message, such as what Nano can do, health checks, or system actions that ask for confirmation on the Pi

### Connection

- **Set up once** — API URL and key stored securely on the phone
- **Test before use** — confirm the Pi is reachable and the key works before Chat and Commands unlock

### On the phone only

- **Clear local chat history** — remove the thread on the Callback; Nano on the Pi keeps its own memory

## Connection settings

Open **Settings** in the app:

| Field | Value |
|-------|-------|
| **API URL** | `http://<PI-IP>:8080` at home, or your HTTPS tunnel URL when away |
| **API key** | Same value as `API_KEY` in `/home/nano/nano-core/.env` |

Do **not** use:

- `http://localhost:8080` on the phone — that is the phone, not the Pi
- `http://<PI-IP>:8000` — that is hailo-ollama, not Nano

Get the Pi IP on the Pi:

```bash
hostname -I
```

Test from your PC before opening the app:

```bash
curl http://<PI-IP>:8080/api/health
```

If the app says the key is wrong, check `API_KEY` in the Pi `.env` and restart Nano Core.

If the app cannot reach Nano, check the URL, Wi‑Fi, and any tunnel you use for access from outside home.

Replies can take a while when Nano is thinking or running tools on the Pi — that is normal.

## Commodore Callback 8020

1. Install the APK — Commostore, Aurora, USB, or microSD.
2. Open **Settings**, enter URL and key, tap **Test & save**.
3. If the keypad is easier than touch, you can turn on the inner touchscreen in Callback system settings.

Use HTTPS for the API URL when you connect over the internet. At home, `http://` to the Pi on your LAN is fine.

## Build the APK

You need JDK 17+ and the Android SDK. Android Studio is the simplest path.

1. Copy `local.properties.example` to `local.properties` and set `sdk.dir`.
2. From the repo root on Windows:

```bash
.\gradlew.bat assembleDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

Run unit tests:

```bash
.\gradlew.bat test
```

## For developers

- Pi setup and deployment: [nano-core deploy guide](https://github.com/JoniMustaniemi/nano-core/blob/main/deploy/README.md)
- Full API on the Pi: [nano-core docs](https://github.com/JoniMustaniemi/nano-core/blob/main/docs/README.md)
- How this app is structured: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)