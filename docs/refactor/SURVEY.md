# SURVEY.md — Phase 0 code survey (engine/content refactor)

*Generated 2026-07-02 from the actual V1 code, on branch `refactor/engine-seam`. Baseline: full reactor build green (all 5 modules), V0 confirmed out of the active reactor (own pom, not in `V1/pom.xml` `<modules>`). Repo was not under git; initialized with a baseline commit before any change.*

---

## 0. Drift notes vs ARCHITECTURE.md (read first)

1. **Dependents do NOT call `ShinobiCore.get().x()` inline.** The real pattern: each dependent's `onEnable()` resolves `Bukkit.getPluginManager().getPlugin("ShinobiCore")`, `instanceof ShinobiCore sc` casts it, stores it in a `core` field, and everything downstream chains `plugin.core().accessor()`. Same coupling problem (concrete class + ~30 concrete-typed accessors), but the migration is per-module `core` field typing, not scattered `get()` calls. Resolution sites: `ShinobiAbilities.java:92`, `ShinobiTail.java:60`, `ShinobiSense.java:38`, `ShinobiLearning.java:42`.
2. **`AbilityRegistry` has ZERO cross-module readers today.** Learning, Sense and Tail never touch it or `abilities.yml` — all 14 reader classes are inside ShinobiAbilities. Phase 3's "readers in Learning/Sense" premise is future intent (enforced learning), not current reality. This *lowers* Phase 3 migration risk but means `TechniqueRegistry` in the api starts with one consumer.
3. **There are TWO GUI frameworks, not one.** Core: `GuiBuilder` (fluent) + `GuiListener` `instanceof` routing. Abilities: `Screen`/`View`/`Ui`/`ScreenManager` + `GuiRouter`. They share only the visual-language classes (`GuiIcons`, `GuiLayout`, `GuiSounds`, `GuiTitles`, all in Core). ShinobiTail's two GUIs (`AdminGui`, `ConfrontGui`) use neither — fully standalone listeners. Phase 4 scope should say *which* framework moves (the Abilities Screen framework) and acknowledge Core's GuiBuilder stays put for now.
4. **3 of the 5 custom events have no subscribers** (`ChakraDepletedEvent`, `ShinobiDamageEvent`, `InjuryApplyEvent`) — published but unconsumed. Cheap to rename/alias in Phase 2.

---

## 1. Cross-module call sites (the accessor surface)

### 1.1 Runtime resolution (all four dependents, identical shape)

```java
Plugin maybeCore = Bukkit.getPluginManager().getPlugin("ShinobiCore");
if (!(maybeCore instanceof ShinobiCore sc) || !maybeCore.isEnabled()) { /* disable self */ }
this.core = sc;   // concrete field; internal classes call plugin.core().x()
```

| Module | Site |
|---|---|
| ShinobiAbilities | `ShinobiAbilities.java:92–99` |
| ShinobiTail | `ShinobiTail.java:60–66` |
| ShinobiSense | `ShinobiSense.java:38–44` |
| ShinobiLearning | `ShinobiLearning.java:42–48` |

### 1.2 Core accessors actually consumed cross-module

`ShinobiCore` exposes ~30 accessors (`ShinobiCore.java:798–830`); only **7** are used outside Core:

| Accessor | Returns (concrete) | Abilities | Tail | Sense | Learning |
|---|---|:-:|:-:|:-:|:-:|
| `characters()` | `CharacterManager` | ✓ | ✓ | ✓ | ✓ |
| `characterRepository()` | `CharacterRepository` (already an interface) | ✓ | ✓ | — | — |
| `chakra()` | `ChakraManager` | ✓ | ✓ | — (via model) | — |
| `ko()` | `KoManager` | ✓ | ✓ | — | — |
| `mobility()` | `ShinobiMobilityModule` | ✓ | — | — | — |
| `cooldownHud()` | `CooldownHud` | ✓ | — | — | — |
| `itemGive()` | `ItemGiveRegistry` | ✓ | — | — | — |

The other ~23 accessors (sit, posture, meditation, backpacks, cinematics, vanish, medic, dummies, lore, tabList, friendships, visibility, rencontrer, exhaustion, porter, killRequests, injuryHealer, chakraDisplay, chatInputs, noCharacterLockdown…) are **Core-internal only** — they need `@Internal`, not interfaces.

### 1.3 Model types consumed cross-module

| Type | Kind | Used by |
|---|---|---|
| `ShinobiCharacter` | mutable class | all 4 dependents (pervasive) |
| `PlayerChakra` / `ChakraPool` | pool model (`consume/overdraw/current/max/inDeficit`) | Abilities, Tail, Sense |
| `Rank` (enum ACADEMY…KAGE) | enum | Learning (`AcademyManager.java:62` sets GENIN; `SquadCommand` reads CHUNIN) |
| `KoState` (+ `.Cause`) | enum | Abilities, Tail |

### 1.4 Static utilities consumed cross-module

| Util (in `com.reborn.shinobicore.util` unless noted) | Used by |
|---|---|
| `Players` (`Players.active(core, p)`) | Abilities (8+ files) |
| `Tps` (`shouldDefer()`) | Abilities (4 files), Sense (`DojutsuManager:143`) |
| `Texts` | Abilities (6+ files) |
| `Effects` | Abilities (2 files) |
| `skill.SkillCommands.effectiveSkill(...)` + `skill.Skill` enum | Sense (`SenseService:80`) |
| `character.gui.GuiIcons/GuiLayout/GuiSounds/GuiTitles` | Abilities (all GUIs + framework) |
| `data.YamlCharacterDataStore` (extended as base class) | Tail (`JinchurikiStore:23`), Learning (`AcademyStore:21`) |

### 1.5 Full import inventory

Complete per-file import lists captured in the survey run (39 importing files in Abilities, 6 in Tail, 5 in Sense, 5 in Learning). Key headline: **Sense and Learning are the lightest** (CharacterManager + models + 1–2 utils each) — either works as the Phase 1 pilot; Sense is recommended (touches skill/roll too, exercising more of the api).

---

## 2. Custom events — publishers & subscribers

All 5 events live in `ShinobiCore/src/main/java/com/reborn/shinobicore/event/`.

| Event | Cancellable | Payload | Published from | Subscribers |
|---|---|---|---|---|
| `CharacterSwitchEvent` | no | player, previous, next | `CharacterManager.java:169` | Abilities: `JutsuListener:268`, `MobilityListener:411`, `ScreenManager:133` · Core: `CinematicListener:246` · Tail: `TriggerListener:256` |
| `KoEnterEvent` | no | player, characterId, `KoState.Cause` | `KoManager.java:198` | Abilities: `JutsuListener:275`, `MobilityListener:425`, `ScreenManager:138` · Tail: `TriggerListener:199` |
| `ChakraDepletedEvent` | no | player, characterId, debt | `ExhaustionManager.java:100` | **none** |
| `ShinobiDamageEvent` | **yes** | victim, `DamageOrigin`, vanilla cause, amount, lethal | `KoListener.java:90` | **none** |
| `InjuryApplyEvent` | **yes** | player, `Injury` | `KoListener.java:115` | **none** |

No Rasengan fork API events are consumed by plugins (fork API used only via `setMovementChecksExempt`).

World-named events needing Phase 2 generic aliases: `ChakraDepletedEvent` → `ResourceDepletedEvent`; `ShinobiDamageEvent` → generic name TBD (e.g. `CharacterDamageEvent`). `KoEnterEvent`, `CharacterSwitchEvent`, `InjuryApplyEvent` are already world-neutral concepts (KO = unconscious state, not Naruto-specific).

---

## 3. World-specific vocabulary in public API names

### Cross-module exposed (the ones that matter for the api seam)

| Type | Module | Cross-module consumers | Phase 2 treatment |
|---|---|---|---|
| `ShinobiCore` (class + plugin name) | Core | all 4 (resolution + `core` field) | facade stays; api interfaces front it |
| `ShinobiCharacter` | Core | all 4 | api DTO/interface, generic name (e.g. `Character`/`CharacterView`) |
| `ChakraManager` / `PlayerChakra` / `ChakraPool` | Core | Abilities, Tail, Sense | `ResourceService` / resource-pool interface, `"chakra"` = resource id |
| `Rank` (ACADEMY…KAGE enum) | Core | Learning | progression-ladder rungs → data (Phase 2.3) |
| `ChakraDepletedEvent`, `ShinobiDamageEvent` | Core | (no subscribers) | generic event + deprecated alias |
| `ShinobiMobilityModule` | Core | Abilities | feature module; generic name later |

### Module-internal only (defer; content-pack vocabulary is fine where it lives)

- **Core:** `ChakraDisplay`, `ChakraAffinity`, `NinjaArt` (TAIJUTSU/KENJUTSU), `ExhaustionManager`
- **Abilities:** `Mudra`, `JutsuRank`, `JutsuMeta`, `JutsuItemType` (ROULEAU…POING), `Ability`, `ExecutionMethod/Type`, `Difficulty`, `MinigameType` — these become the *data-model* vocabulary `TechniqueRegistry` must generalize in Phase 3
- **Sense:** `DojutsuManager`, `GenjutsuManager`
- **Tail:** `JinchurikiData/Store`, `BeastDefinition`
- **Learning:** `AcademyManager/Store/Data`, `Lesson`

---

## 4. GUI framework coupling map

### Abilities Screen framework (`com.reborn.shinobiabilities.gui.framework`) — the Phase 4 candidate

| Class | Role | Couplings (confirmed) |
|---|---|---|
| `Screen` | abstract screen base | → `GuiRouter` (field; `onBack`/`refresh` at `Screen.java:60,75`) |
| `View` | one open instance + state bag | → implements `AbilitiesGuiHolder` (`View.java:16`) |
| `Ui` | button factory + PDC tags | → `util.Keys` (`Ui.java:54,61,65`); → Core `GuiIcons`/`GuiLayout` |
| `ScreenManager` | single listener, open/refresh/route | → Core `GuiLayout`, `GuiSounds`; subscribes `CharacterSwitchEvent:133`, `KoEnterEvent:138` |
| `GuiRouter` (in `..gui`, not framework) | nav hub, holds ScreenManager + screens | → `ShinobiCore`, `ShinobiCharacter`, `Players` |

`instanceof` sites to update in Phase 4 — all in `ScreenManager.java`: lines **61, 75, 119, 127** (`instanceof View`; `AbilitiesGuiHolder` itself is never instanceof-checked directly). Screens extending `Screen`: HubGui, CatalogueGui, AdminGui, ChannelPickerGui, CharacterPickerGui, KnownAbilitiesGui, StaffValidationGui, JutsuEditGui, LearningShelfManager$ShelfScreen.

### Core's own GUI (stays put in Phase 4)

`GuiBuilder` (fluent, `HolderInventoryBound` contract) + `GuiListener` instanceof routing; ~20 GUIs across character/ko/medic/backpack/cinematic/vanish. Shares only the visual-language classes with Abilities.

### PDC helpers (Phase 4 step 3 decision)

| Helper | Shape | Namespace | Users |
|---|---|---|---|
| Abilities `util.Keys` | static `init(Plugin)` once, cached `NamespacedKey`s | `shinobiabilities` | `Ui` + jutsu/mobility/techniques items |
| Core `util.PdcAccess` | plugin param per call, typed get/set (String/Int/Long/UUID, ItemMeta/ItemStack/Entity) | `shinobicore` | all Core custom items/entities |

⚠ Namespace matters: existing items in the wild carry `shinobiabilities:`-namespaced tags. Any unification must keep reading the old namespace or re-tag on read — flag for Phase 4.

ShinobiTail GUIs (`gui.AdminGui`, `inner.ConfrontGui`): standalone listeners, raw PDC, no framework — out of Phase 4 scope.

---

## 5. AbilityRegistry map

- **Owner:** ShinobiAbilities — `ability/AbilityRegistry.java:33`. Model types: `Ability`, `JutsuRank`, `Mudra`, `ExecutionMethod`, `ExecutionType`, `JutsuMeta`, `MinigameType`, `Difficulty` (all `ability/`), `JutsuItemType` (`jutsu/`).
- **Loader:** `abilities.yml` from the plugin data folder; loaded **step 1** of `ShinobiAbilities.onEnable()` (`ShinobiAbilities.java:103–107`), reloaded via `/sa reload` → `reloadAll()` (`:297–300`).
- **Public query API:** `byId(String)` `:245`, `all()` `:250`, `castableFor(JutsuItemType)` `:253`, `byCategoryPrefix(String)` `:262`.
- **Readers (14 classes, ALL inside ShinobiAbilities):** SaCommand, AdminGui, CatalogueGui, CharacterPickerGui, HubGui, KnownAbilitiesGui, JutsuHudSection, JutsuEditGui, JutsuExecutionManager, JutsuHotbarManager, EncyclopediaBook, LearningShelfManager, ParcheminItems, TechniquesService (full line lists in the survey run).
- **Cross-module:** none. Learning/Sense/Tail keep their own per-character progress stores and never parse ability definitions.

**Phase 3 implication:** relocating the registry breaks nothing outside Abilities; boot-order risk reduces to "engine loads `abilities.yml` before Abilities' step-2+ init reads it". The `castableFor(JutsuItemType)` query is the hardest to genericize (item-channel concept is Naruto-flavored).

---

## 6. Pilot recommendation (Checkpoint 0 input)

**ShinobiSense** — smallest surface (Core-only: `characters()`, `ShinobiCharacter`, `PlayerChakra` via model, `Skill`/`SkillCommands`, `Tps`), no GUI, no events subscribed, and it exercises the roll/skill service that Phase 1 must interface. ShinobiLearning is the runner-up (even smaller, but touches only `characters()` + `Rank` — too little to validate the seam).

Phase 1 interface set implied by this survey: `CharacterService`, `ResourceService`, `KoService`, `RollService`(+`SkillCommands` facade), `HudService` (CooldownHud sections), `ItemRegistryService` (ItemGiveRegistry), `MobilityService` (grapple/zipline handles) — plus `CharacterRepository` (already an interface, just re-home/annotate) and a decision on `ShinobiCharacter`/`PlayerChakra` (read-write model used pervasively; recommend exposing as-is behind api-typed returns first, genericizing the type name in Phase 2, not Phase 1).
