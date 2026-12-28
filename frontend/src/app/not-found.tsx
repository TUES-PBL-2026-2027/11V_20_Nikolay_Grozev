import Link from "next/link";

export default function NotFound() {
  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-2xl font-semibold">Page not found</h1>
      <Link href="/listings" className="text-brand underline">
        Back to the listings
      </Link>
    </div>
  );
}
