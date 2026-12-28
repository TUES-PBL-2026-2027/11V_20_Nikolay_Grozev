"use server";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { AUTH_URL } from "@/lib/api";
import type { FormState } from "@/lib/types";

const TOKEN_LIFETIME_SECONDS = 24 * 60 * 60; // same as jwt.expiration in the auth service

export async function login(_state: FormState, formData: FormData): Promise<FormState> {
  const email = String(formData.get("email"));
  const response = await postJson("/api/auth/login", { email, password: formData.get("password") });
  if (!response.ok) {
    const error = response.status === 401 ? "Wrong email or password." : "Login failed. Try again.";
    return { error, values: { email } };
  }
  await saveToken(response);
  redirect("/listings");
}

export async function register(_state: FormState, formData: FormData): Promise<FormState> {
  const values = {
    fullName: String(formData.get("fullName")),
    email: String(formData.get("email")),
    phone: String(formData.get("phone")),
    preferredChannel: String(formData.get("preferredChannel")),
  };
  const password = formData.get("password");
  const response = await postJson("/api/auth/register", {
    ...values,
    phone: values.phone || null,
    password,
  });
  if (!response.ok) return { error: registerError(response.status), values };

  const loginResponse = await postJson("/api/auth/login", { email: values.email, password });
  if (!loginResponse.ok) redirect("/login");
  await saveToken(loginResponse);
  redirect("/listings");
}

export async function logout() {
  (await cookies()).delete("token");
  redirect("/login");
}

function registerError(status: number) {
  if (status === 409) return "This email is already registered.";
  if (status === 400) {
    return "Check your details. A phone number is required if you prefer to be contacted by phone.";
  }
  return "Registration failed. Try again.";
}

function postJson(path: string, body: object) {
  return fetch(`${AUTH_URL}${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}

async function saveToken(response: Response) {
  const { token } = await response.json();
  (await cookies()).set("token", token, {
    httpOnly: true,
    sameSite: "lax",
    path: "/",
    maxAge: TOKEN_LIFETIME_SECONDS,
  });
}
