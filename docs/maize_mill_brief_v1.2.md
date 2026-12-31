> Replaced by `ideas.md`. Kept for history.

# Maize Mill Record Management System
## Architecture Brief — MVP v1.2

> **Changelog v1.2:** Android project scaffolded and building. 
> Room entities, DAOs, AppDatabase, ViewModel complete. 
> OpenSessionScreen built. Default admin user seeded on DB creation. 
> MainActivity wired. App runs on device.

---

## Current Stack

- Kotlin + Jetpack Compose + Room + SQLite
- Android Studio, Gradle, KSP
- Package: com.tonny.transactionmanager
- Project: ~/AndroidStudioProjects/TransactionManager

## Project Structure

src/main/java/com/tonny/transactionmanager/
├── data/local/
│   ├── AppDatabase.kt         ← DB singleton, seeds admin user on onCreate
│   ├── entities/
│   │   └── Transaction.kt     ← User, Profile, TransactionSession,
│   │                             ProductLog, PaymentLog
│   └── daos/
│       └── Daos.kt            ← UserDao, ProfileDao, TransactionSessionDao,
│                                 ProductLogDao, PaymentLogDao
├── viewmodel/
│   └── TransactionViewModel.kt ← all business logic + calculateBalance()
├── ui/screens/transactions/
│   └── OpenSessionScreen.kt   ← first screen, working
├── TransactionApplication.kt  ← app singleton, exposes db instance
└── MainActivity.kt            ← entry point, wires ViewModel to screen

## Key Schema Facts (v1.1 rules still apply)

- unitPrice: Long (UGX/kg)
- amount: Long (UGX)
- quantityKg: Float (formatted to 1dp in UI)
- Balance = Σ(quantityKg × unitPrice) − Σ(payments)
- All logs append-only, soft deletes only
- profile_id nullable (anonymous walk-ins)
- recordedBy hardcoded to 1 (admin) until auth screen built

## Known Issues / TODOs

- com.example.transactionmanager package still exists alongside
  com.tonny — leftover from Android Studio default, not yet cleaned up
- No git history — start git from project root immediately next session
- App Inspection not yet used to verify DB writes

## Immediate Next Steps

1. git init + first commit (do this before anything else next session)
2. Verify session insert via App Inspection database browser
3. Design output schema — what data the manager actually sees
4. Build SessionListScreen — crude list of sessions to confirm writes
5. Build ProductLogScreen — append product entry to a session
6. Build balance display — the demo's core value
7. Auth screen — login, replace hardcoded recordedBy = 1

## Output Schema (what the manager sees)

### Daily Summary Screen
- Date
- Total grain purchased (kg)
- Total flour + bran sold (kg)
- Cash received today (UGX)
- Outstanding balances total (UGX)

### Session List Screen
- Session type (SALE / PURCHASE)
- Profile name (or "Walk-in")
- Created date/time
- Balance (calculated): amount owed or settled
- Tap → Session Detail

### Session Detail Screen
- Header: type, profile, date
- Product log entries: name, kg, price/kg, subtotal
- Payment log entries: amount, method, date
- Running balance at bottom
- Void button per entry

### Debtors Screen
- Profile name
- Total outstanding across all sessions (UGX)
- Last transaction date

---

*Paste this entire file as context when starting a new AI coding session.*
