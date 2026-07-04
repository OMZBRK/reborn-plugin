# ShinobiSense — Sensory & Information Warfare

*Design doc, v0.3 — Reborn (Naruto RP, Paper 1.21.1, PvP-mechanical combat via mudra → MagicSpells)*

---

## 1. The pitch in one line

Layer a **perception mind-game** on top of live PvP: who can be *seen*, who can be *believed*, and who controls what the enemy *thinks is real*. Mechanical jutsu decide the trade; information decides who gets to make the trade on their terms.

## 2. Why this fits Reborn

| Pillar | How this system serves it |
|---|---|
| **Earned mastery** | Five perception disciplines, each with its own rank track — years to truly master, blended progression (GM + training + performance). |
| **High-stakes danger** | Sensing turns ambush from luck into skill; disguise makes *anyone* a potential threat; genjutsu can lose you a fight before a jutsu lands. |
| **Politics & intrigue** | Disguise + masking + signatures = real spies, sleeper agents, missing-nin who can walk into a village. Feeds the Bingo Book. |
| **Authentic shinobi fantasy** | This *is* the fantasy pure jutsu-slinging misses — sensor-nin, the Kai release, the Byakugan, "I'd know that chakra anywhere." |

It reuses what you already built: the `chakra` system in ShinobiCore, the `auraRange` hook already exposed in ShinobiTail, the mudra-casting pipeline in ShinobiAbilities, and the meet-before-you-know-them `rencontrer` system.

## 3. The core loop — the Perception Web

These are **not** five separate features. Each counters another, so mastering one always opens a hole somewhere else. That web *is* the gameplay.

```
        SENSING ───reveals──▶ HENGE / DISGUISE
           ▲                        │
           │ countered by           │ enables
       SUPPRESSION ◀───────────── AMBUSH / INFILTRATION
           ▲                        │
           │ broken by              ▼
          KAI ◀───────────────── GENJUTSU ──spoofs──▶ (everyone's senses,
                                                        including the sensor)
```

- **Sensing** finds the hidden and the disguised, and telegraphs a big jutsu before it lands.
- **Suppression / Masking** answers sensing — go quiet — but you fight weaker while suppressed.
- **Henge / Disguise** hides *who* you are, enabling ambush, but a sensor's read or a solid hit breaks it.
- **Genjutsu** feeds *false* information into anyone's senses — even a sensor can be fooled — but needs setup and is undone by…
- **Kai (release)** — the universal reset: spend chakra to shatter an illusion; the burst briefly lights up anyone suppressing nearby.

No ability is strictly dominant; every counter has a cost. That is the design target.

---

## 4. System detail

### 4.1 Chakra Sensing
What a sensor perceives, deliberately **fuzzy** (immersive and balanced): *presence* → *direction + rough distance* → *magnitude* (jutsu casting and transformations spike it — the tell) → *signature* (whose chakra, if learned). Detail unlocks with rank, never a clean coordinate at low tiers.

### 4.2 Chakra Signatures & Identity
Every character gets a generated **signature seed** at creation. A sensor builds a **familiarity log** — feel someone long enough, or be told, and you "learn" their chakra, recognizing them later *even through a Henge*. This is the line that makes the fantasy real: *"I've felt this chakra before."*

### 4.3 Chakra Suppression & Masking
**Suppression** lowers your footprint (cost: capped jutsu output and/or reduced regen — power for invisibility). **Masking** mimics another signature or reads as "unknown" — the infiltrator's tool. A Kai burst or a big jutsu briefly breaks your own suppression: a spike is a spike.

### 4.4 Henge / Disguise
Hides **appearance** (skin swap via client mod / SkinsRestorer) **and identity** (replaces your rencontrer name with an alias / "Inconnu"). Breaks on significant damage, certain casts, a successful sensor read, or running out of chakra to hold it. The engine of spies, sleepers, and false-flag attacks.

### 4.5 Genjutsu
Cast like any jutsu (**mudra → effect**) but the payload is *information*: disorient (NAUSEA/BLINDNESS/DARKNESS), false senses (fake whispers, spoofed readings, phantom players, wrong HUD), or a brief bind at high rank. Countered by **Kai** (spend chakra to break; sensing tier and willpower shorten the time). Sharingan is the genjutsu powerhouse (§6).

---

## 5. Player experience — learning, using, mastering

### How you learn it (acquisition — the blend you chose)
Sensing is a **trainable discipline, not a default.** Three doors, any of which can start you:

- **A teacher.** Find a sensor (player or NPC) willing to train you; the mentor unlocks your first tier through the existing learning system. The canonical "I studied under a sensor-nin" route — and it grows your social graph.
- **Aptitude + meditation.** Every character carries a hidden **sensing aptitude** (rolled at creation, GM-adjustable; some clans lean high). Aptitude caps how *far* you can ever climb and how *fast* training pays — a gifted sensor reaches Capteur in a few scenes; a tone-deaf one may never pass Académie. Solo focus/meditation training opens the base tier slowly.
- **GM milestone.** Staff grant a tier outright after a defining scene.

Dojutsu clans don't take this path at all — their eyes *are* the sensor, awakened on the kekkei genkai track (§6).

### How you use it (the controls — and the #1 balance lever)
Sensing is an **active, committed action, never a passive HUD.** Two modes:

- **Ambient** (free, always on, almost blind): only "something living is very close." No direction, no count. Keeps you from being totally deaf — nothing more.
- **Focus / Capteur mode** (the real tool): sneak + the Ram seal (or hold the client-mod key) to extend your senses. While focusing you **drain chakra continuously**, **can't sprint, attack, or cast**, and move at a crawl — concentrating and exposed. It **ramps**: range and detail grow the longer you hold, so a deep read means standing still longer in the open. Release to act.

The loop is **stop → focus → read → move** — a scout's rhythm, not a wallhack. Output is an **action-bar line + directional sound** ("Présence à l'Est · ~40m · chakra élevé"), with the client mod adding a soft edge-glow radar only at high tiers. Fidelity scales with rank.

### How you progress and what you unlock
Per-discipline rank track, fed by the **blend** (GM milestone + training reps + performance payouts):

| Tier | Range | What you can read | New techniques |
|---|---|---|---|
| **Académie** | tiny | presence only | — |
| **Capteur** | medium | + direction, rough distance, magnitude | *Onde* — one-shot AoE ping, coarse, on cooldown |
| **Capteur confirmé** | large | + **signature ID** (if learned & target unmasked) | *Verrouillage* (track one known signature), *Lecture de chakra* (feel a big jutsu winding up — the combat tell) |
| **Capteur légendaire** | very large | + faint reads **through suppression**, sense *intent* spikes | *Filature* (sustained tracking), *Sens des pièges* (detect seals/traps) |

Two long-game layers reward years, not hours:
- **Familiarity log** — you slowly accumulate *known signatures*, a private intelligence asset. Recognizing a masked S-rank you once fought is pure earned mastery.
- **Mentorship** — only Confirmé+ can teach, so the top of the tree is gated behind social play, not grind.
- Mastery is also **efficiency**: higher tiers focus faster and drain less, scanning with less exposure — but never zero.

---

## 6. Dojutsu — Byakugan (Hyūga) & Sharingan (Uchiha)

Dojutsu users are the **kings of perception — in the open.** The rule that keeps them fair: **a dojutsu is visible and costly.** Activated eyes are obvious to everyone (bulging veins / red eyes via the client-mod overlay), so the server's strongest sensors are *terrible at covert spying* — exactly the abuse you're worried about. They dominate battle, interrogation, and inspection, not stalking.

### Byakugan — the perception eye (Hyūga)
On activation: **top-tier clarity instantly** — near-360° read, direction + identity + distance, **sees straight through Henge**, perceives the chakra network, long range in a forward arc, limited see-through-walls.

Costs & weaknesses (the balance): **heavy continuous chakra drain** (can't hold it all fight); **visible & announced** — everyone nearby sees the veins, so you can't watch anyone secretly ("Un Hyūga t'observe" is the point); **the blind spot** (the canonical rear gap is a real, exploitable hole); **strain** stacks a fatigue debuff over time. Progression grows clarity, range, and hold-duration; the blind spot shrinks but never closes.

### Sharingan — the eye of insight & illusion (Uchiha)
Not a long-range scanner — it excels at the **combat read** and at **genjutsu**: sees chakra *flow* and **predicts movement** (telegraphs incoming attacks — a dueling edge), pierces a Henge by chakra flow **at close range only**, and is the **genjutsu powerhouse** (faster seals, eye-contact casts, stronger Kai resistance).

Costs & weaknesses: **chakra-hungry**; **red eyes are obvious** (again, no stealth spying); **short sensing range** vs. Byakugan — a duel tool, not a recon tool; **Mangekyō** escalates power but adds **progressive blindness/degradation** — a built-in long-term stakes arc, and a reason to both fear and pity an Uchiha who leans on it. Progression: **tomoe 1 → 2 → 3 → Mangekyō**, awakened through GM-flagged emotional milestones, not grind.

**Net effect:** Hyūga = best *seer*, Uchiha = best *reader/illusionist*, both **loud** when active. A plain chakra-sensor is the only one who can sense *quietly* — so the covert-intel niche belongs to the trained sensor, not the bloodline, and even they pay for it.

---

## 7. Balance — a flashlight, not a satellite

Your worry — players spamming sense to follow and spy on everyone — is the single most important thing to design against. The fix is to make sensing **momentary, costly, fuzzy, counterable, and noticeable.** The levers:

- **Opportunity cost.** Active sensing locks out sprint/attack/cast and drains chakra. Time spent scanning is time you can't fight or flee — and you're exposed doing it.
- **No GPS.** Reads are directional and fuzzy, never a coordinate or a persistent map marker. "Est, ~40m, fort" tells you where to *look*; it doesn't pin a dot to a player.
- **Fatigue / diminishing returns.** Repeated long focusing stacks **sensory fatigue** (clarity drops, mild debuff) — you physically can't scan 24/7.
- **Crowd noise.** Many chakra sources blur together, so in a village or a crowd you can't cleanly isolate one target — spying is hardest exactly where people gather. (Emergent and flavorful.)
- **Range & terrain.** Hard radius caps; distance and obstruction degrade the read. You cannot sweep the map.
- **The counter-web.** Anyone who wants privacy **suppresses or masks** (for weaker output), and **genjutsu can feed a sensor a false read.** Sensing is strong *only* against people not defending against it.
- **You can be felt probing.** The key anti-spy rule: a target with any sensing/awareness (or a guarding sensor) gets a faint **"tu sens un regard sur toi."** Surveillance risks being *caught* — turning spying into two-sided intrigue instead of a free god-eye.
- **Tracking is a deliberate chase.** *Filature/Verrouillage* are high-tier, high-cost, break on distance/suppression/terrain, and require you to keep focusing — trailing someone is an active, exhausting pursuit they can shake, not passive monitoring.
- **The best sensors are loud.** Dojutsu (the only "instant clarity" options) are visible on activation — the people most able to find you announce themselves doing it.

**Design mantra: sensing illuminates a cone, briefly, at a cost, and the act can be noticed.** It's a skill of *timing and positioning* — and stealth, disguise, and intrigue stay alive.

---

## 8. Interaction, responsiveness & cohesion

**Principle: one input grammar across every plugin, almost zero player commands.** ShinobiSense borrows Reborn's existing vocabulary so nothing here feels bolted on.

**No command soup — player actions are physical, not typed.**
- *Sense (Focus)* — **hold a keybind** (client mod) or sneak-hold; release to stop. Never a command.
- *Suppress / Dojutsu* — **toggles on the ability wheel** or a keybind — the same picker mechanic your abilities already use.
- *Henge & Genjutsu* — they're jutsu: performed through the **mudra hand-seal pipeline you already built.** Casting them is identical to casting any other technique.
- *Kai (release)* — a **fast panic input** (double-sneak, or a single Ram seal + chakra burst) so it's usable mid-stun.
- *Config* (disguise alias/look, your known-signatures log, the sense codex) lives in the **launcher / a client-mod panel** — set once, out of the action, never typed in chat.
- *Commands are GM/admin only* — exactly like ShinobiTail, where players have just `/tail` for status and the rest is staff. The single optional player command is a `/sense` status fallback, mirroring `/tail`.

**Responsiveness — instant feel, authoritative truth.**
- **Input feedback is immediate** (same-tick sound + action-bar acknowledgement); the detailed *read* then resolves over the Focus ramp. You always know the input registered.
- **The client mod owns the feel** — radar edge-glow, dojutsu eye overlays and genjutsu distortion render client-side, so there's no server round-trip lag in what the player *sees*; the server stays authoritative on who-senses-what.
- **Reuse your performant loops** — the scan runs on a **TPS-aware, skip-when-idle tick** (the CooldownHud / Trail-runner pattern), throttled to every few ticks and only while someone is Focusing, so it stays smooth under load.
- **Activation is instant; spam is gated by cooldown/fatigue, not input delay** — so it never feels sluggish.

**Cohesion — it slots into systems that already exist.**
- *State* shows in the **CooldownHud** via the `HudSection` API you already built for cross-plugin rows (a sense-fatigue / suppression indicator) — no new overlay.
- *Channels* (the Focus ramp, Kai) reuse the **BossBar incantation** pattern from jutsu casting — a familiar "filling" meter.
- *Truth checks* call ShinobiCore (`chakra`, character, `rencontrer`) so identity, chakra and the meet-system stay the single source of truth.
- *Feedback style* matches the rest — French, the stylized whisper format, the same sound language.

The test: a player who can already cast a jutsu and read the HUD should be able to use sensing, suppression, Henge and Kai **without learning a single new command** — only new seals and one or two keybinds.

---

## 9. The GM still authors

Staff keep their hands on it: grant/seed signatures, force-reveal a disguise, cast **narrative genjutsu** (targeted or event-wide), set a character "anonymous," flag a missing-nin into the **Bingo Book**, and tune all radii/costs/drains live (mirror the `/tail reload` pattern).

## 10. Architecture

New module **ShinobiSense**, depending on ShinobiCore (chakra, character, rencontrer) — owns sensing, signatures, suppression, probing-detection, and the dojutsu sensing overlays. **Henge** and **Genjutsu** live in ShinobiAbilities as mudra-cast jutsu families that call into ShinobiSense for the truth checks. Keeps "casting" in one place and "perception state" in another — the same split you used pulling Tail out of Abilities.

## 11. Build order (each phase playable on its own)

1. **Foundation** — signature seed per character + ambient + Focus-mode sensing (presence/direction/magnitude) on the existing chakra/`auraRange` hooks, action-bar feedback, chakra drain + action lockout while focusing.
2. **Defense & detection** — Suppression toggle (output trade-off) + the **"you feel a gaze" probing-detection** + crowd-noise blur. *Ships alongside sensing so it can never be abused for spam-spying, even in the MVP.*
3. **Stealth** — Henge (skin/name + break triggers) + sensor see-through (signature) + the familiarity log.
4. **Dojutsu** — Byakugan & Sharingan sensing overlays with visible activation; wire Sharingan into the genjutsu path.
5. **Illusions** — Genjutsu family + Kai + the full counter-web.
6. **Intrigue meta** — tracking, Bingo Book integration, GM console.

**MVP that proves the fun:** Phases 1–2 + a basic Henge. Sensing that is immediately counterable and *detectable* from day one — the first time a sensor calls out a disguised player and the target realizes they were *felt*, the whole loop sells itself.

## 12. Open design questions

1. **Probing-detection reach** — should *everyone* feel a gaze, only those with some sensing/awareness, or only equal-or-higher sensors? (Sets how risky spying is.) I lean: anyone can feel a *clumsy* probe; a master sensor can probe a weaker target unnoticed — so skill buys stealth.
2. **Crowd noise** — hard block in populated zones, or just heavy degrade?
3. **Suppression tax** — reduced *output* (hit softer now), reduced *regen* (run dry in long fights), or both scaled?
4. **Mangekyō degradation** — pure flavor, or a real mechanical blindness risk that punishes overuse?
5. **Byakugan vs. masking** — Byakugan pierces Henge always (recommended), but can a *master masker* still read as "unknown" to it — you see a person, not a name? I lean yes, to keep elite infiltration viable.
6. **Client-mod reliance** — how much of the eye overlays / radar / phantom-player genjutsu depends on the client mod vs. staying vanilla-safe (potions/titles/sounds)?
7. **Keybind budget** — how many dedicated client-mod keys can we claim (Focus, Suppress, Dojutsu, Kai) before the scheme feels heavy, vs. folding some into the ability wheel / a radial menu?
