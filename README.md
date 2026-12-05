# IS1476 - Project Team 04

**Course:** Software Quality and Experience  
**System:** Al-Manara University Student Registration System

## Team work

| Member | Main tasks | Tests |
| --- | --- | --- |
| [Member 1](Member1/) | D1, D2, D8 | R1 and R6 |
| [Member 2](Member2/) | D4 | R2 and R4, end-to-end tests |
| [Member 3](member3/) | D3, D5 | R3, R5 and R7 |
| [Member 4](member4/) | D6, D7, D9 | N1, N2 and N3 |

## Project deliverables

| ID | File or folder |
| --- | --- |
| D1 | [Quality requirements](Member1/IS1476_D1_Quality_Requirements_Member1/D1_Quality_Requirements.docx) |
| D2 | [Ambiguity log](Member1/IS1476_D2_Ambiguity_Log_Member1/D2_Ambiguity_Log.docx), [client rulings supplement](Test_Evidence/Member1/Final_Deliverables/D2_Client_Rulings_Supplement.md) |
| D3 | [Test plan and cases](member3/IS1476_D3_Test_Plan_and_Cases_Member3.docx) |
| D4 | [Member 2 automation](Member2/), [Member 3 automation](member3/D4_Automated_Tests/), [R1/R6 tests](Test_Evidence/Member1/Final_Deliverables/tests/qa/) |
| D5 | [Defect log](member3/IS1476_D5_Defect_Log_Member3.docx) |
| D6 | [Usability evaluation](member4/IS1476_D6_Usability_Evaluation_Member4/) |
| D7 | [Quality report](member4/IS1476_D7_Quality_Report_Member4/) |
| D8 | [Work allocation - existing signed record](Member1/IS1476_D8_Work_Allocation_Member1/D8_Work_Allocation.docx) |
| D9 | [Presentation](member4/IS1476_D9_Presentation_Group4/) |

## Tests and supporting evidence

Member 1's main folder has one folder for each of D1, D2 and D8. The three original Word files are restored without changing their contents. Read D2 with the client rulings supplement. The original [cover](Test_Evidence/Member1/Final_Deliverables/Cover_Page.docx) and [appendices](Test_Evidence/Member1/Final_Deliverables/Appendices_A_to_D_Evidence.docx) are kept in the shared evidence folder. Other files were moved to [Test_Evidence/Member1](Test_Evidence/Member1/) so the team keeps its tests, results, client evidence and earlier contributions. The earlier signed D8 was not changed.

- [R1/R6 revised results](Test_Evidence/Member1/Final_Deliverables/tests/qa/Revised_Results.tsv): 34 checks, 27 pass and 7 fail.
- [Extra R1/R6 results](Test_Evidence/Member1/Final_Deliverables/tests/qa/Supplement_Results.tsv): 12 checks, 8 pass and 4 fail. These support existing defects DEF-07 and DEF-04.
- [Original evidence](Test_Evidence/Member1/Original_Test_Evidence/): earlier assumptions and results, kept for traceability.
- [Member 1 notes](Test_Evidence/Member1/README.md): test methods, AI use and items to check.

The extra tests are not yet included in the other members' reports. The 142-check team total in those reports has not been changed.

## How to run

Use JDK 17 or later. From the repository root:

- Linux/macOS: `bash run-member1-checks.sh`
- Windows: `powershell -ExecutionPolicy Bypass -File run-member1-checks.ps1`

These scripts run both Member 1 diagnostic sets and save results in system/out-tests. Failures are expected on the supplied system. For the other tests, follow [Member 2 instructions](Member2/TESTS_README.md) and [Member 3 instructions](member3/D4_Automated_Tests/README.md). See [system instructions](system/README.md).

The whole-team single-command JUnit setup and the extra results still need team review before final submission. AI test evidence is kept and identified as required by section 6 of the Project Brief.

## Submission

The client requires one archive named IS1476_Project_Team04 with D1 to D9 as separate deliverables and a copy of the repository. The team must check signatures, final report totals, test reproducibility and the presentation before submitting.

