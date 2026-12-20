import { neon } from "@neondatabase/serverless";
import { authenticateRequest } from "../../src/auth.ts";
import type { AppEnv } from "../../src/env.ts";
import { errorResponse, jsonResponse, readJsonBody } from "../../src/http.ts";
import { parseSyncPayload } from "../../src/sync.ts";

const maxRequestBytes = 1_000_000;

export const onRequestGet: PagesFunction<AppEnv> = async ({ request, env }) => {
  const auth = await authenticateRequest(
    request,
    env,
    request.headers.get("X-ACube-User-ID") ?? ""
  );
  if (!auth.authenticated) return auth.response;
  if (!env.NEON_DATABASE_URL) {
    return errorResponse("Database is not configured", 503);
  }

  try {
    const sql = neon(env.NEON_DATABASE_URL);
    const [solves, mastery, deletions] = await Promise.all([
      sql`
        SELECT
          client_id AS "clientId",
          cube_type AS "cubeType",
          time_millis::text AS "timeMillis",
          scramble,
          (EXTRACT(EPOCH FROM solved_at) * 1000)::bigint::text AS "timestampMillis",
          (EXTRACT(EPOCH FROM updated_at) * 1000)::bigint::text AS "updatedAtMillis",
          penalty
        FROM solve_records
        WHERE user_id = ${auth.userId}
        ORDER BY solved_at DESC
      `,
      sql`
        SELECT
          algorithm_id AS "algorithmId",
          method_id AS "methodId",
          is_mastered AS "isMastered",
          is_bookmarked AS "isBookmarked",
          practice_count AS "practiceCount",
          (EXTRACT(EPOCH FROM last_practiced_at) * 1000)::bigint::text AS "lastPracticedAtMillis",
          (EXTRACT(EPOCH FROM updated_at) * 1000)::bigint::text AS "updatedAtMillis"
        FROM algorithm_mastery
        WHERE user_id = ${auth.userId}
      `,
      sql`
        SELECT client_id AS "clientId"
        FROM solve_tombstones
        WHERE user_id = ${auth.userId}
      `,
    ]);

    return jsonResponse({
      solves: solves.map((solve) => ({
        ...solve,
        timeMillis: Number(solve.timeMillis),
        timestampMillis: Number(solve.timestampMillis),
        updatedAtMillis: Number(solve.updatedAtMillis),
      })),
      mastery: mastery.map((item) => ({
        ...item,
        practiceCount: Number(item.practiceCount),
        lastPracticedAtMillis: Number(item.lastPracticedAtMillis),
        updatedAtMillis: Number(item.updatedAtMillis),
      })),
      deletedSolves: deletions.map((row) => row.clientId),
    });
  } catch (error) {
    console.error("Cloud sync read failed", error);
    return errorResponse("Could not read synced data", 503);
  }
};

export const onRequestPost: PagesFunction<AppEnv> = async ({ request, env }) => {
  const auth = await authenticateRequest(
    request,
    env,
    request.headers.get("X-ACube-User-ID") ?? ""
  );
  if (!auth.authenticated) return auth.response;
  if (!env.NEON_DATABASE_URL) {
    return errorResponse("Database is not configured", 503);
  }

  let payload: ReturnType<typeof parseSyncPayload>;
  try {
    payload = parseSyncPayload(await readJsonBody(request, maxRequestBytes));
  } catch (error) {
    if (error instanceof RangeError) {
      return errorResponse("Request body is too large", 413);
    }
    return errorResponse("Request body must be valid JSON", 400);
  }
  if (!payload) {
    return errorResponse("Sync payload is invalid", 400);
  }

  const solveRows = payload.solves.map((solve) => ({
    client_id: solve.clientId,
    cube_type: solve.cubeType,
    time_millis: solve.timeMillis,
    scramble: solve.scramble,
    timestamp_ms: solve.timestampMillis,
    updated_at_ms: solve.updatedAtMillis,
    penalty: solve.penalty,
  }));
  const masteryRows = payload.mastery.map((item) => ({
    algorithm_id: item.algorithmId,
    method_id: item.methodId,
    is_mastered: item.isMastered,
    is_bookmarked: item.isBookmarked,
    practice_count: item.practiceCount,
    last_practiced_at_ms: item.lastPracticedAtMillis,
    updated_at_ms: item.updatedAtMillis,
  }));
  const deletedRows = payload.deletedSolves.map((client_id) => ({ client_id }));

  try {
    const sql = neon(env.NEON_DATABASE_URL);
    const queries = [
      sql`
        INSERT INTO user_profiles (clerk_user_id)
        VALUES (${auth.userId})
        ON CONFLICT (clerk_user_id)
        DO UPDATE SET updated_at = now()
      `,
    ];

    if (solveRows.length > 0) {
      queries.push(sql`
        INSERT INTO solve_records (
          user_id, client_id, cube_type, time_millis, scramble, solved_at, updated_at, penalty
        )
        SELECT
          ${auth.userId},
          row.client_id,
          row.cube_type,
          row.time_millis,
          row.scramble,
          to_timestamp(row.timestamp_ms::double precision / 1000),
          to_timestamp(row.updated_at_ms::double precision / 1000),
          row.penalty
        FROM jsonb_to_recordset(${JSON.stringify(solveRows)}::jsonb) AS row(
          client_id text,
          cube_type text,
          time_millis bigint,
          scramble text,
          timestamp_ms bigint,
          updated_at_ms bigint,
          penalty text
        )
        ON CONFLICT (user_id, client_id)
        DO UPDATE SET
          cube_type = EXCLUDED.cube_type,
          time_millis = EXCLUDED.time_millis,
          scramble = EXCLUDED.scramble,
          solved_at = EXCLUDED.solved_at,
          updated_at = EXCLUDED.updated_at,
          penalty = EXCLUDED.penalty
      `);
    }

    if (masteryRows.length > 0) {
      queries.push(sql`
        INSERT INTO algorithm_mastery (
          user_id, algorithm_id, method_id, is_mastered, is_bookmarked,
          practice_count, last_practiced_at, updated_at
        )
        SELECT
          ${auth.userId},
          row.algorithm_id,
          row.method_id,
          row.is_mastered,
          row.is_bookmarked,
          row.practice_count,
          to_timestamp(row.last_practiced_at_ms::double precision / 1000),
          to_timestamp(row.updated_at_ms::double precision / 1000)
        FROM jsonb_to_recordset(${JSON.stringify(masteryRows)}::jsonb) AS row(
          algorithm_id text,
          method_id text,
          is_mastered boolean,
          is_bookmarked boolean,
          practice_count integer,
          last_practiced_at_ms bigint,
          updated_at_ms bigint
        )
        ON CONFLICT (user_id, algorithm_id)
        DO UPDATE SET
          method_id = EXCLUDED.method_id,
          is_mastered = EXCLUDED.is_mastered,
          is_bookmarked = EXCLUDED.is_bookmarked,
          practice_count = EXCLUDED.practice_count,
          last_practiced_at = EXCLUDED.last_practiced_at,
          updated_at = EXCLUDED.updated_at
      `);
    }

    if (deletedRows.length > 0) {
      queries.push(sql`
        INSERT INTO solve_tombstones (user_id, client_id, deleted_at)
        SELECT ${auth.userId}, row.client_id, now()
        FROM jsonb_to_recordset(${JSON.stringify(deletedRows)}::jsonb) AS row(
          client_id text
        )
        ON CONFLICT (user_id, client_id)
        DO UPDATE SET deleted_at = now()
      `);
      queries.push(sql`
        DELETE FROM solve_records
        WHERE user_id = ${auth.userId}
          AND client_id IN (
            SELECT row.client_id
            FROM jsonb_to_recordset(${JSON.stringify(deletedRows)}::jsonb) AS row(
              client_id text
            )
          )
      `);
    }

    await sql.transaction(queries);
    return jsonResponse({
      synced: true,
      solveCount: solveRows.length,
      masteryCount: masteryRows.length,
      deletedSolveCount: deletedRows.length,
    });
  } catch (error) {
    console.error("Cloud sync write failed", error);
    return errorResponse("Could not save synced data", 503);
  }
};
