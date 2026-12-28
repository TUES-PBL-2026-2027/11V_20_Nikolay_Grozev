"use client";

import { useState } from "react";
import { Field } from "@/components/Field";

// The browser knows the user's time zone, so it converts to the UTC text the backend expects.
export function MeetingDateField() {
  const [local, setLocal] = useState("");

  return (
    <>
      <Field
        label="Meeting time (optional)"
        type="datetime-local"
        value={local}
        onChange={(event) => setLocal(event.target.value)}
      />
      <input type="hidden" name="meetingDate" value={local && new Date(local).toISOString()} />
    </>
  );
}
