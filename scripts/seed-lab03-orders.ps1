param(
    [string]$ProductApi = 'http://localhost:8081/api',
    [string]$OrderApi = 'http://localhost:8082/api'
)

$catalog = Invoke-RestMethod "$ProductApi/products"
$products = @($catalog | Where-Object { $_.active -and $_.quantity -ge 3 })
if ($products.Count -lt 2) { throw 'Cần ít nhất hai sản phẩm còn hàng để tạo đơn mẫu.' }
$orders = Invoke-RestMethod "$OrderApi/orders"
$existing = @($orders)
$plans = @(
    @{ Name = 'Lab03 Demo 01'; States = @() },
    @{ Name = 'Lab03 Demo 02'; States = @('CONFIRMED') },
    @{ Name = 'Lab03 Demo 03'; States = @('CONFIRMED', 'SHIPPING') },
    @{ Name = 'Lab03 Demo 04'; States = @('CONFIRMED', 'SHIPPING', 'COMPLETED') },
    @{ Name = 'Lab03 Demo 05'; States = @('CANCELLED') }
)

for ($index = 0; $index -lt $plans.Count; $index++) {
    $plan = $plans[$index]
    if ($existing | Where-Object customerName -eq $plan.Name) { continue }
    $first = $products[$index % $products.Count]
    $second = $products[($index + 1) % $products.Count]
    $body = @{
        customerName = $plan.Name
        customerPhone = '0000000000'
        shippingAddress = 'Địa chỉ thực hành Lab 03'
        items = @(
            @{ productId = $first.id; quantity = 2 },
            @{ productId = $second.id; quantity = 1 }
        )
    } | ConvertTo-Json -Depth 5
    $order = Invoke-RestMethod "$OrderApi/orders" -Method Post -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
    foreach ($state in $plan.States) {
        $statusBody = @{ status = $state } | ConvertTo-Json
        Invoke-RestMethod "$OrderApi/orders/$($order.id)/status" -Method Patch -ContentType 'application/json' -Body $statusBody | Out-Null
    }
    Write-Output "Đã tạo đơn mẫu #$($order.id) cho $($plan.Name)"
}
