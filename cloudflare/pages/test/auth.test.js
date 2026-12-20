import assert from "node:assert/strict";
import test from "node:test";
import { authenticateRequest } from "../src/auth.ts";

test("rejects requests without a bearer token before contacting Clerk", async () => {
  const result = await authenticateRequest(
    new Request("https://acube.example/api/sync"),
    {}
  );

  assert.equal(result.authenticated, false);
  if (!result.authenticated) {
    assert.equal(result.response.status, 401);
  }
});
