import { Vec3 } from 'vec3';
import type { MovementClip } from '../src/clips/types.js';
import { checkClipRoom, type RoomCheckBot } from '../src/behavior/room-check.js';

/**
 * Offline tests for the room/ground pre-check (no Minecraft server needed).
 * Run with `npm run verify:room-check`.
 *
 * Mock world (all stone full cubes unless stated):
 * - ground plane at y=0 everywhere except x in [3, 5] (a gap / hole)
 * - a wall (full cube) at x=8, y=1..2 — blocks horizontal movement
 * - everything at y < -1 or outside x in [-10, 20] is "unloaded" (null)
 */

interface MockBlock {
  boundingBox: 'block' | 'empty';
  shapes: number[][];
  position: Vec3;
}

function solidAt(x: number, y: number, z: number): MockBlock {
  return { boundingBox: 'block', shapes: [[0, 0, 0, 1, 1, 1]], position: new Vec3(x, y, z) };
}

function airAt(x: number, y: number, z: number): MockBlock {
  return { boundingBox: 'empty', shapes: [], position: new Vec3(x, y, z) };
}

function mockBlockAt(pos: Vec3): MockBlock | null {
  const { x, y, z } = pos;
  if (x < -10 || x > 20 || z < -10 || z > 10 || y < -1 || y > 10) return null; // unloaded
  if (y === 0) {
    // ground with a gap at x in [3, 5]
    if (x >= 3 && x <= 5) return airAt(x, y, z);
    return solidAt(x, y, z);
  }
  if (y >= 1 && y <= 2 && x === 8 && z === 0) return solidAt(x, y, z); // wall
  return airAt(x, y, z);
}

// Mineflayer yaw is radians. Facing +X means yaw = -PI/2. Clips use bodyYaw -90
// (degrees), and yawAdjustment = currentBodyYaw(deg) - frame0.bodyYaw(deg) —
// the check converts via radToDeg, so relative math stays consistent.
function mockBot(spawn: Vec3): RoomCheckBot {
  return {
    entity: { position: spawn, yaw: -Math.PI / 2 }, // facing +X
    blockAt: mockBlockAt as RoomCheckBot['blockAt'],
  };
}

/** Straight walk clip: `length` blocks along +X at feet y=`feetY`, onGround flags as given. */
function walkClip(n: number, ticks: number, feetY: number, onGround: boolean): MovementClip {
  const frames = [];
  for (let i = 0; i < ticks; i++) {
    const x = (n * i) / (ticks - 1);
    frames.push({
      tick: i, x, y: feetY, z: 0,
      velocityX: 0, velocityY: 0, velocityZ: 0,
      bodyYaw: -90, headYaw: -90, pitch: 0,
      sprinting: false, crouching: false, swimming: false,
      fallFlying: false, onGround, jumped: false,
    });
  }
  return {
    clipNumber: 1, recordedAt: '', durationTicks: ticks, supportBlockY: 0,
    relativeBounds: { minX: 0, minY: feetY, minZ: 0, maxX: n, maxY: feetY, maxZ: 0 },
    traversedBlocks: [], frames,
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

const bot = mockBot(new Vec3(0, 1, 0));

// 1. Flat walk x=0..2 over solid ground: room ok.
{
  const r = checkClipRoom({ ...bot, entity: { position: new Vec3(0, 1, 0), yaw: -Math.PI / 2 } }, walkClip(2, 5, 0, true));
  check(r.ok === true, 'flat walk over solid ground passes');
}

// 2. Walk into the wall at x=8: collision fail near the wall.
{
  const r = checkClipRoom({ ...bot, entity: { position: new Vec3(6, 1, 0), yaw: -Math.PI / 2 } }, walkClip(4, 9, 0, true));
  check(r.ok === false && r.reason === 'collision', `walk into wall fails with collision (got ${JSON.stringify(r)})`);
}

// 3. Walk over the gap (x=3..5) with onGround frames: no-ground-support fail.
{
  const r = checkClipRoom({ ...bot, entity: { position: new Vec3(1, 1, 0), yaw: -Math.PI / 2 } }, walkClip(6, 13, 0, true));
  check(
    r.ok === false && r.reason === 'no-ground-support' && r.frame === 4,
    `walk over gap fails with no-ground-support at first gap frame (got ${JSON.stringify(r)})`,
  );
}

// 4. Same path but airborne (jump over the gap): passes.
{
  const r = checkClipRoom({ ...bot, entity: { position: new Vec3(1, 1, 0), yaw: -Math.PI / 2 } }, walkClip(6, 13, 0, false));
  check(r.ok === true, 'airborne frames over a gap pass (jump case)');
}

// 5. Clip reaching into unloaded chunks: fail-safe collision.
{
  const r = checkClipRoom({ ...bot, entity: { position: new Vec3(18, 1, 0), yaw: -Math.PI / 2 } }, walkClip(6, 13, 0, true));
  check(r.ok === false && r.reason === 'collision', `clip into unloaded chunk fails safe (got ${JSON.stringify(r)})`);
}

if (failures > 0) {
  console.error(`\n${failures} check(s) failed.`);
  process.exit(1);
}
console.log('\nAll room-check tests passed.');
