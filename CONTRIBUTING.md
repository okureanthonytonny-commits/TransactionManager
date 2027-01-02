# Contributing

Section order: [outline](docs/schemas/contributing.schema.json).

## Where to look
`README.md` describes the app and the version 1 scope.
Task status lives in GitHub Issues.
Before changing the database, read `docs/database.md`.

## At session start
Read the latest file in `docs/session_summaries/`, if there is one.
Read `conclusion` before `detail`.

## Session summaries
One file per session: `docs/session_summaries/session-NNNN.json` (zero-padded; the date goes inside)

Fields and allowed tags are in [the schema](docs/schemas/session_summary.schema.json).

- `conclusion`: one line that makes sense on its own
- `topics`: short lowercase keys. Reuse one before adding one.
- `refs`: link only what is on `main`, instead of repeating it.

Check before committing a summary:

    pip install "jsonschema<4.18"
    python scripts/check_summaries.py

## Issues
- Title: `type(scope): summary`, scope optional
- More than one step: a `- [ ]` checklist in the body, one line per step in the same format

## Branches and commits
- Branch: `type/short-topic`, such as `docs/v2-design`
- Commit: `type(scope): summary`, scope optional
- Recommended for file edits: `patchx` ([install](https://github.com/okureanthonytonny-commits/patchx#install)). Run `patchx --help` for usage, or `patchx --help schema|ops|states|examples`. It commits and pushes, so stay on your branch and try `--dry-run` first.
