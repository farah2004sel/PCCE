try {
    $response = Invoke-RestMethod -Uri "http://localhost:8089/api/v1/auth/login" -Method Post -Body '{"usernameOrEmail":"admin@mc.com","password":"password"}' -ContentType "application/json"
    $response | ConvertTo-Json
} catch [System.Net.WebException] {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $reader.ReadToEnd()
}
