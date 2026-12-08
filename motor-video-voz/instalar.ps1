# Instala todo lo que necesita el motor de videos.
# Se corre una sola vez:  powershell -ExecutionPolicy Bypass -File .\instalar.ps1
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

Write-Host "== Node ==" -ForegroundColor Cyan
node -v
npm -v

Write-Host "`n== Dependencias de Node (Playwright) ==" -ForegroundColor Cyan
npm install
npx playwright install chromium

Write-Host "`n== Python: voz y musica ==" -ForegroundColor Cyan
python -m pip install --upgrade edge-tts numpy

Write-Host "`n== Musica de fondo ==" -ForegroundColor Cyan
if (-not (Test-Path '.\music.wav')) {
  python .\make-music.py
} else {
  Write-Host 'music.wav ya existe: no se regenera.'
}

Write-Host "`n== ffmpeg ==" -ForegroundColor Cyan
$ffmpeg = Get-Command ffmpeg -ErrorAction SilentlyContinue
if ($ffmpeg) {
  Write-Host "ffmpeg encontrado: $($ffmpeg.Source)"
} else {
  $carpeta = Get-ChildItem "$env:USERPROFILE\tools" -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -like 'ffmpeg*' } | Select-Object -First 1
  if ($carpeta) {
    Write-Host "ffmpeg encontrado en: $($carpeta.FullName)\bin"
  } else {
    Write-Warning 'No encontré ffmpeg. Instalalo con: winget install Gyan.FFmpeg'
  }
}

Write-Host "`nListo. Editá proyecto.ejemplo.json (o creá proyecto.json) y corré: npm run video" -ForegroundColor Green
