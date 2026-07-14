# Run the unit-test-generation skill and validate the generated tests.
# Usage:
#   .\run-skill.ps1 customer-service/src/main/java/com/example/app/service/OrderService.java
#
# In Windsurf/Devin, trigger the skill with the prompt pattern:
#   @unit-test-generation <path/to/Service.java>
# In Devin CLI, use the slash-command form:
#   /unit-test-generation <path/to/Service.java>
$ErrorActionPreference = "Stop"

$defaultServiceFile = "customer-service/src/main/java/com/bank/loanapproval/customerservice/service/CustomerService.java"
$serviceFile = if ($args.Count -gt 0) { $args[0] } else { $defaultServiceFile }

$skillRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$projectRoot = Resolve-Path (Join-Path $skillRoot "..")

# Resolve the service file path (relative to project root or absolute)
$servicePath = $serviceFile
if (-not [System.IO.Path]::IsPathRooted($servicePath)) {
    $candidate = Join-Path $projectRoot $servicePath
    if (Test-Path $candidate) {
        $servicePath = Resolve-Path $candidate
    } else {
        $candidate = Join-Path (Get-Location) $servicePath
        if (Test-Path $candidate) {
            $servicePath = Resolve-Path $candidate
        }
    }
}

if (-not (Test-Path $servicePath)) {
    Write-Error "Service file not found: $serviceFile"
    exit 1
}

$prompt = "@unit-test-generation $serviceFile"
$devin = Get-Command devin -ErrorAction SilentlyContinue
if ($devin) {
    $authStatus = & devin auth status 2>&1
    if ($authStatus -match "Not logged in") {
        Write-Host "Devin CLI is not authenticated. Copy this prompt into your Devin/Windsurf chat to trigger the skill:"
        Write-Host "  $prompt"
    } else {
        Write-Host "Triggering skill via Devin CLI..."
        devin -p $prompt
    }
} else {
    Write-Host "Devin CLI not available in this environment. Copy this prompt into your Devin/Windsurf chat to trigger the skill:"
    Write-Host "  $prompt"
}

# Find the Maven module root by looking for pom.xml up from the service file
$dir = Split-Path $servicePath -Parent
$moduleDir = $null
while ($dir -and $dir -ne "") {
    if (Test-Path (Join-Path $dir "pom.xml")) {
        $moduleDir = $dir
        break
    }
    $parent = Split-Path $dir -Parent
    if ($parent -eq $dir) { break }
    $dir = $parent
}

if (-not $moduleDir) {
    Write-Error "Could not find a pom.xml for the service file: $serviceFile"
    exit 1
}

$testClassName = [System.IO.Path]::GetFileNameWithoutExtension($servicePath) + "Test"

Write-Host ""
Write-Host "Running generated tests in $moduleDir..."
Set-Location $moduleDir
mvn test "-Dtest=$testClassName"
