import { authenticateRequest } from "../../../src/auth.ts";
import type { AppEnv } from "../../../src/env.ts";
import { errorResponse, jsonResponse } from "../../../src/http.ts";

const fileIdPattern =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

function getFileId(value: string | string[] | undefined): string | null {
  if (typeof value !== "string" || !fileIdPattern.test(value)) return null;
  return value;
}

export const onRequestGet: PagesFunction<AppEnv> = async (context) => {
  const auth = await authenticateRequest(context.request, context.env);
  if (!auth.authenticated) return auth.response;
  if (!context.env.USER_FILES) {
    return errorResponse("File storage is not configured", 503);
  }

  const fileId = getFileId(context.params.fileId);
  if (!fileId) return errorResponse("File not found", 404);

  try {
    const object = await context.env.USER_FILES.get(`${auth.userId}/${fileId}`);
    if (!object) return errorResponse("File not found", 404);

    const headers = new Headers();
    object.writeHttpMetadata(headers);
    headers.set("ETag", object.httpEtag);
    headers.set("Cache-Control", "private, no-store");
    return new Response(object.body, { headers });
  } catch (error) {
    console.error("R2 read failed", error);
    return errorResponse("Could not read the file", 503);
  }
};

export const onRequestDelete: PagesFunction<AppEnv> = async (context) => {
  const auth = await authenticateRequest(context.request, context.env);
  if (!auth.authenticated) return auth.response;
  if (!context.env.USER_FILES) {
    return errorResponse("File storage is not configured", 503);
  }

  const fileId = getFileId(context.params.fileId);
  if (!fileId) return errorResponse("File not found", 404);

  try {
    const key = `${auth.userId}/${fileId}`;
    const object = await context.env.USER_FILES.head(key);
    if (!object) return errorResponse("File not found", 404);
    await context.env.USER_FILES.delete(key);
    return jsonResponse({ deleted: true });
  } catch (error) {
    console.error("R2 delete failed", error);
    return errorResponse("Could not delete the file", 503);
  }
};
