Client-side beta for Minecraft 1.21.1 and NeoForge 21.1.268.

- Fixed a Creative inventory crash when The Undergarden 0.9.6 builds its tab on a vanilla server. The tab now skips enchanted books missing from the server registry.
- Fixed a crash during JEI recipe registration when the server lacks the Longevity enchantment. JEI now reads the item's base durability in that case.

Replace the previous Vanilla Gateway JAR in your client's `mods/` directory and restart Minecraft. The fixes apply to allowlisted vanilla connections. Existing server entries carry over.
