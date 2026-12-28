"use client";

export default function ErrorPage({ retry }: { retry: () => void }) {
  return (
    <div role="alert">
      <p className="text-negative-text">Something went wrong.</p>
      <button type="button" onClick={retry} className="text-brand underline">
        Try again
      </button>
    </div>
  );
}
