# PowerShell script to test the User Management API

$baseUrl = "http://localhost:8080"
$adminAuth = "admin:admin123"

Write-Host "Testing User Management API..." -ForegroundColor Green

# Test 1: Register a new user
Write-Host "`n1. Testing User Registration..." -ForegroundColor Yellow
$registerData = @{
    name = "John Doe"
    email = "john.doe@example.com"
    password = "password123"
    gender = "MALE"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/register" -Method POST -Body $registerData -ContentType "application/json"
    Write-Host "✓ User registration successful" -ForegroundColor Green
    Write-Host "User ID: $($response.id), Name: $($response.name), Email: $($response.email)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ User registration failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Login with the registered user
Write-Host "`n2. Testing User Login..." -ForegroundColor Yellow
$loginData = @{
    email = "john.doe@example.com"
    password = "password123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/login" -Method POST -Body $loginData -ContentType "application/json"
    Write-Host "✓ User login successful" -ForegroundColor Green
    Write-Host "User: $($response.name), Role: $($response.role)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ User login failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Try to register duplicate user
Write-Host "`n3. Testing Duplicate Email Registration..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users/register" -Method POST -Body $registerData -ContentType "application/json"
    Write-Host "✗ Duplicate registration should have failed" -ForegroundColor Red
} catch {
    Write-Host "✓ Duplicate email registration correctly rejected" -ForegroundColor Green
}

# Test 4: Get all users (Admin only)
Write-Host "`n4. Testing Get All Users (Admin)..." -ForegroundColor Yellow
$encodedAuth = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($adminAuth))
$headers = @{
    Authorization = "Basic $encodedAuth"
}

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users" -Method GET -Headers $headers
    Write-Host "✓ Get all users successful" -ForegroundColor Green
    Write-Host "Total users: $($response.Count)" -ForegroundColor Cyan
    foreach ($user in $response) {
        Write-Host "  - $($user.name) ($($user.email)) - $($user.role)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Get all users failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Delete user (Admin only)
Write-Host "`n5. Testing Delete User (Admin)..." -ForegroundColor Yellow
try {
    Invoke-RestMethod -Uri "$baseUrl/api/users/john.doe@example.com" -Method DELETE -Headers $headers
    Write-Host "✓ User deletion successful" -ForegroundColor Green
} catch {
    Write-Host "✗ User deletion failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: Try to access admin endpoint without authentication
Write-Host "`n6. Testing Unauthorized Access..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/users" -Method GET
    Write-Host "✗ Unauthorized access should have failed" -ForegroundColor Red
} catch {
    Write-Host "✓ Unauthorized access correctly rejected" -ForegroundColor Green
}

Write-Host "`nAPI Testing Complete!" -ForegroundColor Green