$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
New-Item -ItemType Directory -Force system/out,system/out-tests | Out-Null
$sources = @(Get-ChildItem system/src/registration/*.java | ForEach-Object FullName)
$qa = 'D4_Automated_Test_Suite/R1_R6/tests/qa'
& javac -d system/out $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& javac -cp system/out -d system/out-tests "$qa/AI_R1_R6.java" "$qa/R1R6Supplement.java"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp 'system/out;system/out-tests' AI_R1_R6 | Tee-Object -FilePath system/out-tests/R1_R6_reproduced.tsv
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp 'system/out;system/out-tests' R1R6Supplement | Tee-Object -FilePath system/out-tests/R1_R6_supplement.tsv
$status = $LASTEXITCODE
if (Select-String -Quiet -Path system/out-tests/R1_R6_reproduced.tsv -Pattern "`tFAIL`t") { $status = 1 }
exit $status
