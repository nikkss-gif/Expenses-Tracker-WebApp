<#
Helper script to set JAVA_HOME (session or persistent) and run Maven Wrapper tests on Windows PowerShell.
Usage:
  - Run interactively: .\run-tests-with-java.ps1
  - Provide a path: .\run-tests-with-java.ps1 -JdkPath "C:\Program Files\Java\jdk-17"

This script does NOT install Java; install a JDK (Temurin, OpenJDK, or Oracle JDK) first.
#>
param(
    [string]$JdkPath
)

function Set-SessionJavaHome {
    param([string]$path)
    if (-not (Test-Path "$path\bin\java.exe")) {
        Write-Error "No java.exe found under $path\bin. Please provide a valid JDK path."
        exit 1
    }
    $env:JAVA_HOME = $path
    $env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
    Write-Host "Set JAVA_HOME for this session to: $env:JAVA_HOME"
}

function Set-PersistentJavaHome {
    param([string]$path)
    Write-Host "Setting system-wide JAVA_HOME (requires Administrator)."
    setx JAVA_HOME "$path" -m | Out-Null
    # Append to machine PATH. Caution: setx PATH will overwrite if you pass a long string; we append safely by reading current machine PATH using registry.
    $machinePath = (Get-ItemProperty -Path 'HKLM:\SYSTEM\CurrentControlSet\Control\Session Manager\Environment' -Name Path -ErrorAction Stop).Path
    if ($machinePath -notlike "*$path\bin*") {
        $newMachinePath = $machinePath + ";$path\bin"
        setx PATH $newMachinePath -m | Out-Null
        Write-Host "Updated system PATH to include $path\bin"
    } else {
        Write-Host "System PATH already contains $path\bin"
    }
    Write-Host "To apply system-wide changes, you may need to restart your PowerShell or Windows session."
}

# Main
if (-not $JdkPath) {
    if ($env:JAVA_HOME) {
        Write-Host "JAVA_HOME is already set to: $env:JAVA_HOME"
        if (-not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
            Write-Warning "The current JAVA_HOME does not contain java.exe. You may want to provide a valid JDK path."
        }
    } else {
        Write-Host "JAVA_HOME is not set. Please enter your JDK installation path (e.g. C:\\Program Files\\Java\\jdk-17), or press Enter to cancel:" -NoNewline
        $inputPath = Read-Host
        if (-not $inputPath) {
            Write-Host "No path provided. Exiting."
            exit 0
        }
        $JdkPath = $inputPath
    }
}

if ($JdkPath) {
    Set-SessionJavaHome -path $JdkPath
    Write-Host "Do you want to set JAVA_HOME persistently (system-wide)? [y/N]" -NoNewline
    $resp = Read-Host
    if ($resp -match '^[Yy]') {
        try {
            Set-PersistentJavaHome -path $JdkPath
        } catch {
            Write-Warning "Failed to set system-wide environment variables. Try running PowerShell as Administrator."
        }
    }
}

# Run maven wrapper tests
Write-Host "Running tests with ./mvnw.cmd test..."
$mvnw = Join-Path -Path (Get-Location) -ChildPath 'mvnw.cmd'
if (-not (Test-Path $mvnw)) {
    Write-Error "mvnw.cmd not found in current directory. Run this script from the project's root."
    exit 1
}

& $mvnw test
$exitCode = $LASTEXITCODE
if ($exitCode -eq 0) {
    Write-Host "Tests completed successfully."
} else {
    Write-Host "Maven finished with exit code $exitCode. Check the output above for failures." -ForegroundColor Yellow
}
exit $exitCode
