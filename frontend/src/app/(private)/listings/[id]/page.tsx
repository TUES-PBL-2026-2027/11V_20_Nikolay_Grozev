import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { cache, Suspense } from "react";
import { StatusBadge } from "@/components/Badge";
import { ContactSellerButton } from "@/components/ContactSellerButton";
import { Seller } from "@/components/Seller";
import { apiFetch, CATALOG_URL } from "@/lib/api";
import { formatDateTime, formatPrice } from "@/lib/format";
import { currentUserId } from "@/lib/session";
import type { Listing, ListingDetails } from "@/lib/types";

// cache(): the page title and the page share one backend call per request.
const getListing = cache(async (id: string): Promise<ListingDetails> => {
  const response = await apiFetch(`${CATALOG_URL}/api/listings/${encodeURIComponent(id)}`);
  // 400 means the address does not hold a valid id.
  if (response.status === 404 || response.status === 400) notFound();
  if (!response.ok) throw new Error("Could not load the listing");
  return response.json();
});

export async function generateMetadata({ params }: PageProps<"/listings/[id]">): Promise<Metadata> {
  const { listing } = await getListing((await params).id);
  return { title: listing.title };
}

export default function ListingPage({ params }: PageProps<"/listings/[id]">) {
  return (
    <Suspense fallback={<p className="text-muted">Loading listing…</p>}>
      <Details params={params} />
    </Suspense>
  );
}

async function Details({ params }: Pick<PageProps<"/listings/[id]">, "params">) {
  const { listing, sellerName, sellerReputationScore } = await getListing((await params).id);

  return (
    <article className="flex max-w-prose flex-col gap-4 wrap-break-word">
      <h1 className="text-2xl font-semibold">{listing.title}</h1>
      <div className="flex items-center gap-4">
        <p className="text-lg font-semibold">{formatPrice(listing.price)}</p>
        <StatusBadge status={listing.status} />
      </div>
      <Seller sellerName={sellerName} sellerReputationScore={sellerReputationScore} />
      <BuyerAction listing={listing} />
      <p className="whitespace-pre-line">{listing.description}</p>
      {listing.meetingLocation && <p>Meeting place: {listing.meetingLocation}</p>}
      {listing.meetingDate && (
        <p>
          Meeting time:{" "}
          <time dateTime={listing.meetingDate}>{formatDateTime(listing.meetingDate)}</time>
        </p>
      )}
    </article>
  );
}

// Only decides what to show. The backend refuses a sold or own listing itself.
async function BuyerAction({ listing }: { listing: Listing }) {
  if (listing.status === "SOLD") return null;
  if ((await currentUserId()) === listing.sellerId) {
    return <p className="text-muted">This is your listing.</p>;
  }
  return <ContactSellerButton listingId={listing.id} />;
}
