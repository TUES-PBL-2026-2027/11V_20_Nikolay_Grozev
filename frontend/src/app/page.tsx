import Link from "next/link";
import { primaryButton, secondaryButton } from "@/components/buttonStyles";

export default function HomePage() {
  return (
    <div className="flex max-w-prose flex-col gap-4 py-8">
      <h1 className="text-2xl font-semibold">Buy and sell with people you can check</h1>
      <p className="text-muted">
        List what you no longer need, contact sellers directly, and rate each other after the deal.
        Every user has a reputation score.
      </p>
      <div className="flex gap-4">
        <Link href="/register" className={primaryButton}>
          Create an account
        </Link>
        <Link href="/login" className={secondaryButton}>
          Log in
        </Link>
      </div>
    </div>
  );
}
