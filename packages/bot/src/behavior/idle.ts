import type { Bot } from 'mineflayer';
import type { ClipKind, MovementClip } from '../clips/types.js';
import { loadClipCsv } from '../clips/store.js';

/**
 * Least-recently-used clip selector.
 *
 * Ports `MovementClipStore.playPrerecorded` selection policy: shuffle, then
 * sort by last-used time (`usage.json` in the original) so clips rotate
 * instead of repeating. Room checks (`hasRoom`) are the caller's job — see
 * `docs/PORTING.md`.
 */
export class ClipLibrary {
  private clips: MovementClip[] = [];
  private lastUsed = new Map<number, number>();
  private playCount = new Map<number, number>();

  private constructor(readonly kind: ClipKind) {}

  static async load(kind: ClipKind, csvPath: string): Promise<ClipLibrary> {
    const lib = new ClipLibrary(kind);
    lib.clips = await loadClipCsv(csvPath);
    return lib;
  }

  get size(): number {
    return this.clips.length;
  }

  /** Pick the least-recently-used clip (random tiebreak), without marking it. */
  peek(random: () => number = Math.random): MovementClip | null {
    if (this.clips.length === 0) return null;
    const shuffled = [...this.clips].sort(() => random() - 0.5);
    shuffled.sort((a, b) => (this.lastUsed.get(a.clipNumber) ?? Number.MIN_SAFE_INTEGER) - (this.lastUsed.get(b.clipNumber) ?? Number.MIN_SAFE_INTEGER));
    return shuffled[0] ?? null;
  }

  /** Peek and record usage (mirrors `UsageCatalog.markUsed`). */
  next(random?: () => number): MovementClip | null {
    const clip = this.peek(random);
    if (!clip) return null;
    this.lastUsed.set(clip.clipNumber, Date.now());
    this.playCount.set(clip.clipNumber, (this.playCount.get(clip.clipNumber) ?? 0) + 1);
    return clip;
  }

  timesPlayed(clipNumber: number): number {
    return this.playCount.get(clipNumber) ?? 0;
  }

  getByNumber(clipNumber: number): MovementClip | null {
    return this.clips.find((c) => c.clipNumber === clipNumber) ?? null;
  }
}

export interface IdleBotOptions {
  bot: Bot;
  movement: ClipLibrary;
  look: ClipLibrary;
  /** Probability of picking a movement clip over a look clip. Default 0.6 (mod). */
  movementChance?: number;
  /** Random source (seed it for reproducible demos). Default Math.random. */
  random?: () => number;
  /** Called when the bot should pick a *procedural* idle action instead. */
  onProceduralIdle?: () => Promise<void>;
}

/**
 * Idle loop ported from `MimicRoutine.startJimsMineIdleClip`:
 * 60% movement clip, 40% look clip(s).
 */
export async function runIdleLoop(options: IdleBotOptions, play: (clip: MovementClip) => Promise<unknown>): Promise<never> {
  const { movement, look, movementChance = 0.6, random = Math.random } = options;
  for (;;) {
    const chooseMovement = random() < movementChance;
    const first = chooseMovement ? movement.next(random) : look.next(random);
    const fallback = chooseMovement ? look.next(random) : movement.next(random);
    const clip = first ?? fallback;
    if (clip) {
      await play(clip);
    } else if (options.onProceduralIdle) {
      await options.onProceduralIdle();
    } else {
      await options.bot.waitForTicks(20);
    }
  }
}
