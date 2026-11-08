import { createReadStream } from 'node:fs';
import { createInterface } from 'node:readline';
import type { ClipKind, MovementClip } from './types.js';

/**
 * Load a `MovementClip` from one of the CSV files in `clips/`.
 *
 * CSV layout (see scripts/verify-clips.ts for the authoritative schema):
 * `clip,tick,x,y,z,velX,velY,velZ,bodyYaw,headYaw,pitch,sprint,crouch,swim,fly,onGround,jumped`
 *
 * Mirrors `MovementClipStore` (`com.jim.mimic.movement.MovementClipStore`):
 * clips are 1-based (`clipNumber`) inside their file, exactly like the
 * original per-player `movement_clips.json` library.
 */
export async function loadClipCsv(path: string): Promise<MovementClip[]> {
  const clips = new Map<number, MovementClip>();

  const rl = createInterface({ input: createReadStream(path), crlfDelay: Infinity });
  let header: string[] | null = null;
  for await (const line of rl) {
    if (!line.trim()) continue;
    const cells = parseCsvLine(line);
    if (header === null) {
      header = cells;
      continue;
    }
    const row: Record<string, string> = {};
    header.forEach((h, i) => {
      row[h] = cells[i] ?? '';
    });

    const clipNumber = Number(row['clip']);
    let clip = clips.get(clipNumber);
    if (!clip) {
      clip = {
        clipNumber,
        recordedAt: '',
        durationTicks: 0,
        supportBlockY: 0,
        relativeBounds: { minX: 0, minY: 0, minZ: 0, maxX: 0, maxY: 0, maxZ: 0 },
        traversedBlocks: [],
        frames: [],
      };
      clips.set(clipNumber, clip);
    }

    const f = {
      tick: Number(row['tick']),
      x: Number(row['x']),
      y: Number(row['y']),
      z: Number(row['z']),
      velocityX: Number(row['velX']),
      velocityY: Number(row['velY']),
      velocityZ: Number(row['velZ']),
      bodyYaw: Number(row['bodyYaw']),
      headYaw: Number(row['headYaw']),
      pitch: Number(row['pitch']),
      sprinting: row['sprint'] === '1',
      crouching: row['crouch'] === '1',
      swimming: row['swim'] === '1',
      fallFlying: row['fly'] === '1',
      onGround: row['onGround'] === '1',
      jumped: row['jumped'] === '1',
    };
    clip.frames.push(f);

    const b = clip.relativeBounds;
    if (clip.frames.length === 1) {
      b.minX = b.maxX = f.x;
      b.minY = b.maxY = f.y;
      b.minZ = b.maxZ = f.z;
    } else {
      b.minX = Math.min(b.minX, f.x);
      b.minY = Math.min(b.minY, f.y);
      b.minZ = Math.min(b.minZ, f.z);
      b.maxX = Math.max(b.maxX, f.x);
      b.maxY = Math.max(b.maxY, f.y);
      b.maxZ = Math.max(b.maxZ, f.z);
    }
  }

  const result = [...clips.values()].sort((a, b) => a.clipNumber - b.clipNumber);
  for (const clip of result) clip.durationTicks = clip.frames.length;
  return result;
}

/** Minimal CSV parser for our own simple, quote-free files. */
function parseCsvLine(line: string): string[] {
  return line.split(',');
}

/** Resolve the CSV path for a bundled kind + source file stem. */
export function bundledClipPath(kind: ClipKind, fileStem: string): string {
  return new URL(`../../../../clips/${kind}__${fileStem}.csv`, import.meta.url).pathname;
}
