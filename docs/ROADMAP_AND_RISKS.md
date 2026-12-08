# Roadmap, validation gates, and risks

**Status:** Draft v0.1  
**Planning rule:** validate the highest-risk platform assumptions before expanding scope.

## 1. Roadmap overview

~~~mermaid
flowchart LR
    P0["0 · Product and platform validation"]
    P1["1 · Attention MVP"]
    P2["2 · Selective feed control"]
    P3["3 · Notification intelligence"]
    P4["4 · Social context and drafts"]
    P5["5 · Connected life coordinator"]
    P0 --> P1 --> P2 --> P3 --> P4 --> P5
~~~

Each phase has an explicit exit gate. Do not move forward merely because code is complete.

## 2. Phase 0 — product and technical validation

### Product work

- Interview target users about current app usage, blockers, and the difference between useful messaging and compulsive browsing.
- Compare the SocialLite experience against Android Digital Wellbeing and existing blocker apps.
- Validate whether users want app-level limits, feature-level filtering, or both.
- Test the working name and the non-punitive positioning.

### Engineering spike

Build throwaway prototypes for:
- UsageStatsManager usage measurement.
- Foreground transition detection.
- App intervention with the candidate permission strategy.
- Reboot and process-death recovery.
- Selective blocking of one target surface in one social application.
- Accessibility/overlay policy and store feasibility.

### Exit gate

We know which intervention mechanism is technically reliable, which functions need special permissions, and which functionality can be distributed through Google Play. If feature-level blocking is not viable under policy or device constraints, the MVP scope must fall back to soft friction and usage-based rules.

## 3. Phase 1 — attention-management MVP

### Build

- Onboarding and progressive permission setup.
- Local app selection.
- Usage tracking and reconciliation.
- Per-app daily budgets.
- Session duration and cooldown.
- Focus schedules.
- Intentional-open pause.
- Rule explanation and timed override.
- Today dashboard and seven-day insights.
- Local data reset/export.

### Exit gate

- Usage and intervention correctness validated on target devices.
- Battery impact acceptable.
- No private content leaves the device.
- Permission explanations tested with real users.
- Every rule can be paused or overridden.
- Store-policy review complete.

## 4. Phase 2 — selective feed control

Goal: preserve direct communication while reducing high-consumption surfaces.

Potential capabilities:
- Block or intercept Reels/Shorts/Explore entry points.
- Permit the user to open a directly shared item without enabling endless next-item navigation.
- Add app-specific profiles, such as Messages only, Posting window, or Normal access.
- Track feature-level interventions separately from app-level usage.

Implementation must be platform-specific. Do not assume Instagram, YouTube, TikTok, and Snapchat expose equivalent UI or APIs.

### Exit gate

- Feature recognition has a low false-positive rate.
- Direct messaging remains usable in tested flows.
- The feature works across supported app versions and target OEMs.
- Users can understand and override the intervention.
- Google Play and third-party platform policies have been reviewed.

## 5. Phase 3 — notification intelligence

### Build

- Optional NotificationListenerService integration.
- Per-app and per-category notification consent.
- Local event normalization.
- Notification grouping and deduplication.
- Rules for VIP senders and quiet hours.
- AI summary/classification behind a separate opt-in.
- Needs-you, Suggested, and Digest queues.
- User corrections and priority controls.

Start with notification content only. Do not assume the notification listener has full conversation context or access to media.

### Exit gate

- Important-event recall is measured.
- False negatives and false positives are reviewed.
- Urgent/uncertain events are not silently dropped.
- User can inspect, delete, and disable notification history.
- BYOK and on-device inference are independently tested.

## 6. Phase 4 — social context and reply drafts

### Build

- User-forwarded reel/media classification.
- Suggested reactions.
- Contact priority and user-approved social memory.
- Reply drafts with style settings.
- Action review queue and immutable action history.
- Connector capability registry.
- First official social API integration, selected based on actual eligible user accounts.

### Exit gate

- Memory has provenance, retention, edit, export, and deletion.
- Reply drafts are factually grounded and clearly labelled.
- All connector actions are permission-scoped.
- No unsupported personal-account automation is marketed.
- No send action can execute without an explicit permitted path.

## 7. Phase 5 — connected life coordinator

Only after the social agent is trusted:

- Google Calendar read-only availability.
- User-approved event creation and updates.
- Gmail draft creation and explicit send approval.
- Task and follow-up extraction.
- Voice briefings and decision requests.
- Narrow, user-configured routine automation.
- Disclosed meeting representative research.

Dating assistance should focus on drafting, scheduling, and helping the user act intentionally. First-contact messages and relationship decisions remain human-approved.

## 8. Cross-phase quality gates

Every release must pass:

- Security review.
- Privacy and permission review.
- Platform policy review.
- Battery and performance tests.
- Accessibility tests.
- Data deletion test.
- Permission revocation test.
- Crash and process-death recovery test.
- User testing for comprehension and perceived control.

## 9. Risk register

| Risk | Severity | Mitigation |
|---|---|---|
| Android foreground detection is delayed or inconsistent | High | Feasibility spike, reconciliation, supported-device matrix, soft fallback |
| Accessibility API policy blocks a desired implementation | High | Narrow service use, explicit consent/declaration, no agentic UI automation, policy review |
| Third-party app UI changes break selective filtering | High | Per-app adapters, compatibility tests, graceful disable, no dependency on private APIs |
| Users distrust notification/message access | High | Progressive permissions, local-first processing, clear data map, per-source controls |
| LLM misses an important message | High | High-recall policy, uncertainty routing, emergency exceptions, review queue |
| LLM sends an inappropriate reply | Critical | Draft-first, allowlists, human approvals, sensitive-topic policy, audit log |
| Platform APIs do not permit personal-account messaging | High | Capability registry, official APIs only, market honestly |
| User API keys are leaked or abused | High | Keystore-backed local encryption, no source-control secrets, cost limits, key revocation |
| Feature scope overwhelms the first release | High | Release gates and strict MVP non-goals |
| Product feels punitive or becomes another attention sink | Medium | Calm UX, no streaks/feed, user-defined rules, minimal notification cadence |
| Usage metrics are inaccurate | Medium | Mark estimates, reconcile, show confidence/tolerance, test on OEMs |
| Privacy data accumulates indefinitely | High | Data minimization, retention expiry, per-contact deletion, export and reset |

## 10. First engineering backlog

The first tickets should be:

1. Create the Kotlin Android project and Compose navigation shell.
2. Implement a UsageStatsManager adapter and permission state model.
3. Build a local usage reconciliation test harness.
4. Create the pure Kotlin RuleEngine with unit tests.
5. Prototype intervention mechanisms behind an interface.
6. Test target devices and document the supported matrix.
7. Build the onboarding and Today screen only after the usage model is stable.

Do not start with an LLM integration, a backend, or a large multi-screen design system. The critical uncertainty is the reliability and distribution feasibility of app intervention.
