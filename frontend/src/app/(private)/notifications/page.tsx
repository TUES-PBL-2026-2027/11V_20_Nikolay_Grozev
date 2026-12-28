import type { Metadata } from "next";
import { Suspense } from "react";
import { NotificationCard } from "@/components/NotificationCard";
import { apiFetch, CATALOG_URL } from "@/lib/api";
import type { Notification } from "@/lib/types";

export const metadata: Metadata = { title: "Notifications" };

export default function NotificationsPage() {
  return (
    <div className="flex max-w-prose flex-col gap-4">
      <h1 className="text-2xl font-semibold">Notifications</h1>
      <Suspense fallback={<p className="text-muted">Loading notifications…</p>}>
        <NotificationList />
      </Suspense>
    </div>
  );
}

// The backend returns the newest 50.
async function NotificationList() {
  const response = await apiFetch(`${CATALOG_URL}/api/notifications`);
  if (!response.ok) throw new Error("Could not load notifications");
  const notifications: Notification[] = await response.json();

  if (notifications.length === 0) return <p className="text-muted">No one has contacted you yet.</p>;

  return (
    <ul className="flex flex-col gap-4">
      {notifications.map((notification) => (
        <li key={notification.id}>
          <NotificationCard notification={notification} />
        </li>
      ))}
    </ul>
  );
}
