<#
  Local Windows deployment for the Employee Management System.
  Used by the Jenkinsfile, and can be run by hand from the project folder:

    powershell -ExecutionPolicy Bypass -File scripts\deploy.ps1 -Step all

  Steps:
    stop   - stop whatever is listening on the services' ports (the running version)
    copy   - copy the freshly built JARs to the deploy folder
    start  - start the services in order, waiting for each one to be healthy
    all    - stop, copy, start
#>
param(
    [ValidateSet('stop', 'copy', 'start', 'all')]
    [string]$Step = 'all',
    [string]$ProjectDir  = (Split-Path -Parent $PSScriptRoot),
    [string]$DeployDir   = 'C:\deploy\ems',
    [int]$GatewayPort    = 9090
)

$ErrorActionPreference = 'Stop'

# Start order matters: config first (others read their settings from it),
# then the registry, then the business services, and the gateway last.
$services = @(
    @{ Name = 'config-server';    Port = 8888 },
    @{ Name = 'discovery-server'; Port = 8761 },
    @{ Name = 'employee-service'; Port = 8085 },
    @{ Name = 'api-gateway';      Port = $GatewayPort }
)

function Stop-Services {
    foreach ($svc in $services) {
        $conns = Get-NetTCPConnection -LocalPort $svc.Port -State Listen -ErrorAction SilentlyContinue
        foreach ($procId in ($conns | Select-Object -ExpandProperty OwningProcess -Unique)) {
            Write-Host "Stopping PID $procId on port $($svc.Port) ($($svc.Name))"
            Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
        }
    }
    # Wait until every port is free.
    foreach ($i in 1..15) {
        $busy = $services | Where-Object { Get-NetTCPConnection -LocalPort $_.Port -State Listen -ErrorAction SilentlyContinue }
        if (-not $busy) { Write-Host 'All service ports are free.'; return }
        Start-Sleep -Seconds 1
    }
    throw "Ports still in use: $(($busy | ForEach-Object { $_.Port }) -join ', ')"
}

function Copy-Jars {
    New-Item -ItemType Directory -Force -Path $DeployDir, (Join-Path $DeployDir 'logs') | Out-Null
    foreach ($svc in $services) {
        $jar = Get-ChildItem (Join-Path $ProjectDir "$($svc.Name)\target") -Filter "$($svc.Name)-*.jar" |
               Where-Object { $_.Name -notlike '*-plain.jar' } | Select-Object -First 1
        if (-not $jar) { throw "No JAR found for $($svc.Name). Did the build run?" }
        Copy-Item $jar.FullName (Join-Path $DeployDir "$($svc.Name).jar") -Force
        Write-Host "Copied $($jar.Name) -> $DeployDir\$($svc.Name).jar"
    }
}

function Wait-Healthy($svc) {
    $url = "http://localhost:$($svc.Port)/actuator/health"
    foreach ($i in 1..90) {
        try {
            $r = Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 2
            if ($r.StatusCode -eq 200) { Write-Host "$($svc.Name) is UP on port $($svc.Port) after $i s"; return }
        } catch { }
        Start-Sleep -Seconds 1
    }
    throw "$($svc.Name) did not become healthy. See $DeployDir\logs\$($svc.Name).log"
}

function Start-Services {
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' } else { 'java' }

    # Jenkins kills every process a build started when the build ends.
    # These two variables tell it to leave the services running.
    $env:JENKINS_NODE_COOKIE = 'dontKillMe'
    $env:BUILD_ID = 'dontKillMe'
    $env:GATEWAY_PORT = "$GatewayPort"

    foreach ($svc in $services) {
        $log = Join-Path $DeployDir "logs\$($svc.Name).log"
        Start-Process -FilePath $java `
            -ArgumentList '-jar', "`"$(Join-Path $DeployDir "$($svc.Name).jar")`"" `
            -RedirectStandardOutput $log -RedirectStandardError "$log.err" `
            -WindowStyle Hidden
        Wait-Healthy $svc
    }
    Write-Host "All services started. API: http://localhost:$GatewayPort/api/v1/employees"
}

switch ($Step) {
    'stop'  { Stop-Services }
    'copy'  { Copy-Jars }
    'start' { Start-Services }
    'all'   { Stop-Services; Copy-Jars; Start-Services }
}
