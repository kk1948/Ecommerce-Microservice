package com.kishan.order_service.service;


import com.kishan.order_service.dto.InventoryResponse;
import com.kishan.order_service.dto.OrderLineItemsDto;
import com.kishan.order_service.dto.OrderRequest;
import com.kishan.order_service.model.Order;
import com.kishan.order_service.model.OrderLineItems;
import com.kishan.order_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service   //this class handles creation of orders inside Database
public class OrderService {

    private final OrderRepository orderRepository; // Repository for database operations on Order entities
    private final WebClient.Builder webClientBuilder; // WebClient for making HTTP requests to other microservices

    //this method takes the orderRequest which is coming from controller
    public void placeOrder(OrderRequest orderRequest){ // Method to process and place an order
        log.info("Placing order for SKU codes: {}", 
            orderRequest.getOrderLineItemsDtoList().stream()
                .map(OrderLineItemsDto::getSkuCode)
                .toList());
        
        Order order =    new Order();  // Object of type Order - Create new Order entity
        order.setOrderNumber(UUID.randomUUID().toString()); // Generate unique order number using UUID

        //mapping the orderLineItemsDto from dto class to OrderLineItems model class
        List<OrderLineItems> orderLineItems = orderRequest.getOrderLineItemsDtoList() // Get list of order line items from request
                .stream() // Convert list to stream for functional operations
                .map(this::maptoDto) // Transform each DTO to entity using maptoDto method
                .toList(); // Collect results back to list
        order.setOrderLineItemsList(orderLineItems); // Set the order line items to the order entity

        List<String> skuCodes = order.getOrderLineItemsList().stream() // Extract SKU codes from order line items
                .map(OrderLineItems::getSkuCode).toList(); // Map each order line item to its SKU code

        //call inventory Service , and place order if product is in Stock
        // Make HTTP GET request to inventory service to check stock availability

        InventoryResponse[] inventoryResponsesarray;
            inventoryResponsesarray = webClientBuilder.build().get() // Make GET request using WebClient
                    // Specify the inventory service endpoint URL and add query parameters for SKU codes. Result: Creates URL like http://inventory-service/api/inventory?skuCode=iphone-13&skuCode=iphone13-red

                    .uri("http://inventory-service/api/inventory",uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build()) // Build URI with SKU codes as query parameters
                    // Execute the HTTP request and get response
                    .retrieve() // Execute the HTTP request
                    // Convert response body to array of InventoryResponse objects
                    .bodyToMono(InventoryResponse[].class)
                    // Block execution until response is received (synchronous call)
                    .block(); // Wait for response (blocking call)
            
            log.info("Successfully received response from inventory service: {}", Arrays.toString(inventoryResponsesarray));


        boolean allproductinStock = Arrays.stream(inventoryResponsesarray).allMatch(InventoryResponse::isIsinStock); // Check if all products are in stock using stream and method reference
        
        log.info("Inventory response: {}", Arrays.toString(inventoryResponsesarray));
        log.info("All products in stock: {}", allproductinStock);

        // Check if product is available in stock
        if (allproductinStock) { // If all products are in stock
            // If in stock, save the order to database
            log.info("Saving order to database");
            orderRepository.save(order); // Persist the order to database
        }else{ // If any product is not in stock
            // If not in stock, throw exception to prevent order placement
            log.error("Product is not in stock, throwing exception");
            throw  new IllegalArgumentException("Product is not in Stock "); // Throw exception with descriptive message
        }




    }

    private OrderLineItems maptoDto(OrderLineItemsDto orderLineItemsDto) { // Method to convert DTO to entity
         OrderLineItems orderLineItems =new OrderLineItems(); // Create new OrderLineItems entity
         orderLineItems.setPrice(orderLineItemsDto.getPrice()); // Set price from DTO
         orderLineItems.setQuantity(orderLineItemsDto.getQuantity()); // Set quantity from DTO
         orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode()); // Set SKU code from DTO

         return  orderLineItems; // Return the populated entity

    }
}
