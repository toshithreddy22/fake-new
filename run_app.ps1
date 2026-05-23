# Run App Script
# This script sets environment variables and runs the Spring Boot application.

$ProjectRoot = "c:\Users\user\OneDrive\Documents\project"
$ToolsDir = Join-Path $ProjectRoot ".tools"

# Set up Java
$env:JAVA_HOME = "C:\Users\user\.p2\pool\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_21.0.8.v20250724-1412\jre"
$JavaBin = Join-Path $env:JAVA_HOME "bin"

# Set up Maven
$MavenBin = Join-Path $ToolsDir "apache-maven-3.9.6\bin"

# Update PATH
$env:PATH = "$JavaBin;$MavenBin;" + $env:PATH
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT " + $env:MAVEN_OPTS

if (!(Test-Path (Join-Path $JavaBin "java.exe"))) {
    Write-Error "Java was not found at $JavaBin."
    Exit 1
}

if (!(Test-Path (Join-Path $MavenBin "mvn.cmd"))) {
    Write-Error "Maven was not found at $MavenBin. Run .\setup_tools.ps1 or re-extract .tools\maven.zip."
    Exit 1
}

Write-Host "Starting Spring Boot application..."
mvn "-Dmaven.compiler.useIncrementalCompilation=false" spring-boot:run
