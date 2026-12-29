# ZENX AutoGG + AutoSound

Client-only Fabric mod for Minecraft Java 1.21.11 (Java 21). No V menu or keybind; control it with client commands.

## Commands
- `/zenx autogg on` / `/zenx autogg off`
- `/zenx autogg message <text>`
- `/zenx autosound on` / `/zenx autosound off`
- `/zenx status`

## Current prototype
- AutoGG watches configured server game-message keywords and sends one configurable GG per connection.
- AutoSound plays a quiet local cue when the attack key is pressed while an entity is targeted. This is an attack cue, not proof that a hit registered.
- Settings are saved in `config/zenx-autogg-autosound.properties`.

## Important
AutoGG detection is keyword-based and server-specific. Edit `endKeywords` in the config file for your server's match-end messages. Sound is local to this client and is not broadcast to other players. The mod does not modify server rules or files.

## Build
Run `gradle build` with JDK 21.
