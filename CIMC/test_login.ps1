$payload = @{
    username = "validuser12"
    email = "validuser12@mc.com"
    password = "MyPassword123!"
    firstName = "Valid"
    lastName = "User"
    typePersonne = "physique"
    roleId = 2
    telephone = "12345678"
    societe = "My Society"
    nationaliteId = 12
} | ConvertTo-Json

$reg = Invoke-RestMethod -Uri "http://localhost:8089/api/v1/auth/register" -Method Post -Body $payload -ContentType "application/json" -ErrorAction SilentlyContinue

Start-Sleep -Seconds 1

$loginPayload = @{
    usernameOrEmail = "validuser12@mc.com"
    password = "MyPassword123!"
} | ConvertTo-Json

try {
    $r = Invoke-RestMethod -Uri "http://localhost:8089/api/v1/auth/login" -Method Post -Body $loginPayload -ContentType "application/json"
    $r | ConvertTo-Json
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    if ($stream) {
        $reader = New-Object System.IO.StreamReader($stream)
        $reader.ReadToEnd()
    } else {
        $_.Exception.Message
    }
}
