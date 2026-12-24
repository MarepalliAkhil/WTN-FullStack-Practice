@echo off
rem ============================================================================
rem  Lab Practice Exercises - start any lab with ONE command
rem  Usage:  run-lab.bat          (shows the menu)
rem          run-lab.bat 13       (starts Lab 13 directly)
rem  Every part of the lab (Eureka, services, gateway, backend + frontend, ...)
rem  opens in its own window whose title starts with "LAB". Choose S to stop them.
rem ============================================================================
setlocal
cd /d "%~dp0"
set "ROOT=%~dp0"
set "D1=%ROOT%Day-1-Spring-Boot-Basics"
set "D2=%ROOT%Day-2-Validation-Testing-Docs"
set "D3=%ROOT%Day-3-Microservices"
set "D4=%ROOT%Day-4-Resilience-Kafka-Mini-Project"
set "D5=%ROOT%Day-5-React"
set "D6=%ROOT%Day-6-TypeScript-Angular"

rem Database login for Labs 02-08, read from wipro-local.properties (Labs 09-13 read the file themselves).
rem The password stays on this computer: it is never written into the repository.
if exist "%USERPROFILE%\wipro-local.properties" (
  for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%USERPROFILE%\wipro-local.properties") do (
    if /i "%%A"=="DB_USERNAME" set "DB_USERNAME=%%B"
    if /i "%%A"=="DB_PASSWORD" set "DB_PASSWORD=%%B"
  )
)

rem Angular CLI: do not ask the usage-data question
set "NG_CLI_ANALYTICS=false"

rem Java 17 or newer is needed for every Spring Boot lab
where java >nul 2>&1
if errorlevel 1 (
  echo ERROR: Java was not found. Install JDK 17 or newer and open a new Command Prompt.
  pause
  goto :eof
)

rem Prepare Maven once here, so the lab windows do not all download it at the same time.
rem The Maven Wrapper downloads Maven 3.9.9 into %USERPROFILE%\.m2 the first time (needs internet).
echo Checking Maven (first time: downloading Maven 3.9.9, please wait)...
pushd "%D1%\Lab-01-Spring-REST"
call mvnw.cmd -q -v >nul
if errorlevel 1 (
  echo ERROR: Maven could not be prepared. Check the internet connection and run run-lab.bat again.
  popd
  pause
  goto :eof
)
popd
echo Maven is ready.

set "LAB=%~1"
if not "%LAB%"=="" goto choose

:menu
echo.
echo  ================= Lab Practice Exercises =================
echo   Day 1   1 Spring REST     2 Spring Data JPA    3 JPA advanced
echo   Day 2   4 Exceptions      5 Tests (JUnit)      6 OpenAPI / Swagger
echo   Day 3   7 Monolith        8 3 microservices    9 Eureka + Feign   10 API Gateway
echo   Day 4  11 Circuit breaker 12 Kafka             13 Backend mini project
echo   Day 5  14-23 React labs   (22 and 23 also start the Lab 02 backend)
echo   Day 6  24 TypeScript      25-33 Angular labs   (31-33 also start the Lab 02 backend)
echo.
echo    S = stop all lab windows      Q = quit
echo  ===========================================================
set "LAB="
set /p "LAB=Lab number: "
if not defined LAB goto menu

:choose
if /i "%LAB%"=="Q" goto :eof
if /i "%LAB%"=="S" (
  call :stopall
  echo All lab windows were closed.
  goto menu
)
rem accept 01-09 as well as 1-9
if "%LAB:~0,1%"=="0" set "LAB=%LAB:~1%"
for %%N in (1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33) do (
  if "%LAB%"=="%%N" (
    call :stopall
    goto lab%%N
  )
)
echo Unknown choice "%LAB%".
goto menu

rem ------------------------------ Day 1 and Day 2 ------------------------------
:lab1
call :spring "LAB 01 Spring REST" "%D1%\Lab-01-Spring-REST"
call :openafter 40 "http://localhost:8080/students"
goto done
:lab2
call :needdb
call :spring "LAB 02 Spring Data JPA" "%D1%\Lab-02-Spring-Data-JPA"
call :openafter 45 "http://localhost:8080/students"
goto done
:lab3
call :needdb
call :spring "LAB 03 JPA advanced" "%D1%\Lab-03-JPA-Advanced"
call :openafter 45 "http://localhost:8080/students"
goto done
:lab4
call :needdb
call :spring "LAB 04 Exception handling" "%D2%\Lab-04-Exception-Handling"
call :openafter 45 "http://localhost:8080/students"
goto done
:lab5
start "LAB 05 JUnit tests" /d "%D2%\Lab-05-Spring-Testing" cmd /k mvnw.cmd test
goto done
:lab6
call :needdb
call :spring "LAB 06 OpenAPI" "%D2%\Lab-06-OpenAPI"
call :openafter 45 "http://localhost:8080/swagger-ui.html"
goto done

rem ---------------------------------- Day 3 ----------------------------------
:lab7
call :needdb
call :spring "LAB 07 monolith" "%D3%\Lab-07-Microservices-Intro\student-monolith"
call :openafter 45 "http://localhost:8080/students"
goto done
:lab8
call :needdb
set "L=%D3%\Lab-08-Monolith-To-Microservices"
call :spring "LAB 08 student-service 8081" "%L%\student-service"
call :spring "LAB 08 course-service 8082" "%L%\course-service"
call :spring "LAB 08 marks-service 8083" "%L%\marks-service"
call :openafter 60 "http://localhost:8081/students"
goto done
:lab9
set "L=%D3%\Lab-09-Eureka-Spring-Cloud"
call :services
rem second Course Service on 8092 for the LoadBalancer (round robin) demo
start "LAB course-service 8092" /d "%L%\course-service" cmd /k mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8092"
call :openafter 70 "http://localhost:8761"
goto done
:lab10
set "L=%D3%\Lab-10-API-Gateway"
goto fullstack

rem ---------------------------------- Day 4 ----------------------------------
:lab11
set "L=%D4%\Lab-11-Circuit-Breaker"
goto fullstack
:lab12
set "L=%D4%\Lab-12-Kafka"
call :kafka
goto fullstack
:lab13
set "L=%D4%\Lab-13-Backend-Mini-Project"
call :kafka
goto fullstack

:fullstack
call :services
call :wait 40
start "LAB api-gateway 8080" /d "%L%\api-gateway" cmd /k mvnw.cmd spring-boot:run
call :openafter 40 "http://localhost:8761"
start "" "http://localhost:8080/api/students"
goto done

rem ---------------------------------- Day 5 ----------------------------------
:lab14
call :react "LAB 14 React" "%D5%\Lab-14-React-Setup\student-react-app"
goto done
:lab15
call :react "LAB 15 React" "%D5%\Lab-15-React-Components\student-components"
goto done
:lab16
call :react "LAB 16 React" "%D5%\Lab-16-React-Props-State\student-props-state"
goto done
:lab17
call :react "LAB 17 React" "%D5%\Lab-17-React-Events-Refs\student-events-refs"
goto done
:lab18
call :react "LAB 18 React" "%D5%\Lab-18-React-Forms\student-forms"
goto done
:lab19
call :react "LAB 19 React" "%D5%\Lab-19-React-HOC-Render-Props\student-hoc-render-props"
goto done
:lab20
call :react "LAB 20 React" "%D5%\Lab-20-React-Context-Router\student-router-context"
goto done
:lab21
start "LAB 21 Node.js server 3000" /d "%D5%\Lab-21-React-Routing-NodeJS\node-server" cmd /k npm start
call :react "LAB 21 React" "%D5%\Lab-21-React-Routing-NodeJS\student-nested-routing"
goto done
:lab22
call :lab02backend
call :react "LAB 22 React" "%D5%\Lab-22-React-Backend-Integration\student-api-client"
goto done
:lab23
call :lab02backend
call :react "LAB 23 React" "%D5%\Lab-23-React-Mini-Project\student-management-react"
goto done

rem ---------------------------------- Day 6 ----------------------------------
:lab24
start "LAB 24 TypeScript" /d "%D6%\Lab-24-TypeScript\typescript-basics" cmd /k "npm install && npm run all"
goto done
:lab25
call :angular "LAB 25 Angular" "%D6%\Lab-25-Angular-CLI\student-angular-app"
goto done
:lab26
call :angular "LAB 26 Angular" "%D6%\Lab-26-Angular-Data-Binding\student-data-binding"
goto done
:lab27
call :angular "LAB 27 Angular" "%D6%\Lab-27-Angular-Directives-Pipes\student-directives-pipes"
goto done
:lab28
call :angular "LAB 28 Angular" "%D6%\Lab-28-Angular-Component-Communication\student-communication"
goto done
:lab29
call :angular "LAB 29 Angular" "%D6%\Lab-29-Angular-Lifecycle\student-lifecycle"
goto done
:lab30
call :angular "LAB 30 Angular" "%D6%\Lab-30-Angular-Services-DI\student-services"
goto done
:lab31
call :lab02backend
call :angular "LAB 31 Angular" "%D6%\Lab-31-Angular-Routing-REST\student-routing-http"
goto done
:lab32
call :lab02backend
call :angular "LAB 32 Angular" "%D6%\Lab-32-Angular-Forms\student-forms"
goto done
:lab33
call :lab02backend
call :angular "LAB 33 Angular" "%D6%\Lab-33-Angular-Material\student-material-dashboard"
goto done

:done
echo.
echo Lab %LAB% is starting in separate windows (titles start with "LAB").
echo The first start downloads dependencies and can take a few minutes.
echo Run  run-lab.bat S  (or choose S) to stop every lab window.
if "%~1"=="" goto menu
goto :eof

rem -------------------------------- helpers ---------------------------------
:spring
rem %1 = window title, %2 = project folder: runs the Spring Boot app with the Maven Wrapper
start "%~1" /d "%~2" cmd /k mvnw.cmd spring-boot:run
goto :eof

:services
rem Eureka first, then the three services of the lab folder in %L%
start "LAB eureka-server 8761" /d "%L%\eureka-server" cmd /k mvnw.cmd spring-boot:run
call :wait 30
start "LAB student-service 8081" /d "%L%\student-service" cmd /k mvnw.cmd spring-boot:run
start "LAB course-service 8082" /d "%L%\course-service" cmd /k mvnw.cmd spring-boot:run
start "LAB marks-service 8083" /d "%L%\marks-service" cmd /k mvnw.cmd spring-boot:run
goto :eof

:kafka
echo Starting Kafka with Docker (Docker Desktop must be running)...
pushd "%L%"
docker compose up -d
if errorlevel 1 echo WARNING: Kafka did not start. Start Docker Desktop and run "docker compose up -d" in %L%
popd
goto :eof

:react
rem %1 = title, %2 = React app folder (Vite dev server on http://localhost:5173)
start "%~1 5173" /d "%~2" cmd /k "npm install && npm run dev"
call :openafter 25 "http://localhost:5173"
goto :eof

:angular
rem %1 = title, %2 = Angular app folder (ng serve on http://localhost:4200)
start "%~1 4200" /d "%~2" cmd /k "npm install && npm start"
call :openafter 45 "http://localhost:4200"
goto :eof

:lab02backend
call :needdb
call :spring "LAB 02 backend 8080" "%D1%\Lab-02-Spring-Data-JPA"
call :wait 20
goto :eof

:needdb
if not defined DB_PASSWORD (
  echo.
  echo WARNING: DB_PASSWORD is not set. Create %USERPROFILE%\wipro-local.properties with
  echo          DB_USERNAME=root
  echo          DB_PASSWORD=your_mysql_password
  echo          The lab needs MySQL and will not start without it.
  echo.
)
goto :eof

:openafter
rem %1 = seconds to wait, %2 = address to open in the browser
call :wait %1
start "" "%~2"
goto :eof

:wait
timeout /t %1 /nobreak >nul
goto :eof

:stopall
rem closes every window whose title starts with LAB, with the Java / Node processes started in it
taskkill /FI "WINDOWTITLE eq LAB*" /T /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq Administrator:  LAB*" /T /F >nul 2>&1
goto :eof
