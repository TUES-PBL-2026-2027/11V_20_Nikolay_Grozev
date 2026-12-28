// What a Server Action sends back to its form. `values` refills the fields after an error.
export type FormState = {
  error?: string;
  values?: Record<string, string>;
  success?: boolean;
};

export type Listing = {
  id: string;
  sellerId: string;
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

// contact is null when the auth service cannot be reached.
export type Notification = {
  id: string;
  listingId: string;
  listingTitle: string;
  read: boolean;
  createdAt: string;
  contact: { label: string; link: string } | null;
};
