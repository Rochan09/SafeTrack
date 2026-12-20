@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.2.0
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET "BASE_DIR=%~dp0") ELSE (SET "BASE_DIR=%__MVNW_ARG0_NAME__%")

@setlocal ErrorLevel & prompt $P$G & echo off

for /F "usebackq delims=" %%a in ("%BASE_DIR%.mvn\wrapper\maven-wrapper.properties") do @(
  set /P "%%a" <NUL
)

@SET MAVEN_WRAPPER_JAR="%BASE_DIR%.mvn\wrapper\maven-wrapper.jar"
@SET MAVEN_WRAPPER_PROPERTIES="%BASE_DIR%.mvn\wrapper\maven-wrapper.properties"
@SET DOWNLOAD_URL="%wrapperUrl%"
@SET JAVA_HOME_VAR=%JAVA_HOME%

@REM Attempt to download the wrapper jar using PowerShell
@SET "PWSH_CMD=powershell -NoLogo -NonInteractive -Command"
IF NOT EXIST %MAVEN_WRAPPER_JAR% (
    echo Downloading Maven Wrapper JAR...
    %PWSH_CMD% "[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.SecurityProtocolType]::Tls12; (new-object System.Net.WebClient).DownloadFile('%wrapperUrl%', '%BASE_DIR%.mvn\wrapper\maven-wrapper.jar')"
)

@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

@SET DOWNLOAD_FROM_URL=""
@SETLOCAL EnableExtensions

@VERIFY JVMW 2>NUL
@SET "JAVACMD=java"
@IF NOT "%JAVA_HOME%"=="" SET "JAVACMD=%JAVA_HOME%\bin\java"
@IF NOT EXIST "%JAVACMD%.exe" FOR %%i IN (java.exe) DO @SET "JAVACMD=%%~$PATH:i"

@IF "%JAVACMD%"=="" (
    echo Error: JAVA_HOME not set and java not found in PATH.
    exit /b 1
)

@SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
@"%JAVACMD%" ^
  %JVM_CONFIG_MAVEN_PROPS% ^
  %MAVEN_OPTS% ^
  %MAVEN_DEBUG_OPTS% ^
  -classpath "%BASE_DIR%.mvn\wrapper\maven-wrapper.jar" ^
  "-Dmaven.multiModuleProjectDirectory=%BASE_DIR%" ^
  %WRAPPER_LAUNCHER% %MAVEN_CONFIG% %*
@IF %ERRORLEVEL% NEQ 0 EXIT /B %ERRORLEVEL%
