# Changelog

All notable changes to The Curse are documented here.

## [0.3.0] - 2026-12-13

- Requires a Paper 26.3 server: built against paper-api 26.3, api-version '26.3'.

### Security

- Cursed Spawn (CS25P) summoning now needs the new `curse.summon.cs25p` permission
  (default: true) and is refused where a protection plugin vetoes a block break at the
  player's position (checked with a cancellable `BlockBreakEvent`).
- The crater explosion no longer breaks blocks by default. The previously ignored
  `mechanics.cs25p.explosion.breakBlocks` key is now honoured and ships as `false`; when
  enabled, the summoning player is the explosion source so protection plugins see an
  `EntityExplodeEvent`. Existing configs that still say `true` keep breaking blocks.
- Curse Trigger, Curse Antidote and Undo potions are tagged in their persistent data at
  creation and identified by that tag. A renamed ordinary potion no longer works (the
  Undo Potion's full heal was reachable this way). Untagged potions from older versions
  are still accepted when both name and lore match exactly, which an anvil cannot forge.
  Potions merely named "Bad Omen" no longer start a curse; a real Bad Omen effect still does.

### Changed

- Leaderboard saves are snapshotted on the main thread and written off-thread (temp file,
  then atomic move), coalescing bursts; shutdown drains pending writes and flushes once.
- Plague HUD updates no longer clear the action bar of players standing near a different
  active plague, nor send empty action bars to players who had no HUD.

### Fixed

- Expired cooldowns are pruned, and quit-with-curse records are forgotten after the reset
  cooldown window, so players who never return don't accumulate in memory.

## 0.2.2 - 2026-07-20

### Fixed

- `/curse start|stop|reset|trigger|book <player>` now resolves Bedrock players who join
  through Floodgate under a `.`-prefixed username. Bukkit's `getPlayer(String)` matches a
  prefix of the *name*, so typing `carm` never reached `.acarm` — the name begins with a
  dot. Each typed name is now also tried with the Floodgate prefix, then case-insensitively.
- Failed player lookups now name the player who was typed and list who is actually online.
  Three of the six call sites previously answered a bare `Player not found!` that echoed
  nothing back; Bedrock clients receive no tab completion from Geyser, so this message is
  the only way a prefixed username can be discovered.

## 0.2.1 - 2026-07-19

### Fixed

- SHA256SUMS.txt now records bare JAR filenames instead of the build-time
  `target/` path, so `sha256sum --check` works against downloaded release assets.

## 0.2.0 - 2026-07-13

### Changed

- Updated the build baseline to Paper 26.1.2 and Java 25.
- Updated Maven compiler and shading plugins for Java 25 bytecode.
- Added GitHub Actions for tests, release JARs, SHA-256 checksums, and tagged releases.
- Verified plugin startup and command registration on the current server stack.

### Tested

- Paper 26.1.2 build 74
- Geyser 2.11.0
- Floodgate 2.2.5 build 138
- ViaVersion 5.11.0
