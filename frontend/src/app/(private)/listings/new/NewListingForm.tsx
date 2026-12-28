"use client";

import { useActionState } from "react";
import { createListing } from "@/actions/listings";
import { Field } from "@/components/Field";
import { FormError } from "@/components/FormError";
import { MeetingDateField } from "@/components/MeetingDateField";
import { inputStyle, primaryButton } from "@/components/styles";

// The limits copy the backend's rules, so most mistakes show before sending.
export function NewListingForm() {
  const [state, formAction, pending] = useActionState(createListing, {});
  const values = state.values;

  return (
    <form action={formAction} className="flex max-w-sm flex-col gap-4">
      <h1 className="text-2xl font-semibold">Sell something</h1>
      <Field label="Title" name="title" required maxLength={100} defaultValue={values?.title} />
      <label className="flex flex-col gap-1">
        Description
        <textarea
          name="description"
          required
          maxLength={2000}
          rows={5}
          defaultValue={values?.description}
          className={inputStyle}
        />
      </label>
      <Field label="Price (EUR)" name="price" type="number" required min="0" max="99999999.99" step="0.01" defaultValue={values?.price} />
      <Field label="Meeting place (optional)" name="meetingLocation" maxLength={200} defaultValue={values?.meetingLocation} />
      <MeetingDateField />
      <FormError message={state.error} />
      <button type="submit" disabled={pending} className={primaryButton}>
        Publish
      </button>
    </form>
  );
}
