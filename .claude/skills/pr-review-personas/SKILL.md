---
name: pr-review-personas
description: Multi-persona PR review. Spawns five isolated reviewer agents (Security, Senior Engineer, Product Manager, Maintainability/Tech Lead, QA/Test Engineer) that each see only the diff, then a Challenger agent that sees the diff + every comment and prunes the noise. Surviving comments are auto-posted as inline PR comments. Use when the user says "persona review", "/pr-review-personas", "review this PR with personas", or asks for a multi-reviewer / challenged review.
---

# Persona PR Review

Fan out to five independent reviewers, then fan in through a challenger that adjudicates. Each persona is a **separate agent** that sees *only the diff* — no shared context, so no groupthink. The challenger is the only agent with the full picture (diff + all comments).

## Usage

`/pr-review-personas [PR-number]`

- With a number: review that GitHub PR.
- Without: review the current branch's open PR (`gh pr view`), or the diff vs the base branch if no PR exists yet.

## Steps

### 1. Resolve the target and fetch context once

```bash
# PR number from $ARGUMENTS, else the current branch's PR
PR="${ARGUMENTS:-$(gh pr view --json number -q .number)}"
gh pr view "$PR" --json number,title,body,baseRefName,headRefName,headRefOid
gh pr diff "$PR"
```

Keep the diff. If it's very large (>~1500 changed lines), don't inline the whole thing into every agent — instead pass each agent the PR number and the list of changed files, and tell them to `gh pr diff "$PR"` themselves.

### 2. Fan out — five persona agents IN PARALLEL

Spawn all five in a **single message** (parallel Agent calls, `subagent_type: general-purpose`). Give each the **same diff** and the **same output contract** below, but a different charter. Do **not** tell any persona what the others are doing.

Shared output contract (put this in every persona prompt verbatim):

> Return ONLY a YAML list of findings, no prose. Each finding:
> ```yaml
> - file: relative/path/from/repo/root
>   line: <line number in the NEW version of the file, must appear in the diff>
>   severity: high | medium | low
>   title: <one line>
>   body: <what's wrong and the concrete fix. Reference the code.>
> ```
> If you find nothing real, return `[]`. Do not invent issues to fill space. Only flag lines that are part of this diff.

Charters:

- **Security** — authn/authz gaps, injection, secrets in code/logs, weak crypto, token handling, missing input validation at trust boundaries, sensitive data exposure, unsafe defaults. Be concrete about the exploit.
- **Senior Engineer** — correctness bugs, logic errors, unhandled errors/null, race conditions, resource leaks, misuse of framework/library APIs, broken edge cases. Bugs over style.
- **Product Manager** — does the change deliver the stated intent (use the PR title/body)? user-facing behavior, error messages, missing requirements, scope creep, breaking changes a client would feel. Not code style.
- **Maintainability / Tech Lead** — naming, coupling, dead/duplicated code, over-engineering (speculative abstraction, config for constants), and consistency with existing patterns in the repo (CLAUDE.md if present). Flag complexity that someone decodes at 3am.
- **QA / Test Engineer** — missing or weak tests, untested error paths and edge cases (nulls, empties, boundaries, concurrency), happy-path-only coverage, brittle/flaky setups, and assertions that don't actually assert the behavior changed. Flag logic that ships with no runnable check.

### 3. Aggregate

Collect all four YAML lists into one set, tagging each comment with its persona. De-dupe obvious exact overlaps but keep near-duplicates for the challenger to judge.

### 4. Fan in — the Challenger agent

Spawn ONE agent (`subagent_type: general-purpose`) with the **diff + the full aggregated comment list**. Its charter:

> You are a skeptical reviewer of reviewers. For each comment decide KEEP or CUT.
> CUT if: factually wrong, not actually in this diff, pure nitpick with no real cost, out of scope for this PR, or a duplicate of a stronger comment. KEEP only comments that are correct, in-scope, and actionable.
> Also flag any two comments that contradict each other and pick the right one.
> Return YAML:
> ```yaml
> - file: ...
>   line: ...
>   severity: ...
>   body: "[persona] <comment, lightly edited for clarity>"
>   verdict: keep | cut
>   reason: <why, one line>
> ```

### 5. Post surviving comments

Print the full verdict table first (kept + cut, with reasons) so the user sees what was filtered. Then auto-post the KEPT comments as a single inline PR review:

```bash
# Build comments[] from kept findings: {path, line, side:"RIGHT", body}
# HEAD sha for the review:
SHA=$(gh pr view "$PR" --json headRefOid -q .headRefOid)
gh api "repos/{owner}/{repo}/pulls/$PR/reviews" \
  -f commit_id="$SHA" -f event="COMMENT" -f body="Persona review (Security · Senior Eng · PM · Tech Lead · QA), challenger-filtered." \
  --input - <<'JSON'
{ "comments": [ { "path": "...", "line": 0, "side": "RIGHT", "body": "..." } ] }
JSON
```

Use `event: "COMMENT"` — never auto-APPROVE or REQUEST_CHANGES. If the GitHub API rejects a comment because its line isn't in the diff, drop it from the inline batch and append it to the review summary `body` instead. Report the posted review URL.

<!-- ponytail: personas are general-purpose agents with charter prompts, not custom agent types; the isolation is just "don't share context between calls". No debate round — parallel-independent + challenger is enough. Add a debate pass only if reviews keep missing cross-cutting issues. -->
