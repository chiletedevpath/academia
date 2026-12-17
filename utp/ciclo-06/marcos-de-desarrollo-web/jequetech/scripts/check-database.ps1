# Prueba MySQL real sin puertos publicados ni acceso a bases existentes.
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$imageLine = Select-String -LiteralPath (Join-Path $projectRoot 'compose.yaml') -Pattern '^\s+image:\s+(.+)$'
$image = $imageLine.Matches[0].Groups[1].Value.Trim()
$containerName = 'jequetech-schema-test-' + [guid]::NewGuid().ToString('N').Substring(0, 12)
$previousPassword = $env:MYSQL_ROOT_PASSWORD
$created = $false
$env:MYSQL_ROOT_PASSWORD = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$client = 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql --protocol=TCP -h127.0.0.1 --default-character-set=utf8mb4 -uroot --batch --skip-column-names jequetech'

function Invoke-Docker {
    param([string[]]$Arguments)
    $output = & docker @Arguments
    if ($LASTEXITCODE -ne 0) { throw "Docker terminó con código $LASTEXITCODE." }
    return $output
}

function Invoke-TestSql {
    param(
        [Parameter(Mandatory)][string]$Sql,
        [string]$MySqlClient = $client
    )
    $result = $Sql | & docker exec -i $containerName sh -c $MySqlClient
    if ($LASTEXITCODE -ne 0) { throw "Falló la consulta de prueba (código $LASTEXITCODE)." }
    return $result
}

function Wait-Database {
    $lastMessage = ''
    for ($attempt = 0; $attempt -lt 60; $attempt++) {
        $previous = $ErrorActionPreference
        try {
            $ErrorActionPreference = 'Continue'
            $reply = 'SELECT 1;' | & docker exec -i $containerName sh -c $client 2>&1
            $status = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $previous
        }
        $lastMessage = ($reply | Out-String).Trim()
        if ($status -eq 0 -and $lastMessage -eq '1') { return }
        if ($lastMessage -notmatch 'ERROR 2003|ERROR 2013|ERROR 2006') {
            throw "Falló la comprobación de MySQL (código $status). $lastMessage"
        }
        Start-Sleep -Seconds 2
    }
    throw "MySQL no quedó disponible dentro del plazo. $lastMessage"
}


try {
    Invoke-Docker @('run', '-d', '--name', $containerName,
        '-e', 'MYSQL_ROOT_PASSWORD', '-e', 'MYSQL_DATABASE=jequetech', $image) | Out-Null
    $created = $true
    Wait-Database
    Invoke-Docker @('cp', (Join-Path $projectRoot 'database/schema.sql'), "${containerName}:/tmp/schema.sql") | Out-Null
    Invoke-Docker @('cp', (Join-Path $projectRoot 'database/tests/integridad.sql'), "${containerName}:/tmp/integridad.sql") | Out-Null
    Invoke-Docker @('exec', $containerName, 'sh', '-c', ($client + ' < /tmp/schema.sql'))
    Invoke-Docker @('exec', $containerName, 'sh', '-c', ($client + ' < /tmp/integridad.sql'))
    $tables = Invoke-TestSql -Sql 'SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE();'
    if ("$tables".Trim() -ne '8') { throw 'El esquema no contiene las ocho tablas esperadas.' }

    $insert = "INSERT INTO cliente (nombres, documento, telefono, correo) VALUES ('Persistencia', 'REINICIO-001', '900000001', 'persistencia@example.test');"
    Invoke-TestSql -Sql $insert
    Invoke-Docker @('restart', $containerName) | Out-Null
    Wait-Database
    $retained = Invoke-TestSql -Sql "SELECT COUNT(*) FROM cliente WHERE documento='REINICIO-001';"
    if ("$retained".Trim() -ne '1') { throw 'El dato no sobrevivió al reinicio de MySQL.' }
    $version = Invoke-TestSql -Sql 'SELECT VERSION();'
    Write-Output "PASS: 8 tablas; persistencia tras reinicio; MySQL $version."
} finally {
    try {
        if ($created) {
            Invoke-Docker @('rm', '-f', '-v', $containerName) | Out-Null
        }
    } finally {
        $env:MYSQL_ROOT_PASSWORD = $previousPassword
    }
}
