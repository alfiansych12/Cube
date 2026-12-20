import type { AppEnv } from "../../src/env.ts";
import { jsonResponse } from "../../src/http.ts";

export const onRequestGet: PagesFunction<AppEnv> = async () =>
  jsonResponse({ status: "ok", service: "acube-cloud" });
