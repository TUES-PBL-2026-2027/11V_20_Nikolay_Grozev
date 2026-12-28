"use client";

import { useActionState } from "react";
import { createReview } from "@/actions/deals";
import { FormError } from "@/components/FormError";
import { inputStyle, primaryButton } from "@/components/styles";

const SCORES = [
  { value: "1", label: "+rep" },
  { value: "-1", label: "-rep" },
];

export function ReviewForm({ listingId }: { listingId: string }) {
  const [state, formAction, pending] = useActionState(createReview.bind(null, listingId), {});

  return (
    <form action={formAction} className="flex w-full flex-col items-start gap-2">
      <fieldset className="flex gap-4">
        <legend className="mb-1">How did the deal go?</legend>
        {SCORES.map(({ value, label }) => (
          <label key={value} className="flex items-center gap-2">
            <input
              type="radio"
              name="score"
              value={value}
              required
              defaultChecked={state.values?.score === value}
            />
            {label}
          </label>
        ))}
      </fieldset>
      <label className="flex w-full flex-col gap-1">
        Comment (optional)
        <textarea
          name="comment"
          maxLength={500}
          rows={2}
          defaultValue={state.values?.comment}
          className={inputStyle}
        />
      </label>
      <FormError message={state.error} />
      <button type="submit" disabled={pending} className={primaryButton}>
        Send review
      </button>
    </form>
  );
}
