# ShopGroz frontend guide

Setup: Next.js 16.5.3 (App Router, `cacheComponents` on), React 19.3, Tailwind CSS **4.3.3** through `@tailwindcss/turbopack`. There is no `tailwind.config.*`: in v4 the theme lives in CSS. Paths below are relative to `frontend/src/`.

Before using a Next.js API, check `node_modules/next/dist/docs/` (this version differs from older tutorials).

## 1. Folders

```
app/
  layout.tsx  globals.css  page.tsx  error.tsx  not-found.tsx  robots.ts  sitemap.ts
  login/  register/                      public pages
  (private)/layout.tsx                   noindex for everything inside
  (private)/listings/  listings/[id]/  listings/new/  notifications/  deals/
actions/      "use server": everything that changes data
lib/          api.ts (backend calls), format.ts (price, date), types.ts (response shapes)
components/   shared UI: Button, Field, Card, Badge, ListingCard, ListingImage, ThemeToggle
```

`(private)` is a route group: it groups pages without appearing in the URL.

## 2. Color tokens

Components use token names only, for example `bg-surface text-fg`.

| Token | Light | Dark | Use |
|---|---|---|---|
| `canvas` | `#F8FAFC` | `#0B1120` | Page background |
| `surface` | `#FFFFFF` | `#111827` | Cards, header, inputs |
| `elevated` | `#F1F5F9` | `#1E293B` | Hover, popover, image frame |
| `border` | `#E2E8F0` | `#273549` | Decorative lines |
| `border-strong` * | `#64748B` | `#64748B` | Inputs and outline buttons |
| `fg` | `#0F172A` | `#F8FAFC` | Main text |
| `muted` | `#475569` | `#94A3B8` | Secondary text |
| `brand` | `#2563EB` | `#60A5FA` | Buttons, links, focus ring |
| `brand-hover` * | `#1D4ED8` | `#93C5FD` | Button hover |
| `on-brand` * | `#FFFFFF` | `#0B1120` | Text on `brand` |
| `accent` | `#0EA5E9` | `#38BDF8` | Decoration only, never text |
| `positive` | `#16A34A` | `#4ADE80` | Icons, fills |
| `positive-text` * | `#15803D` | `#4ADE80` | +rep and "Available" text |
| `positive-soft` * | `#DCFCE7` | `#052E16` | Badge background |
| `negative` | `#DC2626` | `#F87171` | Icons, fills |
| `negative-text` * | `#B91C1C` | `#F87171` | -rep and error text |
| `negative-soft` * | `#FEE2E2` | `#450A0A` | Badge background |
| `warning` | `#D97706` | `#FBBF24` | Icons, fills |
| `warning-text` * | `#92400E` | `#FBBF24` | Warning text |
| `warning-soft` * | `#FEF3C7` | `#451A03` | Badge background |

\* added to your palette. None of your values changed.

### Measured contrast (lowest case, light / dark)

WCAG AA needs 4.5:1 for text and 3:1 for input borders and icons.

| Pair | Light | Dark |
|---|---|---|
| `fg` on canvas, surface, elevated | 16.3 | 14.0 |
| `muted` on the same | 6.9 | 5.7 |
| `brand` text on the same | 4.7 | 5.8 |
| `positive-text`, `negative-text`, `warning-text` on the same | 4.6 | 5.3 |
| Badge text on its `-soft` background | 4.6 | 5.8 |
| `on-brand` on `brand` | 5.2 | 7.4 |
| `border-strong` on the same | 4.3 | 3.1 |

Why the extra tokens: in light mode your `positive` (3.3:1) and `warning` (3.2:1) on white are too faint for text, `accent` (2.8:1) is too faint even for icons, and `border` (1.2:1) is too faint to show where an input is. White text on the dark-mode `brand` would be 2.5:1, so `on-brand` turns dark there.

## 3. `app/globals.css`

```css
@import "tailwindcss";

/* The theme follows the system unless data-theme on <html> overrides it. */
:root {
  color-scheme: light dark;
}
:root[data-theme="light"] {
  color-scheme: light;
}
:root[data-theme="dark"] {
  color-scheme: dark;
}

@theme {
  /* Removes Tailwind's default palette: bg-red-500 or bg-white produce no CSS. */
  --color-*: initial;

  --color-canvas: light-dark(#f8fafc, #0b1120);
  --color-surface: light-dark(#ffffff, #111827);
  --color-elevated: light-dark(#f1f5f9, #1e293b);
  --color-border: light-dark(#e2e8f0, #273549);
  --color-border-strong: light-dark(#64748b, #64748b);

  --color-fg: light-dark(#0f172a, #f8fafc);
  --color-muted: light-dark(#475569, #94a3b8);

  --color-brand: light-dark(#2563eb, #60a5fa);
  --color-brand-hover: light-dark(#1d4ed8, #93c5fd);
  --color-on-brand: light-dark(#ffffff, #0b1120);
  --color-accent: light-dark(#0ea5e9, #38bdf8);

  --color-positive: light-dark(#16a34a, #4ade80);
  --color-positive-text: light-dark(#15803d, #4ade80);
  --color-positive-soft: light-dark(#dcfce7, #052e16);
  --color-negative: light-dark(#dc2626, #f87171);
  --color-negative-text: light-dark(#b91c1c, #f87171);
  --color-negative-soft: light-dark(#fee2e2, #450a0a);
  --color-warning: light-dark(#d97706, #fbbf24);
  --color-warning-text: light-dark(#92400e, #fbbf24);
  --color-warning-soft: light-dark(#fef3c7, #451a03);
}

@theme inline {
  --font-sans: var(--font-geist-sans);
  --font-mono: var(--font-geist-mono);
}

@layer base {
  *,
  ::before,
  ::after {
    border-color: var(--color-border);
  }

  body {
    @apply bg-canvas font-sans text-fg;
  }

  :focus-visible {
    outline: 2px solid var(--color-brand);
    outline-offset: 2px;
  }
}
```

`light-dark(a, b)` picks `a` or `b` from `color-scheme`, so each color is written once and no component needs `dark:`.

## 4. Theme switching without a flash

- With no saved choice, CSS follows the system. No JavaScript is involved.
- A saved choice is a `theme` cookie. A tiny script in `<head>` sets `data-theme` before the first paint.
- Do **not** read this cookie with `cookies()` in the root layout: with `cacheComponents` that stops every page from being prerendered.

In `app/layout.tsx`:

```tsx
const themeScript = `var m=document.cookie.match(/(?:^|; )theme=(light|dark)/);if(m)document.documentElement.dataset.theme=m[1]`;

// suppressHydrationWarning: the script changes <html> before React loads.
<html lang="en" className={`${geistSans.variable} ${geistMono.variable} antialiased`} suppressHydrationWarning>
  <head>
    <script dangerouslySetInnerHTML={{ __html: themeScript }} />
  </head>
```

`components/ThemeToggle.tsx`:

```tsx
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
    <button type="button" onClick={toggle} className="rounded-md border border-border-strong px-3 py-1 text-sm hover:bg-elevated">
      Switch theme
    </button>
  );
}
```

## 5. Look and readability

**Layout.** Header with links (Listings, Sell, Notifications, Deals), theme switch and Log out. Content in `mx-auto max-w-5xl p-4`. Design for a phone first, then add `sm:` and `lg:`.

**Text.** One `h1` per page (`text-2xl font-semibold`), section titles `text-lg font-semibold`, body text at the default size, nothing smaller than `text-sm`. Long descriptions get `max-w-prose`.

**Spacing.** Use `gap-2`, `gap-4`, `gap-8`; avoid one-off margins.

| Component | Classes |
|---|---|
| Primary button | `rounded-md bg-brand px-4 py-2 font-medium text-on-brand hover:bg-brand-hover disabled:opacity-50` |
| Secondary button | `rounded-md border border-border-strong px-4 py-2 hover:bg-elevated` |
| Input | `rounded-md border border-border-strong bg-surface p-2` |
| Card | `rounded-lg border bg-surface p-4` |
| Listing grid | `grid gap-4 sm:grid-cols-2 lg:grid-cols-3` |
| Badge | `rounded-full px-2 py-0.5 text-sm font-medium` + tone |

| Badge | Tone | Text |
|---|---|---|
| Listing `ACTIVE` | positive | Available |
| Listing `SOLD` | neutral (`bg-elevated text-muted`) | Sold |
| Score above 0 | positive | `+3 rep` |
| Score below 0 | negative | `-2 rep` |
| Score 0 | neutral | `0 rep` |
| Score `null` | neutral | rep unavailable |
| `contactAvailable: false` | warning | Contact unavailable |
| One review | positive / negative | `+rep` / `-rep` |

A tone is `bg-<tone>-soft text-<tone>-text`. Color is never the only signal: the text or sign says the same thing.

**States.** Every page that loads data has a loading text (`Suspense` fallback), an empty text and an error message. Every form disables its button while sending and shows errors with `role="alert"`.

## 6. Listing images and dark mode (step 20c)

- Frame: `relative aspect-4/3 overflow-hidden rounded-md border bg-elevated`. The border keeps a dark photo from merging with a dark card.
- Cards use `object-cover`; the details page uses `object-contain` so nothing is cut off.
- Never dim, invert or filter a photo: buyers judge the item's condition by it.
- No text on top of a photo. A badge over a photo needs its own solid background.
- No photo: show "No photo" in `text-muted` inside the same frame.

```tsx
<Image src={src} alt={title} fill unoptimized className="object-cover" />
```

`unoptimized`: image resizing is out of scope. The browser loads `/api/images/...` itself, so add that one rewrite in `next.config.ts`. Uploads go through a Server Action, which accepts 1 MB by default: set `experimental.serverActions.bodySizeLimit` to `"6mb"`.

## 7. Next.js conventions

### Server or client
- Components are Server Components by default.
- Add `"use client"` only for state, events or browser APIs (forms, theme switch), on the smallest component possible.

### Login token
- Cookie `token`: `httpOnly` (scripts cannot read it), `sameSite: "lax"`, lifetime 24 h (same as `jwt.expiration`).
- No `secure` flag because the project runs on plain HTTP. Add it once there is HTTPS.
- Logout is a Server Action that deletes the cookie.

### Reading data: `lib/api.ts`

```ts
import "server-only";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";

export const AUTH_URL = process.env.AUTH_SERVICE_URL ?? "http://localhost:8081";
export const CATALOG_URL = process.env.CATALOG_SERVICE_URL ?? "http://localhost:8082";

// Calls a backend service as the logged-in user.
export async function apiFetch(url: string, init: RequestInit = {}) {
  const token = (await cookies()).get("token")?.value;
  if (!token) redirect("/login");

  const headers = new Headers(init.headers);
  headers.set("Authorization", `Bearer ${token}`);
  const response = await fetch(url, { ...init, headers });
  if (response.status === 401) redirect("/login");
  return response;
}
```

`redirect()` works by throwing, so do not call `apiFetch` inside `try/catch`.

### A page with data
Anything that reads a cookie or `params` must be inside `<Suspense>`, or the build fails.

```tsx
export const metadata: Metadata = { title: "Listings" };

export default function ListingsPage() {
  return (
    <>
      <h1 className="text-2xl font-semibold">Listings</h1>
      <Suspense fallback={<p className="text-muted">Loading listings…</p>}>
        <ListingGrid />
      </Suspense>
    </>
  );
}

async function ListingGrid() {
  const response = await apiFetch(`${CATALOG_URL}/api/listings`);
  if (!response.ok) throw new Error("Could not load listings"); // shown by error.tsx
  const listings: ListingDetails[] = await response.json();
  // empty state, then the grid
}
```

For `listings/[id]`: pass the `params` promise into the inner component, call `notFound()` on 404, and wrap the fetch in React's `cache()` so `generateMetadata` (the page title) and the page share one request.

### Changing data: `actions/`

```ts
"use server";

export async function contactSeller(listingId: string): Promise<FormState> {
  const url = `${CATALOG_URL}/api/listings/${encodeURIComponent(listingId)}/interest`;
  const response = await apiFetch(url, { method: "POST" });
  if (!response.ok) {
    const problem = await response.json();
    return { error: problem.detail };
  }
  refresh(); // from "next/cache": re-renders the page with new data
  return {};
}
```

- Forms use `useActionState` for the error message and the `pending` flag.
- React clears a form after its action runs. On error, return the typed values and pass them back as `defaultValue`.
- No permission checks in actions: the backend checks the token on every call.
- Do not cache user data (`use cache`): a sold listing must show as sold.

### Dates and prices: `lib/format.ts`
- Price: `Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" })`.
- Date: `Intl.DateTimeFormat("en-GB", { dateStyle: "medium", timeStyle: "short", timeZone: "Europe/Sofia" })`. The server runs in UTC, so always set the time zone.
- Meeting time input: `<input type="datetime-local">` has no time zone. Convert in the browser with `new Date(value).toISOString()` and send that in a hidden field.

### SEO
Listings need a login and guests are out of scope, so search engines can only see `/`, `/login` and `/register`.

- Root layout: `title: { default: "ShopGroz", template: "%s · ShopGroz" }` and a `description`.
- `/` is a short public landing page: what ShopGroz does, with links to register and log in.
- `(private)/layout.tsx`: `export const metadata = { robots: { index: false } }`.
- `app/robots.ts` and `app/sitemap.ts` list the public pages.
- Use `<main>`, `<nav>`, `<article>`, `<time>` and `next/link`.
- Load fonts with `next/font`, with `subsets: ["latin", "cyrillic"]` so Bulgarian names use the same font.

## 8. Review checklist

- [ ] No hex, `rgb()`, `bg-[#…]`, color in `style`, or `dark:` in components.
- [ ] Checked in light and dark, and at 375 px wide.
- [ ] Every action works with the keyboard and shows the focus ring.
- [ ] Every input has a `<label>`; every image has `alt`.
- [ ] Loading, empty and error states exist.
- [ ] `"use client"` only where needed; the token never reaches a Client Component.
- [ ] No business rules in the frontend.
- [ ] `npm run lint` and `npm run build` pass without warnings.

## 9. What I added beyond the request, and why

| Addition | Why |
|---|---|
| Tokens marked * | Your colors alone fail contrast in a few places (section 2) |
| Default Tailwind palette removed | A hardcoded color visibly does nothing, so mistakes are caught |
| `light-dark()` instead of two color blocks | Each color is written once |
| Own theme switch, no `next-themes` | About 30 lines, and one dependency fewer to explain |
| Login in an `httpOnly` cookie | Your choice: lets the server render data (changes `CLAUDE.md` and `PLAN.md`) |
| Folder layout and `(private)` group | One obvious place for each kind of file |
| Public landing page, `robots.ts`, `sitemap.ts` | The only pages search engines can see |
| Euro prices, Europe/Sofia time | My assumption that your users are in Bulgaria |
| Form reset and time zone rules | Two common bugs that are easy to miss |
| `frontend/CLAUDE.md` importing this file | Claude Code then reads these rules without being asked |

## 10. Words to know

- **SSR:** the server builds the HTML with the data already in it.
- **Server Component:** runs only on the server; its code is not sent to the browser.
- **Client Component** (`"use client"`): also runs in the browser, so it can react to clicks.
- **Server Action** (`"use server"`): a server function that a form can call.
- **Suspense:** shows a fallback while the part inside is still loading.
- **Hydration:** React attaching to the server's HTML to make it interactive.
- **`server-only`:** makes the build fail if a Client Component imports the file.
- **`@theme`:** Tailwind v4 block where each variable creates utility classes.
