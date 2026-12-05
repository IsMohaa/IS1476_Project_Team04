#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p system/out system/out-tests
javac -d system/out system/src/registration/*.java
javac -cp system/out -d system/out-tests Test_Evidence/Member1/Final_Deliverables/tests/qa/AI_R1_R6.java
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) sep=';' ;; *) sep=':' ;; esac
java -cp "system/out${sep}system/out-tests" AI_R1_R6
