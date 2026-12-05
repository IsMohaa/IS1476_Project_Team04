# Member 1 — Current handoff

## Primary deliverables

- D1_Quality_Requirements.docx: prioritised, measurable product quality and quality in use; one page, linked to recorded D6 measurements.
- D2_Ambiguity_Log.docx: consolidated original questions and rulings 1–11 in one Word document (three pages). The separate historical supplement and announcement are retained as evidence.
- D8_Work_Allocation.docx: existing signed record retained unchanged. D8_Work_Allocation_For_Signatures.docx is the updated one-page record, pending review and all four signatures; use it as final D8 only after approval. Do not submit both as final deliverables.

## R1/R6 execution and traceability

The original revised diagnostic set records 34 checks (27 pass, 7 fail). The additional 12 integration checks in tests/qa/R1R6Supplement.java were executed on the original supplied Java sources using OpenJDK 21.0.12. The source blob hashes for Registry, RegistrationRules, Student, Term, Section, Course and RegistrationResult match the repository. Seed files and application code were not changed. See tests/qa/Supplement_Results.tsv for actual output.

| Condition | Cases | Outcomes | Defect |
|---|---|---|---|
| Repeated credits: normal limit 17/18/19 | SUP-01–03 | 2 pass, 1 fail | DEF-07 |
| Warning and graduating: 11/12/13 | SUP-04–06 | 2 pass, 1 fail | DEF-07 |
| A- and synthetic failed grade F | SUP-07–08 | 2 pass | — |
| First rejection R1/R5/R6 when late | SUP-09–10 | 1 pass, 1 fail | DEF-04 |
| Repeat at graduating limit 21 | SUP-11 | 1 fail | DEF-07 |
| First attempt, no prior grade | SUP-12 | 1 pass | — |

Numbers without an R prefix in the requirement column of the TSV identify instructor rulings. The expected outcomes are derived from the specification, not from the supplied implementation. BVA uses both sides of an inclusive limit; EP covers additional grade classes; decision tables isolate precedence. Fixtures are fresh and synthetic, including warning+graduating and F. Missing GPA is not a supported seed state (primitive double); no optional missing-GPA test is claimed.

Results: 12 checks, 8 pass, 4 fail. Three failures (SUP-02/05/11) reinforce DEF-07; SUP-09 reinforces DEF-04. No new unique defect is claimed. DEF-07: major impact because eligible registration is incorrectly refused, high priority before release. DEF-04: medium priority in existing D5; impact is wrong first rejection, which can impair recovery. Correct-but-non-actionable messages under correct rule order belong in D2/D6, not DEF-04.

Run from repository root: bash run-member1-checks.sh (Linux/macOS), or powershell -ExecutionPolicy Bypass -File run-member1-checks.ps1 (Windows). The command runs both diagnostic sets, writes outputs under system/out-tests, and returns nonzero if any case fails. The supplied build has known defects, so failure is expected. The 12-case results above were produced by direct javac/java execution, not by a verified fresh-clone run of the wrapper.

## Team integration and declaration

The earlier 142-check D3/D7 total is a historical snapshot. The additional 12 checks are supplemental; Member 3 and Member 4 should review and reconcile the new cases with the team matrix and report, rather than silently overwrite historical figures. All 46 Member 1 diagnostic checks (35 pass, 11 fail across the two recorded sets) are assisted evidence, not a substitute for independently designed student tests. The new documents and cases were prepared with AI support, as required to be declared by Project Brief §6. Member 1 must review, explain, and document actual independent test reasoning separately. Original evidence remains available. The repository does not establish earlier milestones before its recorded history.

The team still must integrate the full D4 suite in one reproducible command, consolidate D1–D9 in the final archive, verify signatures and conduct the presentation. No work or signatures have been fabricated.
