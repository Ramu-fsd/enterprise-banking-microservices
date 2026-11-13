$ErrorActionPreference = "Stop"

$root = Join-Path $PSScriptRoot "generated"
$caDir = Join-Path $root "ca"
New-Item -ItemType Directory -Force -Path $caDir | Out-Null

$caStore = Join-Path $caDir "ca.p12"
$caCert = Join-Path $caDir "ca.crt"
$serverStore = Join-Path $root "account-server.p12"
$clientStore = Join-Path $root "payment-client.p12"
$trustStore = Join-Path $root "truststore.p12"

# LOCAL LAB PASSWORDS ONLY. Never reuse these in production.
$caPass = "lab-ca-password"
$serverPass = "lab-server-password"
$clientPass = "lab-client-password"
$trustPass = "lab-trust-password"

function Invoke-Keytool {
    param([string[]]$Arguments)
    & keytool @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "keytool failed with exit code $LASTEXITCODE"
    }
}

# Create a local CA keypair and self-signed CA certificate.
Invoke-Keytool @(
    "-genkeypair", "-alias", "lab-ca", "-keyalg", "RSA", "-keysize", "3072",
    "-validity", "365", "-dname", "CN=Service Discovery Lab CA, OU=Learning, O=Ramu Boya",
    "-ext", "bc=ca:true", "-ext", "ku=keyCertSign,cRLSign",
    "-storetype", "PKCS12", "-keystore", $caStore,
    "-storepass", $caPass, "-keypass", $caPass
)
Invoke-Keytool @(
    "-exportcert", "-rfc", "-alias", "lab-ca", "-keystore", $caStore,
    "-storetype", "PKCS12", "-storepass", $caPass, "-file", $caCert
)

function New-SignedIdentity {
    param(
        [string]$Alias,
        [string]$Dn,
        [string]$Store,
        [string]$StorePass,
        [string]$San
    )

    $csr = Join-Path $root "$Alias.csr"
    $signed = Join-Path $root "$Alias.crt"

    Invoke-Keytool @(
        "-genkeypair", "-alias", $Alias, "-keyalg", "RSA", "-keysize", "2048",
        "-validity", "90", "-dname", $Dn,
        "-ext", "SAN=$San",
        "-storetype", "PKCS12", "-keystore", $Store,
        "-storepass", $StorePass, "-keypass", $StorePass
    )
    Invoke-Keytool @(
        "-certreq", "-alias", $Alias, "-keystore", $Store,
        "-storetype", "PKCS12", "-storepass", $StorePass,
        "-file", $csr, "-ext", "SAN=$San"
    )
    Invoke-Keytool @(
        "-gencert", "-alias", "lab-ca", "-keystore", $caStore,
        "-storetype", "PKCS12", "-storepass", $caPass,
        "-infile", $csr, "-outfile", $signed, "-rfc",
        "-validity", "90", "-ext", "KU=digitalSignature,keyEncipherment",
        "-ext", "EKU=serverAuth,clientAuth", "-ext", "SAN=$San"
    )
    Invoke-Keytool @(
        "-importcert", "-noprompt", "-alias", "lab-ca", "-file", $caCert,
        "-keystore", $Store, "-storetype", "PKCS12", "-storepass", $StorePass
    )
    Invoke-Keytool @(
        "-importcert", "-noprompt", "-alias", $Alias, "-file", $signed,
        "-keystore", $Store, "-storetype", "PKCS12", "-storepass", $StorePass
    )
    Remove-Item $csr, $signed -Force
}

New-SignedIdentity -Alias "account-server" `
    -Dn "CN=localhost, OU=Learning, O=Ramu Boya" `
    -Store $serverStore -StorePass $serverPass `
    -San "dns:localhost,ip:127.0.0.1"

New-SignedIdentity -Alias "payment-client" `
    -Dn "CN=payment-service, OU=Learning, O=Ramu Boya" `
    -Store $clientStore -StorePass $clientPass `
    -San "dns:payment-service"

Invoke-Keytool @(
    "-importcert", "-noprompt", "-alias", "lab-ca", "-file", $caCert,
    "-keystore", $trustStore, "-storetype", "PKCS12", "-storepass", $trustPass
)

Write-Host ""
Write-Host "Local mTLS certificates created under: $root"
Write-Host "These lab credentials are for development only."
