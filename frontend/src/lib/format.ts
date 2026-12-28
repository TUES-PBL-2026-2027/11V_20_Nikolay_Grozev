const price = new Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" });
// A fixed time zone: the server runs in UTC, the users do not.
const dateTime = new Intl.DateTimeFormat("en-GB", {
  dateStyle: "medium",
  timeStyle: "short",
  timeZone: "Europe/Sofia",
});

export const formatPrice = (amount: number) => price.format(amount);
export const formatDateTime = (iso: string) => dateTime.format(new Date(iso));
