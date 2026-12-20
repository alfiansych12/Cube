import type { AppEnv } from "./env.ts";

export interface TransactionalEmail {
  to: string;
  subject: string;
  text: string;
}

export async function sendTransactionalEmail(
  env: AppEnv,
  email: TransactionalEmail
): Promise<void> {
  if (!env.RESEND_API_KEY || !env.RESEND_FROM_EMAIL) {
    throw new Error("Resend is not configured");
  }

  const response = await fetch("https://api.resend.com/emails", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${env.RESEND_API_KEY}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      from: env.RESEND_FROM_EMAIL,
      to: [email.to],
      subject: email.subject,
      text: email.text,
    }),
  });

  if (!response.ok) {
    console.error("Resend request failed", { status: response.status });
    throw new Error("Resend could not send the email");
  }
}
