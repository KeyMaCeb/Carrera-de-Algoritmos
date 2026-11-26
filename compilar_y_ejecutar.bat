@echo off
chcp 65001 >nul
echo Compilando...
javac -encoding UTF-8 -d out *.java
if errorlevel 1 (
  echo.
  echo Hubo un error al compilar. Revisa que tengas JDK 17 o superior ^(javac -version^).
  pause
  exit /b 1
)
echo Iniciando la aplicacion...
java -cp out VentanaPrincipal
