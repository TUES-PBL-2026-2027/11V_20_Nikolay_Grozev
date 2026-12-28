import type { Metadata } from "next";
import Link from "next/link";
import { Suspense } from "react";
import { ListingCard } from "@/components/ListingCard";
import { primaryButton } from "@/components/styles";
import { apiFetch, CATALOG_URL } from "@/lib/api";
import type { ListingDetails } from "@/lib/types";

export const metadata: Metadata = { title: "Listings" };

export default function ListingsPage() {
  return (
    <div className="flex flex-col gap-4">
      <div className="flex items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold">Listings</h1>
        <Link href="/listings/new" className={primaryButton}>
          Sell something
        </Link>
      </div>
      <Suspense fallback={<p className="text-muted">Loading listings…</p>}>
        <ListingGrid />
      </Suspense>
    </div>
  );
}

async function ListingGrid() {
  const response = await apiFetch(`${CATALOG_URL}/api/listings`);
  if (!response.ok) throw new Error("Could not load listings");
  const listings: ListingDetails[] = await response.json();

  if (listings.length === 0) return <p className="text-muted">Nothing for sale yet.</p>;

  return (
    <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      {listings.map((details) => (
        <li key={details.listing.id}>
          <ListingCard {...details} />
        </li>
      ))}
    </ul>
  );
}
