# Architecture

Nano SailfishOS is a single-module Android app with **explicit layers** so features can grow (voice, status, notifications) without tangling UI and HTTP.

## Layers

```mermaid
flowchart TB
    subgraph presentation [Presentation]
        UI[Compose screens]
        VM[ViewModels]
    end
    subgraph domain [Domain]
        Models[Models]
        UC[Use cases]
    end
    subgraph data [Data]
        Repo[Repositories]
        Remote[Nano remote API]
        Local[Room]
    end
    UI --> VM
    VM --> UC
    VM --> Repo
    UC --> Repo
    Repo --> Remote
    Repo --> Local
```

| Layer | Package | Responsibility |
|-------|---------|----------------|
| **Presentation** | `ui.*` | Compose UI, ViewModels, navigation. No Ktor, no Room. |
| **Domain** | `domain.*` | App models, use-case orchestration. No Android SDK. |
| **Data** | `data.*` | Repositories, Ktor client, DTOs, Room, encrypted prefs. |
| **DI** | `di.*` | `NanoAppContainer` wires dependencies; ViewModel factory. |

## Package map

```
com.nano.sailfish/
├── MainActivity.kt / NanoSailfishApp.kt
├── di/                    Application graph
├── domain/
│   ├── model/             ConnectionSettings, ToolCommand, MessageRole
│   └── usecase/           SendAgentMessage, ProbeConnection, LoadToolCommands
├── data/
│   ├── local/             Room database, entities, DAO
│   ├── remote/            NanoClient, DTOs, errors, URL normalization
│   └── repository/        Settings, Chat, Nano (remote gateway)
└── ui/
    ├── navigation/        NavHost, destinations
    ├── chat/              Chat feature
    ├── commands/          Quick commands feature
    ├── settings/          Connection feature
    ├── components/        Shared Compose widgets
    └── theme/
```

## Data flow examples

### Chat message

1. `ChatViewModel` calls `SendAgentMessageUseCase`.
2. Use case appends user row via `ChatRepository`, calls `NanoRepository.sendChat`, appends assistant row.
3. `NanoRepository` opens `NanoClient` from saved settings (Bearer auth, 120s timeout).

### Connection test

1. `SettingsViewModel` calls `ProbeConnectionUseCase` with draft URL/key.
2. Use case runs health + wake; on success `SettingsRepository.save(verified = true)`.

## Adding a feature

1. **API** — extend `NanoClient` + DTOs in `data.remote`; expose via `NanoRepository`.
2. **Domain** — add models or a use case if multiple repositories are involved.
3. **UI** — new package under `ui.<feature>/` with screen + ViewModel + `*UiState` data class.
4. **DI** — register constructor deps in `NanoAppContainer` and `NanoViewModelFactory`.
5. **Navigation** — add route in `ui.navigation.NanoNavHost`.

Do **not** call `NanoClient` from ViewModels or Composables.

## Testing strategy

| Target | Location |
|--------|----------|
| URL normalization, DTO → domain mapping | `app/src/test/.../data/remote` or `domain` |
| Use cases | `app/src/test/.../domain/usecase` with fake repositories |
| ViewModels | Optional; fake use cases |

## Future splits (when needed)

- **Gradle `:core:domain`** — if you ship a native Sailfish/QML client sharing use cases.
- **Hilt** — replace manual `NanoAppContainer` when constructor list grows.
- **`:feature:*` modules** — when APK size or team parallelism demands it.

For the current scope, one app module + package boundaries is the right balance.