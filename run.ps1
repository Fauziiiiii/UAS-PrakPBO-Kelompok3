# Menjalankan aplikasi PREVO dari CLI (auto-detect JDK 17+)
param(
    [string]$Main = "prevo.ui.TestKoneksi",
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$AppArgs
)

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

$java = $candidates |
    ForEach-Object { Join-Path $_ "java.exe" } |
    Where-Object { Test-Path $_ } |
    Select-Object -First 1

if (-not $java) {
    $cmd = Get-Command java -ErrorAction SilentlyContinue
    if ($cmd) { $java = $cmd.Source }
}
if (-not $java) {
    throw "JDK tidak ditemukan. Set JAVA_HOME atau pasang JDK 17+."
}

Push-Location $base
try {
    & $java -cp "$base\out;$base\lib\*" $Main @AppArgs
} finally {
    Pop-Location
}
