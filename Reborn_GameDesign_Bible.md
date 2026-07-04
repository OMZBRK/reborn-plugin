# Reborn — Game Design Bible

*Master overview of the Reborn server's game design. A serious, immersive Naruto roleplay experience on Paper 1.21.1 — plugin-based, client-side mod + custom launcher. This document is the map; each system has its own detailed design doc (see §9).*

---

## 1. Design pillars

Everything is built to serve four pillars, drawn from the existing systems and held consistent across every new one:

1. **The GM is the engine.** Systems are levers staff use to author scenes — not autopilot. (Seen in ShinobiTail's dials, `/tail speak`, the roll command, GM-gated learning.)
2. **Power is earned in fiction and persisted.** Mastery grows through play and survives logout; permadeath and the point-of-no-return give it weight.
3. **Lore-faithful mechanics.** Hand seals, chakra natures, bijū psychology, the Academy, sensor-nin, dōjutsu — the rules echo the source.
4. **Immersion over UI.** Information is *felt* — inner worlds, whispers, auras, sensing, fuzzy rolls — not dumped in menus.

### Cross-cutting rules (decided across our sessions)

- **Combat is real PvP** — jutsu cast via the mudra pipeline → MagicSpells payloads.
- **Power blends three sources** — GM milestones + training reps + live performance (missions/wins). This funds level, mastery, skills, and learning alike.
- **No hard gates.** A character may attempt almost anything; the **chakra economy** (overreach → exhaustion → KO) is the natural balancer, alongside *learning* (you must know it) and *GM-gating* (the strongest arts).
- **Command-light, responsive, cohesive.** Players act through items / keys / seals / melee / toggles — not commands. Feedback is instant (client-mod-rendered, TPS-aware). Everything reuses shared spines (the gate, CooldownHud, BossBar, the character record).

---

## 2. The plugin map

| Plugin | Role |
|---|---|
| **ShinobiCore** | Foundation & single source of truth: character record, chakra **+ the chakra economy / overdraw exhaustion**, KO/permadeath, training dummies, social (friends/contacts), the Rank ladder, **Skills & Rolls**, the **learned-state**, the **shared technique catalog**, CooldownHud (`HudSection` API), util/Effects, grapple/zipline. |
| **ShinobiAbilities** | Technique **execution** — Execution Profiles, the effect registry, the MagicSpells bridge, mobility, the Fūinjutsu sealing link. |
| **ShinobiLearning** | The **journey** — Academy, Sensei/squads, training & mastery, parchemins/scrolls, the Codex, exams, roles. |
| **ShinobiSense** | **Perception & information warfare** — sensing, chakra signatures, suppression/masking, Henge, genjutsu, Kai, dōjutsu. |
| **ShinobiTail** | The **Jinchūriki / Bijū** system — transformations, the relationship dials, Union mode, the inner world. *(Implemented; `/tail reset` shipped.)* |
| *Corbeau / Missive* | In-world async messenger (to design) — squad comms + class/village notices depend on it. |
| *Launcher* | Tickets, docs, rules, whitelist, the Codex, the Bingo Book, mission board — the out-of-game hub. |

---

## 3. Systems at a glance (decisions locked)

### ShinobiCore — Skills & Rolls *(→ ShinobiCore_Rolls_Skills_DESIGN.md)*
The fix for swingy dice: **skill beats luck for the trivial; luck only decides the uncertain.**
- **Three bands:** `S ≥ DC` → **auto-success, no roll**; `DC > S+20` → auto-fail-forward; the middle band rolls `d20 + S vs DC` with **degrees of success** (crit / success / partial "yes-but" / fail).
- **Anti-fumble:** a natural 1 only drops one degree, only in the roll band; optional competence floor. Experts never fumble the easy stuff.
- **Skills** (Force, Agilité, Endurance, Intelligence, Perception, Contrôle, Présence) raised with **points** from the blend, level-capped; the body **Affinity** grants a synergy bonus.
- **GM flow:** `/sc roll <perso> <skill> [difficulté] <narration>` → styled result card; open/DC/contested/assisted/secret modes; spend-to-push for agency.

### ShinobiAbilities — Execution, Progression & Learning rework *(→ ShinobiAbilities_Rework_DESIGN.md)*
- **Execution Profiles** replace the one-size pipeline: Ninjutsu/Genjutsu (mudra), **Taijutsu (stance + melee, no seals)**, Bukijutsu (weapon), Fūinjutsu (ritual), Kuchiyose (blood), Senjutsu/Dōjutsu (toggle), Sense (→ ShinobiSense), Passive. Mudras required only for seal-casters.
- **No rank gates → the chakra economy is the balancer.** Anyone may attempt an A-rank; if its cost exceeds your pool you **overdraw → debuff ladder → KO in ~10–20 s**.
- **Mastery does both:** 0–90% efficiency (cost/cooldown), **90%+ unlocks an enhanced version**.
- Physical arts **cost 0 chakra by default** (staff-tuned); **multiple natures** per character; **prune** the placeholder content.

### ShinobiLearning — Academy, Sensei & the path of growth *(→ ShinobiLearning_DESIGN.md)*
- The **Rank ladder** (ACADEMY → KAGE, already in Core) becomes the recognition spine — never a power gate.
- **Academy:** chakra-control ladder, the Academy Three, lesson stations, **player-run classes** (register attendees → XP, village notice), graduation → Genin + headband.
- **Sensei:** the ranking sensei **forms a squad** (sensei + 3, **no chat** — voice + Corbeau/Missive); demonstrate / guided session / spar; **students can surpass masters**; sensei-only arts; teaching prestige.
- **Parchemins are the key to learning** — a **three-layer gate**: *acquire* the scroll → *qualify & learn* (matching **nature** required, multi-attempt, failure keeps the scroll, only success consumes) → *use* (chakra economy). Tiers: **basic = infinite**, **rare = loot tables + GM placement**, **forbidden = gated/stolen**. **Stealing ≠ power.**

### ShinobiSense — Sensory & information warfare *(→ ShinobiSense_InfoWar_DESIGN.md)*
- The **Perception Web** — five abilities that counter each other: **Sensing ↔ Suppression/Masking ↔ Henge ↔ Genjutsu ↔ Kai.**
- Sensing is **a flashlight, not a satellite** — momentary, costly, fuzzy, counterable, and **you can be felt probing** (spying risks being caught).
- **Dōjutsu** are the kings of perception *in the open* — Byakugan (best seer), Sharingan (combat-read + genjutsu, Mangekyō degradation) — but **visible when active**, so the strongest sensors are the worst at covert spying.

### ShinobiTail — Jinchūriki / Bijū *(implemented)*
- 9-stage transformations, the five dials (confiance/colère/coopération/emprise/rage), per-stage stats, the inner-world confrontation, **Union mode** (seal broken in harmony), imposing auras, the **point-of-no-return** (final stage = death), and the Fūinjutsu seal.
- **`/tail reset`** (shipped): wipes a jinchūriki to a fresh start while keeping the beast sealed; GM-gated, click-to-confirm, non-lethal; revival stays a staff tool.

---

## 4. How the systems interlock

The point of the design: these aren't five silos — they reinforce each other.

- **The chakra economy is the universal balancer.** ShinobiAbilities spends it (overdraw → exhaustion); ShinobiSense lets you *read* an enemy "winding up something too big for them" and outlast their collapse; ShinobiCore's roll system applies exhaustion as a situational penalty. One mechanic, three payoffs.
- **Three gates to a jutsu, owned by three plugins.** **Acquire** the parchemin (Learning) → **learn** it: nature + template, multi-attempt (Learning) → **use** it: chakra economy (Abilities/Core). GM-gating sits on the strongest arts.
- **One mastery model everywhere.** ShinobiTail's stage mastery, Abilities' per-jutsu mastery (0–90 efficiency, 90%+ enhanced), Sense's sensing tiers, and Learning's comprehension→mastery are the same shape — learn → practice → master → surpass.
- **Sense ↔ Learning.** A **forbidden-scroll heist** uses ShinobiSense disguise/stealth to steal a kinjutsu scroll → flags you missing-nin (Bingo Book) → but stealing only clears acquisition; you still must learn and afford it.
- **Sense ↔ Tail.** Sensing is built on the `auraRange` hook ShinobiTail already exposes; sensors can feel a transformed jinchūriki.
- **The blend feeds everything.** GM + training + performance fund level (→ chakra pool), per-jutsu mastery, skill points, and learning progress — so every kind of play grows the character.
- **The Rank ladder is shared recognition, not power.** Learning milestones (graduation, Chūnin Exams) drive rank; rank signals trust, teaching rights, and access to GM-gated learning — never raw damage.
- **Skills ↔ the sim.** Injuries and chakra exhaustion penalise the relevant rolls, so the medical/KO systems gain weight and rolls reflect the fiction.

---

## 5. The balance philosophy

Reborn deliberately avoids hard permission walls. Instead, **layered organic limiters** keep power earned and fights fair:

- **To wield a technique you must:** own/learn it (and have the nature), then *afford* it (chakra economy). The strongest arts add GM-gating.
- **Mastery eases the economy** — grinding a jutsu's mastery lowers its cost, the legitimate path to wielding big techniques safely.
- **Feels-good guarantees:** experts auto-succeed trivial rolls; near-misses are partial successes; students can surpass masters; overreach is dramatic (collapse), not a flat "denied."

---

## 6. Architecture & boundaries

- **ShinobiCore** is the single source of truth: the character (level/XP, Affinity, natures, Rank, `learned: Map<id,mastery>`, `skills`/points), the chakra economy + overdraw, KO, dummies, social, the **shared technique catalog**, and the **RollService**. Exposed as API to all.
- **ShinobiAbilities** owns *execution* (profiles, effects, MagicSpells), reads the catalog, spends chakra.
- **ShinobiLearning** owns *acquisition & growth* (academy, sensei, scrolls, codex, exams), writes learned-state, grants points.
- **ShinobiSense** owns *perception* (sensing/signatures/suppression/dōjutsu); Henge & genjutsu live in Abilities as jutsu that call into it.
- **ShinobiTail** owns the *jinchūriki* layer; exposes `auraRange` for Sense.
- Dependencies point **into Core** — no awkward peer coupling (the reason the catalog moved to Core).

---

## 7. Consolidated roadmap

A suggested cross-plugin sequence, each step playable:

1. **Core foundations** — ✅ DONE (2026-07-03): the chakra economy + overdraw exhaustion; Skills & the RollService + `/sc roll`; catalog promoted into Core (engine `TechniqueRegistry`); `knownAbilities → LearnedState` (`learned:` map).
2. **Execution Profiles** — branch the pipeline; ship the **Taijutsu** profile (the biggest PvP win); enforce learned-to-cast.
3. **ShinobiLearning MVP** — the Academy arc end-to-end (enroll → control ladder → Academy Three → graduation → Genin + squad), on the migrated scroll mechanics.
4. **ShinobiSense MVP** — chakra signatures + sensing (with detection + suppression so it's never abusable) + a basic Henge.
5. **Depth passes** — sensei/squads, parchemin loot tables, genjutsu + the full perception web, the remaining execution profiles, mastery's enhanced-versions.
6. **Meta** — Chūnin Exams, Bingo Book, the Corbeau/Missive messenger, the launcher Codex.

**The single best vertical slice to prove the vision:** a Taijutsu punch that feels like a punch, an unlearned jutsu that won't fire, an A-rank that drops an under-levelled caster from exhaustion, and a Jōnin who *auto-succeeds* a roll a Genin sweats over — all in one scene.

---

## 8. Open threads (not yet decided)

- **Skills & Rolls:** d20 vs 2d10 default; the spend-to-push resource (Focus point vs chakra); final skill list & cap curve.
- **Learning:** do classes also pay money; do the dead **drop scrolls** (permadeath looting).
- **Chakra economy:** the exact exhaustion ladder (debuff thresholds, KO timing); whether overdraw is always allowed.
- **ShinobiSense:** sensing clarity ceiling; genjutsu lethality; client-mod reliance.
- **New systems to design:** **Corbeau/Missive** messenger (now load-bearing), and the broader **missions / economy / Bingo Book** loop that several systems lean on.

---

## 9. Document index

- `ShinobiCore_Rolls_Skills_DESIGN.md` — Skills & the roll system.
- `ShinobiAbilities_Rework_DESIGN.md` — Execution Profiles, chakra economy, progression, learning hooks.
- `ShinobiLearning_DESIGN.md` — Academy, Sensei, parchemins, exams.
- `ShinobiSense_InfoWar_DESIGN.md` — sensing, disguise, genjutsu, dōjutsu.
- `ShinobiAbilities_RECREATION_PROMPT.md` — the technical recreation reference for the abilities/mobility/techniques code.
- `Trail_System_PROMPT.md` — the movement-trail subsystem spec.
- *(ShinobiTail is implemented in-code; `/tail reset` shipped this session.)*
