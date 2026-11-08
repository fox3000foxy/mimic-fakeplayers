/**
 * Movement clip model — 1:1 port of the `MovementClip` data class from the
 * Mimic mod (NeoForge 1.21.1, `com.jim.mimic.movement.MovementClip`).
 *
 * A clip is a recording of a real player's movement: per-tick frames with
 * positions relative to the clip start, body/head yaw, pitch and state flags.
 * Replaying a clip reproduces human-like motion far better than pathfinding.
 *
 * Data provenance: `clips/*.csv` extracted from
 * `data/mimic/prerecorded_movement/<kind>/*.json` bundled in the mod jar
 * (see `clips/summary.json` and `docs/PROVENANCE.md`).
 */

export interface ClipBounds {
  minX: number;
  minY: number;
  minZ: number;
  maxX: number;
  maxY: number;
  maxZ: number;
}

export interface TravelBlock {
  x: number;
  y: number;
  z: number;
}

/** One tick of recorded movement. Positions are relative to the clip start. */
export interface ClipFrame {
  tick: number;
  x: number;
  y: number;
  z: number;
  velocityX: number;
  velocityY: number;
  velocityZ: number;
  bodyYaw: number;
  headYaw: number;
  pitch: number;
  sprinting: boolean;
  crouching: boolean;
  swimming: boolean;
  fallFlying: boolean;
  onGround: boolean;
  jumped: boolean;
}

export interface MovementClip {
  clipNumber: number;
  recordedAt: string;
  durationTicks: number;
  supportBlockY: number;
  relativeBounds: ClipBounds;
  traversedBlocks: TravelBlock[];
  frames: ClipFrame[];
}

/** The four prerecorded clip kinds bundled with the mod. */
export type ClipKind = 'loaded' | 'loaded_look' | 'meeting' | 'suspicion';

/** Known behavioural profile of a clip kind (see docs/ANALYSIS.md). */
export interface ClipKindProfile {
  kind: ClipKind;
  /** True when every frame is stationary (look-only clips). */
  stationary: boolean;
  description: string;
}

export const CLIP_KIND_PROFILES: Record<ClipKind, ClipKindProfile> = {
  loaded: {
    kind: 'loaded',
    stationary: false,
    description: 'Walking 4.5-12s, 1-18m, occasional sprint/crouch/jumps. General idle movement.',
  },
  loaded_look: {
    kind: 'loaded_look',
    stationary: true,
    description: 'Stationary 9-27s. Pure look-around clips: only bodyYaw/headYaw/pitch change.',
  },
  meeting: {
    kind: 'meeting',
    stationary: false,
    description: 'Sprint arrivals 3-5s, 8-20m, 40-85% sprint, 3-7 jumps. "Running up to someone".',
  },
  suspicion: {
    kind: 'suspicion',
    stationary: false,
    description: 'Slow prowl 3-6s. Set 1 walks, set 2 is 28-65% crouched (sneaking).',
  },
};
