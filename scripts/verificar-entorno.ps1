# verificar-entorno.ps1 · revisa las herramientas del curso
# Cada herramienta: comando para ver la versión + patrón que la versión debe cumplir
$herramientas = [ordered]@{
  'Git'         = @('git --version',    'git version')
  'Java 21'     = @('java -version',    '"21\.')
  'Node.js'     = @('node -v',          '^v\d+')
  'npm'         = @('npm -v',           '^\d+')
  'Docker'      = @('docker --version', 'Docker version')
  'Claude Code' = @('claude --version', 'Claude Code')
}

foreach ($nombre in $herramientas.Keys) {
  $comando, $patron = $herramientas[$nombre]
  $programa = $comando.Split(' ')[0]
  if (-not (Get-Command $programa -ErrorAction SilentlyContinue)) {
    Write-Host "FALTA  $nombre" -ForegroundColor Red
    continue
  }
  $version = cmd /c "$comando 2>&1" | Select-Object -First 1
  if ($version -match $patron) {
    Write-Host "OK     $nombre  ->  $version" -ForegroundColor Green
  } else {
    Write-Host "REVISA $nombre  ->  $version" -ForegroundColor Yellow
  }
}
