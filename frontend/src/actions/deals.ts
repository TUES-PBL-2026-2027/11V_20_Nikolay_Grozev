"use server";

import { refresh } from "next/cache";
import { apiFetch, CATALOG_URL } from "@/lib/api";
import type { FormState } from "@/lib/types";

export async function markAsSold(listingId: string, buyerId: string): Promise<FormState> {
  const url = `${CATALOG_URL}/api/listings/${encodeURIComponent(listingId)}/sold`;
  return send(url, { buyerId });
}

export async function createReview(
  listingId: string,
  _state: FormState,
  formData: FormData,
): Promise<FormState> {
  const values = {
    score: String(formData.get("score")),
    comment: String(formData.get("comment")),
  };
  const state = await send(`${CATALOG_URL}/api/reviews`, {
    listingId,
    score: Number(values.score),
    comment: values.comment || null,
  });
  return state.error ? { ...state, values } : state;
}

async function send(url: string, body: object): Promise<FormState> {
  const response = await apiFetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!response.ok) {
    const problem = await response.json();
    return { error: problem.detail };
  }
  refresh();
  return {};
}
