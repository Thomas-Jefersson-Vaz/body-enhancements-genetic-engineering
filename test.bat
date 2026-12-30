@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  where java >nul 2>nul || for /d %%D in ("%USERPROFILE%\.jdks\*") do set "JAVA_HOME=%%D"
)
echo Testando o Genetic Engineering em um servidor de testes, sem abrir janela do jogo.
call gradlew.bat runGameTestServer --console=plain > test-log.txt 2>&1
if errorlevel 1 (
  echo.
  echo FALHOU. Os detalhes estao em test-log.txt, nesta pasta.
  pause
  exit /b 1
)
echo.
echo PRONTO. Todos os testes dentro do jogo passaram.
pause
