# Sahmy — Investor App (Android / Jetpack Compose)

Mobile-first investor experience for a Shariah-compliant SME equity-financing
marketplace. One SME ↔ one investor, platform acts as escrow arbiter. Built for
the hackathon MVP from `prompt.md`.

## What's implemented (investor flow)
- **Marketplace** — cards of approved, Shariah-compliant deals.
- **Deal detail** — terms (musharakah / profit-and-loss sharing framing — never
  "interest"/"loan"/"guaranteed return"), Shariah screening, business snapshot,
  and **Fund into escrow**.
- **Deal room** — escrow progress tracker + dual confirmation (SME marks equity
  transferred, investor confirms receipt), release funds (minus 3% fee), or
  raise a dispute.
- **My investments** — capital deployed + each deal's escrow status.

Escrow state machine (shared, pure `DealEngine`):
`approved → funds_in_escrow → equity_confirmed → completed`, with
`refunded` / `disputed` branches. Once funded, a deal is locked.

## Online / Offline seam
Everything goes through `DealRepository` (`app/.../data`):
- `OfflineDealRepository` — in-memory, seeded (`SeedData.kt`). **Active by
  default** so the app is fully demoable with no backend.
- `SupabaseDealRepository` — same contract against Supabase Postgres (PostgREST).

Config is read from `local.properties` (gitignored) via `BuildConfig`. Fill all
four keys to go live; leave any blank and the app stays in offline demo mode:
```properties
supabaseUrl=https://reqpvkvxmqbrvyimefsr.supabase.co
supabaseAnonKey=<publishable anon key from Project Settings → API>
investorEmail=<seeded investor login email>
investorPassword=<seeded investor login password>
```

## Supabase backend
The database is already provisioned by the backend team (project
`reqpvkvxmqbrvyimefsr`). `supabase/schema.sql` documents the live structure the
app aligns to. RLS is **role-based** (`has_role(uid,'investor')`), so the app
signs in as the seeded **investor** (Yusuf Karim) on launch — that's why the
investor email/password are required for live mode. The deal-room flow is
demoable live via Yusuf's in-escrow Barakah investment; the marketplace stays
empty until an SME application is admin-approved to `status='approved'`.

## Run
```bash
./gradlew :app:assembleDebug      # or open in Android Studio and Run
```
minSdk 31 · Compose · light emerald/teal fintech theme.

## Scope limits (per spec)
No real payments (status-only, faked), no KYC, no doc verification, no
syndication. Demo prototype. SME & Admin web surfaces are out of scope for this
Android investor app.
