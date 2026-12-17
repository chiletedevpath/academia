param(
    [Parameter(Mandatory)]
    [string]$SupabaseDirectory,

    [ValidateRange(1024, 65535)]
    [int]$Port = 5501
)

$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath $SupabaseDirectory
try {
    $status = npx --yes supabase status -o json | Out-String
    if ($LASTEXITCODE -ne 0) {
        throw 'Supabase local no está activo. Ejecuta npx supabase start en el directorio de pruebas.'
    }
    $config = $status | ConvertFrom-Json
} finally {
    Pop-Location
}

$apiUrl = [string]$config.API_URL
if ($apiUrl -notmatch '^http://127\.0\.0\.1:\d{1,5}/?$' -or !$config.ANON_KEY) {
    throw 'Se requiere una instancia Supabase en 127.0.0.1 con su clave pública.'
}

$env:RUMBOPE_LOCAL_ANON_KEY = $config.ANON_KEY
$env:RUMBOPE_LOCAL_API_URL = $apiUrl.TrimEnd('/')
try {
    node (Join-Path $PSScriptRoot 'serve.mjs') $Port
    exit $LASTEXITCODE
} finally {
    Remove-Item Env:RUMBOPE_LOCAL_ANON_KEY -ErrorAction SilentlyContinue
    Remove-Item Env:RUMBOPE_LOCAL_API_URL -ErrorAction SilentlyContinue
}
