"use client";

import { useLayoutEffect } from "react";

export function ThemeToggle() {
  // In development React resets <html> once, so apply the saved theme again.
  useLayoutEffect(() => {
    const saved = document.cookie.match(/(?:^|; )theme=(light|dark)/)?.[1];
    if (saved) document.documentElement.dataset.theme = saved;
  }, []);

  function toggle() {
    const root = document.documentElement;
    const systemTheme = window.matchMedia("(prefers-color-scheme: dark)").matches
      ? "dark"
      : "light";
    const next = (root.dataset.theme ?? systemTheme) === "dark" ? "light" : "dark";
    root.dataset.theme = next;
    document.cookie = `theme=${next}; path=/; max-age=31536000; SameSite=Lax`;
  }

  return (
    <button
      type="button"
      onClick={toggle}
      className="rounded-md border border-border-strong px-3 py-1 text-sm hover:bg-elevated"
    >
      Switch theme
    </button>
  );
}
