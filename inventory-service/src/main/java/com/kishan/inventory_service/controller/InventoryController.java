package com.kishan.inventory_service.controller;


import com.kishan.inventory_service.dto.InventoryResponse;
import com.kishan.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {


    private final InventoryService inventoryService;

     // http://localhost:8082/api/inventory?skuCode=iphone-13&skuCode=iphone13-red


    @GetMapping()
    @ResponseStatus(HttpStatus.OK)  //get inventory status
    public List<InventoryResponse> isInStock(@RequestParam List<String>  skuCode){  // verify whether the stock is in inventory or not
           return inventoryService.isInStock(skuCode);
    }
    //current inventory Service database has no data to test
    //so we can create bean  inventory service in main application file
}
