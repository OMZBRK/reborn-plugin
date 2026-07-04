# ShinobiLearning — Academy, Sensei & the Path of Growth

*Design doc v0.3 — Reborn. The plugin that owns everything about *becoming* and *growing* as a shinobi. Companion to ShinobiAbilities_Rework & ShinobiSense_InfoWar. Same pillars + command-light / responsive / cohesive rules. v0.3 resolves the open questions (see §12).*

---

## 1. Why a dedicated plugin

Learning is currently split — the *state* (`knownAbilities`) lives on the ShinobiCore character, the *mechanics* (scrolls, shelf, minigames, encyclopedia) live inside ShinobiAbilities. As learning becomes the heart of the RP loop (Academy, sensei, exams, mastery), it earns its own home.

**ShinobiLearning owns the journey. ShinobiCore owns the record + the shared catalog. ShinobiAbilities / ShinobiSense own the techniques being learned.**

- **Moves into ShinobiLearning:** the techniques package from ShinobiAbilities — Learning Shelf, Parchemin, LearningMinigame, TechniquesService, Encyclopedia, the Known-Abilities & Staff-Validation GUIs.
- **Stays in / moves to Core:** the learned-state on the character (so the cast gate, sensing tiers, everything reads *one* truth); the primitives Learning leans on — `Rank` (already ACADEMY → KAGE), the training **dummies**, chakra, friends/contacts, age, clan; **and the shared technique catalog** (§10, decision §12.1).
- **Reads the shared catalog:** each jutsu's `requires`, `learn-template`, `learn-gate`.

---

## 2. The path of growth — the arc that frames everything

The Rank ladder already in Core *is* the spine: **ACADEMY → GENIN → CHŪNIN → SPECIAL JŌNIN → JŌNIN → ANBU → SANNIN → KAGE.** Today it's cosmetic; ShinobiLearning gives it **meaning as recognition milestones** — not power gates (power stays balanced by the chakra economy):

- **Academy Student** — foundations, the Academy Three, the graduation exam.
- **Genin** — placed in a squad under a Jōnin-sensei; grows through missions + mentorship.
- **Chūnin / Special Jōnin** — earned at the Chūnin Exams; may begin teaching.
- **Jōnin** — may form a Genin squad; a full sensei.
- **Beyond** — clan masters, sages, legendary mentors; the forbidden and the hidden.

Every step is a *learning* milestone validated by exam or GM — so progression and learning become the same system.

---

## 3. The Academy

The entry experience — turning a civilian into a Genin.

- **Enrollment.** A new character joins the Academy (rank ACADEMY) and receives a transcript + curriculum. Basic parchemins are dispensed **freely and infinitely** here (§6) — a student is never stuck for something to learn.
- **The curriculum** — ordered foundational lessons, each a reusable learning template:
  - *Chakra-control ladder* — tree-climbing (walk up a wall hands-free) → water-walking → leaf-balancing. Skill-expressive lessons that **teach these as real techniques** and grant XP — there is **no separate "control stat"** (efficiency comes only from per-jutsu mastery + your chakra pool).
  - *The Academy Three* — Henge (→ ShinobiSense), Kawarimi (substitution), Bunshin (clone). The iconic basics.
  - *Weapon basics* — kunai/shuriken accuracy at a target range.
  - *Taijutsu basics* — sparring posts / dummies.
- **Lesson stations** — physical interactables in the Academy: a classroom lectern (theory), the target range (dummies), sparring posts, the climbing wall, the water pool. **Self-paced** for solo practice between classes.
- **Classes (player-run framework)** — a higher-rank character (instructor / Chūnin+) starts a class; the framework **registers the attending characters** (who then earn **XP** — and possibly money, see §12), lets the host demonstrate and validate lessons, and **posts a course notice in the village** (village board / Corbeau-Missive) to announce it. This is the social, scheduled face of the Academy; stations cover the rest.
- **Graduation exam** — demonstrate the Academy Three + a control check. Pass → **headband** (village colour from the creator), rank ACADEMY→GENIN, a broadcast, and squad placement. A genuine rite of passage.
- **Transcript** — lessons done + grades, in the launcher.

---

## 4. Sensei / Master

The relationship that makes learning social — the Team 7 fantasy.

- **Becoming a sensei** — Jōnin+ (or by mastery/role) register as a master and may take students.
- **The squad** — a **ranking ninja (the assigned Jōnin-sensei) forms** a named squad of up to 3 Genin: a teaching-bonus aura, a shared roster, and team missions. **No squad text-chat** — in-world communication is by **voice (proximity)** and the **Corbeau / Missive** messenger. A light, dedicated squad entity, not a chat channel.
- **Teaching mechanics (command-light, in-world):**
  - *Demonstration* — the sensei performs a technique near a student → the student gains **comprehension** toward it (unlocking the right to train it). Learning by watching.
  - *Guided session* — the sensei starts a session; the student's mastery gain is multiplied while the sensei is present and participating. Training together beats grinding alone.
  - *Spar* — sensei vs. student melee reps for taijutsu / bukijutsu mastery.
- **Transmission, not cloning** — a taught technique starts at a mastery **below the teacher's**; the student must train it up. But only the *starting point* is capped — **a student can ultimately surpass their master** (the core Naruto arc). Mentorship is a head start, never a ceiling.
- **Sensei-only arts** — some techniques exist on **no scroll**; the only way to learn them is from a living master who knows them. Knowledge becomes social and political — the last holder of a technique matters (ties to the Bingo Book / intrigue).
- **Teaching prestige** — senseis earn renown when their students graduate or pass exams; a "Legendary Sensei" title track. A deliberate **retention loop**: veterans are rewarded for investing in newcomers.
- **Apprenticeship** — a master↔apprentice bond outside the squad system (Jiraiya↔Naruto), for advanced / sage arts.

---

## 5. Training & mastery loop

The repeatable core that turns *learned* into *mastered* (and feeds the mastery model from the Abilities doc).

- **Comprehension → Mastery (two stages).** The Academy / a sensei / a scroll gets you to **comprehension** (you can now perform it, at low mastery). **Training** raises mastery: 0→90% efficiency (cost / cooldown), 90%+ unlocks the enhanced version.
- **Training grounds & apparatus** — the dummies (already in Core) for jutsu practice; sparring posts for physical arts; the chakra-control challenges. Repeatable, responsive — the "training reps" XP source from the blend.
- **Failure gives partial progress** — a flubbed attempt banks some progress instead of resetting. Less frustration, rewards persistence.
- **Soft session limits** — diminishing returns per session (no no-lifing mastery in an afternoon), which pairs with the sensei-presence bonus to nudge social training.

---

## 6. Parchemins — scrolls are the key to learning

**The rule: to *begin* learning a jutsu you must hold its parchemin** (the scroll linked to that technique). The scroll is the acquisition key. (Sensei-only arts are the exception: a living master substitutes for the scroll — see §4.)

This gives a clean **three-layer gate**, each one organic:

1. **Acquire** — own the parchemin (or find a sensei who knows it).
2. **Qualify & learn** — you **must have the matching nature** (no nature, no learn). Learning is **not instant**: the template gives you several attempts, and **a failed attempt does *not* consume the scroll** (you keep trying — hope). Stronger command of the nature improves your odds — a player who has truly mastered a nature can succeed at a technique of it they didn't formally know. **Only success consumes** the scroll and grants comprehension (low mastery).
3. **Use** — the chakra economy (cost vs. your pool) decides whether you can wield it without collapsing.

**Scroll tiers (the scarcity model):**
- **Basic — infinite.** The Academy / village Library dispenses basic parchemins freely (the Academy Three, common E/D techniques, foundational taijutsu). New players always have a path forward.
- **Rare — found by playing the world.** Finite scrolls earned through **exploration** (hidden caches, ruins, sealed libraries, locked chests), **missions** (rank rewards), and **activities / events** (tournaments, festivals, gathering). Distribution is driven by **loot tables** plus **manual GM/staff placement** in specific world locations (seeded caches, event sites). These are the *treasure* of the world — the reason PvE and exploration feed the learning loop.
- **Forbidden / secret — gated.** Kinjutsu and the like: GM-distributed only, or **stolen** (a guarded Forbidden-Scroll object; a heist via ShinobiSense disguise/stealth lets you take one — and flags you missing-nin). Plus the **sensei-only** arts that have no scroll at all.

> **Stealing ≠ power.** Taking a scroll only clears **step 1**. You still face a hard, multi-attempt learn (and may simply lack the nature), and the chakra economy still governs whether you can wield it. A thief holding a forbidden scroll is *not* instantly a master.

**Scrolls as economy & intrigue.** Because a parchemin is a tradeable item consumed on a successful learn, rare ones become real wealth — bought, gifted, looted from the fallen, hoarded by clans, stolen. A scroll you find but can't use (wrong nature, too dangerous) is still worth trading. This wires learning into the economy, the Bingo Book, and the spy game. *(Scroll **copying** exists but is **rare and staff-managed** — a controlled way for a clan to propagate a technique, not a routine player action.)*

**The Library** — the village building that holds the basic dispensers + a curated shelf; the home of self-study.

**The Codex** (upgrade the Encyclopedia) — browse every technique: known vs. locked, **whether you hold its scroll**, requirements, where/how to find it, your mastery, your sensei's assigned path. In the launcher, with an in-game book fallback.

---

## 7. Exams & promotion

- **Academy graduation** → Genin (§3).
- **Chūnin Exams** — the staff-run set-piece (written test, survival, tournament). Passing promotes Genin→Chūnin and unlocks teaching.
- **Higher promotions** — Jōnin / ANBU / etc. via GM recognition tied to deeds + mastery.
- Rank stays **recognition, not a power gate** — consistent with the no-gates rule. It signals trust, teaching rights, and access to GM-gated learning — not raw damage.

---

## 8. Roles & social structure

- **Roles** — Student, Genin, Sensei / Jōnin-sensei, Academy Instructor, Clan Elder (teaches kekkei genkai), Sage Master (NPC / legendary). Each grants teaching / learning permissions.
- **Squads** — first-class groups (a ranking sensei + up to 3), formed by the sensei: training bonus + team missions. **No squad chat** — comms via voice + Corbeau/Missive.
- **Clan schools** — clan-gated learning for kekkei genkai / dōjutsu: only a clan elder (or staff) can teach them (ties to GM-gating + the `clan` field on the character).

---

## 9. Interaction, responsiveness & cohesion

- **Command-light** — you learn by *doing*: visit a station, watch a sensei, complete a template, read a scroll. GUIs + launcher for browsing; staff/admin commands only (run a class, validate, grant). No `/learn` spam for players.
- **Responsive** — instant feedback per rep (sound / action-bar / BossBar), stations and dummies react immediately, TPS-aware loops; comprehension and mastery tick visibly.
- **Cohesive** — writes the one learned-state on the Core character; reuses the CooldownHud `HudSection` for a "training" row; reuses the BossBar incantation for lesson cadence; the same template set as the Abilities doc (MUDRA / SPAR / forms / calligraphy / meditation).

---

## 10. Architecture & boundary

- **ShinobiCore** — the record **+ the shared catalog**: `learned: Map<id, mastery>` + comprehension flags on the character; Rank; dummies; chakra; social primitives; **and the technique catalog/registry** loaded from `abilities.yml`, so every plugin reads one source of truth. (No separate chakra-control stat — efficiency = mastery + chakra pool.)
- **ShinobiLearning** — the journey: Academy, curriculum, classes, sensei/squads, training loop, library/scrolls/loot, codex, exams, roles. Owns the migrated learning mechanics.
- **ShinobiAbilities** — the **effect implementations** (execution profiles, MagicSpells bridge, effect registry) keyed to the shared catalog. Reads the catalog; doesn't own it.
- **ShinobiSense** — Henge / sensing are techniques learned through this same pipeline.
- **Corbeau / Missive** — the in-world messenger (its own feature) that squad comms and class notices rely on.

---

## 11. Build order

1. **Migrate & centralise** — move the learning code out of ShinobiAbilities into ShinobiLearning; promote the technique catalog/registry to Core; switch learned-state to `learned: Map` on Core; flip `require-learned` on.
2. **Academy MVP** — enrollment, the chakra-control ladder + Academy Three at stations, graduation exam → Genin + headband.
3. **Training & mastery loop** — dummies / sparring / control practice feeding comprehension → mastery → enhanced; multi-attempt learning (failure keeps the scroll).
4. **Sensei & squads** — register sensei, sensei-formed squads, demonstration + guided-session bonuses, transmission (start-cap only, surpass allowed).
5. **Parchemins, Library & Codex** — migrate scroll/shelf; infinite basic dispensers; rare-scroll **loot tables + GM placement**; the launcher codex.
6. **Classes, exams & prestige** — the class framework (register → XP, village notice), Chūnin Exam framework, teaching-prestige track, clan schools.

**MVP that proves it:** the Academy arc end-to-end — enroll, climb the wall, learn the Three (a few attempts, no nature wall on basics), pass the exam, receive your headband and squad. The first graduation ceremony sells the whole plugin.

---

## 12. Decisions (resolved)

1. **Shared catalog** — promote the technique catalog/registry to ShinobiCore; all plugins read one source of truth. Abilities keeps only the effect implementations.
2. **Squads** — formed by the ranking ninja (the assigned Jōnin-sensei), sensei + up to 3. **No squad chat**; comms are voice (proximity) + the Corbeau/Missive messenger. A light squad entity, not a channel.
3. **No chakra-control stat** — the control lessons teach real techniques + grant XP; efficiency comes only from per-jutsu mastery + chakra pool.
4. **Students can surpass masters** — transmission caps only the *starting* mastery; the ceiling is open.
5. **Stealing ≠ power** — you can steal a scroll, but learning it is still hard (nature + multi-attempt) and the chakra economy still governs use. Acquisition only.
6. **Classes** — run by higher-rank characters via a framework: register attendees → XP (money TBD), host demonstrates/validates, course notice posted in the village (board / Corbeau-Missive). Self-paced stations remain for solo practice.
7. **Learning a scroll** — requires the matching nature; not instant (several attempts; failure keeps the scroll — hope); nature mastery improves odds; **only success consumes** the scroll.
8. **Rare-scroll distribution** — loot tables + manual GM/staff placement at specific world locations.
9. **Scroll copying** — exists but rare and staff-managed.

### Still to pin down
- Whether classes also award **money**, not just XP.
- Whether defeated/dead characters **drop** their scrolls (permadeath looting) as a loot-table source.
- The **Corbeau / Missive** messenger spec (its own feature) that squads and class notices depend on.
