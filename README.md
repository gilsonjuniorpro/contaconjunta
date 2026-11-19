# Conta Conjunta

**Conta Conjunta** is a Jetpack Compose Android demo for shared household expenses. One install lets you switch between **Organizador** and **Membro**, with an offline mock ledger planned so demos need no cloud account.

Application ID: `com.contaconjunta`

> **Phase 1 (today):** demo shell + shared expenses mock ledger for Membro.  
> **Phase 1 (next):** Money/totals, split rules, month settlement, mark as paid, Organizador hub.  
> **Phase 2 (later):** swap mock repositories for a real API without rewriting the UI loop.

---

## What the app does

| Role | Available now | Coming next |
|------|---------------|-------------|
| **Organizador** | Split rule, month balances and close readiness | Demo reset / network controls |
| **Membro** | Expenses, split, balances, mark as paid, pending/paid filter | Demo reset / network controls |

Amounts use `Money(amountMinor)` in **BRL cents** end-to-end. The last selected demo profile is persisted with **DataStore** on device. The household seed (Ana / Bruno) is reproducible in `ExpenseSeed`.

---

## Architecture

```text
app/
  feature/          # UI + ViewModels by role (organizer, member, profile selection)
  core/
    demo/           # Demo profile session (DataStore) + network simulator
    expense/        # Shared household ledger (domain / data / mock seed)
    money/          # Money + BRL formatting
    split/          # Household members + equal split calculator
    balance/        # Month balances from paid expenses
    di/             # Hilt modules
    navigation/     # Typed Compose Navigation routes
    ui/             # Shared demo hub scaffold
```

### Design choices

- **UDF ViewModels** – UI state via `StateFlow`; screens collect with lifecycle awareness.
- **Domain / data split** – repositories hide persistence; future mock APIs sit behind the same contracts.
- **Hilt + KSP** – constructor injection for ViewModels and singletons.
- **Typed navigation** – `@Serializable` routes with Compose Navigation.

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
| Tests | JUnit 4, Truth, kotlinx-coroutines-test |

`minSdk` 34 · `targetSdk` / `compileSdk` 37 · `applicationId` `com.contaconjunta`

---

## Getting started

### Requirements

- JDK 11+
- Android Studio (recent stable) or command-line SDK
- Emulator or device running API 34+

### Run

```bash
./gradlew :app:installDebug
```

### Unit tests

```bash
./gradlew testDebugUnitTest
```

Coverage today includes demo session restore, the shared expense ledger, `Money` / `ExpenseTotals`, equal-split, balances, mark-as-paid, Organizador close readiness, and pending/paid filters.

---

## Status board

After every merged PR, update this README and the Cursor status canvas
(`conta-conjunta-status.canvas.tsx`) so the demo loop, persistence, and
quality sections match what landed on `main`.

---

## Roadmap

### Phase 1 — demo shell

- [x] Hilt application + typed navigation
- [x] Organizador / Membro profile selection with DataStore restore
- [x] Shared expenses mock ledger (Membro list)
- [x] Money type + month totals (pending / paid)
- [x] Equal split rules (basis points, remainder-safe)
- [x] Month balances / who owes what (from paid expenses)
- [x] Mark expense as paid (mock mutation)
- [x] Organizador rules / month close readiness
- [x] Pending/paid expense filters
- [ ] Demo household reset + network controls

### Phase 2 — real API

- Flip mock data sources for HTTP-backed repositories
- Keep Compose screens and ViewModels; introduce DTOs + auth

---

## License

Private project unless otherwise stated by the repository owner.
