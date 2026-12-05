# Member 3 — Yasser Abdullah Alquraishi (445007809)

D3 test plan and cases, D5 consolidated defect log, traceability matrix, R3/R5/R7 tests.

## Files
- `IS1476_D3_Test_Plan_and_Cases_Member3.docx` — D3: plan, R3/R5/R7 cases and results, traceability matrix (5 pages).
- `IS1476_D5_Defect_Log_Member3.docx` — D5: the team's consolidated defect log (3 pages).
- Both follow the client's answers to team questions (rulings 1.1–11).
- `tests/qa/R3CapacityTest.java` (14 runs), `R5RegistrationWindowTest.java` (27),
  `R7DuplicateRegistrationTest.java` (9), `R3R5R7EndToEndTest.java` (4).
- `run_tests.bat` / `run_tests.sh` — Member 2's single-command runner, copied unchanged.
- `test_results_full_suite.txt` — one line per test.

## How to run (Windows)
1. Open the `StudentRegistration_student_build` folder (from 05_IS1476_Registration_System.zip).
2. Put `run_tests.bat` in it, beside `src` and `data`.
3. Put `junit-platform-console-standalone.jar` in the same place. Get it from Member 2,
   or download version 1.10.2 from junit.org and rename it to exactly that name.
4. Create `tests\qa\` and put in it Member 2's five files (Fixtures, WebSession,
   R2PrerequisiteTest, R4TimetableConflictTest, EndToEndWebTest) and these four.
5. Double-click `run_tests.bat`, or run it from a terminal in that folder.

Expected: **108 tests, 82 passed, 26 failed**
(Member 2: 54 / 38 / 16, Member 3: 54 / 44 / 10). No file in `data/` is changed.
