param([string]$Root = (Get-Location))
Write-Output 'Manual build required / 需要人工编译确认。'
Write-Output 'This script does not invoke Maven automatically / 本脚本不会自动执行 Maven。'
Write-Output ("Project root: {0}" -f $Root)
