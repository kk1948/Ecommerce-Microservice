import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TestServices {
    public static void main(String[] args) {
        testInventoryService();
        testOrderService();
    }

    private static void testInventoryService() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8082/api/inventory?skuCode=Iphone_13"))
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            System.out.println("=== Inventory Service Test ===");
            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Response Body: " + response.body());
            System.out.println();
            
        } catch (IOException | InterruptedException e) {
            System.out.println("Inventory Service Error: " + e.getMessage());
        }
    }

    private static void testOrderService() {
        try {
            String jsonBody = "{\"orderLineItemsDtoList\":[{\"skuCode\":\"Iphone_13\",\"price\":1200.00,\"quantity\":1}]}";
            
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8081/api/order"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            System.out.println("=== Order Service Test ===");
            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Response Body: " + response.body());
            System.out.println();
            
        } catch (IOException | InterruptedException e) {
            System.out.println("Order Service Error: " + e.getMessage());
        }
    }
}
