@echo off
rem ============================================================================
rem  Lab Practice Exercises - build and test EVERY lab with one command
rem   * every Spring Boot project:  mvnw.cmd package   (compiles and runs its tests)
rem   * every React / Angular / TypeScript project:  npm install  +  npm run build
rem  The result of each project is written to verify-results.txt.
rem  No database, Eureka or Kafka is needed. The first run downloads the dependencies
rem  (Maven and npm) and can take 20-40 minutes; later runs are much faster.
rem ============================================================================
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "LOG=%~dp0verify-results.txt"
set /a PASS=0
set /a FAIL=0
echo Lab Practice Exercises - build and test of every project> "%LOG%"
echo Started %date% %time%>> "%LOG%"
echo.>> "%LOG%"
set "NG_CLI_ANALYTICS=false"

where java >nul 2>&1
if errorlevel 1 (
  echo ERROR: Java was not found. Install JDK 17 or newer and open a new Command Prompt.
  exit /b 1
)
echo Checking Maven (first time: downloading Maven 3.9.9, please wait)...
pushd "%~dp0Day-1-Spring-Boot-Basics\Lab-01-Spring-REST"
call mvnw.cmd -v
if errorlevel 1 (
  echo ERROR: Maven could not be prepared. Check the internet connection and try again.
  popd
  exit /b 1
)
popd

echo.
echo ===== Spring Boot projects (mvnw.cmd package) =====
for /f "delims=" %%P in ('dir /s /b pom.xml ^| findstr /v /i /l "target node_modules"') do (
  set "DIR=%%~dpP"
  set "NAME=!DIR:%~dp0=!"
  echo.
  echo --- !NAME!
  pushd "!DIR!"
  call mvnw.cmd -q -B package
  if !errorlevel! equ 0 (
    set /a PASS+=1
    echo PASS  Maven  !NAME!>> "%LOG%"
    echo PASS
  ) else (
    set /a FAIL+=1
    echo FAIL  Maven  !NAME!>> "%LOG%"
    echo FAIL
  )
  popd
)

echo.
echo ===== React, Angular and TypeScript projects (npm install + npm run build) =====
for /f "delims=" %%P in ('dir /s /b package.json ^| findstr /v /i /l "node_modules .angular"') do (
  set "DIR=%%~dpP"
  set "NAME=!DIR:%~dp0=!"
  findstr /c:"\"build\"" "%%P" >nul
  if !errorlevel! equ 0 (
    echo.
    echo --- !NAME!
    pushd "!DIR!"
    call npm install --no-audit --no-fund --loglevel=error
    if !errorlevel! equ 0 call npm run build --silent
    if !errorlevel! equ 0 (
      set /a PASS+=1
      echo PASS  npm    !NAME!>> "%LOG%"
      echo PASS
    ) else (
      set /a FAIL+=1
      echo FAIL  npm    !NAME!>> "%LOG%"
      echo FAIL
    )
    popd
  ) else (
    rem Lab 21 node-server: plain Node.js programs, no build step - check that every file parses
    pushd "!DIR!"
    set "OK=1"
    for %%F in (*.js) do (
      node --check "%%F" || set "OK=0"
    )
    if "!OK!"=="1" (
      set /a PASS+=1
      echo PASS  node   !NAME!>> "%LOG%"
    ) else (
      set /a FAIL+=1
      echo FAIL  node   !NAME!>> "%LOG%"
    )
    popd
  )
)

echo.>> "%LOG%"
echo Finished %date% %time%: !PASS! passed, !FAIL! failed>> "%LOG%"
echo.
echo ===========================================================
type "%LOG%"
echo ===========================================================
if !FAIL! gtr 0 (
  echo Some projects failed: scroll up to see the error of that project.
  exit /b 1
)
echo All lab projects build and pass their tests.
endlocal
