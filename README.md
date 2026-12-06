# IS1476 — Project Team 04

**Course:** IS1476 — Software Quality and Experience  
**Project:** Al-Manara University Student Registration System

## Project overview

Our team reviewed the system requirements, designed and ran tests for R1–R7, recorded defects, evaluated usability and reported quality findings. The original application and requirements are in [system](system/). The deliverables are organised by D1–D9.

## Team members

| Name | Role | Deliverables | Requirements |
| --- | --- | --- | --- |
| Mohammad Aljaffan | Test lead | D1, D2, D8 | R1, R6 |
| Mohammed Habbas Alhabbas | Automation | D4 | R2, R4 |
| Yasser Abdullah Alquraishi | Test design and defects | D3, D5 | R3, R5, R7 |
| Mohanad Ibrahim Alshabri | Usability and reporting | D6, D7, D9 | N1–N3 |

The allocation follows the [original D8 work-allocation record](D8_Work_Allocation/D8_Work_Allocation.docx).

## Project deliverables

| ID | Deliverable |
| --- | --- |
| D1 | [Quality requirements](D1_Quality_Requirements/) |
| D2 | [Ambiguity log and client clarifications](D2_Ambiguity_Log/) |
| D3 | [Test plan and test cases](D3_Test_Plan_and_Cases/) |
| D4 | [Automated test suite, R1–R7 evidence and runners](D4_Automated_Test_Suite/) |
| D5 | [Defect log](D5_Defect_Log/) |
| D6 | [Usability evaluation, screenshots, measurements and scripts](D6_Usability_Evaluation/) |
| D7 | [Quality report and AI comparison evidence](D7_Quality_Report/) |
| D8 | [Work allocation and supporting records](D8_Work_Allocation/) |
| D9 | [Presentation slides (PPTX and PDF)](D9_Presentation/) |

## Running the tests

Use JDK 17 or later. For the JUnit tests, place `junit-platform-console-standalone.jar` (JUnit Platform Console Standalone 1.10.2, as specified in the original team instructions) inside `system/`. The JAR is not tracked in the repository. See [system instructions](system/README.md). Run these commands from the repository root:

| Suite | Linux/macOS | Windows |
| --- | --- | --- |
| Designed JUnit suite (R2–R5, R7 and end-to-end) | `sh D4_Automated_Test_Suite/run_tests.sh` | `D4_Automated_Test_Suite\\run_tests.bat` |
| R1/R6 diagnostic checks | `bash D4_Automated_Test_Suite/run-member1-checks.sh` | `powershell -ExecutionPolicy Bypass -File D4_Automated_Test_Suite/run-member1-checks.ps1` |
| R1/R6 AI diagnostic run | `bash D4_Automated_Test_Suite/run-ai-checks.sh` | `powershell -ExecutionPolicy Bypass -File D4_Automated_Test_Suite/run-ai-checks.ps1` |
| Separate AI-generated R2/R4 suite | `sh D7_Quality_Report/AI_Comparison_R2_R4/run_ai_suite.sh` | `D7_Quality_Report\\AI_Comparison_R2_R4\\run_ai_suite.bat` |

The designed JUnit suite includes the nine original qa classes. Fixtures use the original seed data or explicitly added in-memory data; end-to-end tests use the local WebApp. Recorded results are in [D4](D4_Automated_Test_Suite/). The runners use the system folder as the application working directory and write fresh results there rather than overwriting archived evidence. Failures are expected on the supplied system.

The original R2/R4 suite recorded 54 tests (38 pass, 16 fail); the combined JUnit report recorded 108 (82 pass, 26 fail). The R1/R6 revised diagnostics recorded 34 checks (27 pass, 7 fail), plus 12 additional checks (8 pass, 4 fail) supporting DEF-07 and DEF-04. The existing team reports use the earlier 142-check total; the additional 12 checks have not been integrated into those reports. The JUnit and diagnostic runners remain separate; a single command covering every team test has not been verified.

## Evidence and AI declaration

- [D2 client ruling supplement](D2_Ambiguity_Log/D2_Client_Rulings_Supplement.md) and [client announcement](D2_Ambiguity_Log/Client_Announcement.webp).
- [Original cover and appendices](D8_Work_Allocation/Supporting_Evidence/) contain client, manual test, execution and Git evidence.
- [Original R1/R6 evidence](D4_Automated_Test_Suite/R1_R6/Original_Test_Evidence/) retains earlier assumptions, generated output, execution logs and guided design; the AI-R1-21 expectation was corrected after the client ruling.
- [R1/R6 revised results](D4_Automated_Test_Suite/R1_R6/tests/qa/Revised_Results.tsv) and [supplementary results](D4_Automated_Test_Suite/R1_R6/tests/qa/Supplement_Results.tsv).
- [R2/R4 AI comparison](D7_Quality_Report/AI_Comparison_R2_R4/) and [D7 Appendix A](D7_Quality_Report/02_Appendix_A_Test_and_AI_Evidence/) retain the original generated tests, prompts and results separately from designed tests.
- ChatGPT assisted Mohammad Aljaffan with requirements review, drafting, guided design, diagnostic generation, execution and analysis. Generated and guided cases are not independently designed student tests; the original evidence is retained. The assessed comparison must distinguish designed tests from AI output.

For D6 reproduction, use JDK 17+, Python 3, Playwright and Chromium. From `D6_Usability_Evaluation/05_Scripts/`, run `python3 run_usability_eval.py ../../system` in an independent working copy; the script writes data and screenshots, and the timings may vary. The script uses /tmp/d6out (Windows may need a path adjustment). D7 includes the report, Appendix A, measurement data, figures and figure script.

## Submission

Submit one archive named `IS1476_Project_Team04` containing all nine separate deliverables and a repository export, as required by the Project Brief and client ruling 11. Check signatures, report totals, reproducibility and the presentation before submission. Academic documents, original evidence and system source were retained; earlier removed contribution drafts remain in [Git history and the earlier backup](https://github.com/IsMohaa/IS1476_Project_Team04/tree/backup/member1-before-final-cleanup-b10ddda).
