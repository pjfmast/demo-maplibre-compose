# Refreshes the JavaScript files in webApp/resources that the Kotlin Toolchain (0.15.0) does not package itself:
# - the MapLibre GL JS bundle embedded in the maplibre-compose-wasm-js klib (served as ./maplibre-compose/...)
# - pbf and @mapbox/point-geometry, the transitive npm dependencies of @maplibre/vt-pbf (served as ./js-deps/...)
# Run it from the project root after changing the maplibre-compose version and building the web app once:
#   .\kotlin.bat build -m webApp -p wasmJs
#   powershell -ExecutionPolicy Bypass -File webApp\update-maplibre-js.ps1
# Afterwards check the import map in webApp/resources/index.html against build/tasks/_webApp_buildWasmJsAppWasmJsDebug.

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$resources = Join-Path $PSScriptRoot 'resources'

$version = (Select-String -Path (Join-Path $root 'libs.versions.toml') -Pattern '^maplibre-compose\s*=\s*"([^"]+)"').Matches[0].Groups[1].Value
$klibPath = "org\maplibre\compose\maplibre-compose-wasm-js\$version\maplibre-compose-wasm-js-$version.klib"
$klib = @(
    (Join-Path $env:LOCALAPPDATA "JetBrains\Kotlin\.m2.cache\$klibPath"),
    (Join-Path $root "build\toolchain-shared-cache\.m2.cache\$klibPath")
) | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $klib) { throw "maplibre-compose-wasm-js $version klib not found; build the web app first." }

$target = Join-Path $resources 'maplibre-compose\maplibre-gl'
if (Test-Path $target) { Remove-Item -Recurse -Force $target }
New-Item -ItemType Directory -Force $target | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::OpenRead($klib)
try {
    $zip.Entries |
        Where-Object { $_.FullName -like 'maplibre-gl/*' -and $_.Name -and $_.Name -notlike '*.d.ts' -and $_.Name -ne 'worker.mjs' } |
        ForEach-Object { [IO.Compression.ZipFileExtensions]::ExtractToFile($_, (Join-Path $target $_.Name), $true) }
} finally {
    $zip.Dispose()
}

$pnpm = Join-Path $root 'build\tasks\_webApp_npmInstallWasmJs\node_modules\.pnpm'
foreach ($package in @('pbf', '@mapbox/point-geometry')) {
    $folder = Get-ChildItem $pnpm -Directory | Where-Object { $_.Name -like ($package.Replace('/', '+') + '@*') } | Select-Object -First 1
    if (-not $folder) { throw "$package not found in $pnpm; build the web app first." }
    $source = Join-Path $folder.FullName "node_modules\$($package.Replace('/', '\'))"
    $destination = Join-Path $resources "js-deps\$($package.Replace('/', '\'))"
    New-Item -ItemType Directory -Force $destination | Out-Null
    Copy-Item (Join-Path $source 'index.js'), (Join-Path $source 'LICENSE') $destination -Force
}

"Updated MapLibre GL JS from maplibre-compose $version and the vt-pbf dependencies in $resources"
