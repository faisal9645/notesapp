param(
    [string]$OutputPath = "upload-keystore.jks",
    [string]$Alias = "notes_upload",
    [int]$ValidityDays = 10000
)

Write-Host "Generating RSA 4096-bit upload keystore at $OutputPath..." -ForegroundColor Cyan
Write-Host "Store this file and its passwords in a secure offline backup (required for Play App Signing)." -ForegroundColor Yellow

keytool -genkeypair `
    -v `
    -storetype JKS `
    -keyalg RSA `
    -keysize 4096 `
    -validity $ValidityDays `
    -keystore $OutputPath `
    -alias $Alias

if ($LASTEXITCODE -ne 0) {
    Write-Error "Keystore generation failed."
    exit $LASTEXITCODE
}

Write-Host "`nSHA-1 / SHA-256 Fingerprints (register these in Firebase Console -> Project Settings -> Android app):" -ForegroundColor Green
keytool -list -v -keystore $OutputPath -alias $Alias | Select-String -Pattern "SHA1:|SHA256:"
