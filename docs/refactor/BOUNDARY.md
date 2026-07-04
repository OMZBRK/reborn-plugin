# BOUNDARY.md — engine vs. content classification

*Phase 2 of the engine/content refactor. Classifies every api-surface type and cross-module concept as **ENGINE** (world-agnostic — a JJK/One Piece world wants it unchanged) or **CONTENT** (Naruto pack). Drafted 2026-07-02 on `refactor/engine-seam`; **RATIFIED by the maintainer at ⛔ Checkpoint 2 (2026-07-02)** together with the "rename LATER" recommendation in §6. This file is the reference for "where does new code go". Status addendum at the bottom tracks what has landed since.*

**The test (contract §4):** "would a JJK server want this unchanged?" Yes → ENGINE. Mentions chakra/jutsu/ninja → CONTENT. Shared but flavored → FEATURE module a world opts into.

---

## 1. The api surface (`com.reborn.shinobicore.api`)

| Type | Class | Notes |
|---|---|---|
| `CharacterService` (+ `ResolvedCharacter`) | **ENGINE** | character/account + roster is the platform's core noun |
| `ResourceService` / `ResourcePool` | **ENGINE** | named depletable resource + overdraw/exhaustion policy; Naruto instantiates id `"chakra"` |
| `KoService` | **ENGINE** | the collapse state; causes are content |
| `SkillService` | **ENGINE** | rolls/skills; the 7 skill names are world-neutral (Force, Agilité, …) |
| `HudService` | **ENGINE** | shared sidebar HUD |
| `ItemGiveService` | **ENGINE** | custom-item handout registry |
| `MobilityService` (grapple/zipline) | **FEATURE** | flavored-but-shared; stays behind api now, moves behind the `Module` lifecycle in Phase 5 |
| `TechniqueRegistry` (+ `Technique`) | **ENGINE** | data-driven catalog; Naruto's `abilities.yml` supplies jutsu (Phase 3 fills it) |
| `ProgressionLadder` (+ `Rung`) | **ENGINE** | rungs are world data; interim impl reads the `Rank` enum |
| `@Stable` / `@Internal` | **ENGINE** | contract vocabulary |

## 2. Events

| Event | Class | Treatment (done in Phase 2) |
|---|---|---|
| `api.event.ResourceDepletedEvent` | **ENGINE** | new generic; carries `resourceId` |
| `event.ChakraDepletedEvent` | **CONTENT alias** | `@Deprecated extends ResourceDepletedEvent("chakra")`; still the fired type; shares the parent handler list |
| `api.event.CharacterDamageEvent` | **ENGINE** | new generic |
| `event.ShinobiDamageEvent` | **CONTENT alias** | `@Deprecated extends CharacterDamageEvent`; still the fired type |
| `event.CharacterSwitchEvent` | **ENGINE** | name already neutral; relocation to `api.event` deferred (subscribed in 3 modules — pure move, no alias needed, do with Phase 4/5 churn) |
| `event.KoEnterEvent` | **ENGINE** | same treatment as CharacterSwitchEvent |
| `event.InjuryApplyEvent` | **ENGINE** | name neutral; payload (`Injury`) engine-shaped |

## 3. Models & enums crossing module boundaries

| Type | Class | Plan |
|---|---|---|
| `ShinobiCharacter` | **ENGINE (misnamed)** | THE character record. Rename to a neutral name is data-path/API-wide — deferred to the dedicated engine-rename migration. api returns it as-is meanwhile. |
| `PlayerChakra` / `ChakraPool` | **ENGINE (misnamed)** | already fronted by `ResourcePool`; concrete name stays until the rename migration |
| `Rank` enum | **CONTENT values, ENGINE concept** | fronted by `ProgressionLadder`; moving rung labels to world config is the follow-up (persisted names already match) |
| `KoState` (+ `.Cause`) | **ENGINE** | causes reference HP/CHAKRA — CHAKRA cause name is content leakage; tolerate until ladder/resource generalization |
| `Skill` enum | **ENGINE** | names world-neutral |
| `DamageOrigin` | **ENGINE type, CONTENT values** | KENJUTSU/KATON etc. should eventually come from the technique catalog (data), not an enum |
| `Injury` model (`BodyPart` × `Severity` × `InjuryType`) | **ENGINE** | universal RP-injury shape |
| `YamlCharacterDataStore` / `CharacterData` | **ENGINE** | per-character persistence base; becomes part of the `DataStore` seam (Phase 6) |

## 4. Static utils used cross-module

`Players`, `Tps`, `Texts`, `Effects` — **ENGINE** (now with api-typed overloads where they took the concrete plugin). `GuiIcons`/`GuiLayout`/`GuiSounds`/`GuiTitles` — **ENGINE** (the shared GUI visual language; physical home moves with Phase 4).

## 5. ShinobiCore subsystems (for Phase 5 decomposition)

**ENGINE (foundational, stays in the engine):** character/account + repository, resource/overdraw (`chakra/` mechanics under a content name), KO + injuries, skill/roll, data stores, GUI frameworks + visual language, HUD, item registry, event set, optimization/Tps.

**FEATURE (opt-in modules behind `Module` lifecycle, Phase 5):** medic, sit/postures, cinematic, backpack, lore calendar + tab list, vanish, dummy training NPCs, grapple/zipline mobility, meditation (regen policy is world-flavored), visibility/friendship/rencontrer (serious-RP identity suite — engine-adjacent; JJK-RP would likely want it, but it must be toggleable).

**CONTENT (Naruto pack):** chakra as the resource name + affinities (`ChakraAffinity`), `NinjaArt`, rank labels, everything in ShinobiAbilities (jutsu/mudra models, catalog data), ShinobiTail (bijū), ShinobiSense's dōjutsu/genjutsu vocabulary, ShinobiLearning's Academy curriculum.

## 6. The rename question (Checkpoint 2 decision)

`ShinobiCore` → `RebornCore`/kernel, `ShinobiCharacter` → neutral, plugin name in `getPlugin("ShinobiCore")`, `plugin.yml` depends, `characters/<uuid>.yml` data paths, `shinobicore:` PDC namespaces, permission nodes (`shinobicore.admin`…), `config.yml` keys.

**Recommendation: LATER.** Every one of those is a live data path or an operator-facing string; the api seam already gives dependents neutral names to compile against. Do the artifact rename as its own migration with a data/namespace compatibility plan. Until then: no NEW engine-level code assumes "Shinobi" (this survey + contract §4 enforce it).

---

*Ratification changes nothing retroactively — everything above is already additive-only. Post-ratification, this file is the reference for "where does new code go".*

---

## 7. Status addendum (2026-07-03)

Landed since ratification:
- **§1** `TechniqueRegistry`: Phase 3 done — `AbilityRegistry` + model types now live in the engine (`shinobicore.technique`), created empty at Core boot; ShinobiAbilities still ships and loads `abilities.yml` (data stays content-owned).
- **§2** `CharacterSwitchEvent`: relocated to `api.event` during the character refactor (Track A3, atomic-switch work) — the "deferred pure move" is done; `KoEnterEvent` relocation still pending.
- **§3** `CharacterData`: now an api interface implemented by `ShinobiCharacter` (dirty-tracked); the `DataStore` seam (Phase 6) landed with `YamlCharacterDataStore` (default) + `SqlCharacterDataStore` (embedded H2, per-store `storage.backend.*` switch).
- **§4** GUI visual language: Phase 4 done — the screen framework (`gui/framework`) + `GuiTheme`/`Themes` live in the engine behind `api.ScreenRouter`; all 15 Core screens migrated (`CoreGuiRouter`), `GuiListener` deleted.
- **§5** Phase 5 decomposition and **§6** the artifact rename remain deferred as decided.
