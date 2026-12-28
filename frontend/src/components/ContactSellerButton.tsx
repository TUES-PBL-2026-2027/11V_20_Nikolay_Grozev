"use client";

import { useActionState } from "react";
import { contactSeller } from "@/actions/listings";
import { FormError } from "@/components/FormError";
import { primaryButton } from "@/components/styles";

export function ContactSellerButton({ listingId }: { listingId: string }) {
  // bind() fixes the first argument, so the form only has to submit.
  const [state, formAction, pending] = useActionState(contactSeller.bind(null, listingId), {});

  if (state.success) {
    return (
      <p role="status" className="text-positive-text">
        The seller has received your contact details.
      </p>
    );
  }
  return (
    <form action={formAction} className="flex flex-col items-start gap-2">
      <button type="submit" disabled={pending} className={primaryButton}>
        Contact seller
      </button>
      <FormError message={state.error} />
    </form>
  );
}
