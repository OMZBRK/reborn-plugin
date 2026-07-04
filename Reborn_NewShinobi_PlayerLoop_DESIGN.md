# Reborn — The New Shinobi: Player Journey, Daily Life & the Gameplay Loop

*Master design document — Reborn (Naruto serious-RP, Paper 1.21.1, plugin-based + client mod + launcher). Setting: the **Land of Fire (Hi no Kuni)**, centred on **Konoha, the Hidden Leaf**. This is the companion to the Game Design Bible and the five plugin docs — it covers the part nothing yet owns: **what a player actually does**, from their first ten minutes to a year in, and **how every system loops into a day-to-day life** rather than a quest track.*

*Written as an **idea menu**, not a locked spec. For every feature you'll find **several competing options**, a one-line trade-off on each, a **▶ recommendation**, and — because you asked for it — **how it would actually be built in Minecraft** and **where its surface lives** (in-world vs. the launcher). Confront the options; we lock decisions after.*

> **Note (2026-07-02):** the **ShinobiCrowd** plugin was removed from the project. Every reference below to "ShinobiCrowd NPC" tech (reception clerk, mission-desk clerk, stat-bridged mobs for mounts/ninken) describes capability that would need to be **rebuilt** (or designed fresh) — the ideas stand, the implementation no longer exists.

---

## How to read this document

- **▶ Recommendation** marks the option I'd build first. Everything else is there to argue with.
- **🔨 In Minecraft** is the implementation/integration note: how it maps onto Paper, the client mod, the launcher, MagicSpells, and the five existing plugins.
- **📍 Surface** says where the player touches it: **in-world** (item / station / NPC / GUI), **launcher** (out-of-game hub), or **both**.
- **🔗 Hooks** lists which existing systems it reuses, so nothing is bolted on.
- Player-facing strings are in **French**, matching the house style (`/sense`, *"une présence inconnue"*, etc.). Design prose stays English.
- This doc deliberately **resolves four open threads** the Bible left dangling: the **Corbeau/Missive** messenger (§1), the **missions/economy loop** (§5), the **age field** (§7), and the **slice-of-life / daily loop** that nothing covered (§6, §8).

## The one-paragraph thesis

Reborn is not a game *about* completing ninja content; it is a **place to be a ninja**. The plugins are not the experience — they are the **grammar** the experience is written in, the way GTA-RP's jobs, phones and properties are grammar, not story. So the job of every system in this document is to **lower the cost of a roleplay action** a player already wants to take (send a message, reach a rooftop, learn from a senior, run a chore-mission, open a tea house, grow up) and then **get out of the way**. The day-to-day loop is therefore not a loop the server runs — it is a loop the *players* run, and our only job is to make each step of it feel good, legible, and connected to the next.

---

## Table of contents

- **Part 0 — The design lens** (the rules every feature below obeys)
- **Part 1 — Communications** (the social backbone: Corbeau/Missive & friends)
- **Part 2 — Mobility** (moving through Konoha and the Land of Fire)
- **Part 3 — The Ninja Academy** (the front door — as a place, not a tutorial)
- **Part 4 — Learning the first abilities & jutsu** (the first taste of power)
- **Part 5 — The first mission & the mission framework** (senior ninja framing juniors)
- **Part 6 — Slice of life** (everything you do when you're *not* being a ninja)
- **Part 7 — Age, size & the body** (the character as a living, ageing person)
- **Part 8 — The Gameplay Loop** (how all of it blends into a day, a week, a career)
- **Part 9 — Interlock, build order & open questions**

---

# Part 0 — The design lens

Four principles govern every idea in this document. When two ideas compete, the one that serves these better wins.

### 0.1 Tools, not tracks (the FiveM rule)

A quest says *"go here, kill this, return."* A tool says *"here is a mission desk — a Jōnin decides what goes on it."* The first replaces a player; the second **equips** one. Reborn builds tools.

Concretely, this means every system below is judged on a single test:

> **Does this make a roleplay scene that two players wanted to have *easier to start and richer to play* — without scripting the scene for them?**

A mission board passes (a senior authors the scene, juniors play it). An auto-generated "kill 10 bandits" quest fails (no one authored it; it plays itself). A ramen stand passes (it's a place to *meet*). A "+5 XP for eating ramen" counter fails (it makes eating a chore). We will be ruthless about this distinction, because it is the whole brand.

### 0.2 The five needs of a new player

Everything in Parts 1–7 exists to answer one of the **five things a brand-new player needs**, in roughly this order, in their first session:

| # | Need | The question in the player's head | Primarily served by |
|---|---|---|---|
| 1 | **Orientation** | *"Where am I, what is this place, what do I do?"* | Academy onboarding (§3), the launcher, mobility (§2) |
| 2 | **Belonging** | *"Who are these people, how do I talk to them, where do I fit?"* | Communications (§1), the Academy cohort (§3), slice-of-life hubs (§6) |
| 3 | **Capability** | *"What can my character actually *do*?"* | First jutsu (§4), mobility (§2) |
| 4 | **Purpose** | *"Why am I here tomorrow?"* | The mission framework (§5), social bonds (§1), the long arc (§8) |
| 5 | **Expression** | *"How is my character *mine* — different from everyone else's?"* | Age/body (§7), slice-of-life professions (§6), nature/affinity, learned arts |

A new player who gets all five in their first night stays. One who gets jutsu (capability) but no belonging or purpose logs off. **This is why a Naruto RP server lives or dies on §1, §3, and §6 — not on the combat system.** Combat is the thing they fear losing; community is the thing that keeps them.

### 0.3 Soft systems — optional, player-initiated, GM-amplified

Borrowing the Bible's "no hard gates" stance and extending it from *combat* to *life*:

- **Optional.** No system forces participation. A player who only wants to run a noodle shop and never throw a kunai has a complete game. A player who only fights has one too.
- **Player-initiated.** Systems wait to be picked up. The mission desk doesn't ping you; you walk to it. The messenger doesn't auto-quest; someone writes to you.
- **GM-amplified.** Every system has a **dial a staff member can turn** to make a moment bigger — seed a rare scroll on the board's reward, post a village-wide notice, spawn a festival. The Bible's pillar #1 ("the GM is the engine") holds for life systems too.

This is the antidote to "the framework taking over the roleplay." The framework is **inert until a player or GM activates it**, and even then it renders a *result*, never a *narrative*.

### 0.4 The setting frame — one village, deep

Per your call: the world is the **Land of Fire**, and **Konoha is the centre of everything**. This is a gift to the design — depth over breadth. It means:

- We can build **one** rich village (named districts, named landmarks, a believable daily rhythm) instead of five shallow ones.
- Travel (§2) is **Konoha ⇄ the Land of Fire** (training grounds, the border, the Valley of the End, smaller Fire-country towns, mission destinations) — not inter-village diplomacy. Other villages exist *off-map* as the source of missing-nin, foreign threats, and exam visitors — present in fiction, not as playable hubs (yet).
- The institutions are canon-legible: the **Academy**, the **Hokage's mission office**, the **Hospital**, the **Library / Archives**, the **Police/ANBU**, the **clan compounds**, the **market & entertainment district**. Players already know this map from the source — we lean on that recognition instead of teaching a new world.
- Konoha's **architecture is itself a mechanic**: the rooftops are a highway (§2), the great trees are a vertical playground, the gate is the threshold to adventure, the training grounds are the canvas for §4 and §5.

A concrete district sketch we'll reference throughout (staff can rename/relocate to match the live build):

> **The Heart** (Hokage Tower + mission office + mission board) · **The Academy quarter** (school, grounds, climbing trees, water pool) · **The Market road** (shops, stalls, Ichiraku-style food row) · **The Springs & leisure ward** (onsen, tea houses, games) · **The Hospital & Library** · **The clan compounds** (Hyūga, Uchiha-district, Akimichi, Inuzuka kennels, Aburame, Nara woods) · **The residential wards** (player housing) · **The Gate** (to the Land of Fire) · **Training Grounds 1–N** (incl. the Memorial stone, the posts).

With the lens set, here are the systems.

# Part 1 — Communications

*The single most load-bearing system in the document. The Bible already made squads, classes and notices **depend** on a messenger ("Corbeau / Missive") that was never designed. Here it is — plus the rest of the comms ladder. Get this right and the whole social loop (§8) turns on; get it wrong and players retreat to Discord and the server dies as an RP space.*

### 1.0 The governing principle: tiered, diegetic, no OOC in-world

Two rules, then the menu:

1. **No out-of-character global chat in the world.** A serious-RP server cannot have a `Global>` feed. OOC coordination ("anyone want to spar?") lives in the **launcher / Discord**, never in the game world. This is non-negotiable for the brand and it's *why* we need rich IC comms to replace it.
2. **The right tool for the range and the urgency.** Real shinobi don't have one comms channel; they have a *ladder* — a whisper, a hand-sign, a shared earpiece, a hawk, a summon, an alarm bell. We model that ladder. Each rung trades **reach** against **speed, cost, privacy and traceability**, and that trade *is* the gameplay (a hawk can be intercepted; an alarm is heard by enemies too).

### 1.1 The comms ladder — the right tool for the range

The ladder we'll build, from intimate to village-wide (each rung detailed in the sections that follow):

| Range / need | Channel | Speed | Private? | §  |
|---|---|---|---|---|
| Face-to-face | **Proximity voice** | instant | to those nearby | 1.5 |
| Silent, face-to-face | **Hand signals / ninja code** | instant | only those who know the code | 1.5 |
| Squad on an active op | **Comm-seal (field channel)** | instant | the squad | 1.3 |
| One person, across the village or country | **Corbeau / Missive (letter)** | minutes–hours | yes, unless intercepted | 1.2 |
| One-to-many, public | **Notice boards / bulletin** | persistent | public | 1.4 |
| The whole village, *now* | **Alarm / signal flare** | instant | no — everyone, incl. enemies | 1.6 |
| Out-of-character / meta | **Launcher** | instant | n/a | 1.8 |

---

### 1.2 Corbeau / Missive — the async letter messenger (the centrepiece)

The fantasy: **you write a letter, a hawk carries it, it arrives.** Async, diegetic, a little slow, occasionally intercepted — the opposite of a text message, and all the better for RP. This is the default way two players who aren't in the same room reach each other in-character.

**Four models to confront:**

- **Model A — The Hawk Post (physical-first, high immersion).** Compose at a *writing desk* (a placeable/station) or your home; address to a **contact** (someone you've met via `rencontrer`) or to a **place** (a clan, the mission office); release the letter at a **hawk roost**; a delivery delay elapses (distance-scaled); the recipient receives it at their nearest roost / home / on next login. *Trade-off:* maximum texture and interception play, but the most friction — you must walk to a roost.
- **Model B — The Personal Hawk / Messenger Summon (carried convenience).** Every ninja has a **bound messenger animal** (a hawk, or a messenger-toad/ninken for the contracted) summonable anywhere for a small chakra cost; you hand it a letter and it flies off. *Trade-off:* keeps the diegesis (it's still a hawk, still delayed) but removes the roost pilgrimage. Slightly less special.
- **Model C — Launcher Inbox (frictionless, low immersion).** Letters are written and read entirely in the **launcher**; in-world you only get a *"un faucon t'apporte un message"* cue and a sealed-letter item. *Trade-off:* lowest friction, best for a tired playerbase, but the act of communicating leaves the world.
- **Model D — Hybrid (▶ recommendation).** **Compose & read in either surface** (a writing desk *or* the launcher), **send via a hawk** (summonable per Model B once you're established; roosts as free public option for newcomers per Model A), **delivery is delayed & distance-scaled**, and **the launcher always mirrors your letterbox** so you can read mail offline. Take Model A's texture, B's convenience, C's accessibility — and let the *physical* path exist for those who want the immersion without forcing it.

**▶ Recommended mechanics (Model D):**

- **Compose.** A *Missive* is a written-book-like item or a launcher form: subject line + body, optionally **sealed** (only the addressee can open) or **open** (anyone holding it can read — for posters/leaks). Sealing is a light fūinjutsu flavour (ties to §Core).
- **Address.** To a **known contact** (must have met them — reuses `rencontrer`, so you can't cold-mail a stranger's true name — preserving the meet-system), to a **squad/clan**, or to an **institution** (mission office, hospital). A new player can always write to **public addresses** (the Academy, the mission desk) even before they've met anyone — their lifeline.
- **Deliver.** A **delay** based on distance: same-district minutes, cross-village ~10–15 min, across the Land of Fire longer; **offline recipients** get it on login. The delay is the texture — it makes a letter a *commitment*, not a ping, and makes "I'll meet you at the gate at dusk" a real plan.
- **Intercept (the spice).** A letter in transit is an object with a route; high-tier ShinobiSense / a posted ambush / a GM can **intercept** a sealed letter (steal it, read it if they can break the seal). This wires comms into the spy game (Bingo Book, §Sense) — *most* letters arrive fine, but the *possibility* makes sensitive correspondence tense. (Ship this in a later phase; v1 just delivers.)
- **Read.** A *"un faucon se pose près de toi"* cue + the sealed-letter item; open to read; the launcher letterbox keeps the archive.

**📍 Surface:** **both.** In-world writing desk + hawk roost for immersion; launcher letterbox as the always-available mirror and the offline reader. (This is the textbook "balanced, per-feature" answer.)

**🔨 In Minecraft:**
- A *Missive* is cleanest as a **written-book item** carrying PDC (persistent-data) tags: `from`, `to`, `sentAt`, `deliverAt`, `sealed`. The "hawk" is flavour — a delivery is a **scheduled task** (a TPS-friendly delayed runnable, the CooldownHud/Trail-runner pattern) that, at `deliverAt`, drops the sealed-letter item into the recipient's *letterbox* (a per-character inventory stored in YAML, surfaced through a GUI like the existing BackpackGui).
- A **hawk roost** / **writing desk** are interactable blocks (an armour-stand or a marked block with a `PlayerInteractEvent` hook, exactly like the learning shelf / dummy stations).
- **Summoned messenger hawk** = a short particle/entity flourish + the same scheduled delivery; no real pathfinding entity needed (and *certainly* not a real flying mob to babysit — abstract the flight).
- The launcher reads the same YAML letterbox over the existing launcher↔server bridge; a websocket/poll pushes the "new mail" cue.
- **No new chat channel, no ProtocolLib.** It's items + scheduled tasks + a GUI + a launcher view.

**🔗 Hooks:** `rencontrer`/contacts (addressing), ShinobiSense (interception), the launcher bridge, the scheduled-task pattern, BackpackGui (letterbox UI precedent).

---

### 1.3 Squad & mission comms — the comm-seal (solving "no squad chat")

The Bible is firm: **squads have no text chat** (voice + Corbeau only). That's right for *flavour* but a squad on an **active mission**, spread across a forest, needs to coordinate *now* — and a 10-minute hawk won't do. The answer is an **in-fiction instant channel that is deliberately limited**, so it never becomes a global chat:

- **The Comm-Seal (▶ recommendation).** A Jōnin-sensei (or a mission's issuer) can **open a temporary field channel** for the squad for the duration of an op — flavoured as a shared **fūinjutsu comm-seal** (or canon's wireless radio for a grittier read). While it's open, squadmates send **short** instant messages to each other only. It **closes** when the mission ends / the sensei dismisses it / the squad leaves proximity range of the Land of Fire. *Trade-off:* gives the practical coordination players need without a permanent chat — it's *earned* (a senior opens it), *scoped* (this squad, this op), and *temporary*.
- **Alternative — proximity-only purity.** No instant squad text ever; coordination is voice + hand-signs (§1.5) + the letter. *Trade-off:* most immersive, but punishes squads who can't all be on voice and slows real-time ops to a crawl. Good as a *config option* for hardcore servers; too strict as the default.
- **Alternative — the relay-runner.** A squad designates a *runner* whose messages reach the others instantly (the fast genin carrying word between positions). Charming, but fiddly; better as RP convention than code.

**📍 Surface:** **in-world** (opened by an action/seal, shown as a distinct chat channel or action-bar feed scoped to the squad). **🔨 In Minecraft:** a scoped message router keyed to the squad id (already exists in `SquadManager`) with an `open/closed` flag and a range check; messages render in a styled prefix (`[Sceau] Kakashi ▸ …`) only to squad members. Pure Bukkit. **🔗 Hooks:** `SquadManager`, the mission lifecycle (§5) to auto-open/close.

---

### 1.4 The village notice board / bulletin (one-to-many, public)

The public square. The Bible already routes **class notices** and **mission postings** here; make it a first-class object:

- **What goes on it:** course announcements (a player running an Academy class), mission postings visible to the right rank (§5), village proclamations (GM/Hokage), lost-and-found, shop ads, *"cherche senseï"* / *"cherche élève"* notices, bounty flyers (Bingo Book), event posters.
- **Models:** **(a)** a single **physical board** in the Heart district (everyone walks past it — a natural gathering point, ▶ recommended as the anchor); **(b)** **distributed boards** per district (academy board, market board) so notices are contextual; **(c)** a **launcher "Village Crier" feed** mirroring the board for at-a-glance reading. Recommendation: **(a)+(c)** — one iconic physical board that *is* a meeting spot, mirrored in the launcher so you never miss a posting.
- **Posting rights** scale with rank/role: any player may post a personal ad (cheap, expires); instructors post class notices; the mission desk posts missions; staff post proclamations (pinned, styled).

**📍 Surface:** **both** (physical anchor + launcher mirror). **🔨 In Minecraft:** an interactable board block opening a paginated GUI backed by a `notices.yml` (entries with author, rank-visibility, type, expiry); posting via the GUI or a station; the launcher renders the same data. Reuses the `CatalogueGui`/paginated-GUI pattern. **🔗 Hooks:** §5 missions, §3 classes, Bingo Book, Rank.

---

### 1.5 Proximity voice & the silent channel (hand signals / ninja code)

- **Proximity voice** is assumed as the baseline IC channel (client mod / a voice plugin). Nothing to design except **respecting it**: comms tiers above exist *because* voice only reaches who's in the room. *Optional enhancement:* **chakra-muffled range** — a suppressed/hidden ninja could speak quieter (shorter range); a Tailed-Beast aura could boom (longer). Nice-to-have, not core.
- **Hand signals / the ninja code (▶ a signature immersion feature).** A **silent, line-of-sight, short-range** channel: a radial of canon **hand-sign / squad-code gestures** (*"ennemi"*, *"attends"*, *"replie-toi"*, *"j'ai compris"*, numbers, directions) that show as a small animated cue + caption above the signer, visible only to players **facing them within ~8 blocks**. The fantasy of a squad moving in silence. *Models:* a quick radial menu (client mod keybind) of preset signs; or a typed `/signe <mot>` (less good — typing breaks silence). Recommendation: **client-mod radial**, preset gestures, captioned for those who can see — a tiny feature with outsized flavour, perfect for stealth missions and tense standoffs.

**📍 Surface:** in-world. **🔨 In Minecraft:** a radial menu (client mod) → server sends a brief overhead hologram/particle + caption to in-cone viewers (raycast/dot-product facing check, ~8 block radius). No persistence. **🔗 Hooks:** client mod input grammar, ShinobiSense stealth (signs don't make chakra noise — the *point* over voice).

---

### 1.6 Emergency & village-wide signals (one-to-all, instant, *loud*)

Some messages must reach everyone instantly — and the cost is that **enemies hear them too**:

- **The village alarm** — a GM/Police/ANBU-triggered siren + sky signal that pushes a *"L'alarme de Konoha retentit"* title + sound to every player in the Land of Fire. For invasions, manhunts, events. The drama is that it's **public** — an attacker who trips it loses surprise.
- **Signal flares / chakra flares** — a player-castable **distress beacon** (a flare jutsu, or a coloured smoke seal) visible/audible at range: *"un éclair de chakra rouge s'élève à l'Est."* A downed genin calling for help; a scout marking a target. Directional, not a coordinate — same fuzziness rule as ShinobiSense. *Models:* coloured flares with a shared code (red = danger, blue = rally) the community agrees on, deepening immersion.
- **The Hokage's address** — a styled server-wide proclamation channel reserved for staff/the Kage character, for canon-feeling announcements.

**📍 Surface:** in-world (cast/triggered), launcher logs the proclamation history. **🔨 In Minecraft:** titles + sounds broadcast to a world/region; flares = a particle pillar + directional message computed per-recipient (reuse the Sense directional-text helper). **🔗 Hooks:** ShinobiSense directional output, GM console, §5/§Bingo events.

---

### 1.7 Helping the newcomer *reach* people (the help-seeking tools)

You said it explicitly: a lost new player should have to **find other players** for help — but we give them **tools for that quest**. Comms is where that lives:

- **The Academy "réception" desk / NPC.** A new player's guaranteed first contact: a public address they can always write to, and a physical desk where an instructor (or the ShinobiCrowd NPC bridge) points them at the climbing tree, the library, the mission desk. Orientation without a quest marker.
- **The "cherche senseï / cherche élève" board section** (§1.4) — a mentor-matching notice type. A newcomer posts *"genin cherche un maître en katon"*; a Jōnin browsing the board picks them up. Player-driven mentorship, lubricated by the board.
- **Newcomer visibility (opt-in).** A fresh character can fly a small **"nouveau venu"** tag (a tab-list section, or a subtle title) for their first hours, so veterans can *choose* to welcome them. Opt-in, fades automatically. *Trade-off vs. immersion:* keep it subtle / launcher-side if a floating OOC tag feels wrong; even a "newcomers online" list in the launcher helps veterans go say hi.
- **The mentor's-eye list (launcher).** Senseis can see *"genin sans équipe"* — unsquadded juniors looking for a team — turning the retention problem (new players ignored) into a thing veterans are *rewarded* for solving (teaching prestige, §3/§Learning).

**📍 Surface:** mostly **launcher** (matching lists, newcomer lists) + the in-world board & desk. **🔗 Hooks:** §3 Academy, Teaching-prestige, `rencontrer`, ShinobiCrowd (NPC desk clerk).

---

### 1.8 The launcher comms hub (the meta layer)

The launcher is the **OOC and notification home** so the world stays IC:

- **Letterbox** (mirror of §1.2), **Village Crier** (mirror of §1.4 board), **proclamation archive** (§1.6).
- **OOC channels** — the looking-for-RP, the event signups, the staff tickets — everything that must *not* be in-world.
- **Notifications** — "you have mail," "your class starts in 10 min," "your mission was approved" — pushed to the launcher/desktop so players don't have to sit in-world waiting.
- **Contacts panel** — view who you've met (`rencontrer`), pin people, manage your known-signature log (§Sense).

**🔨 In Minecraft / launcher:** one bridge, read-modelled off the same YAML the in-world surfaces use; pushes via the existing launcher connection.

---

### 1.9 Anti-abuse & immersion guards

- **Meet-before-you-mail.** You can only address true names you've met (`rencontrer`); public institutions are the exception so newcomers aren't stranded. Stops cold-DM spam and preserves the disguise/spy game.
- **Letters cost & take time.** Friction is a feature: no instant spam, correspondence feels deliberate.
- **Comm-seals are scoped & temporary** (§1.3) — never a back-door global chat.
- **Loud channels are loud** (§1.6) — broadcasting has an in-fiction price (enemies hear).
- **OOC stays in the launcher** — the world has no meta noise.

### 1.10 Build order (comms)

1. **Corbeau/Missive v1** — compose (book/launcher) → address a contact/institution → delayed delivery → letterbox GUI + launcher mirror. *(Unblocks squads, classes, missions — do it first.)*
2. **Notice board** — physical board + launcher Crier; class & mission postings render here.
3. **Comm-seal** — scoped squad channel tied to the mission lifecycle.
4. **Hand signals + flares** — the immersion flourishes (client mod).
5. **Interception + the spy layer** — wire letters into ShinobiSense/Bingo Book.

> **The comms MVP that proves it:** a newcomer posts *"cherche senseï"* on the board; a Jōnin reads it in the launcher, writes them a letter, a hawk delivers it 8 minutes later as they climb the Academy tree, and they agree to meet at the gate at dusk — **a whole mentorship began without one line of OOC chat.**

# Part 2 — Mobility

*You already have the best foundation in the project here — Naruto-run, dash, wall-jump, climb, double-jump, air-tokens, floor-shockwave, and the rideable Trail system. This part is about turning movement from a **combat toy** into the **verb that makes Konoha feel like a ninja city** — and into a new player's first, free, joyful expression of "I'm a shinobi now."*

### 2.0 Principle — mobility is *freedom*, gated by learning, not rank

Movement is the first power a player feels, and it should follow the same philosophy as everything else: **no rank gates; you unlock movement by *learning* it** (an Academy lesson, a scroll, a mentor), and the **chakra economy** is the only limiter. The payoff isn't damage — it's **access**. The day a genin learns to tree-walk, the rooftops and the great trees become theirs. Mobility progression is a progression of *where you can go*, and that is intensely motivating without a single XP bar.

A second principle: **the city is the toy.** The build itself — rooftops, the Hokage faces, the great trees, the river, the wall — should be authored as a parkour playground so that *traversal is fun on its own*, before any jutsu. If running across Konoha's roofs at dusk feels good, you've already won the new-player's heart.

### 2.1 What exists — and how new ideas slot onto it

| Existing | What it gives | New ideas build on it via… |
|---|---|---|
| **Naruto-run / Dash / Double-jump / Wall-jump / Air-tokens** | the core kinetic feel + an air-action budget | the rooftop highway (§2.3), Shunshin as a "spend air-token + blink" (§2.4) |
| **Climb** | wall/surface traversal | the **chakra-control tier** (§2.2): tree-walk / water-walk as *learned* climbs |
| **Floor-shockwave** | landing impact | high-fall *"atterrissage"* flair for roof-runners |
| **Trail system (rideable)** | placeable, rideable chakra paths | **ziplines & player infrastructure** (§2.7) |
| **MobilityActionSlot / ToggleStore / HudSection** | the input + HUD spine | every new move reuses the slot/toggle grammar & the mobility HUD row |

The lesson: **don't invent a new input system.** Every idea below is a new *entry* in the existing mobility module, surfaced through the action-slot/toggle wheel and the mobility HUD you already built.

### 2.2 The chakra-control traversal tier — tree-walk & water-walk (the world-opener)

The Academy's chakra-control ladder (Bible §3) isn't just a lesson — it's the **single biggest mobility unlock in the game**, and we should treat it as such:

- **Tree-/wall-walking** — once learned, **hold a key (or toggle) to walk on vertical surfaces and ceilings hands-free**, spending a trickle of chakra. The great trees, the village wall, the sheer cliff of the Hokage monument become climbable *highways*. *This is the move that makes a player feel the setting.*
- **Water-walking** — stand and run on water; the river and the lakes become traversable, and **failing** (low control / exhausted) drops you in with a splash — a comedic, canon-true feedback.
- **Surface-cling stealth** — clinging under an eave or to a wall to hide (ties §Sense).

**▶ Recommendation:** ship tree-walk and water-walk as the **first two "mobility jutsu," learned at the Academy**, *before* any combat jutsu. They cost near-zero chakra at mastery (so they're not a tax), they're pure traversal joy, and they make the Academy graduation feel like the world physically opening up.

**🔨 In Minecraft:** extend the existing `Climb` module — a toggle/hold that, while active and against/over a valid surface, cancels fall and applies controlled movement (set velocity along the surface normal, allow ceiling/water standing via a tiny support or client-mod prediction). Chakra drain per tick via `ChakraManager` (and **overdraw → you fall**, tying the economy in). Water-walk = stand on a water column by snapping to the surface while chakra > 0. Client mod smooths the animation; server stays authoritative on "are you allowed / do you have chakra." **🔗 Hooks:** `ChakraManager` (cost + the drop-on-empty drama), ShinobiLearning (it's a learned technique), the mobility HUD.

### 2.3 The rooftop highway — Konoha as a vertical city

The iconic image: ninja *flowing over the rooftops*. Make it real with **map design + a light assist**:

- **Author the roofs as a connected layer** — consistent roof heights, gaps a double-jump/wall-jump clears, ledges, water-towers, washing-lines. *Most of this is build work, not code* — and it's the highest-leverage "feature" in this whole part.
- **The roof-run assist (options):** **(a)** *nothing* — let the existing parkour kit carry it (purest, ▶ recommended to start); **(b)** a **momentum/ledge-grab** assist (auto-mantle small ledges so a missed jump doesn't kill the flow — great for accessibility); **(c)** a **"Konoha sprint" lane** where running on designated roof paths grants a small speed boost (gamey — use sparingly, maybe only for an event race).
- **The reward for going high:** **sightlines** (you can survey the village), **shortcuts** (the roofs beat the streets), and **privacy** (the rooftop conversation, the lookout perch). Verticality should always *pay*.

**📍 Surface:** in-world (it's literally the world). **🔨 In Minecraft:** mostly **build/datapack** work; the optional ledge-grab is a small movement assist in the mobility module. **🔗 Hooks:** double-jump/wall-jump/air-tokens already cover the kit.

### 2.4 Shunshin — the Body Flicker (the blink)

The signature ninja "teleport" — a leaf-swirl burst over a short distance. The most-wanted mobility jutsu after tree-walking.

- **Models:** **(a)** *short blink* — a fixed ~6–10 block dash in look-direction, leaf particles, a chakra cost, a cooldown (▶ recommended baseline — readable, fair, very Naruto); **(b)** *target flicker* — blink to a looked-at block/ally within range (great utility, more abusable, gate behind mastery); **(c)** *charge-up* — hold to extend range, releasing later for a longer flicker at higher cost (skill-expressive, ramps with the chakra economy).
- **Mastery (per the Abilities model):** 0→90% lowers cost/cooldown and lengthens range; **90%+ enhanced** = the *Shunshin no Jutsu* a Jōnin uses to cross a courtyard in one beat (the "Body Flicker" that looks like teleportation). A genin's flicker is a hop; a master's is a blur.
- **The catch:** it's a **chakra spender**, so spamming it overdraws → exhaustion. Mobility obeys the same economy as combat — you can't blink across the country.

**🔨 In Minecraft:** a mobility-slot ability: validate line-of-sight to the target point (raycast, stop at walls so it's not a phase-through exploit), set position + a velocity carry, spawn leaf particles + a *shunshin* sound, spend chakra via the economy, apply cooldown via `CooldownTracker`/HUD. Reuses the dash plumbing almost entirely. **🔗 Hooks:** chakra economy, mastery, the dash code, MagicSpells (optional VFX payload).

### 2.5 Mounts & summons — ninken, toads & hawks

Travel and personality in one:

- **Ninken (ninja dogs)** — the Inuzuka fantasy: a **companion dog** that travels with you, can be **ridden** (a big nin-dog), scouts, and fights (ties §Sense tracking, §6 pets). *Models:* a clan-gated summon (Inuzuka) vs. a learnable contract vs. a tameable companion (slice-of-life crossover, §6).
- **Summon-mounts** — the **giant toad / hawk / other contract beast** as a **mount** for cross-country travel (Gamabunta-as-transport, the hawk you ride to a mission). Big chakra/HP (blood) cost — a *statement*, not a commute. Contract-gated (Kuchiyose profile, Abilities §2).
- **Plain animals** — horses/ox-carts for civilians and merchants on the roads of the Land of Fire (slice-of-life, §6) — not everyone is a summoner.

**▶ Recommendation:** start with **ninken as a rideable/scouting companion** (it doubles as a §6 pet and a §Sense tracker — three systems, one asset) and **summon-mounts as a later, contract-gated travel statement.**

**🔨 In Minecraft:** mounts = ride a tamed/registered entity (vanilla rideable or a custom-stat mob bridged to a `ShinobiCharacter` like the Crowd NPCs); the ninken is a persistent companion entity stored on the character (summon/dismiss, follow AI, a small GUI). Summon-mounts reuse the Kuchiyose cost gate. **🔗 Hooks:** Kuchiyose (Abilities), §Sense (scout/track), §6 (pets), ShinobiCrowd entity tech (precedent for stat-bridged mobs).

### 2.6 The Gate & travel to the Land of Fire (immersive "fast-travel")

Konoha is the hub; the **Land of Fire** (training grounds, border, towns, mission sites, the Valley of the End) is the field. How do players cross distance without a teleport menu that shatters immersion? Five models:

- **A — No fast-travel; mobility *is* travel.** The world is sized so roof-running + roads + mounts make journeys feel like journeys. *Trade-off:* most immersive, but punishing for short sessions and big maps.
- **B — The Gate sign-out + travel sequence.** You leave through the **village gate** (the canonical threshold — guards, a log-book, a *"tu quittes Konoha"* moment); choosing a far destination plays a short **travel transition** (a fade / a "tu voyages…" channel, maybe a small encounter chance) and arrives you there. *Trade-off:* keeps the *ritual* of departure (the gate matters) while compressing dull distance. ▶ **Recommended for cross-country.**
- **C — Mission deployment.** When a mission (§5) is assigned with a destination, the squad is **"deployed"** there together (an in-fiction departure scene). Travel is *diegetic to the mission*, not a free menu. ▶ **Recommended for mission travel** — pairs with B.
- **D — Summon/animal travel.** Ride a hawk/toad to skip distance (§2.5) — fast-travel you had to *earn a contract* for.
- **E — The teleport scroll / Hiraishin relay (rare).** Fūinjutsu travel-seals between marked points — powerful, rare, GM/clan-gated (the Fourth's technique is legendary for a reason). A late, special-tier option, not a commuter rail.

**▶ Recommendation:** **B + C as the backbone** (the gate is the threshold; missions deploy you), **D for the contracted**, **E as a rare endgame seal.** Keep all "fast" travel **anchored to a place and a fiction** (a gate, a mission, a summon, a seal) so it never feels like a menu.

**📍 Surface:** in-world (gate, deploy scene) with a launcher map for *planning* (see where the training grounds and towns are). **🔨 In Minecraft:** the gate is a region trigger opening a destination GUI (filtered by what fiction allows — your rank, your mission); travel = a brief title/fade + a teleport to the destination's anchor; the "encounter chance" is an optional GM/loot hook. **🔗 Hooks:** §5 missions, Kuchiyose, fūinjutsu, the launcher map.

### 2.7 Vertical & infrastructure — grapple, ninja-wire & ziplines

- **Grapple / ninja-wire-kunai** — the Bible lists *grapple/zipline* in Core. A thrown **kunai-with-wire** that pulls you to a ledge/tree — instant verticality, a combat repositioning tool, and pure fun. ▶ Recommended; it's the parkour glue between rooftops and trees.
- **Ziplines via the Trail system** — your **rideable Trail** tech is perfect for **player-built infrastructure**: a clan strings a zipline between compounds; the Academy has a training course; an event builds a route. Trails become **the village's nervous system of movement**, authored by players/staff.
- **The great-tree lifts & the wall** — author canonical vertical landmarks (the Hokage monument climb, the wall patrol routes) as traversal set-pieces.

**🔨 In Minecraft:** grapple = a projectile that, on hit, yanks the thrower (velocity toward impact, the dash/ShinobiDash math); ziplines = the existing `TrailManager.Ride`. **🔗 Hooks:** Trail system, dash, §Sense (wall-perches).

### 2.8 Stealth & expressive movement

Movement isn't only speed — it's *style and silence*:

- **Silent movement / rooftop sneak** — moving quietly (sneak + control) suppresses footstep sound and chakra noise (ties §Sense), enabling the infiltration fantasy. The slow, deliberate counter-rhythm to the roof-sprint.
- **Expressive flourishes** — a **landing roll**, a **wall-perch crouch**, a **leaf-swirl idle**, a tree-branch sit. Tiny emotes/animations (client mod) that let players *pose* like ninja. Cosmetic, beloved, cheap. (Crosses into §6 expression and §7 body.)
- **Movement signatures** — a high-mobility character *reads* as agile (ties the Agilité skill, §Core rolls). Optional flavour.

**🔨 In Minecraft:** client-mod animations + a server "quiet" state feeding §Sense; emotes via the existing toggle/slot grammar. **🔗 Hooks:** §Sense, Agilité skill, client mod.

### 2.9 The movement economy & the new-player onramp

- **Chakra/stamina cost.** Big moves (Shunshin, sustained tree-walk, summon-mounts) **spend chakra** and obey overdraw → exhaustion. Basic running/parkour is **free** (it's just athletics — maybe a light sprint-stamina at most), so a new player is never taxed for getting around. **Mastery makes traversal cheaper**, so a Jōnin flickers freely while a genin rations it — power expressed as *grace*, not numbers.
- **The onramp (mobility as a freedom curve):**

| Stage | What they can do | Unlocked by |
|---|---|---|
| **Civilian / day-one** | walk, sprint, basic jumps, climb ladders | nothing (vanilla+) |
| **Academy student** | the base parkour kit (dash, double/wall-jump) as *training* | enrolling / first lessons |
| **Graduating genin** | **tree-walk + water-walk** — the world opens vertically & across water | the chakra-control lessons (§3/§4) |
| **Genin in the field** | **Shunshin (short)**, grapple-wire, ninken companion | scrolls / mentor / contract |
| **Chūnin+** | enhanced Shunshin, summon-mounts, travel-seals | mastery / contracts / GM-gated |

This curve means **every promotion literally changes how you move through the city** — the most visceral possible expression of growth, with zero stat-padding.

### 2.10 Build order (mobility)

1. **Tree-walk & water-walk** as learned mobility jutsu (the world-opener; pair with the Academy MVP).
2. **Shunshin (short blink)** — the most-wanted move; reuses the dash plumbing + economy + mastery.
3. **Grapple-wire** + **author the rooftop layer** (build work) — make verticality sing.
4. **Ninken companion** (doubles into §Sense & §6).
5. **Gate + mission deployment travel** (pairs with §5).
6. **Summon-mounts & travel-seals** (late, contract/GM-gated); **ziplines** as player infrastructure via Trails.

> **The mobility moment that proves it:** a freshly-graduated genin runs up the side of the Hokage monument for the first time — tree-walking a sheer cliff they couldn't touch yesterday — stands on the Fourth's stone hair at sunset, and Body-Flickers down to the rooftops in a swirl of leaves. **No quest told them to. The view was the reward.**

# Part 3 — The Ninja Academy

*ShinobiLearning already gives the Academy its **mechanics** (enroll → lessons at stations → graduate → headband + squad). This part designs the **experience and the rules** around those mechanics: the new player's first hour, how "school" actually runs as a player-driven institution, and the social life that turns a tutorial into the place people remember joining.*

### 3.0 Principle — the Academy is a *place* and a *cohort*, never a tutorial level

A tutorial is something you skip. An academy is something you *belong to*. The design goal is that a year later a player says **"I was in the spring class with so-and-so, Iruka-sensei taught us, I was rookie of the year"** — a *memory*, not a checklist they cleared. So the Academy must deliver, above all, **belonging** (need #2) and **orientation** (need #1) — capability is almost a side-effect.

The hard rule that keeps it player-driven: **the Academy is content *for* players to run, not content the server runs.** Staff and senior players are the teachers; the plugin only keeps the register and validates the milestones. (The one exception — the self-paced safety net of §3.9 — exists precisely so the institution survives the hours when no teacher is online.)

### 3.1 The first hour — orientation without quest markers

What a brand-new, freshly-whitelisted player should experience, with **no floating "GO HERE" markers** (those scream theme-park; we want a legible *place* instead):

1. **Creation (launcher / whitelist).** Name, clan, appearance, **age** (§7), starting affinity — set in the launcher during whitelist, so the *world* is never interrupted by menus. They read the rules & the "new shinobi" primer here too.
2. **Arrival.** Spawn at the **Academy reception** (or arrive *through the village gate* into the Academy quarter — the "you came to Konoha to become a ninja" framing). They are **auto-enrolled as an Académie student** on first spawn (no waiting for an instructor to type a command — onboarding must never block on another human).
3. **First contact — the reception desk.** A staffed desk or a **ShinobiCrowd NPC clerk** that, on click, hands the essentials: *"Bienvenue. La cour d'entraînement est par là. Le tableau d'affichage tient les cours et les annonces. Si tu cherches un maître, écris sur le tableau."* — orientation as **in-world signposting + the launcher primer**, not a quest log.
4. **The first lesson — tree-climbing.** They're nudged (by the clerk, a sign, or a visible class) to the **climbing trees**. They try to run up; they slip and fall (the chakra-control minigame); they retry; they make it — and **the world opens** (§2.2). That first successful wall-walk is the hook: *capability* arrives in the first ten minutes, earned, felt, not granted.
5. **Finding people.** The board's *"cherche senseï"* section (§1.7) and any live class are their bridge to other players. The orientation's real goal is **handing them off to humans** — the Academy is the matchmaker.

**Three onboarding-spawn models to confront:** **(a)** spawn *inside* the Academy (instant context, ▶ recommended); **(b)** spawn at the *gate* and walk in (more cinematic arrival, slightly more "lost"); **(c)** a brief *launcher-side* "character intro" then spawn — keep it to lore, not mechanics.

### 3.2 The Academy as a place

Author the **Academy quarter** as a real campus, so self-study and classes have a home (all of these are the lesson stations ShinobiLearning specs — here they're *placed and dressed*):

- **The classroom** (lectern + benches) — theory lessons, the place a class *gathers*; doubles as a hangout and a graduation hall.
- **The training yard** — sparring posts (taijutsu), the kunai/shuriken target range (bukijutsu).
- **The climbing grove** — the great trees for tree-walking; a **cliff** for the advanced climb.
- **The water pool / stream** — water-walking.
- **The quiet garden** — meditation / leaf-balancing / chakra-paper nature test (§4).
- **The board & reception** — the social front door (§1.4, §1.7).
- **The Memorial Stone** nearby — for the sombre, canon-true note (fallen ninja; ties §7 permadeath/legacy).

**🔨 In Minecraft:** these are the `LearningShelfManager` / station interactables already designed, placed in a built quarter. The clerk is a ShinobiCrowd NPC with the §8 clickable hook. No new tech — **dressing existing systems into a believable campus.**

### 3.3 How "school" works — the governance models

The central rules question. Four models, then a recommendation:

| Model | How students progress | Pros | Cons |
|---|---|---|---|
| **A — Scheduled cohort** ("real school") | enroll → wait for an intake → classes as a *year group* → graduate together | strong cohort bonds, dramatic ceremonies, authentic | a newcomer may **wait** for an intake — bad for instant onboarding |
| **B — Rolling self-paced** ("open enrollment") | enroll anytime → clear stations at your own pace → graduate when criteria met | instant onboarding, solo-friendly, always available | weak bonds, can feel like a **checklist grind** |
| **C — Mentor-apprentice** | a senior shepherds each newcomer through | instant 1:1 belonging, very Naruto (an Iruka per student) | needs enough seniors; quality varies |
| **D — Hybrid** ▶ | self-paced stations as the **always-on backbone**; scheduled instructor **classes** as the social, faster, richer layer; optional **mentor** pairing; **promotions** (graduating classes) batch the ceremonies | best of all — never stuck, but classes & ceremonies create the bonds | most to build (but mostly *rules*, not code) |

**▶ Recommendation — Model D, with a clear division of labour:**

- **Self-paced stations = the safety net.** A player at 3 a.m. with no instructor online can *always* progress (clear the tree-walk minigame solo, it auto-validates). No newcomer is ever blocked on another human.
- **Instructor classes = the soul.** A live class is **faster** (sensei-presence mastery bonus, from the Learning doc), **richer** (RP, a real teacher), grants **bonus XP/points**, and is where the cohort forms. We make classes *more rewarding than grinding alone*, so the social path is the attractive one — without making the solo path impossible.
- **Mentor pairing = the bond.** A senior can "adopt" a student (the §1.7 board), giving the Iruka/Kakashi relationship to those who want it.
- **Promotions = the memory.** Whoever is ready graduates *together* in a batched ceremony (§3.6), stamped with a **promotion name** (*"Promotion de l'Été 3"*) — instant shared identity even on the rolling model.

### 3.4 Running a class — the instructor's tools & incentives

The framework exists (register attendees → XP + a village notice). The design work is **making instructors *want* to run classes**:

- **The tools (command-light, staff/instructor-side):** *open a class* at a station → it **posts to the board** (§1.4) and pings interested players (launcher) → students who attend are **registered** → the instructor **demonstrates** (a real cast that gives comprehension, Learning §4) and **validates** lessons for the group → closing the class banks everyone's XP and **the instructor's teaching prestige**.
- **The incentives (the retention engine):** **teaching prestige** (the "Legendary Sensei" track), renown when your students graduate/pass exams, possibly a **ryō stipend** per class taught (§5 economy — the open question of paying teachers; ▶ I'd pay them, so teaching is a viable *living*, a slice-of-life career for a retired veteran). Teaching should be a **legitimate way to play the game**, not a chore — that's how you guarantee newcomers always have teachers.
- **Scheduling.** Classes are announced ahead (board + launcher event) so they *gather a crowd*; a recurring **timetable** (a launcher calendar: "Taijutsu basics, Tue 8pm") turns the Academy into a place with a *rhythm* (ties §8's weekly loop and §6's events).

**📍 Surface:** in-world (the class happens at stations) + launcher (timetable, signups, prestige). **🔗 Hooks:** Teaching prestige, §1.4 board, §5 economy, the sensei-presence bonus.

### 3.5 The curriculum as experience — keep it short, make it *feel*

The Academy is an **onramp, not a 20-hour slog.** Keep the curriculum to a tight, iconic set (the Learning doc's list is right), gradable in a **couple of sessions**, every lesson a skill-expressive minigame with **partial-progress-on-failure** and **session diminishing returns** (both already designed — they're what stop it being a grind):

- **Chakra control** — tree-walk → water-walk → leaf-balance. *(The world-opener, §2.2 — front-load it; it's the most rewarding.)*
- **The Academy Three** — Henge, Kawarimi, Bunshin (the iconic basics; Henge bridges to §Sense).
- **Weapon basics** — kunai/shuriken at the range.
- **Taijutsu basics** — the sparring posts.
- *(Optional theory beat)* — a **chakra-paper nature reveal** (§4) as a memorable ceremony, not a stat.

The pedagogy that keeps it fun: **the first lesson is the best one** (tree-walking, immediate payoff); failure is *funny and forgiving* (you fall in the water, you try again); and a live teacher always beats the grind. Resist adding lessons — every extra station is a tax on the new player's patience.

### 3.6 Graduation — criteria, exam & the ceremony

The **rite of passage** — the single most important set-piece in the new-player arc.

- **Criteria.** Curriculum complete + **pass the graduation exam**. The exam = **demonstrate the Academy Three + a chakra-control check** (canon: the Bunshin was Naruto's wall — keep that drama; let a struggling student have a *moment*).
- **Exam formats to confront:** **(a)** *instructor/GM-witnessed practical* — you perform for a teacher who judges (best RP, needs a human, ▶ recommended for the **ceremony** cohort); **(b)** *self-paced practical station* — a final "exam" interactable that checks your learned-state + a timed control test (the safety net, so the soloer graduates too); **(c)** *written + practical* — a launcher quiz (lore) gating the practical (adds a "study" beat; optional flavour). Recommendation: **(b) as the floor, (a) as the ceremony** — you *can* pass solo, but the celebrated graduations are witnessed.
- **The ceremony (the payoff).** A batched event: the **promotion assembles** in the classroom/yard, an instructor or the **Hokage character presides**, **headbands are awarded** (the forehead protector item, village colour — §7 cosmetic), a **team photo** moment, and **squads are announced** (the Jōnin-sensei take their genin — Team 7 forming, live). GM-amplifiable into a server event. *This scene sells the entire server to a new player watching their first one.*
- **Rookie of the Year / Top Kunoichi.** Canon honours for the top graduate(s) of a promotion — a coveted, visible **title** (launcher + a tab tag), earned by exam performance. Instant status and rivalry fuel.

**🔨 In Minecraft:** graduation flips ACADEMY→GENIN, grants skill points + the Academy Three (already coded), spawns the headband item/cosmetic; the ceremony is a GM tool (gather + a styled broadcast + a batch-graduate command) plus the auto-batch for soloers. The promotion id is a tag in `AcademyData`. **🔗 Hooks:** Rank, ShinobiLearning graduate flow, §7 headband cosmetic, squad formation.

### 3.7 Academy social life — where the bonds are made

This is the retention gold, and it's almost free — it's *rules and framing*, not code:

- **Promotions (graduating classes)** — a shared identity stamped at graduation; *"Promotion de l'Été"* alumni recognise each other for life. Track it; surface it on the launcher profile.
- **Rivalries & friendships** — the sparring posts *manufacture* rivalries (your first spar partner); the Rookie-of-the-Year race manufactures status. Lean in: a **class leaderboard** (control times, spar wins) during the school phase — competitive, canon (Sasuke vs. Naruto), and a reason to keep showing up.
- **The classroom as a third place** — even non-students gather there; alumni visit to teach; it's a low-stakes hangout (ties §6). A village needs places people *loiter*; the Academy yard is the first one.
- **Class cohort comms** — a (temporary, scoped) cohort channel during the school phase (§1.3 pattern) so classmates coordinate study — closes at graduation, leaving only the memory and the contact list.

### 3.8 Failure, dropping out & the civilian path

Not everyone becomes a ninja — and **that must be a real, respected choice**, or the slice-of-life game (§6) has no citizens:

- **Failing the exam** — retake freely (partial progress kept); on an RP server, generosity over canon's harshness. A struggling student is a *story* (the late bloomer), not a dead end.
- **Dropping out → civilian** — a player can **leave the Academy** and take the **civilian path**: a shopkeeper, medic-civilian, merchant, farmer, artisan (§6 professions). They keep a full game with no combat. Konoha needs bakers and blacksmiths; the Academy is a *door*, not a *gate*.
- **The washout-with-honour** — even a non-graduate can serve (gate guard, hospital orderly, Academy assistant) — civilian roles that still touch the ninja world. Belonging without a headband.

This is what makes the world feel like a *society* rather than a combat lobby: the Academy sorts players into **shinobi** and **civilians**, and both are first-class.

### 3.9 Rules & anti-abuse

- **Who may teach:** instructors (a staff-granted role) + Chūnin+ for the squad/teaching gates (already in the perms). Keep validation/graduation **instructor-gated** so a player can't self-promote — but keep **lesson progress** self-serve so they're never blocked.
- **The no-instructor safety net:** the self-paced stations + the self-paced exam station mean the Academy **runs 24/7** even with zero staff online. Critical for a global playerbase.
- **Anti-grind:** short curriculum, partial-progress-on-fail, session diminishing returns, and the social layer being strictly better than soloing. The Academy should take *sessions, not weeks*.
- **Anti-zerg:** graduation is a real check (learned-state + exam), so no one bulk-promotes alts into genin.

### 3.10 Build order (Academy)

1. **Auto-enroll on first spawn + the reception clerk + first-lesson nudge** — the orientation flow (the make-or-break for retention).
2. **Place the campus** — dress the stations into the Academy quarter (build + station hooks).
3. **The self-paced exam station** — so soloers can graduate (the safety net).
4. **The class framework polish** — board posting, signups, the sensei-presence bonus, teaching prestige + stipend.
5. **The ceremony tools + promotions + Rookie-of-the-Year** — the set-piece and the social identity.
6. **The civilian/dropout path** — wire to §6 professions.

> **The Academy moment that proves it:** eight players who met as strangers this week stand in the yard at dusk; Iruka-sensei (a veteran player) ties a Leaf headband on each; the Hokage announces the squads; someone is named Rookie of the Year and someone else swears to beat them next time — **and not one line of it was scripted by the server.**

# Part 4 — Learning the first abilities & jutsu

*The parchemin three-layer gate (acquire → learn → use), the learning minigames, the Academy Three and per-jutsu mastery already exist in design. This part is about the **first** of everything — the emotional arc from "I can feel my chakra" to "I just threw my first fireball" — and how to make that arc feel like a **personal story you pulled toward**, not a skill tree you filled in.*

### 4.0 Principle — jutsu are *pulled*, not *pushed*; fiction first

The deadliest thing we could do to a Naruto RP server is turn jutsu into an RPG skill tree — a grid of nodes with a "LEARN (Lv. 8)" button. That makes power a *menu*, and the whole brand dies. The rule:

> **The game never offers you a technique. You go and get it** — because your character *wants* it, for a reason you can speak in-character. The systems make the *getting* legible and rewarding; they never dangle the *next node*.

Every "first" below obeys this. You don't unlock the fireball; you discover you have a fire nature, you decide you want to throw fire, and you go find someone or something that can teach you. The mechanics serve that pull.

### 4.1 The emotional arc of the first techniques

Design the opening hours as a deliberate emotional sequence — each beat a distinct *feeling*:

| Beat | The feeling | The technique | Where |
|---|---|---|---|
| 1. **Feel your chakra** | *"I have power inside me."* | tree-walking / leaf-balance (control) | Academy grove (§3) |
| 2. **Your first techniques** | *"I can DO things."* | the **Academy Three** — Henge, Kawarimi, Bunshin | Academy (§3) |
| 3. **Discover who you are** | *"This is my element."* | the **chakra-paper nature reveal** | a ceremony (§4.2) |
| 4. **Your first jutsu** | *"I threw fire."* | one **basic elemental** of your nature | the Library / a mentor (§4.3) |
| 5. **Growth begins** | *"I'm getting better at this."* | mastery on that jutsu | the dummies (§4.7) |

The arc moves from **internal** (feel chakra) → **capable** (do the basics) → **identity** (your nature) → **expression** (your jutsu) → **mastery** (your growth). Hit these five and a new player is *bonded* to their character.

### 4.2 The chakra-paper nature reveal — the ceremony

The single most evocable "discover yourself" moment in Naruto, and we should make it a **scene**, not a stat assignment:

- **What it is.** You channel chakra into a slip of special **chakra paper**; it reacts to your nature — **crinkles** (Raiton/lightning), **ignites & burns to ash** (Katon/fire), **splits in two** (Fūton/wind), **crumbles to dirt** (Doton/earth), **dampens & wrinkles** (Suiton/water). A genuinely magical reveal of *who your character is*.
- **When (two models):** **(a)** *at the Academy*, as a late lesson — every graduate leaves **knowing their primary nature** and thus their direction (▶ recommended: direction is a gift to a new player); **(b)** *as a genin*, from your Jōnin-sensei (canon-true, delayed gratification, a squad bonding scene). Recommendation: reveal the **primary** nature at the Academy (so no one is rudderless), and let **additional** natures (the multi-nature system) be discovered later, with a sensei, as a reward — best of both.
- **The social framing.** Ideally an **instructor or mentor presides** ("channel your chakra into the paper… let's see"). Even self-served (the safety net), make it a *moment* — particles, a held breath, a styled reveal line, a launcher-profile stamp.

**🔨 In Minecraft:** a **chakra-paper item**; right-click channels (a short BossBar, reusing the incantation pattern) → reads `character.natures` (already on the fiche) → plays the matching **particle + sound** reaction and a styled message (*"Le papier se froisse — ta nature est la **Foudre**."*) → sets a `natureRevealed` flag and surfaces it on the sheet/launcher. If natures are set at creation, this *reveals* them; if rolled, this is where they're *rolled*. Pure Bukkit + the existing channel/BossBar. **🔗 Hooks:** `character.natures`, the BossBar incantation, §3 ceremony, the launcher profile.

### 4.3 The first jutsu — candidates & the "guaranteed first technique"

After the Academy Three, a genin needs a **first real jutsu of their own** — and *which* one is a chance for early, meaningful expression.

**Candidate "first jutsu" by nature** (basic, cheap, iconic — the E/D-rank starters):

- **Katon** — a small ember/breath (*Katon: petite flamme*); **Suiton** — a water jet/splash; **Fūton** — a wind palm/gust; **Doton** — a small earth wall (*the* defensive starter); **Raiton** — a static jolt. Plus the universal non-elemental options: a **basic taijutsu form** (0 chakra, for the fist-fighter), a **bukijutsu** form (for the weapon user), or a tool technique (**kunai/shuriken volley**).

**Models for *how* they get it:**

- **A — Granted at graduation.** Everyone leaves with a starter jutsu. *Trade-off:* guaranteed, but "given" — slightly cheapens it.
- **B — Free choice at the Library.** Every graduate gets **one token** to claim **one basic scroll of their revealed nature** (or a basic physical art) from the village **Library dispenser** — *they choose their first jutsu.* ▶ **Recommended.** It's **guaranteed** (no one stuck), **expressive** (you chose fire-breath over earth-wall — that's *character*), and it still runs through the **real parchemin learning gate** (you claim the scroll, then *learn* it — a first taste of the multi-attempt minigame, with the safety of the right nature so it won't hard-fail).
- **C — Seek it in the world.** Nothing granted; your first jutsu is the first scroll you find/buy/are-taught. *Trade-off:* most player-driven and Naruto-true, but a passive newcomer can stall. Best layered *on top of* B (B gives the floor; C is everything after).

**▶ Recommendation: B as the guaranteed floor, C as the open ceiling.** Leave the Academy with *one chosen jutsu of your nature*; pull everything else from the world and your mentors.

### 4.4 How first-learning should *feel*

- **Earned, not granted.** Even the Academy Three are *learned* (the minigame), and the first elemental runs the scroll gate. A handed-over jutsu is worthless; a *learned* one is yours.
- **A little hard (forgiving but real).** The multi-attempt learn (failure keeps the scroll — *hope*, never loss) means your first jutsu is a small **triumph**. Keep Bunshin's canonical difficulty as a *feature* — the student who finally lands it has a story.
- **Diegetic.** You learn by **doing** — weaving the mudra (MUDRA minigame), reps (PUSHUP), following a form (SUIVI), reading a scroll, or watching a sensei demonstrate. **Never** by clicking a node. The *verb* of learning is physical.
- **Social, when you want it.** A mentor's demonstration grants comprehension and a guided session multiplies mastery gain (Learning §4). The fastest path to your first jutsu is *another player* — which is exactly the bond we want to manufacture.

### 4.5 The onboarding-path models (how a player's kit grows)

| Model | How the kit grows past the Academy | Pros | Cons |
|---|---|---|---|
| **A — Linear** | the curriculum hands over a fixed starter set | no one stuck, predictable | low discovery, "given," same for everyone |
| **B — Sandbox** | find/buy/learn everything from the world | player-driven, **each character unique**, scarcity = value | a passive player may flounder |
| **C — Mentor-led** | your sensei's arts shape your kit | very Naruto, social, guided | needs an active sensei |
| **D — Hybrid** ▶ | Academy guarantees the floor (Three + nature + **one chosen jutsu**); past that it's **sandbox + mentor** | guaranteed first taste, then open & personal | — |

**▶ Recommendation — D.** The Academy delivers the *guaranteed* first taste so no newcomer is ever rudderless; everything after is **pulled from the world and your teachers**, so every character's known-set becomes a **fingerprint** (§7 expression). There is no "correct" build order — one genin chases medical ninjutsu, another lives on the sparring posts, another hoards genjutsu — and that divergence *is* the RP.

### 4.6 Avoiding the RPG-skill-tree feel — concrete guards

- **The Codex is a *library*, not a checklist.** The encyclopedia (you already have `EncyclopediaBook`) shows what *exists* in the world, whether you hold its scroll, its lore and where it's found — framed as **scholarship and rumour**, not a grid of locked nodes with progress bars taunting you. You browse it like a curious student, not like a talent planner.
- **Pull, never push.** No "you can now learn X" pop-ups, no "next recommended technique." The game is *silent* about what you should learn next; your *character's wants* fill that silence.
- **Scarcity over levels.** Access is gated by **scrolls, natures and mentors** (fiction), not by a level number. You don't "unlock tier 3" — you *find the scroll* and *have the nature*.
- **Mastery is private growth, not a public bar to fill.** Mastery rises through use; the HUD shows your current technique's state, but there's no global "23% to next unlock" dashboard nagging you toward completion.
- **The known-set is a fingerprint.** Because the path is pulled, no two veterans have the same techniques — the opposite of an MMO where everyone of a class is identical. *This is the anti-skill-tree, stated positively.*

### 4.7 The first-jutsu economy — it must be *usable*, and then it *grows*

- **Affordable on day one.** A genin's first elemental is a **cheap E/D-rank** — castable *without* overdraw on a fresh chakra pool. The chakra economy is for *big* jutsu; the **starter must just work**, or the new player's first cast is a humiliating collapse. (Set basic-starter costs well under a fresh pool.)
- **Mastery begins immediately.** Practising it at the **training dummies** (already in Core) lowers its cost and cooldown (the 0→90% efficiency curve) — so within their first sessions the player *feels themselves getting better* at their chosen jutsu. That visible, earned improvement on a technique *they chose* is the hook that turns a new player into a regular.
- **The first overdraw is a lesson, not a wall.** The first time they try something too big (a borrowed C-rank) and stagger into exhaustion, the economy *teaches* the game's core truth — power is real, and it costs — as a dramatic scene, not an error message.

### 4.8 Build order (first abilities & jutsu)

1. **The guaranteed first taste** — graduation grants the Academy Three (done) + a **nature reveal** + a **one-token Library claim** of a basic jutsu of that nature.
2. **The chakra-paper ceremony** — the reveal item + reaction (cheap, huge emotional payoff).
3. **Affordable starters** — author a basic, cheap, *usable* starter jutsu per nature + the universal physical/tool starters.
4. **Mastery-on-the-dummy made visible** — wire the 0–90% efficiency consumption so practice visibly pays (this is the "mastery consumers" backlog item — high payoff).
5. **The Codex-as-library reframe** + **sandbox/mentor acquisition** — scrolls in the world, mentors who teach, each path unique.

> **The first-jutsu moment that proves it:** a week-old genin stands at a training dummy at the edge of the grounds; the chakra paper told them they were *fire*; they chose the ember scroll from the Library and spent two evenings failing the hand-seals; tonight the seals *land*, a gout of flame scorches the post, and a passing chūnin says *"pas mal, gamin."* **They chose this. They earned it. It's theirs.**

# Part 5 — The first mission & the mission framework

*You framed this precisely: a system that helps **high-rank ninja frame and manage missions for younger ninja** — not an auto-quest generator. So the mission framework is a **senior player's authoring-and-adjudication tool** with a state-tracker attached. The framework keeps the register and pays the reward; **a human writes the mission and judges the outcome.** This is the purest "tools, not tracks" system in the document — and the one that delivers the new player's need #4, **purpose.***

### 5.0 Principle — a spectrum from chore to epic, human-in-the-loop scaling with stakes

A mission needs an objective and a completion condition. If the *server* decides "you caught the cat, +50 XP," the framework is playing the scene — a quest. If a *Jōnin* decides "well done, mission accomplished," a human authored and judged it — a tool. We want the second, but it can't require a senior to be awake 24/7. The resolution is a **spectrum**, with automation high at the bottom (humble chores) and humans fully in control at the top (real missions):

```
  AUTOMATION ▲                                   ▼ HUMAN-IN-THE-LOOP
  ┌───────────────┬─────────────────────┬──────────────────────────┐
  │ Standing board │ Template missions   │ Fully-authored missions  │
  │ (D-rank chores)│ (senior instantiates│ (GM/Jōnin writes bespoke)│
  │ auto-verified, │  + light tracking,  │ human briefs & judges,   │
  │ humble reward  │  senior signs off)  │ framework only tracks    │
  └───────────────┴─────────────────────┴──────────────────────────┘
      always-on            the bread & butter        the prestige tier
      (the safety net)     (most missions)           (the Land of Waves)
```

The framework **never invents stakes**. Auto-tracking exists only to spare a senior from babysitting a cat-chase; the *meaning* of every mission above the chore tier is authored and adjudicated by a person.

### 5.1 The mission lifecycle (the state machine the framework manages)

Six states. The framework owns the *bookkeeping*; humans own the *content* at every step:

1. **Author / Post.** A senior creates a mission — *title, rank (D–S), brief (the IC story), objective(s), destination, reward, oversight, deadline* — or it's a standing-board chore. **(Human authors; or the board holds pre-written chores.)**
2. **Assign / Accept.** Assigned to a squad, or picked up from the board at the **Mission Office**. A Jōnin-sensei takes a mission *for* their genin. **(Human matches mission to ninja.)**
3. **Brief.** The issuer briefs the squad — an RP scene at the desk; the brief text delivered in-world/launcher; the squad **comm-seal opens** (§1.3) and the squad is **deployed** to the destination (§2.6). **(Human sets the scene.)**
4. **Execute.** The squad does the thing. *Optional* light tracking (reach the region / catch the entity / deliver the item / survive the timer / escort the NPC). **(Players play; tracking is a convenience, never the story.)**
5. **Report.** A debrief at the desk, a written report Missive, or a self-report. **(Human recounts.)**
6. **Adjudicate / Reward.** The issuer (or auto, for chores) judges *success / partial / failure*, and the framework pays out (ryō + the blend) and credits the sensei's teaching prestige. **(Human judges; framework pays.)**

### 5.2 Authoring & adjudication models

| Model | Who authors | Who judges | Best for | Trade-off |
|---|---|---|---|---|
| **A — Fully authored** | a senior/GM writes it bespoke | the human signs off | the prestige missions, story arcs | needs an active senior to author *and* judge |
| **B — Template-assisted** | senior instantiates a template (target/place/reward) | senior signs off (light tracking assists) | the everyday squad mission | templates risk feeling quest-y if over-automated |
| **C — Standing board** | pre-written chores sit on a board | auto-verified, humble reward | the always-available solo D-rank | must stay low-reward & flavourful or it's a grind |
| **D — Hybrid** ▶ | all three, by stakes | automation low→high with rank | the whole game | most to build |

**▶ Recommendation — D, the spectrum:**
- **Standing board** = the **safety net** (like the Academy's self-paced layer): a genin at 3 a.m. with no sensei online can always grab a menial chore for pocket ryō. Kept deliberately **humble** (low pay, chore-flavoured) so it never competes with authored missions.
- **Template missions** = the **bread and butter**: a sensei instantiates "escort," "catch," "deliver," "patrol," "gather" for their squad in two clicks; light tracking helps; the **sensei still briefs and signs off**.
- **Fully-authored** = the **prestige tier**: the C-rank that becomes an A-rank, judged entirely by the human who wrote it.

### 5.3 The framing tools for seniors — the heart of the system

This is what you asked for: tools that **help a high-rank ninja frame and manage missions for juniors.** A senior gets:

- **The mission-desk authoring GUI** — create from a **template** or **blank**; set rank, objectives, **reward** (within rank-appropriate bounds the framework suggests, so juniors aren't over-paid), deadline, and **oversight mode** (below); assign to a **squad** or post to the **board**.
- **Oversight modes (the key flexibility):**
  - **Hands-on (the canon model)** — the sensei *leads* the squad on the mission (Team 7 with Kakashi). Best RP; needs the senior present for the op.
  - **Post-and-judge** — the senior *sets* the mission and *adjudicates the report* after, without shadowing the whole op. Respects senior availability while keeping a human in the loop.
  - **Delegated** — a Chūnin+ proctor adjudicates on the issuer's behalf. Scales oversight.
- **The squad mission log** — a sensei tracks each genin's active missions, history, grades, and rank-progress at a glance (launcher) — *managing* juniors, not just assigning them. This is the "manage missions for younger ninja" verb made concrete.
- **Reward levers (GM-amplify):** a senior can attach a **rare scroll**, **bonus skill points**, or a **rank-progress credit** to a mission to make a moment matter — the Bible's "GM is the engine" dial, in junior hands.
- **Difficulty & danger dials** — set a mission's real risk (a "C-rank" that the GM knows is an ambush), enabling the canonical *mission-goes-wrong* drama under human control.

### 5.4 The first mission — the new genin's D-rank squad montage

The new genin's first mission should be **humble, a little funny, social, and led** — the Team 7 chore montage, not a dungeon:

- **Led by their Jōnin-sensei**, taken from the desk *for* the squad — so the first mission is also the **first time the squad works as a unit** (the bond, again).
- **A menial D-rank** — catch Tora the cat, weed a garden, walk the dogs, help a shopkeeper. Low stakes, *high* social: the comedy of three genin chasing a furious cat across the rooftops is *the* iconic Naruto beat, and it teaches the mission loop (desk → brief → do → report → reward) with zero danger.
- **The teaching payload.** The sensei uses it to teach *teamwork and the ropes* — exactly what a D-rank is *for* in canon. The framework just tracks "cat caught" and pays the first ryō; the **lesson is the sensei's**.
- **The first pay.** Their first **ryō** (§6 economy) — modest, but *theirs*, earned as a working ninja. The first coins fund their first ramen, their first new kunai, their first scroll. **This is where §5 hands off to §6 and the economy loop closes.**

### 5.5 Mission catalogue — many seeds to confront

**D-rank (chores — the genin grind; auto-trackable, humble reward, slice-of-life-adjacent):**

- Catch **Tora** the runaway cat (a real fleeing, catchable NPC — the classic).
- Tend the Hokage's / a civilian's **garden**; harvest a farm's crops.
- Walk the **Inuzuka dogs** / pet-sit a summon.
- **Deliver** groceries, mail, or a package across the village.
- **Repaint a fence**, repair a roof, clear storm debris (build/interact).
- **Babysit** / escort a child to the Academy.
- **Catch fish** for Ichiraku; **gather herbs** for the hospital; **forage** mushrooms.
- **Clean** the training grounds; reset the kunai range.
- **Gate-watch** or **market-stall guard** shift (a timed presence).
- Find a **lost item** / lost pet for a villager.
- **Festival setup** — hang lanterns, build stalls (ties §6 events).

**C-rank (the first real danger — authored, human-judged, often the "first mission gone wrong"):**

- **Escort** a merchant / bridge-builder to a Land-of-Fire town (the Land of Waves setup).
- **Guard** a caravan on the border road; **protect** a VIP at an event.
- **Deliver** a *sensitive* message (ties §1 interception — the letter can be stolen).
- **Investigate** bandit activity / a disturbance at a Fire-country village.
- **Clear** a beast den or a haunted ruin (PvE; a scroll-cache reward, §Learning).

**B/A/S-rank (prestige & staff-driven):** track a **missing-nin** (Bingo Book, §Sense), defend the village, infiltrate, retrieve a forbidden scroll (the heist, §Sense) — the authored epics, gated by GM, judged by humans.

### 5.6 Rewards & the blend

Missions are a primary feeder of the Bible's progression **blend** — so every mission grows the character in several currencies at once:

| Reward | Feeds | Scales with |
|---|---|---|
| **Ryō (money)** | the §6 economy (food, gear, housing, scrolls) | rank + grade |
| **Skill points** | §Core skills/rolls ("mission success" is a named source) | rank + grade |
| **Rank progress** | eligibility for the Chūnin Exam (missions-completed is canonical) | count + difficulty |
| **Rare scrolls** | §Learning (missions are a named scroll source) | rank, rarity, GM seed |
| **Renown / record** | promotions, Bingo Book reputation | deeds |
| **Teaching prestige** (to the sensei) | §3 retention loop — veterans rewarded for leading juniors | students led & graded |

The crucial tuning: **the standing board pays pocket change**; **authored missions pay real progression.** This steers players toward the *human-authored, social* missions without forbidding the solo chore — the same "social path is better, solo path always available" shape as the Academy.

### 5.7 Completion & adjudication — the verification spectrum

- **Auto (board chores).** Light objective tracking (caught the entity / delivered the item / reached the region / survived the timer) → auto-complete + humble payout. The only fully-automated tier, deliberately low-stakes.
- **Sensei / issuer sign-off (template & authored).** The human judges **success / partial / failure** — optionally **graded** (a D-rank done with flair earns a touch more; partial success pays partial, echoing the §Core degrees-of-success philosophy) — with the **report** as the record. The framework pays per the verdict.
- **GM adjudication (epics).** Staff judge bespoke missions, attach special rewards, and author consequences.
- **Honour + oversight.** On a serious-RP server players are trusted to report honestly, and the **issuer's sign-off** is the check. No invasive surveillance — just a senior confirming the story, the same way the Academy instructor confirms a lesson.

### 5.8 Surface — in-world vs launcher (balanced, per-feature)

| Piece | Surface | Why |
|---|---|---|
| **Mission Office / desk** (issue, brief, report) | **in-world** | the canonical Hokage-tower scene; briefing & debrief are RP moments |
| **Mission board** (browse available) | **both** — physical anchor (§1.4) + launcher mirror | walk past it *or* check it from bed |
| **Authoring GUI** (draft a mission) | **launcher** (+ a quick in-world desk path) | writing a brief is comfier out-of-game |
| **Squad mission log / history** | **launcher** | a senior *manages* juniors at a glance |
| **Active-mission HUD** (objective, timer) | **in-world** | the CooldownHud `HudSection` — a "mission" row |

### 5.9 In Minecraft

- A **Mission** is a data object (`missions.yml` / DB): `id, title, rank, brief, objectives[], destination, reward, issuer, assignee(squad), state, oversight, deadline`.
- The **Mission Office desk** = an interactable (a ShinobiCrowd NPC clerk or a marked block) opening **role-aware GUIs** (issue/accept/report) — the `CatalogueGui`/paginated pattern.
- **Optional objective trackers** are small, composable Bukkit listeners keyed to an objective type: *reach-region* (a coord radius / region check), *catch-entity* (a tagged fleeing mob — **Tora** is a named, skittish cat with flee-AI), *deliver-item* (a tagged item handed to a target NPC/region), *survive-timer*, *escort* (a fragile NPC must reach a destination). Each is independent and **omittable** — an authored mission can have *no* tracker and rely on sign-off.
- **Rewards** call Core (ryō wallet, skill points, rank progress) and Learning (scroll grants); **comm-seal** (§1.3) auto-opens on brief; **deployment** (§2.6) fires on start; the **HUD** shows the active-mission row.
- The launcher reads/writes the same mission store over the bridge (board mirror, authoring, logs).
- **No quest engine, no scripting language** — it's a data object, a desk GUI, a handful of optional listeners, and a reward call. The intelligence lives in the *senior*, not the code.

### 5.10 Build order (missions)

1. **The Mission object + the desk GUI** (issue → accept → report → sign-off → reward) + **ryō wallet** in Core. *(The economy backbone several systems lean on — do it here.)*
2. **The standing board** (humble auto-verified D-rank chores) — the always-on safety net; ship **Tora** as the flagship first mission.
3. **Template missions** (escort / catch / deliver / patrol / gather) with optional light trackers + sensei sign-off.
4. **Oversight modes + the squad mission log** — the senior's management tools.
5. **Reward depth** — scroll seeds, rank-progress credit, teaching prestige; partial/graded payouts.
6. **Authored-epic tooling + Bingo Book / missing-nin hooks** (ties §Sense).

> **The first-mission moment that proves it:** a Jōnin takes their three new genin to the desk, accepts *"Capturer Tora"*, and for twenty minutes the squad chases a furious cat across the market rooftops while their sensei watches, laughing; they corner it by the springs, report back, split their first 500 ryō three ways — **and spend it on ramen together that same night.** The server wrote none of it. It just held the cat and paid the coins.

# Part 6 — Slice of life

*You asked for the most ideas here, and rightly — **this is the half of the game that keeps people online.** Combat is the spike; slice-of-life is the heartbeat. A FiveM city isn't fun because of the shootouts; it's fun because there's a diner to argue in, a job to clock into, a apartment to show off, and a festival on Friday. This part is a deep idea menu for the **life of Konoha** when no one is throwing a kunai. It's long; treat it as a buffet to pick from.*

### 6.0 Principle — venues & verbs, not reward grinds

Every slice-of-life feature is judged on one test, and it is *not* "does it give XP":

> **Does it create a *reason for players to gather* and a *thing for them to do together* — and does it stay fun even though it gives no power?**

So the design rules for this whole part:

- **Money, never power.** Slice-of-life pays in **ryō**, **reputation**, **cosmetics**, and **belonging** — *never* in combat strength. A master chef is not a stronger fighter. This keeps life optional (§0.3) and keeps PvP balanced on the chakra economy alone.
- **Light mechanics, heavy meaning.** The mechanic is a thin excuse for the scene. Fishing is three clicks; *fishing with a friend at dawn* is the point. Resist deep crafting trees and profession XP ladders — they turn play into grind and pull focus from the RP.
- **Venues are the real feature.** Half of these ideas are just **a good place to be** — Ichiraku, the onsen, the bar, the festival. Build the *places*; the RP fills them.
- **It's the ryō sink.** §5 mints ryō; §6 spends it (food, gear, housing, entertainment, scrolls). Without this half, money has no meaning and missions have no point. **Slice-of-life closes the economy loop** (§8).

### 6.1 The economy in one breath (so the rest makes sense)

A single, simple **ryō wallet** on the character (introduced in §5) is the bloodstream:

- **Earned:** missions (§5), running a shop/profession (§6.3), gathering & selling (§6.4), teaching (§3), odd-job shifts (§6.13), gambling wins (§6.6).
- **Spent:** food (§6.2), gear & consumables (§6.5), **scrolls** (§Learning — the big one), housing & furniture (§6.9), cosmetics & fashion (§7), entertainment (§6.6), travel (§2.6).
- **Models:** a pure player-to-player economy (most immersive, needs population) vs. NPC shops as price anchors (stabler, ▶ recommended hybrid — NPC vendors set a floor/ceiling, players undercut/specialise). Keep inflation in check with **sinks** (housing rent, consumables, scroll costs) — which is exactly what §6 provides.

**🔨 In Minecraft:** a `long ryo` on the `ShinobiCharacter` + a Core wallet API + a transaction log; physical coin items optional (a "liasse de ryō" for hand-to-hand payment RP). Everything below reads/writes this one wallet.

### 6.2 Food & the third places — eating and bathing as the meeting ritual ⭐ ANCHOR

The most important slice-of-life category, because **food is where the village gathers.** Ichiraku isn't a buff station; it's *the booth where Naruto's whole life happened.* Build the venues; make eating **social, cheap, and characterful.**

| Venue | The fantasy | How it serves RP |
|---|---|---|
| **Ichiraku-style ramen stand** | the iconic counter; the regular's stool | the default "let's talk" spot; cramped seating *forces* proximity |
| **Dango & sweets shop** | tea and dango on a veranda | the genteel meetup; date spot |
| **Akimichi BBQ** | grill-it-yourself, big tables | the *squad after a mission* venue (group seating) |
| **Tea house** | quiet, tatami, refined | clan business, mentor talks, intrigue |
| **The izakaya / sake bar** | nightlife, loosened tongues | adult RP, gossip, the Jōnin haunt (§6.6) |
| **Street food row** | takoyaki, taiyaki, festival snacks | the market's pulse; impulse meetups |

- **The mechanic (deliberately thin):** buy a dish (ryō) → eat it → a **short, pleasant buff that is *social/flavour*, never power** (e.g., brief regen, a "well-fed" cosmetic glow, a tiny non-combat stamina comfort). Crucially, **the buff is an excuse, not a reason** — players come for the *company*, the food is the prop. A "ramen-of-the-day," cook's specials, and a **regular's tab** (your usual) add texture.
- **Player-run kitchens.** Any of these can be **run by a player chef** (§6.3) — they cook the dishes, set prices, host. A player-owned Ichiraku with a beloved owner is worth more to the server than any jutsu.
- **📍 Surface:** in-world (the stand, the stool, the menu GUI). **🔨 In Minecraft:** an interactable counter → a menu GUI → consume ryō → a short potion/cosmetic effect + a "tu savoures…" line; cooking ties to §6.3 recipes. **🔗 Hooks:** ryō wallet, §6.3 chef profession, §7 "well-fed" cosmetic.

### 6.3 Professions & crafting — the civilian "jobs" framework ⭐ ANCHOR

The FiveM-jobs analog, and the spine of slice-of-life *doing*. A character may adopt one or more **professions** — an **identity + a toolset + a place in the economy**, not an XP grind:

| Profession | The verb | Makes / does | Feeds |
|---|---|---|---|
| **Weaponsmith** | forge | kunai, shuriken, swords, repairs | gear economy, bukijutsu users |
| **Sealcrafter / calligrapher** | inscribe | **parchemins / scrolls**, seal tags, explosive notes | **§Learning (this is huge — players *make* scrolls)** |
| **Medic / pharmacist** | treat & brew | healing, antidotes, soldier pills, salves | the hospital, post-fight recovery (§6.11) |
| **Tailor / outfitter** | sew | clothing, flak jackets, cosmetics | §7 fashion, gear |
| **Chef / restaurateur** | cook | the §6.2 dishes; run a venue | the third places |
| **Farmer / rancher** | tend | crops, livestock, ingredients | the food supply chain (§6.4) |
| **Herbalist / forager** | gather | medicinal & cooking ingredients | medics, chefs |
| **Merchant / trader** | buy low/sell high | run a shop or caravan (§6.5) | the whole economy |
| **Carpenter / mason** | build | furniture, housing, repairs | §6.9 housing |
| **Artisan** (potter, fletcher, etc.) | craft | decor, tools, art (§6.8) | culture & trade |
| **Scholar / archivist** | research | lore, translation, maps | §6.11 Library, intrigue |

**Models for the profession system:**
- **A — Free-form (no system).** Players just RP a job using existing items/shops. *Trade-off:* zero dev, infinitely flexible, but no economic teeth or recipes.
- **B — Light recipe + station framework** ▶. A profession grants access to **stations** (a forge, a calligraphy desk, an apothecary bench, a loom) and **recipes** (ingredients → product, a short minigame/channel). No XP levels — **mastery is the player's actual skill and reputation**, not a stat. *Trade-off:* the sweet spot — real economic function, immersive crafting, no grind ladder.
- **C — Full RPG crafting (levels, skill trees, quality tiers).** *Trade-off:* deep but exactly the grind we're avoiding; it would *take over* RP. Avoid.

**▶ Recommendation — B.** A profession is a **role you step into** (claim it, maybe a license/registration for some — a medic is hospital-sanctioned, a sealcrafter guild-registered), with **stations and recipes** that let you *make real things the economy needs*. The **sealcrafter is the standout**: players crafting the scrolls that drive §Learning wires civilian crafting directly into the ninja progression loop — a non-combatant can be *essential* to the village's power without being powerful themselves. That's the dream of a living economy.

- **📍 Surface:** in-world stations (forge, desk, bench) + a launcher "guild/registry" for licenses & a market. **🔨 In Minecraft:** stations = interactables (the learning-shelf pattern) opening a recipe GUI; crafting = consume ingredients + a short channel/minigame (reuse the LearningMinigame & BossBar) → output item (with PDC quality/maker tags). Registration = a role flag on the character. **🔗 Hooks:** ryō, §Learning (scrolls), §6.11 hospital, §7 cosmetics, the station/minigame tech you already have.

### 6.4 Gathering & primary production — the supply chain ⭐ (fishing as anchor)

The bottom of the economy: where raw materials come from, and a set of **calm, meditative solo/duo activities** for downtime.

- **Fishing** ⭐ — the universal "chill" activity; a riverside or dock minigame; sell the catch to chefs/markets; **fishing contests** (§6.7). The single best low-effort, high-charm slice-of-life feature — ship it early.
- **Foraging** — herbs (medics), mushrooms & wild veg (chefs), rare flora (the Nara woods, the forest) — a reason to *explore the Land of Fire* (ties §2 travel).
- **Farming** — crop plots & livestock (a civilian living; supplies chefs); the Akimichi farms, rice paddies.
- **Hunting** — boar/deer in the forest (meat, hides for tailors); a riskier wilderness loop.
- **Beekeeping / specialty** (honey, silk, dye) — niche artisan supply for flavour.

**The chain in one line:** *forager/farmer/fisher → chef/medic/tailor → the village eats, heals, and dresses.* Even fully optional, this makes Konoha feel **provisioned by its people**, not a vending machine.

- **📍 Surface:** in-world (the activity) + market (selling). **🔨 In Minecraft:** fishing = an enhanced fishing minigame; foraging/farming/hunting = interact nodes / vanilla farming / tagged mobs → ingredient items feeding §6.3 recipes. **🔗 Hooks:** §6.3 professions, §6.2 food, ryō, §2 exploration.

### 6.5 Shops & commerce — the market that players run

- **Player-run shops** — claim/rent a storefront in the market; stock it (your crafted goods or resold wares); set prices; a **shopkeeper NPC or a chest-shop** sells while you're offline. The weapon shop, the scroll shop, the apothecary, the general store, the bookstore, the tea house — **owned and operated by players.**
- **Market stalls** — cheaper, temporary pitches for casual sellers (the foraged-herbs stall, the festival vendor).
- **The merchant caravan** — buy in Konoha, sell in a Fire-country town (or vice-versa) — a travelling-trader career that *uses* §2 travel and risks bandits (§5 escort missions to protect them — systems feeding systems).
- **Auctions & the rare-scroll trade** — the Bible already makes scrolls tradeable wealth; a market/auction house (launcher) for rare scrolls, art, and trophies turns §Learning loot into a real economy.

**Models:** chest-shop simplicity (▶ start here — proven, offline-capable) → NPC-clerk shops → a launcher marketplace for big-ticket/rare goods (so trade happens even when players are offline). **🔨 In Minecraft:** sign/chest-shop or a stall GUI backed by the wallet; a launcher market as an async order book. **🔗 Hooks:** ryō, §6.3 crafting, §Learning scroll-trade, §2 caravans, §5 escort missions.

### 6.6 Games & leisure — the places you *relax*

- **The onsen / hot springs** ⭐ — the quintessential ninja downtime: a social bath where players soak, talk, and recover (a gentle out-of-combat regen + a "détendu" cosmetic). A **third place** par excellence — and a canonical comedy/intrigue venue. ▶ Build it; it's cheap and beloved.
- **Shogi & Go** — the Nara fantasy; real playable board games between two players (a genuine minigame) — slow, social, status-bearing ("no one beats Shikamaru-player at shogi").
- **The gambling den** — cards, dice, a roulette of chance (the Tsunade fantasy); win/lose ryō; a risky nightlife loop (and a money sink). Keep it ryō-only and optional.
- **Festival & arcade games** — ring-toss, goldfish-scooping, target-shooting (a kunai-range game!), strength-testers — the matsuri midway (§6.12).
- **The bar / izakaya** — sake, gossip, the Jōnin's evening; loosened-tongue RP and intrigue. Drink effects are cosmetic/comedic, never power.
- **Stargazing / rooftop hangs / campfires** — zero-mechanic "just be here" spots (the rooftop at night, a fire in the training ground). Sometimes the best feature is *a nice place to sit and talk*.

**🔨 In Minecraft:** board games = a 2-player GUI minigame; gambling = a ryō wager GUI with transparent odds; festival games = tiny interactables; the onsen/bar = venues with a thin cosmetic effect. **🔗 Hooks:** ryō, §6.12 festivals, the minigame tech, §6.2 venues.

### 6.7 Sport & recreation — friendly competition

Competition without lethality — the village's pastimes and the source of friendly rivalry:

- **The sparring league / tournament** — organised non-lethal duels (ties §combat, but *framed* as sport); brackets, rankings, a champion; the **Chūnin-Exam-flavoured** spectacle without the promotion stakes. A recurring event the whole server watches.
- **The rooftop race** ⭐ — a parkour course across Konoha's roofs (uses *all* of §2 mobility); timed, leaderboarded, a weekly fixture. The mobility system's social payoff.
- **The fishing derby** — a timed §6.4 fishing contest; biggest catch wins ryō and a title.
- **Kunai-throwing / archery contests** — accuracy competitions at the range (bukijutsu as sport).
- **Ninja games** — *hide-and-seek* (a real stealth game using §Sense!), *capture-the-flag*, *king-of-the-hill* on a training ground — structured play that *exercises the ninja systems* for fun, not stakes.
- **The "Genin Olympics"** — a seasonal multi-event (race + accuracy + spar + fishing) — a GM-run festival of sport.

**🔨 In Minecraft:** a light **event framework** — sign up (board/launcher), a bracket/leaderboard, a start/finish trigger, a prize payout. The same framework runs §6.12 festivals and §3 exams — **one event engine, many uses.** **🔗 Hooks:** §2 mobility, §Sense, §6.4 fishing, the event/leaderboard engine, ryō & titles.

### 6.8 Arts & expression — culture & the personal mark

The features that let a character be *cultured*, *creative*, and *remembered* for something other than fighting:

- **Music** — playable instruments (the client mod / note-block tech): a flute on a rooftop, a drum at a festival, a band at the bar. Performance draws a crowd — instant ambient RP.
- **Painting & art** (the Sai fantasy) — create images (map-art / a canvas tool) to hang in homes, sell, or gift; **ink ninjutsu** as a bridge to combat for the artist.
- **Calligraphy** — beautiful in its own right *and* the §6.3 sealcraft verb; a scholar's and a sealmaster's art.
- **Ikebana & gardening / bonsai** — flower arranging, tending a garden, a bonsai on your windowsill; the quiet aesthetic hobby (and supplies the §6.4 flora chain).
- **Writing & books** — author in-world books (journals, novels, mission reports, propaganda, love letters); stock the Library (§6.11); a *historian* or *novelist* career (Jiraiya's other job).
- **Photography** (optional, if the mod allows) — a "camera" that captures a framed snapshot (the **team photo** at graduation, §3!) — a treasured keepsake item. High sentiment, niche tech.
- **Dance & performance** — emotes/choreography (client mod) for festivals and theatre.

**🔨 In Minecraft:** instruments = note-block/clientmod audio; art = map-canvas tooling; books = written-book items + a Library registry; photography = a rendered snapshot item (clientmod). **🔗 Hooks:** §6.3 (calligraphy/art as professions), §6.9 (decor), §6.11 (Library), §6.12 (performances), §7 (self-expression).

### 6.9 Home & housing — the personal anchor

A home is the single strongest **retention and expression** feature after belonging — it's *your spot in the world*, and a venue you control:

- **Own or rent** — apartments (the genin's first flat), houses, clan-compound rooms, shop-with-living-quarters. **Rent is a healthy ryō sink** (§6.1) that keeps the economy honest; ownership is an aspirational ryō goal.
- **Decorate** — furniture, trophies (that big fish, a rare scroll on the wall, your team photo), banners, a garden. Self-expression made tangible (ties §6.8 art, §6.10 pets, §7 fashion).
- **The home as a social venue** — host friends, the squad, a date; a private room for sensitive RP (clan business, intrigue) away from public proximity. **A place to invite people is a reason to make friends.**
- **Neighbourhoods** — residential wards with character (the bustling market-adjacent flats vs. the quiet clan district) so *where you live* says something.

**Models:** instanced plots (clean, scalable) vs. a finite built-village of claimable buildings (▶ recommended for immersion — real buildings in the real Konoha, scarcity makes a home *mean* something) vs. a hybrid (a built core + instanced overflow). **🔨 In Minecraft:** a claim/region system (protection + trust list) on built structures or plots; furniture via decoration items / client-mod models; rent via a scheduled ryō debit. **🔗 Hooks:** ryō (rent/purchase), §6.8 decor, §6.3 carpenter, §6.10 pets, §1 (a home address for Missives).

### 6.10 Pets & companions

- **Ninken (ninja dogs)** — the Inuzuka companion that scouts, tracks (§Sense), travels/mounts (§2.5), and fights — *and* is a beloved pet. One asset, four systems.
- **Cats, birds & ordinary pets** — non-combat companions for any villager (adopt the strays — including a *certain* runaway cat from §5); a slice-of-life joy.
- **Summons as companions** — a contracted toad/snake/slug that hangs around between fights (personality, not just a weapon).
- **The Aburame kikaichū** — clan-flavoured insect companions (a living hive — niche, characterful).
- **Care loop (keep it gentle)** — feed/pet/play for affection; *never* a punishing tamagotchi. Pets are for *warmth*, not chores.

**🔨 In Minecraft:** a persistent companion entity on the character (summon/dismiss, follow AI, a name + a small affection stat), bridging to ShinobiCrowd's stat-entity tech for the combat-capable ones. **🔗 Hooks:** §2.5 mounts, §Sense tracking, §6.9 home, §5 (Tora!).

### 6.11 Civic & knowledge — the institutions you *use*

- **The Library / Archives** ⭐ — research lore, read player-written books (§6.8), study technique scrolls (the Codex's home, §4.6); a *scholar* career; a quiet, characterful third place. The intellectual heart of the village.
- **Shrines & temples** — prayer, meditation (a senjutsu/sense crossover), fortune-telling (omikuji), the Fire Temple monks; spiritual RP and festival anchors (§6.12). Quiet places with weight.
- **The hospital as RP** ⭐ — not just a respawn point: a place medics (§6.3) *treat* the injured, patients *recover* (ties §combat injuries & the §Core roll penalties), and a medical career lives. Being treated by a player-medic after a hard mission is a memorable scene.
- **Civic offices** — the mission desk (§5), the registry (births/marriages/clan records — ties §7), the Police/ANBU HQ (law & order RP), the gate log. The bureaucracy of a real village, lightly modelled, gives *roles*.

**🔨 In Minecraft:** the Library = a book registry GUI + reading nooks; shrines = interactables (a prayer/fortune effect, cosmetic); the hospital = medic stations + the injury/recovery hooks; offices = role-gated desk GUIs. **🔗 Hooks:** §4.6 Codex, §6.8 books, §6.3 medic, §combat injuries, §7 registry.

### 6.12 Seasonal events & festivals — the communal calendar ⭐

The **heartbeat that makes a server feel alive across weeks**, not just sessions. Recurring communal beats everyone anticipates:

- **The Summer Matsuri** — lanterns, stalls, festival games (§6.6), yukata (§7 fashion), **fireworks** finale. The flagship social event.
- **Hanami** — cherry-blossom viewing in spring; picnics under the trees; the gentle seasonal gathering.
- **New Year (Shōgatsu)** — shrine visits (§6.11), first-dawn, fresh resolutions, a server reset-of-spirit.
- **The Harvest / Obon** — autumn plenty; honouring the fallen at the Memorial Stone (ties §7 permadeath — the dead are *remembered* communally).
- **Tournaments as events** — the sparring league finals, the rooftop race championship, the Genin Olympics (§6.7), and the **Chūnin Exams** as the grand set-piece (§3/§Learning).
- **GM "world" events** — a visiting foreign delegation, a merchant fair, a crisis (a fire, a beast, an invasion drill) that mobilises the village (§1.6 alarm).

**The cadence:** a light **in-world calendar** (or the real one) drives a *predictable rhythm* — "the festival is Saturday," "exams are next month" — giving players **future appointments**, which is what turns one-night visitors into regulars (§8's weekly loop). **▶** Run **one reliable recurring event** (a weekly market or race) plus **one big seasonal festival** to start; expand as the community grows.

**🔨 In Minecraft:** the §6.7 event engine + a calendar/scheduler (a scheduled task posting to the §1.4 board & launcher) + decoration toggles (festival dressing) + GM tools. **🔗 Hooks:** the event engine, §1 notices, §6 venues/games, §7 fashion, §3 exams.

### 6.13 The day-job menu — work-a-day shifts for downtime & civilians

Quick, clock-in **shifts** that give an off-duty ninja or a civilian a *daily verb* and some ryō — the FiveM "go to work" loop, kept light (a shift = show up, do a simple task loop for a while, get paid):

| Job | The shift | Ties |
|---|---|---|
| **Courier** | carry & deliver Missives/parcels across the village | **§1 messenger!** |
| **Gate guard** | man the gate, log arrivals, watch the road | §1.6, §2.6, security RP |
| **Hospital orderly** | ferry supplies, assist medics | §6.11 |
| **Academy assistant** | help instructors, mind students | §3 |
| **Librarian / archivist** | shelve & catalogue, help researchers | §6.11 |
| **Bartender / waiter** | serve the bar/restaurant | §6.2 |
| **Stall vendor** | run a market pitch for the day | §6.5 |
| **Farmhand / dockhand** | gather & haul | §6.4 |
| **Town crier** | read the day's notices in the square | §1.4 |
| **Construction crew** | help build/repair the village | §6.3 carpenter |
| **Bounty clerk** | manage the Bingo Book board | §Sense/Bingo |

These exist so that **"I have nothing to do" is never true** — there's always a humble shift to clock for pocket money and a bit of ambient RP. They're the civilian mirror of the §5 mission board.

**🔨 In Minecraft:** a tiny shift framework — clock in at a workplace → a simple repeated task (deliver/haul/serve/patrol) → timed payout. Reuses the §5 objective-tracker bits at a humbler scale. **🔗 Hooks:** ryō, the relevant venue/system, §5 trackers.

### 6.14 Anti-grind guards & build order

**The guards that keep all of this RP and not a job-grind:**

- **No power from life.** Nothing in §6 raises combat strength — only ryō, reputation, cosmetics, belonging.
- **No XP ladders on hobbies.** Professions grant *recipes and a role*, not levels; "mastery" is the player's reputation, not a stat bar (§6.3).
- **Diminishing/soft caps on grindy loops** (fishing, gathering, shifts) so no one no-lifes ryō; the economy stays sane.
- **Venues over mechanics.** When in doubt, build *a good place to be* and let players supply the activity.
- **Everything optional** (§0.3) — a pure-combat player never touches §6; a pure-civilian never throws a kunai. Both are whole games.

**Build order (slice-of-life) — ship the anchors first:**

1. **Ryō wallet** (with §5) — the bloodstream everything needs.
2. **Food third-places** (Ichiraku + the onsen) — the cheapest, highest-impact "places to gather."
3. **Fishing** + a basic **market / chest-shops** — the first calm activity + the first economy.
4. **The profession & station framework** (lead with **sealcrafter** + **chef** + **medic**) — civilian doing with economic teeth.
5. **Housing** (claim + rent + decorate) — the personal anchor & the ryō sink.
6. **The event engine** → one **weekly fixture** (market/race) + one **seasonal festival** — the communal heartbeat.
7. **Breadth passes** — games (shogi/gambling), arts (music/books), pets, day-jobs, more venues — as the community asks for them.

> **The slice-of-life moment that proves it:** it's a quiet Tuesday, no missions running. A genin fishes off the dock with a friend; a retired Jōnin runs the ramen stand and gossips with the medic on her break; two Nara-clan players are deadlocked over a shogi board at the tea house; a courier-civilian sprints a love-letter across the rooftops; and a flyer on the board says the summer festival is Saturday. **Nobody is "playing content." Everybody is living in Konoha.** *That* is the server.

# Part 7 — Age, size & the body

*The `age` field already sits on the character, unused. This part makes the **body a part of the roleplay**: age as identity and a lifecycle arc, size as a visible mark of who you are, and death as something a bloodline can outlive. As always: **recognition and identity, never power** — a child prodigy and an old master are both fearsome; age decides their *story and their silhouette*, not their stats.*

### 7.0 Principle — the body is identity and lifecycle, not a stat block

Two jobs for this system, and one guardrail:

1. **Expression (need #5).** Your character's **age and build** are core identity — a 12-year-old prodigy, a 28-year-old jōnin, a 60-year-old retired master are *different people to play*, and the world should *see* that difference (size, bearing, role).
2. **Time & trajectory.** Age gives a character an **arc** — student → veteran → elder — and gives the *server* a sense of **time passing**, which is what makes a years-long RP community feel like a living history rather than a frozen lobby.
3. **The guardrail (§7.7).** Because the setting includes young characters, the community must set a clear, conservative **policy on how young characters are played** and keep all RP appropriate. The design below stays firmly on wholesome ground — growing up, mentorship, family legacy, honoured elders — and defers the policy line to staff.

The hard rule, consistent with the whole project: **age never gates power.** It flavours fiction and sets your silhouette; the chakra economy and earned mastery decide strength.

### 7.1 Age at creation — the spectrum and what it means

At creation (launcher), a player picks an **age**, which sets their **starting size** (§7.3), their **fictional footing**, and *optionally* a light **build lean** (§7.4):

| Age band | Typical footing | The RP it invites |
|---|---|---|
| **Child (Academy age)** | a student, fresh to the path | the classic genesis; growing up on-server |
| **Adolescent / young genin** | newly graduated, eager | the Team-7 sweet spot |
| **Adult (prime)** | an established ninja, or a **late bloomer** entering the Academy older | immigrants, second-career ninja, working adults |
| **Veteran** | a seasoned jōnin, a parent, a teacher | mentors, squad leaders, clan figures |
| **Elder** | a retired master, a clan elder, an advisor | the wise old hand; teaching the rarest arts |

Crucially, **all bands are valid starting points** — a server doesn't only spawn children. A new player can arrive as a grizzled adult late-bloomer and never touch the "growing up" arc, or start as a child and live the whole lifecycle. Age is a *choice of story*, not a forced beginning.

### 7.2 Aging over time — the models

| Model | How the character ages | Pros | Cons |
|---|---|---|---|
| **A — Frozen** | never; age is set once, cosmetic | simple, no pressure, keep your character | no lifecycle; a "12-year-old" after 2 years of play feels wrong |
| **B — Real-time** | with the real calendar (a slow ratio) | a true lifecycle, elders emerge naturally | players may not want forced aging/old-age death; pacing is delicate |
| **C — RP-milestone** | at narrative beats (graduation, promotions, **server time-skips**) | aging tied to story; the canon "two years later" jump | needs GM coordination |
| **D — Player + GM hybrid** ▶ | **opt-in** age-ups at milestones **+ GM-run server time-skips**; never a clock that kills | keeps your character *and* enables the canon growth arc & elders | requires GM stewardship of time-skips |

**▶ Recommendation — D: aging is a *storytelling tool*, not a death clock.**
- **Opt-in age-ups.** A player may **advance their character's age** at meaningful moments (graduating, a promotion, an in-character birthday, a personal time-skip) — their choice, their pace. The child who graduates can choose to "grow into" a teenager.
- **Server time-skips (the Shippuden jump).** Staff occasionally run a world-wide *"deux ans plus tard"* — everyone ages together, children become teens, the map can evolve, storylines mature. A powerful communal reset that mirrors the source material and keeps the world from stagnating.
- **No forced old-age death.** Age never *kills* you (permadeath stays a combat/RP event, §7.6). Elders *retire*; they don't get culled by a timer. This respects the time players invest in a character.

### 7.3 Size & height — the visible mark

Modern Minecraft makes this real and cheap: **Paper/vanilla 1.20.5+ (so your 1.21.1) exposes the `scale` player attribute** (plus the companion attributes that keep a resized body feeling right — `step_height`, `safe_fall_distance`, `block_interaction_range`/`entity_interaction_range`). Body size is now a **server-set, per-character value** — no client mod required for the basics. *(Note: jump height is **not** a player attribute — `jump_strength` only applies to the horse family — so a small character's hop is tuned via the client mod or a velocity nudge, not an attribute.)*

- **Size by age & clan.** A child stands visibly smaller; an adult full-height; an **Akimichi** or a tall bloodline larger; the **stooped elder** a touch shorter. Size becomes an instant, readable identity cue across the village.
- **Size by build.** The **Affinity** archetype (Force/Intelligence/Agilité, already on the fiche) can nudge frame — the Force bruiser broader, the Agilité type wiry. Cosmetic reinforcement of who they are.
- **Combat fairness (the important call):**
  - **▶ Recommended:** **passive size is cosmetic for balance** — normalise the *combat hitbox/reach* so a small character isn't a harder target and a big one isn't a bigger one. Identity must not become a PvP advantage (the §0/§6 "no power from identity" rule).
  - **Alternative (trade-offs):** let size carry honest trade-offs (small = harder to hit but shorter reach/less melee force; big = reverse). More immersive, but a balance burden — offer it as a config toggle, off by default.
  - **The sanctioned exceptions are *jutsu*.** Size that *does* change power is always a **technique** with a chakra cost — **Akimichi expansion (Baika no Jutsu)** grows you bigger *and* stronger as a learned, chakra-paid art; **Henge** changes your size/appearance as a disguise (§Sense). Consistent with the economy: power-size is *earned and paid for*, identity-size is free and fair.

**🔨 In Minecraft:** set the `scale` (and optionally `step_height`) attribute per character on join/age-up; store the base size on the fiche. Hitbox normalisation = keep the *combat* reach/target calc independent of visual scale (or accept scaled hitboxes if you choose the trade-off model). Akimichi/Henge size = temporary attribute modifiers applied by the jutsu. Finer proportions (child vs. elder posture) are a client-mod polish on top of the vanilla scale. **🔗 Hooks:** `character.age`/`affinity`/`clan`, the jutsu system (Akimichi/Henge), §combat hitbox calc.

### 7.4 Age, body & the systems — light flavour, never a gate

Age and build can *lightly colour* the existing systems without ever gating power:

- **Skill-cap lean (optional, subtle).** Age/build can shift **skill *flavour*** — a child leans toward Agilité (small, quick) and away from raw Force; an elder toward Intelligence/Contrôle (wisdom) and away from Endurance (frailty). This is a **few points of lean at most**, expressed through the §Core skill caps, and it's **fiction, not a wall** — a child prodigy can still out-fight an adult through *mastery and the chakra economy*, exactly as canon insists (Kakashi made jōnin as a child). If even this feels too gate-like, keep age **purely cosmetic** — the safer default.
- **Recognition, like rank.** Age signals *fictional* seniority and trust (an elder's word carries weight; a child is underestimated — a delicious RP lever), never mechanical authority.
- **No body-driven power creep.** Big ≠ strong, old ≠ weak, young ≠ fragile — *as stats.* The body sets the picture; the player's growth sets the power.

### 7.5 The lifecycle & roles — and retirement as a *respected* endgame

The body's arc gives the long game its shape (this is the spine §8 builds its "career loop" on):

```
  Student ─▶ Genin ─▶ Adult ninja ─▶ Veteran ─▶ Elder / Retired
  (child)    (young)   (prime)        (mentor)   (master / advisor)
     ▲ Academy   ▲ missions, exams      ▲ leads squads,   ▲ teaches the
       (§3)        (§5), growth           teaches (§3)       rarest arts, sits
                                                              on the council
```

- **Retirement is content, not an ending.** A veteran can **retire from active duty** into a **teaching / civilian / elder** role — run a shop (§6.3), teach at the Academy (§3), advise the Hokage, head a clan. This keeps long-tenured players *engaged and central* instead of aging out, and it's where the **teaching-prestige** and **slice-of-life** loops catch the veterans (a retired jōnin running the ramen stand *is* the dream). The elder who teaches the rarest **sensei-only / kekkei-genkai arts** (§Learning) becomes a living treasure — knowledge made political (the Bible's intrigue goal).
- **Elders gate the rarest knowledge, not power.** A clan elder is the only teacher of a bloodline art (already in §Learning) — so age/role becomes *load-bearing for the social graph*, the good kind of gating.

### 7.6 Lineage & legacy — what a bloodline outlives

Permadeath already gives the project its stakes. Age + family turn death into **continuity** rather than a full stop — the most powerful long-term retention idea in this document:

- **The Memorial Stone.** A dead character's name is carved (a registry, surfaced at **Obon**, §6.12) — the fallen are **remembered communally**. Death *means* something the whole server witnesses.
- **Successors (the "new game+").** A player's **next character can inherit a legacy** — be the **child, student, or heir** of their fallen one: starting in the same **clan**, with a **bond** to the people the predecessor knew (pre-loaded contacts), and perhaps an **heirloom** (a willed scroll, a named weapon, a technique passed down). Death doesn't wipe your place in the world; it *passes it on.*
- **Families across generations.** Marriage + children (§6 relationships) let a **clan span real player-generations** — your old character's bloodline, played forward. A clan with decades of server history and a wall of remembered dead is a thing no single-player game can offer.
- **Inherited technique (sensei-only arts).** Because some arts live *only* in living masters (§Learning), a master's **death can lose a technique to the world** — unless they taught an heir in time. The lineage system is what makes that canon-true drama mechanical: knowledge is mortal, and bloodlines are how it survives.

**Models:** lightweight (a "successor" tag linking new char → dead char's clan + one heirloom, ▶ recommended) → rich (full family trees, inherited bonds, generational clan stats). Start light; the *sentiment* does the heavy lifting.

### 7.7 Safety & policy guardrails (the community's call)

Because Konoha includes young characters, set policy *before* shipping age:

- **A clear minor-character policy.** Staff decide how (and whether) young characters are played, with a conservative default and all RP kept appropriate. The design here never requires childhood RP — every band is a valid *adult* starting point (§7.1), so a server may set a minimum played age with no loss to the systems.
- **Keep the body cosmetic-clean.** Size/age features are about silhouette, role and lifecycle — nothing else. Disguise/Henge identity rules (§Sense) and the registry handle the rest.
- **Lineage stays wholesome** — inheritance is about clans, mentorship and heirlooms (mechanical continuity), framed tastefully.

This is a policy layer the *community* owns; the systems are built to support whatever conservative line staff draw.

### 7.8 Build order (age & body)

1. **Surface the age field** at creation + on the sheet/launcher profile; pick the band → set base **`scale`**.
2. **Size by age/clan/build** via the `scale` attribute, with **combat-fair hitboxes** (the default balance call).
3. **Opt-in age-up + the GM time-skip tool** (Model D) — aging as a storytelling lever.
4. **Retirement & elder roles** — wire to §3 teaching & §6 professions (catch the veterans).
5. **The Memorial Stone + successor/heirloom** lineage (light) — the permadeath payoff.
6. **Akimichi/clan size-jutsu** polish + client-mod proportion finishing.

> **The age & body moment that proves it:** a player's first character — a reckless genin they made a year ago — dies defending a caravan, and their name is carved on the Memorial Stone. At the next Obon the village reads the fallen aloud. The player returns as that genin's **younger sibling**, same clan, carrying their willed kunai, greeted by the dead character's old squadmates who *remember.* **The character ended. The bloodline, and the place in the world, did not.**

# Part 8 — The Gameplay Loop

*The part you asked me to focus on most: not the features, but **how they breathe together** — the single loop that *is* Reborn, the texture of an ordinary day, and the reason a player logs in tomorrow. Everything in Parts 1–7 exists to feed one machine. Here it is.*

### 8.0 The core loop — in one sentence and one picture

> **Show up → find your people and your purpose → do something together → grow in a way the world remembers → and come back because people and plans are waiting for you.**

That's the whole game. Note what it is *not*: there is no "kill → loot → level." The loop is **social at its core** — the rewards are *mastery, ryō, reputation, bonds, and story*, and the thing that pulls you back isn't a quest marker, it's **other people**. The systems are just the grammar that makes each arrow cheap to traverse:

```
                          ┌───────────────────────────────────────────────┐
                          │                  THE LOOP                      │
                          │                                                │
            ┌─────────────▼─────────────┐                                  │
            │        SHOW UP            │   comms tell you what's waiting   │
            │  (log in → check letterbox,│◀──────────┐                      │
            │   board, launcher, who's   │           │                      │
            │   online)            §1    │           │   …because a letter, │
            └─────────────┬─────────────┘           │   a rematch, a class, │
                          │                          │   a festival, a person│
       "what do I do?" is │ never blank — a person   │   is waiting.   §1 §6 │
        or a plan answers │ it                       │                      │
                          ▼                          │                      │
            ┌───────────────────────────┐            │                      │
            │     FIND PURPOSE          │            │                      │
            │  a mission (§5), a class   │            │                      │
            │  (§3), training (§4), a    │            │                      │
            │  job/hobby (§6), a hang    │            │                      │
            └─────────────┬─────────────┘            │                      │
                          │  you rarely do it alone  │                      │
                          ▼                          │                      │
            ┌───────────────────────────┐            │                      │
            │     ACT — TOGETHER        │   mobility (§2) gets you there,    │
            │  squad op, lesson, spar,   │   comms (§1) coordinate it        │
            │  craft, festival, mission  │                                   │
            └─────────────┬─────────────┘                                   │
                          │  banks several currencies at once               │
                          ▼                                                  │
            ┌───────────────────────────┐                                   │
            │   GROW (the world remembers)                                  │
            │  mastery↑ §4 · ryō↑ §6 · skill pts §Core · rank progress §3/§5 │
            │  · a new bond/rival · a story beat · your name known          │
            └─────────────┬─────────────────────────────────────────────────┘
                          │  growth creates new obligations & ambitions
                          └────────────────────────────────────────────────▶ (back to SHOW UP)
```

The genius of a player-driven server is that the **"GROW" step manufactures the next "SHOW UP" hook for free**: you mastered a jutsu → now you want a harder one (a scroll to hunt); you made a rival → now there's a rematch; you earned ryō → now you can afford that flat; you led juniors well → now they're waiting for next week's mission. **Growth plants appointments.** That is the engine.

### 8.1 Why it self-sustains without quests — the four flywheels

A quest-driven game runs out of content; a player-driven one *generates* it. Four flywheels keep the loop spinning with no server-authored story:

1. **Relationships are the content.** Every bond (friend, rival, mentor, student, squad, spouse, clan) is a little engine of future scenes — a person who writes to you, expects you, competes with you, depends on you. The more you play, the more bonds you hold, the more reasons to return. **§1 (comms) is the circulatory system that keeps these bonds *active* between sessions.**
2. **Seniors author for juniors.** The mission framework (§5), the Academy classes (§3), and mentorship (§4) make **experienced players into content-creators for newer ones** — and reward them for it (teaching prestige, ryō, renown). The playerbase *feeds itself*: today's genin is tomorrow's sensei authoring missions for the next genin. **The loop literally raises its own content creators.**
3. **The economy needs everyone.** Civilians craft the scrolls and gear ninja need; ninja earn the ryō civilians live on; the two halves are *interdependent* (§6.3). No one is optional to the whole, so everyone has a place and a market.
4. **Ambition is bottomless.** Because power is *pulled* (§4) and gated only by fiction (scrolls, natures, mentors, the chakra economy) — never by a level cap — there is **always a next technique to want, a next rank to earn, a next art whose only teacher you must *find*.** The grind never ends because it was never a grind; it was a *pursuit*.

When these four spin, the server's job shrinks to **stewardship** (run festivals, seed rare scrolls, adjudicate epics, keep the peace) — the Bible's "GM is the engine," now clearly *an engine of amplification, not of content supply.*

### 8.2 The Session Loop — the unit of play, and the "always something waiting" rule

One login (≈1–3 hours) should follow this shape, and the **first 60 seconds are sacred**:

1. **Log in → the world tells you what's waiting (the anti-boredom moment).** Before you move, the **letterbox** has mail, the **launcher** shows notifications ("your class is at 8," "the festival is Saturday," "Kenji wrote you," "your mission was approved"), and the **board** holds postings. *A player must never spawn into a blank "now what?"* — the comms layer (§1) guarantees a thread to pull. **This is the single most important UX promise in the game.**
2. **Pick a thread.** A mission with your squad · a class to attend or teach · a jutsu to train · a profession shift or a hobby · a person to find · a festival to join. There's a thread for every mood (active/social/solo/creative).
3. **Act, usually with others.** Mobility (§2) gets you there; comms (§1) coordinate it; the thing happens (§3/§4/§5/§6).
4. **Bank progress.** You leave the session richer in *some* currency — mastery, ryō, a skill point, a bond, a rank-tick, or just a good story. **Every session moves *something*.**
5. **Log off on a hook.** A letter to answer, a rematch promised, a scroll to go find, a festival Saturday, a shift tomorrow. **You always leave with a reason to return** — the loop closes itself.

**The design mandate this creates:** invest disproportionately in **step 1** (the comms/notification layer, §1) and in **step 5** (making sure every system *plants a hook*). A server can have brilliant combat and die anyway if players spawn into silence and log off into nothing.

### 8.3 A day in the life — the texture, by archetype

The clearest way to see the loop is to live an ordinary in-world evening as five different players. None of these is a quest; all of it is the loop.

**▸ Kenji, a three-week-old genin (the new player finding his feet).**
> Logs in to a letter — his sensei wants the squad at the mission desk at eight. He's got an hour: he runs the Academy tree-wall a few times (still shaky at water-walking), buys a skewer at the dango stand and chats with another genin about the festival. Eight o'clock: the squad takes a D-rank — chase Tora the cat across the market roofs, twenty minutes of chaos and laughter, 400 ryō each. After, his sensei spends ten minutes drilling his fire-ember seals at a dummy; tonight the seals *land*. He logs off having decided to save for the katon scroll the Library sells — *and* to find out who keeps beating his climb time.

**▸ Hana, a jōnin-sensei (the senior as content-engine).**
> Checks the board and the launcher: two of her three genin are online, and a C-rank escort she pitched got GM-approved. She posts a class — *"Bases du taijutsu, 20h"* — to the board, briefs her squad on the escort for tomorrow, then teaches the class (six students, a couple she's never met — future recruits). Afterward she mentors Kenji's seals for ten minutes (teaching prestige ticks). She ends the night at the izakaya trading gossip with another jōnin about the upcoming Chūnin Exams. **She didn't *consume* content tonight — she *made* it for five other people.**

**▸ Old Daichi, a retired weaponsmith (the pure civilian).**
> Opens his shop, fires the forge, fills three back-orders of kunai (a sealcrafter friend trades him blank scrolls for a custom tantō). Sells at the market stall an hour, gossiping with the medic on her break. Clocks a courier shift to stretch his legs — a love-letter across the rooftops, 150 ryō. Home to his flat to hang the big fish he caught last week on the wall and water his bonsai. **He has never thrown a kunai in anger. He has a complete, busy, sociable game.**

**▸ Sasuke-type, a combat-focused duelist (the power-chaser).**
> Trains: grinds his lightning-blade mastery at the dummies until the cost drops, then spars a rival at the posts (a rivalry born in the Academy, still burning). Hunts a rumour from the board — a B-rank scroll cache out in the Land of Fire — and convinces two others to escort him there (the loop *forces* him social even as a loner). Comes home, studies the Codex for what to chase next. His ambition never satisfies, so he always returns — but the world keeps roping him into company.

**▸ Yui, a social butterfly (the connector).**
> No missions tonight — by choice. She hosts three friends at her decorated flat, then they all go to the onsen and talk for an hour. She's organising next Saturday's festival booth, so she pings six people and posts a sign-up. She fishes off the dock with Kenji and gives him the gossip on who runs the climb leaderboard. **She generated half the social gravity other players will orbit tomorrow** — and the systems just gave her places and tools to do it.

The point: **one world, five completely different "games," all the same loop**, all interlocking — Hana's class recruits Kenji, Daichi forges Sasuke's kunai, Yui drags everyone to the festival Hana's exam will headline. *That* is a living village.

### 8.4 The progression arc — a spiral, not a ladder

Zoom out from the day to the *career*. The Rank ladder (Bible) is the spine, but the insight for the loop is that **promotion doesn't climb you *out* of the loop — it re-enters you at a higher altitude, flipping you from consumer to provider:**

| Stage | The same loops, re-entered as… | What changes (recognition, not power) |
|---|---|---|
| **Academy student** | *learner* in classes; *taker* of nothing yet | the world opens (mobility, first jutsu) |
| **Genin** | *taker* of missions; *student* of a sensei | a squad, a headband, the field |
| **Chūnin** | *runner* of harder missions; *begins to teach* | teaching rights, exam-proctoring |
| **Jōnin** | *giver* of missions; *forms a squad*; *full sensei* | authors content for juniors (§3/§5) |
| **Veteran / Elder** | *retires* into teaching, craft, council; *guards rare arts* | the rarest knowledge, political weight, legacy |

So a player travels from **student → teacher**, **mission-taker → mission-giver**, **mentee → mentor**, **fresh face → remembered name → legacy**. The loop is a **spiral**: the same verbs (learn, act, grow, belong) at ever-higher stakes, and crucially, **each turn of the spiral makes you a content-source for the turn below you** (§8.1, flywheel #2). The endgame isn't "max level" — it's **becoming load-bearing to other people's beginnings.** And when the character finally falls (§7.6), the bloodline re-enters the spiral at the bottom, carrying the name forward.

### 8.5 The sub-loops that power it

Three smaller loops run *underneath* the main one, each a self-reinforcing cycle. They're the gears the big loop is built from.

**The social loop (the master engine):**
```
  meet (rencontrer §1) ─▶ contact ─▶ repeated interaction
        ▲                              (squad/class/shop/hang)
        │                                      │
   new bonds pull in                           ▼
   new people                          bond forms (friend/rival/
        │                              mentor/student/family)
        │                                      │
        └────── obligations & plans ◀──────────┘
           (a letter, a rematch, a lesson,
            a date, a mission) → you return
```
*Everything else exists to feed this.* A feature that creates or deepens a bond is worth more than one that doesn't.

**The economy loop (money ⇄ power, bridged by the scroll):**
```
  mission/work (§5,§6) ─▶ RYŌ ─▶ spend (food, gear, housing, SCROLLS §6)
        ▲                                          │
        │                                          ▼
   bigger missions ◀── stronger ninja ◀── learn jutsu (scroll → §4)
        │                                          ▲
        └──────────── civilian sub-loop ───────────┘
            gather (§6.4) → craft (§6.3) → sell → ryō → live
```
*The scroll is the hinge* — it's bought with money and converted into power, which is how the civilian economy and the ninja power-curve stay wired together (a sealcrafter civilian materially arms the village).

**The mastery loop (private growth that ends in teaching):**
```
  learn (§4) ─▶ practice (dummy/mission/use) ─▶ mastery↑ (cheaper/stronger §4)
        ▲                                              │
        │                                              ▼
   teach it (§3) ◀── you become the source ◀── attempt bigger → overdraw/fail
        │              (a master others seek)          (the economy teaches §4)
        └──────────────────────────────────────────────┘
```
*Mastery resolves into the social loop* — the master becomes a teacher, a node others orbit, closing growth back into belonging.

All three sub-loops **terminate in the social loop** — money buys you a place, mastery makes you sought-after, growth plants appointments. **Reborn is a social game wearing a ninja's clothes**, and every gear turns the same way.

### 8.6 The new player's on-ramp *into* the loop

The whole document is new-player-focused, so here is the explicit on-ramp — how a stranger is threaded into the self-sustaining loop over three horizons:

**First session (the first 90 minutes — get them all five needs once):**
> Whitelist & creation in the launcher (orientation) → spawn at the Academy, auto-enrolled (orientation) → the reception clerk and the board hand them off to *people* (belonging) → first tree-walk, the world opens (capability) → they watch or join a live class, or post *"cherche senseï"* (belonging→purpose) → they log off with a hook: a reply pending, a lesson tomorrow (return). *Success metric: they spoke to one real person and learned one thing they couldn't do before.*

**First week (turn capability into belonging & purpose):**
> Finish the Academy curriculum (sessions, not weeks) → the nature-paper ceremony, claim a first jutsu (identity + expression) → **graduate into a squad** (the belonging lock-in — a sensei and 2–3 peers who now *expect* them) → first D-rank mission, first ryō, first ramen-with-the-squad (purpose + the economy's first taste). *Success metric: they have a squad and a sensei who will notice if they don't log in.*

**First month (become a node, not a newcomer):**
> Train a chosen jutsu to visible mastery (growth they can feel) → run real missions, save for a scroll or a flat (the economy loop) → form a rivalry and a friendship or two (the social loop deepens) → pick up a hobby or a profession (expression, a second "game") → maybe eye the Chūnin Exam (the spiral's first big step). *Success metric: other players would notice their absence — they've become someone's friend, rival, student, or regular customer.* **Once that's true, the player is retained by people, not by us.**

### 8.7 The weekly & seasonal rhythm — appointments that pull people back

Daily sessions need a *larger* tempo, or the world feels same-y. Layer scheduled communal beats so players always have a **future appointment** (the strongest retention mechanic there is):

- **Daily:** the standing mission board & day-jobs (always-on purpose), self-paced training, the third places open.
- **Weekly fixtures:** a **market day**, the **rooftop race**, a recurring **Academy class timetable**, a **sparring-league night** (§6.7). "It's Tuesday, the race is on."
- **Monthly / seasonal set-pieces:** a **festival** (§6.12), a **Chūnin Exam** arc (§3), a GM **world event**. "Exams are next month — train."
- **The long horizon:** **server time-skips** (§7.2) that mature the world and the characters — the years-scale rhythm that keeps a multi-year community from stagnating.

This calendar is mostly **§1 (notices) + §6.12 (the event engine)** doing their jobs — but its *effect* is the loop's outermost ring: **you don't just have something to do tonight; you have something to look forward to on Saturday and something to train for next month.**

### 8.8 Failure states & how the loop heals them

A player-driven loop has characteristic failure modes. Each is designed against explicitly — these are the **safety nets** woven through Parts 1–7, gathered here:

| Failure state | The risk | The net (already in the design) |
|---|---|---|
| **"I spawned into silence."** | no thread waiting → log off | §8.2 step 1 — comms/notifications guarantee a waiting thread; the board & day-jobs always hold *something* |
| **"No senior is online to teach/assign me."** | blocked on another human | the **self-paced Academy** (§3.9), the **standing mission board** (§5), the **Library** scrolls (§4) — the loop runs solo at 3 a.m. |
| **"I have no friends here yet."** | the social loop never starts | the Academy cohort (§3), *cherche-senseï* matching (§1.7), the third places (§6.2), newcomer visibility (§1.7) — the world *pushes* you toward people |
| **"I don't fight; is there a game for me?"** | combat-only design sheds civilians | the entire civilian half (§6) — professions, economy, life — is a complete game |
| **"I maxed out; now what?"** | endgame cliff | power is *pulled* and bottomless (§8.1 #4); the spiral flips you to teacher/elder/legacy (§8.4) — there is no ceiling to retire from, only a role to grow into |
| **"My character died; my investment is gone."** | permadeath drives players off | lineage & successors (§7.6) carry the name, clan, bonds & an heirloom forward — death is continuity, not deletion |
| **"The world feels the same every night."** | no larger tempo | the weekly/seasonal calendar & time-skips (§8.7) give appointments and change |

The throughline: **every system has a solo-safe floor and a social-rich ceiling.** The floor guarantees the loop *never stalls* for a lone player at an odd hour; the ceiling guarantees it's *always better with people*. That combination — never blocked, always better together — is what makes the loop genuinely self-sustaining.

> **The loop, in one image:** a new player spawns into a letter, not a silence; an hour later they're chasing a cat across the rooftops with three people who didn't know their name this morning; a month later a younger player posts *"cherche senseï,"* and they answer it. **They arrived as content; they became an author of it. The loop turned once more, and it will turn without us.**

# Part 9 — Interlock, build order & open questions

*The closing synthesis: how these seven systems wire into each other and into the five plugins you already have, the new shared primitives they introduce, the order I'd build them in, the single vertical slice that proves the whole thesis, and the decisions left for you to confront.*

### 9.1 How the new systems interlock

Like the Bible's §4, the point is that these are **not seven silos** — each makes the others work:

- **Comms is the connective tissue of everything.** Squads (§3/§5), classes (§3), mission briefs (§5), mentor-matching (§4), shop ads and event notices (§6), the festival calendar (§8) all *ride on* §1. Build it first; it unblocks the rest.
- **The ryō wallet binds missions to life.** §5 mints ryō; §6 spends it; the **scroll** (§Learning) is the hinge that converts money into power — so the mission economy, the civilian economy, and the jutsu progression are *one circulatory system*, not three.
- **Mobility is gated by learning, paid by chakra.** §2 unlocks via §3/§4 (you *learn* tree-walking) and is balanced by Core's chakra economy (Shunshin overdraws) — the same two-gate logic the Bible uses for jutsu, applied to movement.
- **The Academy feeds every downstream system.** §3 graduates a player *into* a squad (§5), a first jutsu (§4), the mobility tier (§2), and a cohort of bonds (§1/§8). It's the funnel the whole loop starts in.
- **Missions are the senior↔junior bridge.** §5 turns experienced players into content-authors for new ones (§8 flywheel #2) and pays the blend (§Core skills, §Learning scrolls, rank) — so it threads Core, Learning, and the social graph together.
- **Slice-of-life is where the loop *rests* and the economy *closes*.** §6 gives non-combatants a full game, gives ryō meaning, and supplies the scrolls/gear/food the ninja half consumes — the two halves are interdependent (§8 flywheel #3).
- **Age & lineage give the loop *time*.** §7 turns the Rank ladder into a lifecycle, makes permadeath into continuity, and turns veterans into teachers and elders — feeding §3 and §6 with their most valuable content-creators.
- **Sense & Tail plug in cleanly.** Letter interception, mission tracking, and the Bingo-Book intrigue ride §Sense; a transformed jinchūriki booms on the §1.6 flare/aura channels. Nothing here fights the existing perception or bijū systems — it gives them more to act on.

### 9.2 The dependency map

Per the Bible's rule — **dependencies point *into* Core; no awkward peer coupling.** New systems and where they sit:

```
                          ┌──────────────────────────────────────────────┐
                          │                ShinobiCore                    │
                          │  (single source of truth — gains:)            │
                          │   • RYŌ wallet            • age / body / scale │
                          │   • world CALENDAR/time   • lineage + Memorial │
                          │   • (existing: character, chakra, rank,        │
                          │      skills, learned-map, catalog, contacts)   │
                          └───────▲───────▲───────▲───────▲────────────────┘
                                  │       │       │       │
            ┌─────────────────────┘       │       │       └────────────────────┐
            │                             │       │                            │
   ┌────────┴─────────┐        ┌──────────┴──┐  ┌─┴───────────┐     ┌──────────┴─────────┐
   │     CORBEAU       │        │ ShinobiVillage│  │ShinobiAbilities│   │ ShinobiLearning   │
   │ (new — comms §1)  │        │ (new — §5,§6) │  │  (+mobility §2)│   │ (Academy §3,§4)   │
   │ • Missive/letterbox│       │ • missions §5 │  │ • tree/water-  │   │ • nature paper §4 │
   │ • notice board    │◀─uses─▶│ • professions │  │   walk, Shunshin│  │ • first-jutsu     │
   │ • comm-seal       │        │ • shops/market│  │ • grapple, mounts│  │   claim, classes  │
   │ • flares/alarm    │        │ • housing     │  └────────────────┘   │ • ceremony tools  │
   └───────────────────┘        │ • events/fest │                       └───────────────────┘
                                │ • day-jobs    │        ShinobiSense ──▶ interception,
                                └───────────────┘        ShinobiTail  ──▶ mission tracking,
                                                          (existing)       aura flares, Bingo
```

### 9.3 New shared primitives this document introduces

These are the load-bearing new pieces; several systems depend on each, so build them as **shared services**, not one-offs:

| Primitive | Owner | Depended on by |
|---|---|---|
| **Ryō wallet** + transaction log | Core | §5 missions, all of §6, §Learning scroll trade |
| **Age / body / `scale`** + lifecycle | Core | §7, combat hitbox, §3 (student age), clans |
| **Lineage / successor + Memorial registry** | Core | §7, permadeath, clans, sensei-only arts |
| **World calendar / time** | Core | §6.12 festivals, §8.7 rhythm, §7 time-skips |
| **Missive / letterbox + delivery scheduler** | Corbeau | §3, §5, §4, §6, §8 — *everything social* |
| **Notice board** (one-to-many) | Corbeau | §3 classes, §5 missions, §6 ads, §8 events |
| **Mission entity + lifecycle** | ShinobiVillage | §5, the blend, teaching prestige |
| **Profession / station / recipe framework** | ShinobiVillage | §6.3 crafting, scrolls, gear, food, medicine |
| **Event / leaderboard engine** | ShinobiVillage | §6.7 sport, §6.12 festivals, §3 exams |
| **Housing / claims** | ShinobiVillage | §6.9, rent sink, a Missive address |

### 9.4 Architecture recommendation

Two new modules, plus Core additions — consistent with how ShinobiLearning/Sense were split out:

- **Corbeau** (new) — the messenger the Bible already named: Missive/letterbox, the notice board, the comm-seal, flares/alarm. Small, load-bearing, built first.
- **ShinobiVillage** (new) — the "life of Konoha" module: missions, the economy/professions/shops/market, housing, the event & festival engine, day-jobs, the slice-of-life venues. The big one, built in slices.
- **ShinobiCore** (extend) — the shared primitives: ryō wallet, age/body/scale, world calendar, lineage/Memorial. Core stays the single source of truth.
- **ShinobiAbilities** (extend) — the §2 mobility additions slot into the existing mobility module.
- **ShinobiLearning** (extend) — the §3/§4 Academy-experience and first-jutsu pieces extend the existing Academy.

*(Alternative: split Corbeau's board and ShinobiVillage's missions/economy further, or fold Corbeau into ShinobiVillage. I'd keep Corbeau separate — comms is referenced by everything and deserves a clean, stable home.)*

### 9.5 Cross-feature build order (each phase playable)

A single sequence across all seven parts, ordered so every phase ships something a player can *do*:

1. **Backbone — economy & comms.** Ryō wallet (Core) · Corbeau Missive v1 + notice board. *(Unblocks every social and economic system.)*
2. **The new-player spine.** Academy auto-enroll + reception clerk + the first-lesson nudge · tree-walk & water-walk · the nature-paper ceremony · the one-token first-jutsu claim · graduation → squad. *(The on-ramp — §8.6's first session & week become real.)*
3. **Purpose.** Mission desk + standing board + **Tora** · the squad comm-seal · gate/mission deployment travel. *(Need #4 lands; first ryō earned.)*
4. **Life anchors.** Ichiraku + onsen · fishing · chest-shop market · the profession framework (sealcrafter/chef/medic) · housing + rent. *(The ryō sink; the civilian game; the loop *rests*.)*
5. **Heartbeat & long game.** The event engine → a weekly fixture + one seasonal festival · Shunshin + grapple + the authored rooftop layer · age/body (`scale`) + retirement + light lineage. *(Rhythm, mobility joy, the lifecycle.)*
6. **Depth & intrigue.** Letter interception + Bingo Book · authored-epic missions · summon-mounts + travel-seals · breadth slice-of-life (games/arts/pets/day-jobs) · server time-skips.

### 9.6 The single vertical slice that proves the whole document

Don't build it all to test the thesis — build **one thread that touches every system once**:

> A new player is whitelisted and spawns at the Academy, **auto-enrolled** (§3). The reception clerk and the **board** point them at the climbing trees; they **tree-walk** for the first time and the village opens vertically (§2). Over a couple of sessions they finish the curriculum, channel the **chakra paper** (fire), and claim an **ember scroll** from the Library (§4). At a **graduation** ceremony a veteran ties on their headband and a Jōnin takes them into a **squad** (§3). That night the sensei **writes them a letter** (§1) — meet at the desk at eight. The squad takes the **Tora D-rank**, chases the cat across the rooftops, and splits their first **500 ryō** (§5). They spend it on **ramen at Ichiraku** with the squad (§6), and log off to a **festival flyer** on the board and a rivalry to settle (§8).
>
> **That one evening exercises Core, Corbeau, ShinobiVillage, Abilities/mobility and Learning — and every beat of the core loop — and the server authored none of it.** If that thread feels good, the whole design is validated.

### 9.7 Open questions to confront

Gathered by area, in the house style — the genuine forks left for you:

**Comms (§1):** personal summonable hawk vs. roost-only for newcomers? · ship letter **interception** in v1 or as a later intrigue layer? · confirm *all* OOC lives in the launcher (no IC/OOC toggle in-world)? · is the comm-seal the right "squad instant channel," and should it be fūinjutsu-flavoured or canon wireless-radio?

**Mobility (§2):** **combat-fair hitboxes vs. honest size trade-offs** (the big balance call, shared with §7)? · confirm the gate-sign-out + mission-deployment travel model over free teleport? · how much of the rooftop "assist" (ledge-grab) do we want vs. raw parkour?

**Academy (§3):** confirm the **hybrid** (self-paced floor + scheduled classes + promotions) over a pure cohort or pure rolling model? · **do we pay teachers a ryō stipend** (the Bible's open "do classes pay money")? · witnessed exam vs. self-paced exam floor — both, as recommended?

**First jutsu (§4):** nature reveal **at the Academy** (direction early) vs. **from the sensei** (canon, delayed)? · adopt the **one-token Library claim** so every graduate chooses a guaranteed first jutsu? · how hard should the first multi-attempt learn be (keep Bunshin-hard as a feature)?

**Missions (§5):** confirm the **chore→epic spectrum** with auto-verify only at the chore tier? · **partial/graded** payouts (echoing degrees-of-success)? · who may **author** (Jōnin+, or a mission-desk staff role)? · do dead characters **drop scrolls** as a mission/loot source (the Bible's open permadeath-looting question)?

**Economy & life (§6):** **player-to-player pricing vs. NPC-anchored** (hybrid recommended)? · profession depth — the **recipe+station framework** vs. free-form RP? · housing **instanced plots vs. a finite built village**? · which slice-of-life anchors first (I say food + onsen + fishing + sealcraft + housing)?

**Age & body (§7):** adopt **Model D** aging (opt-in + GM time-skips, no death-clock)? · does age **lightly lean skills** or stay **purely cosmetic** (safer)? · light **successor tag** vs. rich family trees? · **the minor-character policy** — staff must set this conservatively before §7 ships.

**Cross-cutting:** new modules **Corbeau + ShinobiVillage** vs. folding in? · **client-mod reliance budget** — how much of hand-signs, eye/size proportions, instruments, radar, photography leans on the mod vs. vanilla-safe fallbacks (carried over from Sense's open Q7, now bigger)? · how many **client-mod keybinds** can we claim across mobility + comms + sense before the scheme feels heavy?

### 9.8 What I'd lock vs. leave open

**Recommend locking now (low-regret, unblock the build):**
- Comms is **tiered + diegetic + OOC-in-launcher**; **Corbeau Missive is built first** (§1).
- Mobility is **learned, not ranked**; **tree-walk/water-walk are the Academy's world-opener**; **combat-fair hitboxes** by default (§2/§7).
- The Academy is the **hybrid** model with a **self-paced safety net** and **auto-enroll on first spawn** (§3).
- Jutsu are **pulled, not pushed**; every graduate gets a **nature reveal + one chosen first jutsu**; the Codex is a **library, not a checklist** (§4).
- Missions are a **senior's authoring tool on a chore→epic spectrum**; the **standing board is the solo safety net**; **Tora is the flagship first mission** (§5).
- Slice-of-life pays **money/reputation/belonging, never power**; lead with **food + onsen + fishing + sealcraft + housing**; **everything optional** (§6).
- Age/body is **identity & lifecycle, never a power gate**; aging is **Model D**; **lineage carries the name forward** (§7).
- The **ryō wallet + the scroll-as-hinge** wire the economy to the power curve (§6/§8).

**Leave open for you (genuine creative/policy forks):** the balance call on size/hitbox · paying teachers · the aging-skill lean vs. pure-cosmetic · housing instanced-vs-built · player-vs-NPC pricing · the client-mod reliance budget · and — importantly — **the minor-character policy**, which is yours and staff's to set.

### 9.9 Closing note

Everything in this document serves one belief from your brief: **the framework should equip the roleplay, never replace it.** So the systems here are deliberately *inert until a player or a senior reaches for them* — a desk that waits to be staffed, a board that waits to be read, a cat that waits to be chased, a letter that waits to be answered. The server's job is not to supply the story; it's to make the story **cheap to start and rich to play**, and then to get out of the way.

If there's a single sentence to take into the build, it's this: **build the places and the verbs, hand the authorship to your seniors, and trust the loop — because a new player who arrives as content and leaves as an author of it is a player who never really leaves.**

*— End of document. See the per-part build orders (§§1.10, 2.10, 3.10, 4.8, 5.10, 6.14, 7.8) for detail, and §9.5 for the cross-feature sequence. Confront the §9.7 questions and we lock the next layer.*











