import type { Bot } from 'mineflayer';
import type { MovementClip } from '../clips/types.js';
import { degToRad, poseForFrame, radToDeg, yawAdjustmentFor } from '../clips/playback.js';
import { alignToClip, type AlignOptions } from './align.js';
import { checkClipRoom } from './room-check.js';

export interface ClipPlayerOptions {
  /** Per-frame hook (logging, assertions). Called before applying the pose. */
  onFrame?: (frameIndex: number, pose: { x: number; y: number; z: number; bodyYaw: number; headYaw: number; pitch: number }) => void;
  /**
   * Swivel toward the clip's first frame before playing (LOADED_* behaviour).
   * `true` = defaults (6°/tick yaw, 4°/tick pitch, 1.5° epsilon, 60-tick cap).
   * The yaw adjustment is recomputed after alignment, like the original which
   * snapshots orientation at playback start.
   */
  align?: boolean | AlignOptions;
}

/**
 * Replay a `MovementClip` on a Mineflayer bot, tick by tick (20 Hz).
 *
 * Ports `MovementClipPlaybackController.tick`:
 * - origin = bot position at start, `yawAdjustment = bodyYaw - frame0.bodyYaw`
 * - each tick: teleport-free movement toward the absolute pose; yaw/pitch via
 *   `bot.look`, sprint/crouch flags via `bot.setControlState`
 *
 * The original mod uses `entity.moveTo` (server-authoritative teleport per
 * tick). A Mineflayer bot cannot teleport itself, so it walks toward each
 * pose instead — see `docs/PORTING.md` for the fidelity trade-off.
 *
 * Resolves when the clip finishes. Rejects on `stop()`.
 */
export class ClipPlayer {
  private stopped = false;

  constructor(private readonly bot: Bot) {}

  stop(): void {
    this.stopped = true;
  }

  get isStopped(): boolean {
    return this.stopped;
  }

  /**
   * Pre-check: run the `hasRoom`/`hasGroundSupport` sweep before playing.
   * Returns the check result without playing anything.
   */
  checkRoom(clip: MovementClip) {
    return checkClipRoom(this.bot, clip);
  }

  async play(clip: MovementClip, options: ClipPlayerOptions = {}): Promise<{ alignTicks: number; alignSnapped: boolean }> {
    if (clip.frames.length === 0) throw new RangeError('cannot play an empty clip');
    this.stopped = false;

    const origin = this.bot.entity.position.clone();
    let alignTicks = 0;
    let alignSnapped = false;
    if (options.align) {
      const r = await alignToClip(this.bot, clip, typeof options.align === 'object' ? options.align : {});
      alignTicks = r.ticks;
      alignSnapped = r.snapped;
    }
    // Mineflayer yaw is radians -> convert to clip units (degrees).
    // Computed after alignment (if any), like the original which snapshots
    // orientation at playback start.
    const yawAdjustment = yawAdjustmentFor(radToDeg(this.bot.entity.yaw), clip);

    try {
      for (let i = 0; i < clip.frames.length; i++) {
        if (this.stopped) throw new Error('clip playback stopped');
        const frame = clip.frames[i]!;
        const pose = poseForFrame(clip, i, origin, yawAdjustment);
        options.onFrame?.(i, pose);

        // Head + pitch exactly like the original: headYaw/pitch per frame.
        // bot.look takes radians in the same sign convention as the clips.
        await this.bot.look(degToRad(pose.headYaw), degToRad(pose.pitch), true);

        // State flags exactly like the original: sprinting/crouching per frame.
        this.bot.setControlState('sprint', frame.sprinting);
        this.bot.setControlState('sneak', frame.crouching);

        await this.stepToward(frame, pose);
      }
    } finally {
      this.bot.setControlState('forward', false);
      this.bot.setControlState('jump', false);
      this.bot.setControlState('sprint', false);
      this.bot.setControlState('sneak', false);
    }
    return { alignTicks, alignSnapped };
  }

  /**
   * Walk toward the absolute pose for at most one tick (50 ms), then return.
   * The original teleports; we approximate with velocity control so the bot
   * stays server-legal. Clips were recorded at human speeds (<= ~0.7
   * blocks/tick), so one tick of walking keeps up on flat ground.
   *
   * Jump: on `jumped` frames (ground -> air transition with dy > 0 in the
   * original) the bot presses jump for that tick — like the recorded impulse.
   * Subsequent airborne frames keep walking forward without re-pressing.
   *
   * Note: only `forward`/`jump` are managed here. `sprint`/`sneak` are owned
   * by `play()` per frame — a previous version called `clearControlStates()`
   * here, which silently wiped them every tick (sprint clips never sprinted).
   */
  private async stepToward(
    frame: { jumped: boolean },
    pose: { x: number; y: number; z: number },
  ): Promise<void> {
    const pos = this.bot.entity.position;
    const dx = pose.x - pos.x;
    const dz = pose.z - pos.z;
    const dist = Math.hypot(dx, dz);

    if (dist > 0.05) {
      // Face the movement direction, then walk forward for one tick.
      // Radians throughout (mineflayer convention), no clip units involved.
      const yaw = Math.atan2(-dx, -dz);
      await this.bot.look(yaw, 0, true);
      this.bot.setControlState('forward', true);
      // Jump pressed only on the impulse frame; vanilla physics carries the arc.
      this.bot.setControlState('jump', frame.jumped);
      await this.bot.waitForTicks(1);
      this.bot.setControlState('forward', false);
      this.bot.setControlState('jump', false);
    } else {
      // Stationary (look clips): just wait one tick.
      await this.bot.waitForTicks(1);
    }
  }
}
