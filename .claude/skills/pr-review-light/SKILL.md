---
name: pr-review-light
description: Lightweight, startup-friendly PR review. A single reviewer reads the diff and reports only high-impact issues, optimizing for shipping speed. Two things are non-negotiable and block: security risks and anything that hurts customer experience. No personas, no nitpicks, no style policing. It is allowed — and expected — to report that nothing blocking was found. Use when the user says "light review", "/pr-review-light", "quick review", or asks for a fast, non-harsh PR review.
---

# Light PR Review

A single, fast review for a startup that ships. Speed is the default — most changes are fine and should go out. Only two things are worth stopping a PR for: a **security risk** or a hit to **customer experience**. Everything else is a suggestion at most, and silence is a valid result.

This is not the persona review. No fan-out, no challenger, no harshness. One pass, signal only.

## Usage

`/pr-review-light [PR-number]`

- With a number: review that GitHub PR.
- Without: review the current branch's open PR, or the diff vs the base branch if no PR exists yet.

## Steps

### 1. Get the diff

```bash
PR="${ARGUMENTS:-$(gh pr view --json number -q .number)}"
gh pr view "$PR" --json number,title,body,baseRefName,headRefName,headRefOid
gh pr diff "$PR"
```

If there's no PR yet, review the working diff vs the base branch (`git diff main...HEAD`).

### 2. Review — one pass, high-impact only

Read the diff with a startup lens: **the goal is to ship.** Assume the author knows the codebase. Default to approving.

Only flag something if it clearly fails one of these gates:

- **Security (zero tolerance)** — leaked secrets/keys, injection, missing authz/authn on a protected path, sensitive data in logs/responses, missing input validation at a trust boundary, unsafe defaults. Be concrete about the exploit.
- **Customer experience (zero tolerance)** — a real user hits a crash, data loss, a broken/confusing flow, a silent failure, or a regression in something that worked. The thing the customer feels.
- **High-impact correctness** — a bug that will actually fire in normal use (not a theoretical edge case).

Do **not** flag: style, naming, formatting, structure, "could be cleaner", speculative refactors, missing tests for trivial code, or anything that doesn't reach a gate above. If it wouldn't get someone paged or lose a customer, it's not a finding here.

### 3. Report

If nothing reaches a gate, say so plainly — e.g. *"No blocking issues. Security and UX gates clear. Ship it."* Finding nothing is a real, expected outcome; do not invent issues to look thorough.

Otherwise, list findings grouped by gate, each as:

```
[Security | Customer | Correctness] file:line — what's wrong, the concrete fix, and why it matters.
```

Keep it to genuinely high-impact items. A short list is the point. Optionally add a one-line "Nice-to-have (non-blocking):" footnote for anything minor, but only if it's actually useful — never pad.

Do not auto-post comments and never APPROVE or REQUEST_CHANGES via the API — just report to the user.

<!-- ponytail: one inline review pass, no agents spawned. The whole value is the tight gate (security + customer + real bugs only) and permission to return nothing. Add fan-out only if single-pass keeps missing things, which for a startup-speed review it shouldn't. -->
