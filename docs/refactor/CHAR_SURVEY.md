# CHAR_SURVEY.md — character-refactor Phase 0 survey

*Generated 2026-07-02 from source (no decompilation needed — V1 source is authoritative) on branch `refactor/character`, baseline reactor build green. The two "verify" items are confirmed below; both change their phase's shape.*

---

## Verify item 1 — `clearNamed` (drives A2)

**Finding: the removal-failure fear is already fixed; the legacy *constructor* remains.**

`CharacterManager.clearNamed(AttributeInstance, String)` ([CharacterManager.java:515](../../V1/ShinobiCore/src/main/java/com/reborn/shinobicore/character/CharacterManager.java)) does **not** match by name only. It recomputes `UUID.nameUUIDFromBytes(name)` — the same UUID used at add time — and removes by **UUID match OR legacy-name match**, with a javadoc documenting the exact Paper 1.21 trap ("a name-only check silently fails… next addModifier throws 'Modifier is already applied'"). This is a paid-for invariant (contract §1.9): the UUID recompute + name fallback must survive A2 as the legacy-cleanup path.

What IS legacy: the **add side** uses the deprecated `AttributeModifier(UUID, String, double, Operation)` constructor (`:481-485`) instead of the `NamespacedKey` constructor. A2's real scope:

| Modifier | Applied how | A2 action |
|---|---|---|
| movement speed (`shinobicore:agility_speed`) | deprecated UUID+name ctor, MULTIPLY_SCALAR_1 (`:476-487`) | convert to `NamespacedKey` ctor; strip by key + legacy UUID/name fallback |
| scale (`shinobicore:character_scale`) | **base value** (`setBaseValue(c.size())`, `:469-473`); `clearNamed` there only cleans relics of an older modifier-based version | keep base-value approach; keep relic cleanup one more release |
| max HP | **base value** (`setBaseValue`, `:433-439`) | no modifier involved; out of A2 scope |

So A2 = modernization + guaranteed idempotence, not a leak fix. No evidence of current cross-character modifier leakage.

## Verify item 2 — the switch pipeline (drives A3)

**`setActive(Player, ShinobiCharacter)` (`:163-248`) already contains the whole sequence inline**, in this exact order:

1. Fire `CharacterSwitchEvent(player, previous, next)` **first** — deliberately BEFORE any capture, so Abilities' hotbar-hijacking picker restores the real hotbar in time (paid-for ordering; javadoc'd).
2. **Teardown previous** (only if online + genuinely different character): `setCurrentHp(getHealth())` → `setLastLocation` → `captureInventoryFrom` → `save(previous)`.
3. Publish: `active.put` + `lastSeenActive.put` (async-chat-race cache).
4. **Apply next** (if online): `applyStats` (HP base, health-scale, saturation, scale base, speed modifier, lockdown release) → inventory `applyInventoryTo` or first-time `captureInventoryFrom` seed → `teleportToLastPositionIfAny` → `CharacterDisplay.apply` **after** teleport (intra-world teleports don't fire ChangedWorld; apply-before leaks the Mojang name — paid-for) **+ 1-tick re-apply retry** (client tab-sync race — paid-for) → visibility refresh both directions → welcome (5-tick deferred) → `setLastLocation(current)` + `save(next)`.

**Callers:** `setActive` has exactly **one** caller: `GuiListener:547` (character-pick). `applyStats` has one extra caller: `GuiListener:1195` (admin edit applying stats to an online player). **`captureLastPosition` and `clearActive` have ZERO callers** — the quit path (`CharacterLifecycleListener.onQuit:64-79`) captures HP+location inline and calls `unload` (which saves the roster and drops all maps). A3 is therefore mostly *formalizing* what's already centralized: make the sub-steps private, fold the two dead publics away, keep the three paid-for ordering invariants (event-first, display-after-teleport, 1-tick retry).

**Gaps the A3/A4 test matrix must cover (pre-existing):**
- **Quit does not capture inventory** — only autosave (60 s) and switch do. A quit ≤ 60 s after an inventory change can lose it. (A3 teardown should add the capture on quit.)
- KO state is keyed by **player** UUID, not character — switching while KO keeps the new character KO'd. Verify intended (KoEnterEvent close-GUI listeners exist; nothing clears KO on switch).
- `CharacterSwitchEvent` fires with `previous == next` when re-picking the same character (teardown is skipped but the event still fires). Subscribers (JutsuListener, MobilityListener, ScreenManager, TriggerListener, CinematicListener) currently tolerate this.

## A1 — learned-state readers

`ShinobiCharacter` fields: `abilityMastery: Map<String,Integer>` (`:76`), `knownAbilities: LinkedHashSet<String>` (`:139`), plus `skills: Map<Skill,Integer>` + `skillPoints`.

**Persistence shape (the drift mechanism), `YamlCharacterRepository`:** reads `known-abilities` (string list → `learnAbility`) and `ability-mastery` (section → `setAbilityMastery`) **independently**; writes `known-abilities` from the Set and `ability-mastery` **only for entries > 0**. ⚠ Consequence for A1's migration: a known-but-mastery-0 ability exists **only** in the Set — folding must write mastery 0 entries (or a default floor) into the unified map or those abilities un-learn on migration.

**Cross-module readers (all ShinobiAbilities + one Learning writer):**
- `knowsAbility(id)`: TechniquesService:59, KnownAbilitiesGui:51, HubGui:55, JutsuExecutionManager:221, JutsuEditGui:98, CatalogueGui:173/184/228, AdminGui:92 — all already on the delegate ✓
- raw `knownAbilities().contains(...)`: **SealingLink:105** (the one raw-Set reader to migrate); size-only: Core CharacterEditGui:155
- `abilityMastery(id)`: JutsuExecutionManager:276/325
- mutators: `learnAbility` — SaCommand:180/202, CatalogueGui:232, AdminGui:232, TechniquesService:86, AcademyManager:62-64 (Learning); `forgetAbility` — SaCommand:181, CatalogueGui:229, AdminGui:275; `setAbilityMastery` — repository load only; `bumpAbilityMastery` — (check JutsuExecutionManager:276 region during A1)

## A4 — persistence reality

- `characters/<owner-uuid>.yml` holds the owner's **whole roster**; `repo.save(one character)` **loads the file from disk, rewrites one section, re-serializes the entire file** (`YamlCharacterRepository.save:243`), then writes **async** with per-file locks (`writeAsync:394` — paid-for, preserve it).
- `CharacterAutoSave` (60 s default, TPS-deferred ✓) snapshots HP/location/inventory and calls `save` for **every online player unconditionally** → full roster-file re-serialize per player per minute. Write amplification confirmed; no dirty flag anywhere on `ShinobiCharacter`.
- Quit → `unload` → `saveAll(owner)` (full roster, every character).

## B2 — GuiListener map

`GuiListener` = **1117 lines**, instanceof-routing **15 holders** *(correction 2026-07-02: the first survey pass missed the fully-qualified instanceof checks — the prompt's "~15 handlers" was right)*: CharacterListGui, CharacterEditGui, LeafTestGui, ClanPickerGui, RencontrerRootGui, GiveNameGui, GiveNickPickerGui, GiveTargetGui, NameRequestGui, plus KO (`KoActionGui`, `EtatGui`, `FouillerGui`) and medic (`SoignerGui`, `BodyPartInjuryListGui`, `TreatmentGui`). B2 migrates all fifteen, in four clusters (medic, KO, character, rencontrer). GUI open() call sites: CharacterCommand (139/173/190/256), RencontrerCommand:51, CharacterLifecycleListener:60, and 19 internal navigation sites inside GuiListener itself.

## B3 — confirmed

`ChatInputManager:54`: `"Type the value in chat, or 'cancel' to abort. (60s timeout)"` — English, player-facing. Also found: dead private method `CharacterLifecycleListener.suggestLeafTestIfNeeded:82-90` with another English string (`"You have no Chakra Affinity yet…"`) — dead code, delete during A3's listener touch.

## Cross-references resolved

- **B1 is already done** by the architecture refactor's Phase 4 (Screen framework + `ScreenRouter` live in the engine; tokens `GuiSounds/GuiTitles/GuiLayout/GuiIcons` are engine-side). B1's residue: the themeable-tokens decision and `GuiBuilder`'s fate — fold into Checkpoint B1.
- **`BOUNDARY.md` is ratified** (2026-07-02) — Phase D's gate is already clear when we get there.
- **`CharacterSwitchEvent` exists**, world-neutrally named, in `com.reborn.shinobicore.event` with 5 subscribers; A3.3 = relocate to `api.event` (BOUNDARY.md already planned this as a pure move) rather than create anew.
