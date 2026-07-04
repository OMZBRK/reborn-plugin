# ShinobiAbilities — Execution, Progression & Learning Rework

*Design doc v0.3 — companion to ShinobiSense_InfoWar_DESIGN.md. Same pillars, same command-light / responsive / cohesive rules. v0.2 locked the six core decisions; v0.3 adds GM-gated learning for the strongest arts (see §6, §10).*

---

## 1. Snapshot — what ShinobiAbilities is today

A strong foundation already exists (~9,100 lines of Java, MagicSpells-bridged, hot-reloadable).

**Disciplines — 34 leaf categories, 215 jutsu entries, ranks E → HIDEN:**
- **Ninjutsu** — katon, suiton, raiton, fūton, doton (5 natures) + iryō (medical), kuchiyose (summoning), fūinjutsu (sealing)
- **Taijutsu** — gōken (hard fist), jūken (gentle fist)
- **Bukijutsu** — kenjutsu, kunaijutsu, shurikenjutsu, tessenjutsu, fūma, bōjutsu
- **Senjutsu** — serpent, crapaud (sage)
- **Kekkei genkai** — yōton, shōton, shakuton, ranton, mokuton, jiton, hyōton, futton, bakuton + **dōjutsu** (sharingan, byakugan, rinnegan)
- **Autres** — genjutsu, kugutsu (puppets), kinjutsu, juinjutsu (curse seals), divers

*Note:* most of the 215 are placeholder "dummy" entries; ~11 are hand-crafted. **The taxonomy is the asset; the content gets pruned to a curated core and authored deliberately (decision §10.6).**

**Execution.** A *JutsuItem picker* per item-type (Rouleau / Pupilles / Katana / Kunai / Shuriken / Fūma / Poing) → **F-key** opens it → pick a slot → trigger (left/right-click, hold-sneak, click-sequence) → **incantation** phase (mudra/step BossBar) → effect. Effects resolve three ways: an internal Java registry, the **MagicSpells** bridge, or raw commands. A **quick-cast** fires slot 1 instantly. A clean pre-cast **gate** checks character → KO → learned → cooldown → chakra.

**Progression** (on the ShinobiCore character): **level + experience** (HP/chakra scale via a level table), a build **Affinity** (Force / Intelligence / Agilité), up to **3 elemental natures**, a village **Rank**, a primary **NinjaArt**, and a `leafTestRollsUsed` counter.

**Learning.** Parchemin (scroll) → **Learning Shelf** → minigame (MUDRA / PUSHUP / SUIVI / NONE) → adds the id to the character's `knownAbilities`. Plus an Encyclopedia book and a Known-Abilities GUI.

**The key finding.** The pipeline keys off the **click method, not the discipline.** `execution:` and `category:` are *declarative* — they don't change how an art is triggered or whether it needs seals. So a taijutsu punch and a katon fireball cast identically, "no-mudra" arts still run an incantation, and `require-learned` defaults to **off**.

---

## 2. The core idea — Execution Profiles

Replace the single picker+incantation pipeline with **Execution Profiles**: one per discipline family, each defining *how you trigger it*, *whether it incants*, and *how it resolves* — over a shared spine.

**Shared spine (identical for every profile):** the **gate** (character → KO → learned → nature → cooldown → chakra), the **resolve layer** (internal effect / MagicSpells / commands), **cooldown + the chakra economy + CooldownHud**, and the command-light/responsive rules from ShinobiSense.

| Profile | Trigger (no commands) | Seals? | Feel |
|---|---|---|---|
| **Ninjutsu / Genjutsu** | Rouleau/Pupilles picker → click → **mudra incantation** | yes (count by rank) | the classic cast — keep |
| **Taijutsu** | **stance toggle + melee combos** (attack chains, sprint/sneak + attack); chakra finishers | none | instant, reactive — built for PvP |
| **Bukijutsu** | the **weapon in hand** — attacks / right-click forms; short wind-up, not seals | rarely | the weapon *is* the key |
| **Fūinjutsu** | **channel / contact / placement** ritual (like the Sceau de Contention) | optional | setup-heavy, deliberate |
| **Kuchiyose** | seal + **HP (blood) cost** + placement, contract-gated | short | summon ritual |
| **Senjutsu** | **mode toggle** — gather natural energy → buff state with risk | none | a state, not a shot |
| **Dōjutsu** | **toggle** (eyes on/off) → feeds ShinobiSense + combat reads | none | passive while active |
| **Sense** | → **ShinobiSense** (focus keybind); add `sense` as a first-class category | none | see companion doc |
| **Passive / Hiden** | always-on trait, no trigger | — | constitution / clan trait |

The **profile** decides per technique — and mudras become **required only** for the seal-casting profiles. That's the answer to *"a jutsu can be ninjutsu, kenjutsu, taijutsu, sense… and some don't need mudra."*

---

## 3. Schema evolution

Make `execution:` a real behavior switch (rename `profile:`), make `mudras:` optional, and **default chakra cost to 0** (staff raise it per jutsu — decision §10.1):

```yaml
  - id: goken_konoha_senpu
    name: "Gōken — Tourbillon de Konoha"
    category: "taijutsu/goken"
    rank: C                        # flavour/cost guidance only — NOT a gate
    profile: TAIJUTSU              # ← drives trigger + feel
    learn-template: SPAR           # reusable learning design (see §6)
    # learn-gate: STAFF            # (strong arts only) staff must authorize — §6
    requires:
      nature: []                   # taijutsu needs none; katon would need [FEU]
      prereq: [goken_base]         # technique-tree, not rank
    combo: [ATTACK, ATTACK, SNEAK_ATTACK]
    jutsu:
      chakra-cost: 0               # physical default; staff balance per jutsu
      cooldown-millis: 4000
      magicspell: konoha_senpu     # the PvP payload
```

Ninjutsu keeps `mudras: [...]`; taijutsu uses `combo: [...]`; bukijutsu `weapon-action:`; fūinjutsu `ritual:`. Each profile parses only its own keys. **Backwards-compatible:** no `profile:` = NINJUTSU (today's behavior). `rank:` stays as a label and a cost-guidance hint — it no longer gates anything (see §4).

---

## 4. Balance without gates — the chakra economy

**The headline decision: no hard rank gates anywhere.** A Genin can *learn* and *attempt* an A-rank. What prevents abuse isn't a permission check — it's the **chakra economy**, exactly as you described:

- Each jutsu's chakra cost is **staff-set**; high-rank techniques cost enormous amounts (an A-rank might be ~2000).
- Your **chakra maximum scales with level** (and the Intelligence affinity). A low-level character might cap around ~1800.
- **Overdraw is allowed.** You can fire a jutsu you can't fully afford — and it tips you into **chakra exhaustion**.
- **Exhaustion ladder:** as chakra hits/crosses empty, stack escalating debuffs (slowness, weakness, mining-fatigue, dimming vision), then **KO after ~10–20 s** if you stay in deficit. The deeper the overdraw, the faster and harsher.

So a Genin *can* unleash an A-rank once — a desperate, dramatic, canon-true gamble — and collapse afterward. A Jōnin whose pool can afford it wields it sustainably. **Power self-balances through the economy, not through locks.** It also feeds PvP: with ShinobiSense you can read an enemy "winding up something too big for them" and simply outlast their exhaustion.

**Where it lives:** ShinobiCore owns chakra + KO, so the overdraw/exhaustion ladder belongs there; ShinobiAbilities just calls `spend(cost)` and lets Core resolve the consequences. This is the same mechanic as the "chakra exhaustion" combat-depth idea — now the central balancer.

---

## 5. Progression rework

**The real lever is your chakra pool.** Level (and the Intelligence affinity) grow chakra max — which, via §4, is what actually decides what you can sustainably cast. Leveling literally means *being able to afford bigger jutsu without collapsing.* Intuitive, and no arbitrary gates.

**Multiple natures (decision §10.4).** A character holds **several** chakra natures, acquired over time. Elemental ninjutsu simply requires the matching nature — gaining a new nature opens that whole elemental branch. (Open: keep the cap at 3 or scale it — §10.)

**Per-jutsu mastery 0–100 (decision §10.3)** — grows with use/training (the ShinobiTail mastery model):
- **0 → 90%: efficiency** — falling chakra cost, shorter cooldown, faster cast. Crucially, this *eases the chakra economy*: a mastered A-rank a Genin couldn't afford at 2000 drifts toward something survivable. **Mastery is the legitimate path to wielding big jutsu safely** — and reaching it is itself the long grind.
- **90 → 100% (deliberately hard to reach): unlocks an enhanced version** — a stronger variant of the technique. The long-tail reward for true devotion to one art.

**Dropped:** the rank gate and the discipline-proficiency gate. The only limiters are **learning** (§6) and the **chakra economy** (§4) — both organic, both canon-flavored.

---

## 6. Learning rework

**Universal & enforced (decision §10.2).** *Every* jutsu must be learned before it can be cast — flip `require-learned` on, for all of them, not phased by rank. Learning is the front gate; the chakra economy is the back gate.

**Reusable learning templates first.** Authoring bespoke learning for 200+ techniques doesn't scale, so ship a **small set of templates** assigned by discipline/jutsu, and reserve bespoke flows for a few heavy signature jutsu later:
- MUDRA (ninjutsu / genjutsu), reps or **SPAR** (taijutsu), SUIVI / forms (bukijutsu), calligraphy / sequence (fūinjutsu), meditation (senjutsu / sense).

**Paths:** scroll + shelf (self-study), **mentor** (a master teaches faster — and it's the only route for some clan/KG arts; grows the social graph), clan/role unlock (GM/RP milestone).

**GM-gated learning — the strongest arts.** Some techniques are too dangerous to be acquired freely: kinjutsu, advanced kekkei genkai / dōjutsu, sage modes, Hiden signatures. These carry a `learn-gate: STAFF` flag — a character **cannot** learn them through scroll/shelf/mentor alone; **staff must authorize it** (reusing the SUIVI validation type and the existing StaffValidationGui). Staff can either approve a character to *then* complete the normal learning template, or grant it outright at the end of an RP arc. This doubles as the cheap "learning feature" for heavy jutsu whose bespoke minigame would be hard to build — for them, the **GM follow-up *is* the learning.** The result is a clean two-layer balance: **GM-gating controls who may *acquire* the strongest arts; the chakra economy controls who can sustainably *use* them.**

Learning grants the technique at **low mastery**; you grow it via §5. **Boundary (your question):** keep the *state* on the ShinobiCore character — evolve `knownAbilities: Set<String>` → `learned: Map<id, mastery>` (single source of truth, persisted). Keep the *mechanics* (scrolls, shelves, mentorship, templates) in ShinobiAbilities.

---

## 7. Interaction, responsiveness & cohesion

The ShinobiSense rules apply directly:
- **Command-light** — extend the existing item/F/click grammar: taijutsu via melee, bukijutsu via the weapon, dōjutsu/senjutsu via toggles, learning at the shelf/mentor. Commands stay staff/admin (`/sa`, `/trail`).
- **Responsive** — instant gate→resolve, MagicSpells carrying the PvP payload, TPS-aware loops, action-bar/sound acknowledgement; incantation **only** where the profile calls for it.
- **Cohesive** — one gate, one resolve layer, the CooldownHud `HudSection` API, the BossBar incantation reused only by seal-casting, the channel pattern reused by fūinjutsu.

---

## 8. Architecture & boundary

- **ShinobiCore** — character state (level/XP, affinity, natures, the evolved `learned: Map<id,mastery>`) **and the chakra economy + overdraw exhaustion** (it owns chakra + KO). Single source of truth.
- **ShinobiAbilities** — Execution Profiles, the resolve layer (effects + MagicSpells + commands), learning mechanics, GUIs, HUD sections. Spends chakra; Core decides the consequences.
- **ShinobiSense** (proposed) — the `sense` discipline + dōjutsu perception; the dōjutsu toggle calls into it.
- **MagicSpells** — the effect backend for PvP payloads, already bridged.

---

## 9. Build order

1. **Profiles foundation** — `execution:` → `profile:`, branch the pipeline; NINJUTSU = today's behavior (zero regression).
2. **Chakra economy & overdraw exhaustion** (in Core) — the balance backbone everything else leans on; do it early.
3. **Taijutsu profile** — 0-chakra stance + melee combos; the biggest gap and the clearest PvP win.
4. **Mastery + multiple natures** — per-jutsu mastery (efficiency → 90%+ enhanced) and the nature requirement for elemental arts.
5. **Learning v2** — enforce learned-to-cast, reusable templates, mentorship; migrate `knownAbilities → learned map`.
6. **Bukijutsu + ritual/toggle arts** — weapon, fūinjutsu, kuchiyose, senjutsu, dōjutsu (→ ShinobiSense).
7. **Prune & author** — cut the dummy entries to a curated core; build out real techniques deliberately.

**MVP that proves it:** Profiles + Taijutsu + the chakra economy + enforced learning. A punch feels like a punch, an unlearned jutsu won't fire, and a Genin who unleashes an A-rank drops from exhaustion — the whole philosophy is visible in one fight.

---

## 10. Decisions locked (from your answers)

1. **Physical arts cost 0 chakra by default**; staff raise it per jutsu for chakra-enhanced techniques.
2. **Every jutsu must be learned** — universal, not rank-phased. Reusable learning *templates* first; bespoke flows for heavy jutsu later.
3. **Mastery = both:** 0–90% gives efficiency (cost/cooldown); **90%+** (hard to reach) unlocks an **enhanced version**.
4. **Characters hold multiple natures**; elemental ninjutsu requires the matching nature.
5. **No rank gates.** A Genin may learn/cast an A-rank, but its cost can exceed their pool → **overdraw → debuffs → KO in ~10–20 s.** The chakra economy is the balancer.
6. **Prune** the placeholder content to a curated core.
7. **GM-gated learning** — the strongest arts (kinjutsu, advanced KG/dōjutsu, sage, Hiden signatures) require staff authorization to learn (`learn-gate: STAFF`), not just a scroll. GM-gating controls *acquisition*; the chakra economy controls *use*.

### Remaining finer questions
1. **Overdraw rule** — can you overdraw on *any* jutsu, or only with ≥ some fraction of the cost in reserve? Does the deficit size scale the exhaustion timer/severity?
2. **Nature cap** — keep the current 3, or scale it with level / rank / age?
3. **Enhanced (90%+) version** — does it replace the base technique, or become a selectable second form?
4. **Mastery vs. the economy** — confirm it's intended that a fully-mastered A-rank eventually becomes safely castable for a low-level character (the payoff of mastery).
5. **Exhaustion ladder** — the exact debuffs, the deficit thresholds, and the KO timing.
6. **GM-gating scope** — which techniques auto-flag as `learn-gate: STAFF` (all kinjutsu + all A/Hiden kekkei genkai?), which staff rank can authorize, and whether approval grants outright or just unlocks the learning template.
