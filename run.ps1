# Menjalankan aplikasi dari CLI dengan JDK 24.
# Penting: 'java' di PATH mesin ini masih Java 8, jadi path-nya ditulis penuh.
param([string]$Main = "prevo.frontend.TestKoneksi")

$jdk  = "C:\jdk-24.0.2\bin"
$base = $PSScriptRoot

if (-not (Test-Path "$jdk\java.exe")) {
    throw "JDK tidak ditemukan di $jdk. Sesuaikan variabel \$jdk di run.ps1."
}

& "$jdk\java.exe" -cp "$base\out;$base\lib\*" $Main