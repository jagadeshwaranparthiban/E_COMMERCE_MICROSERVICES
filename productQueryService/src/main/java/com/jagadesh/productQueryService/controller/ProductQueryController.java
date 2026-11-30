package com.jagadesh.productQueryService.controller;

import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.productQueryService.dto.ProductResponseDto;
import com.jagadesh.productQueryService.model.Product;
import com.jagadesh.productQueryService.service.ProductQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/query")
public class ProductQueryController {

    private ProductQueryService productQueryService;

    public ProductQueryController(ProductQueryService productQueryService) {
        this.productQueryService = productQueryService;
    }

    @GetMapping("/get/all")
    public ResponseEntity<List<ProductResponseDto>> getProducts(){
        return ResponseEntity.ok(productQueryService.getAllProducts());
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(@PathVariable("id") long id){
        return ResponseEntity.ok(productQueryService.getProductById(id));
    }

    @GetMapping("/get/name/{name}")
    public ResponseEntity<ProductResponseDto> getProductByName(@PathVariable("name") String name){
        return ResponseEntity.ok(productQueryService.getProductByName(name));
    }

    @GetMapping("/get/category/{category}")
    public ResponseEntity<List<ProductResponseDto>> getProductsByCategory(@PathVariable("category") ProductCategory category) {
        return ResponseEntity.ok(productQueryService.getProductsByCategory(category));
    }
}
