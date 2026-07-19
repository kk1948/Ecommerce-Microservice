package com.kishan.inventory_service.service;


import com.kishan.inventory_service.dto.InventoryResponse;
import com.kishan.inventory_service.repository.InventoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Service
@Slf4j
@RequiredArgsConstructor

public class InventoryService {


    private final InventoryRepository inventoryRepository;


    @Transactional(readOnly = true) // Ensures read-only transaction for performance optimization
    public  List<InventoryResponse> isInStock(List<String> skucode){ // Method takes list of SKU codes and returns inventory status for each
        log.info("Checking inventory for SKU codes: {}", skucode);
        
        List<InventoryResponse> responses = inventoryRepository.findBySkuCodeIn(skucode).stream() // Query DB for inventories matching the provided SKU codes and convert to stream
                .map(inventory -> { // Transform each inventory entity to InventoryResponse DTO
                    log.info("Found inventory - SKU: {}, Quantity: {}", inventory.getSkuCode(), inventory.getQuantity());
                    return InventoryResponse.builder() // Using builder pattern to create InventoryResponse object
                            .skucode(inventory.getSkuCode()) // Set the SKU code from the inventory entity
                            .isinStock(inventory.getQuantity() > 0) // Check if quantity > 0 to determine if item is in stock
                            .build(); // Build the InventoryResponse object
                }).toList(); // Collect all InventoryResponse objects into a List
        
        log.info("Inventory responses: {}", responses);
        return responses;
    }

}
