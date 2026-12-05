# Member 1 - supporting evidence

Main deliverables: [D1](../IS1476_D1_Quality_Requirements_Member1/), [D2](../IS1476_D2_Ambiguity_Log_Member1/) and [D8](../IS1476_D8_Work_Allocation_Member1/). The signed D8 and original Word files are unchanged.

- [Client announcement](Client_Announcement.webp) and [D2 supplement](D2_Client_Rulings_Supplement.md): client clarifications.
- [Cover](Cover_Page.docx) and [appendices](Appendices_A_to_D_Evidence.docx): original client, manual test, execution and Git evidence.
- [R1/R6 tests and results](tests/qa/): 34 revised checks (27 pass, 7 fail) and 12 extra checks (8 pass, 4 fail). The extra checks reinforce DEF-07 and DEF-04; the team reports still use the earlier 142-check total.
- [Original test evidence](Original_Test_Evidence/): earlier assumptions, AI output, execution logs, guided test design and the local Windows output. The original AI-R1-21 expectation was corrected after the client ruling. Recheck_Results.tsv was identical to AI_Test_Results.tsv; the single retained copy and the original logs preserve this evidence.
- Run from the repository root: `bash Member1/run-member1-checks.sh` or `powershell -ExecutionPolicy Bypass -File Member1/run-member1-checks.ps1`.

AI use: ChatGPT reviewed requirements, helped draft documents and guided test design, generated diagnostic cases and assisted execution and analysis. The generated and guided cases are not independently designed student tests. Member 1 executed tests locally and reviewed results. Keep the original outputs for Project Brief section 6; the team must document the actual designed-vs-AI comparison.

The separate D3, D4, D5 and D7 contribution reports and unsigned D8 draft were removed from the current tree. They remain in Git history and [the backup branch](https://github.com/IsMohaa/IS1476_Project_Team04/tree/backup/member1-before-final-cleanup-b10ddda). No test source, recorded result, signature or system source was changed.
