[CmdletBinding()]
param(
    [string[]]$Tasks = @(":app:testDevUnitTest", ":app:assembleDev", ":app:lintDev")
)

$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
$configuration = Join-Path $env:LOCALAPPDATA "WearTAK\DevSigning\signing.clixml"
$expected = "a3ed63aa088d53fcd0b5e3f2dabeda4cf06775bbaa0b5d29e4d4a286a16d4830"
$names = @(
    "WEARTAK_DEV_KEYSTORE_FILE", "WEARTAK_DEV_STORE_PASSWORD",
    "WEARTAK_DEV_KEY_ALIAS", "WEARTAK_DEV_KEY_PASSWORD"
)
$previous = @{}
foreach ($name in $names) {
    $previous[$name] = [Environment]::GetEnvironmentVariable($name, "Process")
}
try {
    if (-not (Test-Path -LiteralPath $configuration -PathType Leaf)) {
        throw "Dedicated WearTAK Dev signing configuration is missing; existing identity must be provisioned securely."
    }
    $config = Import-Clixml -LiteralPath $configuration
    if ($config.CertificateSha256 -ne $expected -or
        -not ($config.Password -is [Security.SecureString]) -or
        -not $config.Alias -or -not (Test-Path -LiteralPath $config.Keystore -PathType Leaf)) {
        throw "Invalid dedicated WearTAK Dev signing configuration."
    }
    $credential = New-Object Management.Automation.PSCredential("dev", $config.Password)
    $env:WEARTAK_DEV_KEYSTORE_FILE = $config.Keystore
    $env:WEARTAK_DEV_STORE_PASSWORD = $credential.GetNetworkCredential().Password
    $env:WEARTAK_DEV_KEY_ALIAS = $config.Alias
    $env:WEARTAK_DEV_KEY_PASSWORD = $env:WEARTAK_DEV_STORE_PASSWORD
    Push-Location $root
    try {
        & (Join-Path $root "gradlew.bat") --no-daemon --console=plain @Tasks
        if ($LASTEXITCODE -ne 0) { throw "MOPP Dev build failed; APK is not verified for publication." }
    } finally { Pop-Location }
} finally {
    foreach ($name in $names) {
        [Environment]::SetEnvironmentVariable($name, $previous[$name], "Process")
    }
    $credential = $null
    $config = $null
}
