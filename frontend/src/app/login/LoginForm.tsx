"use client";

import { useActionState } from "react";
import { login } from "@/actions/auth";
import { primaryButton } from "@/components/buttonStyles";
import { Field } from "@/components/Field";
import { FormError } from "@/components/FormError";

export function LoginForm() {
  const [state, formAction, pending] = useActionState(login, {});

  return (
    <form action={formAction} className="flex max-w-sm flex-col gap-4">
      <h1 className="text-2xl font-semibold">Log in</h1>
      <Field label="Email" name="email" type="email" autoComplete="email" required defaultValue={state.values?.email} />
      <Field label="Password" name="password" type="password" autoComplete="current-password" required />
      <FormError message={state.error} />
      <button type="submit" disabled={pending} className={primaryButton}>
        Log in
      </button>
    </form>
  );
}
