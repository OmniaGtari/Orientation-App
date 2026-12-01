# Interface contracts (sign on Wed 2 Dec)

| # | Contract | Provider | Consumer | Signed |
|---|----------|----------|----------|--------|
| 1 | `BigDecimal computeScoreFG(BacSection, Map<String,BigDecimal> gradesBySubjectCode, int year)` | Scoring (M4) | Profiles, Matching | [ ] |
| 2 | `ProfileSnapshot` fields (see `profiles/ProfileSnapshot.java`) | Profiles (M3) | Matching | [ ] |
| 3 | `Opportunity` with `List<EligibilityRule(criterion, operator, value, mandatory)>` | Catalog (M5) | Matching | [ ] |
| 4 | `List<MatchResult> MatchingService.recommend(Long studentId)` | Matching (M6) | Controllers/UI | [ ] |

Change after sign-off = change request (what, why, affected docs), approved by the lead.
