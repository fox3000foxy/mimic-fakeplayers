import { alignToClip, approach, approachDegrees, NOTCH_DEG, type AlignBot } from '../src/behavior/align.js';
import type { MovementClip } from '../src/clips/types.js';

/**
 * Offline tests for swivel alignment (no server). Run with `npm run verify:align`.
 *
 * Mock bot with the real Mineflayer behaviour that matters: `look()` quantizes
 * yaw/pitch to sensitivity notches (~0.21 deg, `fromNotchianPitch(0.15)`), like
 * `mineflayer/lib/plugins/physics.js`. This proves the 1.5 deg epsilon stays
 * reachable despite quantization.
 */

function makeMockBot(yawDeg: number, pitchDeg: number, frozen = false): AlignBot & { lookCalls: number } {
  const bot: AlignBot & { lookCalls: number } = {
    entity: { yaw: (yawDeg * Math.PI) / 180, pitch: (pitchDeg * Math.PI) / 180 },
    lookCalls: 0,
    look: (async (yawRad: number, pitchRad: number) => {
      bot.lookCalls++;
      if (frozen) return;
      const q = (rad: number) => (Math.round(((rad * 180) / Math.PI / NOTCH_DEG)) * NOTCH_DEG * Math.PI) / 180;
      bot.entity.yaw = q(yawRad);
      bot.entity.pitch = q(pitchRad);
    }) as AlignBot['look'],
    waitForTicks: (async () => {}) as AlignBot['waitForTicks'],
  };
  return bot;
}

function clipWithFirstFrame(bodyYaw: number, pitch: number): MovementClip {
  const f = {
    tick: 0, x: 0, y: 0, z: 0, velocityX: 0, velocityY: 0, velocityZ: 0,
    bodyYaw, headYaw: bodyYaw, pitch,
    sprinting: false, crouching: false, swimming: false,
    fallFlying: false, onGround: true, jumped: false,
  };
  return {
    clipNumber: 1, recordedAt: '', durationTicks: 1, supportBlockY: 0,
    relativeBounds: { minX: 0, minY: 0, minZ: 0, maxX: 0, maxY: 0, maxZ: 0 },
    traversedBlocks: [], frames: [f],
  };
}

let failures = 0;
function check(condition: boolean, message: string): void {
  if (!condition) {
    failures++;
    console.error(`FAIL: ${message}`);
  } else {
    console.log(`  ok ${message}`);
  }
}

// approachDegrees unit checks (shortest-arc stepping).
check(approachDegrees(0, 90, 6) === 6, 'approachDegrees steps toward target');
check(approachDegrees(0, -90, 6) === -6, 'approachDegrees steps negative');
check(approachDegrees(179, -179, 6) === -179, 'approachDegrees crosses the wrap boundary (179 -> -179 = +2, snaps)');
check(approachDegrees(0, 3, 6) === 3, 'approachDegrees snaps when within one step');
check(approach(10, 0, 4) === 6, 'approach steps down');
check(approach(10, 12, 4) === 12, 'approach snaps when within one step');

// 1. Already aligned: 1 tick (the original always spends >= 1 tick), no snap.
{
  const bot = makeMockBot(45, 10);
  const r = await alignToClip(bot, clipWithFirstFrame(45, 10));
  check(r.ticks === 1 && r.snapped === false, `already aligned -> 1 tick, no snap (got ${JSON.stringify(r)})`);
}

// 2. 90 deg yaw gap at 6 deg/tick -> ceil(90/6) = 15 ticks.
{
  const bot = makeMockBot(0, 0);
  const r = await alignToClip(bot, clipWithFirstFrame(90, 0));
  check(r.ticks === 15 && r.snapped === false, `90 deg yaw gap -> 15 ticks (got ${JSON.stringify(r)})`);
}

// 3. Pitch only: 20 deg at 4 deg/tick -> 5 ticks.
{
  const bot = makeMockBot(0, 0);
  const r = await alignToClip(bot, clipWithFirstFrame(0, 20));
  check(r.ticks === 5 && r.snapped === false, `20 deg pitch gap -> 5 ticks (got ${JSON.stringify(r)})`);
}

// 4. Wrap-around: yaw 170 -> -170 is a 20 deg turn -> ceil(20/6) = 4 ticks.
{
  const bot = makeMockBot(170, 0);
  const r = await alignToClip(bot, clipWithFirstFrame(-170, 0));
  check(r.ticks === 4 && r.snapped === false, `wrap-around 20 deg turn -> 4 ticks (got ${JSON.stringify(r)})`);
}

// 5. Frozen bot (look never applies): 60 ticks then snap.
{
  const bot = makeMockBot(0, 0, true);
  const r = await alignToClip(bot, clipWithFirstFrame(90, 0));
  check(r.ticks === 60 && r.snapped === true, `frozen bot -> 60 ticks + snap (got ${JSON.stringify(r)})`);
}

// 6. Converged orientation is close to target despite notch quantization.
// NOTE: like the original, readiness is checked on the *commanded* trajectory
// (nextYaw), not the quantized state: at tick 6 the command is 35.53 deg,
// |37 - 35.53| = 1.47 <= epsilon, so both stop there. The real error can
// therefore reach epsilon + one notch (~1.71 deg). Same tick count as the
// unquantized original; only the applied angle differs by a sub-notch.
{
  const bot = makeMockBot(0, 0);
  const target = clipWithFirstFrame(37, -12);
  const r = await alignToClip(bot, target);
  const yawErr = Math.abs(((37 - (bot.entity.yaw * 180) / Math.PI + 540) % 360) - 180);
  const pitchErr = Math.abs(-12 - (bot.entity.pitch * 180) / Math.PI);
  check(!r.snapped && r.ticks === 6 && yawErr <= 1.5 + NOTCH_DEG * 2 && pitchErr <= 1.5 + NOTCH_DEG * 2, `stops at tick 6 like the original, real error near epsilon (yaw ${yawErr.toFixed(2)}, pitch ${pitchErr.toFixed(2)})`);
}

if (failures > 0) {
  console.error(`\n${failures} check(s) failed.`);
  process.exit(1);
}
console.log('\nAll align tests passed.');
