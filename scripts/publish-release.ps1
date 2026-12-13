param(
    [Parameter(Mandatory=$true)][string]$Version,
    [string]$Notes = "Atualização automática do aplicativo ADM."
)
$ErrorActionPreference = "Stop"
$repo = "Lucasmoney/adm-app"
$tag = if ($Version.StartsWith("v")) { $Version } else { "v$Version" }
$env:JAVA_HOME = "C:\Users\educa\AppData\Local\Android\jdk-17"
$env:ANDROID_HOME = "C:\Users\educa\AppData\Local\Android\Sdk"
$gradle = "C:\Users\educa\AppData\Local\Android\gradle-8.11.1\bin\gradle.bat"

Set-Location "d:\educa\OBSIDIAN\LIFE ENTERPRISE\ADM Labs\adm-android"

Write-Output "[1/5] Running unit tests and building signed Release APK ($tag)..."
& $gradle testDebugUnitTest assembleRelease --no-daemon
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed" }

$apkSrc = "app\build\outputs\apk\release\app-release.apk"
$apkName = "ADM-$tag.apk"
$relDir = "d:\educa\OBSIDIAN\LIFE ENTERPRISE\ADM Labs\releases"
New-Item -ItemType Directory -Force -Path $relDir | Out-Null
$apkCopy = Join-Path $relDir $apkName
Copy-Item -Force $apkSrc $apkCopy

Write-Output "[2/5] Verifying APK signature..."
& "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" verify $apkCopy
if ($LASTEXITCODE -ne 0) { throw "APK signature verify failed" }

Write-Output "[3/5] Committing and pushing code + tag $tag to GitHub..."
git add -A
git diff --cached --quiet
if ($LASTEXITCODE -ne 0) {
    git commit -m "release: ADM $tag"
}
git push -u origin main
git tag -f $tag
git push -f origin $tag

Write-Output "[4/5] Publishing GitHub Release $tag..."
$credOut = "protocol=https`nhost=github.com`n`n" | git credential fill 2>&1
$token = ($credOut | Where-Object { $_ -like "password=*" } | Select-Object -First 1) -replace "^password=", ""
$headers = @{ Authorization = "Bearer $token"; "User-Agent" = "adm-labs-cli"; Accept = "application/vnd.github+json" }

# Delete existing release for same tag if re-publishing
try {
    $old = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/tags/$tag" -Headers $headers -Method Get
    Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/$($old.id)" -Headers $headers -Method Delete | Out-Null
} catch {}

$relBody = @{ tag_name = $tag; name = "ADM $tag"; body = $Notes; draft = $false; prerelease = $false } | ConvertTo-Json -Compress
$relBytes = [System.Text.Encoding]::UTF8.GetBytes($relBody)
$created = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases" -Headers $headers -Method Post -Body $relBytes -ContentType "application/json; charset=utf-8"

Write-Output "[5/5] Uploading signed APK asset ($apkName) to GitHub Release..."
$uploadUrl = ($created.upload_url -replace '\{\?name,label\}', '') + "?name=$apkName"
$apkBytes = [System.IO.File]::ReadAllBytes($apkCopy)
$asset = Invoke-RestMethod -Uri $uploadUrl -Headers $headers -Method Post -Body $apkBytes -ContentType "application/vnd.android.package-archive"
Write-Output ("RELEASE_LIVE: " + $created.html_url)
Write-Output ("APK_DOWNLOAD: " + $asset.browser_download_url)
