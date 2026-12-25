param([string]$Idea = "$env:LOCALAPPDATA\Programs\IntelliJ IDEA")
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

function Invoke-Tool([string]$Exe, [string[]]$Arguments) {
    & $Exe @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Exe failed with exit code $LASTEXITCODE" }
}

if (Test-Path build) { Remove-Item build -Recurse -Force }
New-Item -ItemType Directory build\main, build\test | Out-Null

$jar = 'build\LouKey-0.2.0.jar'
$java = "$Idea\jbr\bin\java.exe"
$javac = "$Idea\jbr\bin\javac.exe"
$sources = (Get-ChildItem src\main\java -Recurse -Filter *.java).FullName
Invoke-Tool $javac (@('--release', '25', '-encoding', 'UTF-8', '-proc:none', '-cp', "$Idea\lib\*", '-d', 'build\main') + $sources)
Copy-Item src\main\resources\* build\main -Recurse

$tests = (Get-ChildItem src\test\java -Recurse -Filter *.java).FullName
Invoke-Tool $javac (@('--release', '25', '-encoding', 'UTF-8', '-cp', 'build\main', '-d', 'build\test') + $tests)
Invoke-Tool $java @('-Djava.awt.headless=true', '-cp', 'build\main;build\test', 'com.loubalab.loukey.LouKeyTest')

# Windows' bundled tar writes a zip, which is all a plugin jar needs to be.
Invoke-Tool "$env:SystemRoot\System32\tar.exe" (@('--format=zip', '-cf', $jar, '-C', 'build\main') + (Get-ChildItem build\main).Name)
Write-Host "Built $PSScriptRoot\$jar"
