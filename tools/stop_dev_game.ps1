# 只关 ./gradlew runClient / runServer 开出来的开发版游戏，不碰用户自己用启动器（PCL）开的游戏。
# 坑：正式的 Fabric 游戏主类也是 KnotClient，按 Knot 筛会把用户在玩的游戏一起关掉（用户报）。
# 开发版独有：命令行里有 devlaunchinjector 或 -Dfabric.development=true，且带本工作区路径。
#   powershell -File tools/stop_dev_game.ps1
# 作者：mryt233
[CmdletBinding(DefaultParameterSetName = 'Legacy')]
param(
    [Parameter(Mandatory, ParameterSetName = 'Isolated')][ValidateRange(1, 2147483647)][int]$GamePid,
    [Parameter(Mandatory, ParameterSetName = 'Isolated')][string]$RunDir,
    [Parameter(Mandatory, ParameterSetName = 'Isolated')][ValidatePattern('^[a-f0-9]{32}$')][string]$RunToken
)

# mryt233 改：隔离验收只向本轮独占客户端发送正常退出请求；不使用下面的旧版全局扫描。
if ($PSCmdlet.ParameterSetName -eq 'Isolated') {
    $ErrorActionPreference = 'Stop'
    $root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\build\reviews')).TrimEnd('\') + '\'
    $dir = (Resolve-Path -LiteralPath $RunDir).ProviderPath
    if (!$dir.StartsWith($root, [StringComparison]::OrdinalIgnoreCase) -or
        (Split-Path -Leaf $dir) -ne 'run') { throw '不是本工程隔离运行目录' }
    $evidence = Split-Path -Parent $dir
    $guard = Join-Path $evidence 'guard'
    $statusPath = Join-Path $guard 'bgclient-status.json'
    $owner = Get-Content -Raw -LiteralPath $statusPath | ConvertFrom-Json
    $taskPid = [int](Get-Content -Raw -LiteralPath (Join-Path $evidence 'gradle-pid.txt'))
    if ($owner.pid -ne $GamePid) { throw '运行目录的守护记录不属于此进程' }
    $instance = Get-CimInstance Win32_Process -Filter "ProcessId = $GamePid"
    if (!$instance) { '本轮客户端已经退出'; exit 0 }
    $tokenPattern = '(?:^|\s|\")-Dhotpot.rackTestRunToken=' + [Regex]::Escape($RunToken) + '(?=$|\s|\")'
    $guardPattern = [Regex]::Escape("-Dhotpot.bgclient.dir=$guard")
    if ($instance.Name -notmatch '^javaw?\.exe$' -or $instance.ParentProcessId -ne $taskPid -or
        $instance.CommandLine -notmatch $tokenPattern -or $instance.CommandLine -notmatch $guardPattern -or
        $instance.CommandLine -notmatch '(?:devlaunchinjector|fabric\.development=true|moddev)') {
        throw '启动标记与本轮隔离客户端不符，未发送退出请求'
    }
    if ($instance.CreationDate -gt (Get-Item -LiteralPath $statusPath).LastWriteTime.AddSeconds(1)) {
        throw '进程晚于守护记录创建，未发送退出请求'
    }
    $request = Join-Path $dir 'hotpot-probe-request.json'
    $temp = Join-Path $dir "stop-$RunToken.tmp"
    $json = @{id = "stop_$RunToken"; action = 'stop'; extra = @()} | ConvertTo-Json -Compress
    [IO.File]::WriteAllText($temp, $json)
    if ([IO.File]::Exists($request)) { [IO.File]::Replace($temp, $request, "$temp.previous") }
    else { [IO.File]::Move($temp, $request) }
    Wait-Process -Id $GamePid -Timeout 40 -ErrorAction Stop
    "本轮开发客户端 $GamePid 已退出"
    exit 0
}

$procs = Get-CimInstance Win32_Process -Filter "Name like 'java%'" | Where-Object {
    $c = $_.CommandLine
    $c -and ($c -match 'devlaunchinjector' -or $c -match 'fabric\.development=true') -and $c -match 'MC mod dev'
}
if (-not $procs) { "没有开发版游戏在运行"; exit 0 }
foreach ($p in $procs) {
    Stop-Process -Id $p.ProcessId -Force
    "已关闭开发版游戏 $($p.ProcessId)"
}
