> Replaced by `ideas.md`. Kept for history.

# Maize Mill Record Management System
## Architecture Brief — MVP v1.5 — The "Unified Session" Model

> **Purpose:** A portable reference to carry architectural decisions, schema
> design, and engineering principles into any AI coding assistant or new
> development session. Paste this as context when starting fresh.
>
> **Changelog v1.5:** Moved to "One session per visit" logic. Enhanced CashModule with quick-settle.
> Refined ProductRowState for reverse-calculation (subtotal -> weight). Introduced signed weights
> for purchases. Updated transaction saving logic to attach payments directly to sessions.

---

## 1. Changelog v1.5

### CashModule
- Quick-settle button added to both **Change** and **Still Owed** states.
- Tapping the checkmark (✓) fills `amountInInput` with the exact `netOwed` value.
- UI: IconButton size 32dp, icon size 24dp.

### saveLedgerTransaction
- **One session per visit:** Multiple product rows (sales and purchases) are now grouped under a single `TransactionSession`.
- **Payment Linkage:** Payment entries attach directly to the `sessionId`.
- **Row Filtering:** Only rows where `weight > 0` and `unitCost > 0` are persisted.
- **Session Type:** Uses "MIXED" as a placeholder until the schema is updated to remove the session-level type column.

### ProductRowState & Logic
- **Signed Weight:** Purchases return negative weights (`signedWeight`).
- **Reactive Subtotal:** Derived from `signedWeight` so purchases show as negative values in the UI total.
- **Three-way Reactivity:** 
    - `signedWeight * Unit Cost -> Subtotal`
    - `Subtotal / Unit Cost -> Weight` (Reverse calculation support)
- Input filtering now happens on raw strings, not derived values.

### ConfirmationDialog
- Row filter updated to match persistence logic (`weight > 0 && unitCost > 0`).

---

## 2. User Workflow (Priority: Speed & Accuracy)

### Main Ledger Screen — three-way reactive fields

| Field       | Default | Interaction                                                            |
|-------------|---------|------------------------------------------------------------------------|
| Product     | Flour   | onClick → dropdown choice (Flour / Bran / Raw Grain)                   |
| Weight (kg) | 0       | Manual input OR auto-calculated from Subtotal                          |
| Unit Price  | Default | product.defaultUnitPrice. Manual edit clears Subtotal to force recalc. |
| Subtotal    | 0       | Manual input (reverses Weight) OR auto-calculated (Weight * Price)     |

### Cash Module — with Quick-Settle

```
Sales:            UGX [sum of sales]
Purchases:        UGX [sum of purchases] (subtotals for purchases are negative and thus purchases are also negative)
─────────────────────────────────
Net Owed:         UGX [Sales + Purchases]
Amount Received:  [input] 
─────────────────────────────────
Change/Owed:      UGX [diff] [ ✓ ] <- Quick Settle
```

---

## 3. Business Logic Rules

- **Unified Sessions:** Every "Save" click creates exactly one `TransactionSession`. All non-zero product rows become `ProductLog` entries linked to it.
- **Negative Purchases:** Purchases are treated as "negative sales" in the ledger total.
- **Debt Lock:** If `Balance Owed > 0`, the Save button triggers the Profile Picker. Anonymous sessions cannot carry a balance.
- **Append-only logs:** No updates to ProductLog or PaymentLog. Mistakes are voided (is_active = false) and re-entered.

---

## 4. UI Components

- **ProductRow:** Supports weight-from-subtotal and subtotal-from-weight. Handles Type (SALE/PURCHASE) selection.
- **CashModule:** Displays sales vs purchases breakdown and the net result.
- **ProfilePickerBottomSheet:** Appears automatically if a debt is detected.
- **ConfirmationDialog:** Final review of products and payment before commit.

---

## 5. Current Project State

- **LedgerScreen_v2:** Primary interface implementing the unified session model.
- **ViewModel:** `saveLedgerTransaction` updated to handle multi-row sessions and payments.
- **Components:** `CashModule` and `ProductRow` are fully reactive.
- **Schema:** Room database supports Profiles, Sessions, ProductLogs, and PaymentLogs.

---

## 6. Known Debt (Fix before v2)

- **Schema Redundancy:** `TransactionSession.type` still exists; needs migration to drop it as sessions are now "MIXED".
- **Hardcoded Defaults:** Payment method is hardcoded to "CASH".
- **Auth:** `recordedBy` is hardcoded to `1` (System/Admin).
- **Session Logic:** Payment currently attaches to the first `sessionId` in the transaction block; needs a more robust link for multi-session edge cases.

---

## The project is paused from here until business is validated by users/market

*Paste this entire file as context when starting a new AI coding session.*
