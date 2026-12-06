#!/bin/sh
# Runs the AI-generated R2/R4 suite (kept apart from D4) against the application.
# Run from the build folder: sh ai-comparison/run_ai_suite.sh
cd "$(dirname "$0")/../../system" || exit 2
JUNIT=junit-platform-console-standalone.jar
rm -rf build/ai
mkdir -p build/ai/app build/ai/tests
javac -encoding UTF-8 -d build/ai/app src/registration/*.java || exit 1
javac -encoding UTF-8 -cp "build/ai/app:$JUNIT" -d build/ai/tests ../D7_Quality_Report/AI_Comparison_R2_R4/generated/*.java || exit 1
java -jar "$JUNIT" execute --disable-banner --disable-ansi-colors --details-theme=ascii --class-path "build/ai/app:build/ai/tests" --select-package aigen --reports-dir build/ai/reports
