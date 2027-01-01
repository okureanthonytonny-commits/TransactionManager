# Contributing

## Current design
`docs/ideas.md` is the current design. The `maize_mill_brief*` files are older.
Task status lives in GitHub Issues.
Before changing the database, read `docs/database.md`.

## At session start
Read the latest file in `docs/session_summaries/`, if there is one.
Read `conclusion` before `detail`.

## Session summaries
One file per session: `docs/session_summaries/session-NNNN.json` (zero-padded; the date goes inside)

~~~json
{
  "date": "YYYY-MM-DD",
  "head": "short commit hash",
  "items": [
    {
      "topics": ["schema"],
      "tags": ["docs", "decision"],
      "conclusion": "One line that makes sense on its own",
      "detail": "Optional",
      "refs": ["commit hash or issue number"]
    }
  ]
}
~~~

- `topics`: short lowercase keys. Reuse one before adding one.
- `tags`: one kind, then one stage.
  - kind: `feat`, `bug`, `docs`, `chore`
  - stage: `idea`, `diagnosis`, `decision`, `mitigation`, `implementation`, `fix`
- `refs`: issue numbers, PR numbers or commit hashes. Link only what is on `main`, instead of repeating it.

## Branches and commits
- Branch: `type/short-topic`, such as `docs/v2-design`
- Commit: `type(scope): summary`, scope optional
