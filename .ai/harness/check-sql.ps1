param([string]$Root = (Join-Path (Get-Location) 'sql'))
$files = Get-ChildItem -Path $Root -Recurse -Filter *.sql -File
if (-not $files) { Write-Error "No SQL files found"; exit 1 }
Write-Output ("Found {0} SQL file(s). Execute database-specific syntax validation in CI." -f $files.Count)
