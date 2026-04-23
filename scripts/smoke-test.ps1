$H = @{ "X-Tenant"="watcheslux"; "Content-Type"="application/json" }
$login = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/login" -Method POST -Headers $H -Body (@{email="admin@watcheslux.com";password="123456"}|ConvertTo-Json)
$H["Authorization"]="Bearer $($login.token)"
Write-Host "=== create product ==="
$prod = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/products" -Method POST -Headers $H -Body (@{name="Rolex Submariner";sku="SUB-001";price=9500;stockQuantity=5;lowStockThreshold=1}|ConvertTo-Json)
$prod | ConvertTo-Json
Write-Host "=== list products ==="
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/products" -Headers $H | ConvertTo-Json
Write-Host "=== create customer ==="
$cust = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/customers" -Method POST -Headers $H -Body (@{name="John Doe";phone="+212600000000";email="john@example.com"}|ConvertTo-Json)
$cust | ConvertTo-Json
Write-Host "=== create sale ==="
$sale = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/sales" -Method POST -Headers $H -Body (@{customerId=$cust.id;items=@(@{productId=$prod.id;quantity=2})}|ConvertTo-Json -Depth 5)
$sale | ConvertTo-Json -Depth 5
Write-Host "=== invoice ==="
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/invoices/generate/$($sale.id)" -Method POST -Headers $H | ConvertTo-Json
Write-Host "=== dashboard ==="
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/dashboard/summary" -Headers $H | ConvertTo-Json
