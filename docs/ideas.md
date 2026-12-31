# Miller's record book app

## Goal
Replace a maize miller's handwritten record book.
The app records ownership changes, services and goods held for customers.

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

- Items: money, maize, flour, bran, beans, milling
- A session is one deal or activity with its transactions
- Milling is a service: amount is the input maize, unit_value is the charge per kg
- The mill's own milling is not recorded
- Transaction metadata: bag weights, wet, rejected kg, texture

## Units
- Weight is stored in whole grams, priced per kg
- Money is stored in whole shillings, with unit_value 1

## Signs and balance
- `+` into the mill's hands, `-` out of them
- Services the mill gives are `-`
- unit_value is empty for goods that move without changing ownership
- Held flour and bran are pre-filled from milling percentages and can be edited
- Weights are entered in steps of 0.5 kg; estimates are rounded to the same step
- unit_value is whole shillings; each line's value is rounded to the nearest shilling
- Money balance: sum of the values of a profile's priced transactions
- Positive: mill owes them. Negative: they owe the mill
- Unpriced goods keep a kg balance per item
- UI shows words, not signs

## Changes
- `correction` fixes a mistake, `amendment` replaces terms
- `replaces_id` points to the old record, which is kept but not counted

## Version 1
- Search: opens ready to type; a name shows balance and history
- New entry: name, product rows (including milling), money paid now
- Mistakes: void and re-enter, the old row is kept
- Opening balances: tagged `opening`, not counted as money paid that day

## Before shipping
- Automatic periodic CSV export of all tables with IDs
- A copy must be able to leave the phone

## Moving from a book
Stop writing in the book, use the app, add old records gradually.
Balances, credits and debts per profile first (recommended, not enforced).

## Later
Bag entry, correction screen with tags, photos, OCR after a handwriting test, loans and interest, electricity usage, documents.

## Reuse from TransactionManager
- Keep: UI, product rows, default prices, void and re-enter
- Change: data layer, signs, recording money paid out
- No data to migrate

## Open questions
- Is late payment charged at the price on the transaction or today's price?
- Are rejected kg excluded from the paid total?
- How does wet grain change the quantity or price?
