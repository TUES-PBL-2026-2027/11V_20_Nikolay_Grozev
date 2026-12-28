import type { Metadata } from "next";
import Link from "next/link";
import { Suspense } from "react";
import { ReputationBadge } from "@/components/Badge";
import { ReviewForm } from "@/components/ReviewForm";
import { apiFetch, AUTH_URL } from "@/lib/api";
import { getDeals } from "@/lib/deals";
import { formatPrice } from "@/lib/format";
import { currentUserId } from "@/lib/session";
import type { Profile } from "@/lib/types";

export const metadata: Metadata = { title: "My deals" };

export default function DealsPage() {
  return (
    <div className="flex max-w-prose flex-col gap-4">
      <h1 className="text-2xl font-semibold">My deals</h1>
      <Suspense fallback={<p className="text-muted">Loading your reputation…</p>}>
        <OwnReputation />
      </Suspense>
      <Suspense fallback={<p className="text-muted">Loading your deals…</p>}>
        <DealList />
      </Suspense>
    </div>
  );
}

async function OwnReputation() {
  const response = await apiFetch(`${AUTH_URL}/api/auth/me`);
  if (!response.ok) throw new Error("Could not load your reputation");
  const { reputationScore }: Profile = await response.json();

  return (
    <p className="flex items-center gap-2">
      Your reputation <ReputationBadge score={reputationScore} />
    </p>
  );
}

async function DealList() {
  const [deals, userId] = await Promise.all([getDeals(), currentUserId()]);
  if (deals.length === 0) return <p className="text-muted">No finished deals yet.</p>;

  return (
    <ul className="flex flex-col gap-4">
      {deals.map(({ listing, reviewed }) => (
        <li key={listing.id}>
          <article className="flex flex-col items-start gap-2 rounded-lg border bg-surface p-4 wrap-break-word">
            <h2 className="text-lg font-semibold">
              <Link href={`/listings/${listing.id}`} className="text-brand underline">
                {listing.title}
              </Link>
            </h2>
            <p>
              You {listing.sellerId === userId ? "sold" : "bought"} this for{" "}
              {formatPrice(listing.price)}.
            </p>
            {reviewed ? (
              <p className="text-muted">You already reviewed this deal.</p>
            ) : (
              <ReviewForm listingId={listing.id} />
            )}
          </article>
        </li>
      ))}
    </ul>
  );
}
