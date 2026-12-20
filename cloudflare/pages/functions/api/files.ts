import { authenticateRequest } from "../../src/auth.ts";
import type { AppEnv } from "../../src/env.ts";
import { errorResponse, jsonResponse } from "../../src/http.ts";

const maxFileBytes = 8 * 1024 * 1024;
const allowedContentTypes = new Set([
  "image/jpeg",
  "image/png",
  "image/webp",
]);

export const onRequestPost: PagesFunction<AppEnv> = async ({
  request,
  env,
}) => {
  const auth = await authenticateRequest(request, env);
  if (!auth.authenticated) return auth.response;
  if (!env.USER_FILES) {
    return errorResponse("File storage is not configured", 503);
  }

  const contentType = request.headers
    .get("Content-Type")
    ?.split(";")[0]
    .trim()
    .toLowerCase();
  if (!contentType || !allowedContentTypes.has(contentType)) {
    return errorResponse("Only JPEG, PNG, and WebP files are accepted", 415);
  }

  const contentLength = request.headers.get("Content-Length");
  if (contentLength !== null) {
    const declaredLength = Number(contentLength);
    if (!Number.isSafeInteger(declaredLength) || declaredLength < 0) {
      return errorResponse("Invalid content length", 400);
    }
    if (declaredLength > maxFileBytes) {
      return errorResponse("File exceeds the 8 MiB limit", 413);
    }
  }

  try {
    const body = await request.arrayBuffer();
    if (body.byteLength === 0) {
      return errorResponse("File is empty", 400);
    }
    if (body.byteLength > maxFileBytes) {
      return errorResponse("File exceeds the 8 MiB limit", 413);
    }

    const id = crypto.randomUUID();
    await env.USER_FILES.put(`${auth.userId}/${id}`, body, {
      httpMetadata: { contentType },
    });
    return jsonResponse({ id, contentType, size: body.byteLength }, 201);
  } catch (error) {
    console.error("R2 upload failed", error);
    return errorResponse("Could not store the file", 503);
  }
};
