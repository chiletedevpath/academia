param([string]$JavaHome = $env:JAVA_HOME, [ValidateSet('Login','Personal','Capacitaciones','Seguimiento','Reportes','Usuarios','Administrador','Responsable','Supervisor','Trabajador','MisCapacitaciones','Alertas')][string]$Pantalla = 'Login')
$ErrorActionPreference = 'Stop'
if ($JavaHome) { $compilador = Join-Path $JavaHome 'bin\javac.exe'; $java = Join-Path $JavaHome 'bin\java.exe' }
else { $compilador = (Get-Command javac -ErrorAction Stop).Source; $java = (Get-Command java -ErrorAction Stop).Source }
$salida = Join-Path $PSScriptRoot 'out'
New-Item -ItemType Directory -Force -Path $salida | Out-Null
$fuentes = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& $compilador --release 17 -encoding UTF-8 -d $salida @fuentes
if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación.' }
& $java -cp $salida com.sigecapjv.Main $Pantalla
if ($LASTEXITCODE -ne 0) { throw 'Falló la ejecución.' }
