# FORK_AUDIT.md — Rasengan patch audit (Phase 7)

*Audit of every custom Rasengan patch against the contract's "needs server internals?" test (§8), with per-world-config recommendations. Fork repo: `C:\Users\Matt_\Desktop\Rasengan`. Upstream base now pinned in the fork README: Purpur `803bf624d9e6616b879a16e6ce3c7e196468c577` (MC 1.21.1). No patches were changed in this phase — this is the recommendation; the maintainer schedules the moves.*

---

## Verdicts

| Patch | What it does | Needs internals? | Verdict |
|---|---|---|---|
| **API 0049 + server 0301** — `setMovementChecksExempt` | Skips "moved too quickly"/flight kicks per player (4 checkpoints in `ServerGamePacketListenerImpl` + elytra validation) | **Yes** — packet-listener internals, THE mobility enabler | **KEEP** (fork-justified) |
| **API 0050** — branded `/version` | French Rasengan branding string | Yes (trivial, cosmetic) | **KEEP** (harmless, zero drift risk) |
| **Server 0298** — rebrand + spark fix | Manifests, jar name, purged-spark version bump | Yes — build system | **KEEP** |
| **Server 0299** — gameplay defaults + `/plugins` category | `doMobSpawning=false` default; red "Reborn Plugins" category; `rasengan.no-hunger`; `rasengan.disable-interactive-blocks` | **Mixed** — see below | **SPLIT** (keep shell, migrate defaults) |
| **Server 0300** — `keepInventory=true` default, AFK idle-kick off | Gamerule default + idle-kick default | **No** | **MIGRATE** |
| **Server 0302** — interactive-block disable in all gamemodes | Removes creative exemption from 0299's block disable | Follows 0299's fate | **SPLIT with 0299** |

## Per-item detail

**0299 `doMobSpawning=false`** — plugin-able today: ShinobiCore's `OptimizationModule` already applies gamerules per world from `config.yml → optimization`. The fork default is redundant belt-and-braces. *Recommendation:* drop from the fork on the next rebase; let OptimizationModule own it per-world (a JJK world may want ambient mobs).

**0299 `rasengan.no-hunger`** — plugin-able (`FoodLevelChangeEvent` cancel + periodic saturation top-up costs ~nothing). The fork version is cheaper (no event fire), but hunger policy is a *world* decision. *Recommendation:* make the fork config **per-world** (cheap patch edit) rather than moving to plugin — best of both: zero event overhead, world-configurable.

**0299/0302 `rasengan.disable-interactive-blocks`** — partially plugin-able (`PlayerInteractEvent` cancel), but the patch short-circuits deeper (saves the whole interaction path's ticks) which is the point on 3 GB. *Recommendation:* keep fork-side, make it **per-world** config; a JJK world may want vanilla workstations.

**0299 `/plugins` "Reborn Plugins" category** — genuinely needs internals (command output). Keep.

**0300 `keepInventory=true`** — pure gamerule; OptimizationModule can set it per world (its config already lists `keep-inventory`). *Recommendation:* drop from fork on next rebase.

**0300 AFK idle-kick off** — `player-idle-timeout=0` in `server.properties` does this with no patch at all. *Recommendation:* drop from fork on next rebase; set server.properties on the host.

## Summary for scheduling

- **Nothing urgent.** All migrations are "on the next rebase" items — none justify a rebase by themselves.
- The one **pre-rebase** cheap win: make `rasengan.no-hunger` and `rasengan.disable-interactive-blocks` per-world keys (patch-local edit, `rebuildPatches`, no upstream movement).
- When a JJK/second world lands, 0299/0300's global defaults become real bugs — schedule the split no later than that.
- Base pin + rebase cadence documented in the fork README (done this phase).
