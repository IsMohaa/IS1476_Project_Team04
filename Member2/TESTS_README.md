# D4 — Automated test suite

IS 1476 · Al-Manara Student Registration System

## Run it — one command

From the `StudentRegistration_student_build` folder:

| System | Command |
|---|---|
| Windows | `run_tests.bat` |
| macOS / Linux | `sh run_tests.sh` |

The command compiles the application and the suite into `build/`, runs every test,
prints the results as a tree, and writes the JUnit XML report to `test-reports/`.
It needs JDK 17+ and `junit-platform-console-standalone.jar` in this folder (already
there). No internet connection, database or browser is needed.

**Expected result on the supplied code: 54 tests, 38 passed, 16 failed.** The 16
failures are the defects the suite finds; each failure message says what the
requirement expected and what the system did. The result is the same on every run:
each test builds its own data, and each end-to-end test starts its own server.

If Windows asks whether Java may use the network the first time, you can choose
*Cancel*: the tests only talk to `localhost`.

## What is in it

```
tests/qa/
  Fixtures.java              shared test data: the seed files, plus clearly marked added data
  R2PrerequisiteTest.java    R2 - 18 cases (23 runs): rule function, Registry, rule order
  R4TimetableConflictTest.java  R4 - 20 cases: both interval boundaries, timetables, Registry, rule order
  EndToEndWebTest.java       11 end-to-end cases through the web interface
  WebSession.java            drives the real WebApp over HTTP, as a browser does
run_tests.bat / run_tests.sh the single command
```

Every test name starts with its case ID and the requirement it checks, for example
`R4-03 [R4.2, BVA] starts exactly when the booked slot ends`. The ID matches the test-case
tables in D3, so a failure in the report traces straight to a case, a requirement and a
defect in D5.

| Level | What it exercises | Classes |
|---|---|---|
| Unit | `RegistrationRules` and `MeetingTime` as pure functions | R2 / R4, "Rule function" groups |
| Integration | `Registry.register` / `drop`: rules applied in order, state, seats | R2 / R4, "Registration attempts" and "Rule order" groups |
| End-to-end | The running `WebApp`: sign in, press Add / Drop, read the page | `EndToEndWebTest` |

### How the end-to-end tests work

`WebSession.start(...)` runs the application's own `WebApp` on a free local port, the
same way `Main` does. The test then sends exactly what a browser sends when a student
presses **Add** or **Drop** (a form POST), follows the redirect, and reads the HTML page
the student would see: the notice at the top, the *My schedule* table, the registered
credit hours and the free-seat count. Nothing in the application is changed or mocked.

## Adding another member's tests

1. Put the class in `tests/qa/` and start it with `package qa;`.
2. Use `Fixtures.seed()` for the seed data, or `Fixtures.openTerm()` plus `course(...)`,
   `section(...)` and `student(...)` for added data. Do not edit the files in `data/`.
3. Start every `@DisplayName` with the case ID and the requirement, as above.
4. Run `run_tests.bat`. The new class is picked up automatically.

The starter files and any assignment test files in `tests/` (outside `tests/qa/`) are
deliberately not part of this suite.
