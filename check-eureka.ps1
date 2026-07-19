try {
    $response = Invoke-WebRequest -Uri "http://localhost:8761/eureka/apps" -UseBasicParsing
    Write-Host "Eureka Response:"
    Write-Host $response.Content
} catch {
    Write-Host "Error connecting to Eureka: $_"
}
