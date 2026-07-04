# Reborn — Optimization, Physics & Architecture Review

*Full-project audit (six modules) with a prioritized improvement plan. **✅ = applied this pass** (statically verified, needs a build). **▶ = recommended** (do with a compiler — risk noted). All file refs are host paths under `C:\Users\Matt_\Desktop\ShinobiReborn`.*

---

## 0. Applied this pass (safe, low-risk wins)

- ✅ **TPS guards on cosmetic/particle tickers** (`Tps.shouldDefer()`): `ChakraDisplay.tick`, `BackpackListener` lockdown ticker, `SealingLink` (guards only the per-tick `drawLink`, not the seal logic), `InnerWorldManager` aura task, `TransformationManager.tickAura`. These drop cosmetic frames under lag instead of piling work on a stressed tick.

### Second pass — architecture + perf + physics

- ✅ **Shared character-resolution API** — `CharacterManager` now owns `resolveOwned` / `resolveByName` / `resolveOwnedById` / `findOnlinePlayerByCharacter` / `allCharacterNames` + a canonical `ResolvedCharacter`. The five duplicated resolvers (`SkillCommands`, `ExhaustionManager`, `SenseService`, `AcademyStore`, `JinchurikiStore`×2) now delegate to it.
- ✅ **NamespacedKey caching** — `BackpackItem` (static) and `BackpackEntityManager` (instance) cache their PDC keys instead of re-allocating `new NamespacedKey(...)` on every read/write.
- ✅ **FloorShockwave float fix** — the pinned slam now accelerates downward to a terminal speed each move tick, so vanilla drag/gravity can't make deep slams feel floaty.
- ✅ **CharacterEmote** — TPS guard on the per-tick bubble follower (skips the cosmetic teleport under lag, still counts toward lifespan + cleanup).
- ✅ **Climb flicker** — cling particle uses the per-entity tick clock (`getTicksLived`), not wall-clock, so the rhythm is boot-epoch independent.
- ✅ **AirToken false-blip grace** — a single stray airborne sample no longer resets the refill dwell (tolerates 1; ≥2 resets), so the leap economy survives jitter.
- ✅ **welcomeTicker** — TPS guard.
- ✅ **Click-sequence window** — 2000 → 2500 ms for a touch more rhythm grace.
- ✅ **TabListManager O(n²) → O(n)** — friends + "met" are now computed in a single roster pass per viewer (was two passes), halving the `getActiveOrLastSeen` / `styledNameFor` work per tick. Inconnu still hidden.

*Reviewed, no change needed:* `NarutoRun` (already TPS-guarded; drain + particles both 10L, wind a deliberate 1 s loop), `TrailManager` (particle already guarded; ride movement can't be deferred), `ChakraDisplay` (already diff-gates its writes + TPS-guarded), `TransformationManager` aura (reads live rage each frame — no real desync to fix).

---

## 1. Performance (remaining recommendations)

- ▶ **`ChakraDisplay.tick`** — also **diff-cache** per player: only `setLevel`/`setExp` when the value changed beyond the epsilon (it already partly does; cache last sent to skip the loop body entirely when unchanged). *risk low.*
- ▶ **NamespacedKey caching** — `BackpackEntityManager` (displayTagKey/interactionTagKey/backpackIdKey) and `BackpackItem` allocate `new NamespacedKey(...)` per call; make them cached `final` fields (or `PdcAccess.key(...)`). Hot on every entity click/item serialize. *risk low.*
- ▶ **`TabListManager` per-viewer O(n²)** — `tick()` renders every viewer, and `friendDisplayLines` + `metDisplayLines` each iterate `getOnlinePlayers()`; at 20+ players that's hundreds of lookups/tick. Build one `online → activeChar` snapshot per tick and pass it into both; consider a `lastRendered` footer cache (like `CooldownHud`) to skip unchanged repaints. *risk medium (touches the tab I just edited).* 
- ▶ **`TrailManager`** ride ticker — cache config at start; add a TPS guard if it spawns particles. *risk low/med.*
- ▶ **`CharacterEmote`** bubble follow runs every `1L`; add a TPS guard or move to `2L`. *risk low.*
- ▶ **`CharacterManager.welcomeTicker`** — add a TPS guard. *risk low.*
- Already-good (no change): `NarutoRun`, `CooldownHud` (TPS-aware + line-diff) — use them as the model.

## 2. Physics / responsiveness (feel)

- ▶ **`FloorShockwave` (HIGH)** — the slam re-applies velocity each tick but vanilla gravity still decays it, so deep slams feel *floaty*. Counter gravity per tick (`slam.setY(slam.getY() - 0.98)`) or only re-apply until `onGround`. *risk med — test the slam arc.*
- ▶ **`TransformationManager` aura↔rage desync** — aura ticks at `5L`, logic at `20L`, so colour/intensity lags an escalation by up to ~1s ("aura realizes it's angry late"). Cache the rage value the aura reads, or sync both to `10L`. *risk low/med.*
- ▶ **`TransformationManager` regen jumps** — health/chakra regen applies once per `20L` as a visible jump; tween it across the second (5 small steps). *risk low.*
- ▶ **`NarutoRun` drain/particle desync** — chakra drains every `10L`, wind SFX every `20L`; align them so cost and feedback match. *risk low.*
- ▶ **`AirTokenManager` ground-grace** — a single false `onGround` (water edge, lag) resets the refill dwell; add a 2-tick grace before resetting so laggy servers don't break the leap economy. *risk med.*
- ▶ **`Climb` wall-clock flicker** — particle timing uses `System.currentTimeMillis()/250 % 2`, so the flicker rhythm depends on server boot epoch; use a per-cling tick counter. *risk low.*
- ▶ **Click-sequence window** — `CLICK_SEQUENCE_WINDOW_MS = 2000` can just miss an experienced player's rhythm after a 6-step cast; bump to ~2500ms or tighten to 3 clicks/1500ms. *risk low.*
- Already responsive (no change): `IncantationManager` (gate-before-incant, instant quick-cast), `SenseService` (on-demand).

## 3. Architecture (refactors — mostly with a compiler)

- ▶ **Shared character-resolution API (HIGH value, low risk)** — the same "resolve character by name via `rosterView()`" is reimplemented in ShinobiTail, ShinobiLearning (`AcademyStore`), ShinobiSense, and Core. Add to `CharacterManager`: `resolveByName(String)`, `findOnlinePlayerByCharacter(String)`, `allCharacterNames()`. Then delete the local copies. *Biggest dedup win.*
- ✅ **Generic `YamlCharacterDataStore<T>` base** — DONE. New `com.reborn.shinobicore.data.{CharacterData, YamlCharacterDataStore}` owns the cache + autosave + dirty-flag + per-UUID-file lifecycle. `JinchurikiStore` and `AcademyStore` now `extends` it and override only `create` / `read` / `write` / `shouldPersist`; both data classes implement `CharacterData`. Public API of both stores unchanged.
- ✅ **Promote the ability catalog/registry to Core** — DONE (engine-seam refactor Phase 3, 2026-07-02): `AbilityRegistry` + model types live in `shinobicore.technique` behind api `TechniqueRegistry`; ShinobiAbilities still ships & loads `abilities.yml` (data stays content-owned); Learning/Sense read via the seam.
- ✅ **Promote the GUI framework to Core** — DONE (engine-seam refactor Phase 4, 2026-07-02), exactly along the audited plan: `ScreenRouter` api interface, neutral `GuiHolder`, framework (`Screen`/`View`/`Ui`/`ScreenManager`) in `shinobicore.gui.framework`, `reborn:` PDC namespace for transient action tags. The character refactor (B2) then migrated all 15 Core screens onto it and deleted `GuiListener`.
- ▶ **Standardize manager lifecycle** — settle on `start()/stop()/reloadConfig()` (or `onEnable/onDisable`) across all managers + a `requireCore(plugin)` helper that logs+disables on missing Core. *value med, risk low — folds into the deferred Phase 5 Module decomposition.*
- ▶ **`ProtocolLibHelper` in Core** — now that ProtocolLib is in, centralize `isAvailable()` + `getManager()` (future Sense/Tail packet FX; ShinobiCrowd removed 2026-07-02). *value low, risk low.*
- ✅ **Group learned-state** — DONE (character refactor Track A1, 2026-07-03): `LearnedState` on the character is the one source of learned abilities (known == key present; YAML `learned:` section, legacy keys folded with `.bak`).
- ✅ **Document the Core API surface** — DONE (engine-seam refactor): `com.reborn.shinobicore.api` `@Stable` interfaces via ServicesManager; the concrete accessors are the `@Internal` facade.

---

## 4. Recommended order (with a compiler)

1. ✅ Build the current pass + confirm green *(user confirmed full 6-module build)*.
2. ✅ **Shared character-resolution API** — done; 5 duplicates delegate to Core.
3. ✅ **NamespacedKey caching + TPS guards** — done (BackpackItem/EntityManager, CharacterEmote, welcomeTicker); **TabListManager** merged to a single-pass instead of a snapshot.
4. ◐ **Physics** — ✅ FloorShockwave float fix, ✅ Climb flicker, ✅ AirToken grace, ✅ click-window. Transformation aura/regen tween intentionally deferred (gameplay-affecting — wants in-game tuning, not a blind edit).
5. ✅ **Generic YAML store base** — done. ⚠ **GUI framework → Core** — audited & deferred: not a clean lift (Screen→GuiRouter, View→AbilitiesGuiHolder, Ui→Keys couplings); needs a compiler-in-loop session (see §3).
6. ✅ **Catalog → Core** (the big refactor) — done deliberately in the engine-seam refactor (Phase 3), compiler-in-loop, boot-order preserved (registry created empty at Core boot 0b, filled by Abilities at its step 1).

> **Rebuild after this pass:** ShinobiCore + all dependents (Abilities, Tail, Sense, Learning). This session changed Core (resolution API, `data/` store base, TabListManager, backpack keys, emote/welcome guards) and ShinobiTail + ShinobiLearning (stores now extend the Core base), plus mobility/feel fixes in ShinobiAbilities. Build from the reactor root so module order resolves.
