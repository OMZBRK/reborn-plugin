# PATH2_NOTES.md — Path Two ("Flux") rework notes

*Phase 0 baseline, 2026-07-03, branch `rework/path-two`. All findings from [MobilityPathTwoModule.java](../../V1/ShinobiAbilities/src/main/java/com/reborn/shinobiabilities/mobility/MobilityPathTwoModule.java) (456 lines, structure exactly as the prompt's verified surface).*

---

## Suspect 1 — unbounded air speed: **CONFIRMED**, numerically

`airStrafe` (lines 226-259) is additive Quake accel toward the look wish-dir:
- Target `wishSpeed = air-wish-speed(0.7) · (1 + m · air-wish-momentum(0.6))` — up to **1.12/tick**, a flat config target.
- Per tick it ADDS `min(air-accel·(1+m·1.2), wishSpeed − curAlongWish)`; the comment says it outright: "It never reduces speed."
- The overall clamp is **`air-max-speed = 1.7` — flat config, not derived from momentum.**
- `curAlongWish` is the dot along wish, so speed *perpendicular* to wish is invisible to the brake condition — turning mints extra speed (classic strafe-jump gain) on top of the explicit adds.
- Each running leap also *adds* energy: `nh = dir·(hspeed + power)` (cap `leap-max-h = 1.5`).

Meanwhile max ground speed ≈ vanilla-run · (1 + 0.23 + 0.76) ≈ **0.43/tick** — the air cap is ~4× the ground cap. "Weak on ground, runaway in air" is exactly this shape.

**Bonus root cause for "ground feels weak": the momentum accrual gate contradicts the module's own doctrine.** `applyFlux` gates the ramp on `hspeed > 0.06` where `hspeed` comes from **`p.getVelocity()`** (line 157-163) — the very value the module's own comments (lines 74-75, 118-119) document as *near-zero/stale for WASD-driven players*. Momentum therefore under-accrues during normal running; the fix is gating on `motionH(p)` (the position-delta tracker built for exactly this).

## Suspect 2 — impulse seeding: **CONFIRMED**, but the loop is richer than "reads getVelocity"

`doLeap` seeds from `motionH` (position deltas — already the right *kind* of source), **but position deltas contain wall-rebound junk**, and two mechanisms turn that junk into the loop:

1. **The dash branch** (lines 288-294): any motion whose dot with look is `< dash-forward-threshold (0.5)` — including a tiny backward rebound delta off a wall — becomes a **committed flat dash at 0.85** along that junk direction with `dashing` set, which **disables air control for the entire airtime**. That is precisely "backward leap + stolen aircontrol."
2. **The air-strafe wish inversion** (lines 241-245): when travel·wish `< −air-backward-threshold (0.3)`, wish is multiplied by −1 so air control *actively sustains backward motion*. After a wall reversal, this feeds the backward state instead of letting the player steer out of it.

Also: `doLeap`'s no-motion fallback keeps `getVelocity()` horizontal (line 280), and `onFall`'s roll re-launches along `motionH` — both minor junk-propagation paths to clean up in Phase 2. Note the prompt's "`backward-mult`-driven reverse-launch path" is drift: `backward-mult (0.7)` is only a *ground speed* multiplier in `applyFlux`; the real reverse-launch machinery is the dash branch + wish inversion above. **Deliberate backward/strafe leaps (S-run leap back) are a documented feature** — Phase 2 must kill the *rebound-seeded* backward launch while deciding what happens to the intentional one (input-wish seeding naturally preserves it, since held-S intent is real input).

**Debug capture:** `mobility.path-two.debug-leap` logging exists (lines 311-317) and prints motion/look/pitch/velocity per leap — the wall-loop numbers land in the console when the maintainer runs the repro (run at a wall, spam space); headless I can only confirm the mechanism from code, which the two paths above do.

## Current cfg inventory (all under `mobility.path-two.`)

`accel-per-tick` .05 · `friction-per-tick` .06 · `backward-mult` .7 · `strafe-mult` .85 · `base-speed-bonus` .23 · `momentum-speed-bonus` .76 · `base-jump-bonus` .12 · `momentum-jump-bonus` .25 · `step-height-bonus` .45 · `ascent-gravity-reduce` .18 · `air-min-speed` .12 · `air-backward-threshold` .3 · `air-wish-speed` .7 · `air-wish-momentum` .6 · `air-accel` .06 · `air-accel-momentum` 1.2 · `air-max-speed` 1.7 · `leap-min-speed` .08 · `dash-forward-threshold` .5 · `dash-speed` .85 · `dash-up` .36 · `leap-max-h` 1.5 · `leap-air-lock-ms` 350 · `leap-up-base` .42 / `leap-up-look` .55 / `leap-power` .45 / `leap-up-hcut` .6 · `dj-up-base` .6 / `dj-up-look` .6 / `dj-power` .6 · `slide-momentum-threshold` .6 / `slide-boost` .3 / `slide-duration-ms` 800 / `slide-exit-speed` .14 · `roll-min-fall-distance` 4.0 / `roll-forward-speed` .55 · `debug-leap` false. *(Phase 1-5 additions will be appended here.)*

## Structure notes for the rework

- Velocity writers today: `airStrafe` (per air tick), `doLeap`, `doSlide`, `onFall` roll — plus the attribute layer. Phase 5's "one air state per tick" consolidates the first of these; leap/slide/roll are event-driven one-shots.
- `setMovementChecksExempt(!onGround || sliding)` each tick — keep.
- `reset()` already strips all four keyed mods + run + flight ✓; water/KO/path-switch handled via `active()` + tick-loop reset ✓ (Phase 5 verifies death/logout).
- No wall geometry is queried anywhere today ✓ — the constraint is about not *adding* any.


## Post-rework cfg (Phases 1-5, all under `mobility.path-two.`)

**New:** `momentum-min-motion` .03 · `air-turn-rate` .10 · `air-turn-momentum` .5 · `air-cap-base` .30 · `air-cap-momentum` .17 · `air-overspeed-bleed` .012 · `up-look-threshold` 25 · `up-tilt-ease` .10 · `up-base-lift` .02 · `up-max-vy` .9 · `up-max-rise` 1.1 · `up-budget-decay` .012 · `up-cancel-damp` .35 · `ground-grace-ticks` 3 · `down-look-threshold` 35 · `dive-ease` .18 · `dive-accel` .05 · `dive-max-speed` 1.8 · `land-damping` .15 · `land-momentum-keep` .4

**Changed defaults:** `accel-per-tick` .05→.08 · `base-speed-bonus` .23→.35

**Retired:** `air-min-speed`, `air-backward-threshold`, `air-wish-speed`, `air-wish-momentum`, `air-accel`, `air-accel-momentum`, `air-max-speed`, `dash-forward-threshold`, `dash-speed`, `dash-up`

**Tuning guide:** ground punch = `base-speed-bonus`/`momentum-speed-bonus`/`accel-per-tick`; air ceiling = the two `air-cap-*`; steering agility = `air-turn-rate`; rise strength/length = `up-tilt-ease`/`up-max-rise`/`up-budget-decay`; pump sharpness = `up-cancel-damp`; dive commitment = `dive-ease`/`dive-accel`; plant hardness = `land-damping`/`land-momentum-keep`. All inline-cfg → live on next tick/ride, no config regen.

## Momentum grace/decay tune (branch tune/path-two-momentum, 2026-07-03)

**New keys:** `run-speed-target` 1.05 (sustained bonus at full momentum — midpoint of pre-rework 0.99 / rework 1.11) · `run-base-fraction` 0.33 (standing-start share of the target) · `momentum-floor` 0.35 (EFFECTIVE minimum while the run is live and within grace — re-jump pop) · `momentum-decay-per-tick` 0.008 (gentle in-grace air bleed) · `momentum-grace-ms` 3500 (one continuous airborne stretch; the clock resets on SOLID ground contact — Option A) · `over-grace-decay-per-tick` 0.04 (cliff-case drain past the floor toward zero)

**Retired:** `base-speed-bonus`, `momentum-speed-bonus` (folded into `run-speed-target`/`run-base-fraction`). `friction-per-tick` now applies on GROUND only.

**The four feel dials:** speed = `run-speed-target`; dead re-jumps → raise `momentum-floor`; chain dies too soon → raise `momentum-grace-ms`; cliff float → raise `over-grace-decay-per-tick`.

## Dash anchor tune (branch tune/path-two-dash, 2026-07-03)

**New keys:** `dash-speed-scale` 2.0 (burst multiplier above the run-speed anchor — the leap fires hot, the overspeed bleed carries it back to run pace through the arc; 1.0 = strict parity) · `dash-reach` 1.8 (air-time stretch of the running dash's flat-look arc — the reach dial)

**Changed defaults:** `air-cap-momentum` 0.17→0.28 (the cap at full momentum now MATCHES sustained run pace ~0.58 b/t, so the anchored dash is carried without bleed; previously air under-delivered run speed ~20%)

**Model:** running leap (the dash) launches at `momentumAirCap(effMomentum) · dash-speed-scale` — the same number as the air-strafe bound, tracking `run-speed-target`; `leap-power` now applies only to the run-OFF double-jump. Cold dash pop = `momentum-floor` (grace tune). Reach dial: `dash-reach` (air-time), never speed. Chains stay at run pace inside the grace window.