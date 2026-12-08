# Platform constraints and competitive landscape

**Research date:** 2026-12-08  
**Purpose:** distinguish product ambition from capabilities the platforms actually expose.

## 1. Competitive reality

The broad idea is not unprecedented. There are existing products in both halves of the product.

| Product | Existing overlap | Implication |
|---|---|---|
| SocialLite | Removes or limits addictive surfaces such as Reels, Shorts, Explore, recommendations, and feeds while preserving supported messaging flows | A basic feed blocker is not differentiation. The product must add attention intelligence and user-controlled social coordination. |
| AI Notifications | Summarizes notifications across messaging and social apps, keeps notification history, offers reply suggestions, and lists on-device and BYOK/cloud options | Notification summarization and suggested replies already exist. The differentiated layer is priority policy, durable user-approved context, and bounded actions integrated with attention control. |
| ScreenZen / one sec / Opal / AppBlock | App limits, schedules, pauses, and blocking/friction patterns | The usage-management layer is an established category. Reliability, selective access, privacy, and social context are the opportunity. |
| Android Digital Wellbeing | Built-in app timers and Focus Mode | We should not rebuild a weaker usage dashboard. The product must preserve useful social access and add context-aware control. |

The product thesis is therefore not “first app of its kind.” A defensible claim is: **a social attention manager that can evolve into a permissioned personal social agent.**

## 2. Android usage measurement

Android's UsageStatsManager exposes app usage history and usage events. Access to other applications' usage data requires special user-granted usage access via Settings.

Design implications:
- Usage measurement is viable on Android without reading message content.
- The event stream and aggregate statistics have different accuracy and timing properties.
- Event history is retained for a limited period, so the app must reconcile data and store its own local aggregates.
- It is not a guarantee of a real-time callback that can always intercept an app launch.
- OEM battery management and process lifecycle can affect monitoring.

Official reference: [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager).

## 3. Android intervention mechanisms

### Usage access

Useful for measuring time and observing usage events. It is not by itself a hard-blocking API.

### Notification listener

NotificationListenerService can receive callbacks when notifications are posted or removed. The user must enable notification access through system settings. Notifications can contain private message content, so a future feature needs a prominent disclosure, minimal retention, and explicit consent.

Official reference: [NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService).

### Overlay permission

SYSTEM_ALERT_WINDOW allows an app to show application overlay windows after the user grants special access. Android describes this as a capability that very few apps should use and intended for system-level interaction. Treat overlay-based intervention as a carefully evaluated option, not a guaranteed implementation.

Official references: [Manifest permissions](https://developer.android.com/reference/android/Manifest.permission) and [Settings.canDrawOverlays](https://developer.android.com/reference/android/provider/Settings#canDrawOverlays(android.content.Context)).

### AccessibilityService

Accessibility services can observe window and UI events and are used by some digital-wellbeing tools for feature-level blocking. This is a sensitive permission.

Current Google Play policy states that Accessibility API cannot be used to bypass platform security/privacy controls or to power an app that autonomously initiates, plans, and executes actions or decisions. Non-accessibility apps must follow disclosure, consent, and declaration requirements, and must use narrower APIs where possible.

Current prototype boundary:
- SocialPolice declares a dedicated AccessibilityService, but does not claim to be an accessibility tool. The user has to turn it on explicitly in Android settings after an in-app disclosure.
- The service uses accessibility overlays; it does not request the general draw-over-other-apps permission.
- It uses event package names to notice foreground-app changes, but only traverses the accessibility tree when the active package is Instagram.
- Its current matching logic is limited to bottom-navigation resource IDs / selected labels, known story-viewer resource IDs, and exact feed markers such as Sponsored and Suggested for you. On Home only, it temporarily compares accessible text nodes against a short exact-match allow-list of feed labels. This may include visible captions in memory, but the text is never retained or uploaded.
- Unknown layouts fail open. Instagram can rename resource IDs, alter the bottom navigation, or omit accessible labels, so this implementation is a device-validation prototype rather than a compatibility guarantee.
- The Activity screen stores only coarse surface names and filter counts in local preferences. No content or screenshots are uploaded.

Consequences:
- Do not build the future AI agent around Accessibility UI automation.
- Do not use it to simulate arbitrary DM sending, dating outreach, or autonomous app navigation.
- If feature-level blocking requires it, isolate the service, explain its exact purpose, avoid content collection, obtain affirmative consent, document the use, and seek policy review before launch.
- Do not assume that a technically working implementation is Play-policy compliant.

Official policy: [Accessibility API policy](https://support.google.com/googleplay/android-developer/answer/18265346).

## 4. Social platform integrations

### Instagram messaging

Meta's official messaging APIs are designed for Instagram professional accounts and business messaging use cases, not unrestricted automation of arbitrary personal accounts.

The official Send API documentation states that a conversation generally must be initiated by the person receiving the message, and that the standard messaging window is generally 24 hours after the person messages the professional account. Certain ad-originated conversations can have a longer window. Other requirements include permissions and account/page configuration.

Consequences:
- Do not promise unrestricted reading or sending of personal Instagram DMs.
- Treat Instagram auto-reply as an account-eligibility and API-permission feature.
- For personal accounts, start with user-forwarded content, notification previews, or opening the original app for manual action.
- Use the official connector where supported. Do not silently switch to scraping or UI automation.

Official references:
- [Meta Send API](https://developers.facebook.com/docs/messenger-platform/send-messages/)
- [Page Conversations and permissions](https://developers.facebook.com/docs/graph-api/reference/page/conversations/)
- [Instagram Messaging](https://developers.facebook.com/documentation/business-messaging/instagram-messaging)

### Other social platforms

Each platform needs its own capability assessment. Read, webhook, send, reaction, and scheduling permissions are not interchangeable. A connector should expose the specific capabilities actually granted to the connected account.

Never assume that a platform exposes private-account DM history or consumer-account auto-reply APIs.

## 5. Gmail and Google Calendar

Google APIs use OAuth scopes. Sensitive or restricted scopes can require app verification, scope justification, branding/domain verification, and a demonstration of the requested use. The app should request the narrowest scope that supports the active feature.

Consequences:
- Build separate read-only and write capabilities.
- Start Calendar with availability lookup and event proposals.
- Start Gmail with draft creation and explicit send approval.
- Do not request broad mailbox access merely because the long-term product might need it.
- Include OAuth verification in roadmap and release criteria.

Official references:
- [Google OAuth app verification](https://support.google.com/cloud/answer/13463073)
- [Sensitive scope verification](https://developers.google.com/identity/protocols/oauth2/production-readiness/sensitive-scope-verification)

## 6. Privacy and consent

Android usage data, notification previews, social history, contacts, and conversation content can be sensitive. The product should use a separate consent step for each new data category.

Google Play's user-data policy requires prominent in-app disclosure and affirmative consent when data access or collection may not be reasonably expected, especially for background access.

Consequences:
- Explain the exact data, purpose, local/cloud destination, retention, and deletion path before the permission request.
- Do not bundle unrelated permissions into one acceptance.
- Maintain a permission ledger and visible connection status.
- Keep content local by default and avoid sending raw messages to a model unless the user enables that provider and feature.
- Provide export and deletion for later social memory.

Official policy: [User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311).

## 7. Important technical uncertainty

The largest first-release uncertainty is not the usage dashboard. It is reliable, Play-compliant selective intervention across OEMs and third-party app UI changes.

A technical spike must test:
- foreground-app detection,
- process death and reboot recovery,
- battery saver and OEM task killing,
- feature-level blocking in target social applications,
- accessibility and overlay permission revocation,
- false-positive blocking,
- emergency override,
- Play declaration requirements.

Do not base the architecture on undocumented app internals or on the assumption that one accessibility tree will remain stable.

## 8. Product differentiation

The product should avoid competing only on number of apps blocked. Stronger differentiation comes from the combination of:

1. **Selective attention:** keep useful social functions available where feasible.
2. **Intent-aware access:** the user opens an app for a reason and gets a bounded path to that task.
3. **Social priority:** later, the agent identifies which events need attention.
4. **Context continuity:** user-approved social memory prevents repeated rediscovery of commitments and preferences.
5. **Bounded autonomy:** routine actions are permissioned and logged, and consequential decisions remain human-controlled.
6. **Privacy by default:** the base product needs no message content or cloud account.

## 9. Source links

These links are research references, not commitments that every API or feature will remain unchanged. Recheck them before each platform integration and public release.

- [SocialLite Google Play listing](https://play.google.com/store/apps/details?id=com.sociallite.android)
- [SocialLite FAQ](https://sociallite.app/faq/)
- [AI Notifications Google Play listing](https://play.google.com/store/apps/details?id=cc.jamesturner.ai_notification_summaries)
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)
- [Android UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android NotificationListenerService](https://developer.android.com/reference/android/service/notification/NotificationListenerService)
- [Google Play Accessibility API policy](https://support.google.com/googleplay/android-developer/answer/18265346)
- [Meta Send API](https://developers.facebook.com/docs/messenger-platform/send-messages/)
- [Google OAuth verification](https://support.google.com/cloud/answer/13463073)
