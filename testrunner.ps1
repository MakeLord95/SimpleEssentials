$testDir = "src/test/java"
$accent  = "Cyan"
$dim     = "DarkGray"
$err     = "Red"

function Write-Divider {
    Write-Host ("-" * 40) -ForegroundColor $dim
}

function Write-Header {
    Write-Host ""
    Write-Divider
    Write-Host "  >> SIMPLE ESSENTIALS TEST RUNNER" -ForegroundColor $accent
    Write-Divider
    Write-Host ""
}

Write-Header

$testFiles = Get-ChildItem -Path $testDir -Filter "*.java" -Recurse |
        ForEach-Object { $_.BaseName } |
        Sort-Object

if ($testFiles.Count -eq 0) {
    Write-Host "  No test files found in $testDir" -ForegroundColor $err
    exit 1
}

Write-Host "  Select a test to run:" -ForegroundColor $dim
Write-Host ""

for ($i = 0; $i -lt $testFiles.Count; $i++) {
    $num = "  [$($i + 1)]"
    Write-Host $num -ForegroundColor $accent -NoNewline
    Write-Host "  $($testFiles[$i])"
}

Write-Host ""
$allNum = "  [$($testFiles.Count + 1)]"
Write-Host $allNum -ForegroundColor "Yellow" -NoNewline
Write-Host "  Run all tests"
Write-Host ""
Write-Divider
Write-Host ""

$selection = Read-Host "  Enter number (X to exit)"

if ($selection -eq 'X' -or $selection -eq 'x') {
    Clear-Host
    exit 0
}

$index = [int]$selection - 1

Write-Header

if ($index -eq $testFiles.Count) {
    Write-Host "  Running all tests..." -ForegroundColor $dim
    Write-Host ""
    .\gradlew test
} elseif ($index -ge 0 -and $index -lt $testFiles.Count) {
    $chosen = $testFiles[$index]
    Write-Host "  Running " -ForegroundColor $dim -NoNewline
    Write-Host $chosen -ForegroundColor $accent
    Write-Host ""
    .\gradlew test --tests $chosen
} else {
    Write-Host "  Invalid selection." -ForegroundColor $err
    exit 1
}