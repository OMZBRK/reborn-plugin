# Shinobi Reborn — Project Architecture & Reference

*Single source of truth for the entire project: infrastructure, fork, plugin suite, systems, conventions and current state. Originally written 2026-07-02 from a full code survey; **rewritten 2026-07-03** after the engine/content refactor, the character-system refactor, the Trail rebuild and the Path Two rework. Supersedes the scattered design docs for "what exists" — see §10.*

---

## 1. What this project is

**Reborn** is a serious, immersive **multi-world RP platform** (MC **1.21.1**). The Naruto world (Hidden Leaf) is the first content world; the architecture separates a **world-agnostic engine** from **per-world content** (ratified in `docs/refactor/BOUNDARY.md`) so JJK/One Piece worlds land on the same engine. The stack:

- A **custom server fork** ("**Rasengan**", forked from Purpur) tuned for RP and custom mobility.
- A suite of **5 first-party plugins** (`com.reborn.*`): ShinobiCore (the engine + Naruto glue), ShinobiAbilities, ShinobiTail, ShinobiSense, ShinobiLearning.
- A **client policy**: client mods are allowed **ONLY for visuals/animations**. Every mechanic is server-side. Hard constraint on all designs.

### Design pillars (from the Game Design Bible)

1. **The GM is the engine.** Systems are levers staff use to author scenes — not autopilot.
2. **Power is earned in fiction and persisted.** One mastery shape everywhere: learn → practice → master → surpass.
3. **Lore-faithful mechanics.** Hand seals, chakra natures, bijū psychology, the Academy, sensor-nin, dōjutsu.
4. **Immersion over UI.** Information is *felt*; command-light; players act through items/keys/seals/toggles.

### Cross-cutting rules

- **No hard gates** — the **chakra economy** (overdraw → exhaustion ladder → KO) is the balancer, plus learning and GM-gating.
- **Everything reuses the shared spines** — the character record, resource pool, `CooldownHud` sections, the engine screen framework, `ItemGiveRegistry`.

---

## 2. Infrastructure & stack

| Item | Value |
|---|---|
| Host | MineStrator (~3 GB RAM) |
| Java | 21 |
| Server jar | `Rasengan-1.21.1.jar` (custom Purpur fork, §4) |
| Fork source | `C:\Users\Matt_\Desktop\Rasengan` (paperweight patch-based) |
| Plugin source | `C:\Users\Matt_\Desktop\ShinobiReborn` (this repo, **git**) |
| Plugin API | `org.purpurmc.purpur:purpur-api:1.21.1-R0.1-SNAPSHOT` (mavenLocal, published by the fork) |
| Optional deps | MagicSpells (jutsu payloads) |

---

## 3. Repository layout, versions & build workflow

```
ShinobiReborn/            # git repo (initialized 2026-07-02)
├── V0/                   # FROZEN legacy plugins — reference only, out of the reactor.
├── V1/                   # ACTIVE — fork-native Maven reactor: ShinobiCore,
│                         # ShinobiAbilities, ShinobiTail, ShinobiSense, ShinobiLearning
├── Builded/              # DEPLOY FOLDER — Rasengan jar + all 5 plugin jars + datapacks
├── docs/refactor/        # survey + decision docs (SURVEY, BOUNDARY, CHAR_SURVEY,
│                         # TRAIL_SURVEY, PATH2_NOTES, FORK_AUDIT)
└── *.md                  # design docs (see §10)
```

**Branch lineage (each built on the previous, all reactor-green):** `refactor/engine-seam` → `refactor/character` → `fix/trail` → `rework/path-two` → `tune/path-two-momentum` → `tune/path-two-dash` (current head).

### Build workflow

1. **Fork change?** In the Rasengan repo: `applyPatches` → edit → `rebuildPatches` → `createMojmapBundlerJar` → `publishToMavenLocal`.
2. **Plugins:** `mvn clean package` in `ShinobiReborn/V1` (or `-pl <module> -am`; full reactor before declaring cross-module work done).
3. **ALWAYS refresh `Builded/`** after any build (standing rule; `build.bat`).
4. Smoke-test rig: boot the built jars in a scratch server folder and grep the enable lines — used after every refactor phase.

### Critical operational rule — config shadowing

`saveDefaultConfig()` never overwrites an existing `config.yml`. **Changing a shipped default does nothing live until the config is regenerated.** Inline `cfg(key, default)` reads with keys *absent* from the shipped config take effect immediately — the deliberate pattern for all feel/tuning values (`mobility.path-two.*`, `mobility.trail.*`, `storage.backend.*`).

---

## 4. The Rasengan fork (Purpur fork)

Identity: `org.purpurmc.purpur:1.21.1-R0.1-SNAPSHOT`, branded `Rasengan`; `Brand-Id` stays `purpurmc:purpur`. **Upstream base pinned** (fork README): Purpur `803bf624` ("Final 1.21.1 Upstream (Paper)"); rebase cadence documented there. Per-patch audit: `docs/refactor/FORK_AUDIT.md`.

**Custom patches** (2 API + 5 server): API 0049 + server 0301 — **`Player#setMovementChecksExempt`** (THE mobility enabler; keep); API 0050 — branded `/version`; server 0298 — rebrand + spark fix; server 0299 — gameplay defaults + red "Reborn Plugins" `/plugins` category + `rasengan.no-hunger` + `rasengan.disable-interactive-blocks`; server 0300 — keepInventory + no idle-kick; server 0302 — interactive-block disable in all gamemodes. Audit verdicts: 0049/0301/0298 keep; 0299/0302 split (make the two configs per-world); 0300 migrate to plugin/server.properties on the next rebase — none urgent before a second world.

**Standing greenlight:** new Rasengan API events/APIs whenever they improve a plugin feature (prefer generic names).

---

## 5. Plugin suite at a glance

| Plugin | Role | Depends |
|---|---|---|
| **ShinobiCore** | The **engine** (character/account, resource+overdraw, KO/injuries, skills/rolls, technique registry, screen framework + theme, HUD, DataStore persistence, item registry, api events) **plus** Naruto glue and feature systems (medic, sit, cinematic, backpack, lore, vanish, dummy, grapple/zipline) | — |
| **ShinobiAbilities** | Naruto technique *execution*: jutsu pipeline (mudra → MagicSpells), the whole mobility engine (paths, parkour, trails), learning minigames, fūinjutsu link. Ships & loads `abilities.yml` into the engine registry | Core (hard), MagicSpells/ShinobiTail (soft) |
| **ShinobiLearning** | Academy curriculum, graduation, sensei squads | Core (hard) |
| **ShinobiSense** | Perception & info-war: sensing pulse, suppression, genjutsu/Kai, dōjutsu | Core (hard) |
| **ShinobiTail** | Jinchūriki/Bijū: transformations, GM dials, inner world, Union | Core (hard) |

**Inter-plugin access goes through the api seam** (`com.reborn.shinobicore.api`), NOT the singleton: dependents resolve `@Stable` interfaces from Bukkit's `ServicesManager` — `CharacterService`, `ResourceService`/`ResourcePool` (resource id `"chakra"`), `KoService`, `SkillService`, `HudService`, `ItemGiveService`, `MobilityService`, `TechniqueRegistry`, `ProgressionLadder`, `ScreenRouter`, `DataStore`. `ShinobiCore.get()` and its concrete accessors are an **`@Internal` facade** — do not add new cross-module call sites on them. ShinobiAbilities bundles its resolved services in a `CoreServices` record whose accessor names mirror the old facade.

**Custom events:** `api.event.CharacterSwitchEvent` (fired by the atomic switch; 5 subscribers), `event.KoEnterEvent`, and the generic pair `api.event.ResourceDepletedEvent` / `api.event.CharacterDamageEvent` (fired via their `@Deprecated` Naruto-named subclasses `ChakraDepletedEvent` / `ShinobiDamageEvent`, shared handler lists), plus `event.InjuryApplyEvent`.

---

## 6. ShinobiCore (the engine) — detail

**api seam (`api/`):** the `@Stable` contract surface above + `@Stable`/`@Internal` annotations. The `ShinobiCore`→`RebornCore` artifact rename is **deliberately deferred** (data-path/namespace sensitive; BOUNDARY.md §6).

**Character system** (`character/`): multi-character roster per account (`characters/<player-uuid>.yml`, whole roster per file, **async writes** with per-file locks). Since the character refactor:
- **`LearnedState`** is the one source of learned abilities — mastery map, *known == key present* (YAML section `learned:`, mastery-0 entries written; legacy `known-abilities`/`ability-mastery` folded on load with a one-time `.bak`). Semantic note: with `require-learned: false`, casting an unlearned jutsu learns it at its first mastery tick.
- **`setActive` is one atomic pipeline** — announce (`api.event.CharacterSwitchEvent`, fired BEFORE capture so the hotbar hijacker restores in time) → teardown previous (capture HP/position/inventory, save, strip keyed modifiers) → publish → apply next (stats, inventory apply-or-seed, teleport, display-after-teleport + 1-tick retry, visibility, welcome, save). Sub-steps private; `reapplyStatsIfActive` is the only sanctioned out-of-switch apply. Quit captures inventory.
- **Attribute modifiers are `NamespacedKey`-keyed** (`shinobicore:agility_speed`); `stripKeyed` removes by key + one-release legacy UUID/name fallback. Scale/max-HP are base-value writes.
- **Dirty-tracked persistence**: `ShinobiCharacter implements CharacterData`; setters flip a dirty flag (value-compared on the autosave-hot paths; `LearnedState`/`ChakraPool` contribute via mutation counters). `CharacterAutoSave` (60 s, TPS-deferred) **skips clean characters**; switch/quit full saves remain.

**Chakra economy** (`chakra/`): `ChakraPool` `consume()` vs **`overdraw()`** (debt); `ExhaustionManager` debuff ladder → auto-KO. Pool implements api `ResourcePool`. No passive regen — meditation only.

**Technique registry** (`technique/`): the ability catalog now lives in the engine — `AbilityRegistry` (implements api `TechniqueRegistry`) + model types (`Ability`, `JutsuRank`, `Mudra`, `JutsuMeta`, `JutsuItemType`, …), created empty at Core boot step 0b and registered under both the api interface and the concrete class. **The data stays content-owned:** ShinobiAbilities ships `abilities.yml` in its own data folder and loads it at its boot step 1 (live data path unchanged).

**GUI** (`gui/`): the engine **screen framework** (`gui/framework`: `Screen`, `View`, `Ui`, `ScreenManager` — with `onRawClick`/`onRawDrag`/`onClose` hooks, force-close on switch/KO) behind `api.ScreenRouter`; the neutral `GuiHolder` marker; **`GuiTheme`/`Themes`** (design tokens as a swappable theme — palette, panels, title sigil, sound cues; defaults ARE the Naruto look, a JJK theme is a token swap). **`CoreGuiRouter`** routes ALL fifteen Core screens (character list/edit/leaf-test/clan-picker, KO action/état/fouiller, medic soigner/injury-list/treatment, rencontrer root/give-name/nick-picker/give-target/name-request), each a `CoreScreen`. **The 1117-line `GuiListener` switchboard is deleted.** `GuiBuilder` survives only for the backpack/cinematic/vanish GUIs (own listeners) — retire when those migrate. Ui action tags use the transient `reborn:` PDC namespace; Abilities' `Keys` keeps `shinobiabilities:` for real items.

**Persistence** (`data/`): the `DataStore` seam — `CharacterDataStore` skeleton (cache/dirty/autosave) with `YamlCharacterDataStore` (default file backend; Tail/Learning stores ride it) and `SqlCharacterDataStore` (**embedded H2** 2.3.232, shaded+relocated into the Core jar, table-per-store, records as YAML text) for the coming query-shaped modules (missions, letters, leaderboards). Per-store switch: `storage.backend.<store>: yaml|sql`. No data migrated.

**KO & injuries** (`ko/`), **Medic** (`medic/`), **Skills & rolls** (`skill/`, 7 skills, three-band `RollService`), and the feature systems (`sit/`, `dummy/`, `cinematic/`, `vanish/`, `backpack/`, `lore/`, `optimization/`, grapple/zipline `mobility/`) are functionally as before — their GUIs now ride the framework (KO + medic clusters). The **Phase 5 decomposition** (features → toggleable `Module`s) is planned but deferred.

---

## 7. ShinobiAbilities (execution & mobility) — detail

### 7.1 Jutsu pipeline (`jutsu/`)

Engine `TechniqueRegistry` (loaded from this plugin's `abilities.yml`, 215 techniques) → per-character **bindings** → **hotbar picker** (F opens, LOWEST priority) → **incantation/mudra** → **execution** (`JutsuExecutionManager`: gates, chakra **overdraw**, cooldowns) → **payload** (MagicSpells bridge). Mastery grows per cast. GUI screens ride the engine framework via `GuiRouter`/`AbilityScreen`.

### 7.2 Mobility — the "paths" model

A fresh character knows **no mobility**; exactly **one path** (staff-set via `/mobility path <perso> <none|one|two>`, stored in `mobility-paths.yml`). *Mastered = path ≠ NONE.*

**Path ONE — "Voie du Chakra"** (`MobilityModule` + `MobilityListener`): dash, double/wall-jump, climb, shockwave. Gated at `MobilityListener.groundGame()` (`path == ONE`). Hard-won listener rules kept as comments (kill creative-flight, keyed modifiers, `PlayerMoveEvent` deltas over `getVelocity()`).

**Utility rides (Trail + zipline)** unlock with **ANY mastered path** via `rideEligible()` — hoisted out from behind `groundGame` (2026-07-03).

**Trails** (`TrailManager`, rebuilt 2026-07-03): staff-built anchor chains (`/trail`, `trails.yml`). F on **either endpoint** rides toward the far end. The ride is a **feedforward state machine**: each hop is a precomputed symmetric parabola (duration from horizontal distance; apex exactly `arc-apex-height` above the higher endpoint) followed by **teleport interpolation with relative yaw/pitch flags** (position server-authoritative, camera free) — no velocity steering, no rubber-band; ease-in ramp per hop (`arc-ramp`); **dwell** on every anchor (`dwell-ticks`, ~0.3 s). Fail-safes: obstruction abort, death/delete/quit/external-teleport/KO teardown; **`MobilityListener.onTeleport` exempts ride-issued teleports (`isRideMove`) — load-bearing.** All keys inline-cfg under `mobility.trail.*`.

**Path TWO — "Voie du Flux"** (`MobilityPathTwoModule`, reworked + tuned 2026-07-03): momentum free-running, fully server-side. Model:
- **Momentum is the single speed source**, built on the ground during Naruto-run (gated on `motionH` position deltas — never `getVelocity()`), one knob `run-speed-target` (1.05, midpoint). **Air preserves and steers, never adds**: velocity rotated toward the look at `air-turn-rate`, magnitude capped by `momentumAirCap(eff)` (matches run pace at full momentum) with overspeed bleed.
- **Momentum never hard-stops**: ground friction on ground only; gentle air bleed; **effective floor** (`momentum-floor`) keeps re-jump pop; **grace window** (Option A, `momentum-grace-ms` 3500) resets on SOLID ground contact (`groundTicks` flicker-proofing) — rhythm chains never drain; a long single air-time drains past the floor (no cliff float).
- **Leaps seed from input intent** (`inputWish`: motion quantized to 8 look-relative sectors) — the committed dash branch and the wish inversion are gone; every leap is steerable; the backward-leap wall loop is dead; no wall geometry queried.
- **The dash** (running leap) is **anchored to run speed and bursts above it**: launch = `momentumAirCap(eff) · dash-speed-scale (2.0)`, carried by the slow bleed (0.012) through a stretched arc (`dash-reach` 1.8) — burst-and-carry, one source of truth with the run.
- **Pitch is the control language**: look up ≥ 25° = eased rise (velocity rotated upward, magnitude preserved, per-air-session budget drains with airtime, **pumpable** via horizon-cut) — never flight; look down ≥ 35° = committed dive (ease toward aim + `dive-accel`) with **sticky plant** on contact (pitch at contact decides plant vs flow; flow keeps the roll/bunnyhop chain).
- Full cfg inventory + tuning guide: `docs/refactor/PATH2_NOTES.md`. Naruto Run lives here (sneak-tap toggle; run ON = single-space leap, OFF = double-tap leap). `setMovementChecksExempt` while airborne/sliding. Quit/KO/water/path-switch teardown strips all four keyed mods.

### 7.3 Techniques & learning support (`techniques/`)

`LearningShelfManager` (shelf screens on the engine framework), `LearningMinigame`, `TechniquesService`, `ParcheminItems`, `EncyclopediaBook`.

---

## 8. The satellite plugins — detail

### ShinobiLearning
Academy per-character state (`data/academy/<char-uuid>.yml` on `YamlCharacterDataStore`); `/academy enroll|lesson|graduate`; graduation = GENIN + skill points + the Academy Three. Squads in-memory (no persistence yet). Resolves `CharacterService` from the seam.

### ShinobiSense
The Perception Web: `/sense` fuzzy pulse (Perception-scaled via `SkillService`), suppression toggle, genjutsu/Kai, dōjutsu. Resolves `CharacterService` + `SkillService`.

### ShinobiTail
Bijū registry `beasts.yml`; per-character jinchūriki data (`YamlCharacterDataStore`); GM dials; transformation engine; inner world; Union. Resolves `CharacterService` + `ResourceService` + `KoService`. `auraRange(uuid)` consumed by ShinobiSense.

*Removed 2026-07-02:* ShinobiCrowd + ShinobiStaff (do not resurrect without an explicit request).

---

## 9. Current state, in-flight work & backlog

**Live & building:** everything above compiles (full reactor green on `tune/path-two-dash`), deployed via `Builded/`; boot-smoke-tested after every phase.

**Awaiting in-game passes (maintainer):**
- **B2 batch click-test** — the fifteen migrated Core screens (checklist in the character-refactor report).
- **Track A switch matrix** — A→B→A with full inventory, relog, KO-during-switch, legacy-save migration (`.bak` appears).
- **Trail feel** — arc constants (`arc-apex-height`, `arc-ramp`, `dwell-ticks`) live-tunable.
- **Path Two feel** — the PATH2_NOTES dials (speed midpoint, floor pop, grace chains, cliff drain, dash burst/reach).

**Known deferred/TODO:**
- Character refactor **B3** (anvil input replacing the ChatInputManager chat trips — its prompt strings still English), **B4** (roster pagination, delete click-to-confirm, navigation polish), **C1** (diff-gated client-HUD feed), **⛔C2** (launcher/in-world split — product decision), **⛔D** (world-agnostic character core + Naruto `worldData` component; boundary already ratified).
- Architecture **Phase 5** (Core features → toggleable `Module`s) and the **engine artifact rename** (both deliberately deferred).
- `GuiBuilder` retirement (blocked on backpack/cinematic/vanish GUI migration); `KoEnterEvent` relocation to `api.event`.
- OptimizationModule kebab-case gamerule warnings (task chip filed); parkour-driven path learning; squad persistence; Bible backlog (Execution Profiles, Chūnin exams, Corbeau/Missive → **use the DataStore/SQL seam**, Bingo Book, missions/economy, launcher).
- **World height datapack**: NOT applied — never change `min_y` on an existing world.

---

## 10. Document index

| Doc | Status |
|---|---|
| `ARCHITECTURE.md` | **This file** — current reality (rewritten 2026-07-03). |
| `CLAUDE.md` | **The contract** — non-negotiables, multi-world doctrine, architecture rules. Overrides habit; maintainer ratifies amendments. |
| `docs/refactor/SURVEY.md`, `CHAR_SURVEY.md`, `TRAIL_SURVEY.md` | Point-in-time phase-0 surveys (historical snapshots — do not update). |
| `docs/refactor/BOUNDARY.md` | **Ratified** engine/content classification + rename deferral (with status addendum). |
| `docs/refactor/PATH2_NOTES.md` | Path Two living notes: root causes, full cfg inventory, tuning guide. |
| `docs/refactor/FORK_AUDIT.md` | Per-patch fork audit + scheduling recommendation. |
| `Reborn_GameDesign_Bible.md` | Master design vision (intent). |
| Per-system `*_DESIGN.md`, `Scroll_Catalogue_Encyclopedia_SPEC.md`, `Reborn_NewShinobi_PlayerLoop_DESIGN.md` | Design intent, partially shipped. |
| `Reborn_Optimization_Review.md` | Audit — remaining ▶ items are backlog (particle guard + config caching since landed for trails). |
