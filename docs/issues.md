# Issues

From reading the code and latest brief. The app has not been built or run.

## Bugs
- [ ] Money paid out is never saved (only `amountIn > 0` is recorded)

## Changes to match ideas.md
- [ ] Flip signs: into the mill is `+`, out is `-`
- [ ] Replace the two log tables with sessions and transactions
- [ ] Use UUIDs for IDs
- [ ] Store weight as whole grams instead of `Float`
- [ ] Replace the rejected yes/no with rejected kg
- [ ] Add documents, links, bag entry, correction tags and backup

## Setup
- [ ] GitHub Actions build
- [ ] Fixed signing key in GitHub Secrets
- [ ] Mark the old briefs in `docs/` as replaced by `ideas.md`

## Ask the miller
- [ ] Late payment: price on the transaction, or today's price?
- [ ] Are rejected kg excluded from the paid total?
- [ ] How does wet grain change the quantity or price?
- [ ] What is the 6% deduction on some accounts?

## Next
1. Get the GitHub Actions build working on the current code
2. Rebuild the data layer
