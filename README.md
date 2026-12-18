# Nano SailfishOS

A simple way to text Nano from your Commodore Callback 8020. Nano still lives on your Raspberry Pi — this app is the flip-phone screen you use to reach it, without opening a browser.

This repository is part of the **Nano** project:

| Project | What it is |
|---------|------------|
| [**Nano Core**](https://github.com/JoniMustaniemi/nano-core) | The assistant on your Raspberry Pi: chat, voice, timers, calendar, and the rest. |
| [**Nano UI**](https://github.com/JoniMustaniemi/nano-ui) | Browser front end for Nano Core. |
| [**Nano Watch**](https://github.com/JoniMustaniemi/nano-watch-companion) | Windows tray app: watch displays, run screen rules, optionally forward matches to Core. |
| [**Nano SailfishOS**](https://github.com/JoniMustaniemi/nano-sailfishos) | **This repo.** Chat and quick commands on the Callback. |

## How it works

```mermaid
flowchart LR
  phone[Nano SailfishOS on Callback]
  pi[Nano Core on Raspberry Pi]
  phone --> pi
```

You write on the phone. Nano thinks and acts on the Pi — same assistant as anywhere else in the Nano family.

## What you can do

### Chat

- Send messages and read Nano’s replies in a clear thread on the phone
- Ask for timers, calendar, lights, or anything else Nano already handles when you talk to it on the Pi
- Keep a local copy of the conversation on the phone so you can scroll back

### Quick commands

- Tap shortcuts that match Nano’s built-in quick commands
- Fire off common asks in one step instead of typing them out

### Connection

- Link the app to your Nano once in Settings, then use Chat and Commands whenever you are on Wi‑Fi or have a path home to the Pi

---

**Nano Core** on the Pi is where your data and intelligence stay. **Nano SailfishOS** is the calm, text-first companion on the Callback for when you want Nano in your pocket without a full smartphone experience.

Implementation details for contributors are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).