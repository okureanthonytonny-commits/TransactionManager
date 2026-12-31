> Replaced by `ideas.md`. Kept for history.

# Maize Mill Brief v1.3 — The "Digital Ledger" Model

## User Workflow (Priority: Speed & Accuracy)
1. **The Entry:** Direct entry of Product + Weight.
2. **Auto-Logic:** Unit prices pre-fill based on item type.
3. **The Calculator:** "Amount Received" vs "Total" to calculate Change or Debt automatically.
4. **The Snapshot:** A final verification screen before database commit.

## UI Components to Build (Next Session)
- **ProductRow:** Weight (Float) × UnitPrice (Long) = Subtotal.
- **CashModule:** Received (Long) - Total = Balance/Change.
- **ConfirmationDialog:** A clear summary of the transaction for the manager.
- **NavigationDrawer:** The "OffCanvas" menu for:
    - Daily Reports (The "End of Day" count)
    - Debtors List (Who owes us?)
    - Price Settings (Update default UGX per kg)

## Data Rules
- **Price Persistence:** If a price is changed during a sale, prompt to save as new default.
- **Debt Lock:** If "Balance Owed" > 0, the "Confirm" button is disabled until a Profile is selected. No anonymous debt.