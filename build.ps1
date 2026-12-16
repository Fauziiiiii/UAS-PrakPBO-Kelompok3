# Build PREVO (referensi penuh 4 modul) - JDK 17 target
$ErrorActionPreference = "Stop"

$jdk  = "C:\Program Files\Java\jdk-24\bin"
$base = $PSScriptRoot

if (-not (Test-Path "$jdk\javac.exe")) {
    throw "JDK tidak ditemukan di $jdk. Sesuaikan variabel \$jdk di build.ps1."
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

& "$jdk\javac.exe" --release 17 -encoding UTF-8 -cp "$base\lib\*" -d "$base\out" "@$argFile"
if ($LASTEXITCODE -ne 0) { throw "Kompilasi gagal (exit $LASTEXITCODE)" }

Write-Host "Build selesai: $($files.Count) file -> out\"
