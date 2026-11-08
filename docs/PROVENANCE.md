# Provenance

Source artifact: `6435kbn.jar` (NeoForge 1.21.1 mod, `modId: jimsmineshaft`,
version `1.3.2-mc1.21.1`, MCreator-generated + `com.jim.mimic` sources).

- SHA-256: `00993cf6c0280e200a187752486b2ebdd25d561f3ae1d6a3b5555034521ac5f4`
- Size: ~33 MB, 4925 files, 1589 classes
- Decompiled with: CFR 0.152 (`java -jar tools/cfr.jar <class> --outputdir decompiled`)

## What was extracted (committed)

`clips/` — movement recordings, 1 CSV per bundled JSON file:

| file | kind | clips | frames |
|---|---|---|---|
| `loaded__loaded_movement_clips.csv` | loaded | 25 | 4675 |
| `loaded_look__loaded_look_clips.csv` | loaded_look | 20 | 6133 |
| `meeting__meeting_clips_1-5.csv` | meeting | 4 | 313 |
| `meeting__meeting_clips_9-27.csv` | meeting | 17 | 1321 |
| `meeting__meeting_clips_second_set_1-4.csv` | meeting | 4 | 314 |
| `suspicion__suspicion_clips_1-9.csv` | suspicion | 9 | 761 |
| `suspicion__suspicion_clips_second_set_1-6.csv` | suspicion | 6 | 535 |
| `summary.json` | — | **85** | **14052** |

CSV schema:
`clip,tick,x,y,z,velX,velY,velZ,bodyYaw,headYaw,pitch,sprint,crouch,swim,fly,onGround,jumped`

Positions are relative to the clip start (meters/blocks); yaws in degrees;
booleans as 0/1. Source JSON: `data/mimic/prerecorded_movement/<kind>/*.json`
inside the jar.

## What was NOT committed (reproducible)

- `6435kbn.jar` itself (third-party artifact, kept out of git)
- `classes/`, `decompiled/`, `data-tmp/`, `tools/cfr.jar`
  → available on branch `reference/decomp` (+ tag `reference/decomp-jar-sha…`)
  with the exact jar hash above. To regenerate:
  `unzip 6435kbn.jar -d classes && java -jar tools/cfr.jar <class> --outputdir decompiled`

## Legal note

The jar is a third-party mod (MCreator template header, no license field in
`neoforge.mods.toml`). Only short factual data (recorded trajectories) and
original re-implementation code are committed on `main`; the verbatim
decompilation lives on the separate `reference/decomp` branch for analysis.
If you are the mod author and object, open an issue.
