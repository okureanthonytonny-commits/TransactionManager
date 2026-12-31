> Replaced by `ideas.md`. Kept for history.

# Maize Mill Record Management System
## Architecture Brief — MVP v1.4 — The "Digital Ledger" Model

> **Purpose:** A portable reference to carry architectural decisions, schema
> design, and engineering principles into any AI coding assistant or new
> development session. Paste this as context when starting fresh.
>
> **Changelog v1.4:** Shifted from database-first to user-first design.
> Introduced digital ledger model. Defined input field defaults, interaction
> behaviors, and UI component list. Debt lock rule added. Profile page
> separated from main ledger screen.

---

## 1. User Workflow (Priority: Speed & Accuracy)

### Main Ledger Screen — four fields, minimal taps

| Field | Default | Interaction |
|-------|---------|-------------|
| Product | Flour | onClick → dropdown choice (Flour / Bran / Raw Grain) |
| Weight (kg) | 0 | onClick → number keyboard |
| Unit Price (UGX/kg) | product.defaultUnitPrice | onClick → dialog + number keyboard. If changed and saved, prompt to update default |
| Profile | Anonymous | onClick → Profiles Page (search + list) |

One product row is visible by default. The math updates live as fields change.

### Cash Module — below the product rows

```
Total:            UGX [calculated]
Amount Received:  [input]
─────────────────────────────────
Change:           UGX [if received > total]
Balance Owed:     UGX [if received < total]
```

### Snapshot — before any database write

Tapping Save shows a confirmation dialog:

```
Save Transaction?
─────────────────
Selling: 30kg Flour
Total:   UGX 60,000
Paid:    UGX 100,000
Change:  UGX 40,000
─────────────────
[ Confirm ]   [ Go Back ]
```

---

## 2. Business Logic Rules

- **Price persistence:** If unit price is edited during a sale, prompt on
  save: "Update default Flour price to X?" Affects future transactions only.
- **Debt lock:** If Balance Owed > 0, Confirm button is disabled until a
  named Profile is selected. Anonymous sessions cannot carry a balance.
- **Soft deletes only:** is_active = false. Nothing is ever hard deleted.
- **Append-only logs:** No updates to ProductLog or PaymentLog ever.
  Mistakes are voided and re-entered.

---

## 3. UI Components to Build

- **ProductRow:** product name | weight (Float) | unit price (Long) |
  subtotal (calculated)
- **CashModule:** amount received (Long) vs total → change or balance owed
- **ConfirmationDialog:** snapshot of transaction before DB commit
- **ProfilesPage:** search bar + list of profiles. Add/edit profile lives
  here, not on the main ledger screen
- **NavigationDrawer:** off-canvas menu
  - Daily Report — end of day summary
  - Debtors List — sessions where balance > 0
  - Price Settings — update default UGX/kg per product

---

## 4. Deferred to v2

- Multiple product rows per transaction (add if she asks)
- Graph views on daily report data
- Role-based access (admin vs cashier)
- Purchase flow UI (supplier buying — low frequency, build after sale flow
  is stable)
- Correction lineage table

---

## 5. Current Project State

- Room entities, DAOs, AppDatabase, ViewModel: complete
- OpenSessionScreen: built but will be replaced by ledger screen
- Default admin user seeded on DB onCreate
- 9 test rows in transaction_sessions (verified via App Inspection)
- Git initialised, docs/ folder created

---

## 6. Next Steps

1. Add Settings table (key/value) for default prices — two rows:
   flour_default_price, bran_default_price
2. Build ProductRow component
3. Build CashModule component
4. Wire both into main LedgerScreen
5. Build ConfirmationDialog
6. Apply debt lock rule
7. Build ProfilesPage

---

## 7. GitHub Issues to Open

Use these as your backlog. One issue per idea, label as `feature` or `v2`.

- [ ] Settings table for default product prices
- [ ] Price update prompt on save
- [ ] Debt lock — profile required when balance > 0
- [ ] Profiles page — search + list + add/edit
- [ ] Navigation drawer with Daily Report, Debtors, Price Settings
- [ ] Daily report screen
- [ ] Debtors list screen
- [ ] Purchase flow (supplier side)
- [ ] Auth screen — replace hardcoded recordedBy = 1
- [ ] Clean up com.example.transactionmanager leftover package

---

*Paste this entire file as context when starting a new AI coding session.*
