"use server";

import { redirect } from "next/navigation";
import { apiFetch, CATALOG_URL } from "@/lib/api";
import type { FormState, Listing } from "@/lib/types";

export async function createListing(_state: FormState, formData: FormData): Promise<FormState> {
  const values = {
    title: String(formData.get("title")),
    description: String(formData.get("description")),
    price: String(formData.get("price")),
    meetingLocation: String(formData.get("meetingLocation")),
  };
  const response = await apiFetch(`${CATALOG_URL}/api/listings`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      ...values,
      meetingLocation: values.meetingLocation || null,
      meetingDate: formData.get("meetingDate") || null,
    }),
  });
  if (!response.ok) return { error: "Could not publish. Check your details.", values };

  const listing: Listing = await response.json();
  redirect(`/listings/${listing.id}`);
}

export async function contactSeller(listingId: string): Promise<FormState> {
  const url = `${CATALOG_URL}/api/listings/${encodeURIComponent(listingId)}/interest`;
  const response = await apiFetch(url, { method: "POST" });
  if (response.ok) return { success: true };

  const problem = await response.json();
  return { error: problem.detail };
}
