"use server";

import { refresh } from "next/cache";
import { apiFetch, CATALOG_URL } from "@/lib/api";

export async function markAsRead(notificationId: string) {
  const url = `${CATALOG_URL}/api/notifications/${encodeURIComponent(notificationId)}/read`;
  const response = await apiFetch(url, { method: "PATCH" });
  if (!response.ok) throw new Error("Could not mark the notification as read");
  refresh();
}
