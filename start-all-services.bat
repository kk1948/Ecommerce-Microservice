@echo off
echo Starting all microservices...

echo 1. Starting Eureka Server...
start "Eureka Server" cmd /k "cd discovery-server && java -jar target\discovery-server-1.0-SNAPSHOT.jar"

timeout /t 10

echo 2. Starting Inventory Service...
start "Inventory Service" cmd /k "cd inventory-service && java -jar target\inventory-service-1.0-SNAPSHOT.jar"

timeout /t 5

echo 3. Starting Product Service...
start "Product Service" cmd /k "cd product-service && java -jar target\product-service-1.0-SNAPSHOT.jar"

timeout /t 5

echo 4. Starting Order Service...
start "Order Service" cmd /k "cd order-service && java -jar target\order-service-1.0-SNAPSHOT.jar"

echo All services started!
pause
