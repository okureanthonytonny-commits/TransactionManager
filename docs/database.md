# Database changes

Read this before changing the database or the code that writes to it.

- `unit_value` is empty only for goods that move without changing ownership. Before saving an empty one, ask: is anyone owed for this?
- Money and milling lines always have a `unit_value`. For money it is 1.
- Empty is not 0. Do not use one for the other.
- Saved rows are not edited or deleted. A correction is a new row with `replaces_id`.
- A schema change needs a database version bump and, once there is real data, a migration.
