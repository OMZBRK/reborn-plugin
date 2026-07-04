@echo off
REM Build the V1 (fork-native) plugins and refresh the Builded\ deploy folder.
REM The Rasengan server jar is built separately (in the Rasengan repo with
REM   gradlew createMojmapBundlerJar) ; this script copies it in if present.
setlocal
set ROOT=C:\Users\Matt_\Desktop\ShinobiReborn
set FORK=C:\Users\Matt_\Desktop\Rasengan

echo === Building V1 plugins ===
cd /d "%ROOT%\V1"
call mvn -q clean package
if errorlevel 1 (
    echo BUILD FAILED - Builded not refreshed.
    exit /b 1
)

echo === Refreshing Builded ===
if not exist "%ROOT%\Builded\plugins" mkdir "%ROOT%\Builded\plugins"
del /q "%ROOT%\Builded\plugins\*.jar" 2>nul

for %%M in (ShinobiCore ShinobiAbilities ShinobiTail ShinobiSense ShinobiLearning) do (
    copy /y "%ROOT%\V1\%%M\target\%%M-1.0.0-SNAPSHOT.jar" "%ROOT%\Builded\plugins\" >nul
)

if exist "%FORK%\build\libs\Rasengan-1.21.1.jar" (
    copy /y "%FORK%\build\libs\Rasengan-1.21.1.jar" "%ROOT%\Builded\" >nul
    echo Copied Rasengan-1.21.1.jar
)

echo === Done. Builded\ is up to date. ===
dir /b "%ROOT%\Builded\plugins"
endlocal
