# ShinobiCore — Skills & the Roll System

*Design doc v0.1 — Reborn. A skill-point + GM roll system for ShinobiCore that makes competence beat luck. Same pillars + command-light / responsive / cohesive rules.*

---

## 1. The problem & the goal

A flat d20 (or any wide die) is **swingy**: a level-17 Jōnin and a fresh Academy student both have a 5% chance to fumble kicking down a flimsy door. That "feels-bad" moment — an expert failing something trivial to bad luck — is exactly what kills immersion in roll-based RP.

**Goal:** *skill should beat luck for the trivial; luck should only decide the genuinely uncertain.* An advanced ninja simply **succeeds** at easy things. The dice come out only when the outcome is actually in doubt — and even then, a near-miss should be interesting, not flatly punishing.

Your instinct — earned points added to skills as a roll bonus — is the right core. Here's how to make it sing.

---

## 2. Core principle — the three bands

For any action the GM frames a **difficulty (DC)**. Compare it to the character's **skill rating (S)** *before* touching dice:

- **S ≥ DC → auto-success, no roll.** It's routine for you. (With a d20, if S ≥ DC even a die of 1 clears it, so rolling is pointless.) The expert kicks the door in. *This single rule fixes the feels-bad.*
- **DC > S + 20 → auto-fail (fail-forward).** Genuinely beyond you right now — no die can bridge it. Narrate a setback, not a humiliation; resources/help/teamwork can still open a path (§7).
- **S < DC ≤ S + 20 → you roll.** The *only* uncertain band. This is where dice belong, and where degrees of success make it fun.

So a roll happens **only when the task is meaningfully challenging for this specific character.** Trivial-for-you and impossible-for-you never waste a roll.

---

## 3. The roll math

In the uncertain band: **d20 + S + situational mods vs DC**, resolved in **degrees**:

| Result | Outcome |
|---|---|
| Total ≥ DC + 10, or natural 20 | **Critical success** — succeed with a bonus/flourish |
| DC ≤ Total < DC + 10 | **Success** |
| DC − 5 ≤ Total < DC | **Partial success** — "yes, but" (succeed at a cost / complication) |
| Total < DC − 5 | **Failure** — fail-forward (a new problem, not a dead end) |

**Anti-fumble guarantees** (the whole point):
- A natural 1 only ever drops you a degree (e.g., Success→Partial) — and **only inside the roll band**. On an auto-success task it does nothing, because you never rolled. Experts can't fumble the easy stuff, full stop.
- **Competence floor (optional):** if you're well-trained in a skill (S above a threshold), treat any die under 5 as a 5 — "reliable talent." Trained characters are *consistent*.

**Difficulty presets** (so GMs never memorize numbers — tab-completed):
Trivial 5 · Easy 10 · Moyen 15 · Difficile 20 · Très difficile 25 · Héroïque 30 · Légendaire 35.

**Swing tuning (optional):** swap the flat d20 for **2d10** (range 2–20, bell-curved, averages 11). Same scale, far fewer wild swings — results cluster near skill+average, so competence reads through even more. Recommend offering it as a config toggle.

> **Worked example (your door):** GM: `/sc roll Naruto force Difficile "enfonce la porte barricadée"`. Difficile = DC 20. Naruto's Force S = 14. 14 < 20 ≤ 34 → he rolls: d20(11) + 14 = 25 ≥ DC+? → **Critical success**, the door explodes off its hinges. Had it been a flimsy door (Easy 10), S 14 ≥ 10 → **auto-success, no roll** — he just walks through.

---

## 4. Skills — the axes

A tight, RP-relevant set (extensible in config). Each is a rating you raise with points:

- **Force** — break, lift, grapple, raw power.
- **Agilité** — acrobatics, balance, reflexes, traversal, non-combat dodging.
- **Endurance** — resist pain/poison/fatigue, hold on, physical resilience.
- **Intelligence** — tactics, analysis, recall, puzzles, reading a situation.
- **Perception** — notice, search, general awareness (chakra-*sensing* proper lives in ShinobiSense).
- **Contrôle** — chakra precision: delicate fūinjutsu, medical work, water-walking under stress.
- **Présence** — persuade, intimidate, deceive, inspire (the social spine of RP).
- *(+ Furtivité, Artisanat, etc. later — the registry is open.)*

**Relationship to the body Affinity (no conflict).** Affinity (Force/Intelligence/Agilité) stays what it is — a single archetype buffing HP/chakra/speed. It simply grants a **synergy bonus** to its matching skill (e.g., STRENGTH affinity → +3 Force). Two layers that reinforce: Affinity = your nature, Skills = your training.

---

## 5. Points — earning & spending

- **Earn skill points** from the blend you've used everywhere: **leveling** (e.g., +3/level), **mission success**, and **training**. (Training a skill at the relevant station/scene can grant its points directly — ties to ShinobiLearning.)
- **Spend** them to raise skill ratings (1 point = +1, with a soft cap).
- **Caps that keep stakes alive** — a per-skill cap that **scales with level/rank**, so a Genin can be *good* but not *legendary* at anything yet. This keeps high-DC tasks genuinely uncertain until a character has grown, and stops anyone min-maxing into "auto-succeed everything."
- **Respec** — limited / GM-assisted retraining (an RP arc), not free at-will.
- **Scope:** skills resolve **freeform GM actions** (break, sneak, persuade, climb). They're deliberately *separate* from jutsu execution (which the chakra economy governs) — two clean domains, with optional bridges later.

---

## 6. The GM roll flow

The improved version of your command:

```
/sc roll <personnage> <skill> [difficulté] <narration…>
```

- **Targets a character**, picks the **skill** whose bonus applies, an optional **difficulty** (named preset or number), and the **GM's narration**.
- The system resolves the three bands (§2) and posts a **styled result card** to the scene:
  - *Narration* (the GM's text), then the *mechanical line* — `Force 14 + d20(11) = 25 · DC 20 → Réussite éclatante` — and a sound cue per degree.
  - Auto-success shows **"Routine pour Naruto — réussite automatique,"** so investment visibly pays off in front of everyone.

**Modes & extensions:**
- **Open mode (no DC)** — honour your original flow: omit the difficulty and the card just shows `roll + bonus = total` for the GM to narrate by hand.
- **Contested** — `/sc roll <A> <skill> vs <B> <skill> <narration>` for stealth vs perception, arm-wrestling, a battle of wills (higher total wins; ties → partial).
- **Assisted / teamwork** — an ally lends a hand for advantage or a flat +bonus (rewards group play).
- **Secret rolls** — GM-only visibility, so a player doesn't know they missed a perception check (great for intrigue).
- **Player self-roll** — a light `/jet <skill>` for casual, low-stakes rolls; consequential rolls stay GM-initiated (keeps the narration and prevents spam).

---

## 7. Agency over luck (the fun injectors)

- **Partial success** turns near-misses into momentum — "you get through, but you're heard." Even failing forward keeps the scene moving.
- **Spend to push** — once per roll, a character may spend a resource (a **Focus/Volonté** point, or chakra) to **reroll or +bonus**. Luck stops being something that only happens *to* you.
- **Situational modifiers ground it in the sim** — injuries penalise the relevant skill (a broken arm hurts Force), chakra exhaustion/fatigue penalise everything, good preparation or the right tool grants a bonus. The roll reflects the fiction, and your other systems (injuries, exhaustion) gain weight.
- **Auto-fail is fail-forward** — "beyond you" opens a different door (find another way, get help, train and return), never a flat wall.

---

## 8. Interaction, responsiveness & cohesion

- **Command-light where it counts** — rolls are inherently a *GM tool*, so `/sc roll` is fine (staff). Players almost never type: consequential rolls are GM-driven, casual self-rolls are one short `/jet`. Skill-point allocation is a **GUI** (a character sheet screen), not a command.
- **Responsive** — instant resolution and a clean card; a per-degree sound; results broadcast to nearby players so the table shares the moment.
- **Cohesive** — skills + points live on the ShinobiCore character beside level/affinity; the roll service is a Core API other plugins can query (e.g., a Force check feeding a fūinjutsu ritual). Card styling matches the house format (French, the existing message language).

---

## 9. Architecture

- **ShinobiCore** owns it: `skills: Map<Skill,int>` + `skillPoints` on the character, the difficulty presets/config, and a **RollService** (`roll(character, skill, dc) → Result` + contested/assisted variants). Exposed as Core API so ShinobiLearning (training grants points), ShinobiAbilities/Sense (skill-influenced checks) and GM tools all use one resolver.
- **Character sheet GUI** for viewing/allocating skills (a new screen).
- The roll **command** is the GM/staff front-end over the service.

---

## 10. Build order

1. **Skills + points on the character** — the data, the per-skill cap, persistence; the character-sheet GUI to allocate.
2. **RollService + the three bands** — auto-success / roll / auto-fail, degrees of success, presets.
3. **`/sc roll` + the result card** — targeted, DC and open modes, styled output + sounds.
4. **Earning** — wire points to leveling / missions / training (ShinobiLearning hook).
5. **Depth** — contested, assisted, secret rolls; spend-to-reroll; situational modifiers (injuries/exhaustion).

**MVP that proves it:** skills on the sheet + `/sc roll` with auto-success and degrees. The first time a Jōnin *auto-succeeds* a door an Academy student has to sweat over, the design has done its job.

---

## 11. Open design questions

1. **Die choice** — flat d20 (simple, familiar) or 2d10 (curved, less swingy) as the default?
2. **Roll authority** — can players self-roll consequential checks, or are all meaningful rolls GM-initiated (anti-spam, keeps narration)?
3. **Spend-to-push resource** — a dedicated Focus/Volonté point (earned, scarce), or just chakra (ties to the economy)?
4. **Skill list** — is the §4 set right, and how granular (split Furtivité from Agilité, add Médecine/Artisanat)?
5. **Caps & respec** — exact per-skill cap curve by level/rank, and how forgiving retraining is.
6. **Skills ↔ jutsu** — keep fully separate, or let a skill subtly influence its matching art (e.g., Contrôle nudging chakra efficiency)?
