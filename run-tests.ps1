# Compiles and runs the JUnit tests of both questions with the jars in lib/ (no Maven needed).
# Usage:  .\run-tests.ps1              -> both questions
#         .\run-tests.ps1 -Question 1  -> only question 1 (or 4)
param([ValidateSet("All", "1", "4")][string]$Question = "All")
$ErrorActionPreference = "Stop"

# Use the JDK on the PATH, otherwise the newest one IntelliJ downloaded to ~/.jdks
$bin = ""
if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    $jdk = Get-ChildItem "$HOME\.jdks" -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path "$($_.FullName)\bin\javac.exe" } | Sort-Object LastWriteTime | Select-Object -Last 1
    if (-not $jdk) { Write-Host "JDK not found: install JDK 11 or newer"; exit 1 }
    $bin = "$($jdk.FullName)\bin\"
}

$projects = [ordered]@{ "1" = "question1-fizzbuzz"; "4" = "question4-final-projects" }
$failed = $false
foreach ($q in $projects.Keys) {
    if ($Question -ne "All" -and $Question -ne $q) { continue }
    $dir = Join-Path $PSScriptRoot $projects[$q]
    if (-not (Test-Path $dir)) { continue }
    Write-Host "=== Question $q ($($projects[$q])) ==="
    $out = Join-Path $dir "out"
    if (Test-Path $out) { Remove-Item -Recurse -Force $out }
    New-Item -ItemType Directory $out | Out-Null
    $cp = "$PSScriptRoot\lib\junit-4.12.jar;$PSScriptRoot\lib\hamcrest-core-1.3.jar"
    $sources = Get-ChildItem -Recurse "$dir\src" -Filter *.java | ForEach-Object { $_.FullName }
    & "${bin}javac" --release 11 -encoding UTF-8 -d $out -cp $cp $sources
    if ($LASTEXITCODE -ne 0) { $failed = $true; continue }
    $tests = Get-ChildItem -Recurse "$dir\src\test\java" -Filter *Test.java | ForEach-Object {
        $_.FullName.Substring("$dir\src\test\java\".Length).Replace("\", ".") -replace "\.java$", "" }
    & "${bin}java" -cp "$out;$cp" org.junit.runner.JUnitCore $tests
    if ($LASTEXITCODE -ne 0) { $failed = $true }
}
if ($failed) { exit 1 }
