@echo off
setlocal
echo ================================================
echo Starting CareerTrack - Smart Campus Placement
echo ================================================
echo.
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Install Maven 3.8+ and add it to PATH.
  echo Also make sure Java 17 is installed and JAVA_HOME is configured.
  pause
  exit /b 1
)
java -version
if errorlevel 1 (
  echo Java is not available. Install JDK 17.
  pause
  exit /b 1
)
mvn spring-boot:run
endlocal
