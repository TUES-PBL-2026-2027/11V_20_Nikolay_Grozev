// What a Server Action sends back to its form. `values` refills the fields after an error.
export type FormState = {
  error?: string;
  values?: Record<string, string>;
};

export type Profile = {
  fullName: string;
  reputationScore: number;
};
