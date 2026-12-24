# ABHI THAKUR AI KEYBOARD
## Complete Product, Design, Architecture & UI/UX Master Specification

> A single consolidated master document. Read this document from beginning to end before changing the existing application.

---

# PART 1 — REQUIREMENTS

> **Document type:** Product and functional requirements  
> **Project name:** Abhi Thakur AI Keyboard  
> **Product category:** Native Android AI keyboard (IME) with a companion configuration app  
> **Primary platform:** Android  
> **Implementation baseline:** Kotlin, Android `InputMethodService`, Jetpack Compose, Material 3  
> **Document status:** Master requirements for UI redesign and implementation verification

---

## 1. Project Identity

### 1.1 Name
**Abhi Thakur AI Keyboard**

### 1.2 One-line description
A native Android keyboard with an integrated AI writing assistant that helps users understand the text context they deliberately provide, generate and refine replies, translate messages, and write in their preferred tone and personal style.

### 1.3 Product description
Abhi Thakur AI Keyboard is primarily a **system keyboard**, not a standalone chatbot. Users enable it as an Android input method and can use it in compatible text fields across messaging, social, email, education, and productivity applications.

The product has two connected surfaces:

1. **Companion application:** onboarding, keyboard setup, provider configuration, tone profiles, writing-style profiles, privacy controls, preferences, and usage information.
2. **Native keyboard (IME):** normal typing plus contextual AI tools, response suggestions, rewriting, translation, voice instructions, and insertion into the currently focused text field.

The companion application configures the keyboard; the keyboard is the product's primary everyday interaction surface.

### 1.4 Product promise
Help users express what they mean more naturally and efficiently, while keeping them in control of what context is shared and what text is inserted or sent.

### 1.5 Non-goals
- Do not build a chatbot-only product and call it a keyboard.
- Do not create a keyboard-looking Compose screen as a substitute for a real IME.
- Do not automatically send messages, press Send, or trigger actions in another app.
- Do not claim access to complete WhatsApp, Instagram, Telegram, Discord, Gmail, or other conversation histories.
- Do not scrape other applications or monitor them through Accessibility Services.
- Do not silently collect typed text or learn from conversations without deliberate user selection.
- Do not make Firebase Authentication or Google Sign-In a prerequisite.
- Do not invent successful provider connections, tests, or integrations.

---

## 2. Product Goals

1. Deliver a genuine Android keyboard selectable through system keyboard settings.
2. Preserve reliable ordinary typing even when AI features are unavailable.
3. Provide useful AI writing tools from the keyboard without forcing users into a separate chatbot.
4. Support English, Hindi, Hinglish, and mixed-language communication.
5. Let users choose and configure their own Gemini API key.
6. Support optional OpenAI integration only through a secure backend if that integration is part of the existing product scope.
7. Offer editable tone profiles and optional user-provided writing-style examples.
8. Provide voice instructions only after the user explicitly activates microphone input.
9. Make context sharing transparent, limited, and user-approved.
10. Create a coherent, premium companion-app and keyboard UI inspired by the supplied visual references without copying another product's identity.

---

## 3. Target Users and Usage Context

### 3.1 Primary users
Android users who frequently write messages, comments, emails, group replies, study-group messages, or other text and want help with phrasing, tone, translation, and clarity.

### 3.2 Common usage locations
The keyboard may be used in compatible text fields in:
- WhatsApp and other messaging apps
- Instagram and other social apps
- Telegram and community apps
- Discord and collaboration apps
- Gmail and other email clients
- Notes, documents, browsers, and general text fields

Compatibility depends on the host application's text field and Android IME behavior. Do not promise identical behavior in every third-party application.

### 3.3 Typical user journey
1. User installs the app.
2. User views a concise explanation of the keyboard and privacy model.
3. User enables the IME in Android system settings.
4. User selects Abhi Thakur AI Keyboard as the active keyboard.
5. User optionally adds their own Gemini API key in the companion app.
6. User opens a text field in another application.
7. User types normally or invokes an AI tool.
8. User reviews the context preview and generated suggestions.
9. User chooses, edits, copies, or inserts a suggestion.
10. User independently decides whether to send or submit the text.

---

## 4. Core Functional Requirements

### 4.1 Genuine Android IME
The application MUST implement a real `InputMethodService`.

Required:
- Register an input method service in the Android manifest.
- Supply valid IME metadata and keyboard layouts.
- Appear in Android's system keyboard selector and input-method settings.
- Work in ordinary compatible text fields.
- Use `InputConnection` for text insertion, deletion, cursor-aware editing, and available surrounding text.
- Handle input-field changes and keyboard lifecycle events safely.
- Keep core typing available when the network, AI provider, or companion app is unavailable.

The implementation MUST NOT simulate the keyboard with a normal app text field.

### 4.2 Basic keyboard capabilities
Provide:
- QWERTY alphabet layout.
- English typing.
- Hindi input support through a clearly defined implementation (for example, Hindi transliteration/input method or a dedicated Hindi layout); do not label English characters as Hindi typing.
- Hinglish typing.
- Shift and caps-lock behavior.
- Backspace with appropriate repeat behavior.
- Space.
- Enter/action key behavior appropriate to the current editor.
- Number layout.
- Symbol layout.
- Layout switching.
- Emoji selector or emoji access.
- Clipboard suggestions only where Android clipboard access and platform rules allow it; do not silently collect clipboard contents.
- Keyboard switching key to invoke the system input-method picker.
- Theme preferences and responsive key sizing.
- Accessible touch targets and readable labels.

### 4.3 AI toolbar
Display an AI toolbar above the keyboard when enabled.

Primary actions:
- AI Reply
- Funny
- Teasing
- Friendly
- Custom Tone
- Rewrite
- Translate
- Shorten
- Expand
- Voice Instruction

The toolbar should be horizontally scrollable on narrow screens. Prioritise frequently used actions and avoid crowding the typing area.

### 4.4 AI suggestions
Show 3–5 suggestions when generation succeeds, with:
- Readable response text.
- Language/tone indication when useful.
- Insert action.
- Copy action.
- Edit action.
- Regenerate action.

Insertion MUST target the currently focused input field using the active `InputConnection`. If the original field is no longer active, show a clear error and do not insert into an unintended field.

The user must review and choose a suggestion. Never send a message automatically.

### 4.5 Context handling
The keyboard may use only text that Android makes available around the cursor in the currently focused input field, subject to field privacy and editor behavior.

Requirements:
- Use supported `InputConnection` surrounding-text APIs.
- Respect password and sensitive input types.
- Do not access another app's complete conversation history.
- Do not scrape screen contents.
- Do not implement unrestricted Accessibility Service monitoring.
- Provide a manual context-sharing option where the user can paste or select relevant messages.
- Show a context preview before cloud processing.
- Clearly identify the content that will be sent and the selected provider.
- Require a user action/consent before sending conversation content to a cloud AI provider.
- Offer Privacy Mode, which disables AI context processing.
- If context is unavailable or empty, explain the limitation and allow a manually entered instruction or text instead.

Never imply that the keyboard can see messages outside the active field or text deliberately shared by the user.

### 4.6 AI writing tools
Support:
- Generate conversational replies.
- Rewrite existing text.
- Humanize/naturalise wording without changing meaning.
- Correct grammar and polish.
- Shorten.
- Expand.
- Translate naturally.
- Change tone.
- Generate multiple alternatives.
- Apply a saved writing-style profile together with a selected tone.

### 4.7 Languages
Required language behavior:
- English.
- Hindi.
- Hinglish.
- Mixed Hindi-English output.
- English to Hinglish.
- Hinglish to English.
- Hindi to English.
- English to Hindi.

Preserve intended meaning, names, facts, and conversational context. Provide natural conversational translations rather than word-for-word substitutions where that would sound unnatural. Let users select output language or choose Auto where supported.

### 4.8 Tone Studio
Built-in tones:
- Funny
- Teasing
- Playfully flirty (must remain age-appropriate, respectful, and non-explicit)
- Friendly
- Warm
- Caring
- Confident
- Casual
- Professional
- Formal
- Sarcastic-lite
- Short and direct

Users can create custom tones with:
- Tone name.
- Description.
- Preferred language.
- Humour level.
- Formality level.
- Emoji preference.
- Reply length.
- Vocabulary preference.
- Sample messages.
- Custom instructions.

Provide adjustable controls with labels and accessible values. Avoid sliders without visible values or descriptions.

Allow separate tone profiles for contexts such as:
- Friends
- General conversations
- Study groups
- Professional communication

### 4.9 My Writing Style
Optional feature. Users deliberately provide examples; the app must not silently learn from other apps.

Users can:
- Add their own sample messages.
- Select which examples to use.
- Edit examples.
- Delete examples.
- Create multiple writing profiles.
- Rename profiles.
- Enable/disable style application.
- Preview the inferred style description.
- Delete a profile and its associated examples.

Style characteristics may include:
- Typical sentence length.
- Hindi-English mixing pattern.
- Emoji habits.
- Common expressions.
- Punctuation style.
- Formality.
- Humour preference.

The feature should describe patterns as editable preferences, not claim to train a private model unless actual model training occurs. The user may combine a style profile with a tone, e.g. “Use my writing style, but make this reply funnier and more teasing.”

### 4.10 Voice instructions
Examples:
- “Make it funny.”
- “Reply in Hinglish.”
- “Make it shorter.”
- “Add a little teasing.”
- “Sound more polite.”
- “Give me three different replies.”

Requirements:
- Request microphone permission only when the user activates voice input.
- Show a clear recording state.
- Convert speech to editable text before processing.
- Let the user correct the transcription.
- Do not keep recording in the background.
- Provide a text-entry fallback.
- Handle denied permission and unavailable speech recognition gracefully.

### 4.11 Gemini API key configuration — Bring Your Own Key
Firebase Authentication and Google Sign-In are removed from this product configuration.

The companion app MUST allow the user to add their own Gemini API key.

Settings must include:
- API key entry.
- Show/hide control.
- Save/update.
- Test connection.
- Provider status.
- Model selection from supported configured models.
- Replace key.
- Remove key.
- Clear explanation that the user's key/account/quota is their own responsibility.

Security:
- Never embed a shared Gemini API key in source code or APK.
- Store user-provided key using Android Keystore-backed secure storage where feasible.
- Do not log keys, include them in crash reports, analytics, or debug output.
- Mask key after saving.
- Use TLS.
- Explain that a client-side key can be extracted from a compromised device/app; a secure backend proxy offers stronger protection.
- Do not claim Android Keystore makes a client-side API key impossible to extract.
- Validate the key with a minimal connection test and report actual results.
- Handle invalid key, quota exceeded, model unavailable, network errors, and malformed responses.

### 4.12 Optional OpenAI provider
If retained in the existing product:
- Route requests through a secure backend.
- Store provider credentials server-side.
- Never place private OpenAI credentials in the APK.
- Do not claim a ChatGPT subscription automatically includes API usage.
- Show provider availability and errors honestly.
- If no backend is configured, show the feature as unavailable/configuration required rather than a fake connected state.

### 4.13 Authentication and profile
Do not require Firebase Authentication or Google Sign-In.

If the existing app has a local profile, it may be used for:
- Display name.
- Preferences.
- Local tone profiles.
- Local writing profiles.
- Keyboard settings.

Do not add a login screen solely to imitate the reference design. Any optional account/sync feature must be separately specified and must not be represented as completed when it is not implemented.

### 4.14 Privacy Centre
Include:
- Privacy Mode toggle.
- AI enable/disable switch.
- Context-sharing explanation and controls.
- Provider destination disclosure.
- Writing-style profile management.
- Delete personal examples/profiles.
- Clear locally stored AI data where supported.
- Key removal.
- Permission status and rationale.
- Privacy policy entry.
- Logout only if a real account system exists; otherwise omit it.

### 4.15 Usage and AI settings
Where usage data is actually available, show:
- Selected provider.
- Selected model.
- Request status.
- User-visible usage or quota information only if returned by the provider/backend.
- Recent errors.
- Retry guidance.

Do not fabricate usage counts, ratings, popularity, or provider status.

---

## 5. Companion App Screens

Required screen inventory:

1. Splash Screen
2. Onboarding
3. Home Dashboard
4. Keyboard Setup Guide
5. Keyboard Preview
6. AI Provider Settings
7. Tone Studio
8. Custom Tone Editor
9. My Writing Style
10. Voice Instructions
11. Privacy Centre
12. Usage and AI Settings
13. About App

A Google Login screen is intentionally excluded.

Additional contextual screens/states:
- Gemini key entry.
- Gemini connection test result.
- Manual context editor/preview.
- AI generation progress.
- AI response results.
- Empty states.
- Permission rationale.
- Error and retry states.
- Keyboard not enabled / not selected state.

---

## 6. Visual Reference Interpretation

The user supplied:
1. A three-phone Keunix AI concept image showing a keyboard/tool catalogue, a central AI prompt screen, and a settings screen.
2. A video whose final frame has been extracted as a visual composition reference.

Use the references for:
- Three-device presentation/composition.
- Soft pale background.
- Rounded device silhouettes.
- Airy spacing.
- Gradient accents.
- Clear typography hierarchy.
- A clean keyboard/tool panel.
- A simple AI prompt screen.
- Grouped settings cards.

Do not copy:
- Keunix name or logo.
- The pictured person's identity/profile.
- Fake follower counts, ratings, usage statistics, or creator features.
- Unrelated Creator Center or social metrics.
- Any screen that conflicts with this product's requirements.

The reference's “Humanize Text”, “Translate”, and “Rewrite in Any Style” concepts are relevant and should be retained as AI writing tools.

---

## 7. Quality, Reliability, and Error Handling

Handle:
- No internet connection.
- Gemini invalid API key.
- Gemini quota exceeded.
- Gemini model unavailable.
- Optional OpenAI authentication/provider error.
- Backend unavailable.
- Invalid or empty AI response.
- Empty context.
- Unsupported or protected text field.
- Keyboard setup incomplete.
- Microphone permission denied.
- Speech recognition unavailable.
- Input field loses focus before insertion.
- App process recreation.
- Unexpected keyboard/service lifecycle changes.

Typing must continue to work if every AI component fails.

Show concise, actionable messages and retry options. Do not expose raw secrets or confusing stack traces to users.

---

## 8. Accessibility and Usability

- Support Android font scaling.
- Maintain readable contrast.
- Use accessible labels for icon-only controls.
- Use adequate touch targets.
- Do not rely on colour alone to communicate status.
- Respect system keyboard/navigation insets.
- Support screen readers for companion-app controls.
- Make keyboard keys usable with common touch interactions.
- Provide clear focus and pressed states.

---

## 9. Testing and Acceptance Criteria

Do not claim a test passed unless it was actually run.

### IME
- Appears in Android input-method settings.
- Can be enabled and selected.
- Appears in compatible text fields.
- Ordinary typing works.
- Backspace, shift, caps, space, enter, number and symbol layouts work.
- Keyboard switching works.
- Keyboard remains usable offline.

### AI
- Gemini key can be added, masked, tested, replaced, and removed.
- Provider status reflects real test results.
- AI suggestions are generated only when a valid provider is configured.
- 3–5 suggestions are displayed where generation returns enough results.
- Insert targets the current field.
- Copy works.
- Edit works.
- Regenerate works.
- Provider errors do not break typing.

### Privacy
- Password/sensitive fields are excluded.
- Privacy Mode prevents AI context processing.
- Manual context is previewed before submission.
- Explicit user action is required before cloud processing.
- No silent cross-app collection occurs.
- Writing-style learning uses only user-provided examples.

### UI
- All required screens are reachable.
- Navigation and back behavior are consistent.
- Empty, loading, success, and error states are designed.
- Layout adapts to different Android screen sizes and densities.
- No dead buttons or fabricated statuses remain.

### Release deliverables
- Complete Android Studio project/source.
- Build and installation instructions.
- Gemini BYOK setup instructions.
- Optional OpenAI backend setup instructions, if included.
- Privacy/security implementation notes.
- Debug APK.
- Signed release APK only when signing credentials are configured.
- Test report that distinguishes tests actually run from tests still pending.
- Known limitations.

---

## 10. Implementation Rules for an Existing Project

Before changing code:
1. Inspect the current repository and identify the actual app architecture.
2. Identify existing IME service, layouts, state management, provider integrations, storage, and navigation.
3. Produce an inventory of working features and current defects.
4. Map each existing feature to the requirements in this document.
5. Preserve working business logic and integrations.
6. Implement missing behavior only where required.
7. Replace UI in a controlled way without breaking the keyboard service.
8. Do not rewrite working modules merely to match a preferred architecture.
9. Report any feature that cannot be verified.
10. Never substitute placeholder data or fake responses for a missing integration.

---

# PART 2 — STYLE GUIDE

> **Purpose:** Establish one coherent premium design language for the companion Android app and the native keyboard.  
> **Reference direction:** Supplied Keunix AI three-screen concept and supplied video's extracted final frame.  
> **Brand rule:** Borrow visual principles, not another product's identity or exact screen artwork.

---

## 1. Design Philosophy

The interface should feel like a carefully crafted product from a leading consumer technology company: calm, precise, modern, confident, and exceptionally usable.

The design must balance:
- The simplicity and spacing of high-quality iOS interfaces.
- The clarity and information hierarchy of professional productivity software.
- A subtle futuristic character suitable for an AI product.
- Native Android interaction patterns and responsive behavior.

The result must not look like a generic AI dashboard template.

### Core principles
1. **Clarity before decoration:** Every visual element must help the user understand or act.
2. **Quiet confidence:** Avoid loud neon, excessive glow, and busy backgrounds.
3. **Consistent components:** Cards, controls, headers, buttons, and icons must behave consistently.
4. **Real content hierarchy:** Titles, descriptions, labels, and actions must have deliberate visual weights.
5. **Keyboard-first thinking:** The IME must remain compact, fast, readable, and practical.
6. **Honest states:** A disconnected provider must look disconnected; a loading state must not look like a completed result.
7. **Accessible contrast:** Soft surfaces must not reduce text legibility.

---

## 2. Brand Personality

Keywords:
- Intelligent
- Refined
- Approachable
- Calm
- Helpful
- Modern
- Personal
- Trustworthy

Avoid:
- Childish mascot-led styling.
- Overly robotic sci-fi visuals.
- Excessive glass panels.
- Loud gaming aesthetics.
- Dense enterprise dashboards.
- Unnecessary gradients behind every card.
- Emoji used as primary navigation icons.

---

## 3. Colour System

Use a light-first visual system inspired by the supplied reference, with a fully considered dark theme if the app supports it.

### 3.1 Light theme tokens

| Token | Hex | Use |
|---|---|---|
| `background` | `#F7F7FA` | Main app background |
| `surface` | `#FFFFFF` | Cards and sheets |
| `surfaceSubtle` | `#F0F1F5` | Secondary panels |
| `surfaceElevated` | `#FFFFFF` | Dialogs and elevated cards |
| `textPrimary` | `#17171C` | Main headings and body |
| `textSecondary` | `#70717C` | Supporting copy |
| `textTertiary` | `#92939D` | Hints and metadata |
| `border` | `#E7E8EE` | Dividers and outlines |
| `purple` | `#8B6CF6` | Primary brand accent |
| `purpleSoft` | `#EEE9FF` | Selected soft backgrounds |
| `blue` | `#6EA8F7` | Secondary accent |
| `blueSoft` | `#E8F2FF` | Informational soft backgrounds |
| `success` | `#27865B` | Connected/success state |
| `warning` | `#B87924` | Caution state |
| `error` | `#C64C58` | Error state |

### 3.2 Gradient
Use a restrained purple-to-blue gradient only for:
- Brand mark or a small brand accent.
- Primary AI action.
- Selected highlights.
- Small decorative glow behind a central AI illustration, if needed.

Suggested gradient:
- Start: `#A78BFA`
- End: `#78B8F8`

Do not use the gradient as the default fill for every card, button, tab, or background.

### 3.3 Dark theme direction
If dark mode is supported, use:
- Main background: `#111116`
- Main surface: `#1A1A22`
- Elevated surface: `#22222C`
- Primary text: `#F5F5F8`
- Secondary text: `#A4A4B0`
- Border: `#30303A`
- Purple accent: `#A78BFA`
- Blue accent: `#82B8FF`

Dark mode must be designed intentionally, not generated by simply inverting light colours.

---

## 4. Typography

Preferred typeface: **Inter** or a similarly legible modern sans-serif available and properly bundled/licensed for Android.

Use a clear type scale:
- Display / hero: 30–34sp, semibold.
- Screen title: 24–28sp, semibold.
- Section title: 17–19sp, semibold.
- Card title: 15–17sp, semibold.
- Body: 14–16sp, regular.
- Supporting text: 12–14sp, regular.
- Metadata: 11–12sp, medium.

Rules:
- Avoid excessive all-caps.
- Avoid using multiple unrelated typefaces.
- Use consistent line height.
- Keep long descriptions readable.
- Use a restrained serif accent only if a specific editorial headline needs it; do not mix fonts randomly.
- Ensure Hindi and Hinglish glyphs render correctly with a compatible fallback font.

---

## 5. Spacing and Layout

Use a consistent 4dp-based spacing system.

Suggested spacing tokens:
- `space2`: 2dp
- `space4`: 4dp
- `space8`: 8dp
- `space12`: 12dp
- `space16`: 16dp
- `space20`: 20dp
- `space24`: 24dp
- `space32`: 32dp
- `space40`: 40dp
- `space48`: 48dp

App layout:
- Standard horizontal screen padding: 20–24dp.
- Compact screen padding: 16dp.
- Section separation: 24–32dp.
- Card internal padding: 16–20dp.
- Between card rows: 10–14dp.

Do not force a three-column desktop layout onto a phone. Use a single-column scroll layout on compact devices and responsive grids only where they improve scanning.

---

## 6. Shape Language

- Standard card radius: 20–24dp.
- Small control radius: 12–16dp.
- Pill/button radius: 999dp where appropriate.
- Dialog radius: 24–28dp.
- Keyboard key radius: 7–11dp, adapted to key size.
- Input field radius: 16–20dp.

Avoid mixing sharp rectangular cards with extremely rounded cards without a deliberate component hierarchy.

---

## 7. Elevation, Borders, and Surfaces

Prefer subtle borders and very soft elevation over heavy shadows.

- Use a thin neutral border on white cards when the background is also pale.
- Shadows should be low-opacity and diffuse.
- Avoid dark, hard-edged shadows.
- Use tonal surface changes to establish hierarchy.
- Bottom sheets should be visually distinct but not oversized.

---

## 8. Iconography

Use one consistent outline icon family, such as Lucide-style icons.

Requirements:
- Consistent stroke weight.
- Consistent optical size.
- Clear metaphors.
- Use labels alongside less familiar icons.
- Avoid emoji as replacements for functional icons.
- Do not use arbitrary icons from different libraries in the same screen.

Suggested icon concepts:
- Home
- Keyboard
- Sparkles/AI
- MessageSquare
- Languages
- Wand/Sparkles for rewrite
- Mic
- Sliders
- UserRound
- ShieldCheck
- Settings
- Copy
- Pencil
- RefreshCw
- Check
- ChevronRight

---

## 9. Buttons and Controls

### Primary button
- Solid purple or restrained purple-blue accent.
- High contrast label.
- Clear pressed and disabled states.
- 48–54dp height for companion-app primary actions.

### Secondary button
- Neutral surface with a thin border.
- Used for Cancel, Copy, Edit, or secondary actions.

### Text button
- Use for low-priority inline actions.
- Do not make every action a filled button.

### Inputs
- Persistent labels where appropriate.
- Clear focus border.
- Helpful placeholder text.
- Error text below the field.
- Password/key visibility toggle for API key entry.
- Never display a saved full API key.

### Sliders
For humour, formality, and similar settings:
- Show a meaningful label.
- Show current value or descriptive endpoint.
- Provide accessible semantics.
- Avoid unlabeled decorative sliders.

### Switches
- Use for binary settings such as Privacy Mode and AI enablement.
- Explain important consequences next to the switch.

---

## 10. Motion and Interaction

Motion should feel smooth, restrained, and purposeful.

Use:
- 160–220ms for small control transitions.
- 220–300ms for card or page transitions.
- Short press feedback.
- Subtle fade/slide for AI suggestion arrival.
- Small progress indicator during generation.
- Smooth bottom-sheet entrance and dismissal.

Do not:
- Animate every icon continuously.
- Use long cinematic transitions for routine navigation.
- Block typing while decorative animation plays.
- make keyboard response animations delay input.

Respect Android animation scale and reduced-motion preferences where possible.

---

## 11. Keyboard Visual Style

The keyboard is a functional tool, not a miniature dashboard.

Requirements:
- High-contrast readable key labels.
- Consistent key height and spacing.
- Clear shift, delete, enter, symbols, and language keys.
- Visually distinct special keys without making them overpower alphabet keys.
- A compact AI toolbar above the key rows.
- Horizontal scrolling for AI actions when width is limited.
- Suggestions should not make the keyboard excessively tall.
- Keep the active text field visible as much as the host app allows.
- Avoid large decorative backgrounds that reduce key contrast.

Suggested visual approach:
- Light key surfaces on a slightly tinted keyboard background.
- Subtle shadow or tonal separation.
- Special keys use a soft accent tint.
- AI primary action may use purple accent.
- Use restrained rounded rectangles rather than oversized bubble keys.

---

## 12. Reference Image Use

### Keunix concept image
Use as inspiration for:
- Three-screen product storytelling.
- Soft pastel background and gradient atmosphere.
- Keyboard + tools screen.
- Central prompt experience.
- Grouped settings page.

Do not reproduce its brand, profile, statistics, or exact content.

### Extracted video final frame
Use as inspiration for:
- Device framing.
- Three-phone composition.
- Relative scale and spacing.
- Soft background atmosphere.
- Premium presentation layout.

The extracted frame is a presentation reference, not a required app screen. Do not make the actual Android app imitate an iPhone status bar or iPhone navigation behavior.

---

## 13. Brand Mark and Logo

Use the existing Abhi Thakur AI Keyboard brand assets if provided.

If no logo exists:
- Create a restrained abstract keyboard/letterform/AI mark.
- Keep it legible at launcher-icon size.
- Do not create a mascot unless explicitly requested.
- Do not use the Keunix mark or another product's identity.
- Provide monochrome and accent variants for light/dark surfaces.

---

## 14. Visual QA Checklist

- Is the screen understandable within a few seconds?
- Is there one clear primary action?
- Are titles, descriptions, and controls aligned consistently?
- Is every text label readable?
- Does the screen avoid unnecessary empty decoration?
- Are cards visually related to the same design system?
- Are error, loading, disabled, and selected states designed?
- Does the keyboard remain compact and practical?
- Does the UI adapt to narrow Android screens?
- Does the design still look coherent without gradients?
- Are all icons from one consistent family?
- Are all reference-derived elements original to Abhi Thakur AI Keyboard?

---

# PART 3 — APPLICATION STRUCTURE

> **Purpose:** Define the app's information architecture, screen hierarchy, navigation, feature modules, and implementation boundaries.  
> **Platform:** Native Android.  
> **Important:** Adapt this structure to the existing repository after inspection. Do not blindly replace working architecture.

---

## 1. Product Architecture Overview

The product consists of two primary runtime experiences.

### A. Companion App
Responsible for:
- First-run introduction.
- Keyboard enable/select guidance.
- Provider setup.
- Tone and writing-style configuration.
- Privacy and usage settings.
- About and support information.

### B. Native IME
Responsible for:
- Normal typing.
- Keyboard layouts and language behavior.
- AI toolbar.
- Context preview and approval.
- AI generation requests.
- Suggestion display.
- Insert/copy/edit/regenerate actions.

The IME must remain independent enough that ordinary typing works even if the companion app is closed, the network is unavailable, or an AI provider is not configured.

---

## 2. High-Level Information Architecture

```text
Abhi Thakur AI Keyboard
|
+-- Companion App
|   |
|   +-- Splash
|   +-- Onboarding
|   +-- Home
|   |   +-- Keyboard Status
|   |   +-- Quick AI Tools
|   |   +-- Active Tone
|   |   +-- Active Writing Profile
|   |   +-- Provider Status
|   |   +-- Privacy Status
|   |
|   +-- AI Tools
|   |   +-- Humanize Text
|   |   +-- Translate
|   |   +-- Rewrite in Any Style
|   |   +-- Grammar & Polish
|   |   +-- AI Assistant / Writing Instructions
|   |
|   +-- Tone Studio
|   |   +-- Built-in Tones
|   |   +-- Custom Tone Editor
|   |   +-- Context Profiles
|   |
|   +-- My Writing Style
|   |   +-- Writing Profiles
|   |   +-- Add Sample
|   |   +-- Edit Sample
|   |   +-- Style Preview
|   |
|   +-- Settings
|       +-- Gemini API Configuration
|       +-- Optional OpenAI Configuration
|       +-- Keyboard Settings
|       +-- Language Preferences
|       +-- Voice Instructions
|       +-- Privacy Centre
|       +-- Usage & AI Settings
|       +-- About
|
+-- Native Keyboard (IME)
    |
    +-- Alphabet Layout
    +-- Number Layout
    +-- Symbol Layout
    +-- Emoji Access
    +-- Language Switch
    +-- AI Toolbar
    |   +-- AI Reply
    |   +-- Tone Shortcuts
    |   +-- Rewrite
    |   +-- Translate
    |   +-- Shorten
    |   +-- Expand
    |   +-- Voice Instruction
    |
    +-- Context Preview
    +-- Manual Context Editor
    +-- AI Suggestions
        +-- Insert
        +-- Copy
        +-- Edit
        +-- Regenerate
```

---

## 3. Primary Navigation

Use a five-destination bottom navigation only if it fits the existing app and screen widths.

Recommended:
1. **Home**
2. **AI Tools**
3. **Tone Studio**
4. **My Style**
5. **Settings**

Rules:
- Keep labels visible on compact devices if possible.
- Use a consistent icon family.
- Preserve navigation state when returning from a detail screen.
- Use Android back behavior correctly.
- Avoid nested bottom navigation.
- Do not place the actual IME inside this bottom navigation; it is a separate system surface.

If the existing app uses a different navigation pattern, retain it when it is already usable and consistent.

---

## 4. Screen-by-Screen Structure

### 4.1 Splash
Purpose:
- Display brand identity briefly.
- Restore app state.
- Route to onboarding or home.

States:
- First launch.
- Returning user.
- Initialization failure.

Do not use a prolonged splash animation.

### 4.2 Onboarding
Purpose:
- Explain that this is a system keyboard.
- Explain the setup steps.
- Explain that AI context sharing is user-controlled.
- Offer optional Gemini key setup, which can be skipped.

Suggested sequence:
1. Welcome to Abhi Thakur AI Keyboard.
2. Use AI tools while typing in compatible apps.
3. Enable the keyboard in Android settings.
4. Select it as the active keyboard.
5. Optionally connect Gemini using the user's own API key.
6. Explain privacy and manual context sharing.

No Google Sign-In or Firebase login step.

### 4.3 Home Dashboard
Suggested order:
1. Header: brand, profile/preferences shortcut, settings shortcut if needed.
2. Keyboard setup/status card.
3. Provider connection status card.
4. Quick AI tools grid.
5. Current tone card.
6. Current writing-style profile card.
7. Privacy Mode indicator.
8. Recent actions only if real local history exists and the user has opted into it.

Do not fabricate recent activity, ratings, user counts, or usage statistics.

### 4.4 Keyboard Setup Guide
Show:
- Enable keyboard action linking to Android input-method settings where supported.
- Select keyboard instruction.
- Current enabled/selected status where it can be reliably detected.
- Troubleshooting.
- Test keyboard action.

Never show “Enabled” unless actual system state confirms it.

### 4.5 Keyboard Preview
Purpose:
- Explain keyboard rows and AI toolbar.
- Allow a safe preview or demo.
- Clearly label preview as a preview.

This screen does not replace the real IME.

### 4.6 AI Provider Settings
Sections:
- Gemini (Bring Your Own Key).
- Optional OpenAI (backend-configured only).
- Selected provider.
- Model selection.
- Connection state.
- Test connection.
- Error/help information.

Gemini flow:
1. User opens configuration.
2. Explanation says they must supply their own key.
3. User enters key.
4. User taps Save.
5. App stores it using secure local storage practices.
6. User taps Test Connection.
7. App reports actual success/failure.
8. User selects a supported model if available.

### 4.7 Tone Studio
Structure:
- Page title and short explanation.
- Built-in tone categories.
- Saved custom tones.
- Context profiles.
- Create tone action.

Tone detail/editor:
- Name.
- Description.
- Language.
- Humour control.
- Formality control.
- Emoji preference.
- Reply length.
- Vocabulary preference.
- Example messages.
- Custom instructions.
- Save, duplicate, delete, preview.

### 4.8 My Writing Style
Structure:
- Feature explanation.
- Enable/disable control.
- Profile list.
- Create profile.
- Example count only if actual count is available.
- Profile detail.

Profile detail:
- Profile name.
- Add examples.
- Example list.
- Edit/delete example.
- Style characteristics preview.
- Apply profile toggle.
- Delete profile.

### 4.9 Voice Instructions
Structure:
- Microphone permission state.
- Activate microphone action.
- Recording state.
- Transcription preview.
- Editable instruction field.
- Use instruction action.
- Text-only fallback.

No background listening.

### 4.10 Privacy Centre
Structure:
- Privacy Mode.
- AI processing switch.
- Context sharing explanation.
- Current provider disclosure.
- Manual context sharing guidance.
- Writing profile data controls.
- Clear/delete controls.
- Permission information.
- Privacy policy.

### 4.11 Usage & AI Settings
Structure:
- Selected provider and model.
- Request status or usage information when real data is available.
- Error history if stored with consent and without sensitive prompt content.
- Retry and troubleshooting.
- AI availability toggle.

Do not store or display full user prompts as usage history by default.

### 4.12 About
Include:
- App name.
- Version from actual build metadata.
- Developer/brand information only if supplied.
- Privacy policy.
- Open-source notices where applicable.
- Support/contact route only if configured.

---

## 5. Native Keyboard Component Structure

The IME is a separate UI surface with its own state and lifecycle.

### 5.1 Keyboard top area
- Optional compact brand/AI entry.
- AI action toolbar.
- Suggestion strip.

### 5.2 Main key area
- QWERTY rows.
- Shift.
- Delete.
- Number/symbol switch.
- Language switch.
- Emoji access.
- Space.
- Enter/action key.

### 5.3 AI panel states
1. Idle: show compact actions.
2. Context preview: show exact context selected for processing.
3. Consent required: explain provider and data transfer.
4. Loading: show progress without blocking basic typing where possible.
5. Results: show 3–5 responses.
6. Edit: editable suggestion.
7. Error: clear explanation and retry.
8. Privacy Mode: AI context processing unavailable with explanation.
9. No provider: offer configuration guidance without interrupting typing.

### 5.4 Suggestion card
Each suggestion contains:
- Text.
- Optional tone/language label.
- Insert.
- Copy.
- Edit.
- Regenerate.

Keep actions compact. Do not place four oversized buttons on every card if that makes the keyboard unusable; use a primary Insert action and a secondary overflow/action row where appropriate.

---

## 6. Navigation and State Rules

- The companion app and IME share user preferences through an appropriate local persistence layer.
- The IME must tolerate missing or stale preferences.
- Changing the selected tone in the app should update the keyboard's available tone state.
- Removing the Gemini key must immediately update provider status.
- Privacy Mode must be respected by both companion app and IME.
- A generated suggestion must be associated with the input field/session that requested it.
- Before insertion, confirm the target editor is still valid.
- Do not retain stale `InputConnection` references across unrelated editor sessions.
- If the keyboard loses focus, cancel or safely invalidate pending insertion actions.
- Handle process death and service recreation without corrupting user preferences.

---

## 7. Suggested Module Boundaries

Adapt to the existing project. A possible logical structure:

```text
app/
  presentation/
    navigation/
    screens/
      splash/
      onboarding/
      home/
      setup/
      preview/
      ai_tools/
      tone_studio/
      writing_style/
      voice/
      provider_settings/
      privacy/
      usage/
      about/
    components/
    theme/

  ime/
    service/
    layout/
    keys/
    actions/
    toolbar/
    suggestions/
    context/
    inputconnection/

  domain/
    model/
    usecase/
    repository/

  data/
    local/
    secure/
    provider/
      gemini/
      openai/
    preferences/
    repository/

  privacy/
    sensitivefield/
    consent/
    contextpolicy/

  voice/
    permission/
    recognition/

  core/
    result/
    error/
    logging/
    platform/
```

This is a conceptual boundary map, not a mandate to restructure a working codebase.

---

## 8. Data Model Concepts

Suggested conceptual entities:
- `UserPreferences`
- `KeyboardPreferences`
- `LanguagePreference`
- `ToneProfile`
- `ToneSettings`
- `WritingStyleProfile`
- `WritingSample`
- `ProviderConfiguration`
- `ProviderConnectionState`
- `ContextPayload`
- `ContextConsent`
- `AiGenerationRequest`
- `AiSuggestion`
- `VoiceInstruction`
- `PrivacySettings`

Store only what is necessary. Avoid persisting conversation content by default.

---

## 9. Component Reuse

Build reusable components for:
- Screen header.
- Section header.
- Standard settings row.
- Status badge.
- Provider card.
- Tool card.
- Tone card.
- Profile card.
- Text input area.
- Language selector.
- Slider setting.
- Primary/secondary button.
- Empty state.
- Error state.
- Loading state.
- Confirmation dialog.
- Bottom sheet.

The keyboard should have its own compact components rather than reusing oversized companion-app cards.

---

## 10. Responsive Layout Rules

- Use window size classes or equivalent responsive logic.
- Phone: one-column content, compact cards, scrollable sections.
- Large phone: more generous spacing, optional two-column tool grid.
- Tablet: wider content bounds and two-column settings where appropriate.
- Respect IME height constraints and system insets.
- Avoid fixed screen heights.
- Avoid iPhone-only dimensions.
- Test landscape behavior if the existing keyboard supports it.

---

## 11. Error and Empty-State Map

Provide designed states for:
- Keyboard not enabled.
- Keyboard not selected.
- No Gemini key.
- Gemini key invalid.
- No network.
- Quota exceeded.
- Model unavailable.
- No manual context.
- Context not available from editor.
- Privacy Mode active.
- Microphone permission denied.
- No writing profiles.
- No custom tones.
- No AI suggestions returned.
- Focused field lost before insertion.

Every state should explain what happened and what the user can do next.

---

## 12. Implementation Sequence

1. Inspect existing repository and inventory features.
2. Confirm actual IME behavior and current architecture.
3. Map existing screens to this structure.
4. Establish design tokens and reusable components.
5. Redesign navigation shell.
6. Redesign Home and settings.
7. Redesign Tone Studio and My Writing Style.
8. Redesign AI tool screens.
9. Redesign keyboard toolbar and suggestion panel.
10. Verify IME insertion and focus handling.
11. Verify privacy and provider state flows.
12. Test on physical Android device and emulator.
13. Produce a truthful test report and build deliverables.

---

# PART 4 — UI SCREEN SPECIFICATION

> **Purpose:** Screen-by-screen UI/UX implementation brief.  
> **Design reference:** Supplied Keunix AI three-phone image and extracted final frame from the supplied video.  
> **Primary direction:** Premium, light-first, soft-gradient companion app with a compact, high-usability native Android keyboard.

---

## 1. Global UI Rules

### 1.1 Screen composition
Every screen must have:
- Clear top-level title.
- One-sentence supporting description where useful.
- Consistent horizontal margins.
- Predictable vertical spacing.
- A clear primary action.
- Proper loading, empty, disabled, success, and error states.
- Android status/navigation bar and system insets handled correctly.

### 1.2 Avoid
- Generic template dashboards.
- Decorative statistics without real data.
- Fake user profile/follower information.
- Fake ratings and usage counts.
- Overloaded cards.
- Too many floating buttons.
- Large mascot illustrations that consume functional space.
- Repeated gradient fills.
- Tiny low-contrast helper text.
- iPhone-only UI conventions that conflict with Android.

### 1.3 Reference translation
The left Keunix screen inspires the keyboard + tool catalogue. The middle screen inspires a focused AI instruction surface. The right screen inspires grouped settings and profile/preferences hierarchy.

The extracted video frame inspires the three-device presentation layout and soft background. It is not a literal app screen.

---

## 2. Splash Screen

### Purpose
Establish the brand and restore the last app state.

### Layout
- Background: `#F7F7FA`.
- Centered Abhi Thakur AI Keyboard brand mark.
- Wordmark below or beside the mark, depending on the logo.
- Small understated loading indicator only if initialization takes time.

### Behavior
- Keep duration as short as practical.
- Route first-time users to onboarding.
- Route returning users to Home.
- If setup is incomplete, show the relevant setup card on Home rather than trapping the user in a blocking flow.

### States
- Normal launch.
- Returning launch.
- Initialization error with retry.

---

## 3. Onboarding

### Purpose
Explain what the product is and how to enable the real Android keyboard.

### Visual approach
Use clean, spacious pages with a single simple illustration or UI preview. Keep the copy concise.

### Page 1 — Welcome
Title: **Meet Abhi Thakur AI Keyboard**  
Description: “A smarter keyboard that helps you write, rewrite, translate, and reply in your own style.”  
Primary action: Get started.

### Page 2 — Works where you type
Title: **Your AI tools, right above the keys**  
Description: “Use AI writing tools in compatible apps without switching to a separate chatbot.”  
Visual: Native keyboard preview inside a generic text field. Do not use third-party app logos without permission.

### Page 3 — Your choice, your words
Title: **You stay in control**  
Description: “Review context before cloud processing. Choose every suggestion yourself. Messages are never sent automatically.”  
Visual: Context preview and explicit consent state.

### Page 4 — Enable the keyboard
Title: **Turn on your keyboard**  
Description: “Enable Abhi Thakur AI Keyboard in Android settings, then select it as your active keyboard.”  
Primary action: Open keyboard settings.  
Secondary action: I'll do this later.

### Page 5 — Optional Gemini setup
Title: **Connect your Gemini API key**  
Description: “Use your own Gemini API key to enable AI features. You can add it now or later in Settings.”  
Primary action: Add API key.  
Secondary action: Skip for now.

No Google Sign-In, Firebase Authentication, or mandatory account creation.

---

## 4. Home Dashboard

### Purpose
Give users a clear status overview and quick access to the most useful tools.

### Header
- Brand mark and “Abhi Thakur AI Keyboard”.
- Small settings/profile-preferences shortcut.
- Avoid fake user profile imagery. If there is no user profile, use a neutral brand icon.

### Section A — Keyboard status card
Title: **Your keyboard**
Possible states:
- Not enabled: “Enable the keyboard to use it across compatible apps.”
- Enabled but not selected: “Select Abhi Thakur AI Keyboard as your active keyboard.”
- Ready: “Your keyboard is ready.”

Actions:
- Set up keyboard.
- Test keyboard.

Only show state based on reliable Android system information.

### Section B — AI provider card
Title: **AI connection**
Show:
- Gemini status.
- Selected model, if known.
- “Add API key”, “Test connection”, or “Manage”.

Do not show a green connected badge until a real connection test succeeds.

### Section C — Quick tools
Use a clean 2-column grid on suitable screen widths, otherwise one column.

Cards:
1. AI Reply — “Create natural replies from context you choose.”
2. Humanize Text — “Make writing sound more natural.”
3. Translate — “Translate between Hindi, English, and Hinglish.”
4. Rewrite — “Change tone and wording.”
5. Grammar & Polish — “Improve clarity and correctness.”
6. Voice Instruction — “Tell AI how you want the text to sound.”

Each card:
- One consistent outline icon.
- Short title.
- One-line description.
- Small chevron or clear tap affordance.
- No fake popularity/ratings.

### Section D — Your style
Show active writing profile or an empty state:
- “No writing style yet.”
- “Add a few examples you choose to personalise replies.”

Action: Manage My Writing Style.

### Section E — Current tone
Show active tone and context profile, e.g. “Friendly · Friends”.
Action: Change tone.

### Section F — Privacy status
Show Privacy Mode state prominently but quietly.
Action: Privacy settings.

---

## 5. Keyboard Setup Guide

### Layout
- Header: “Set up your keyboard”.
- Step indicator (1 of 2 or 2 of 2).
- Step cards with numbered markers.
- System settings action.
- Troubleshooting link.

### Step 1
“Enable Abhi Thakur AI Keyboard”
Explain that Android opens the system input-method settings.

### Step 2
“Select it as your active keyboard”
Explain how to switch keyboards from the system keyboard selector.

### Completion
Show “Keyboard ready” only when actual system state supports that conclusion.

### Error/help
If settings cannot be opened:
- Show manual navigation instructions.
- Do not claim setup is complete.

---

## 6. Keyboard Preview

### Purpose
Teach the user the keyboard layout before they use it.

### Layout
- A mock conversation text field.
- Keyboard visual.
- AI toolbar.
- Suggestion strip.

Clearly label the screen “Preview”. The real IME must be implemented separately.

### Interaction
Where possible, allow the user to tap demo actions to understand the interface, but do not pretend the preview inserts into another app.

---

## 7. Native Keyboard — Main Typing State

### Primary requirement
This must be the actual `InputMethodService` interface.

### Vertical hierarchy
1. Optional compact suggestion/AI strip.
2. AI toolbar.
3. Alphabet keyboard rows.
4. Bottom special-key row.

The exact ordering may be adapted for practical keyboard ergonomics, but the AI controls must not obscure the typing keys.

### AI toolbar
Horizontal action chips:
- AI Reply
- Funny
- Teasing
- Friendly
- Custom Tone
- Rewrite
- Translate
- Shorten
- Expand
- Voice

On narrow widths, horizontally scroll. Do not shrink labels to unreadable sizes.

### Key rows
- `qwertyuiop`
- `asdfghjkl`
- Shift + `zxcvbnm` + Delete
- `?123`, comma, emoji/language as appropriate, space, period, enter/action

Implement functional shift/caps behavior, backspace, space, enter, symbols/numbers, language switching, emoji access, and keyboard picker.

### Keyboard styling
- Light keycaps with subtle separation.
- Dark readable glyphs.
- Special keys use soft neutral or accent surfaces.
- No oversized AI mascot or decorative background behind keys.
- Maintain reliable touch targets.

---

## 8. Native Keyboard — AI Reply Flow

### Entry
User taps AI Reply.

### Step 1 — Context availability
Show a compact explanation of the available context:
- Text available around the active cursor, if any.
- Any manually supplied context.
- Explicit statement that complete chat history is not accessible.

### Step 2 — Context preview
Display the exact text to be sent to the provider.
Actions:
- Edit context.
- Remove context.
- Add manually.
- Continue.

### Step 3 — Provider consent
If conversation content is to be sent to a cloud provider, disclose:
- Provider name.
- Content to be sent.
- Purpose of processing.

Require a user action to continue.

### Step 4 — Tone/language
Allow quick selection:
- Current tone.
- Output language.
- Writing profile (optional).

### Step 5 — Results
Show 3–5 suggestions if returned.

Each suggestion card:
- Response text.
- Insert button.
- Copy button.
- Edit action.
- Regenerate action.

### Insertion
Insert only into the currently active and valid input field. Never tap Send or submit the host app's form.

### Empty context
Show:
“There's no conversation context available here. Add the message you want to reply to, or use a writing instruction instead.”

---

## 9. Humanize Text

### Header
Title: **Humanize Text**  
Description: “Make your writing sound more natural while keeping your meaning.”

### Layout
- Large multiline input field.
- Character count only if useful.
- Source language selector/Auto.
- Output language selector.
- Tone selector.
- Writing-style profile selector.
- Primary action: Humanize.

### Result state
- Original/rewritten segmented view or stacked comparison.
- Copy.
- Edit.
- Insert into active field when opened from IME.
- Regenerate.

### Empty state
Explain that the user should enter or select text first.

---

## 10. Translate

### Header
Title: **Translate naturally**  
Description: “Keep the meaning, tone, and conversational feel.”

### Layout
- Source language selector.
- Swap control.
- Target language selector.
- Input text area.
- Translate action.
- Result area.

Languages:
- English
- Hindi
- Hinglish
- Auto-detect where supported

### Result actions
- Copy.
- Edit.
- Insert.
- Try another phrasing.

Preserve names and factual details. Make clear that Hinglish is mixed Hindi-English writing, not a separate formal language standard.

---

## 11. Rewrite in Any Style

### Header
Title: **Rewrite in any style**  
Description: “Change the way it sounds without changing what you mean.”

### Controls
- Text input.
- Tone selector.
- Writing profile selector.
- Output language.
- Length preference.
- Custom instruction.

### Primary action
Rewrite.

### Result
- Revised text.
- Original/result comparison.
- Copy.
- Insert.
- Edit.
- Regenerate.

---

## 12. Grammar & Polish

### Header
Title: **Grammar & Polish**  
Description: “Make your message clearer, cleaner, and easier to read.”

### Layout
- Text input.
- Polish action.
- Result.
- Optional change summary such as “Grammar”, “Clarity”, “Punctuation”.

Do not invent corrections or change the user's intended meaning.

---

## 13. AI Assistant / Writing Instruction Screen

### Purpose
A focused prompt surface inspired by the central Keunix reference screen. It is a supporting writing tool, not the product's primary identity.

### Header
- Minimal top bar.
- Back/menu action.
- Centered title: “AI Writing Assistant”.

### Hero
Title: **What's on your mind?**  
Description: “Share an instruction and let AI help you express it.”

Optional restrained abstract brand visual. Do not use an unrelated mascot.

### Suggested instruction chips
- Make this funnier.
- Reply in Hinglish.
- Make it shorter.
- Sound more polite.
- Give me three options.
- Rewrite professionally.

### Input composer
- Multiline prompt field.
- Voice instruction button.
- Submit/generate button.

### Result
Display output in editable cards with Copy and Insert where a valid target field exists. In the standalone companion app, Insert may be unavailable; explain that the user can copy the result.

---

## 14. Tone Studio

### Header
Title: **Tone Studio**  
Description: “Choose how your messages should sound.”

### Built-in tone cards
- Funny
- Teasing
- Playfully flirty
- Friendly
- Warm
- Caring
- Confident
- Casual
- Professional
- Formal
- Sarcastic-lite
- Short & direct

### Card design
- Tone name.
- Short description.
- Small icon.
- Selected state.
- Optional preview action.

### Custom tones
Action: Create custom tone.

Editor fields:
- Tone name.
- Description.
- Preferred language.
- Humour level.
- Formality level.
- Emoji preference.
- Reply length.
- Vocabulary preference.
- Sample messages.
- Custom instructions.

### Context profiles
Allow tone groupings for:
- Friends
- General conversations
- Study groups
- Professional communication

### Age-appropriate content
All tone generation must remain respectful, age-appropriate, and non-explicit. “Playfully flirty” must never become sexual or explicit.

---

## 15. My Writing Style

### Header
Title: **My Writing Style**  
Description: “Use examples you choose to make replies feel more like your own words.”

### Main state
- Enable/disable style application.
- List of profiles.
- Create profile action.
- Short privacy explanation.

### Profile editor
- Profile name.
- Add sample message.
- Paste sample.
- Edit sample.
- Delete sample.
- Select examples to use.
- Preview style description.
- Save.

### Style preview attributes
- Sentence length.
- Hindi-English mixing.
- Emoji preference.
- Common expressions.
- Punctuation.
- Formality.
- Humour.

These should be user-editable observations. Never imply the app secretly learns from other apps.

### Empty state
“No examples added yet. Add messages you wrote yourself to create a style profile.”

---

## 16. Voice Instructions

### Header
Title: **Voice Instructions**  
Description: “Say how you want your message to sound.”

### Idle state
- Microphone action.
- Text instruction alternative.
- Example commands.

### Recording state
- Clear recording indicator.
- Stop action.
- Permission and privacy hint.

### Transcription state
- Editable transcription field.
- Use instruction action.
- Retry recording.
- Cancel.

### Error states
- Permission denied.
- No microphone.
- Speech recognition unavailable.
- No speech detected.
- Network issue if recognition depends on network.

Do not record before the user activates the microphone.

---

## 17. Settings

### Visual structure
Follow the right-hand Keunix reference's grouped-card hierarchy, but use original Abhi Thakur content.

### Header
Title: **Settings**  
Supporting text: “Manage your keyboard, AI connection, and privacy.”

### Group 1 — AI Provider
Rows:
- Gemini API Key
- Selected Model
- Connection Test
- Optional OpenAI (only if configured)

Each row shows a real status and chevron.

### Group 2 — Keyboard
Rows:
- Keyboard Setup
- Language Preferences
- Keyboard Themes
- Typing Preferences
- AI Toolbar Preferences

### Group 3 — Personalisation
Rows:
- Tone Studio
- My Writing Style
- Voice Instructions

### Group 4 — Privacy
Rows:
- Privacy Centre
- Context Sharing
- Delete Writing Examples
- Clear Local AI Data (only if implemented)

### Group 5 — About
Rows:
- About App
- Privacy Policy
- Open-source Notices (if applicable)
- Support (only if configured)

Do not include:
- Creator Center.
- Follower/following counts.
- Social analytics.
- Fake profile statistics.
- Firebase login.
- Google Sign-In.

---

## 18. Gemini API Key Screen

### Header
Title: **Connect Gemini**  
Description: “Use your own Gemini API key to power AI features.”

### Layout
- Provider identity/name.
- Explanation that the user supplies their own key.
- Secure API key input.
- Show/hide icon.
- Save key action.
- Test connection action.
- Model selector.
- Connection status panel.
- Remove key action.

### States
- Not configured.
- Key entered but not saved.
- Testing.
- Connected (only after real validation).
- Invalid key.
- Quota exceeded.
- Model unavailable.
- Network unavailable.
- Removed.

### Security copy
Explain that keys are sensitive. Mask saved keys. Never log or expose the key. If direct client API calls are used, explain that client-side secrets cannot be made perfectly secret from a sufficiently compromised device; a backend proxy is stronger.

---

## 19. Privacy Centre

### Header
Title: **Privacy Centre**  
Description: “You decide what the keyboard can use and what gets shared.”

### Main controls
- Privacy Mode.
- AI features enabled/disabled.
- Context processing.
- Manual context sharing.
- Writing-style profile management.
- Clear/delete controls.

### Context transparency
Before sending context, show:
- Exact text.
- Destination provider.
- Reason for sending.
- Continue and Cancel actions.

### Sensitive fields
When password or sensitive field types are detected:
- Do not collect surrounding text.
- Disable context-based AI actions as appropriate.
- Explain that the field is protected.

---

## 20. Usage & AI Settings

### Header
Title: **AI & Usage**  
Description: “Manage your AI provider and troubleshoot requests.”

### Content
- Active provider.
- Active model.
- Connection state.
- AI enable/disable.
- Real quota/usage information only if supplied by the provider.
- Recent technical errors without storing sensitive prompts.
- Retry and help actions.

Never create invented request counts, token counts, percentages, or usage graphs.

---

## 21. Empty, Loading, Success, and Error Components

Design reusable states for:
- Empty writing profiles.
- Empty custom tones.
- No API key.
- Provider checking.
- AI generating.
- Suggestions ready.
- Copy confirmation.
- Insert success.
- Focus lost.
- No network.
- Quota exceeded.
- Invalid key.
- Context unavailable.
- Privacy Mode enabled.
- Microphone permission denied.

Messages should be plain, helpful, and non-technical where possible.

---

## 22. Three-Phone Presentation Mockup

For a promotional presentation or design handoff, use the extracted video frame as composition inspiration:
- Three modern phone mockups.
- Left: keyboard with AI tools.
- Centre: AI writing assistant prompt screen.
- Right: settings and provider configuration.
- Soft neutral background with a restrained lavender/blue gradient atmosphere.
- Balanced device scale and generous spacing.

This is a marketing/presentation composition only. It must not be confused with the actual app's runtime layout.

The left device should show Abhi Thakur AI Keyboard's real features, not unrelated Keunix content. The centre device should say “AI Writing Assistant” or “What's on your mind?” The right device should show Gemini API configuration, keyboard settings, tone, writing style, and privacy—not creator analytics.

---

## 23. Final UI Acceptance Checklist

- [ ] Home dashboard matches the product's actual purpose.
- [ ] No Firebase or Google login screen.
- [ ] Gemini BYOK screen is present.
- [ ] Provider connection status is truthful.
- [ ] Actual native keyboard is visually and functionally represented.
- [ ] AI toolbar fits compact keyboard dimensions.
- [ ] AI Reply flow includes context preview and consent.
- [ ] Suggestions have Insert, Copy, Edit, and Regenerate.
- [ ] No automatic sending.
- [ ] Humanize, Translate, Rewrite, and Grammar tools are present.
- [ ] Tone Studio includes all required built-in tones.
- [ ] Custom tone editor includes all required controls.
- [ ] My Writing Style uses only deliberately supplied examples.
- [ ] Voice instructions require explicit activation.
- [ ] Privacy Centre includes Privacy Mode and context controls.
- [ ] Settings follow a clean grouped-card hierarchy.
- [ ] Empty/loading/error/success states are designed.
- [ ] No fake statistics, fake ratings, or dead buttons.
- [ ] UI adapts to Android phone and tablet sizes.
- [ ] The design is original and does not copy Keunix branding.

---
