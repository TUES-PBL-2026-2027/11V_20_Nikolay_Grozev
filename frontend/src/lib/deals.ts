import { apiFetch, CATALOG_URL } from "@/lib/api";
import type { Deal } from "@/lib/types";

// The current user's sold listings, as seller or as buyer.
export async function getDeals(): Promise<Deal[]> {
  const response = await apiFetch(`${CATALOG_URL}/api/deals`);
  if (!response.ok) throw new Error("Could not load your deals");
  return response.json();
}
