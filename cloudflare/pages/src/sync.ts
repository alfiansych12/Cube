const cubeTypes = new Set(["2x2", "3x3", "4x4", "5x5"]);
const penalties = new Set(["OK", "+2", "DNF"]);
const clientIdPattern = /^[A-Za-z0-9._:-]{1,128}$/;

export interface SyncSolve {
  clientId: string;
  cubeType: string;
  timeMillis: number;
  scramble: string;
  timestampMillis: number;
  updatedAtMillis: number;
  penalty: string;
}

export interface SyncMastery {
  algorithmId: string;
  methodId: string;
  isMastered: boolean;
  isBookmarked: boolean;
  practiceCount: number;
  lastPracticedAtMillis: number;
  updatedAtMillis: number;
}

export interface SyncPayload {
  solves: SyncSolve[];
  mastery: SyncMastery[];
  deletedSolves: string[];
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function isTimestamp(value: unknown): value is number {
  return (
    typeof value === "number" &&
    Number.isSafeInteger(value) &&
    value >= 0 &&
    value <= Date.now() + 300_000
  );
}

function isSolve(value: unknown): value is SyncSolve {
  if (!isRecord(value)) return false;
  return (
    typeof value.clientId === "string" &&
    clientIdPattern.test(value.clientId) &&
    typeof value.cubeType === "string" &&
    cubeTypes.has(value.cubeType) &&
    typeof value.timeMillis === "number" &&
    Number.isSafeInteger(value.timeMillis) &&
    value.timeMillis >= 0 &&
    typeof value.scramble === "string" &&
    value.scramble.length <= 1_000 &&
    isTimestamp(value.timestampMillis) &&
    isTimestamp(value.updatedAtMillis) &&
    typeof value.penalty === "string" &&
    penalties.has(value.penalty)
  );
}

function isMastery(value: unknown): value is SyncMastery {
  if (!isRecord(value)) return false;
  return (
    typeof value.algorithmId === "string" &&
    value.algorithmId.length > 0 &&
    value.algorithmId.length <= 128 &&
    typeof value.methodId === "string" &&
    value.methodId.length > 0 &&
    value.methodId.length <= 64 &&
    typeof value.isMastered === "boolean" &&
    typeof value.isBookmarked === "boolean" &&
    typeof value.practiceCount === "number" &&
    Number.isSafeInteger(value.practiceCount) &&
    value.practiceCount >= 0 &&
    value.practiceCount <= 10_000_000 &&
    isTimestamp(value.lastPracticedAtMillis) &&
    isTimestamp(value.updatedAtMillis)
  );
}

export function parseSyncPayload(value: unknown): SyncPayload | null {
  if (
    !isRecord(value) ||
    !Array.isArray(value.solves) ||
    !Array.isArray(value.mastery) ||
    (value.deletedSolves !== undefined && !Array.isArray(value.deletedSolves)) ||
    value.solves.length > 500 ||
    value.mastery.length > 500 ||
    (Array.isArray(value.deletedSolves) && value.deletedSolves.length > 500) ||
    !value.solves.every(isSolve) ||
    !value.mastery.every(isMastery) ||
    (Array.isArray(value.deletedSolves) &&
      !value.deletedSolves.every(
        (clientId) => typeof clientId === "string" && clientIdPattern.test(clientId)
      ))
  ) {
    return null;
  }
  return {
    solves: value.solves,
    mastery: value.mastery,
    deletedSolves: value.deletedSolves ?? [],
  };
}
