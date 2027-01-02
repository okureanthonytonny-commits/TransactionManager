# Database

Read this before changing the database or the code that writes to it.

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
- Weights are entered in steps of 0.5 kg; estimates are rounded to the same step
- Money is stored in whole shillings
- unit_value is whole shillings; each line's value is rounded to the nearest shilling
- Held flour and bran are pre-filled from milling percentages and can be edited

## unit_value
- Empty only for goods that move without changing ownership. Before saving an empty one, ask: is anyone owed for this?
- Money and milling lines always have one. For money it is 1.
- Empty is not 0. Do not use one for the other.

## Signs and balance
- `+` into the mill's hands, `-` out of them
- Services the mill gives are `-`
- Money balance: sum of the values of a profile's priced transactions
- Positive: mill owes them. Negative: they owe the mill
- Unpriced goods keep a kg balance per item
- Opening balances are tagged `opening`, not counted as money paid that day
- UI shows words, not signs

## Changes
- Saved rows are not edited or deleted
- `correction` fixes a mistake, `amendment` replaces terms
- A change is a new row whose `replaces_id` points to the old one, which is kept but not counted
- A schema change needs a database version bump and, once there is real data, a migration
