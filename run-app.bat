@echo off
REM ==========================================================
REM Starts AuraCart using JDK 17 and the local Maven cache
REM ==========================================================
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot
set MVN_CMD=C:\Users\ajaya\.m2\wrapper\dists\apache-maven-3.9.15\0226a00282e400185496f3b60ec5a3f029cbdc6893912937d4876d57695224e1\bin\mvn.cmd

echo Starting AuraCart on http://localhost:8080 ...
"%MVN_CMD%" spring-boot:run
pause
