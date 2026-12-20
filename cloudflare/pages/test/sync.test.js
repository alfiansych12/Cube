import assert from "node:assert/strict";
import test from "node:test";
import { parseSyncPayload } from "../src/sync.ts";

test("accepts an empty initial sync", () => {
  assert.deepEqual(parseSyncPayload({ solves: [], mastery: [] }), {
    solves: [],
    mastery: [],
    deletedSolves: [],
  });
});

test("accepts valid solve and mastery records", () => {
  const timestampMillis = Date.now();
  const payload = {
    solves: [
      {
        clientId: "device-1:42",
        cubeType: "2x2",
        timeMillis: 4_520,
        scramble: "R U R'",
        timestampMillis,
        updatedAtMillis: timestampMillis,
        penalty: "+2",
      },
    ],
    mastery: [
      {
        algorithmId: "2x2_cll_1",
        methodId: "cll",
        isMastered: true,
        isBookmarked: false,
        practiceCount: 6,
        lastPracticedAtMillis: timestampMillis,
        updatedAtMillis: timestampMillis,
      },
    ],
    deletedSolves: [],
  };

  assert.deepEqual(parseSyncPayload(payload), payload);
});

test("rejects unsupported cube types and unstable solve identifiers", () => {
  const solve = {
    clientId: "../other-user",
    cubeType: "6x6",
    timeMillis: 1_000,
    scramble: "",
    timestampMillis: Date.now(),
    updatedAtMillis: Date.now(),
    penalty: "OK",
  };

  assert.equal(parseSyncPayload({ solves: [solve], mastery: [] }), null);
});

test("rejects oversized batches and malformed mastery data", () => {
  assert.equal(
    parseSyncPayload({
      solves: Array.from({ length: 501 }, () => ({})),
      mastery: [],
    }),
    null
  );
  assert.equal(
    parseSyncPayload({
      solves: [],
      mastery: [
        {
          algorithmId: "2x2_cll_1",
          methodId: "cll",
          isMastered: "yes",
          isBookmarked: false,
          practiceCount: 0,
          lastPracticedAtMillis: Date.now(),
          updatedAtMillis: Date.now(),
        },
      ],
    }),
    null
  );
});

test("accepts tombstones and rejects unstable tombstone identifiers", () => {
  assert.deepEqual(
    parseSyncPayload({
      solves: [],
      mastery: [],
      deletedSolves: ["device-1:42"],
    }),
    {
      solves: [],
      mastery: [],
      deletedSolves: ["device-1:42"],
    }
  );
  assert.equal(
    parseSyncPayload({
      solves: [],
      mastery: [],
      deletedSolves: ["../another-user"],
    }),
    null
  );
});
