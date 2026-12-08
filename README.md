# SocialPolice

**Working product thesis:** your social life, without the scroll.

SocialPolice is a personal social-life management agent. It should reduce the attention consumed by social platforms while preserving the interactions that matter: messages, plans, close relationships, useful content, and real-world commitments.

The name is a working project name, not a locked brand decision. The product is not a new social network and should not become another feed.

## Product direction

Build in layers, not as a giant all-at-once assistant:

1. **Attention control (first release):** understand app usage, set limits, add intentional friction, schedule focus, and preserve access to useful parts of social apps.
2. **Social intelligence:** classify incoming notifications and shared media, summarize conversations, maintain user-controlled social context, and identify messages that need a human.
3. **Personal agent:** prepare replies, react to supported shared content, coordinate plans, and integrate with email and calendars through official, consent-based APIs.
4. **Life coordination:** voice interaction, outbound decision requests, meeting coordination, and disclosed AI delegates.

The first release is an Android-first friends-only social experience inspired by SocialLite's feature-level filtering. The architecture should leave clean extension points for later capabilities, but the first release must not depend on an LLM, cloud account, or access to private messages.

## First-release scope

- Select distracting apps and set per-app daily budgets.
- Configure session limits, schedules, cooldowns, and intentional-open friction.
- Run focus sessions with explicit, reversible emergency overrides.
- Track foreground app usage and produce local daily/weekly insights.
- Prototype selective feature blocking (for example, Reels/Shorts/Explore while retaining messaging) as a separately gated capability.
- Make permissions understandable and optional. The user can inspect, pause, and revoke every form of monitoring.

**Not in the first release:** AI auto-replies, message scraping, social impersonation, dating outreach, mass email, calendar mutation, voice calls, cloud social history, or meeting avatars.

## Core product principle

> Automate attention management first. Automate communication only later, with explicit permissions, bounded authority, auditability, and human approval for consequential actions.

Never silently impersonate the user. Never initiate contact, make commitments, send bulk outreach, or handle sensitive conversations merely because a model predicts it is appropriate.

## Planning documents

- [Product requirements and MVP definition](docs/PRD.md)
- [System architecture](docs/ARCHITECTURE.md)
- [UX and interaction specification](docs/UX_SPEC.md)
- [Future AI and social-agent design](docs/AI_AGENT_VISION.md)
- [Platform constraints and competitive landscape](docs/PLATFORM_CONSTRAINTS.md)
- [Roadmap, validation gates, and risks](docs/ROADMAP_AND_RISKS.md)
- [Friends Mode product and implementation specification](docs/FRIENDS_MODE.md)

## Android application

Open the repository in Android Studio and sync the Gradle project. The initial application lives in `app/` and uses Kotlin, Jetpack Compose, Material 3, and Preferences DataStore. The project pins Android Gradle Plugin 9.3.0, Kotlin Compose Compiler plugin 2.5.0, Gradle 9.5.0, and Compose BOM 2026.12.00. The Gradle wrapper properties are present; generate wrapper scripts/JAR through Android Studio or `gradle wrapper --gradle-version 9.5.0` if your environment requires them.

## Initial technical direction

- **Platform:** Android first.
- **App:** Kotlin, Jetpack Compose, single-activity architecture.
- **Architecture:** modular monolith, unidirectional data flow, ViewModels, repositories, domain use cases.
- **Local data:** Room + DataStore.
- **Background work:** WorkManager for deferrable work; only use a foreground service where the platform permits and the user can see why it is running.
- **Dependency injection:** Hilt or constructor injection.
- **MVP backend:** none required. Local-first by default.
- **Future integrations:** provider-neutral LLM adapters, official social APIs, Gmail API, Google Calendar API.

## Current status

Android project initialized with a native Jetpack Compose interface, locally persisted Instagram mode preferences, and Home / Modes / Activity / Settings navigation. Friends Mode, Messages Only, Friends + Stories, Strict, and custom filter settings are represented in the UI. Native Instagram filtering is **not connected yet**; the current build is a functional settings/UI prototype. The next implementation task is a narrowly scoped Android AccessibilityService feasibility prototype, with explicit user disclosure and a device compatibility test matrix.

## Non-negotiable principles

1. User owns the rules and can override them.
2. No private message content is collected in the MVP.
3. No data leaves the device in the MVP.
4. No hidden background surveillance.
5. No accessibility-based autonomous AI agent.
6. No fake engagement, deceptive impersonation, spam, or platform-policy workarounds.
7. Show why an intervention happened and provide an undo or pause path.
8. Measure meaningful outcomes, not just time inside SocialPolice.
