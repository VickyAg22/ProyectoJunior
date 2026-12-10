$base = "http://localhost:8080"

Write-Host "1. Quien soy, sin sesion (esperado: 401)"
try { Invoke-RestMethod "$base/api/auth/yo" } catch { [int]$_.Exception.Response.StatusCode }

Write-Host "`n2. Login CON recordarme (esperado: cookies JSESSIONID y remember-me)"
Invoke-WebRequest "$base/api/auth/login" -Method Post -UseBasicParsing `
  -Body @{ nombreUsuario = "ana"; contrasena = "Clave1!"; recordarme = "true" } -SessionVariable s | Out-Null
$s.Cookies.GetCookies($base) | Select-Object Name, Expires | Format-Table
Invoke-RestMethod "$base/api/auth/yo" -WebSession $s | ConvertTo-Json

Write-Host "`n3. Solo con la cookie remember-me (esperado: los datos de ana)"
$nueva = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$cookie = $s.Cookies.GetCookies($base) | Where-Object { $_.Name -eq "remember-me" }
if ($cookie) {
    $nueva.Cookies.Add($cookie)
    Invoke-RestMethod "$base/api/auth/yo" -WebSession $nueva | ConvertTo-Json
} else {
    Write-Host "No llego la cookie remember-me" -ForegroundColor Red
}

Write-Host "`n4. Login SIN recordarme (esperado: solo JSESSIONID)"
Invoke-WebRequest "$base/api/auth/login" -Method Post -UseBasicParsing `
  -Body @{ nombreUsuario = "ana"; contrasena = "Clave1!" } -SessionVariable s2 | Out-Null
$s2.Cookies.GetCookies($base) | Select-Object Name | Format-Table
