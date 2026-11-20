# Conta Conjunta

**Conta Conjunta** is a Jetpack Compose Android demo for shared household expenses. One install lets you switch between **Organizador** and **Membro**, with an offline mock ledger so demos need no cloud account.

Application ID: `com.contaconjunta`

> **Phase 1 + 1.5 + 2 + 2.5 (today):** offline demo loop, polish, Compose instrumented tests, and a fuller GitHub Actions CI.  
> **Phase 3 (later):** swap mock repositories for a real API without rewriting the UI loop.

---

## What the app does

| Role | Available now | Coming next |
|------|---------------|-------------|
| **Organizador** | Home summary, split presets, members, remove expense, settlements, undo acerto, close/reopen month, export text | Real-time sync / push |
| **Membro** | Ledger with sort/filters/clear, favorite category, edit amount/details, duplicate, templates, pin, compact list, new badge, personal share | Cloud attachments |

Amounts use `Money(amountMinor)` in **BRL cents** end-to-end. The last selected demo profile is persisted with **DataStore** on device. The household seed (Ana / Bruno) is reproducible in `ExpenseSeed` and `HouseholdSeed`.

### Demo loop

1. Choose **Membro** → browse November/October history, category totals, high-balance alert, and who owes what.
2. Add a shared expense (integer reais → BRL cents) with preferred category or a recurring template; optional note.
3. Search by title; filter by status/category/payer; sort; clear filters in one tap; pin or compact the list.
4. Edit amount or details, duplicate a row, mark paid / reopen; new items show a "Nova" badge.
5. Switch to **Organizador** → read home summary, cycle split, export month text, record/undo settlement, close or reopen the month.
6. On profile selection, reset the demo or toggle latency / forced failure.

---

## Screenshots

Captured on a Pixel 9 Pro XL emulator (`docs/screenshots/`). All images render at the same width in three columns.

| Profile selection | Membro · add expense | Membro · totals & balances |
|:---:|:---:|:---:|
| <img src="docs/screenshots/01-profile-selection.png" width="280" alt="Profile selection"/> | <img src="docs/screenshots/02-member-add-expense.png" width="280" alt="Member add expense"/> | <img src="docs/screenshots/03-member-totals-balances.png" width="280" alt="Member totals and balances"/> |

| Membro · filters | Membro · expense list | Organizador · home |
|:---:|:---:|:---:|
| <img src="docs/screenshots/04-member-filters.png" width="280" alt="Member filters"/> | <img src="docs/screenshots/05-member-expense-list.png" width="280" alt="Member expense list"/> | <img src="docs/screenshots/06-organizer-home.png" width="280" alt="Organizer home"/> |

| Organizador · ledger | Organizador · settlement | Demo controls |
|:---:|:---:|:---:|
| <img src="docs/screenshots/07-organizer-members-ledger.png" width="280" alt="Organizer ledger"/> | <img src="docs/screenshots/08-organizer-settlement-close.png" width="280" alt="Organizer settlement"/> | <img src="docs/screenshots/09-demo-controls.png" width="280" alt="Demo controls"/> |

With a device or emulator connected (API 34+):

```bash
./scripts/capture-demo-screenshots.sh
```

Optional: set `ANDROID_SERIAL` when more than one adb device is attached.

| File | Screen |
|------|--------|
| `docs/screenshots/01-profile-selection.png` | Demo profile selection |
| `docs/screenshots/02-member-add-expense.png` | Membro · add expense form |
| `docs/screenshots/03-member-totals-balances.png` | Membro · totals, alert, balances |
| `docs/screenshots/04-member-filters.png` | Membro · search and filters |
| `docs/screenshots/05-member-expense-list.png` | Membro · expense rows and actions |
| `docs/screenshots/06-organizer-home.png` | Organizador · home summary |
| `docs/screenshots/07-organizer-members-ledger.png` | Organizador · members and ledger |
| `docs/screenshots/08-organizer-settlement-close.png` | Organizador · settlement and export |
| `docs/screenshots/09-demo-controls.png` | Demo controls / profile switch |

---

## Architecture

```text
app/
  feature/          # UI + ViewModels by role (organizer, member, profile selection)
  core/
    demo/           # Demo session, reset, network simulator
    expense/        # Shared household ledger (domain / data / mock seed)
    money/          # Money + BRL formatting
    split/          # Household members + split calculator / presets
    balance/        # Month balances from paid expenses
    settlement/     # Suggested transfer recording
    month/          # Current month cycle open/close
    di/             # Hilt modules
    navigation/     # Typed Compose Navigation routes
    ui/             # Shared demo hub scaffold
```

### Design choices

- **UDF ViewModels** – UI state via `StateFlow`; screens collect with lifecycle awareness.
- **Domain / data split** – repositories hide persistence; future HTTP APIs sit behind the same contracts.
- **Hilt + KSP** – constructor injection for ViewModels and singletons.
- **Typed navigation** – `@Serializable` routes with Compose Navigation.
- **Integer money** – never floating-point reais in domain logic.

---

## Tech stack

| Area | Choice |
|------|--------|
| Language | Kotlin 2.2.x |
| UI | Jetpack Compose + Material 3 |
| Build | Android Gradle Plugin 9.5.x |
| DI | Hilt |
| Navigation | Navigation Compose (typed routes) |
| Persistence | DataStore Preferences (demo session) |
| Async | Kotlin Coroutines + Flow |
| Tests | JUnit 4, Truth, kotlinx-coroutines-test, Compose UI Test (androidTest) |
| CI | GitHub Actions (lint, unit, assemble, instrumented API 34, wrapper) |

`minSdk` 34 · `targetSdk` / `compileSdk` 37 · `applicationId` `com.contaconjunta`

---

## Getting started

### Requirements

- JDK 11+ (CI uses JDK 17)
- Android Studio (recent stable) or command-line SDK
- Emulator or device running API 34+

### Run

```bash
./gradlew :app:installDebug
```

### Unit tests

```bash
./gradlew :app:testDebugUnitTest
```

Coverage includes demo session restore, expense ledger, month history, search, notes, receipts, add/remove/reopen expense, category/status/payer filters, clear filters, active filter summary, sort, favorite category, edit amount/details, duplicate, templates, pin, compact list, new badge, preferred category, personal share, category totals, high-balance alert, export summary (including empty month), undo settlement, reopen month, organizer home status, month expense count, latency presets, `Money` / `ExpenseTotals`, split presets, balances, close-month mutation, demo reset and network controls.

### Instrumented tests

```bash
./gradlew :app:connectedDebugAndroidTest
```

Compose UI tests cover profile selection, member expense success/empty/error/a11y/month count, and organizer home/close/reopen/empty settlements. CI runs them on an API 34 emulator.

### CI

GitHub Actions runs in parallel: lint + unit tests (with report artifacts), `assembleDebug`, instrumented tests on emulator (with report artifacts), and Gradle wrapper validation.

---

## Status board

After every merged PR, update this README and the Cursor status canvas
(`conta-conjunta-status.canvas.tsx`) so the demo loop, persistence, and
quality sections match what landed on `main`.

**Synced:** Phase 2.5 quality complete through **#115** (instrumented tests + CI + canvas).
Next product slice is Phase 3 (HTTP-backed repositories).

---

## Roadmap

### Phase 1 — offline demo loop

- [x] Hilt application + typed navigation
- [x] Organizador / Membro profile selection with DataStore restore
- [x] Shared expenses mock ledger (Membro list)
- [x] Money type + month totals (pending / paid)
- [x] Equal split rules (basis points, remainder-safe)
- [x] Month balances / who owes what (from paid expenses)
- [x] Mark expense as paid (mock mutation)
- [x] Organizador rules / month close readiness
- [x] Pending/paid expense filters
- [x] Demo household reset + network latency/failure controls
- [x] Add shared expense from the Membro hub

### Phase 1.5 — deeper demo loop

- [x] Category filter on the Membro expense list
- [x] Optional notes on expenses
- [x] Custom split presets (equal / Ana 60%)
- [x] Record suggested settlement transfer
- [x] Month history selector
- [x] Filtered empty states + a11y labels
- [x] Receipt filename metadata
- [x] Title search
- [x] Remove expense (Organizador)
- [x] Reopen paid expense
- [x] Personal share highlight (Membro / Bruno)
- [x] Household members list
- [x] Close-month mutation
- [x] GitHub Actions CI

### Phase 2 — offline polish (#51–#88)

- [x] Export month summary as shareable text
- [x] Sort expenses + favorite category
- [x] Edit amount and title/note
- [x] Payer filter + category totals + high-balance alert
- [x] Duplicate expense + recurring templates
- [x] Undo last settlement + reopen closed month
- [x] Pin expense + compact list mode
- [x] New-expense badge + preferred category + clear filters
- [x] Organizador home summary + CI Gradle cache

### Phase 2.5 — quality & CI (#91–#115)

- [x] Compose androidTest harness + Truth
- [x] Instrumented tests for profile, member, and organizer screens
- [x] Active filter summary + a11y labels + month expense count
- [x] Empty settlements message + extended latency presets
- [x] CI: lint, assembleDebug, emulator instrumented tests, artifacts, wrapper validation
- [x] README + canvas sync

### Phase 3 — real API

- Flip mock data sources for HTTP-backed repositories
- Keep Compose screens and ViewModels; introduce DTOs + auth

---

## License

Private project unless otherwise stated by the repository owner.
