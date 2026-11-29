# IS 1476 — team starter repository
Created now with AI assistance. This is a local repository, not a published GitHub repository and not evidence of earlier team participation. The original system is unchanged. Member 1 supplied the opinions and test logic documented in the reports; document drafting, code and diagnostic execution were AI-assisted. Other members' contributions and signatures are not claimed.

## Where to start
- `system/`: original application and requirements.
- `member1/reports/`: D1, D2, D3 rationale, AI D5 draft, D8, official cover, report/presentation handoff.
- `member1/student_work/`: guided case-design worksheet. Examples are AI-assisted, not independently authored tests. Fill your own cases and actual results separately; ask the instructor about disclosure if unsure.
- `member1/ai_evidence/`: diagnostic code and actual results, for the AI appendix and comparison, not a substitute for human tests.

## Reproduce AI checks
From repository root: `bash run-ai-checks.sh` (macOS/Linux or Git Bash on Windows; on Windows PowerShell use `powershell -ExecutionPolicy Bypass -File run-ai-checks.ps1`). JDK 17+. The diagnostic prints all checks even when they fail. A zero exit code is not a claim that every check passed.

## Record your real contributions
After extracting the ZIP, open the repository root (this folder contains .git). Run `git log --oneline`, then set your real identity locally: `git config user.name "YOUR NAME"` and `git config user.email "YOUR EMAIL"`. After doing your own work, run `git add member1/student_work member1/reports` and `git commit -m "Document my actual test design and results"`. Each member should use their own real identity and commit their own changes. To share, create a private team repository and coordinate the remote with the team; do not overwrite their existing repository. If an existing repository already exists, copy these working files into it instead of replacing its history. The course requires version control from Week 2; this starter does not reconstruct earlier history. Export the actual team repository for submission.

## Final gates
Send questions and record replies/assumptions in D2; complete independent tests, results and traceability; align D5 with Member 3; sign D8 with real names/contributions; hand off reports and slide content to Member 4; present your own work and answer questions. Member 2 must integrate the team automation and interface end-to-end path and actual AI comparison. Sources: Project Brief sections 2–9 and rubric C1–C7; system/REQUIREMENTS.md sections 3–5.
