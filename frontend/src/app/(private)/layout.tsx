import type { Metadata } from "next";

// Every page in this folder needs a login, so search engines must not list it.
export const metadata: Metadata = { robots: { index: false } };

export default function PrivateLayout({ children }: { children: React.ReactNode }) {
  return children;
}
