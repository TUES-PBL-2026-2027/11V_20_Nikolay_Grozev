import type { Listing } from "@/lib/types";

const tones = {
  positive: "bg-positive-soft text-positive-text",
  negative: "bg-negative-soft text-negative-text",
  warning: "bg-warning-soft text-warning-text",
  neutral: "bg-elevated text-muted",
};

type Props = { tone: keyof typeof tones; children: React.ReactNode };

export function Badge({ tone, children }: Props) {
  return (
    <span className={`rounded-full px-2 py-0.5 text-sm font-medium ${tones[tone]}`}>
      {children}
    </span>
  );
}

export function StatusBadge({ status }: { status: Listing["status"] }) {
  if (status === "SOLD") return <Badge tone="neutral">Sold</Badge>;
  return <Badge tone="positive">Available</Badge>;
}

export function ReputationBadge({ score }: { score: number | null }) {
  if (score === null) return <Badge tone="neutral">rep unavailable</Badge>;
  if (score > 0) return <Badge tone="positive">+{score} rep</Badge>;
  if (score < 0) return <Badge tone="negative">{score} rep</Badge>;
  return <Badge tone="neutral">0 rep</Badge>;
}
