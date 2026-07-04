# TRAIL_SURVEY.md — Trail system Phase 0 survey

*Generated 2026-07-03 from source on branch `fix/trail` (on top of `refactor/character`). All five survey questions answered; the oscillation cause and the path gate are confirmed below.*

---

## 1. Anchor model

- `TrailManager.Trail(name, worldName, List<Vector> points)` — a plain **ordered anchor list** ([TrailManager.java:42](../../V1/ShinobiAbilities/src/main/java/com/reborn/shinobiabilities/mobility/TrailManager.java)). No per-trail region/id beyond the lower-cased name key; ≥ 2 points required.
- Persisted in `plugins/ShinobiAbilities/trails.yml` as `<name>.world` + `<name>.points` (list of `"x,y,z"` strings). Synchronous save on every edit.
- Editing: `/trail create|add|finish|cancel|undo` (staff, `TrailCommand` → `editCreate/editAdd/editFinish/...`) plus a hotbar editor (`TrailEditorSession`/`TrailEditorListener`) and a preview map item (`TrailMapItem`/`TrailMapListener`). Anchors are captured at the player's location (`p.getLocation().toVector()`), so an "anchor top" is wherever the staff stood — there is no block-snap.

## 2. F-trigger path & the exact gate

`MobilityListener.onSwapHands` (NORMAL priority; the jutsu picker owns F at LOWEST) runs the chain: zipline cancel → grapple cancel → **trail cancel** (`isRiding` → `stopRide`) → `if (groundGame(p) == null) return;` → zipline activate → **`trails().tryStartRide(p)`**.

**The Phase 1 gate is `groundGame(p)`**: survival/adventure + active character + not KO + not in training + **`paths.get(c.id()) != Path.ONE → null`** (comment: "the Voie du Chakra kit only works once Path One is learned"). So trail start (and zipline activate — same branch) is Path-One-only today. `MobilityPaths` API: `pathOf(Player)` / `get(UUID characterId)` returning `NONE|ONE|TWO` — mutually exclusive single path, no separate "mastery" flag; *mastered path == path != NONE*.

`tryStartRide` itself gates: `mobility.trail.enabled`, not already riding, not hotbar-editing, within `mobility.trail.activation-radius` (3.0) of **anchor 0 only** (`pointLocation(0)` — Phase 2's other endpoint is absent).

## 3. Ride ticker — oscillation cause CONFIRMED (with nuance)

`ensureRideTask()` — one shared 1-tick task for all riders:

- Progress `r.t` (0 … n−1) advances at constant world speed: `dt = leap-speed / segLen`.
- Position sampled on a **Catmull-Rom spline through ALL anchors** (`catmullRom(pts, t)`), *not* the per-hop parabola of the reference — the curve shape itself is why arcs look wrong (CR overshoots/undershoots vertically depending on neighbour anchors, no controlled apex, and it never "lands on" an anchor because there's no per-anchor arrival).
- **Drive: `p.setVelocity(target − p.getLocation())` EVERY tick** + `setFallDistance(0)`. This is the suspected feedback seek, aimed at a moving spline sample rather than the next anchor: the player's real position lags the sample (client physics, drag, gravity between ticks), so the correction vector swings — the rubber-band/rollback feel. The code comment claims "only ever points forward… no rollback", but that only holds if the player never passes the sample; any overshoot (short segments, high speed, lag spike) flips the vector.
- Arrival: none per-anchor. Only trail-end (`r.t >= n−1`) → `finishRide` (small forward hop + action bar). **No dwell** state exists.
- Config (`max-ride-ticks`, `leap-speed`) read **per tick** ✓ (the optimization-review "cache ride config" item is still open). Particles ARE already TPS-guarded (`Tps.shouldDefer()` before `spawnParticle`) — that half of Phase 5.1 is done.

## 4. Particles / config

One `CLOUD` particle burst per rider per tick at the player location, guarded by `Tps.shouldDefer()` ✓. Ride config per-tick reads as above. `enabled()` and `activation-radius` read per F-press (fine).

## 5. Prior spec

`Trail_System_PROMPT.md` was deleted 2026-07-02 (ARCHITECTURE.md §10 — "superseded by code"). Nothing to extend; this survey is the current reference.

## Phase-3 hazards found (must handle in the rewrite)

1. **`MobilityListener.onTeleport` calls `trails().stopRide(p, false)`** — teleport-interpolation fires `PlayerTeleportEvent` every tick, which would kill the ride on its own first frame. The ride's teleports must be recognizable (an "applying ride movement" flag checked by that handler) or the handler must skip players currently being moved by the ride ticker.
2. `coreSessionActive`/ride interplay: `MobilityListener` already stands down fully while `isRiding` (comment documents the "space fights the ride" stutter — paid-for). Keep `isRiding` semantics identical so that stand-down keeps working.
3. Abort paths already wired (quit / teleport / character switch / KO all call `stopRide`) — Phase 5 hardens rather than invents. `stopRide` currently only clears the map + fall distance; the rewrite's dismount must also clear any ride-flag state it adds.
4. JutsuListener's F-defer predicate references `trails().isRiding` too (F during ride = cancel, never picker) — signature must stay.

## Recommendation for Checkpoint 0

- Phase 1: change `onSwapHands` step 5's gate, not `groundGame` itself — `groundGame` gates the whole Path-One kit (double-jump etc.) and must stay Path-One. Concretely: hoist the trail (and arguably zipline) start out from behind `groundGame` and gate it on a new capability check `hasAnyPath(p)` (`pathOf(p) != NONE`) + the same survival/KO/character guards. Zipline: **ask** — same change or leave Path-One?
- Phase 3: per-hop symmetric parabola as specced, teleport-driven, with the onTeleport exemption; the Catmull-Rom sampler + per-tick setVelocity die.
