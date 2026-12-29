# ZENX AutoGG + AutoSound

Client-only Fabric mod for Minecraft Java 1.21.11 (Java 21).

## Controls
Press **V** to open the combined two-panel ZENX menu:
- Left panel: AutoGG toggle and custom GG message.
- Right panel: AutoSound toggle and sound pitch controls.
- Settings are saved in `config/zenx-autogg-autosound.properties`.

Commands:
- `/zenx autogg on` / `/zenx autogg off`
- `/zenx autogg message <text>`
- `/zenx autosound on` / `/zenx autosound off`
- `/zenx status`

## Current prototype
- AutoGG watches configured match-end keywords and sends one configurable `gg` per round. It resets when a configured match-start message appears.
- AutoSound records the target when an entity attack is attempted, then waits up to 20 client ticks for hurt-time or health feedback before playing the local hit-confirm sound.
- Sound is local to this client and is not broadcast to other players.

## Cape keybind
ZENX Capes uses `/zenxcapes gallery`; it no longer registers V.

## Important
AutoGG detection is keyword-based and server-specific. Edit `endKeywords` and `matchStartKeywords` in the config file to match your server's round messages. Client-side hit confirmation is based on the target's damage feedback and may vary with server latency or custom server mechanics. The mod does not modify server rules or files.

## Build
Run `gradle build` with JDK 21.
