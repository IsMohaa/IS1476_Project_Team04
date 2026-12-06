$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
New-Item -ItemType Directory -Force system/out,system/out-tests | Out-Null
$sources = @(Get-ChildItem system/src/registration/*.java | ForEach-Object FullName)
& javac -d system/out $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& javac -cp system/out -d system/out-tests D4_Automated_Test_Suite/R1_R6/tests/qa/AI_R1_R6.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp 'system/out;system/out-tests' AI_R1_R6
exit $LASTEXITCODE
