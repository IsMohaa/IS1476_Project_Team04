# Member 1 — Review and handoff

AI assistance disclosure: ChatGPT reviewed the supplied requirements, drafted the documents, generated the diagnostic suite and ran it on the original Java sources. The results are AI diagnostic evidence, not independently designed student tests. The student's own analysis, tests and client correspondence must be recorded separately. The team must compare its independently designed suite against AI output in D7 (Project Brief section 6). If member 1 has not yet designed tests independently, do so without using the generated cases as a source of original reasoning, or discuss how to document the assistance with the instructor.

## D3 — Test design contribution
Scope: R1.1–R1.4, R6.1–R6.2 and the first-reject requirement in specification section 5. AI_Test_Results.tsv is a traceable diagnostic case table (requirements, conditions, techniques, inputs, expected and actual outcomes, result and defect ID). It is also an input to the team traceability matrix, not a replacement for the complete team matrix. BVA is used below/at/above the 12, 18 and 21 ceilings; GPA 1.99/2.00/2.01 assumes two-decimal GPA input; 20/21/22 credits remaining assumes A2. EP is used for grade classes, and a decision table for the interaction of graduation and academic warning. Registry integration fixtures isolate other rules; they are synthetic test data, not edits to the application. No browser E2E is claimed here; member 2 owns the team E2E and combined single-command suite. The suite does not establish full coverage of all input combinations or unlisted grades. Do not count ambiguous expectations as confirmed client defects.

## Reproduce diagnostic evidence
Extract the original 05 ZIP; open its StudentRegistration_student_build folder in Terminal. Copy AI_R1_R6.java there. JDK 17+ required. Run:

```sh
javac -d out src/registration/*.java
javac -cp out -d out-tests AI_R1_R6.java
java -cp out:out-tests AI_R1_R6
```

On Windows replace the classpath colon in the last command with a semicolon. The diagnostic runner prints PASS/FAIL and continues through all cases; a zero process exit does not imply all checks pass. Save actual output separately. The original source was unchanged; two container runs produced identical output. See Execution_Log.txt. IDs starting AI are local evidence IDs, not official course requirement codes.

## D7 — AI diagnostic subsection (draft; not the human-vs-AI comparison)
The AI-generated diagnostic suite executed 34 checks on the original system, including rule-engine and Registry integration checks. Twenty-six passed and eight failed. The failures consolidate into three confirmed specification discrepancies (credit ceiling, C+ repeat, first-reject order) and one provisional discrepancy under assumptions A1/A2 (graduating and warning precedence). The diagnostic pass rate is 26/34 = 76.47%; it is not the overall project pass rate and does not prove completeness. The findings must be reconciled with team defect IDs and the independently designed suite. The expected result for AI-R1-21 is provisional. The team must include the actual human-vs-AI comparison and generated output appendix; no comparison is fabricated here.

Student contribution: Member 1 supplied views on correct registration times, response speed, seat availability, prerequisite enforcement, clear rejection messages, offline operation, a proposed successful task time below 180 seconds, final-term credit limits, and credit/grade test logic. See Member1_Updated_Analysis.docx for the AI-assisted English wording and technical corrections. Independent cases, results, defect IDs and repository references remain to be added.

## D9 — suggested slide content (three short slides, not an official slide count)
1. Quality requirements: enrolled students; correct registration, quick response, understandable rejection and offline access; product quality vs quality in use.
2. Test design: R1 / R6; EP, BVA and decision table; clarify the graduating threshold and warning priority. Explain your own choices.
3. Findings: report verified student results and IDs; if presenting the AI diagnostics, identify them as AI evidence (34 checks, 26 pass, 8 fail; one assumption-dependent finding). Do not present these as your own independent tests.

## Final review gates
- D1: personal rationale and proposed three-minute target now integrated; confirm task scenario and measurement with usability lead (C1).
- D2: send at least three written questions; record actual answers or assumptions and test evidence (M1).
- R1/R6: independently designed tests, actual execution and traceability; coordinate automated suite with member 2 (C2/C3).
- D5: reconcile duplicates, reproduce and justify severity/priority (C4).
- D7/D9: real contribution evidence, AI disclosure and comparison; no invented results (C6/C7).
- D8: actual names, contributions, repository history, all signatures; use official cover template with actual details (C7).
- Team submission: all D1–D9 and repository export; verify LMS deadline (Week 15) and earlier milestones. 

Sources: 04_IS1476_Project_Brief_and_Rubric.docx sections 2–9 and C1–C7; REQUIREMENTS.md sections 1, 3–5; supplied RegistrationRules.java, Student.java, Registry.java; README.md; ISO/IEC 25010:2023 and ISO/IEC 25019:2023.

## Updated file navigation
Member1_Updated_Analysis.docx combines D1, D2 and D3 rationale; the three separate documents contain the same text for team assembly. Do not submit duplicate copies. The official report template is preserved unchanged for the entire team, not a separate cover for every member.
