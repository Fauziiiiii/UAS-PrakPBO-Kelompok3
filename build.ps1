# Build PREVO - target JDK 17
$ErrorActionPreference = "Stop"

$base = $PSScriptRoot
$candidates = @(
    "C:\jdk-24.0.2\bin",
    "C:\Program Files\Java\jdk-24\bin",
    "C:\Program Files\Java\jdk-21\bin",
    "C:\Program Files\Java\jdk-17\bin"
)
if ($env:JAVA_HOME) {
    $candidates += (Join-Path $env:JAVA_HOME "bin")
}

$javac = $candidates |
    ForEach-Object { Join-Path $_ "javac.exe" } |
    Where-Object { Test-Path $_ } |
    Select-Object -First 1

if (-not $javac) {
    $cmd = Get-Command javac -ErrorAction SilentlyContinue
    if ($cmd) { $javac = $cmd.Source }
}
if (-not $javac) {
    throw "JDK tidak ditemukan. Set JAVA_HOME atau pasang JDK 17+."
}

$files = Get-ChildItem -Path "$base\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $files) { throw "Tidak ada file .java di src\" }

if (Test-Path "$base\out") {
    Remove-Item "$base\out" -Recurse -Force
}
New-Item -ItemType Directory -Path "$base\out" -Force | Out-Null

$argFile = "$base\out\sources.txt"
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$quoted = $files | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' }
[System.IO.File]::WriteAllLines($argFile, [string[]]$quoted, $utf8NoBom)

& $javac --release 17 -encoding UTF-8 -cp "$base\lib\*" -d "$base\out" "@$argFile"
if ($LASTEXITCODE -ne 0) { throw "Kompilasi gagal (exit $LASTEXITCODE)" }

Write-Host "Build selesai: $($files.Count) file -> out\"
