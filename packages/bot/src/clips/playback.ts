import type { ClipFrame, MovementClip } from './types.js';

/** Wrap an angle in degrees to (-180, 180], mirroring `Mth.wrapDegrees`. */
export function wrapDegrees(degrees: number): number {
  let d = degrees % 360;
  if (d > 180) d -= 360;
  else if (d <= -180) d += 360;
  return d;
}

/**
 * Clip angles are stored in degrees (Minecraft convention). Mineflayer's
 * `entity.yaw` / `bot.look(yaw, pitch)` use radians. Convert at the boundary —
 * never mix units inside the math.
 */
export function degToRad(degrees: number): number {
  return (degrees * Math.PI) / 180;
}

export function radToDeg(radians: number): number {
  return (radians * 180) / Math.PI;
}

/**
 * Rotate a relative (x, z) offset by `degrees` around Y, mirroring
 * `MovementClipPlaybackController.rotate` (rotation matrix on x/z, y kept).
 */
export function rotateOffset(x: number, z: number, degrees: number): { x: number; z: number } {
  const radians = (degrees * Math.PI) / 180;
  const cosine = Math.cos(radians);
  const sine = Math.sin(radians);
  return { x: x * cosine - z * sine, z: x * sine + z * cosine };
}

/** Rotate a full frame offset, keeping y. */
export function rotateFrame(frame: Pick<ClipFrame, 'x' | 'y' | 'z'>, degrees: number): { x: number; y: number; z: number } {
  const { x, z } = rotateOffset(frame.x, frame.z, degrees);
  return { x, y: frame.y, z };
}

export interface PlaybackPose {
  /** Absolute world position for this tick. */
  x: number;
  y: number;
  z: number;
  bodyYaw: number;
  headYaw: number;
  pitch: number;
}

/**
 * Compute the absolute pose of `frame` when the clip is played from
 * `origin` with yaw `yawAdjustment = currentBodyYaw - firstFrameBodyYaw`.
 *
 * Direct port of `MovementClipPlaybackController.tick` pose math
 * (`moveTo(x, y, z, bodyYaw, pitch)` + `setYBodyRot` / `setYHeadRot`).
 */
export function poseForFrame(
  clip: MovementClip,
  frameIndex: number,
  origin: { x: number; y: number; z: number },
  yawAdjustment: number,
): PlaybackPose {
  const frame = clip.frames[frameIndex];
  if (!frame) throw new RangeError(`frameIndex ${frameIndex} out of range (clip has ${clip.frames.length} frames)`);
  const offset = rotateFrame(frame, yawAdjustment);
  return {
    x: origin.x + offset.x,
    y: origin.y + offset.y,
    z: origin.z + offset.z,
    bodyYaw: wrapDegrees(frame.bodyYaw + yawAdjustment),
    headYaw: wrapDegrees(frame.headYaw + yawAdjustment),
    pitch: frame.pitch,
  };
}

/** `yawAdjustment` for starting `clip` with the bot's current body yaw. */
export function yawAdjustmentFor(currentBodyYaw: number, clip: MovementClip): number {
  if (clip.frames.length === 0) throw new RangeError('cannot start an empty clip');
  return wrapDegrees(currentBodyYaw - clip.frames[0]!.bodyYaw);
}

/**
 * Horizontal distance travelled over the whole clip (sum of per-tick XZ steps).
 * Used to classify clips (see `clips/summary.json` generation).
 */
export function horizontalDistance(clip: MovementClip): number {
  let dist = 0;
  for (let i = 1; i < clip.frames.length; i++) {
    const a = clip.frames[i - 1]!;
    const b = clip.frames[i]!;
    dist += Math.hypot(b.x - a.x, b.z - a.z);
  }
  return dist;
}
