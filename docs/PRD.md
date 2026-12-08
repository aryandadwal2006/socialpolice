# Product requirements

**Status:** Draft v0.1  
**Date:** 2026-12-08  
**Product:** SocialPolice (working name)  
**Initial platform:** Android

## 1. Product statement

SocialPolice helps a person stay reachable without remaining continuously available to algorithmic feeds. It measures attention spent in selected apps, introduces user-configured friction at the moments when habitual opening happens, and protects intentional access to useful social functions.

Long-term, it becomes a user-controlled social agent that filters incoming information and handles low-risk routine work. That long-term capability must not distort the first-release scope.

## 2. Problem

The current interaction pattern is fragmented:

- The user opens a social app for a message, then gets pulled into a feed.
- Important conversations are mixed with memes, reactions, group noise, promotions, and algorithmic recommendations.
- App-level timers are too coarse when users still need direct messages or a specific shared post.
- Notification volume creates pressure to reopen apps just to check whether anything important happened.
- Existing focus tools generally measure or block use. They do not maintain a durable, user-governed model of the user's social obligations and relationships.

The product should optimize **meaningful connection per unit of attention**, not maximize app opens, notifications, streaks, or time in the product.

## 3. Target user and jobs to be done

### Primary user

An Android user who wants to keep social applications installed and remain reachable, but wants fewer habitual checks and less unplanned consumption.

### Jobs

- When I open Instagram to answer a DM, help me avoid being pulled into Reels or Explore.
- When I hit my planned limit, give me a pause and an intentional choice rather than an unexplained hard wall.
- When I want to focus or sleep, enforce the boundary I configured.
- When I review my day, show where time went and whether my behavior matched my own goals.
- In a later release, tell me which incoming interactions actually require me, instead of forwarding every notification.

## 4. Product principles

1. **Useful access over blanket abstinence.** Preserve messaging and intentional use where technically possible.
2. **Friction before punishment.** Prefer a pause, session budget, or deliberate override to shame or punitive language.
3. **User-defined boundaries.** Users choose apps, times, limits, and exceptions.
4. **Local-first.** Do not collect message content to solve an app-usage problem.
5. **Explainable enforcement.** Every block or prompt identifies the rule that caused it.
6. **No manipulative retention.** No infinite feed, streak anxiety, guilt, or engagement-maximizing notifications.
7. **Progressive permissions.** Ask for each sensitive permission only when the user enables the associated feature.
8. **Human control.** Automation must have a visible scope, an activity log, a pause switch, and a revocation path.

## 5. Product scope by release

| Capability | MVP | Follow-up | Long-term |
|---|---:|---:|---:|
| Select social apps to monitor | Yes | | |
| Per-app daily time budgets | Yes | | |
| Session duration limits | Yes | | |
| Schedules and focus windows | Yes | | |
| Intentional-open pause | Yes | | |
| Usage dashboard and trends | Yes | | |
| App-level intervention | Yes, after feasibility test | | |
| Selective Reels/Shorts/Explore filtering | Technical prototype | Yes | |
| Keep direct messaging available | Target outcome; platform-specific | Yes | |
| Notification triage and digests | | Prototype | Yes |
| Shared reel classification | | User-forwarded content prototype | Yes |
| Reaction suggestions | | Yes | |
| Auto-reaction via supported API | | Limited pilot | Yes |
| Reply drafts and style preferences | | Prototype | Yes |
| User-controlled social history | | Prototype | Yes |
| Auto-send replies | No | Narrow allowlisted pilot only | Possibly |
| Dating and first-contact outreach | No | User-approved drafting only | Carefully bounded |
| Gmail and Calendar | No | Read-only pilots | Scoped actions |
| Voice assistant | No | | Yes |
| AI meeting representative | No | | Research only |

## 6. MVP functional requirements

### FR-01: App selection

The user can view installed launchable apps and select which ones are considered distracting. The product must not upload the installed-app inventory. App labels and package identifiers remain local.

### FR-02: Usage measurement

The app records foreground usage intervals for selected apps, derives total time and session counts, and handles device restarts, timezone changes, daylight-saving changes, and missing usage events.

Usage data must be visibly distinguished from estimates. The UI must not imply second-level accuracy if the underlying Android event stream does not provide it.

### FR-03: Daily budgets

For each selected app, the user can set a daily budget. Defaults should be optional and must not be presented as scientifically optimal.

### FR-04: Session budgets

The user can set a maximum duration for one visit, a cooldown between visits, and an intentional-open pause.

### FR-05: Schedules

The user can create recurring focus windows, such as study, work, sleep, or custom hours. Schedules operate locally and must survive process death and reboot.

### FR-06: Intervention

When an applicable rule is crossed, the product shows the user:
- which application triggered the intervention,
- the rule and current usage,
- a clear next step,
- a time-bounded override where allowed,
- a way to pause or change the rule.

A bypass is an explicit user action, not an error state. Emergency and accessibility needs must not be trapped behind punitive friction.

### FR-07: Insights

The home screen and insights screen show:
- today's usage by selected app,
- usage against the user's own budgets,
- number of sessions,
- the most-used periods,
- seven-day trends,
- overrides and rule effectiveness.

Avoid speculative metrics such as “hours of life recovered” unless the calculation and assumptions are disclosed.

### FR-08: Permission management

The product explains each permission before opening Android Settings. It reports whether permission is enabled, provides a re-check action, and degrades gracefully when permission is withdrawn.

### FR-09: Privacy controls

The user can delete all local usage records and reset rules. The MVP does not need sign-in, analytics accounts, or remote sync.

## 7. Non-functional requirements

- **Reliability:** usage totals must be reconciled after process restarts and missed polling intervals.
- **Battery:** monitoring must be event-driven where possible and must not create a rapid polling loop.
- **Performance:** dashboard should render from local aggregates without blocking on usage queries.
- **Privacy:** no message text, notification text, contact list, screen content, or API key is captured in MVP.
- **Transparency:** permission state and monitoring state are visible.
- **Resilience:** if enforcement cannot reliably detect the foreground app on a device, the product must report that limitation rather than claim protection.
- **Testability:** domain rules should be testable without Android framework dependencies.

## 8. Success metrics

### Primary outcome

Change in daily time spent in the user's selected distracting apps, measured against an initial baseline and interpreted alongside user satisfaction.

### Supporting metrics

- Median reduction in unplanned sessions.
- Proportion of focus windows completed.
- Percentage of interventions followed by an intentional choice.
- Override frequency and reasons.
- Seven-day and thirty-day retention.
- Permission onboarding completion and revocation.
- False-positive intervention rate.
- Battery impact and missed-event rate.

Do not optimize solely for a lower usage number. A user who intentionally spends more time messaging close friends may be better served than a user who blocks all social apps.

## 9. MVP acceptance criteria

The MVP is ready for a controlled beta when:

1. A user can configure a selected app and daily limit without creating an account.
2. Usage totals reconcile with Android's available usage history within a documented tolerance.
3. A configured schedule remains active across app restarts and reboots.
4. An intervention names the triggering rule and supports a clear override.
5. Permission removal is detected and explained.
6. The app remains useful when intervention permissions are unavailable.
7. Local history can be deleted from the app.
8. There are no network requests containing usage or message content.
9. The app has been tested on Pixel, Samsung, and at least one aggressive battery-management OEM.
10. The chosen enforcement method has passed a Google Play policy review before public release.

## 10. Explicit non-goals for MVP

- Reading or sending DMs.
- Capturing screen contents.
- Emulating the user in conversations.
- Auto-liking, auto-following, or auto-reacting.
- Cold outreach, dating automation, or bulk email.
- Cloud-synced social graphs.
- A chatbot that competes with the phone's primary assistant.
- Desktop or iOS parity.
