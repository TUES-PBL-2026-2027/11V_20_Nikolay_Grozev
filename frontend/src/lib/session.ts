import "server-only";
import { cookies } from "next/headers";

// Reads the user id (`sub`) from the token without checking the signature.
// Use it only to decide what to show: the backend verifies the token on every call.
export async function currentUserId(): Promise<string | undefined> {
  const payload = (await cookies()).get("token")?.value.split(".")[1];
  if (!payload) return undefined;
  return JSON.parse(Buffer.from(payload, "base64url").toString()).sub;
}
