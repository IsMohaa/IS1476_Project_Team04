# D2 — Client rulings supplement

Source: instructor's team-wide clarification supplied in the project conversation (rulings 1–11). All teams must apply these rulings as part of the specification. This supplement extends the existing D2 without rewriting its original questions or evidence. The question column restates the issue resolved; it does not claim that Member 1 personally submitted every question.

| Ruling / requirement | Question or ambiguity | Client ruling | Required action / traceability |
| --- | --- | --- | --- |
| 1.1 R1.2–R1.3 | Warning and graduating simultaneously: which limit? | 12 credits; warning takes precedence. | R1 decision table; AI-R1-21 revised expectation 12; synthetic fixture. |
| 1.2 R1.4 | How is graduation determined? | 21 or fewer remaining of 134; no study-plan, offering, prerequisite or timetable check. | R1 boundaries 20/21/22. |
| 1.3 R1 / §5 | Are graduating and final-term students different? | Same meaning. | Use consistent definition in D1/D3. |
| 1.4 R1 | Do repeated credits count toward load? | Yes, all registered term credits count. | Verify repeat at and above credit ceiling; additional coverage needed if absent. |
| 1.5 R1.2 | Missing GPA? | All supplied students have GPA; if handled, missing GPA is not below 2.00 and limit is 18. | Optional synthetic robustness case; do not claim seed data contains missing GPA. |
| 2.1 R2 | Lowest passing prerequisite grade? | D or better. | R2 grade boundaries. |
| 2.2 R2 | Valid grade scale? | A, A-, B+, B, C+, C, D in order; no C-, D-, DN or F in supplied grade scale. | Use actual grade classes; label any synthetic grade. |
| 2.3 R2 | Does repeating a passed D cancel the prerequisite? | No; the existing D remains a pass. | R2 repeat/prerequisite interaction. |
| 3.1 R3.3 | Meaning of immediately freed seat? | Available for next registration attempt, no timed waiting step. | Drop then attempt registration. |
| 4.1 R5 | Are deadlines date or time? | Date only; whole deadline day is inside window. TODAY and deadline in term.txt. | Test day before, deadline day and day after. |
| 5.1 R6.1 | Meaning of C or better? | C and all higher grades block a repeat; lower passing grade may be repeated. | R6 grade boundaries and C+ defect checks. |
| 5.2 R6.1 | May a failed course be repeated? | Yes; only a pass at C or above is blocked. | Synthetic failed grade if tested; no F in supplied data. |
| 6.1 §5 | What order and number of rejection messages? | R1 through R7; stop at first rejection; one message only. | Multi-rule decision table and integration assertions. |
| 6.2 §5 | Can a late add show credit or prerequisite rejection instead? | Yes, correct when earlier rule rejects; do not change order. | Do not log this specific behavior as a rule-order defect. |
| 6.3 N1 / D6 | Is a correct but non-actionable rejection a weakness? | Yes; log in D2 and raise in D6 under N1. | Usability finding, not a rule-order defect. |
| 7.1 N1 | Rule code or wording? | Plain language, not rule codes; assert meaning rather than exact wording. | D4 semantic assertions and D6 message evaluation. |
| 7.2 N2/N3 | How to measure two seconds? | Submission to result displayed; one user, ordinary conditions; no load testing. | D6 document timing method; at most two seconds. |
| 8.1 Waiting lists | Priority GPA and release scope? | GPA 3.00 and above; waiting lists out of scope. | No waiting-list tests required. |
| 9 Test data | Are warning+graduating, F or D+ present? | None present in supplied records. | Label any added fixtures and explain them in D3/D7; D+ named in R6.2 but absent from data. |
| 10 D2/D5/D7 | Defect vs unspecified behavior? | Contradiction of stated requirement → D5; unspecified → D2 assumption and D7. Crash or data loss always D5; security out of scope. | Reconcile classification and traceability; no invented requirements. |
| 11 §8 | What must be submitted? | One team archive named IS1476_Project_Team04 containing all nine separate deliverables and a repository copy. | Verify D1–D9 and export, not D7 alone. |

## Handoff

The above records supplement D2. Existing D1/D2/D8 and prior evidence are preserved unchanged. The R1/R6 revised diagnostic run is not evidence that all these rulings have been tested: additional repeated-credit and synthetic failed-course coverage should be checked, and Member 4 should reconcile N1/N2 with D6/D7. The final team D2 should include these rows beside the original questions.
