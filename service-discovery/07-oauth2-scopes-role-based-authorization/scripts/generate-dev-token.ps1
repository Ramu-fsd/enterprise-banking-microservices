param(
    [string[]]$Scopes = @("customer.read", "payment.read", "payment.write"),
    [string[]]$Roles = @("PAYMENT_OPERATOR")
)

# Local learning only. Must match api-gateway/application.yml.
$secret = "local-dev-only-secret-change-this-32-bytes-minimum"

function ConvertTo-Base64Url([byte[]]$Bytes) {
    return [Convert]::ToBase64String($Bytes).TrimEnd('=').Replace('+', '-').Replace('/', '_')
}

$now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$header = @{ alg = "HS256"; typ = "JWT" } | ConvertTo-Json -Compress
$payloadObject = @{
    sub = "local-developer"
    iat = $now
    exp = $now + 900
    scope = ($Scopes -join " ")
    roles = @($Roles)
}
$payload = $payloadObject | ConvertTo-Json -Compress -Depth 5

$encodedHeader = ConvertTo-Base64Url([Text.Encoding]::UTF8.GetBytes($header))
$encodedPayload = ConvertTo-Base64Url([Text.Encoding]::UTF8.GetBytes($payload))
$unsigned = "$encodedHeader.$encodedPayload"

$keyBytes = [Text.Encoding]::UTF8.GetBytes($secret)
$hmac = [System.Security.Cryptography.HMACSHA256]::new($keyBytes)
try {
    $signature = ConvertTo-Base64Url($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($unsigned)))
}
finally {
    $hmac.Dispose()
}

Write-Output "$unsigned.$signature"
