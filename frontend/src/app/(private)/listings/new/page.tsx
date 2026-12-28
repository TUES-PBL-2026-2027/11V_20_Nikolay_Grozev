import type { Metadata } from "next";
import { NewListingForm } from "./NewListingForm";

export const metadata: Metadata = { title: "Sell something" };

export default function NewListingPage() {
  return <NewListingForm />;
}
