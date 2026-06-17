@echo off
:: Script de Inicio Rápido para Windows
TITLE CineStar - Sistema de Venta de Entradas de Cine
echo ======================================================================
echo          INICIANDO SISTEMA DE VENTA DE ENTRADAS DE CINE
echo ======================================================================
echo.

:: Configuración de variables de entorno para Java 25 (JetBrains Runtime)
set "JAVA_HOME=C:\Users\Romina\AppData\Local\Programs\IntelliJ IDEA 2026.1\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [INFO] Java configurado en: %JAVA_HOME%
echo [INFO] Iniciando servidor mediante Maven local...
echo.

:: Ejecutar Spring Boot
call "%~dp0apache-maven-3.9.6\bin\mvn.cmd" spring-boot:run

if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] Hubo un problema al iniciar la aplicacion.
)
pause
