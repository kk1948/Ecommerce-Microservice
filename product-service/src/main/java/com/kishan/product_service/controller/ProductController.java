package com.kishan.product_service.controller;


import com.kishan.product_service.dto.ProductRequest;
import com.kishan.product_service.dto.ProductResponse;
import com.kishan.product_service.model.Product;
import com.kishan.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {


    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createProduct(@RequestBody ProductRequest productRequest){
     //calling ProductService inside createProduct method
        productService.createProduct(productRequest);
    }



    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProduct(){
       return productService.getAllProducts();
    }

}
