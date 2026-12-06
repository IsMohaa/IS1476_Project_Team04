#!/bin/sh
# IS 1476 - automated test suite (D4). Run from anywhere: sh run_tests.sh
# Compiles the application and the suite, runs every test, and writes the XML report.
cd "$(dirname "$0")/../system" || exit 2

JUNIT=junit-platform-console-standalone.jar
if [ ! -f "$JUNIT" ]; then
    echo "Missing $JUNIT - put it in this folder, beside src and data."
    exit 2
fi

rm -rf build
mkdir -p build/app build/tests

echo "[1/3] Compiling the application..."
javac -encoding UTF-8 -d build/app src/registration/*.java || exit 1

echo "[2/3] Compiling the test suite..."
javac -encoding UTF-8 -cp "build/app:$JUNIT" -d build/tests ../D4_Automated_Test_Suite/tests/qa/*.java || exit 1

echo "[3/3] Running the tests..."
java -jar "$JUNIT" execute --disable-banner --disable-ansi-colors --details-theme=ascii --class-path "build/app:build/tests" --select-package qa --reports-dir test-reports
RESULT=$?

echo
echo "Full results: test-reports/TEST-junit-jupiter.xml"
exit $RESULT
