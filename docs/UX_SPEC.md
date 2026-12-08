# UX and interaction specification

**Status:** Draft v0.1  
**Design objective:** calm, fast, low-attention software.

## 1. UX positioning

SocialPolice should feel like a quiet control panel, not another social network. It should not use engagement loops, feeds, streaks, social comparison, guilt, or noisy reminders to keep the user inside the product.

The main emotional outcome is: **I know what is happening, I am in control, and I do not need to keep checking.**

## 2. Information architecture

### Primary navigation

Use four bottom-navigation destinations:

1. **Today** — usage summary, current budget, and quick actions.
2. **Focus** — start a session, view active focus, and manage schedules.
3. **Apps** — selected apps and their individual rules.
4. **Insights** — day/week trends and intervention effectiveness.

Settings is reached through the top app bar. Avoid a fifth navigation destination until the future Social Inbox is real.

### Future information architecture

When social triage exists, introduce a distinct **Inbox** destination. Do not turn Today into a notification feed. Keep the number of visible primary destinations small and explain the distinction between app-usage controls and social events.

## 3. Onboarding

Onboarding should be short and progressive. Do not request all permissions on the first launch.

### Step 1 — Value proposition

Headline: **Stay connected. Stop getting pulled in.**

Explain that the app helps control selected apps and does not need message content to measure usage.

Primary action: Set up my limits.

### Step 2 — Choose apps

Show launchable installed apps with search and category groupings. The list is local. Include a clear explanation that selection is used to measure and apply rules only on this device.

No preselected apps. Allow the user to skip and explore.

### Step 3 — Establish a baseline

Offer two paths:
- Use available recent device usage as a starting point, with a clear statement that this is historical data.
- Set a target manually.

Never claim the user's current average is known if the required permission has not been granted.

### Step 4 — Configure the first rule

For each selected app, ask for:
- daily budget,
- optional session length,
- optional schedule,
- intervention style: gentle pause, timed session, or restricted window.

Do not frame any default target as a medical or scientifically validated recommendation.

### Step 5 — Explain and request usage access

Explain exactly what Android usage access exposes, why it is needed, what stays on the device, and how to revoke it. Only then open the system Settings screen.

Request intervention-specific permission separately and only after the user enables the corresponding feature.

### Step 6 — Permission check

Return to SocialPolice and show:
- enabled permissions,
- missing permissions,
- what features work without each permission,
- a button to retry the system settings flow.

The product must remain useful in a read-only or soft-friction mode if hard enforcement is unavailable.

## 4. Screen specifications

### 4.1 Today

Purpose: answer three questions in under five seconds:
- How much social-app time have I used?
- Am I within my own plan?
- What should I do next?

Layout:
- Top bar: date label, greeting-free title, settings icon.
- Main card: total selected-app time today against the user's budget.
- Supporting line: remaining budget or overage.
- App breakdown: three most-used selected apps with minutes and progress.
- Quick actions: Start focus, Adjust limits, View insights.
- Small status line: monitoring active / permission needs attention.

Avoid a large motivational score. A progress indicator should represent the user's configured budget, not an opaque judgement about the person.

### 4.2 Apps

Purpose: let the user inspect and edit exactly what is being monitored.

Each row:
- app icon and name,
- today's usage,
- configured daily budget,
- enabled/paused state.

App detail:
- daily budget control,
- session budget,
- cooldown,
- schedule,
- intervention mode,
- exception handling,
- delete/reset rule.

Show the currently active rule in plain language before the user edits it.

### 4.3 Focus

Purpose: start a deliberate, time-bounded focus period.

Presets can include 25 minutes, 50 minutes, and custom duration, but must remain editable.

Focus setup:
- duration,
- selected rules,
- optional allowed apps,
- end time,
- notification behavior if a later release adds notification access.

Active focus:
- remaining time,
- protected apps,
- end-focus action,
- emergency override.

Do not make the timer a game. The objective is a useful boundary, not a streak.

### 4.4 App-open intervention

This is the highest-sensitivity UX moment. It should be brief and explainable.

Example copy:

**You planned 30 minutes today.**  
You've used 28 minutes in Instagram.

Actions:
- **Open for 5 minutes** — explicit, time-bounded pass.
- **I'm done for now** — return to previous task.
- **Change my limit** — open the rule editor.

When the daily limit is exhausted, say when access is expected to resume. Do not use shame language such as “You failed” or “You wasted your day”.

Never trap the user in a blocking surface. Keep emergency access and a route to disable a broken rule.

### 4.5 Insights

Show:
- daily and seven-day usage,
- app-by-app distribution,
- number and length of sessions,
- time-of-day patterns,
- number of interventions,
- override frequency.

Give context for trends. Do not imply correlation is causation or that an app caused a particular mood.

### 4.6 Settings and privacy

Sections:
- monitoring and permissions,
- schedules and timezone,
- data storage and deletion,
- export usage history,
- appearance,
- diagnostics,
- about and policies.

For each permission, include purpose, data accessed, feature affected, current status, and revocation instructions.

## 5. Future Social Inbox UX

Do not build this into MVP, but preserve a future route in the architecture.

The Inbox should have three queues:

- **Needs you:** decisions, direct questions, urgent or time-sensitive plans.
- **Suggested:** messages where a reply may help, with an optional draft.
- **Digest:** FYI messages, routine group chat activity, memes, and low-priority updates.

Each item should show:
- sender and source application,
- concise summary,
- reason it was surfaced,
- confidence or uncertainty where material,
- suggested action,
- original notification/source reference when available.

Actions:
- Open original conversation.
- Draft a reply.
- Mark as handled.
- Snooze.
- Change priority for this contact.
- Correct the classifier.

Never present a model-generated summary as the verbatim message. Visually distinguish source content from interpretation.

## 6. Visual design direction

### Personality

Quiet, precise, mature, and non-judgmental. Avoid police tape, alarms, punitive red, gamified badges, and childish illustrations despite the working name.

### Theme

Use Material 3 foundations with:
- restrained neutral surfaces,
- one calm primary accent,
- semantic color only for meaningful states,
- strong text contrast,
- optional dark theme,
- system dynamic color where it improves consistency.

A final palette and type scale should be chosen after a clickable prototype, not hard-coded into the data layer.

### Components

Build reusable components:
- usage progress card,
- app usage row,
- budget editor,
- schedule chip,
- focus timer,
- intervention sheet,
- permission status row,
- weekly usage chart,
- empty and error states.

### Motion

Use short transitions only to communicate state changes. Avoid animated counters, reward confetti, or attention-grabbing motion.

## 7. Accessibility and usability

- Minimum 48 dp touch targets.
- Support system font scaling.
- Do not communicate status by color alone.
- Support TalkBack and keyboard navigation where applicable.
- Use clear labels for icons.
- Avoid time pressure in override controls.
- Provide a direct route to disable a misconfigured rule.
- Ensure the app remains usable with permissions denied.

## 8. Usability validation

Test these tasks with users who do not know the implementation:

1. Select Instagram and set a daily limit.
2. Understand why the app asked for usage access.
3. Start a focus session.
4. Override an intervention for five minutes.
5. Pause monitoring.
6. Find and delete usage history.

Observe completion rate, errors, permission comprehension, perceived judgement, and whether users can find the override without help. A beautiful screen is not sufficient if the user cannot understand its authority.
