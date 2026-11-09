import mineflayer from 'mineflayer';
import { Vec3 } from 'vec3';
import { ClipLibrary, ClipPlayer, checkClipRoom } from '../src/index.js';

/**
 * Live check against a real server (see test-server/).
 *
 * Connects, waits for spawn+chunks, room-checks a clip, plays it, and reports
 * tracking fidelity: per-tick deviation between the expected pose and the
 * bot's actual position, end distance, jumps, sprint state.
 *
 * Usage:
 *   MC_HOST=localhost MC_PORT=25565 MC_USERNAME=fakeplayer1 \
 *   MC_CLIP=loaded__loaded_movement_clips#3 \
 *   npx tsx packages/bot/examples/live-check.ts
 *
 * Exit code 0 = clip completed, nonzero = failure (room check or disconnect).
 */
const host = process.env['MC_HOST'] ?? 'localhost';
const port = Number(process.env['MC_PORT'] ?? 25565);
const username = process.env['MC_USERNAME'] ?? 'fakeplayer1';
const clipsDir = process.env['MC_CLIPS_DIR'] ?? new URL('../../../clips', import.meta.url).pathname;
const clipSpec = process.env['MC_CLIP'] ?? 'loaded__loaded_movement_clips#3';
const useAlign = process.env['MC_ALIGN'] === '1';

const [fileStem, clipNumStr] = clipSpec.split('#');
const [kind, ...rest] = fileStem!.split('__');
const csvName = `${fileStem}.csv`;

const bot = mineflayer.createBot({ host, port, username });

bot.once('spawn', () => {
  void (async () => {
    try {
      await bot.waitForTicks(40); // let chunks/physics settle
      const lib = await ClipLibrary.load(kind as never, `${clipsDir}/${csvName}`);
      void rest;
      const clip = lib.getByNumber(Number(clipNumStr));
      if (!clip) throw new Error(`clip #${clipNumStr} not found in ${csvName}`);

      const room = checkClipRoom(bot, clip);
      if (!room.ok) {
        console.log(JSON.stringify({ ok: false, stage: 'room-check', room }));
        process.exit(2);
      }

      const start = bot.entity.position.clone();
      const startFood = bot.food;
      const deviations: number[] = [];
      let maxDev = 0;
      let jumpsSeen = 0;
      const player = new ClipPlayer(bot);
      if (useAlign) {
        // Face away from the clip's first frame to force a visible swivel.
        const first = clip.frames[0]!;
        const oppositeYawDeg = first.bodyYaw + 180;
        await bot.look((oppositeYawDeg * Math.PI) / 180, 0, true);
      }
      const playResult = await player.play(clip, {
        align: useAlign,
        onFrame: (i, pose) => {
          const dev = Math.hypot(pose.x - bot.entity.position.x, pose.z - bot.entity.position.z);
          deviations.push(dev);
          if (dev > maxDev) maxDev = dev;
          if (clip.frames[i]!.jumped) jumpsSeen++;
        },
      });

      const end = bot.entity.position;
      const report = {
        ok: true,
        clip: clipSpec,
        ticks: clip.frames.length,
        align: useAlign ? { ticks: playResult.alignTicks, snapped: playResult.alignSnapped } : undefined,
        maxHorizontalDeviation: round3(maxDev),
        meanHorizontalDeviation: round3(deviations.reduce((a, b) => a + b, 0) / deviations.length),
        endDistanceFromStart: round3(end.distanceTo(start)),
        expectedTravel: round3(expectedTravel(clip)),
        endY: round3(end.y),
        startY: round3(start.y),
        jumpedFrames: jumpsSeen,
        foodBefore: startFood,
        foodAfter: bot.food,
      };
      console.log(JSON.stringify(report, null, 2));
      process.exit(0);
    } catch (err) {
      console.error('live-check failed:', err);
      process.exit(1);
    }
  })();
});

function expectedTravel(clip: { frames: Array<{ x: number; z: number }> }): number {
  let d = 0;
  for (let i = 1; i < clip.frames.length; i++) {
    d += new Vec3(clip.frames[i]!.x, 0, clip.frames[i]!.z).distanceTo(
      new Vec3(clip.frames[i - 1]!.x, 0, clip.frames[i - 1]!.z),
    );
  }
  return d;
}

function round3(n: number): number {
  return Math.round(n * 1000) / 1000;
}

bot.on('kicked', (reason) => {
  console.error('kicked:', reason);
  process.exit(1);
});
bot.on('error', (err) => {
  console.error('error:', err);
  process.exit(1);
});

// Safety timeout: never hang CI forever.
setTimeout(() => {
  console.error('live-check timed out');
  process.exit(1);
}, 120_000).unref();
