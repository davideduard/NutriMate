Create a pull request for the current branch. Usage: /pr [base-branch]

If no base branch is provided, default to `main`.

Follow these steps exactly:

1. Determine the base branch: use `$ARGUMENTS` if provided, otherwise use `main`.

2. Run these commands in parallel to gather context:
   - `git status`
   - `git log origin/<base-branch>...HEAD --oneline`
   - `git diff origin/<base-branch>...HEAD --stat`
   - `git diff origin/<base-branch>...HEAD`

3. Check if the current branch has a remote tracking branch. If not, push it first with `git push -u origin HEAD`.

4. Based on the diff and commit history, draft:
   - A concise PR **title** (under 70 chars) that describes *what* changed
   - A PR **body** using this template:
     ```
     ## Summary
     <2-4 bullet points describing what changed and why>

     ## Changes
     <bullet list of notable files/areas changed>

     ## Test plan
     <checklist of how to verify this works>

     🤖 Generated with [Claude Code](https://claude.com/claude-code)
     ```

5. Create the PR with:
   ```
   gh pr create --base <base-branch> --title "<title>" --body "$(cat <<'EOF'
   <body>
   EOF
   )"
   ```

6. Output the PR URL so the user can open it.
