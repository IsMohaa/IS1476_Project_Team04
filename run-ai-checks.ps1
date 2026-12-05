$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force system/out,system/out-tests | Out-Null
$sources = @(Get-ChildItem system/src/registration/*.java | ForEach-Object FullName)
& javac -d system/out $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& javac -cp system/out -d system/out-tests Test_Evidence/Member1/Final_Deliverables/tests/qa/AI_R1_R6.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp 'system/out;system/out-tests' AI_R1_R6
exit $LASTEXITCODE
