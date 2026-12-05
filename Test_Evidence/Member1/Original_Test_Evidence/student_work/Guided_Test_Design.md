# Member 1 — R1 and R6 guided test design

Student's supplied approach: add current and candidate credits, compare with the permitted limit, and check the prior course grade. The student originally proposed minimum hours and failed/dropped courses; minimum hours are not specified and the repeat outcome for failed/dropped courses is not explicit in R6. The examples below were refined by AI from the student's approach and requirements; they are not independent human test cases. The earlier AI suite has already been seen by the student. The team should preserve a genuinely independent human suite (e.g. Member 2's R2/R4 work before AI generation) for the assessed comparison and clarify disclosure with the instructor if needed.

## Step 1 — Conditions and expected outcomes
All other rules must be satisfied (open registration window, available seat, no conflicts, no unsatisfied prerequisites, no duplicate, and for credit cases no blocked prior grade). Use fresh state for each case. These are design examples only; actual results for these examples are not claimed here.

| Example ID | Requirement | Condition | Technique | Input | Expected for isolated rule |
|---|---|---|---|---|---|
| G01 | R1.1 | Normal ceiling | BVA | GPA 3.0, completed 80; current 14 + 3 = 17 | Allowed |
| G02 | R1.1 | Normal ceiling | BVA | Same profile; 15 + 3 = 18 | Allowed |
| G03 | R1.1 | Normal ceiling | BVA | Same profile; 16 + 3 = 19 | Rejected by R1 |
| G04 | R1.2 | Warning ceiling | BVA | GPA 1.85, completed 80; 8 + 3 = 11 | Allowed |
| G05 | R1.2 | Warning ceiling | BVA | Same profile; 9 + 3 = 12 | Allowed |
| G06 | R1.2 | Warning ceiling | BVA | Same profile; 10 + 3 = 13 | Rejected by R1 |
| G07 | R1.3 | Graduating ceiling (A2) | BVA | GPA 3.0, completed 113; 17 + 3 = 20 | Allowed |
| G08 | R1.3 | Graduating ceiling (A2) | BVA | Same profile; 18 + 3 = 21 | Allowed |
| G09 | R1.3 | Graduating ceiling (A2) | BVA | Same profile; 19 + 3 = 22 | Rejected by R1 |
| G10–G12 | R1.2 | GPA cutoff | BVA | Completed 80; GPA 1.99, 2.00, 2.01 (two-decimal assumption) | 12, 18, 18 hours respectively |
| G13–G15 | R1.3–R1.4 | Remaining hours | BVA | Completed 114, 113, 112; GPA 3.0 | Remaining 20, 21, 22; graduating yes, yes, no under A2 |
| G16 | R1.4 | Degree total | EP | Completed 134 | Remaining 0 |
| G17 | R1.2–R1.3 / §5 | Warning + graduation | Decision table | GPA 1.85, completed 119 | 21 under A1/A2; provisional |
| G18 | R6.1 | Blocked grade | EP | Previous A | Repeat rejected |
| G19 | R6.1 | Blocked grade near boundary | EP / ordered boundary | Previous C+ | Repeat rejected |
| G20 | R6.1 | Blocked grade at boundary | EP / ordered boundary | Previous C | Repeat rejected |
| G21 | R6.2 | Allowed grade near boundary | EP / ordered boundary | Previous D+ | Repeat allowed |
| G22 | R6.2 | Allowed grade | EP | Previous D | Repeat allowed |
| G23 | §5 / R1.1 / R6.1 | Two violated rules | Decision table / integration | Normal student, 16 + 3 hours and prior C | R1 rejects first |

A1 = graduating exception overrides warning; A2 = 21 or fewer credits remaining qualifies as graduating (provisional). Do not treat these as client-confirmed until clarified. G IDs are local example IDs, not instructor requirement IDs. For synthetic fixtures, distinguish the isolated rule from full registration and report the method used. No minimum load or policy for already graduated students is added. Do not include waiting lists in testing.

## Step 2 — Your own work (record it before execution)
Write your own concrete test conditions, values and expected results, including why each represents a boundary/class. If assisted, declare that rather than calling the cases independently designed. Use a fresh system state per case, record environment and actual outcomes, and share cases with Member 2 for automation. For a manual UI case, note the actual student, section, date and starting schedule; if the seed data cannot isolate the rule, coordinate a synthetic fixture with Member 2 rather than inventing UI observations. The provided AI suite uses synthetic inputs, not the seed students.

| Test ID | Requirement | Condition | Technique / rationale | Preconditions / input / steps | Expected | Actual | Status | Evidence / defect ID |
|---|---|---|---|---|---|---|---|---|
| [your ID] | | | | | | | Not run | |
| [your ID] | | | | | | | Not run | |

## Step 3 — Review
- Verify expected outcomes against REQUIREMENTS.md before running; do not derive expectations from faulty code.
- Check both sides of each credit and GPA boundary; check both allowed and prohibited grade classes.
- Reproduce a failure and link it to the relevant requirement and one consolidated defect. Severity = impact; priority = urgency; justify each independently.
- Share the actual case IDs, outcomes and defect references with Member 3 for the single team traceability matrix. Share summary and evidence with Member 4 for D7/D9.
- Reproduce existing AI evidence separately with the supplied command. AI results cannot be renamed as independent student results.

Sources: system/REQUIREMENTS.md §3 (R1/R6), §5; Project Brief §2, §3 (D3–D5), §6, C2–C4/C6.
