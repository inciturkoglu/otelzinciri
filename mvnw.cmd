@echo off
rem Maven kurmadan projeyi calistirmak icin: .\mvnw javafx:run
rem Ilk seferde Maven'i indirip .mvn\dist klasorune koyar, sonra hep onu kullanir.
setlocal
set "MAVEN_VERSION=3.9.9"
set "MAVEN_DIST=%~dp0.mvn\dist"
set "MAVEN_HOME=%MAVEN_DIST%\apache-maven-%MAVEN_VERSION%"
set "MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip"

if exist "%MAVEN_HOME%\bin\mvn.cmd" goto calistir

echo Maven %MAVEN_VERSION% indiriliyor, bu sadece ilk seferde olur...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference = 'Stop'; [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; New-Item -ItemType Directory -Force -Path $env:MAVEN_DIST | Out-Null; $zip = Join-Path $env:MAVEN_DIST 'maven.zip'; Invoke-WebRequest -UseBasicParsing -Uri $env:MAVEN_URL -OutFile $zip; Expand-Archive -Force -Path $zip -DestinationPath $env:MAVEN_DIST; Remove-Item $zip"
if errorlevel 1 goto hata
if not exist "%MAVEN_HOME%\bin\mvn.cmd" goto hata

:calistir
call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%

:hata
echo Maven indirilemedi. Internet baglantisini kontrol edip tekrar deneyin.
exit /b 1
