import { Vec3 } from 'vec3';
import type { Bot } from 'mineflayer';
import { ClipPlayer } from '../src/behavior/clip-player.js';
import type { MovementClip } from '../src/clips/types.js';

/**
 * Offline tests for jump handling + control-state management (no server).
 * Run with `npm run verify:jump`.
 *
 * Uses a mock bot that records `setControlState` calls per tick, so we can
 * assert the exact state sequence the original mod would apply:
 * - `sprint`/`sneak` asserted every frame from the clip flags (and never wiped)
 * - `jump` pressed only on `jumped` frames, released after the tick
 * - `forward` held during each moving tick, released after
 */

interface RecordedCall {
  seq: number;
  state: string;
  value: boolean;
}

function makeMockBot() {
  const calls: RecordedCall[] = [];
  let seq = 0;
  const bot = {
    entity: { position: new Vec3(0, 1, 0), yaw: -Math.PI / 2 },
    lookCalls: 0,
    async look() {
      bot.lookCalls++;
    },
    setControlState(state: string, value: boolean) {
      calls.push({ seq: seq++, state, value });
    },
    clearControlStates() {
      throw new Error('clearControlStates must not be called (it wipes sprint/sneak)');
    },
    async waitForTicks() {},
  };
  return { bot: bot as unknown as Bot, calls };
}

function frame(over: Partial<MovementClip['frames'][number]> = {}): MovementClip['frames'][number] {
  return {
    tick: 0, x: 0, y: 0, z: 0,
    velocityX: 0, velocityY: 0, velocityZ: 0,
    bodyYaw: -90, headYaw: -90, pitch: 0,
    sprinting: false, crouching: false, swimming: false,
    fallFlying: false, onGround: true, jumped: false,
    ...over,
  };
}

function clip(frames: MovementClip['frames']): MovementClip {
  return {
    clipNumber: 1, recordedAt: '', durationTicks: frames.length, supportBlockY: 0,
    relativeBounds: { minX: 0, minY: 0, minZ: 0, maxX: 0, maxY: 0, maxZ: 0 },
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

// Scenario: 4 moving frames (1 block apart along +X), sprint on, jump on frame 1,
// sneak on frame 3. Mock position never moves, so every frame counts as moving.
const { bot, calls } = makeMockBot();
const player = new ClipPlayer(bot);
const c = clip([
  frame({ tick: 0, x: 0, sprinting: true }),
  frame({ tick: 1, x: 1, sprinting: true, onGround: false, jumped: true }),
  frame({ tick: 2, x: 2, sprinting: true, onGround: false }),
  frame({ tick: 3, x: 3, sprinting: true, crouching: true }),
]);

await player.play(c);

// Calls are recorded in order (seq). Note frame 0 of any real clip sits exactly
// at the origin (the recorder starts with a zero-delta frame), so dist = 0 and
// it takes the stationary branch: no forward/jump calls at all for frame 0.
const values = (state: string): boolean[] => calls.filter((cl) => cl.state === state).map((cl) => cl.value);

// 1. sprint asserted true every frame, finally cleared.
check(
  values('sprint').join(',') === 'true,true,true,true,false',
  `sprint true on all 4 frames then cleared (got ${values('sprint')})`,
);
// 2. sneak only on frame 3.
check(values('sneak').join(',') === 'false,false,false,true,false', `sneak only on the crouching frame (got ${values('sneak')})`);
// 3. jump: nothing on frame 0 (stationary at origin), true+false on jumped frame 1,
// false+false on 2-3, false at cleanup.
check(values('jump').join(',') === 'true,false,false,false,false,false,false', `jump pressed only on the jumped frame (got ${values('jump')})`);
// 4. forward: nothing on frame 0, held+released on frames 1-3, released at cleanup.
check(
  values('forward').join(',') === 'true,false,true,false,true,false,false',
  `forward held then released on every moving tick (got ${values('forward')})`,
);
// 5. No clearControlStates (would throw in the mock) — asserted implicitly above.

// Scenario 2: stationary clip (look-around) — forward/jump never *pressed*.
// (The end-of-playback cleanup still writes them false; assert on values.)
{
  const m = makeMockBot();
  const p = new ClipPlayer(m.bot);
  await p.play(clip([frame({ tick: 0 }), frame({ tick: 1 }), frame({ tick: 2 })]));
  check(!m.calls.some((cl) => cl.state === 'forward' && cl.value === true), 'stationary clip never presses forward');
  check(!m.calls.some((cl) => cl.state === 'jump' && cl.value === true), 'stationary clip never presses jump');
}

if (failures > 0) {
  console.error(`\n${failures} check(s) failed.`);
  process.exit(1);
}
console.log('\nAll jump/control-state tests passed.');
