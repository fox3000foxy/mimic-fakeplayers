import type { Bot } from 'mineflayer';
import type { MovementClip } from '../clips/types.js';
import { degToRad, radToDeg, wrapDegrees } from '../clips/playback.js';

/**
 * Swivel alignment before clip playback — port of the `LOADED_MOVEMENT` /
 * `LOADED_LOOK` alignment phase (`MimicMovementController$LOADED_MOVEMENT.tick`,
 * pre-playback branch).
 *
 * The original turns the entity toward the clip's first frame before playing:
 * body 6°/tick, head 9°/tick, pitch 4°/tick, ready when all within 1.5°,
 * forced start after 60 ticks ("to prevent a movement lock").
 *
 * Bot adaptation (documented, see docs/PORTING.md):
 * - A Mineflayer bot exposes a single yaw (`bot.look`), so body and head share
 *   one alignment speed: the body's 6°/tick (the visible turn rate).
 * - `bot.look` quantizes to sensitivity notches (~0.2°); the 1.5° epsilon stays
 *   reachable, the final snap lands within one notch.
 * - One step per tick (50 ms), like the original: the turn itself is visible
 *   and human-paced instead of an instant snap.
 */

export interface AlignOptions {
  /** Degrees per tick toward the first frame's body yaw. Original: 6.0. */
  yawSpeedDegPerTick?: number;
  /** Degrees per tick toward the first frame's pitch. Original: 4.0. */
  pitchSpeedDegPerTick?: number;
  /** Ready threshold. Original: 1.5. */
  epsilonDeg?: number;
  /** Forced start after this many ticks. Original: 60. */
  maxTicks?: number;
}

export interface AlignResult {
  /** Alignment ticks spent (always >= 1, like the original). */
  ticks: number;
  /** True when maxTicks hit without converging (playback still starts). */
  snapped: boolean;
}

const DEFAULTS: Required<AlignOptions> = {
  yawSpeedDegPerTick: 6,
  pitchSpeedDegPerTick: 4,
  epsilonDeg: 1.5,
  maxTicks: 60,
};

/**
 * Mineflayer quantizes look angles to sensitivity notches (~0.21 deg). The
 * readiness check tolerates one extra notch so alignment can always converge
 * instead of oscillating around an unreachable exact target.
 */
export const NOTCH_DEG = 0.15 * (360 / 256);

/** Minimal surface alignment needs: yaw/pitch state, look, and tick waiting. */
export interface AlignBot {
  entity: Pick<Bot['entity'], 'yaw' | 'pitch'>;
  look: Bot['look'];
  waitForTicks: Bot['waitForTicks'];
}

/** Port of `Mth.approachDegrees`: step toward target along the shortest arc. */
export function approachDegrees(currentDeg: number, targetDeg: number, maxStepDeg: number): number {
  const diff = wrapDegrees(targetDeg - currentDeg);
  if (diff > maxStepDeg) return currentDeg + maxStepDeg;
  if (diff < -maxStepDeg) return currentDeg - maxStepDeg;
  return targetDeg;
}

/** Port of `Mth.approach`: linear step toward target. */
export function approach(current: number, target: number, maxStep: number): number {
  if (current < target) return Math.min(current + maxStep, target);
  return Math.max(current - maxStep, target);
}

export async function alignToClip(
  bot: AlignBot,
  clip: MovementClip,
  options: AlignOptions = {},
): Promise<AlignResult> {
  const o = { ...DEFAULTS, ...options };
  const first = clip.frames[0];
  if (!first) throw new RangeError('cannot align to an empty clip');

  const targetYaw = wrapDegrees(first.bodyYaw);
  const targetPitch = Math.max(-90, Math.min(90, first.pitch));

  let ticks = 0;
  for (;;) {
    const currentYaw = wrapDegrees(radToDeg(bot.entity.yaw));
    const currentPitch = radToDeg(bot.entity.pitch);
    const nextYaw = approachDegrees(currentYaw, targetYaw, o.yawSpeedDegPerTick);
    const nextPitch = approach(currentPitch, targetPitch, o.pitchSpeedDegPerTick);
    await bot.look(degToRad(nextYaw), degToRad(nextPitch), true);
    await bot.waitForTicks(1);
    ticks++;

    const yawReady = Math.abs(wrapDegrees(targetYaw - nextYaw)) <= o.epsilonDeg + NOTCH_DEG;
    const pitchReady = Math.abs(targetPitch - nextPitch) <= o.epsilonDeg + NOTCH_DEG;
    if ((yawReady && pitchReady) || ticks >= o.maxTicks) {
      const snapped = !(yawReady && pitchReady);
      if (snapped) {
        // Like the original: force exact orientation so playback can start.
        await bot.look(degToRad(targetYaw), degToRad(targetPitch), true);
      }
      return { ticks, snapped };
    }
  }
}
