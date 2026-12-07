@echo off
REM Requiere JDK 25 y conexion a internet (primera vez descarga Minecraft, Loom y Fabric API).
if not exist gradle\wrapper\gradle-wrapper.jar (
  echo No hay gradle-wrapper.jar. Intentando generarlo con Gradle instalado...
  where gradle >nul 2>nul
  if errorlevel 1 (
    echo.
    echo Instala Gradle 9.7+ ^(https://gradle.org/install^) o copia gradlew, gradlew.bat y gradle\wrapper\gradle-wrapper.jar
    echo desde la plantilla de https://fabricmc.net/develop/template/
    pause
    exit /b 1
  )
  call gradle wrapper --gradle-version 9.7.1
)
call gradlew.bat build
echo.
echo Tu mod esta en build\libs\lachamba-1.0.0.jar
pause
