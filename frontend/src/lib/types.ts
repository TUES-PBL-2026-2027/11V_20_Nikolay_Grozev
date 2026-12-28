// What a Server Action sends back to its form. `values` refills the fields after an error.
export type FormState = {
  error?: string;
  values?: Record<string, string>;
};

export type Listing = {
  id: string;
  title: string;
  description: string;
  price: number;
  meetingLocation: string | null;
  meetingDate: string | null;
  status: "ACTIVE" | "SOLD";
};

// The seller fields are null when the auth service cannot be reached.
export type ListingDetails = {
  listing: Listing;
  sellerName: string | null;
  sellerReputationScore: number | null;
};
