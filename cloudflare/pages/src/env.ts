export interface AppEnv {
  CLERK_ISSUER?: string;
  CLERK_JWKS_URL?: string;
  CLERK_AUDIENCE?: string;
  CLERK_ALLOWED_PARTIES?: string;
  NEON_DATABASE_URL?: string;
  RESEND_API_KEY?: string;
  RESEND_FROM_EMAIL?: string;
  USER_FILES?: R2Bucket;
}
