# Methodology: Waterfall

## Why Waterfall fits
1. Requirements are stable: Score FG formulas and eligibility rules are fixed and published yearly.
2. The course asks for design documents (UML, architecture) before implementation.
3. Deliverables are document-heavy with fixed dates; phases and sign-offs are easy to track.
4. A team of 7 with clear module ownership benefits from contracts agreed before coding.

## How it was applied
Six phases (requirements, general design, detailed design, implementation, testing, documentation),
each ending with a reviewed deliverable. After a sign-off, changes go through a short change request
(what, why, affected documents) approved by the lead.

## Honest limitation
With 7 days each phase lasts 1-2 days; the risk of Waterfall is discovering problems late. Mitigated
by a small frozen implemented subset, real sample data collected on day 1, and early integration tests.
