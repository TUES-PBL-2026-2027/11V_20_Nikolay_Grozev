import { cookies } from "next/headers";
import Link from "next/link";
import { Suspense } from "react";
import { logout } from "@/actions/auth";
import { ThemeToggle } from "@/components/ThemeToggle";

export function Header() {
  return (
    <header className="border-b bg-surface">
      <nav className="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-4 p-4">
        <Link href="/" className="font-semibold">
          ShopGroz
        </Link>
        <div className="flex items-center gap-4 text-sm">
          {/* Reads a cookie, so it loads after the rest of the header. */}
          <Suspense>
            <AccountLinks />
          </Suspense>
          <ThemeToggle />
        </div>
      </nav>
    </header>
  );
}

// Only decides which links to show. The backend checks the token itself.
async function AccountLinks() {
  const loggedIn = (await cookies()).has("token");

  if (!loggedIn) {
    return (
      <>
        <Link href="/login">Log in</Link>
        <Link href="/register">Register</Link>
      </>
    );
  }
  return (
    <>
      <Link href="/listings">Listings</Link>
      <Link href="/listings/new">Sell</Link>
      <Link href="/notifications">Notifications</Link>
      <Link href="/deals">Deals</Link>
      <form action={logout}>
        <button type="submit">Log out</button>
      </form>
    </>
  );
}
