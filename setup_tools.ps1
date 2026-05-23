# Setup Tools Script for Local Portable Environment
# This script downloads and extracts Maven and MongoDB locally inside the project workspace.

$ProjectRoot = "c:\Users\user\OneDrive\Documents\project"
$ToolsDir = Join-Path $ProjectRoot ".tools"
$MongoDataDir = Join-Path $ProjectRoot ".mongodb_data"

if (!(Test-Path $ToolsDir)) {
    New-Item -ItemType Directory -Force -Path $ToolsDir | Out-Null
}
if (!(Test-Path $MongoDataDir)) {
    New-Item -ItemType Directory -Force -Path $MongoDataDir | Out-Null
}

# 1. Download and Extract Maven (if not already done)
$MavenDir = Join-Path $ToolsDir "apache-maven-3.9.6"
if (!(Test-Path $MavenDir)) {
    Write-Host "Downloading Apache Maven 3.9.6..."
    $MavenZip = Join-Path $ToolsDir "maven.zip"
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile $MavenZip
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $MavenZip -DestinationPath $ToolsDir -Force
    Remove-Item $MavenZip -Force
    Write-Host "Maven installed successfully at $MavenDir"
} else {
    Write-Host "Maven is already installed."
}

# 2. Download and Extract MongoDB (if not already done)
$MongoBinDir = Join-Path $ToolsDir "mongodb-windows-x86_64-7.0.6\bin"
if (!(Test-Path $MongoBinDir)) {
    Write-Host "Downloading MongoDB Community 7.0.6..."
    $MongoZip = Join-Path $ToolsDir "mongodb.zip"
    Invoke-WebRequest -Uri "https://fastdl.mongodb.org/windows/mongodb-windows-x86_64-7.0.6.zip" -OutFile $MongoZip
    Write-Host "Extracting MongoDB..."
    Expand-Archive -Path $MongoZip -DestinationPath $ToolsDir -Force
    Remove-Item $MongoZip -Force
    Write-Host "MongoDB installed successfully at $ToolsDir"
} else {
    Write-Host "MongoDB is already installed."
}

Write-Host "Setup completed successfully!"
