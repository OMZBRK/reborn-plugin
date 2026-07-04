# Scroll-based learning · Catalogue · Encyclopédie — spec

*Locks the philosophy you described and specs the remaining GUI work. The deeper items are intricate surgery on the custom GUI framework (`gui/framework/Screen·View·ScreenManager·Ui`) and should be done **with a compiler** — they're flagged "needs build."*

---

## 1. Decisions (locked)

- **Teaching is scroll-based, not mastery transmission.** A sensei passes a jutsu to an apprentice only by giving the **parchemin** (scroll) for it. Mastering a jutsu does **not** grant you a scroll for it — scrolls are **consumed on a successful learn**.
- **The Catalogue is a staff tool**, not a player encyclopedia. Players must not be able to browse every jutsu.
- **The Encyclopédie is an item**, not a menu entry, and shows only **basic, academy-level** info.
- **Techniques are organised to the leaf**: category → subcategory → **subsubcategory** → jutsu (e.g. `kekkei/dojutsu/{byakugan,sharingan,rinnegan}` → the jutsu of each eye).

## 2. Done already (safe slices shipped this session)

- `/squad teach` (mastery transmission) **removed** — teaching is scrolls now.
- **Catalogue gated to `shinobiabilities.staff`** in `HubGui` (menu entry + the `catalogue` action). Players no longer see or open it.
- **Encyclopédie removed** from the `/menu` (`HubGui` entry + `encyclopedia` action + import).
- ✅ **Catalogue is now a staff scroll dispenser** (§3.1): left-click a jutsu → its parchemin to the staff member; shift-click → the character picker.
- ✅ **Character picker shipped** (§3.3): `CharacterPickerGui` — paginated, alphabetical grid of connected characters; wired through `GuiRouter` + the main class (`bind(...)`).
- ✅ **Encyclopédie is a giveable, academy-level item** (§3.4): `/sc itemgive Book_RecueilTechniques`; content trimmed to rank + name + a one-line gist (no chakra cost, cooldown, effects or mudra).

## 3. Remaining work (needs build)

### 3.1 Catalogue → staff scroll distribution  *(`gui/CatalogueGui.java`)* — ✅ DONE
The catalogue already lists jutsu by category. Change the **leaf click handlers**:
- **Left-click a jutsu** → give the *staff member* that jutsu's **parchemin** (use `techniques/ParcheminItems` to mint the scroll for the ability id; add to inventory, drop overflow).
- **Shift-left-click a jutsu** → open a **character picker** (new screen, §3.3) to hand the scroll to a connected character.
- Keep the existing `ADMIN_MANAGE` mode (grant/revoke directly) as-is for admins.
- Implementation: in `CatalogueGui.onAction`, read `event.isShiftClick()`; route to `giveScrollSelf` vs `openCharacterPicker(abilityId)`.

### 3.2 Sub-sub-category nesting  *(`gui/CatalogueGui.java` + `gui/KnownAbilitiesGui.java`)* — ⚠ BLOCKED ON DATA
**Finding:** `abilities.yml` categories are all **two-level** today (`ninjutsu/katon`, `taijutsu/goken`, `bukijutsu/kenjutsu`, `autres/genjutsu`, `ninjutsu/iryo`, …). There are **no `kekkei/dojutsu/*` (or any third-level) entries at all** — the `DOJUTSU` branch in `CatalogueGui` currently matches nothing. A three-level nav would render empty Byakugan/Sharingan/Rinnegan branches. So this is **scaffolding that needs the dōjutsu content first** (or build the nav + add the jutsu together, with a compiler). Recommended path when ready: in `CatalogueGui`, give `DOJUTSU` a sub-branch picker (3 eyes, prefixes `kekkei/dojutsu/{byakugan,sharingan,rinnegan}`) carried in `View` state; `KnownAbilitiesGui` reuses it and prunes empty branches.
Both currently group by one category level. Make navigation walk the **full path**:
- Parse each ability's `category` (`a.category()`) by `/` into segments. Build a tree from `AbilityRegistry.all()`.
- Screen flow: **roots** (ninjutsu, taijutsu, bukijutsu, senjutsu, kekkei, autres) → **subcategories** → **subsubcategories** (only where they exist, e.g. dōjutsu) → **leaf list of jutsu**. Where a branch has no third level, skip straight to the leaf list.
- Pass the current path in the `View` state (the framework already carries a `Map` of view state); a "Retour" item pops one path segment.
- `KnownAbilitiesGui` uses the same nav but lists only `c.knowsAbility(id)` jutsu, and prunes empty branches.

### 3.3 Character picker  *(new `gui/CharacterPickerGui.java`)* — ✅ DONE
- Paginated grid of **connected** characters (online players' active characters), **alphabetical**.
- Source: `core.characters()` over `Bukkit.getOnlinePlayers()` → each player's active character; sort by `name()`.
- Click → deliver the pending scroll (passed in via view state: the ability id) to that character's owner (give the parchemin item, or store if you prefer mailbox delivery). Confirmation message to staff.
- Register it in `GuiRouter.bind(...)` like the other screens.

### 3.4 Encyclopédie as a trimmed item  *(`techniques/EncyclopediaBook.java` + Core `ItemGiveRegistry`)* — ✅ DONE
- `EncyclopediaBook.build(registry)` already returns a WRITTEN_BOOK `ItemStack`. **Give it as a physical item** instead of opening it virtually: add an `ItemGiveRegistry` token (Core) — e.g. `Book_encyclopedie` → `EncyclopediaBook.build(...)` — so `/sc itemgive Book_encyclopedie` hands it over (and an Academy reward / shop can too).
- **Trim the content** to academy level: names + one-line description + rank only. Remove chakra cost, cooldown, exact effects, mudra lists — a student shouldn't read the whole jutsu sheet. Keep it to "what exists and roughly what it is."

## 4. Notes
- Learning enforcement (`require-learned`) + nature-gating + scroll-consumed-on-success belong with this work (a scroll is the *acquire* gate; learning consumes it). They depend on per-jutsu `requires` metadata in the catalog — see `ShinobiLearning_DESIGN.md` §6 and the catalog→Core item in `REBORN_BUILD_STATUS.md`.
- The migrated learning mechanics (Parchemin, LearningShelf, minigames) currently live in `ShinobiAbilities/techniques` — the Bible wants them in ShinobiLearning eventually; not required for the above to work.
