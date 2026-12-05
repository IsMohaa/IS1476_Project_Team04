Reproduce the D6 measurements
Needs: JDK 17+, Python 3 with playwright + Chromium, the supplied StudentRegistration_student_build folder.
Command:  python3 run_usability_eval.py <path>/StudentRegistration_student_build
Output:   ../04_Data/task_results.json, ../04_Data/response_times.csv, ../03_Evidence/S*.png
Outcomes repeat exactly; millisecond timings vary slightly per run.
(The script compiles the app into /tmp/d6out; on Windows change that path.)
