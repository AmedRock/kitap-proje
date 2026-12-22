@echo off
rem Cift tiklayinca uygulamayi acar. Ilk seferde kutuphaneler inecegi icin birkac dakika surebilir.
cd /d "%~dp0"
call mvnw.cmd -q javafx:run
if errorlevel 1 pause
