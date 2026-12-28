import Link from "next/link";
import { Seller } from "@/components/Seller";
import { formatPrice } from "@/lib/format";
import type { ListingDetails } from "@/lib/types";

export function ListingCard({ listing, sellerName, sellerReputationScore }: ListingDetails) {
  return (
    <article className="flex h-full flex-col gap-2 rounded-lg border bg-surface p-4">
      <h2 className="text-lg font-semibold wrap-break-word">
        <Link href={`/listings/${listing.id}`} className="text-brand hover:underline">
          {listing.title}
        </Link>
      </h2>
      <p className="font-medium">{formatPrice(listing.price)}</p>
      <Seller sellerName={sellerName} sellerReputationScore={sellerReputationScore} />
    </article>
  );
}
