# 잠식_업데이트.bat 안에 들어가는 PowerShell 부분 ($f = bat 파일 경로). 맨 끝 표시 줄 뒤에 새 소스 zip 이 base64 로 붙어 있음
$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $f
Set-Location $Root
function Say($m, $c = 'Cyan') { Write-Host $m -ForegroundColor $c }
$src = Join-Path $Root 'encroach\src\main'
$propRel = 'resources\assets\encroach\textures\block\prop'
$propNew = Join-Path $src $propRel
$backup = $null
$ok = $false
try {
    Say '==================== 잠식 모드 업데이트 ===================='
    if (-not (Test-Path $src)) { throw 'encroach\src\main 폴더가 없어요. 이 파일을 encroach-build 폴더(encroach 폴더가 있는 곳)에 두고 실행해 주세요.' }

    Say '[1/4] 이전 소스를 백업하는 중...'
    $stamp = Get-Date -Format 'yyyyMMdd_HHmmss'
    $backup = Join-Path $Root "encroach\src_backup_$stamp"
    Move-Item $src $backup
    Say "  백업 위치: encroach\src_backup_$stamp"

    Say '[2/4] 새 소스를 푸는 중...'
    $t = [IO.File]::ReadAllText($f, [Text.Encoding]::UTF8)
    $k = $t.IndexOf('::' + 'ZIP')
    if ($k -lt 0) { throw '업데이트 파일 안에 새 소스가 없어요. 파일이 끝까지 받아졌는지 확인해 주세요.' }
    $bytes = [Convert]::FromBase64String($t.Substring($k + 5))
    $t = $null
    $tmp = Join-Path $env:TEMP "encroach_update_$stamp.zip"
    [IO.File]::WriteAllBytes($tmp, $bytes)
    $ProgressPreference = 'SilentlyContinue'
    Expand-Archive -Force -LiteralPath $tmp -DestinationPath (Join-Path $Root 'encroach')
    Remove-Item $tmp
    if (-not (Test-Path (Join-Path $src 'java'))) { throw '새 소스를 풀지 못했어요.' }

    Say '[3/4] 텍스처 정리 중...'
    $need = @()
    $list = Join-Path $Root 'encroach\tex_needed.txt'
    if (Test-Path $list) { $need = @(Get-Content $list | Where-Object { $_.Trim() -ne '' }); Remove-Item $list }
    foreach ($n in $need) {
        if (-not (Test-Path (Join-Path $Root $n))) { throw "새 텍스처 파일 $n 이(가) 없어요. 이 파일과 같은 폴더에 같이 넣어 주세요." }
    }
    $propOld = Join-Path $backup $propRel
    if (Test-Path $propOld) {
        New-Item -ItemType Directory -Force -Path $propNew | Out-Null
        Copy-Item (Join-Path $propOld '*') $propNew -Recurse -Force
        Say '  기존 오브젝트 텍스처를 그대로 옮김'
    }
    foreach ($n in $need) {
        Say "  새 텍스처 풀기: $n"
        Expand-Archive -Force -LiteralPath (Join-Path $Root $n) -DestinationPath (Join-Path $Root 'encroach')
    }
    if (-not (Get-ChildItem $propNew -File -ErrorAction SilentlyContinue)) {
        foreach ($z in (Get-ChildItem $Root -Filter 'encroach_tex_*.zip' | Sort-Object Name)) {
            Say "  텍스처 풀기: $($z.Name)"
            Expand-Archive -Force -LiteralPath $z.FullName -DestinationPath (Join-Path $Root 'encroach')
        }
        if (-not (Get-ChildItem $propNew -File -ErrorAction SilentlyContinue)) {
            Say '  주의: 오브젝트 텍스처가 없어요. 게임에서 물체가 보라·검정 격자로 보이면 Claude 에게 알려 주세요.' 'Yellow'
        }
    }
    Say '  업데이트 적용 완료!' 'Green'
    $ok = $true
} catch {
    Write-Host "`n오류: $($_.Exception.Message)" -ForegroundColor Red
    if ($backup -and (Test-Path $backup) -and -not (Test-Path (Join-Path $src 'java'))) {
        if (Test-Path $src) { Remove-Item $src -Recurse -Force }
        Move-Item $backup $src
        Write-Host '  이전 소스로 되돌려 놨어요. (아무것도 바뀌지 않았어요)' -ForegroundColor Yellow
    }
}
if ($ok) {
    Say ''
    Say '[4/4] 빌드 시작 (아래는 빌드 단계예요)'
    & (Join-Path $Root 'build.ps1')
    Write-Host "`n빌드가 잘 됐다면 encroach 폴더 안의 src_backup_... 폴더들은 지워도 돼요." -ForegroundColor DarkGray
}
