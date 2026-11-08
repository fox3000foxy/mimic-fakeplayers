# mimic-fakeplayers

Fake multiplayer bots with realistic human-like movement — a TypeScript/Mineflayer
port of the movement system from the `jimsmineshaft` mod's Mimic (`com.jim.mimic`).

Instead of pathfinding everywhere, the bots **replay recorded human movement**:
per-tick position/yaw/pitch/state clips captured from real players, plus the
selection/loo­k policies that made the original entity feel alive.

## Layout

- `packages/bot/` — the port (`src/`, `scripts/`, `examples/`)
  - `src/clips/` — clip model, CSV store, playback math (exact port)
  - `src/behavior/` — `ClipPlayer` (20 Hz replay), `ClipLibrary` (LRU), idle loop (60/40)
- `clips/` — 85 extracted clips, 14 052 frames, 7 CSV + `summary.json`
- `docs/` — `ANALYSIS.md` (full mod analysis), `PORTING.md` (fidelity notes), `PROVENANCE.md` (source hash)

## Quick start

```bash
npm install
npm run verify      # offline: parses all CSVs, checks vs summary.json
npm run typecheck   # tsc --noEmit
npm run build       # tsc -> packages/bot/dist

# Against a test server (default localhost:25565):
MC_HOST=localhost MC_PORT=25565 MC_USERNAME=fakeplayer1 npm run example:idle
```

## Design (one paragraph)

`MovementClip` frames are relative positions + body/head yaw + pitch + flags per
tick. Playback = `origin + rotate(offset, yawAdjustment)` per frame with
`yawAdjustment = bodyYaw − frame0.bodyYaw` — exactly the mod's math
(`docs/ANALYSIS.md` §2). Clip choice is least-recently-used with 60 % movement /
40 % look (`MimicRoutine.startJimsMineIdleClip`). The mod teleports; bots walk —
see `docs/PORTING.md` for the fidelity trade-offs and the TODO list
(room check, jumps, swivel alignment, procedural LOITER/FOLLOW).

## Branches

- `main` — this port + clips + docs (no third-party code)
- `reference/decomp` — verbatim CFR decompilation + analysis context for reference

## Imitation learning: do we need it?

Short answer: replay **is** imitation learning (non-parametric). A learned model
only helps *above* the clip level. Details in `docs/PORTING.md` ("Should we
train a model?").

- Don't learn what replay already does exactly (low-level trajectories).
- Do consider learning the **selection policy** (which clip, when) — the mod's
  hardcoded 60/40 + cooldowns is the weakest link for believability.
- Real data beats synthetic data: a genetic algorithm scoring "similar to
  existing clips" cannot invent new behaviour (see `docs/PORTING.md`). It only
  resamples your own fitness function — if that function were good enough, you
  wouldn't need IL at all. Cheap augmentation (yaw rotation, mirroring,
  time-scaling, stitching compatible clips) gives you volume for free; only
  recording real players gives you diversity.
- The mod ships its own data-collection tool: `MoveClipRecorder` (auto-records
  any player standing still 40 ticks then moving, 3–12 s clips, saved to
  `config/jimsmineshaft/<uuid>/movement_clips.json`). Or record without the mod:
  a Mineflayer spectator bot logging player poses per tick produces the same
  schema.
