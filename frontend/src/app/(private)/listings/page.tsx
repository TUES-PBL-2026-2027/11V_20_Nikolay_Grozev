import type { Metadata } from "next";
import { Suspense } from "react";
import { apiFetch, AUTH_URL } from "@/lib/api";
import type { Profile } from "@/lib/types";

export const metadata: Metadata = { title: "Listings" };

export default function ListingsPage() {
  return (
    <>
      <h1 className="text-2xl font-semibold">Listings</h1>
      <Suspense fallback={<p className="text-muted">Loading your account…</p>}>
        <Greeting />
      </Suspense>
    </>
  );
}

// Placeholder until step 12 adds the catalog: it shows that the login works.
async function Greeting() {
  const response = await apiFetch(`${AUTH_URL}/api/auth/me`);
  if (!response.ok) throw new Error("Could not load your account");
  const profile: Profile = await response.json();

  return <p>You are logged in as {profile.fullName}.</p>;
}
