import { Badge } from "@/components/Badge";
import { formatDateTime } from "@/lib/format";
import type { Review } from "@/lib/types";

export function ReviewList({ reviews }: { reviews: Review[] }) {
  if (reviews.length === 0) return <p className="text-muted">No reviews yet.</p>;

  return (
    <ul className="flex flex-col gap-4">
      {reviews.map(({ id, score, comment, createdAt }) => (
        <li key={id} className="flex flex-col items-start gap-2 rounded-lg border bg-surface p-4">
          <Badge tone={score > 0 ? "positive" : "negative"}>{score > 0 ? "+rep" : "-rep"}</Badge>
          {comment && <p className="whitespace-pre-line">{comment}</p>}
          <time dateTime={createdAt} className="text-sm text-muted">
            {formatDateTime(createdAt)}
          </time>
        </li>
      ))}
    </ul>
  );
}
