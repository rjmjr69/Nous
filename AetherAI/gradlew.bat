@echo off
setlocal EnableExtensions

set "APP_HOME=%~dp0"
set "APP_HOME_FOR_GRADLE=%APP_HOME%"
if "%APP_HOME_FOR_GRADLE:~-1%"=="\" set "APP_HOME_FOR_GRADLE=%APP_HOME_FOR_GRADLE:~0,-1%"
set "WRAPPER_PROPERTIES=%APP_HOME%gradle\wrapper\gradle-wrapper.properties"
if not exist "%WRAPPER_PROPERTIES%" (
    echo ERROR: Missing Gradle wrapper properties: %WRAPPER_PROPERTIES%
    exit /b 1
)
set "NOUS_WRAPPER_PROPERTIES=%WRAPPER_PROPERTIES%"

for /f "usebackq delims=" %%I in (`powershell -NoProfile -ExecutionPolicy Bypass -Command "$line = Get-Content -LiteralPath $env:NOUS_WRAPPER_PROPERTIES | Where-Object { $_ -match '^distributionUrl=' } | Select-Object -First 1; if (-not $line) { exit 2 }; ($line -split '=',2)[1].Replace('\:',':')"`) do set "DIST_URL=%%I"
if not defined DIST_URL (
    echo ERROR: Could not read distributionUrl from gradle-wrapper.properties.
    exit /b 1
)
set "NOUS_GRADLE_URL=%DIST_URL%"

for /f "usebackq delims=" %%I in (`powershell -NoProfile -ExecutionPolicy Bypass -Command "$u=[Uri]$env:NOUS_GRADLE_URL; $n=[IO.Path]::GetFileName($u.AbsolutePath); if ($n -notmatch '^gradle-([0-9][A-Za-z0-9.+-]*)-(bin|all)\.zip$') { exit 3 }; $n -replace '\.zip$',''"`) do set "DIST_FOLDER=%%I"
if not defined DIST_FOLDER (
    echo ERROR: Unsupported Gradle distribution filename.
    exit /b 1
)
for /f "usebackq delims=" %%I in (`powershell -NoProfile -ExecutionPolicy Bypass -Command "$n=$env:DIST_FOLDER; $n -replace '-(bin|all)$',''"`) do set "GRADLE_HOME_NAME=%%I"

if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
set "DIST_CACHE=%GRADLE_USER_HOME%\wrapper\dists\%DIST_FOLDER%\nous"
set "GRADLE_HOME=%DIST_CACHE%\%GRADLE_HOME_NAME%"
set "GRADLE_BIN=%GRADLE_HOME%\bin\gradle.bat"

rem Always enter the installer lock, even for an apparently warm cache.
rem This prevents a concurrent launcher from observing a home that is still subject to rollback.
powershell -NoProfile -ExecutionPolicy Bypass -File "%APP_HOME%ci\gradle_download_bootstrap.ps1" ^
  -DistributionUrl "%NOUS_GRADLE_URL%" ^
  -PropertiesPath "%WRAPPER_PROPERTIES%" ^
  -CacheRoot "%DIST_CACHE%" ^
  -GradleHomeName "%GRADLE_HOME_NAME%" ^
  -TimeoutSeconds 300 ^
  -MaxDownloadBytes 268435456
if errorlevel 1 (
    echo ERROR: Could not download, verify or extract the pinned Gradle distribution.
    exit /b 1
)

if not exist "%GRADLE_BIN%" (
    echo ERROR: Gradle distribution did not contain %GRADLE_BIN%.
    exit /b 1
)

call "%GRADLE_BIN%" -p "%APP_HOME_FOR_GRADLE%" %*
exit /b %ERRORLEVEL%
