# Miller's record book app

## Goal
Replace a maize miller's handwritten record book.
The app records ownership changes, services and goods held for customers.

Database rules are in [docs/database.md](docs/database.md).

## Constraints
- Android, offline, simple UI
- No paid services or in-app payments (payments received are recorded)
- Kotlin, built with GitHub Actions
- Same signing key for every build, kept in GitHub Secrets

## Version 1
- Search: opens ready to type; a name shows balance and history
- New entry: name, product rows (including milling), money paid now
- Mistakes: void and re-enter, the old row is kept
- Opening balances: entered as their own records (see database rules)

## Before shipping
- Automatic periodic CSV export of all tables with IDs
- A copy must be able to leave the phone

## Moving from a book
Stop writing in the book, use the app, add old records gradually.
Balances, credits and debts per profile first (recommended, not enforced).

## Reuse from TransactionManager
- Keep: UI, product rows, default prices, void and re-enter
- Change: data layer, signs, recording money paid out
- No data to migrate
