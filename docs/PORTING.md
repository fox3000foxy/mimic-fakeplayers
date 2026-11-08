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
| `entity.moveTo` per tick | `ClipPlayer.stepToward` (walk 1 tick) | **approximate** (see below) |
| `hasRoom` / `hasGroundSupport` | **not ported yet** | TODO |
| `LOADED_*` swivel alignment | **not ported yet** | TODO |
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

1. Room/ground pre-check per clip (`hasRoom` + `hasGroundSupport`).
2. Jump handling on `jumped` frames.
3. Swivel alignment before playback (6°/tick body, 9°/tick head, 60-tick cap).
4. Procedural LOITER/FOLLOW (`ANALYSIS.md` §4) for between-clip behaviour.
5. `suspicion` auto-trigger (e.g. on sound without LOS) — the mod never wired it.
6. Persist LRU usage to disk (`usage.json` equivalent).
