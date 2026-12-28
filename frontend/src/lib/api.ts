import "server-only";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";

export const AUTH_URL = process.env.AUTH_SERVICE_URL ?? "http://localhost:8081";
export const CATALOG_URL = process.env.CATALOG_SERVICE_URL ?? "http://localhost:8082";

// Calls a backend service as the logged-in user.
export async function apiFetch(url: string, init: RequestInit = {}) {
  const token = (await cookies()).get("token")?.value;
  if (!token) redirect("/login");

  const headers = new Headers(init.headers);
  headers.set("Authorization", `Bearer ${token}`);
  const response = await fetch(url, { ...init, headers });
  if (response.status === 401) redirect("/login");
  return response;
}
