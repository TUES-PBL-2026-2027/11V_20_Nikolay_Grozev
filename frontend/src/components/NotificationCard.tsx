import Link from "next/link";
import { markAsRead } from "@/actions/notifications";
import { Badge, ReputationBadge, StatusBadge } from "@/components/Badge";
import { MarkSoldButton } from "@/components/MarkSoldButton";
import { secondaryButton } from "@/components/styles";
import { formatDateTime } from "@/lib/format";
import type { Notification } from "@/lib/types";

type Props = { notification: Notification; sold: boolean };

export function NotificationCard({ notification, sold }: Props) {
  const { id, listingId, listingTitle, buyerId, read, createdAt } = notification;
  const { contact, reputationScore } = notification;

  return (
    <article className="flex flex-col items-start gap-2 rounded-lg border bg-surface p-4 wrap-break-word">
      {!read && <Badge tone="positive">New</Badge>}
      <p>
        Someone is interested in{" "}
        <Link href={`/listings/${listingId}`} className="text-brand underline">
          {listingTitle}
        </Link>
      </p>
      {contact ? (
        <a href={contact.link} className="font-medium text-brand underline">
          {contact.label}
        </a>
      ) : (
        <Badge tone="warning">Contact unavailable</Badge>
      )}
      <p className="flex items-center gap-2 text-sm text-muted">
        Buyer <ReputationBadge score={reputationScore} />
      </p>
      <time dateTime={createdAt} className="text-sm text-muted">
        {formatDateTime(createdAt)}
      </time>
      {sold ? <StatusBadge status="SOLD" /> : <MarkSoldButton listingId={listingId} buyerId={buyerId} />}
      {!read && (
        <form action={markAsRead.bind(null, id)}>
          <button type="submit" className={secondaryButton}>
            Mark as read
          </button>
        </form>
      )}
    </article>
  );
}
