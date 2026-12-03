# Contributing (read this once, 5 minutes)

## The five rules
1. **main always runs.** Never push to `main` directly. One branch per task, a pull request, one review, merge.
2. **Merge every day.** Small PRs (under ~300 lines). Unmerged work on Friday night is a risk for everyone.
3. **Stay in your lane.** Edit only your own package, your own `templates/<module>/` folder and your own docs. Need a change in someone else's file? Open an issue or comment on their PR.
4. **Names come from the diagrams.** Class, method and component names are copied exactly from the diagrams. If you need a new name, update the diagram first.
5. **No new dependency without Member 1.** Everything needed is already in `pom.xml`. Ask in the team chat if you think something is missing.

## Git workflow
```bash
git checkout main && git pull origin main
git checkout -b feat/m4-score-fg-seed          # feat|fix|docs|test / member / topic
# ... work, run: mvn test ...
git add -A
git commit -m "feat(scoring): load real coefficients from CSV"
git push -u origin feat/m4-score-fg-seed        # then open a Pull Request on GitHub
```
- Commit messages: `type(module): short sentence` (feat, fix, docs, test, chore, refactor).
- Before pushing: `git pull origin main` into your branch, run `mvn test`, start the app once (`mvn spring-boot:run`).
- Merge conflicts: do not guess. Ask the owner of the file, or Member 1.
- Never use `git push --force`. Never commit passwords, tokens, or `data/*.db`.

## Review pairs (one approval needed)
M2 <-> M3, M4 <-> M5, M6 <-> M7. Member 1 reviews anything touching `pom.xml`, security, or shared files.

## Change requests (Waterfall rule)
After a diagram or interface contract is signed off, a change needs a short issue: **what** changes, **why**, **which documents** are affected. Member 1 approves.

## Definition of done (for every task)
- Code follows the diagram names and lives in the right package
- Unit tests for the logic you wrote (JUnit 5), `mvn test` is green
- App still starts and your screen works with the demo accounts
- A paragraph of 4-6 lines for the report is added to `docs/report/module-<name>.md`
