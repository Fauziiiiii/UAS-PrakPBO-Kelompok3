# Build PREVO dari CLI (opsional; NetBeans tetap cara utama).
# Menyusun daftar .java karena javac tidak menerima wildcard ** dalam satu argumen.
$ErrorActionPreference = "Stop"

$jdk  = "C:\jdk-24.0.2\bin"
$base = $PSScriptRoot

if (-not (Test-Path "$jdk\javac.exe")) {
    throw "JDK tidak ditemukan di $jdk. Sesuaikan variabel \$jdk di build.ps1."
}

$files = Get-ChildItem -Path "$base\src" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $files) { throw "Tidak ada file .java di src\" }

New-Item -ItemType Directory -Path "$base\out" -Force | Out-Null
& "$jdk\javac.exe" --release 17 -encoding UTF-8 -cp "$base\lib\*" -d "$base\out" $files
if ($LASTEXITCODE -ne 0) { throw "Kompilasi gagal (exit $LASTEXITCODE)" }

Write-Host "Build selesai: $($files.Count) file -> out\"