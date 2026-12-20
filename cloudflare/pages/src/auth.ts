import {
  createRemoteJWKSet,
  errors,
  jwtVerify,
  type JWTVerifyGetKey,
} from "jose";
import type { AppEnv } from "./env.ts";
import { errorResponse } from "./http.ts";

const remoteKeys = new Map<string, JWTVerifyGetKey>();

type AuthResult =
  | { authenticated: true; userId: string }
  | { authenticated: false; response: Response };

function getRemoteKeys(jwksUrl: string): JWTVerifyGetKey {
  const cachedKeys = remoteKeys.get(jwksUrl);
  if (cachedKeys) return cachedKeys;

  const keys = createRemoteJWKSet(new URL(jwksUrl));
  remoteKeys.set(jwksUrl, keys);
  return keys;
}

export async function authenticateRequest(
  request: Request,
  env: AppEnv,
  expectedUserId?: string
): Promise<AuthResult> {
  const token = request.headers
    .get("Authorization")
    ?.match(/^Bearer\s+(.+)$/i)?.[1];

  if (!token) {
    return {
      authenticated: false,
      response: errorResponse("Authentication required", 401),
    };
  }
  if (!env.CLERK_ISSUER || !env.CLERK_JWKS_URL) {
    console.error("Clerk issuer/JWKS configuration is missing");
    return {
      authenticated: false,
      response: errorResponse("Authentication is not configured", 503),
    };
  }

  try {
    const verifyOptions: Parameters<typeof jwtVerify>[2] = {
      issuer: env.CLERK_ISSUER,
    };
    if (env.CLERK_AUDIENCE) {
      verifyOptions.audience = env.CLERK_AUDIENCE;
    }

    const { payload } = await jwtVerify(
      token,
      getRemoteKeys(env.CLERK_JWKS_URL),
      verifyOptions
    );
    if (typeof payload.sub !== "string" || payload.sub.length === 0) {
      return {
        authenticated: false,
        response: errorResponse("Invalid session token", 401),
      };
    }
    if (expectedUserId !== undefined && payload.sub !== expectedUserId) {
      return {
        authenticated: false,
        response: errorResponse("Session user does not match the requested account", 401),
      };
    }

    const authorizedParties = env.CLERK_ALLOWED_PARTIES
      ?.split(",")
      .map((party) => party.trim())
      .filter(Boolean);
    if (typeof payload.azp === "string") {
      if (!authorizedParties?.length) {
        console.error("Clerk allowed parties are required for tokens with azp");
        return {
          authenticated: false,
          response: errorResponse("Authentication origin is not configured", 503),
        };
      }
      if (!authorizedParties.includes(payload.azp)) {
        return {
          authenticated: false,
          response: errorResponse("Unauthorized token origin", 401),
        };
      }
    }

    return { authenticated: true, userId: payload.sub };
  } catch (error) {
    if (error instanceof errors.JOSEError) {
      return {
        authenticated: false,
        response: errorResponse("Invalid session token", 401),
      };
    }
    console.error("Clerk token verification failed", error);
    return {
      authenticated: false,
      response: errorResponse("Authentication service unavailable", 503),
    };
  }
}
