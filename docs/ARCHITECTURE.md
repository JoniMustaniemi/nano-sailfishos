# Architecture

Single Android app module. Code is split so screens stay simple and Pi traffic stays in one place.

## Layers

| Layer | Where | Role |
|-------|--------|------|
| UI | `ui/` | Screens, ViewModels, navigation |
| Domain | `domain/` | Models and use cases |
| Data | `data/` | Room, HTTP client, repositories |
| Wiring | `di/` | `NanoAppContainer`, ViewModel factory |

UI and use cases talk to repositories. Only `NanoRepository` talks to `NanoClient` on the Pi.

## Folders

```
di/
domain/model/          domain/usecase/
data/local/            data/remote/            data/repository/
ui/navigation/         ui/chat/  ui/commands/  ui/settings/  ui/components/
```

## Usual paths

**Chat:** `ChatViewModel` → `SendAgentMessageUseCase` → `ChatRepository` + `NanoRepository`

**Settings test:** `SettingsViewModel` → `ProbeConnectionUseCase` → `NanoRepository` + `SettingsRepository`

**New feature:** extend `NanoClient` / `NanoRepository` if needed, add a use case when logic spans repos, add `ui/<name>/`, register in `NanoAppContainer` and `NanoNavHost`.

Do not call `NanoClient` from Composables or ViewModels.

## Tests

Unit tests under `app/src/test/` for URL normalization and DTO mapping. Use fakes for repositories when testing use cases.