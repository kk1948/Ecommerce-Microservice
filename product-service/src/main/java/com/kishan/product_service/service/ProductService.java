package com.kishan.product_service.service;


import com.kishan.product_service.dto.ProductRequest;
import com.kishan.product_service.dto.ProductResponse;
import com.kishan.product_service.model.Product;
import com.kishan.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor // this will create constructor
@Slf4j
public class ProductService {


    private final ProductRepository productRepository;



    public void createProduct(ProductRequest productRequest){
        Product product = Product.builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .build();

        productRepository.save(product);
        log.info("Product {}is saved ", product.getId());
                
    }


    //return a list of Products Responses Objects
    public List<ProductResponse> getAllProducts() {
        List<Product> products = productRepository.findAll();

        //map Product class to ProductResponse class
        return products.stream().map(this::mapToProductTResponse).toList();
    }

    private ProductResponse mapToProductTResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();
    }
}
