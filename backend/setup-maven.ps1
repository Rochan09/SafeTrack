###############################################################################
# setup-maven.ps1
# Downloads Apache Maven 3.9.6 to the project's .tools\ directory,
# sets local env vars, and runs the Spring Boot app — no global install needed.
###############################################################################

$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

$MAVEN_VERSION = "3.9.6"
$MAVEN_DIR     = "$PSScriptRoot\.tools\apache-maven-$MAVEN_VERSION"
$MAVEN_ZIP     = "$PSScriptRoot\.tools\apache-maven-$MAVEN_VERSION-bin.zip"
$MAVEN_URL     = "https://dlcdn.apache.org/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.zip"
$MVN_CMD       = "$MAVEN_DIR\bin\mvn.cmd"

# ── 1. Download Maven if not already present ──────────────────────────────────
if (-not (Test-Path $MVN_CMD)) {
    Write-Host "Maven not found locally. Downloading Maven $MAVEN_VERSION ..." -ForegroundColor Cyan

    if (-not (Test-Path "$PSScriptRoot\.tools")) {
        New-Item -ItemType Directory -Path "$PSScriptRoot\.tools" | Out-Null
    }

    [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $MAVEN_URL -OutFile $MAVEN_ZIP -UseBasicParsing

    Write-Host "Extracting Maven..." -ForegroundColor Cyan
    Expand-Archive -Path $MAVEN_ZIP -DestinationPath "$PSScriptRoot\.tools" -Force
    Remove-Item $MAVEN_ZIP

    Write-Host "Maven $MAVEN_VERSION downloaded to .tools\" -ForegroundColor Green
} else {
    Write-Host "Maven $MAVEN_VERSION already available at .tools\" -ForegroundColor Green
}

# ── 2. Set PATH for this session ──────────────────────────────────────────────
$env:PATH = "$MAVEN_DIR\bin;$env:PATH"

# Verify Java is available
Write-Host ""
Write-Host "Checking Java..." -ForegroundColor Cyan
try {
    $javaVer = & java -version 2>&1
    Write-Host $javaVer -ForegroundColor Green
} catch {
    Write-Host "ERROR: Java not found. Install JDK 17+ and add it to PATH." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Maven version:" -ForegroundColor Cyan
& "$MVN_CMD" --version

# ── 3. Run the Spring Boot application ───────────────────────────────────────
Write-Host ""
Write-Host "Starting SafeTrack Spring Boot application..." -ForegroundColor Cyan
Write-Host "Swagger UI → http://localhost:8080/api/swagger-ui.html" -ForegroundColor Yellow
Write-Host ""

Set-Location $PSScriptRoot
& "$MVN_CMD" spring-boot:run
