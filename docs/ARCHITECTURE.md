# System architecture

**Status:** Draft v0.1  
**Scope:** Android-first attention-management MVP, with explicit extension points for a future social agent.

## 1. Architecture decisions

- Build a **native Android app** using Kotlin and Jetpack Compose.
- Use a **modular monolith**, not microservices. The first release has one process, one local database, and no required backend.
- Follow unidirectional data flow: UI emits actions, ViewModels expose immutable UI state, use cases implement business rules, repositories hide storage and Android APIs.
- Store usage data and rules locally. No account or cloud dependency in MVP.
- Keep Android platform APIs behind interfaces so domain logic can be tested and future platform changes are localized.
- Do not use an LLM for first-release enforcement. Deterministic user-defined rules are more predictable, cheaper, easier to test, and easier to explain.

## 2. Logical architecture

~~~mermaid
flowchart TB
    subgraph UI["Presentation · Jetpack Compose"]
      Today["Today dashboard"]
      Apps["App rules"]
      Focus["Focus session"]
      Insights["Insights"]
      Settings["Settings & permissions"]
    end

    subgraph Domain["Domain layer · pure Kotlin"]
      Usage["Usage aggregation"]
      Rules["Rule evaluator"]
      Session["Focus/session manager"]
      InsightsLogic["Insights and trends"]
    end

    subgraph Data["Data layer"]
      Repos["Repositories"]
      Room["Room database"]
      Store["DataStore preferences"]
    end

    subgraph Android["Android platform adapters"]
      UsageAPI["UsageStatsManager adapter"]
      Monitor["Monitoring coordinator"]
      Intercept["Intervention adapter · feasibility gated"]
      Work["WorkManager / reboot recovery"]
    end

    Today --> Usage
    Apps --> Rules
    Focus --> Session
    Insights --> InsightsLogic
    Usage --> Repos
    Rules --> Repos
    Session --> Repos
    InsightsLogic --> Repos
    Repos --> Room
    Repos --> Store
    UsageAPI --> Monitor
    Monitor --> Usage
    Monitor --> Intercept
    Work --> Monitor
    Intercept --> Rules
~~~

The intervention adapter is intentionally isolated. Its implementation must be selected after a device and policy feasibility spike. Do not couple the domain engine to AccessibilityService, overlays, or a particular OEM.

## 3. Proposed Android stack

| Concern | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose initially; evaluate Navigation 3 as the screen graph grows |
| State | ViewModel + StateFlow + lifecycle-aware collection |
| Async | Kotlin Coroutines and Flow |
| Local relational data | Room |
| Simple preferences | DataStore |
| Background deferrable work | WorkManager |
| DI | Hilt if multi-screen/service complexity warrants it; otherwise constructor injection |
| Tests | JUnit, coroutine test, Compose UI tests, instrumentation tests, Macrobenchmark |
| Networking | None required in MVP |
| Secrets | Android Keystore-backed encryption when integrations arrive |

These choices align with Android's current architecture recommendations for layered architecture, Compose, state holders, unidirectional data flow, dependency injection, and testing. See [Android app architecture recommendations](https://developer.android.com/topic/architecture/recommendations).

## 4. Suggested project structure

~~~text
app/
  src/main/
    java/.../socialpolice/
      app/
      navigation/
      platform/
        usage/
        intervention/
        permissions/
        reboot/
      core/
        model/
        database/
        datastore/
        design/
        common/
      feature/
        onboarding/
        today/
        appselection/
        apprules/
        focus/
        insights/
        settings/
      domain/
        usage/
        rules/
        focus/
        insights/
  src/test/
  src/androidTest/
docs/
~~~

Keep modules as packages first. Split into Gradle modules only when build times, ownership, or dependency boundaries justify it. Premature module proliferation slows a solo project.

## 5. Main runtime components

### 5.1 UsageStatsDataSource

Wraps Android's UsageStatsManager APIs.

Responsibilities:
- Check whether usage access is granted.
- Query usage events and aggregate statistics.
- Convert platform events into domain-neutral events.
- Handle null/empty results and the event-retention window.
- Avoid assuming every device exposes identical timing precision.

The PACKAGE_USAGE_STATS permission is special access granted by the user through Settings. The app must explain this before opening the system settings screen. The official API provides queryEvents, queryUsageStats, and related methods: [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager).

### 5.2 UsageMonitoringCoordinator

Coordinates foreground observation while the user has enabled monitoring.

Responsibilities:
- Maintain a checkpoint for the last reconciled timestamp.
- Process only the new event range where possible.
- Reconcile with aggregate usage periodically.
- Persist open/closed session state safely.
- Recover after process death and device reboot.
- Prevent duplicate sessions and negative durations.

Do not poll continuously at a tight interval. Use a measured, battery-aware strategy. WorkManager is appropriate for deferrable reconciliation, not millisecond-level foreground detection.

### 5.3 RuleEngine

Pure Kotlin component that evaluates:
- app daily budget,
- session budget,
- cooldown,
- schedule,
- allowed windows,
- user overrides,
- exception apps.

Inputs are explicit domain events and current rule state. Outputs are deterministic decisions such as ALLOW, PROMPT, START_COOLDOWN, or BLOCK. It should return an explanation object, not just a Boolean.

### 5.4 InterventionController

Platform boundary for showing an intervention when a rule says one is required.

Possible mechanisms have different limitations:
- Android usage events can support usage measurement and some foreground detection, but are not a guaranteed real-time blocking callback.
- An overlay needs user-granted SYSTEM_ALERT_WINDOW permission and has system-level UX and Play review implications.
- AccessibilityService can expose window/content events, but it is highly sensitive and must not become a general-purpose UI automation or autonomous-agent mechanism.
- Android's own Digital Wellbeing timers and Focus Mode can be recommended as a fallback when reliable custom enforcement is unavailable.

**Do not ship a claimed hard blocker until the selected mechanism is validated on real devices and reviewed against current Play policy.** The app must offer a soft-friction mode as a fallback.

## 6. Local data model

Use stable IDs and store timestamps in UTC. Keep timezone information for interpreting recurring rules and daily boundaries.

### AppTarget

- id
- packageName
- displayName
- category
- isEnabled
- createdAt

### UsageSession

- id
- appTargetId
- startedAt
- endedAt
- durationMillis
- source
- isEstimated
- reconciliationStatus

### UsageCheckpoint

- id
- lastProcessedEventAt
- lastAggregateSyncAt
- deviceBootId or equivalent reboot marker

### FocusRule

- id
- appTargetId nullable for global rules
- dailyBudgetMillis
- sessionBudgetMillis
- cooldownMillis
- scheduleId
- interventionMode
- isEnabled

### Schedule

- id
- name
- daysOfWeek
- startLocalTime
- endLocalTime
- timezonePolicy
- isEnabled

### FocusSession

- id
- startedAt
- plannedEndAt
- endedAt
- state
- overrideCount

### OverrideEvent

- id
- ruleId
- createdAt
- durationMillis
- reasonCode

### DailyUsageAggregate

- localDate
- appTargetId
- totalDurationMillis
- sessionCount
- estimatedDurationMillis
- lastCalculatedAt

Avoid storing raw notification or screen content in these MVP tables.

## 7. Future social-agent architecture

When social triage is introduced, add it as a separate bounded subsystem. Do not place LLM calls inside the app-usage RuleEngine.

~~~mermaid
flowchart LR
    Sources["User-forwarded links · Opt-in notifications · Official APIs"]
      --> Intake["Connector adapters"]
      --> Normalize["Event normalization and redaction"]
      --> Classify["Classification and priority"]
      --> Context["User-approved social memory"]
      --> Decision["Policy and action planner"]
      --> Queue["Human intervention queue"]
      --> User["User review"]
      --> Execute["Approved action adapters"]
    LLM["Provider-neutral LLM gateway"] --> Classify
    LLM --> Context
    LLM --> Decision
    Audit["Action audit log"] --- Decision
    Audit --- Execute
~~~

Key design constraints:
- Every connector has its own permission scope and revocation state.
- Every event records its source and capture method.
- A model proposes classifications and drafts; a deterministic policy layer decides which actions are permitted.
- The user can inspect the evidence behind a priority score.
- Actions are idempotent where possible and always logged.
- No silent fallback from official API to UI scraping or Accessibility automation.

## 8. Future connector interface

Design a provider-neutral boundary:

- SocialEventSource: reads events the user authorized.
- ContentClassifier: classifies user-forwarded or otherwise permitted media.
- LLMProvider: calls a user-configured provider.
- ReplyDraftProvider: creates drafts with references to relevant user-approved context.
- ActionCapabilityRegistry: declares which actions each provider/account supports.
- ActionExecutor: executes only permitted, approved actions.
- AuditRepository: stores every proposed and executed action.

Do not assume all social platforms support the same capabilities. A connector must advertise read, draft, send, react, and schedule independently.

## 9. Backend evolution

A backend is not required for MVP. Introduce one only when a real feature needs cross-device sync, webhooks, shared configuration, or provider OAuth secrets that cannot safely live in the app.

Possible later services:
- OAuth/account connection service.
- Encrypted sync and backup.
- Webhook ingestion and deduplication.
- Notification/event queue.
- LLM orchestration with explicit data routing.
- Calendar/email job scheduler.
- Audit and consent service.

Avoid putting all private content into a central cloud database. Prefer minimal metadata and user-controlled retention.

## 10. Reliability and observability

Measure local app performance without collecting private content:
- missed usage-event intervals,
- session reconciliation differences,
- service restarts,
- monitoring permission state,
- intervention false positives,
- battery usage,
- crash-free sessions.

Telemetry must be opt-in and aggregate. Debug logs must redact package identifiers if the user has enabled a privacy mode, and must never print messages, notification bodies, credentials, or model prompts.
