# Telegram integration plan

LiquidGram is currently a standalone Jetpack Compose prototype. The current demo conversations are local UI state; they are not sent to Telegram servers.

## Upstream project

- Repository: https://github.com/TelegramMessenger/Telegram-Android
- Default branch checked for this plan: master
- License reported by GitHub repository metadata: GPL-2.0

Telegram Android is a full application source tree, not a drop-in Android library. Integration therefore requires a deliberate source-tree merge or a fork-based migration, followed by a complete build and review of upstream build scripts and native components.

## Integration stages

1. Pin an upstream commit and review its license, notices, build instructions, and required configuration.
2. Create a dedicated integration branch; keep LiquidGram UI work separate so upstream updates can be tracked.
3. Configure the Telegram API application credentials locally in the build environment. Never commit API hashes, signing keys, passwords, phone numbers, or login codes.
4. Bring the upstream client source and required native/submodule components into the project while preserving applicable license notices.
5. Apply LiquidGram visual changes incrementally to the actual Telegram screens instead of maintaining a disconnected mock client.
6. Build and test authentication, chat list, one-to-one chats, groups, media, notifications, and video playback.
7. Publish source and license notices required by the upstream license before distributing binaries.

## Current implementation boundary

The current app module is only the visual prototype. It does not contain Telegram authentication, network transport, encrypted cloud sync, real chat history, push notifications, or the planned custom video player. Do not treat demo messages as private Telegram messages.

## Build and release safety

- Debug APKs are CI test artifacts, not signed production releases.
- A release build needs a secure signing setup outside the repository.
- Do not upload secrets to issues, chat messages, commits, or workflow logs.
