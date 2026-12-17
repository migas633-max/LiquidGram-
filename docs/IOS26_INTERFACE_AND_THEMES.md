# iOS 26 interface and theme system

## Product direction

LiquidGram should reproduce the Telegram for iOS interaction model and visual hierarchy as closely as Android allows. This is not a request for a generic dark/glass redesign. The fixed interface specification includes:

- iOS-style chat list: compact top navigation, stories row, chat filters, clean full-width conversation rows, avatars, timestamps, unread badges and message status.
- iOS-style conversation: centered peer header, pinned-message banner, native-feeling incoming/outgoing bubbles, media cards and a compact composer with attachment, text, emoji/sticker and voice actions.
- iOS-style profile: large avatar and identity header, music/status line, grouped profile information, profile sections/tabs and stories/albums.
- Matching typography scale, spacing, corner radii, icon weight, navigation transitions, gestures, pressed states, sheets and animations.
- Responsive layout for Android phones and both portrait/landscape orientations.

The uploaded screenshots are the primary visual references for chat list, conversation and profile. They describe the target hierarchy and styling, not literal user data or content.

## Appearance versus theme

Keep the interface structure independent from its color palette.

- The iOS-like geometry, typography, icon placement and interactions remain consistent when a theme changes.
- Users can choose light/dark appearance and custom accent, surface, text, bubble and wallpaper colors.
- Theme changes must not rearrange controls or replace the iOS-like interface with a different layout.
- Include preview, apply, reset and saved themes.

## Theme import compatibility

Telegram's platform formats differ:

- Android theme files use the .attheme extension.
- Telegram for iOS uses the .tgios-theme extension.
- Telegram Cloud Theme links use t.me/addtheme/... and are resolved through Telegram's theme API when Telegram account/network integration exists.

Implement in stages:
1. Add a theme model and central color-token provider; remove hard-coded colors from UI components.
2. Add Android .attheme import via Android document picker. Parse supported key/value color entries, validate input, show preview, then apply.
3. Add Cloud Theme link handling after Telegram authentication/API integration is available.
4. Investigate .tgios-theme conversion separately. Do not claim full compatibility: iOS and Android theme engines expose different keys and rendering behavior, so some values may need mapping or be unsupported.
5. Persist selected theme and imported theme definitions locally.

## Important implementation boundary

The current Compose app is a visual prototype. It is not yet a full Telegram client and cannot honestly promise real Telegram cloud themes, account sign-in, messages, media or synchronization. Those require integration with the Telegram Android source and its GPL-2.0 licensing obligations.

## Acceptance checks

- Changing theme colors does not alter layout or interaction.
- Imported .attheme is validated and previewed before applying.
- Unsupported theme keys are ignored safely and reported in preview details.
- A failed import never replaces the currently applied theme.
- Chat list, conversation and profile remain visually coherent in both light and dark palettes.
- Screenshots are compared against the supplied iOS Telegram references at matching device dimensions.
