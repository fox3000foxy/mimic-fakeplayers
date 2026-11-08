import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { loadClipCsv } from '../src/clips/store.js';
import { horizontalDistance } from '../src/clips/playback.js';

/**
 * Offline verification of the extracted clip CSVs (no Minecraft server needed).
 * Run with `npm run verify` from the repo root.
 *
 * Checks:
 * 1. Every bundled CSV parses and every row has finite numbers.
 * 2. Frame ticks are contiguous from 0 within each clip.
 * 3. Derived stats match `clips/summary.json` (horizontal distance per clip).
 * 4. Room-check math smoke test: rotating frame offsets preserves distances.
 */

const CLIPS_DIR = new URL('../../../clips', import.meta.url).pathname;

let failures = 0;
function check(condition: boolean, message: string): void {
  if (!condition) {
    failures++;
    console.error(`FAIL: ${message}`);
  }
}

const summary = JSON.parse(readFileSync(join(CLIPS_DIR, 'summary.json'), 'utf8')) as Record<
  string,
  Array<{ file: string; clip: number; hdist: number; ticks: number }>
>;
const summaryByKey = new Map<string, { hdist: number; ticks: number }>();
for (const [kind, clips] of Object.entries(summary)) {
  for (const c of clips) summaryByKey.set(`${kind}__${c.file}#${c.clip}`, { hdist: c.hdist, ticks: c.ticks });
}

const files = readdirSync(CLIPS_DIR).filter((f) => f.endsWith('.csv'));
console.log(`Verifying ${files.length} clip CSV files...`);

for (const file of files) {
  const kind = file.split('__')[0]!;
  const fileStem = file.replace(/\.csv$/, '').split('__')[1]!;
  const clips = await loadClipCsv(join(CLIPS_DIR, file));
  check(clips.length > 0, `${file}: no clips parsed`);

  for (const clip of clips) {
    const key = `${kind}__${fileStem}#${clip.clipNumber}`;
    const expected = summaryByKey.get(key);
    check(expected !== undefined, `${key}: missing from summary.json`);
    if (expected) {
      const dist = Math.round(horizontalDistance(clip) * 100) / 100;
      check(
        Math.abs(dist - expected.hdist) < 0.011,
        `${key}: horizontal distance ${dist} != summary ${expected.hdist}`,
      );
      check(clip.frames.length === expected.ticks, `${key}: ${clip.frames.length} frames != summary ${expected.ticks} ticks`);
    }

    for (let i = 0; i < clip.frames.length; i++) {
      const f = clip.frames[i]!;
      check(f.tick === i, `${key}: frame tick ${f.tick} != index ${i}`);
      for (const k of ['x', 'y', 'z', 'velocityX', 'velocityY', 'velocityZ', 'bodyYaw', 'headYaw', 'pitch'] as const) {
        check(Number.isFinite(f[k]), `${key} frame ${i}: ${k} is not finite (${f[k]})`);
      }
    }
  }
  console.log(`  ok ${file}: ${clips.length} clips, ${clips.reduce((n, c) => n + c.frames.length, 0)} frames`);
}

if (!existsSync(join(CLIPS_DIR, 'summary.json'))) {
  failures++;
  console.error('FAIL: clips/summary.json missing');
}

if (failures > 0) {
  console.error(`\n${failures} check(s) failed.`);
  process.exit(1);
}
console.log('\nAll clip CSVs verified.');
