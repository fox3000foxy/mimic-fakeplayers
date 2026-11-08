import mineflayer from 'mineflayer';
import { ClipLibrary, ClipPlayer, runIdleLoop } from '../src/index.js';

/**
 * Idle demo bot: connects and loops movement/look clips (60/40 like the mod).
 *
 * Usage:
 *   MC_HOST=localhost MC_PORT=25565 MC_USERNAME=fakeplayer1 npx tsx packages/bot/examples/idle-bot.ts
 *   MC_CLIPS_DIR defaults to <repo>/clips
 */
const host = process.env['MC_HOST'] ?? 'localhost';
const port = Number(process.env['MC_PORT'] ?? 25565);
const username = process.env['MC_USERNAME'] ?? 'fakeplayer1';
const clipsDir = process.env['MC_CLIPS_DIR'] ?? new URL('../../../clips', import.meta.url).pathname;

const bot = mineflayer.createBot({ host, port, username });

bot.once('spawn', () => {
  void (async () => {
    const movement = await ClipLibrary.load('loaded', `${clipsDir}/loaded__loaded_movement_clips.csv`);
    const look = await ClipLibrary.load('loaded_look', `${clipsDir}/loaded_look__loaded_look_clips.csv`);
    bot.chat(`idle loop ready: ${movement.size} movement + ${look.size} look clips`);
    const player = new ClipPlayer(bot);
    await runIdleLoop({ bot, movement, look }, (clip) => player.play(clip));
  })().catch((err) => {
    console.error(err);
    process.exitCode = 1;
  });
});

bot.on('kicked', console.error);
bot.on('error', console.error);
