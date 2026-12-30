@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  where java >nul 2>nul || for /d %%D in ("%USERPROFILE%\.jdks\*") do set "JAVA_HOME=%%D"
)
echo Compilando o Genetic Engineering. A primeira vez baixa o Minecraft e o NeoForge e pode demorar.
call gradlew.bat build --console=plain --stacktrace > build-log.txt 2>&1
if errorlevel 1 (
  echo.
  echo FALHOU. Os detalhes estao em build-log.txt, nesta pasta.
  pause
  exit /b 1
)
if not exist dist mkdir dist
copy /y build\libs\geneticengineering-*.jar dist\ >nul
echo.
echo PRONTO. O .jar esta na pasta dist.
pause
