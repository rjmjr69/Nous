param(
    [Parameter(Mandatory = $true)][string]$DistributionUrl,
    [Parameter(Mandatory = $true)][string]$PropertiesPath,
    [Parameter(Mandatory = $true)][string]$CacheRoot,
    [Parameter(Mandatory = $true)][string]$GradleHomeName,
    [ValidateRange(30, 1800)][int]$TimeoutSeconds = 300,
    [ValidateRange(1, 1073741824)][long]$MaxDownloadBytes = 268435456
)

$ErrorActionPreference = 'Stop'

if ($DistributionUrl -notmatch '^https://services\.gradle\.org/distributions/gradle-[0-9][A-Za-z0-9.+-]*-(bin|all)\.zip$') {
    throw 'Refusing an untrusted Gradle distribution URL.'
}
if (-not (Test-Path -LiteralPath $PropertiesPath -PathType Leaf)) {
    throw 'Gradle wrapper properties file is missing.'
}
$sumLine = Get-Content -LiteralPath $PropertiesPath |
    Where-Object { $_ -match '^distributionSha256Sum=' } |
    Select-Object -First 1
if (-not $sumLine) {
    throw 'distributionSha256Sum is required.'
}
$expectedHash = ($sumLine -split '=', 2)[1].Trim().ToLowerInvariant()
if ($expectedHash -notmatch '^[0-9a-f]{64}$') {
    throw 'distributionSha256Sum must be a 64-character SHA-256 value.'
}

$CacheRoot = [System.IO.Path]::GetFullPath($CacheRoot)
New-Item -ItemType Directory -Force -Path $CacheRoot | Out-Null
$finalHome = Join-Path $CacheRoot $GradleHomeName
$finalBin = Join-Path $finalHome 'bin\gradle.bat'
$deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
$lockPath = Join-Path $CacheRoot '.gradle-bootstrap.lock'
$lockStream = $null
$stageRoot = $null
$client = $null

try {
    # Serialize competing Gradle launches so two wrappers cannot replace each
    # other's cache directories. Lock acquisition consumes the same total budget.
    while ($null -eq $lockStream) {
        try {
            $lockStream = [System.IO.File]::Open(
                $lockPath,
                [System.IO.FileMode]::OpenOrCreate,
                [System.IO.FileAccess]::ReadWrite,
                [System.IO.FileShare]::None
            )
        }
        catch [System.IO.IOException] {
            if ([DateTime]::UtcNow -ge $deadline) {
                throw 'Timed out waiting for the Windows Gradle bootstrap lock.'
            }
            Start-Sleep -Milliseconds 250
        }
    }

    # A launchable script alone is not a valid cache: a partial extraction
    # can leave gradle.bat present while the launcher JAR is missing.
    $launcherDirectory = Join-Path $finalHome 'lib'
    $launcherJar = $null
    if (Test-Path -LiteralPath $launcherDirectory -PathType Container) {
        $launcherJar = Get-ChildItem -LiteralPath $launcherDirectory -Filter 'gradle-launcher-*.jar' -File -ErrorAction SilentlyContinue |
            Select-Object -First 1
    }
    if ((Test-Path -LiteralPath $finalBin -PathType Leaf) -and $null -ne $launcherJar -and $launcherJar.Length -gt 0) {
        return
    }

    $stageRoot = Join-Path $CacheRoot ('staging-' + [Guid]::NewGuid().ToString('N'))
    $zipPath = Join-Path $stageRoot 'distribution.zip'
    $extractRoot = Join-Path $stageRoot 'extract'
    New-Item -ItemType Directory -Force -Path $stageRoot | Out-Null
    Add-Type -AssemblyName System.Net.Http
    [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.SecurityProtocolType]::Tls12
    $handler = [System.Net.Http.HttpClientHandler]::new()
    $client = [System.Net.Http.HttpClient]::new($handler)
    $client.Timeout = [TimeSpan]::FromMilliseconds(-1)
    $downloaded = $false

    # One total deadline covers both attempts, response headers, and every body read.
    for ($attempt = 1; $attempt -le 2; $attempt++) {
        $remaining = ($deadline - [DateTime]::UtcNow).TotalSeconds
        if ($remaining -le 0) {
            throw 'Gradle distribution download exceeded its total deadline.'
        }
        $cts = [System.Threading.CancellationTokenSource]::new([TimeSpan]::FromSeconds($remaining))
        $response = $null
        $inputStream = $null
        $outputStream = $null
        try {
            $response = $client.GetAsync(
                $DistributionUrl,
                [System.Net.Http.HttpCompletionOption]::ResponseHeadersRead,
                $cts.Token
            ).GetAwaiter().GetResult()
            $response.EnsureSuccessStatusCode()
            $contentLength = $response.Content.Headers.ContentLength
            if ($null -ne $contentLength -and [long]$contentLength -gt $MaxDownloadBytes) {
                throw 'Gradle distribution exceeds the configured download-size limit.'
            }

            $inputStream = $response.Content.ReadAsStreamAsync().GetAwaiter().GetResult()
            $outputStream = [System.IO.File]::Open(
                $zipPath,
                [System.IO.FileMode]::CreateNew,
                [System.IO.FileAccess]::Write,
                [System.IO.FileShare]::None
            )
            $buffer = New-Object byte[] 65536
            $downloadedBytes = 0L
            while ($true) {
                $read = $inputStream.ReadAsync($buffer, 0, $buffer.Length, $cts.Token).GetAwaiter().GetResult()
                if ($read -le 0) { break }
                $downloadedBytes += $read
                if ($downloadedBytes -gt $MaxDownloadBytes) {
                    throw 'Gradle distribution exceeded the configured download-size limit.'
                }
                $outputStream.Write($buffer, 0, $read)
            }
            $outputStream.Flush($true)
            $downloaded = $true
            break
        }
        catch {
            # Close the exclusive file handle before deleting a partial archive on Windows.
            if ($outputStream) { $outputStream.Dispose(); $outputStream = $null }
            if ($inputStream) { $inputStream.Dispose(); $inputStream = $null }
            if ($response) { $response.Dispose(); $response = $null }
            if (Test-Path -LiteralPath $zipPath) {
                Remove-Item -LiteralPath $zipPath -Force
            }
            if ($attempt -ge 2) { throw }
            $remaining = ($deadline - [DateTime]::UtcNow).TotalSeconds
            if ($remaining -le 0.5) { throw }
            Start-Sleep -Milliseconds ([Math]::Min(500, [int]($remaining * 1000)))
        }
        finally {
            if ($outputStream) { $outputStream.Dispose() }
            if ($inputStream) { $inputStream.Dispose() }
            if ($response) { $response.Dispose() }
            $cts.Dispose()
        }
    }

    if (-not $downloaded -or -not (Test-Path -LiteralPath $zipPath -PathType Leaf)) {
        throw 'Gradle distribution download did not produce a complete archive.'
    }
    # Use the .NET cryptography API directly; do not depend on optional
    # PowerShell utility modules being imported by the host runner.
    $sha256 = [System.Security.Cryptography.SHA256]::Create()
    try {
        $hashStream = [System.IO.File]::OpenRead($zipPath)
        try {
            $hashBytes = $sha256.ComputeHash($hashStream)
        }
        finally {
            $hashStream.Dispose()
        }
    }
    finally {
        $sha256.Dispose()
    }
    $actualHash = ([BitConverter]::ToString($hashBytes)).Replace('-', '').ToLowerInvariant()
    if ($actualHash -ne $expectedHash) {
        throw 'Gradle distribution SHA-256 mismatch.'
    }

    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    New-Item -ItemType Directory -Force -Path $extractRoot | Out-Null
    $archive = [System.IO.Compression.ZipFile]::OpenRead($zipPath)
    try {
        if ($archive.Entries.Count -gt 10000) {
            throw 'Gradle archive contains too many entries.'
        }
        $expandedBytes = 0L
        $seen = @{}
        foreach ($entry in $archive.Entries) {
            $entryName = $entry.FullName.Replace('\', '/')
            if ([string]::IsNullOrWhiteSpace($entryName)) { continue }
            $parts = $entryName.Split('/')
            if ($entryName.StartsWith('/') -or $entryName -match '^[A-Za-z]:' -or ($parts -contains '..')) {
                throw 'Gradle archive contains an unsafe path.'
            }
            if ($parts[0] -ne $GradleHomeName) {
                throw 'Gradle archive contains an unexpected top-level directory.'
            }
            if ($seen.ContainsKey($entryName)) {
                throw 'Gradle archive contains a duplicate path.'
            }
            $seen[$entryName] = $true
            $unixType = ($entry.ExternalAttributes -shr 16) -band 0xF000
            if ($unixType -eq 0xA000) {
                throw 'Gradle archive contains a symbolic link.'
            }
            $expandedBytes += [long]$entry.Length
            if ($expandedBytes -gt 1073741824) {
                throw 'Gradle archive exceeds the extraction size limit.'
            }
            $targetPath = [System.IO.Path]::GetFullPath((Join-Path $extractRoot $entry.FullName))
            $rootPath = [System.IO.Path]::GetFullPath($extractRoot).TrimEnd('\') + [System.IO.Path]::DirectorySeparatorChar
            if (-not $targetPath.StartsWith($rootPath, [System.StringComparison]::OrdinalIgnoreCase)) {
                throw 'Gradle archive path escapes the extraction directory.'
            }
        }
    }
    finally {
        $archive.Dispose()
    }

    [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $extractRoot)
    $stageHome = Join-Path $extractRoot $GradleHomeName
    $stageBin = Join-Path $stageHome 'bin\gradle.bat'
    $stageLauncherDirectory = Join-Path $stageHome 'lib'
    $stageLauncherJar = Get-ChildItem -LiteralPath $stageLauncherDirectory -Filter 'gradle-launcher-*.jar' -File -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if (-not (Test-Path -LiteralPath $stageBin -PathType Leaf) -or $null -eq $stageLauncherJar -or $stageLauncherJar.Length -le 0) {
        throw 'Verified Gradle archive does not contain a complete launcher (gradle.bat and launcher JAR).'
    }

    # Promote only a complete, checksum-verified extraction. Keep the previous
    # unusable cache directory until the new directory has been moved successfully.
    $backupHome = Join-Path $CacheRoot ('previous-' + [Guid]::NewGuid().ToString('N'))
    $hadPrevious = Test-Path -LiteralPath $finalHome
    if ($hadPrevious) {
        Move-Item -LiteralPath $finalHome -Destination $backupHome
    }
    try {
        Move-Item -LiteralPath $stageHome -Destination $finalHome
        if (-not (Test-Path -LiteralPath $finalBin -PathType Leaf)) {
            throw 'Gradle distribution promotion did not produce bin\gradle.bat.'
        }
        if ($hadPrevious -and (Test-Path -LiteralPath $backupHome)) {
            Remove-Item -LiteralPath $backupHome -Recurse -Force
        }
    }
    catch {
        if (Test-Path -LiteralPath $finalHome) {
            Remove-Item -LiteralPath $finalHome -Recurse -Force
        }
        if ($hadPrevious -and (Test-Path -LiteralPath $backupHome)) {
            Move-Item -LiteralPath $backupHome -Destination $finalHome
        }
        throw
    }
}
finally {
    if ($client) { $client.Dispose() }
    if ($lockStream) { $lockStream.Dispose() }
    if ($stageRoot -and (Test-Path -LiteralPath $stageRoot)) {
        Remove-Item -LiteralPath $stageRoot -Recurse -Force
    }
}
