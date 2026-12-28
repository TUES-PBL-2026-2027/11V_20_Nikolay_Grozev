"use client";

import { useActionState } from "react";
import { register } from "@/actions/auth";
import { primaryButton } from "@/components/buttonStyles";
import { Field } from "@/components/Field";
import { FormError } from "@/components/FormError";

const CHANNELS = [
  { value: "EMAIL", label: "Email" },
  { value: "PHONE", label: "Phone" },
];

// The limits copy the backend's rules, so most mistakes show before sending.
export function RegisterForm() {
  const [state, formAction, pending] = useActionState(register, {});
  const values = state.values;

  return (
    <form action={formAction} className="flex max-w-sm flex-col gap-4">
      <h1 className="text-2xl font-semibold">Create an account</h1>
      <Field label="Full name" name="fullName" autoComplete="name" required maxLength={100} defaultValue={values?.fullName} />
      <Field label="Email" name="email" type="email" autoComplete="email" required maxLength={254} defaultValue={values?.email} />
      <Field label="Password (at least 8 characters)" name="password" type="password" autoComplete="new-password" required minLength={8} />
      <Field label="Phone (optional, digits only)" name="phone" type="tel" autoComplete="tel" pattern="\+?[0-9]{6,15}" defaultValue={values?.phone} />
      <fieldset className="flex gap-4">
        <legend className="mb-1">How should people contact you?</legend>
        {CHANNELS.map(({ value, label }) => (
          <label key={value} className="flex items-center gap-2">
            <input
              type="radio"
              name="preferredChannel"
              value={value}
              defaultChecked={value === (values?.preferredChannel ?? "EMAIL")}
            />
            {label}
          </label>
        ))}
      </fieldset>
      <FormError message={state.error} />
      <button type="submit" disabled={pending} className={primaryButton}>
        Register
      </button>
    </form>
  );
}
