# Mod analysis — jimsmineshaft 1.3.2 (mimic system)

Full reverse-engineering notes. Provenance: `docs/PROVENANCE.md`.

## 1. Big picture

Two halves in one jar:

- `net.mcreator.jimsmineshaft` (~1400 classes): Lethal-like horror dungeon —
  9 dimensions, ~129 mine decor blocks, guns, elevators/carts, ~50 horror
  mobs, 388 procedures. **Not reused** (except as a decor reference).
- `com.jim.mimic` (~200 classes): the mimic — a `Monster` (0.6×1.8) that
  copies a player's skin/inventory and plays human behaviours. **This is the
  port source.**

Per-tick order (`entity/mimicv3Entity.java:703`): movement clips →
`MimicPathController.tick()` → `perception.tick()` → `MimicLookController.tick()`
→ `MimicSequenceController.tick()` + `MimicRoutine.tick()` → walking gaze →
body-follows-head (>50°).

## 2. Movement-clip pipeline (the realistic-movement core)

Data: `movement/MovementClip.java:9` — `clipNumber, recordedAt,
durationTicks, supportBlockY, relativeBounds, traversedBlocks,
frames[]`; each `Frame` has relative `x,y,z`, `velocity*`, `bodyYaw`,
`headYaw`, `pitch`, `sprinting/crouching/swimming/fallFlying/onGround/jumped`.

Recording: `movement/MoveClipRecorder.java:41` — server tick per
`ServerPlayer`; auto-starts after 40 stopped ticks + movement on ground;
records 60–240 ticks (3–12 s); discards on teleport (>4 blocks), fly,
support-Y change, >12 s, or stop <3 s. Manual toggle via
`ToggleMovementRecordingPayload` (`network/…`, key `[`), saved to
`config/jimsmineshaft/<uuid>/movement_clips.json` via `MovementClipStore`.

Playback: `movement/MovementClipPlaybackController.java:36` —
`origin = entity pos`, `yawAdjustment = yBodyRot − frame0.bodyYaw`;
per frame: rotate offset, `moveTo(x,y,z,bodyYaw,pitch)`, apply
sprint/crouch/pose, `setDeltaMovement(velocity)`. Aborts on hurt or lost
ground support. `hasRoom()` pre-checks every frame's AABB for collisions +
solid support; `hasGroundSupport()` tolerates −0.05…+0.35 blocks.

Library: `movement/MovementClipStore.java:46` — player clips (`get/getAll`)
+ 4 prerecorded kinds (`meeting`, `suspicion`, `loaded`, `loaded_look`,
bundled under `data/mimic/prerecorded_movement/`, installed to
`config/jimsmineshaft/prerecorded_movement/<kind>/`). `playPrerecorded()`
shuffles + sorts by LRU (`usage.json`), skips clips with no room.

## 3. Behaviour orchestration

`MimicRoutine` (master): peaceful loop `CRAFT_WOODEN_TOOL` → `LOITER`
(1200–3600 ticks) → `MINE_TREE / SEARCH_CHESTS / CRAFTING_TABLE /
BREAK_GRASS / MOVEMENT_CLIP` → `STAND` (`MimicRoutine.java:292`). Horror path
(first-look → hunt timer → `followBreaking` → Paul/MrBug transformation) is
**excluded** from this port.

`MimicMovementController` sequences used here:

| sequence | behaviour |
|---|---|
| `LOADED_MOVEMENT` | 1 of 25 `loaded` clips; swivel body 6°/tick, head 9°/tick, pitch 4°/tick to frame0 (max 60 ticks), then play |
| `LOADED_LOOK` | 1–3 `loaded_look` clips, yaw/pitch only, stationary |
| `MOVEMENT_CLIP` | replay of the mimicked player's own clip, 2400-tick cooldown |
| `MEETING` | **auto once** on first direct look (`tryFirstMeetingClip`, gaze dot ≥ cos 10°), + `clipPlay greeting <n>` |
| `SUSPICION` | **never auto** — only `clipPlay suspicion <n>` (free extension point) |

JimsMine idle slot: 12.5 % `PLAYER_STARE` (40–120 ticks, ≤30 blocks, LOS),
else 60 % movement / 40 % look (`startJimsMineIdleClip`, `MimicRoutine.java:368`).
Post-loiter: 60 % `LOADED_MOVEMENT` (`tryStartLoadedMovement`).

## 4. Pathing (reference for a future procedural port)

- `MimicPathController` + `MimicPathCommand`: GOTO/GOTO_NEAR/FOLLOW/AVOID/STOP,
  10-tick repath, deadbands (`moveNear`: range+0.75 / ΔY≤2; FOLLOW: stop inside
  range), anti-oscillation (5 swaps → sprint/refresh). Destructive fallback
  (break/pillar) exists but is **not** ported.
- `MimicAmphibiousPathNavigation`: water forbidden first, fallback malus 32;
  opens doors; Y-clamp in JimsMine.
- `NavigableLandScanner`: BFS for connected land (radius 100, ≥41 blocks),
  1024 positions/tick budget; recovery = `goToBreaking` nearest land.
- `SequenceWorldChecks.findStandingPosition`: feet+head collision-free,
  support collision below.
- LOITER recipe: looks 0–4 × 60–300 ticks (player stare 10/20/40/60 % by
  focus 0–3) → destination radius 4 (±4 Y), 24 tries, ≤2 path builds with
  `canReach` → prepare 5–15 ticks → `goNear` range 1, speed 1.0 (1.1 + sprint
  50 %), timeout 400 ticks, arrival 1.75. FOLLOW: sprint >25, deadband 6 (or
  range), refresh 20 ticks, 30 s–3 min, arrival abandon 90 s, LOS in travel mode.

## 5. Rendering / audio / network (reference)

- Renderer: `mimicv3Renderer` reuses vanilla `PlayerModel` (wide+slim) +
  `GameProfile` skin + armor/hand layers — the pattern for a fake player.
  Horror face + voice-chat speaker icon excluded.
- PlayerAnimationAPI: Bedrock JSON (`playeranimations1/2.json`) → `PlayerBone`
  keyframes + mini-Molang, applied via mixins. Kept as an optional idea.
- Audio: full mic → chunked upload → spatial OGG playback ("mimic speaks with
  a player's voice"). **Excluded** — useless for mute bots.
- Payloads kept conceptually: none needed for movement sync (clips are files,
  selection is server-side). Only `ToggleMovementRecordingPayload` inspired the
  record path.

## 6. Config / setup

`Config.java` is an empty MCreator template. Real config:
`setup/MimicSetupStore` — `spawnMode` (default `PAUL_MODE`), hunt minutes,
proximity voice radius 40 (20–50). Spawn rules: `MimicAutospawner` (ring 8–50,
safe column ±24, unseen check cone 10° + raycast, `canReach` path in mines),
`PlayerKidnapping` (unseen-swap, 19 s window). Not ported; bots are spawned by
the operator instead.
