# Friends Mode

**Status:** Initial implementation specification  
**Target:** Android native-app filtering, beginning with Instagram

## 1. Product intent

Friends Mode keeps Instagram's social utility while removing the surfaces that turn a quick check-in into unplanned browsing.

The target is an older, follow-graph-centric experience: people and conversations the user chose to connect with, not an algorithmically expanded stream of Reels, Explore, recommendations, sponsored posts, and suggested accounts.

This does not recreate Instagram's historical backend or guarantee that Instagram will expose a chronological feed. It is a configurable restriction layer on top of the official installed app.

## 2. Modes

### Friends

Keep:
- followed-account posts,
- stories from followed accounts,
- direct messages,
- profiles the user intentionally opens,
- directly opened content shared by someone.

Hide:
- Reels and the Reels tab,
- Explore and discovery surfaces,
- suggested posts and suggested accounts,
- sponsored posts.

### Following only

Keep followed-account posts, direct messages, profiles, and directly shared content. Hide the story tray and story viewer as an additional reduction in surface area.

### Messages only

Keep:
- direct-message inbox and conversations,
- profile access only where required to open a conversation.

Hide:
- home feed,
- Reels,
- Explore,
- suggested posts,
- sponsored content,
- stories.

Directly shared post/reel playback is not enabled in this preset.

### Strict

Keep:
- DMs,
- a single item intentionally opened through a direct share.

Hide:
- home feed,
- Reels,
- Explore,
- suggestions,
- sponsored content,
- stories,
- navigation into endless adjacent recommendations.

Direct-share behavior is a design target and must be validated per Instagram app version.

### Custom

All individual filters can be selected independently.

## 3. First supported app

Instagram is the first integration. YouTube Shorts and TikTok's For You surface are subsequent platform-specific integrations, not generic filters applied to every app.

The application should maintain a compatibility record for each target:
- app package name,
- app version range tested,
- Android OS version,
- device/OEM,
- detected view signatures,
- expected block action,
- known false-positive cases,
- last successful test date.

## 4. Detection architecture

Use a narrow, optional Android AccessibilityService only for the explicitly configured feature-filtering function, subject to Google Play policy review.

The service should:
- monitor only the supported target package while Friends Mode is enabled,
- inspect only the minimum UI metadata needed to identify a known navigation surface,
- never save or transmit text, screenshots, message bodies, usernames, or media content,
- stop inspecting the tree as soon as a high-confidence surface signature is detected,
- avoid collecting arbitrary content from the active window,
- never click, type, like, follow, send, or otherwise interact with the user's account,
- provide a visible enabled/disabled state and direct revocation path.

The service must not power the future autonomous social agent. That is a separate subsystem and cannot use AccessibilityService to automate arbitrary third-party UI.

### Fail-open behavior

If a screen is unknown, an app version is unsupported, or the classifier is uncertain, allow normal navigation and log only a local diagnostic code. Never block an ambiguous screen.

### Intervention behavior

For a high-confidence blocked surface, present a clear interruption that explains:
- what was detected,
- which user-selected rule applies,
- how to return to the previous screen,
- how to pause or disable the mode.

Do not trap the user or prevent Android Settings access. Do not repeatedly relaunch a blocking surface in a loop.

## 5. Classifier requirements

A feed-surface classifier must combine app-specific signals rather than rely on a single substring such as "reels".

Potential signals include:
- stable resource IDs from the target app,
- accessibility node roles and hierarchy,
- navigation labels that belong to the app chrome rather than user content,
- known activity/window identifiers where available.

The classifier must not match arbitrary user-generated post text as a feed identifier. It must be versioned and covered by fixture tests. A confidence threshold should be measured using a labelled set of real app screens before enforcement is enabled.

## 6. Consent and privacy

Before enabling filtering:
- disclose that Accessibility access is used to recognize specific Instagram navigation surfaces,
- explain exactly which metadata is inspected,
- state that messages and content are not read, recorded, stored, or transmitted,
- obtain affirmative user consent,
- link to Android's Accessibility settings to enable or revoke access.

Do not declare the app as an accessibility tool. The product is not an assistive technology app. Complete any Play Console declaration required for Accessibility API usage and accurately describe the use in the store listing.

## 7. Acceptance criteria

- Reels entry points are blocked on the supported Instagram version.
- Explore/discovery surfaces are blocked when configured.
- Suggested posts and sponsored items are hidden or intercepted only where the classifier can distinguish them reliably.
- DMs, conversation threads, and profile pages remain usable in Friends mode.
- A user can open a single post or reel shared directly by a friend when the selected mode allows it.
- Unknown UI surfaces are never blocked.
- No message text, content, screenshots, usernames, or media are persisted or uploaded.
- The service stops monitoring when disabled or permission is revoked.
- Behavior is tested after Instagram updates and across at least three device/OEM families before wide release.

## 8. Current code status

The Android UI currently persists the user's selected mode and filter preferences locally. No AccessibilityService is registered yet, and nothing in this build modifies Instagram. The next engineering slice is the classifier fixture model and the service feasibility spike.
