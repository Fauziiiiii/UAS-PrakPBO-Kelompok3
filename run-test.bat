@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!">> sources.txt
)
for /r tests %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!">> sources.txt
)
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
if errorlevel 1 exit /b 1
java -cp out prevo.item.ItemModuleTest
