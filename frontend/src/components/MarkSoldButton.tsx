"use client";

import { useActionState } from "react";
import { markAsSold } from "@/actions/deals";
import { FormError } from "@/components/FormError";
import { primaryButton } from "@/components/styles";

export function MarkSoldButton({ listingId, buyerId }: { listingId: string; buyerId: string }) {
  const [state, formAction, pending] = useActionState(
    markAsSold.bind(null, listingId, buyerId),
    {},
  );

  return (
    <form action={formAction} className="flex flex-col items-start gap-2">
      <button type="submit" disabled={pending} className={primaryButton}>
        Mark as sold to this buyer
      </button>
      <FormError message={state.error} />
    </form>
  );
}
