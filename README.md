# IS1476 — Project Team 04

**Course:** Software Quality and Experience  
**System:** Al-Manara Student Registration System

## Work allocation (D8)

| Member | Primary deliverables | Assigned test scope |
| --- | --- | --- |
| [Member1](Member1/) | D1 Quality Requirements, D2 Ambiguity Log, D8 Work Allocation | R1 / R6 |
| [Member2](Member2/) | D4 Automation | R2 / R4 and end-to-end tests |
| [Member3](member3/) | D3 Test Design and D5 Defect Log | R3 / R5 / R7 |
| [Member4](member4/) | D6 Usability, D7 Quality Report, D9 Presentation | N1–N3 evaluation |

Every member contributes tests. The allocation is based on the existing D8 record; supporting contributions to another member's deliverable are not separate team-final deliverables.

## Deliverable locations

| ID | File or folder |
| --- | --- |
| D1 | [Quality requirements](Member1/Final_Deliverables/D1_Quality_Requirements.docx) |
| D2 | [Consolidated ambiguity log (all client rulings)](Member1/Final_Deliverables/D2_Ambiguity_Log.docx) |
| D3 | [Test plan and cases](member3/IS1476_D3_Test_Plan_and_Cases_Member3.docx), with [Member 1 contribution](Member1/Final_Deliverables/D3_Member1_Test_Design.docx) |
| D4 | [Member 2 automation](Member2/), [Member 3 automation](member3/D4_Automated_Tests/), [Member 1 R1/R6 diagnostic tests](Member1/Final_Deliverables/tests/qa/) |
| D5 | [Consolidated defect log](member3/IS1476_D5_Defect_Log_Member3.docx), with [Member 1 contribution](Member1/Final_Deliverables/D5_Member1_Defect_Log.docx) |
| D6 | [Usability evaluation](member4/IS1476_D6_Usability_Evaluation_Member4/) |
| D7 | [Quality report](member4/IS1476_D7_Quality_Report_Member4/), with [Member 1 contribution](Member1/Final_Deliverables/D7_Member1_Quality_Report.docx) |
| D8 | [Existing signed work-allocation record](Member1/Final_Deliverables/D8_Work_Allocation.docx); [updated record awaiting all signatures](Member1/Final_Deliverables/D8_Work_Allocation_For_Signatures.docx) |
| D9 | [Presentation](member4/IS1476_D9_Presentation_Group4/) |

## Member 1 supporting evidence

- [Final deliverables and contributions](Member1/Final_Deliverables/): primary D1/D2/D8 files plus R1/R6 test design, execution, defects, reporting contributions, cover and appendices.
- [Original test evidence](Member1/Original_Test_Evidence/): preserved historical AI tests, logs, guided test design and template. Earlier assumptions are superseded by the client rulings; these records are historical, not final expectations.
- [Client announcement image](Member1/Final_Deliverables/Client_Announcement.webp).
- [Revised R1/R6 results](Member1/Final_Deliverables/tests/qa/Revised_Results.tsv): recorded 34 checks, 27 passed, 7 failed. [Historical results](R1_R6_Test_Results.txt): 34 checks, 26 passed, 8 failed; includes superseded warning/graduation expectation. See the [Member 1 handoff and provenance](Member1/README.md) for the evidence classification and updated test cases.

- [Supplemental R1/R6 tests and actual results](Member1/Final_Deliverables/tests/qa/Supplement_Results.tsv): 12 additional checks, 8 passed, 4 failed. These reinforce DEF-07 and DEF-04; no new unique defect is claimed. The previous 142-check team report remains a historical snapshot pending reconciliation.
- [Member 1 handoff](Member1/README.md): traceability, reproducibility and pending approval.

## Running tests

- Both Member 1 test sets (JDK): `bash run-member1-checks.sh` or `powershell -ExecutionPolicy Bypass -File run-member1-checks.ps1` from the repository root. The new wrapper writes two results files and returns nonzero for failures; the full team JUnit integration remains pending.
- R1/R6 original revised diagnostic suite (JDK): `bash run-ai-checks.sh` or `powershell -ExecutionPolicy Bypass -File run-ai-checks.ps1` from repository root. It prints PASS/FAIL; process success alone does not mean all tests pass.
- [Member 2 test instructions](Member2/TESTS_README.md).
- [Member 3 test instructions](member3/D4_Automated_Tests/README.md).
- [Original system](system/README.md).

The R1/R6 diagnostic runner is separate from the JUnit suite. Verify integration and reproducibility of the complete D4 suite before submission; do not sum overlapping or AI-generated runs as independent tests.

## Final submission checks

The project brief (sections 2, 3, 6, 8) and client announcement (ruling 11) require one archive named IS1476_Project_Team04 containing D1–D9 as separate deliverables and a repository copy. The D2 rulings are consolidated in the updated Word document. Reconcile the supplemental R1/R6 contributions with D3–D5 and D7; obtain all signatures on the proposed updated D8 before replacing the existing signed record. Verify D8 signatures and commit references against actual work; existing signed documents have not been altered. Report the AI comparison and retain generated output as evidence. Do not treat this repository index as proof that every deliverable has been validated.
