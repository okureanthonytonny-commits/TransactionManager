# Miller's record book app

## Goal
Replace a maize miller's handwritten record book.

## Constraints
- Android, offline, simple UI
- No paid services or in-app payments (payments received are recorded)
- Kotlin, built with GitHub Actions
- Same signing key for every build, kept in GitHub Secrets

## Tables
All IDs are UUIDs, so data from sibling apps can be merged.
`?` means optional.

    items:        id, name, unit
    profiles:     id, name, metadata (json)
    sessions:     id, profile_id?, datetime
    transactions: id, session_id, item_id, amount, unit_value?, replaces_id?, tag?, metadata? (json)
    documents:    id, path, metadata (json)
    links:        document_id, session_id?, profile_id?, transaction_id?

- Items: money, maize, flour, bran, beans
- A session is one deal or activity with its transactions
- A session with no profile is the mill's own activity, such as milling
- Each link row points to one target
- Transaction metadata: bag weights, wet, rejected kg, texture

## Units
- Weight is stored in whole grams, priced per kg
- Money is stored in whole shillings, with unit_value 1

## Signs and balance
- `+` into the mill's hands, `-` out of them
- unit_value is empty when ownership does not change
- Money balance: sum of the values of a profile's priced transactions
- Positive: mill owes them. Negative: they owe the mill
- Unpriced goods keep a kg balance per item
- UI shows words, not signs

## Changes
- `correction` fixes a mistake, `amendment` replaces terms
- `replaces_id` points to the old record, which is kept but not counted

## Version 1
Profiles, documents, transactions, bag entry, balances, correction history, backup.

## Later
Photos, OCR after a handwriting test, loans and interest, electricity usage.

## Reuse from TransactionManager
- Keep: UI, product rows, default prices, void and re-enter
- Change: data layer, signs, recording money paid out
- No data to migrate

## Open questions
- Is late payment charged at the price on the transaction or today's price?
- Are rejected kg excluded from the paid total?
- How does wet grain change the quantity or price?
