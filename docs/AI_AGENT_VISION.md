# Future AI and social-agent design

**Status:** Vision and constraints  
**Not MVP scope.** This document keeps the long-term product coherent without allowing it to expand the first release uncontrollably.

## 1. The future product

The long-term product is not an auto-reply bot. It is a user-controlled social operations layer:

- Understand incoming interactions.
- Distinguish noise from meaningful requests.
- Preserve a useful, inspectable history.
- Prepare routine responses.
- Handle explicitly authorized low-risk actions.
- Ask the user for decisions that genuinely require a human.
- Coordinate plans across messaging, email, and calendar providers.

Its value is not that it sends the maximum number of messages. Its value is that it reduces the number of times the user must context-switch while preserving the quality and authenticity of their relationships.

## 2. Event model

Normalize every permitted input into a source-neutral event.

### SocialEvent

- eventId
- provider
- accountId
- conversationId, if available
- senderId, if available
- receivedAt
- eventType
- contentReference
- textExcerpt, only when permission allows
- mediaReference, only when permission allows
- captureMethod
- permissionGrantId
- retentionExpiry
- sourceLink, if available

Never infer that a notification preview is the full conversation. Preserve the distinction between data received from a connector, content forwarded by the user, and model-generated interpretation.

## 3. Classification model

The first classifier should produce structured fields rather than a free-form judgement.

### Suggested labels

**Content type**
- direct question
- request
- plan or invitation
- schedule change
- FYI
- meme or joke
- shared video
- image or document
- group-chat update
- promotion or spam
- unknown

**Response requirement**
- no response expected
- acknowledgement optional
- direct answer needed
- decision needed
- action needed
- cannot determine

**Urgency**
- routine
- time-sensitive
- urgent
- potential emergency
- unknown

**Confidence**
- numeric confidence per classification
- short evidence string
- uncertainty reason

Model output is a recommendation, not an action authorization.

## 4. Human-intervention policy

A deterministic policy layer combines:
- user-set contact priority,
- message intent,
- explicit deadlines,
- direct questions,
- calendar conflicts,
- urgency signals,
- user quiet hours,
- confidence and uncertainty.

Illustrative policy:

| Event | Default behavior |
|---|---|
| Low-priority meme in a muted group | Add to digest |
| Routine FYI | Summarize in digest |
| Direct question from a priority contact | Surface for user |
| Time-sensitive plan or schedule change | Surface promptly |
| A request requiring a commitment | Ask user |
| Emotional conflict, breakup, grief, or serious personal issue | Human review; no auto-send |
| Financial, medical, legal, or safety decision | Human review; no auto-send |
| Uncertain classification | Do not silently discard; place in review/digest |
| Emergency-like content | Surface immediately with uncertainty stated |

The user can adjust thresholds and priority contacts. Never promise perfect detection. A false negative can matter more than a false positive, so the product needs a review queue and an emergency bypass.

## 5. Reel and shared-media classification

### Input

Start with an explicit Android Share action: the user forwards a reel, video, image, or link to SocialPolice.

This is preferable to scraping a social application's private interface. It gives a clear user action and a content reference that the user chose to share.

### Processing

1. Resolve the shared URI only within granted Android content permissions.
2. Determine whether media is actually accessible or only a URL is available.
3. Extract available metadata or transcript, where permitted.
4. Classify the content.
5. Generate a short summary and optional suggested reaction.
6. Keep the result linked to the sender and original source when known.

Suggested categories: humor, wholesome, music, pets, food, travel, sport, educational, news, politics, personal update, invitation, unknown. Categories should be editable and should not infer sensitive attributes about the sender.

### Reaction design

Start with suggestions, not automation:
- 😂 funny
- ❤️ supportive or affectionate
- 😮 surprising
- 🔥 impressive
- 👍 acknowledgement
- no reaction

Auto-reaction should be a later opt-in capability, limited to a user-selected contact/provider/category allowlist, with confidence requirements and a visible action log. Never auto-react to grief, serious disclosures, conflict, romantic ambiguity, or other emotionally sensitive content.

## 6. Reply drafting and personal style

The system can learn user-approved writing preferences from examples the user explicitly supplies or selects. It should not silently ingest every private conversation.

A reply draft can use:
- the current message or permitted conversation excerpt,
- relevant user-approved memory,
- a style profile,
- the user's stated intent,
- recipient and provider rules.

The UI must label drafts as AI-generated until the user edits or sends them. Let the user compare, edit, regenerate, and discard.

Do not optimize for making the model indistinguishable from the user. Optimize for a useful assistant that preserves the user's intent and voice. Never falsely claim that the user personally wrote a message when the sender or recipient has a right to know it was automated.

## 7. Social history and memory

Memory should be a user-controlled record of context, not an opaque psychological profile of friends.

Possible memory records:
- contact alias and user-defined relationship label,
- user-approved facts,
- important dates supplied by the user,
- stated preferences,
- pending commitments,
- last meaningful interaction summary,
- open follow-ups.

Every memory needs:
- provenance: which conversation or user statement supported it,
- createdAt and lastConfirmedAt,
- confidence,
- user-editable text,
- expiry or review date,
- deletion controls.

Do not create sensitive inferences about contacts. Do not infer health, sexuality, religion, political beliefs, or other sensitive personal attributes. Do not retain raw message history indefinitely by default. Offer per-contact deletion, global deletion, export, and configurable retention.

## 8. Autonomy levels

Every connector and action should expose a capability level. Users should be able to set it independently per provider and per contact.

| Level | Capability | Default |
|---|---|---|
| 0 | Observe permitted event and summarize | Off until connected |
| 1 | Suggest priority and draft response | Off until enabled |
| 2 | Prepare an action for one-tap approval | Off until enabled |
| 3 | Execute a narrow, pre-approved routine action | Off; explicit configuration |
| 4 | Broad autonomous control across relationships | Not supported |

The product must never infer that enabling one capability grants another. Permission to read notifications is not permission to send replies.

## 9. Auto-reply policy

Potentially acceptable later:
- one-tap sending of an edited draft,
- pre-approved acknowledgement to a known sender,
- narrow, user-defined routine responses such as “I am in a focus block and will reply later,” provided the user explicitly enables it.

Always require human approval for:
- first contact,
- dating or romantic outreach,
- making, accepting, or cancelling plans,
- promises or commitments,
- emotionally sensitive exchanges,
- conflict or apology,
- financial, legal, medical, or employment matters,
- messages with ambiguous intent.

Auto-send must use an official provider API or a platform-supported extension. Do not use AccessibilityService to drive arbitrary third-party messaging UI as a substitute for an API.

## 10. Dating and relationship coordination

Treat this as assistance, not autonomous manipulation.

Possible future features:
- maintain the user's own dating preferences and availability,
- draft a profile or opening message for review,
- help the user decide whether a conversation merits a reply,
- suggest a date plan,
- check calendar availability,
- draft a scheduling message,
- create an event after the user confirms.

Do not scrape dating platforms, mass-message profiles, send repeated unsolicited follow-ups, fabricate personal experiences, or pretend the user is actively conversing when a bot is doing so. First-contact messages and relationship-sensitive decisions remain human-approved.

## 11. Email and calendar

### Gmail

Start with narrow OAuth scopes and draft-first behavior. Sending should require explicit review. Bulk communication must be tied to a legitimate, user-selected audience and comply with provider policies and applicable anti-spam law. Do not create a mass-DM or unsolicited-mail engine.

### Google Calendar

Start read-only:
- find availability,
- summarize conflicts,
- propose candidate slots.

Then introduce create/update actions with explicit confirmation, event details preview, attendee visibility, and a cancellation or correction path.

Google OAuth sensitive or restricted scopes may require verification. Scope minimization and verification planning are product requirements, not release-day chores.

## 12. Voice and outbound calls

Voice can later be used for:
- hands-free inbox briefings,
- asking the user to resolve an ambiguous decision,
- dictating a reply,
- confirming a calendar action.

An outbound phone call to the user is a separate communications capability with carrier, consent, reliability, and regional legal requirements. Prefer an in-app voice session or notification first. Any call must identify the system clearly and let the user decline.

## 13. Meeting representatives

An AI meeting representative is a separate, high-trust product capability. It must:
- disclose that it is an AI representative,
- identify whose interests it represents,
- join only meetings the user authorized,
- avoid making commitments beyond an explicit delegation,
- provide a transcript/summary and action log,
- never use a cloned voice or likeness to deceive participants.

Do not build this before the social inbox, consent model, and action audit system are mature.

## 14. LLM provider architecture

Support BYOK as one provider option, not as an excuse to weaken privacy.

Provider adapter responsibilities:
- provider selection,
- model capability metadata,
- token and cost limits,
- timeout and retry policy,
- structured output validation,
- prompt versioning,
- redaction policy,
- local key encryption,
- request audit metadata without storing full private prompts by default.

Never commit API keys to source control or embed a shared key in the APK. Explain that a key stored on a user's device is protected at rest but is not equivalent to a server-side secret in a fully trusted environment.

## 15. Evaluation

Build a labelled evaluation set before auto-actions:
- priority recall and precision,
- missed urgent-event rate,
- false escalation rate,
- classifier calibration,
- reply factuality,
- tone mismatch,
- action-policy violations,
- user edit distance,
- user cancellation/undo rate.

Optimize for high recall on genuinely important events and low interruption burden. Evaluate sensitive and ambiguous cases separately. No auto-send feature should launch without a red-team set and an audit trail.
