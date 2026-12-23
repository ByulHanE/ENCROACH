# 잠식_업데이트.bat 안에 들어가는 런처 ($f = bat 파일 경로).
# 창(WPF)을 띄워 백업 → 새 소스 적용 → 텍스처 → 빌드(build.ps1)를 단계별로 보여 줌. 창을 못 띄우면 글자 모드로 그대로 진행.
# bat 구조: 머리말(cmd) / 표시줄 PS1 / 이 스크립트 / 표시줄 TXT / 업데이트 정보 / 표시줄 ZIP / 새 소스 zip(base64)
$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $f
Set-Location $Root

# ───────────────────────────────────────────── 업데이트 정보 (만든 시각 + 바뀐 내용)
$all = [IO.File]::ReadAllText($f, [Text.Encoding]::UTF8)
$ti = $all.IndexOf('::' + 'TXT'); $zi = $all.IndexOf('::' + 'ZIP')
$info = $all.Substring($ti + 5, $zi - $ti - 5).Trim()
$all = $null
$stamp = ''
$notes = $info
if ($info.StartsWith('STAMP=')) { $nl = $info.IndexOf("`n"); $stamp = $info.Substring(6, $nl - 6).Trim(); $notes = $info.Substring($nl + 1).Trim() }
# 업데이트 내역은 PC 에도 쌓아 둠 (업데이트_내역.txt): 이번 bat 에 없는 예전 항목은 저장해 둔 것에서 이어 붙여 지워지지 않게
function Split-Notes([string]$t) {
    $list = New-Object System.Collections.ArrayList; $cur = $null
    foreach ($ln in ($t -split "`r?`n")) {
        if ($ln.StartsWith('## ')) { $cur = [pscustomobject]@{ T = $ln.Substring(3).Trim(); L = New-Object System.Collections.ArrayList }; [void]$list.Add($cur) }
        if ($null -ne $cur) { [void]$cur.L.Add($ln) }
    }
    return ,$list
}
try {
    $histFile = Join-Path $Root '업데이트_내역.txt'
    # '!삭제 제목' 줄(맨 위, 항목 밖) = 그 제목의 항목을 내역에서 지움 (PC 에 저장된 것까지)
    $removed = @{}
    foreach ($ln in ($notes -split "`r?`n")) { if ($ln.StartsWith('!삭제 ')) { $removed[$ln.Substring(4).Trim()] = $true } }
    $mine = Split-Notes $notes
    $titles = @{}; foreach ($k in $removed.Keys) { $titles[$k] = $true }
    $merged = New-Object System.Collections.ArrayList
    foreach ($s in $mine) { if (-not $removed.ContainsKey($s.T)) { $titles[$s.T] = $true; [void]$merged.Add(($s.L -join "`r`n").TrimEnd()) } }
    # '!내역교체' 줄 = PC 에 저장된 예전 내역을 이어 붙이지 않고 이번 내역으로 통째로 바꿈
    $replaceAll = ($notes -split "`r?`n") -contains '!내역교체'
    if ((-not $replaceAll) -and (Test-Path $histFile)) {
        foreach ($s in (Split-Notes ([IO.File]::ReadAllText($histFile, [Text.Encoding]::UTF8)))) {
            if (-not $titles.ContainsKey($s.T)) { $titles[$s.T] = $true; [void]$merged.Add(($s.L -join "`r`n").TrimEnd()) }
        }
    }
    if ($merged.Count -gt 0) {
        $notes = ($merged -join "`r`n`r`n")
        [IO.File]::WriteAllText($histFile, $notes + "`r`n", (New-Object Text.UTF8Encoding($true)))
    }
} catch { }
$appliedFile = Join-Path $Root 'encroach\.applied_update'
$applied = ''
if (Test-Path $appliedFile) { $applied = (Get-Content $appliedFile -Raw -ErrorAction SilentlyContinue); if ($applied) { $applied = $applied.Trim() } }

# ───────────────────────────────────────────── 실제 작업 (창과 따로 돌아감)
$worker = {
    param($sync, $Root, $f, $Mode, $stamp)
    $ErrorActionPreference = 'Stop'
    function L($m) { $sync.Log.Enqueue([string]$m); if ($sync.Console) { Write-Host $m } }
    function S($i, $v) { $sync.State[$i] = $v }
    function Unzip($zip, $dest) {
        Add-Type -AssemblyName System.IO.Compression.FileSystem
        $z = [IO.Compression.ZipFile]::OpenRead($zip)
        try {
            $full = [IO.Path]::GetFullPath($dest)
            foreach ($en in $z.Entries) {
                $out = [IO.Path]::GetFullPath((Join-Path $full $en.FullName))
                if (-not $out.StartsWith($full)) { continue }
                if ($en.FullName.EndsWith('/')) { [void][IO.Directory]::CreateDirectory($out); continue }
                [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($out))
                [IO.Compression.ZipFileExtensions]::ExtractToFile($en, $out, $true)
            }
        } finally { $z.Dispose() }
    }
    $src = Join-Path $Root 'encroach\src\main'
    $propRel = 'resources\assets\encroach\textures\block\prop'
    $propNew = Join-Path $src $propRel
    $backup = $null
    try {
        if ($Mode -eq 'update') {
            if (-not (Test-Path (Join-Path $src 'java'))) {
                # 지난번 업데이트가 중간에 멈춰(창을 닫는 등) 소스가 백업으로만 남은 경우: 가장 최근 백업을 되돌려 놓음
                $last = @(Get-ChildItem (Join-Path $Root 'encroach') -Directory -Filter 'src_backup_*' -ErrorAction SilentlyContinue |
                          Where-Object { Test-Path (Join-Path $_.FullName 'java') } | Sort-Object Name -Descending)
                if ($last.Count -eq 0) { throw 'encroach\src\main 폴더가 없어요. 이 파일을 encroach-build 폴더(encroach 폴더가 있는 곳)에 두고 실행해 주세요.' }
                if (Test-Path $src) { Remove-Item $src -Recurse -Force }
                Move-Item $last[0].FullName $src
                L "  지난번 업데이트가 중간에 멈춰 비어 있던 소스를 백업($($last[0].Name))에서 되돌려 놓았어요"
            }
            S 0 1; L '▶ 이전 소스를 백업하는 중...'
            $ts = Get-Date -Format 'yyyyMMdd_HHmmss'
            $backup = Join-Path $Root "encroach\src_backup_$ts"
            # 월드 백업 (요구 #255): 모드 업데이트 전에 NeoForge 1.21.1 인스턴스의 saves 를 통째로 복사 — 최근 3번만 남김
            L '▶ 월드(saves)를 백업하는 중... (월드가 크면 몇 분 걸려요)'
            $wbRoot = Join-Path $Root '월드_백업'
            $wb = Join-Path $wbRoot $ts
            $roots = @()
            $inst = "$env:USERPROFILE\curseforge\minecraft\Instances"
            if (Test-Path $inst) {
                foreach ($i in Get-ChildItem $inst -Directory) {
                    $j = Join-Path $i.FullName 'minecraftinstance.json'
                    if ((Test-Path $j) -and ((Get-Content $j -Raw) -match '"1\.21\.1"') -and ((Get-Content $j -Raw) -match 'neoforge')) { $roots += ,@($i.Name, (Join-Path $i.FullName 'saves')) }
                }
            }
            $van = "$env:APPDATA\.minecraft\saves"
            if (Test-Path $van) { $roots += ,@('.minecraft', $van) }
            $nb = 0
            foreach ($r in $roots) {
                if (-not (Test-Path $r[1])) { continue }
                $dst = Join-Path $wb $r[0]
                & robocopy $r[1] $dst /E /R:0 /W:0 /NFL /NDL /NJH /NJS /NP | Out-Null
                $nb++
                L "  월드 백업: $($r[0]) → 월드_백업\$ts\$($r[0])"
            }
            if ($nb -eq 0) { L '  백업할 월드를 찾지 못했어요 (NeoForge 1.21.1 인스턴스의 saves)' }
            $sets = @(Get-ChildItem $wbRoot -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending)
            if ($sets.Count -gt 3) { foreach ($d in $sets[3..($sets.Count - 1)]) { Remove-Item $d.FullName -Recurse -Force -ErrorAction SilentlyContinue; L "  오래된 월드 백업 지움: $($d.Name)" } }
            L '  게임이 켜져 있으면 일부 파일(잠긴 파일)은 건너뛰어요 — 게임을 끄고 업데이트하는 걸 권해요'
            S 0 2; $sync.Progress = 0.05

            # 소스 백업(옮기기)은 월드 백업이 끝난 뒤, 새 소스를 풀기 바로 전에 (월드 백업 중 창을 닫아도 소스가 비지 않게)
            Move-Item $src $backup
            L "  소스 백업 위치: encroach\src_backup_$ts"
            S 1 1; L '▶ 새 소스를 푸는 중...'
            $t = [IO.File]::ReadAllText($f, [Text.Encoding]::UTF8)
            $k = $t.IndexOf('::' + 'ZIP')
            if ($k -lt 0) { throw '업데이트 파일 안에 새 소스가 없어요. 파일이 끝까지 받아졌는지 확인해 주세요.' }
            $bytes = [Convert]::FromBase64String($t.Substring($k + 5))
            $t = $null
            $tmp = Join-Path $env:TEMP "encroach_update_$ts.zip"
            [IO.File]::WriteAllBytes($tmp, $bytes)
            Unzip $tmp (Join-Path $Root 'encroach')
            Remove-Item $tmp
            if (-not (Test-Path (Join-Path $src 'java'))) { throw '새 소스를 풀지 못했어요.' }
            L ('  파일 ' + $bytes.Length.ToString('N0') + ' 바이트 적용')
            S 1 2; $sync.Progress = 0.12

            S 2 1; L '▶ 텍스처 정리 중...'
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
                L '  기존 오브젝트 텍스처를 그대로 옮김'
            }
            foreach ($n in $need) {
                L "  새 텍스처 풀기: $n"
                Unzip (Join-Path $Root $n) (Join-Path $Root 'encroach')
            }
            if (-not (Get-ChildItem $propNew -File -ErrorAction SilentlyContinue)) {
                foreach ($z in (Get-ChildItem $Root -Filter 'encroach_tex_*.zip' | Sort-Object Name)) {
                    L "  텍스처 풀기: $($z.Name)"
                    Unzip $z.FullName (Join-Path $Root 'encroach')
                }
                if (-not (Get-ChildItem $propNew -File -ErrorAction SilentlyContinue)) { L '  주의: 오브젝트 텍스처가 없어요. 물체가 보라·검정 격자로 보이면 Claude 에게 알려 주세요.' }
            }
            $man = Join-Path $Root 'encroach\tex_manifest.txt'                                   # 빠지거나 옛 내용인 텍스처 확인 (요구 #170, #182: 업데이트를 건너뛰면 새 텍스처가 빠지거나 옛 아틀라스가 남던 문제)
            $parts = Join-Path $Root 'encroach\tex_parts.txt'
            if (Test-Path $man) {
                $want = @{}
                foreach ($ln in (Get-Content $man | Where-Object { $_.Trim() -ne '' })) {
                    $kv = $ln.Trim().Split('|'); $want[$kv[0]] = $(if ($kv.Count -gt 1) { $kv[1].ToUpper() } else { '' })
                }
                function Bad-Tex {
                    $b = @()
                    foreach ($k in $want.Keys) {
                        $pth = Join-Path $propNew $k
                        if (-not (Test-Path $pth)) { $b += $k; continue }
                        if ($want[$k] -and (Get-FileHash -Algorithm SHA1 -LiteralPath $pth).Hash -ne $want[$k]) { $b += $k }
                    }
                    return ,$b
                }
                $bad = Bad-Tex
                if ($bad.Count -gt 0) {
                    L "  빠지거나 예전 것인 오브젝트 텍스처 $($bad.Count)개 → 최신 텍스처 묶음에서 다시 채움"
                    $pl = @(); if (Test-Path $parts) { $pl = @(Get-Content $parts | Where-Object { $_.Trim() -ne '' } | ForEach-Object { $_.Trim() }) }
                    foreach ($n in $pl) {
                        $zp = Join-Path $Root $n
                        if (Test-Path $zp) { L "  텍스처 풀기: $n"; Unzip $zp (Join-Path $Root 'encroach') } else { L "  주의: 텍스처 묶음 $n 이(가) 없어요" }
                    }
                    $bad = Bad-Tex
                    if ($bad.Count -gt 0) { L "  주의: 아직 맞지 않는 오브젝트 텍스처 $($bad.Count)개 (예: $($bad[0])). 최신 encroach_tex_*.zip 을 이 폴더에 넣고 [다시 적용]을 눌러 주세요." }
                    else { L '  오브젝트 텍스처 모두 최신으로 맞춤' }
                } else { L "  오브젝트 텍스처 $($want.Count)개 모두 최신" }
                Remove-Item $man
            }
            $rmList = Join-Path $Root 'encroach\tools\deliver\tex_removed.txt'                 # 모드에서 지운 오브젝트의 옛 텍스처 정리
            if (Test-Path $rmList) {
                $rmN = 0
                foreach ($r in (Get-Content $rmList | Where-Object { $_.Trim() -ne '' })) {
                    $rp = Join-Path $propNew $r.Trim()
                    if (Test-Path $rp) { Remove-Item $rp -Force; $rmN++ }
                }
                if ($rmN -gt 0) { L "  지운 오브젝트 텍스처 정리: $rmN 개" }
            }
            # 요구 #182: 지난 빌드에서 남은 리소스 · jar 지우기 — Gradle 은 지운 리소스(옛 모델 · 데이터 · 소리 · 언어)를 build 폴더에 그대로 남겨
            #  업데이트를 건너뛰고 몇 번 묶어 적용하면 옛 파일과 새 파일이 섞여 게임에서 오류가 나던 문제. 자바 컴파일 캐시는 남겨 빌드 시간은 그대로.
            foreach ($d in @('encroach\build\resources', 'encroach\build\libs', 'encroach\build\tmp\jar', 'encroach\build\generated\modMetadata')) {
                $dp = Join-Path $Root $d
                if (Test-Path $dp) { Remove-Item $dp -Recurse -Force -ErrorAction SilentlyContinue }
            }
            L '  지난 빌드의 남은 리소스 정리'
            # 예전 방식 업데이트 파일 치우기 (실수로 실행하면 옛 소스가 덮어씀) + 지금 목록에 없는 옛 텍스처 묶음
            $old = Join-Path $Root '_옛_업데이트_파일'
            $keep = @(); $pf = Join-Path $Root 'encroach\tex_parts.txt'; if (Test-Path $pf) { $keep = @(Get-Content $pf | Where-Object { $_.Trim() -ne '' } | ForEach-Object { $_.Trim() }) }
            $stale = @(Get-ChildItem $Root -File -ErrorAction SilentlyContinue | Where-Object {
                $_.Name -in @('apply_update.bat', 'encroach_src_full.zip') -or ($_.Name -like 'encroach_tex_*.zip' -and $keep.Count -gt 0 -and $keep -notcontains $_.Name) })
            if ($stale.Count -gt 0) {
                New-Item -ItemType Directory -Force -Path $old | Out-Null
                foreach ($x in $stale) { Move-Item $x.FullName (Join-Path $old $x.Name) -Force }
                L "  예전 업데이트 파일 $($stale.Count)개를 _옛_업데이트_파일 폴더로 옮김"
            }
            # Create jar (12/7 정수 필터 톱니 · 유체 파이프 연동 빌드용): 인스턴스 mods 의 create-1.21.1-*.jar → encroach\libs (없으면 정수 필터는 물 블록 판으로 빌드)
            $libs = Join-Path $Root 'encroach\libs'
            if (-not (Get-ChildItem $libs -Filter 'create-*.jar' -ErrorAction SilentlyContinue)) {
                $cj = $null
                foreach ($r in $roots) { $m = Join-Path (Split-Path $r[1] -Parent) 'mods'; $c = Get-ChildItem $m -Filter 'create-1.21.1-*.jar' -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1; if ($c) { $cj = $c; break } }
                if (-not $cj) { $cj = Get-ChildItem $Root -Filter 'create-1.21.1-*.jar' -Recurse -Depth 1 -ErrorAction SilentlyContinue | Select-Object -First 1 }
                if ($cj) { New-Item -ItemType Directory -Force -Path $libs | Out-Null; Copy-Item $cj.FullName (Join-Path $libs $cj.Name) -Force; L "  Create jar 복사: $($cj.Name) → encroach\libs (정수 필터 톱니 연동)" }
                else { L '  Create jar 를 찾지 못함 — encroach\libs 에 create-1.21.1-*.jar 를 넣으면 정수 필터가 톱니 · 유체 파이프로 동작 (지금은 물 블록 판)' }
            }
            # 탄 그림 (12/7): 바탕화면 'AMMO T' 폴더의 그림 → 게임 폴더 config\encroach\ammo_textures (잠식 모드 파일에는 넣지 않음, 게임이 그 폴더에서 읽음)
            $ammoSrc = @("$env:OneDrive\Desktop\AMMO T", "$env:USERPROFILE\OneDrive\Desktop\AMMO T", "$env:USERPROFILE\Desktop\AMMO T") | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
            if ($ammoSrc) {
                $dsts = @()
                foreach ($r in $roots) { $dsts += (Join-Path (Split-Path $r[1] -Parent) 'config\encroach\ammo_textures') }
                $dsts += (Join-Path $Root 'encroach\run\config\encroach\ammo_textures')
                $cnt = @(Get-ChildItem $ammoSrc -Filter *.png).Count
                foreach ($d in $dsts) { try { New-Item -ItemType Directory -Force -Path $d | Out-Null; Copy-Item (Join-Path $ammoSrc '*.png') $d -Force } catch { L "  탄 그림 복사 실패: $d" } }
                L "  탄 그림 $cnt장 (AMMO T) → 게임 config\encroach\ammo_textures ($($dsts.Count)곳)"
            }
            Set-Content -Path (Join-Path $Root 'encroach\.applied_update') -Value $stamp -Encoding UTF8
            S 2 2; $sync.Progress = 0.18
            L '✔ 업데이트 적용 완료'
        } else {
            S 0 4; S 1 4; S 2 4; $sync.Progress = 0.18
            L '▶ 빌드만 다시 합니다'
        }

        # ── 빌드: build.ps1 을 따로 돌리고 출력을 한 줄씩 받아 단계 표시
        $build = Join-Path $Root 'build.ps1'
        if (-not (Test-Path $build)) { throw 'build.ps1 이 없어요. encroach-build 폴더가 맞는지 확인해 주세요.' }
        $child = '[Console]::OutputEncoding=[Text.Encoding]::UTF8; & ''' + $build.Replace("'", "''") + ''' *>&1 | ForEach-Object { [Console]::Out.WriteLine([string]$_); [Console]::Out.Flush() }'
        $psi = New-Object System.Diagnostics.ProcessStartInfo
        $psi.FileName = 'powershell.exe'
        $psi.Arguments = '-NoProfile -ExecutionPolicy Bypass -EncodedCommand ' + [Convert]::ToBase64String([Text.Encoding]::Unicode.GetBytes($child))
        $psi.UseShellExecute = $false
        $psi.RedirectStandardOutput = $true
        $psi.StandardOutputEncoding = New-Object System.Text.UTF8Encoding($false)
        $psi.CreateNoWindow = $true
        $psi.WorkingDirectory = $Root
        $p = [System.Diagnostics.Process]::Start($psi)
        $sync.Proc = $p
        $base = @{ 1 = 0.18; 2 = 0.26; 3 = 0.30; 4 = 0.33; 5 = 0.93 }
        $tasks = 0; $cur = 0; $failed = $false; $done = $false
        while ($null -ne ($line = $p.StandardOutput.ReadLine())) {
            $line = $line.TrimStart([char]0xFEFF)
            # 12/10: 자바 컴파일러 '알림(Note:)'을 PowerShell 이 빨간 오류(NativeCommandError)로 감싸 보여 주는 줄 정리 — 실제 오류 아님
            $line = $line -replace '^gradle\.bat\s*:\s*', ''
            if ($line -match '^\s*(At .*build\.ps1:\d+|\+ .*(&\s*\$gradle|~~~|CategoryInfo|FullyQualifiedErrorId)|\+\s+~+)' -or $line -match '^\s*\+\s*(CategoryInfo|FullyQualifiedErrorId)') { continue }
            if ($line -match '^\[(\d)/5\]') {
                $n = [int]$Matches[1]
                for ($i = 3; $i -lt 2 + $n; $i++) { if ($sync.State[$i] -ne 2) { S $i 2 } }
                S (2 + $n) 1; $cur = $n
                if ($base.ContainsKey($n)) { $sync.Progress = $base[$n] }
            }
            if ($cur -eq 4 -and $line -match '^> Task ') {
                $tasks++
                $sync.Progress = 0.33 + 0.58 * [Math]::Min(1.0, $tasks / 45.0)
            }
            if ($line -match '오류:|빌드 실패') { $failed = $true }
            if ($line -match '^끝!') { $done = $true }
            L $line
        }
        $p.WaitForExit()
        $sync.Proc = $null
        if ($failed -or -not $done) {
            for ($i = 3; $i -lt 8; $i++) { if ($sync.State[$i] -eq 1) { S $i 3 } }
            throw '빌드가 끝나지 않았어요. [빌드 로그]를 열어 Claude 에게 보내 주세요.'
        }
        for ($i = 3; $i -lt 8; $i++) { S $i 2 }
        $sync.Progress = 1.0
        $sync.Result = 'ok'
    } catch {
        $msg = $_.Exception.Message
        L "✖ 오류: $msg"
        for ($i = 0; $i -lt 8; $i++) { if ($sync.State[$i] -eq 1) { S $i 3 } }
        if ($backup -and (Test-Path $backup) -and -not (Test-Path (Join-Path $src 'java'))) {
            if (Test-Path $src) { Remove-Item $src -Recurse -Force }
            Move-Item $backup $src
            L '  이전 소스로 되돌려 놨어요. (아무것도 바뀌지 않았어요)'
        }
        $sync.Error = $msg
        $sync.Result = 'fail'
    }
}

function New-Sync {
    $s = [hashtable]::Synchronized(@{})
    $s.Log = New-Object 'System.Collections.Concurrent.ConcurrentQueue[string]'
    $s.State = [object[]]@(0, 0, 0, 0, 0, 0, 0, 0)          # 0 대기 · 1 진행 · 2 완료 · 3 오류 · 4 건너뜀
    $s.Progress = 0.0; $s.Result = ''; $s.Error = ''; $s.Proc = $null; $s.Console = $false
    return $s
}

# ───────────────────────────────────────────── 창
function Show-Launcher {
    Add-Type -AssemblyName PresentationFramework, PresentationCore, WindowsBase
    [xml]$xaml = @'
<Window xmlns="http://schemas.microsoft.com/winfx/2006/xaml/presentation"
        xmlns:x="http://schemas.microsoft.com/winfx/2006/xaml"
        Title="잠식 업데이트 런처" Width="1240" Height="800" MinWidth="1000" MinHeight="640" WindowStartupLocation="CenterScreen"
        WindowStyle="None" AllowsTransparency="True" Background="Transparent" ResizeMode="CanResizeWithGrip"
        FontFamily="Malgun Gothic" FontSize="13">
  <Window.Resources>
    <Style x:Key="Btn" TargetType="Button">
      <Setter Property="Foreground" Value="#CFEDEA"/>
      <Setter Property="Background" Value="#14232A"/>
      <Setter Property="BorderBrush" Value="#2A4A52"/>
      <Setter Property="Padding" Value="16,8"/>
      <Setter Property="Cursor" Value="Hand"/>
      <Setter Property="Template">
        <Setter.Value>
          <ControlTemplate TargetType="Button">
            <Border x:Name="b" Background="{TemplateBinding Background}" BorderBrush="{TemplateBinding BorderBrush}" BorderThickness="1" CornerRadius="8" Padding="{TemplateBinding Padding}">
              <ContentPresenter HorizontalAlignment="Center" VerticalAlignment="Center"/>
            </Border>
            <ControlTemplate.Triggers>
              <Trigger Property="IsMouseOver" Value="True"><Setter TargetName="b" Property="BorderBrush" Value="#8AF0FF"/></Trigger>
              <Trigger Property="IsPressed" Value="True"><Setter TargetName="b" Property="Opacity" Value="0.75"/></Trigger>
              <Trigger Property="IsEnabled" Value="False"><Setter TargetName="b" Property="Opacity" Value="0.35"/></Trigger>
            </ControlTemplate.Triggers>
          </ControlTemplate>
        </Setter.Value>
      </Setter>
    </Style>
    <Style x:Key="Primary" TargetType="Button" BasedOn="{StaticResource Btn}">
      <Setter Property="Foreground" Value="#041012"/>
      <Setter Property="FontWeight" Value="Bold"/>
      <Setter Property="FontSize" Value="15"/>
      <Setter Property="BorderBrush" Value="#B8FFF0"/>
      <Setter Property="Background">
        <Setter.Value>
          <LinearGradientBrush StartPoint="0,0" EndPoint="1,1">
            <GradientStop Color="#7CFFD8" Offset="0"/><GradientStop Color="#35C9E0" Offset="1"/>
          </LinearGradientBrush>
        </Setter.Value>
      </Setter>
    </Style>
    <Style x:Key="Link" TargetType="Button" BasedOn="{StaticResource Btn}">
      <Setter Property="Background" Value="Transparent"/>
      <Setter Property="BorderBrush" Value="Transparent"/>
      <Setter Property="Foreground" Value="#6FA8A2"/>
      <Setter Property="Padding" Value="8,4"/>
      <Setter Property="FontSize" Value="12"/>
    </Style>
  </Window.Resources>

  <Grid Margin="12">
  <Border CornerRadius="14" Background="#080C0E">
    <Border.Effect><DropShadowEffect BlurRadius="24" ShadowDepth="0" Opacity="0.7" Color="#000000"/></Border.Effect>
  </Border>
  <Border CornerRadius="14" BorderBrush="#1F3E45" BorderThickness="1">
    <Border.Background>
      <LinearGradientBrush StartPoint="0,0" EndPoint="0,1">
        <GradientStop Color="#0E161A" Offset="0"/><GradientStop Color="#080C0E" Offset="1"/>
      </LinearGradientBrush>
    </Border.Background>
    <Grid>
      <Grid.RowDefinitions>
        <RowDefinition Height="112"/><RowDefinition Height="2"/><RowDefinition Height="*"/><RowDefinition Height="84"/>
      </Grid.RowDefinitions>

      <!-- 머리 -->
      <Grid x:Name="Head" Grid.Row="0" Background="Transparent" ClipToBounds="True">
        <Canvas x:Name="Spores" IsHitTestVisible="False"/>
        <StackPanel Orientation="Horizontal" Margin="28,18,0,0" VerticalAlignment="Top">
          <TextBlock Text="잠식" FontSize="44" FontWeight="Black" Foreground="#E9FFF9">
            <TextBlock.Effect><DropShadowEffect BlurRadius="22" ShadowDepth="0" Color="#3DFFD2" Opacity="0.85"/></TextBlock.Effect>
          </TextBlock>
          <StackPanel Margin="16,8,0,0">
            <TextBlock Text="E N C R O A C H" FontSize="13" Foreground="#5FD3C8" FontWeight="Bold"/>
            <TextBlock Text="업데이트 런처" FontSize="20" Foreground="#CFEDEA" Margin="0,2,0,0"/>
            <TextBlock x:Name="StampText" FontSize="12" Foreground="#5E7F80" Margin="0,4,0,0"/>
          </StackPanel>
        </StackPanel>
        <StackPanel Orientation="Horizontal" HorizontalAlignment="Right" VerticalAlignment="Top" Margin="0,10,12,0">
          <Button x:Name="MinBtn" Content="—" Style="{StaticResource Link}" FontSize="14"/>
          <Button x:Name="CloseBtn" Content="✕" Style="{StaticResource Link}" FontSize="14"/>
        </StackPanel>
        <Border HorizontalAlignment="Right" VerticalAlignment="Bottom" Margin="0,0,24,14" CornerRadius="10" Padding="12,4" x:Name="BadgeBox" Background="#12302B">
          <TextBlock x:Name="Badge" Foreground="#7CFFB0" FontSize="12" FontWeight="Bold"/>
        </Border>
      </Grid>
      <Rectangle Grid.Row="1">
        <Rectangle.Fill>
          <LinearGradientBrush StartPoint="0,0" EndPoint="1,0">
            <GradientStop Color="#003DFFD2" Offset="0"/><GradientStop Color="#FF3DFFD2" Offset="0.35"/><GradientStop Color="#0035C9E0" Offset="1"/>
          </LinearGradientBrush>
        </Rectangle.Fill>
      </Rectangle>

      <!-- 본문 -->
      <Grid Grid.Row="2" Margin="24,16,24,8">
        <Grid.ColumnDefinitions>
          <ColumnDefinition Width="270"/><ColumnDefinition Width="18"/><ColumnDefinition Width="1.15*"/><ColumnDefinition Width="18"/><ColumnDefinition Width="*"/>
        </Grid.ColumnDefinitions>
        <StackPanel Grid.Column="0">
          <TextBlock Text="진행 단계" Foreground="#5FD3C8" FontWeight="Bold" FontSize="14" Margin="2,0,0,8"/>
          <StackPanel x:Name="Steps"/>
          <TextBlock Text="창 위쪽을 끌어 옮기고, 두 번 누르면 크게 · 오른쪽 아래 모서리로 크기 조절" TextWrapping="Wrap" Foreground="#4A6266" FontSize="11.5" Margin="4,14,0,0"/>
        </StackPanel>
        <Grid Grid.Column="2">
          <Grid.RowDefinitions><RowDefinition Height="Auto"/><RowDefinition Height="*"/></Grid.RowDefinitions>
          <TextBlock Text="업데이트 내역" Foreground="#5FD3C8" FontWeight="Bold" FontSize="14" Margin="2,0,0,8"/>
          <Border Grid.Row="1" CornerRadius="8" Background="#081013" BorderBrush="#18292E" BorderThickness="1">
            <ScrollViewer VerticalScrollBarVisibility="Auto" Padding="10">
              <StackPanel x:Name="NotesPanel"/>
            </ScrollViewer>
          </Border>
        </Grid>
        <Grid Grid.Column="4">
          <Grid.RowDefinitions><RowDefinition Height="Auto"/><RowDefinition Height="*"/></Grid.RowDefinitions>
          <TextBlock Text="작업 기록" Foreground="#5FD3C8" FontWeight="Bold" FontSize="14" Margin="2,0,0,8"/>
          <Border Grid.Row="1" CornerRadius="8" Background="#050809" BorderBrush="#18292E" BorderThickness="1">
            <TextBox x:Name="Log" IsReadOnly="True" Background="Transparent" BorderThickness="0" Foreground="#8FC7BE"
                     FontFamily="Consolas, Malgun Gothic" FontSize="12" Margin="6" TextWrapping="NoWrap"
                     VerticalScrollBarVisibility="Auto" HorizontalScrollBarVisibility="Auto"/>
          </Border>
        </Grid>
      </Grid>

      <!-- 아래 -->
      <Grid Grid.Row="3" Margin="24,0,24,18">
        <Grid.ColumnDefinitions><ColumnDefinition Width="*"/><ColumnDefinition Width="Auto"/></Grid.ColumnDefinitions>
        <StackPanel VerticalAlignment="Center">
          <Grid>
            <Border Height="12" CornerRadius="6" Background="#12201F"/>
            <Border x:Name="Bar" Height="12" CornerRadius="6" HorizontalAlignment="Left" Width="0">
              <Border.Background>
                <LinearGradientBrush StartPoint="0,0" EndPoint="1,0">
                  <GradientStop Color="#35C9E0" Offset="0"/><GradientStop Color="#7CFFD8" Offset="1"/>
                </LinearGradientBrush>
              </Border.Background>
              <Border.Effect><DropShadowEffect BlurRadius="12" ShadowDepth="0" Color="#3DFFD2" Opacity="0.7"/></Border.Effect>
            </Border>
            <Border x:Name="BarTrack" Height="12" Background="Transparent"/>
          </Grid>
          <Grid Margin="0,8,0,0">
            <TextBlock x:Name="Status" Foreground="#CFEDEA" Text="준비됨"/>
            <StackPanel Orientation="Horizontal" HorizontalAlignment="Right">
              <Button x:Name="FolderBtn" Content="폴더 열기" Style="{StaticResource Link}"/>
              <Button x:Name="LogBtn" Content="빌드 로그" Style="{StaticResource Link}"/>
              <Button x:Name="CleanBtn" Content="백업 정리" Style="{StaticResource Link}"/>
              <TextBlock x:Name="Pct" Foreground="#7CFFD8" FontWeight="Bold" Margin="10,4,0,0" Text="0%"/>
            </StackPanel>
          </Grid>
        </StackPanel>
        <StackPanel Grid.Column="1" Orientation="Horizontal" Margin="24,0,0,0" VerticalAlignment="Center">
          <Button x:Name="BuildBtn" Content="빌드만 다시" Style="{StaticResource Btn}" Margin="0,0,10,0"/>
          <Button x:Name="GoBtn" Content="업데이트 시작" Style="{StaticResource Primary}" MinWidth="150" Height="44"/>
        </StackPanel>
      </Grid>
    </Grid>
  </Border>
  </Grid>
</Window>
'@
    $win = [Windows.Markup.XamlReader]::Load((New-Object System.Xml.XmlNodeReader $xaml))
    $ui = @{}
    foreach ($n in 'Head', 'Spores', 'StampText', 'MinBtn', 'CloseBtn', 'Badge', 'BadgeBox', 'Steps', 'NotesPanel', 'Log', 'Bar', 'BarTrack', 'Status',
                   'FolderBtn', 'LogBtn', 'CleanBtn', 'Pct', 'BuildBtn', 'GoBtn') { $ui[$n] = $win.FindName($n) }
    $bc = New-Object System.Windows.Media.BrushConverter
    function Brush($hex) { return $bc.ConvertFromString($hex) }

    # 단계 줄 8개
    $names = @('이전 소스 백업', '새 소스 적용', '텍스처 정리', '자바 21 준비', 'Gradle 준비', 'TaCZ 찾기', '모드 빌드', '게임 모드 폴더에 넣기')
    $icons = @(); $labels = @()
    for ($i = 0; $i -lt 8; $i++) {
        $row = New-Object System.Windows.Controls.Border
        $row.CornerRadius = New-Object System.Windows.CornerRadius 6
        $row.Padding = New-Object System.Windows.Thickness 8, 5, 8, 5
        $row.Margin = New-Object System.Windows.Thickness 0, 0, 0, 3
        $g = New-Object System.Windows.Controls.StackPanel
        $g.Orientation = 'Horizontal'
        $ic = New-Object System.Windows.Controls.TextBlock
        $ic.Width = 26; $ic.FontFamily = 'Segoe UI Symbol'; $ic.FontSize = 15; $ic.Text = '○'; $ic.Foreground = Brush '#3E5257'
        $lb = New-Object System.Windows.Controls.TextBlock
        $lb.Text = ('{0}. {1}' -f ($i + 1), $names[$i]); $lb.Foreground = Brush '#8FB0B0'; $lb.FontSize = 14
        [void]$g.Children.Add($ic); [void]$g.Children.Add($lb); $row.Child = $g
        [void]$ui.Steps.Children.Add($row)
        $icons += $ic; $labels += $row
    }

    # 업데이트 내역: '## 제목' 마다 카드 하나 (맨 위 = 이번 업데이트)
    $sections = New-Object System.Collections.ArrayList
    $cur = $null
    foreach ($ln in ($notes -split "`r?`n")) {
        if ($ln.StartsWith('!삭제 ') -or $ln.Trim() -eq '!내역교체') { continue }
        if ($ln.StartsWith('## ')) { $cur = [pscustomobject]@{ T = $ln.Substring(3).Trim(); B = New-Object System.Collections.ArrayList }; [void]$sections.Add($cur) }
        else {
            if ($null -eq $cur) { $cur = [pscustomobject]@{ T = '이번 업데이트'; B = New-Object System.Collections.ArrayList }; [void]$sections.Add($cur) }
            if ($ln.Trim() -ne '') { [void]$cur.B.Add($ln) }
        }
    }
    for ($k = 0; $k -lt $sections.Count; $k++) {
        $sec = $sections[$k]; $first = ($k -eq 0)
        $card = New-Object System.Windows.Controls.Border
        $card.CornerRadius = New-Object System.Windows.CornerRadius 10
        $card.Padding = New-Object System.Windows.Thickness 16, 12, 16, 12
        $card.Margin = New-Object System.Windows.Thickness 0, 0, 0, 10
        $card.BorderThickness = New-Object System.Windows.Thickness 1
        $card.Background = Brush $(if ($first) { '#0F2428' } else { '#0B1417' })
        $card.BorderBrush = Brush $(if ($first) { '#2E8A9C' } else { '#18292E' })
        $sp = New-Object System.Windows.Controls.StackPanel
        $hd = New-Object System.Windows.Controls.DockPanel
        $tag = New-Object System.Windows.Controls.Border
        $tag.CornerRadius = New-Object System.Windows.CornerRadius 8
        $tag.Padding = New-Object System.Windows.Thickness 8, 2, 8, 2
        $tag.Background = Brush $(if ($first) { '#1E5A50' } else { '#162125' })
        [System.Windows.Controls.DockPanel]::SetDock($tag, 'Right')
        $tt = New-Object System.Windows.Controls.TextBlock
        $tt.FontSize = 11.5; $tt.Foreground = Brush $(if ($first) { '#7CFFD8' } else { '#5E7F80' })
        $tt.Text = $(if ($first) { if ($stamp) { "이번 업데이트 · $stamp" } else { '이번 업데이트' } } else { '지난 업데이트' })
        $tag.Child = $tt
        $ti2 = New-Object System.Windows.Controls.TextBlock
        $ti2.Text = $sec.T; $ti2.FontSize = $(if ($first) { 18 } else { 15 }); $ti2.FontWeight = [System.Windows.FontWeights]::Bold
        $ti2.Foreground = Brush $(if ($first) { '#E9FFF9' } else { '#9FC1BE' }); $ti2.TextWrapping = 'Wrap'
        [void]$hd.Children.Add($tag); [void]$hd.Children.Add($ti2)
        [void]$sp.Children.Add($hd)
        foreach ($ln in $sec.B) {
            $tb = New-Object System.Windows.Controls.TextBlock
            $tb.TextWrapping = 'Wrap'; $tb.FontSize = $(if ($first) { 14 } else { 13 })
            $t2 = $ln.Trim()
            if ($t2.StartsWith('■') -or $t2.StartsWith('[')) {
                $tb.Text = $t2; $tb.FontWeight = [System.Windows.FontWeights]::SemiBold
                $tb.Foreground = Brush $(if ($first) { '#CFEDEA' } else { '#88A6A4' })
                $tb.Margin = New-Object System.Windows.Thickness 0, 8, 0, 0
            } else {
                $tb.Text = $t2; $tb.Foreground = Brush $(if ($first) { '#A9C9C5' } else { '#6F8C8E' })
                $tb.Margin = New-Object System.Windows.Thickness 16, 2, 0, 0
            }
            [void]$sp.Children.Add($tb)
        }
        $card.Child = $sp
        [void]$ui.NotesPanel.Children.Add($card)
    }
    if ($stamp) { $ui.StampText.Text = "업데이트 $stamp" }
    $isApplied = ($stamp -and $applied -eq $stamp)
    if ($isApplied) {
        $ui.Badge.Text = '이미 적용한 업데이트'; $ui.Badge.Foreground = Brush '#E8C25A'; $ui.BadgeBox.Background = Brush '#2A2410'
        $ui.GoBtn.Content = '다시 적용'
    } else { $ui.Badge.Text = '새 업데이트' }

    # 떠다니는 포자 (머리 배경)
    $rnd = New-Object System.Random
    $spores = @()
    for ($i = 0; $i -lt 40; $i++) {
        $e = New-Object System.Windows.Shapes.Ellipse
        $sz = 2 + $rnd.NextDouble() * 5
        $e.Width = $sz; $e.Height = $sz
        $e.Fill = Brush (@('#3DFFD2', '#35C9E0', '#7CFFB0', '#9B6BFF')[$rnd.Next(4)])
        $e.Opacity = 0.15 + $rnd.NextDouble() * 0.45
        [System.Windows.Controls.Canvas]::SetLeft($e, $rnd.NextDouble() * 1200)
        [System.Windows.Controls.Canvas]::SetTop($e, $rnd.NextDouble() * 112)
        [void]$ui.Spores.Children.Add($e)
        $spores += [pscustomobject]@{ E = $e; V = 0.15 + $rnd.NextDouble() * 0.5; P = $rnd.NextDouble() * 6.28 }
    }

    $script:sync = $null; $script:ps = $null; $script:handle = $null; $script:finished = $false; $script:t = 0.0

    function Set-Busy($busy) {
        $ui.GoBtn.IsEnabled = -not $busy; $ui.BuildBtn.IsEnabled = -not $busy; $ui.CleanBtn.IsEnabled = -not $busy
    }
    function Start-Work($mode) {
        $script:sync = New-Sync
        $script:finished = $false
        $ui.Log.Clear()
        for ($i = 0; $i -lt 8; $i++) { $icons[$i].Text = '○'; $icons[$i].Foreground = Brush '#3E5257' }
        Set-Busy $true
        $ui.Status.Foreground = Brush '#CFEDEA'
        $ui.Status.Text = $(if ($mode -eq 'update') { '업데이트하는 중... 창을 닫지 마세요' } else { '빌드하는 중... 창을 닫지 마세요' })
        $rs = [runspacefactory]::CreateRunspace(); $rs.Open()
        $script:ps = [powershell]::Create(); $script:ps.Runspace = $rs
        [void]$script:ps.AddScript($worker.ToString()).AddArgument($script:sync).AddArgument($Root).AddArgument($f).AddArgument($mode).AddArgument($stamp)
        $script:handle = $script:ps.BeginInvoke()
    }

    $timer = New-Object System.Windows.Threading.DispatcherTimer
    $timer.Interval = [TimeSpan]::FromMilliseconds(60)
    $timer.Add_Tick({
        $script:t += 0.06
        foreach ($s in $spores) {
            $y = [System.Windows.Controls.Canvas]::GetTop($s.E) - $s.V
            $x = [System.Windows.Controls.Canvas]::GetLeft($s.E) + [Math]::Sin($script:t * 1.3 + $s.P) * 0.35
            if ($y -lt -8) { $y = 116; $x = $rnd.NextDouble() * [Math]::Max(900, $ui.Head.ActualWidth) }
            [System.Windows.Controls.Canvas]::SetTop($s.E, $y); [System.Windows.Controls.Canvas]::SetLeft($s.E, $x)
        }
        $sy = $script:sync
        if ($null -eq $sy) { return }
        $line = $null; $n = 0
        $sb = New-Object System.Text.StringBuilder
        while ($n -lt 400 -and $sy.Log.TryDequeue([ref]$line)) { [void]$sb.AppendLine($line); $n++ }
        if ($sb.Length -gt 0) {
            $ui.Log.AppendText($sb.ToString())
            if ($ui.Log.Text.Length -gt 200000) { $ui.Log.Text = $ui.Log.Text.Substring($ui.Log.Text.Length - 150000) }
            $ui.Log.ScrollToEnd()
        }
        $blink = ([int]($script:t * 3)) % 2 -eq 0
        for ($i = 0; $i -lt 8; $i++) {
            switch ([int]$sy.State[$i]) {
                1 { $icons[$i].Text = '▶'; $icons[$i].Foreground = Brush $(if ($blink) { '#8AF0FF' } else { '#3A98AC' }); $labels[$i].Background = Brush '#10262B' }
                2 { $icons[$i].Text = '✔'; $icons[$i].Foreground = Brush '#7CFFB0'; $labels[$i].Background = Brush '#00000000' }
                3 { $icons[$i].Text = '✖'; $icons[$i].Foreground = Brush '#FF6B6B'; $labels[$i].Background = Brush '#2A1214' }
                4 { $icons[$i].Text = '–'; $icons[$i].Foreground = Brush '#3E5257'; $labels[$i].Background = Brush '#00000000' }
                default { }
            }
        }
        $pr = [Math]::Max(0.0, [Math]::Min(1.0, [double]$sy.Progress))
        $ui.Bar.Width = $ui.BarTrack.ActualWidth * $pr
        $ui.Pct.Text = ('{0}%' -f [int]($pr * 100))
        if (-not $script:finished -and $script:handle -and $script:handle.IsCompleted -and $sy.Log.IsEmpty) {
            $script:finished = $true
            try { $script:ps.EndInvoke($script:handle) } catch { }
            $script:ps.Runspace.Close(); $script:ps.Dispose()
            Set-Busy $false
            if ($sy.Result -eq 'ok') {
                $ui.Status.Text = '완료! 게임을 NeoForge 1.21.1 로 실행하세요 (새 월드에서 테스트)'
                $ui.Status.Foreground = Brush '#7CFFB0'
                $ui.Badge.Text = '적용·빌드 완료'; $ui.Badge.Foreground = Brush '#7CFFB0'; $ui.BadgeBox.Background = Brush '#12302B'
                $ui.GoBtn.Content = '닫기'
            } else {
                $ui.Status.Text = '실패: ' + $sy.Error
                $ui.Status.Foreground = Brush '#FF8A8A'
            }
        }
    })

    $ui.Head.Add_MouseLeftButtonDown({
        param($s, $e)
        if ($e.ClickCount -eq 2) { $win.WindowState = $(if ($win.WindowState -eq 'Maximized') { 'Normal' } else { 'Maximized' }); return }
        try { $win.DragMove() } catch { }
    })
    $ui.MinBtn.Add_Click({ $win.WindowState = 'Minimized' })
    $ui.CloseBtn.Add_Click({ $win.Close() })
    $ui.GoBtn.Add_Click({
        if ($script:finished -and $script:sync -and $script:sync.Result -eq 'ok') { $win.Close(); return }
        Start-Work 'update'
    })
    $ui.BuildBtn.Add_Click({ Start-Work 'build' })
    $ui.FolderBtn.Add_Click({ Start-Process explorer.exe $Root })
    $ui.LogBtn.Add_Click({
        $lg = Join-Path $Root 'build_log.txt'
        if (Test-Path $lg) { Start-Process notepad.exe $lg } else { [System.Windows.MessageBox]::Show('아직 빌드 로그가 없어요.', '잠식') | Out-Null }
    })
    $ui.CleanBtn.Add_Click({
        $bk = @(Get-ChildItem (Join-Path $Root 'encroach') -Directory -Filter 'src_backup_*' -ErrorAction SilentlyContinue | Sort-Object Name -Descending)
        if ($bk.Count -le 1) { [System.Windows.MessageBox]::Show('지울 백업이 없어요. (가장 최근 백업 1개는 남겨 둬요)', '잠식') | Out-Null; return }
        $old = $bk[1..($bk.Count - 1)]
        $mb = 0
        foreach ($d in $old) { $mb += (Get-ChildItem $d.FullName -Recurse -File -ErrorAction SilentlyContinue | Measure-Object Length -Sum).Sum }
        $mb = [Math]::Round($mb / 1MB)
        $r = [System.Windows.MessageBox]::Show("오래된 소스 백업 $($old.Count)개(약 $mb MB)를 지울까요?`n가장 최근 백업 1개는 남겨 둬요. 지운 백업은 되돌릴 수 없어요.", '백업 정리', 'YesNo', 'Question')
        if ($r -eq 'Yes') {
            foreach ($d in $old) { Remove-Item $d.FullName -Recurse -Force -ErrorAction SilentlyContinue }
            $ui.Log.AppendText("백업 $($old.Count)개를 지웠어요.`r`n")
        }
    })
    $win.Add_Closing({
        param($s, $e)
        if ($script:sync -and -not $script:finished) {
            $r = [System.Windows.MessageBox]::Show('아직 작업 중이에요. 닫으면 빌드가 중단돼요. 닫을까요?', '잠식', 'YesNo', 'Warning')
            if ($r -ne 'Yes') { $e.Cancel = $true; return }
            try { if ($script:sync.Proc) { & taskkill.exe /T /F /PID $script:sync.Proc.Id | Out-Null } } catch { }
            try { $script:ps.Stop() } catch { }
        }
        $timer.Stop()
    })

    $timer.Start()
    # 창이 뜨면 뒤의 검은 글자 창은 숨김
    try {
        Add-Type -Name Win -Namespace EncroachLauncher -MemberDefinition '[DllImport("kernel32.dll")] public static extern IntPtr GetConsoleWindow(); [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h, int n);'
        [void][EncroachLauncher.Win]::ShowWindow([EncroachLauncher.Win]::GetConsoleWindow(), 0)
    } catch { }
    [void]$win.ShowDialog()
}

# ───────────────────────────────────────────── 실행: 창 → 안 되면 글자 모드
$gui = $false
try { Show-Launcher; $gui = $true } catch {
    try { [void][EncroachLauncher.Win]::ShowWindow([EncroachLauncher.Win]::GetConsoleWindow(), 5) } catch { }
    Write-Host ''
    Write-Host ('창을 띄우지 못해 글자 모드로 진행해요: ' + $_.Exception.Message) -ForegroundColor Yellow
}
if ($gui) { exit 10 }
Write-Host '==================== 잠식 모드 업데이트 ====================' -ForegroundColor Cyan
if ($stamp) { Write-Host "업데이트 $stamp" -ForegroundColor DarkGray }
Write-Host $notes -ForegroundColor Gray
Write-Host ''
$s = New-Sync
$s.Console = $true
& $worker $s $Root $f 'update' $stamp
if ($s.Result -eq 'ok') { Write-Host "`n끝! 게임을 NeoForge 1.21.1 로 실행하세요." -ForegroundColor Green }
