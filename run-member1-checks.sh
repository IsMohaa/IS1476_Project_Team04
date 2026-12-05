#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p system/out system/out-tests
qa=Test_Evidence/Member1/Final_Deliverables/tests/qa
javac -d system/out system/src/registration/*.java
javac -cp system/out -d system/out-tests "$qa/AI_R1_R6.java" "$qa/R1R6Supplement.java"
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) sep=';' ;; *) sep=':' ;; esac
cp="system/out${sep}system/out-tests"
java -cp "$cp" AI_R1_R6 | tee system/out-tests/R1_R6_reproduced.tsv
status=0
java -cp "$cp" R1R6Supplement | tee system/out-tests/R1_R6_supplement.tsv || status=$?
if grep -q $'\tFAIL\t' system/out-tests/R1_R6_reproduced.tsv; then status=1; fi
exit "$status"
