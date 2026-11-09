# Porting notes — Mimic movement → Mineflayer bots

## Fidelity map

| Original (`com.jim.mimic`) | This port (`packages/bot`) | Fidelity |
|---|---|---|
| `MovementClip` record | `src/clips/types.ts` | 1:1 (field-for-field) |
| `MovementClipStore` CSV/JSON read | `src/clips/store.ts` (`loadClipCsv`) | same schema; bounds recomputed on load |
| `Mth.wrapDegrees` | `wrapDegrees` (`playback.ts`) | exact |
| `rotate(x,y,z,deg)` | `rotateOffset/rotateFrame` | exact |
| `tick()` pose math | `poseForFrame` | exact |
| LRU selection (`usage.json`) | `ClipLibrary` (in-memory LRU) | same policy, not persisted |
| 60/40 idle slot | `runIdleLoop` | exact probabilities |
| `entity.moveTo` per tick | `ClipPlayer.stepToward` (walk 1 tick + `jump` on `jumped` frames) | approximate: vanilla physics carries the arc; sprint needs food+forward so sprint clips run slower than recorded |
| `hasRoom` / `hasGroundSupport` | `src/behavior/room-check.ts` (`checkClipRoom`) | ported with documented approximations (`isFaceSturdy` → any solid shape; unknown chunks fail-safe). `RoomCheckBot` interface keeps it testable without a server; `scripts/verify-room-check.ts` covers wall/gap/jump/unloaded cases |
| `LOADED_*` swivel alignment | `src/behavior/align.ts` (`alignToClip`, opt-in via `ClipPlayer` `align: true`) | body+head share one yaw (bot has no separate body yaw): 6°/tick yaw, 4°/tick pitch, 1.5° epsilon + 1 notch tolerance, 60-tick forced start. Same tick counts as the original |
| LOITER/FOLLOW procedural | **not ported yet** | TODO (`docs/ANALYSIS.md` §4 has the recipe) |
| horror, hunt, audio, rendering | excluded by design | — |

## Key difference: teleport vs walking

The mod teleports the entity to each frame pose (`moveTo`), so clips always
track perfectly, including jumps and sprint-jumps. A Mineflayer bot is a
normal client: it must *walk* to each pose. `ClipPlayer` therefore faces the
movement direction and walks `forward` for one tick per frame.

Consequences:

- Flat ground: tracks well (clips are human-speed, ≤ ~0.7 blocks/tick).
- Jumps (`jumped: true`, especially `meeting` clips with 3–7 jumps): the bot
  will lag or cut corners — add `bot.setControlState('jump', true)` on jump
  frames (left as a tuning hook in `ClipPlayer`).
- Sprint frames: Mineflayer sprint needs food + forward; `setControlState('sprint')`
  is best-effort. Expect slower sprint clips.
- Collisions: without `hasRoom`, a clip played into a wall will desync. Port
  the room check (AABB sweep via `bot.world.getCollisionBoxes`) before
  considering this production-ready.
- Yaw: `bot.look(yaw, pitch)` sets head yaw; body yaw follows via server.
  The original sets both independently — close enough visually.

## Suggested next steps

1. ~~Room/ground pre-check per clip (`hasRoom` + `hasGroundSupport`).~~ Done (`room-check.ts`).
2. ~~Jump handling on `jumped` frames.~~ Done (impulse press in `stepToward`).
3. ~~Swivel alignment before playback (6°/tick body, 9°/tick head, 60-tick cap).~~ Done (`align.ts`, opt-in `align: true`): 6°/tick yaw + 4°/tick pitch, epsilon 1.5° + 1 notch, forced start at 60 ticks. Same tick counts as the original; single yaw (bot limitation).
4. Procedural LOITER/FOLLOW (`ANALYSIS.md` §4) for between-clip behaviour.
5. `suspicion` auto-trigger (e.g. on sound without LOS) — the mod never wired it.
6. Persist LRU usage to disk (`usage.json` equivalent).
7. ~~Live test against a real server.~~ Done (`test-server/` + `examples/live-check.ts`):
   flat-world results — `loaded#3`: mean dev 6 cm; `meeting#1`: mean 33 cm,
   max 85 cm, 13.29/13.41 blocks tracked (99 %), 4 jumps cleared.

## Should we train a model?

Replay is already imitation learning — non-parametric, zero approximation error.
A learned model only makes sense where replay or hand-coded rules hit their
ceiling:

**Don't learn (replay wins):**

- Low-level trajectories. Any behavioral-cloning model trained on these clips
  just re-approximates `poseForFrame`, with compounding error on top.
- Anything where the dataset has no coverage: 14k frames ≈ 12 min, flat ground
  only (Δy = 0 everywhere). No model generalizes from that to stairs, doors,
  water, combat strafing.

**Do consider learning:**

- The **selection policy** (which clip, when, with what cooldown). The mod's
  60/40 split + fixed cooldowns + hardcoded triggers is the least believable
  part. Even a contextual bandit over game state (nearby players, noise, LOS,
  time-of-day) would beat it — and needs far less data than trajectory BC.
- **Clip adaptation**: deforming a clip to fit blocked terrain instead of
  rejecting it (`hasRoom` fail). This is style-constrained motion editing; a
  generative model (or even trajectory optimization with a "stay close to the
  demo" cost) fits here.

**Genetic algorithm to grow the dataset — honest assessment:**

- A GA optimizing "similar to existing clips + coherent" **adds no information
  about human behaviour**. The model would learn your fitness function, not
  humans. And if your fitness function captured "human-like" well enough to
  generate data, you could select/steer with it directly and skip IL entirely.
- Cheap augmentation already gives volume for free, no GA needed: yaw rotation
  (already free via `yawAdjustment`), mirroring, time resampling, concatenating
  end-compatible clips, small positional noise.
- The one legitimate use of evolutionary/search methods here: **stitching**
  (finding blendable clip pairs/transitions to build longer sequences) and
  **terrain adaptation** (mutate a clip until it fits new geometry while
  staying close to the demo). Both solve search problems, not data problems.
- For genuinely new behaviour (slopes, doors, reactions to others), there is
  no substitute: record real players. The mod's `MoveClipRecorder` does exactly
  that — or log poses with a Mineflayer spectator bot on any server, no mod
  required.
