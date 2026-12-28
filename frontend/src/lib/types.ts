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

// contact and reputationScore are null when the auth service cannot be reached.
export type Notification = {
  id: string;
  listingId: string;
  listingTitle: string;
  read: boolean;
  createdAt: string;
  buyerId: string;
  contact: { label: string; link: string } | null;
  reputationScore: number | null;
};

export type Deal = {
  listing: Listing;
  reviewed: boolean; // whether the current user has already rated the other side
};

export type Review = {
  id: string;
  score: 1 | -1;
  comment: string | null;
  createdAt: string;
};

export type Profile = {
  reputationScore: number;
};
