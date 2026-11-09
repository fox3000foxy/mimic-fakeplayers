import type { Bot } from 'mineflayer';
import { Vec3 } from 'vec3';
import type { MovementClip } from '../clips/types.js';
import { poseForFrame, radToDeg, yawAdjustmentFor } from '../clips/playback.js';

/**
 * Room + ground pre-check — port of `MovementClipPlaybackController.hasRoom`
 * and `hasGroundSupport` (`com.jim.mimic.movement.MovementClipPlaybackController`).
 *
 * The original sweeps the entity AABB (0.6 x 1.8, deflated by 0.01) along every
 * clip frame and requires solid ground under every `onGround` frame. Call this
 * before `ClipPlayer.play` and skip clips that fail — exactly like
 * `MovementClipStore.playPrerecorded` rejects clips with no room.
 *
 * Approximations (documented, see docs/PORTING.md):
 * - `isFaceSturdy(UP)` -> any non-empty collision shape counts as support.
 * - Unloaded (unknown) blocks are treated as solid: fail-safe, never play a
 *   clip into a chunk the bot hasn't loaded.
 */

export interface RoomCheckOptions {
  /** Player width. Original: `getBbWidth()` = 0.6. */
  width?: number;
  /** Player height. Original: `getBbHeight()` = 1.8. */
  height?: number;
  /** AABB deflation. Original: `.deflate(0.01)`. */
  deflate?: number;
  /** Min feet-to-surface distance. Original: -0.05. */
  groundToleranceBelow?: number;
  /** Max feet-to-surface distance. Original: 0.35. */
  groundToleranceAbove?: number;
}

const DEFAULTS: Required<RoomCheckOptions> = {
  width: 0.6,
  height: 1.8,
  deflate: 0.01,
  groundToleranceBelow: -0.05,
  groundToleranceAbove: 0.35,
};

export type RoomCheckFailureReason = 'collision' | 'no-ground-support';

export interface RoomCheckSuccess {
  ok: true;
}

export interface RoomCheckFailure {
  ok: false;
  /** Index of the first failing frame. */
  frame: number;
  reason: RoomCheckFailureReason;
  /** Absolute world position of the failing frame. */
  x: number;
  y: number;
  z: number;
}

export type RoomCheckResult = RoomCheckSuccess | RoomCheckFailure;

/** Minimal surface the room check needs: position, yaw, block lookup. */
export interface RoomCheckBot {
  entity: { position: Vec3; yaw: number };
  blockAt: Bot['blockAt'];
}

export function checkClipRoom(bot: RoomCheckBot, clip: MovementClip, options: RoomCheckOptions = {}): RoomCheckResult {
  const o = { ...DEFAULTS, ...options };
  if (clip.frames.length === 0) {
    throw new RangeError('cannot check room for an empty clip');
  }
  const origin = bot.entity.position;
  // Mineflayer yaw is radians -> convert to clip units (degrees).
  const yawAdjustment = yawAdjustmentFor(radToDeg(bot.entity.yaw), clip);
  const halfWidth = o.width / 2;

  for (let i = 0; i < clip.frames.length; i++) {
    const frame = clip.frames[i]!;
    const pose = poseForFrame(clip, i, origin, yawAdjustment);

    if (collides(bot, pose.x, pose.y, pose.z, halfWidth, o.height, o.deflate)) {
      return { ok: false, frame: i, reason: 'collision', x: pose.x, y: pose.y, z: pose.z };
    }
    // Original: `if (frame.onGround && !hasGroundSupport(...)) return false`.
    // Airborne frames (jumps) skip the ground check.
    if (frame.onGround && !hasGroundSupport(bot, pose.x, pose.y, pose.z, o)) {
      return { ok: false, frame: i, reason: 'no-ground-support', x: pose.x, y: pose.y, z: pose.z };
    }
  }
  return { ok: true };
}

/** Port of `hasRoom`'s per-frame `noCollision(entity, box)` test. */
function collides(
  bot: RoomCheckBot,
  x: number,
  y: number,
  z: number,
  halfWidth: number,
  height: number,
  deflate: number,
): boolean {
  const minX = x - halfWidth + deflate;
  const minY = y + deflate;
  const minZ = z - halfWidth + deflate;
  const maxX = x + halfWidth - deflate;
  const maxY = y + height - deflate;
  const maxZ = z + halfWidth - deflate;

  for (let bx = Math.floor(minX); bx <= Math.floor(maxX); bx++) {
    for (let by = Math.floor(minY); by <= Math.floor(maxY); by++) {
      for (let bz = Math.floor(minZ); bz <= Math.floor(maxZ); bz++) {
        const block = bot.blockAt(new Vec3(bx, by, bz));
        // Unknown chunk: fail-safe, treat as solid.
        if (block === null) return true;
        if (block.boundingBox === 'empty') continue;
        for (const shape of block.shapes.length > 0 ? block.shapes : [FULL_CUBE]) {
          const sx1 = bx + shape[0]!;
          const sy1 = by + shape[1]!;
          const sz1 = bz + shape[2]!;
          const sx2 = bx + shape[3]!;
          const sy2 = by + shape[4]!;
          const sz2 = bz + shape[5]!;
          if (sx1 < maxX && sx2 > minX && sy1 < maxY && sy2 > minY && sz1 < maxZ && sz2 > minZ) {
            return true;
          }
        }
      }
    }
  }
  return false;
}

const FULL_CUBE = [0, 0, 0, 1, 1, 1] as const;

/**
 * Port of `hasGroundSupport(x, feetY, z)`: checks the block at
 * `containing(x, feetY - 0.01, z)` and the one below it for a collision
 * surface within [-0.05, +0.35] of the feet.
 */
export function hasGroundSupport(
  bot: RoomCheckBot,
  x: number,
  feetY: number,
  z: number,
  options: RoomCheckOptions = {},
): boolean {
  const o = { ...DEFAULTS, ...options };
  const baseX = Math.floor(x);
  const baseY = Math.floor(feetY - 0.01);
  const baseZ = Math.floor(z);

  for (let offset = 0; offset <= 1; offset++) {
    const block = bot.blockAt(new Vec3(baseX, baseY - offset, baseZ));
    if (block === null || block.boundingBox === 'empty') continue;
    // Highest collision surface of this block (mirrors `collision.max(Y)`).
    let surfaceY = Number.NEGATIVE_INFINITY;
    for (const shape of block.shapes.length > 0 ? block.shapes : [FULL_CUBE]) {
      surfaceY = Math.max(surfaceY, block.position.y + shape[4]!);
    }
    const distanceBelowFeet = feetY - surfaceY;
    if (distanceBelowFeet >= o.groundToleranceBelow && distanceBelowFeet <= o.groundToleranceAbove) {
      return true;
    }
  }
  return false;
}
