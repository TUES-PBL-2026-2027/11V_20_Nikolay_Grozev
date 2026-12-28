import { ReputationBadge } from "@/components/Badge";
import type { ListingDetails } from "@/lib/types";

type Props = Pick<ListingDetails, "sellerName" | "sellerReputationScore">;

export function Seller({ sellerName, sellerReputationScore }: Props) {
  return (
    <p className="flex flex-wrap items-center gap-2 text-sm text-muted">
      {sellerName ?? "Seller unavailable"}
      <ReputationBadge score={sellerReputationScore} />
    </p>
  );
}
