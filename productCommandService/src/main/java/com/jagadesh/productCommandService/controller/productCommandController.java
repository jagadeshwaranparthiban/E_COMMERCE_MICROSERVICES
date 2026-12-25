package com.jagadesh.productCommandService.controller;

import java.util.List;

import com.jagadesh.productCommandService.dto.ProductRequestDto;
import com.jagadesh.productCommandService.dto.ProductResponseDto;
import com.jagadesh.productCommandService.dto.ProductUpdateRequestDto;
import com.jagadesh.productCommandService.dto.SuccessResponse;
import com.jagadesh.productCommandService.service.ProductCommandService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products/command")
public class productCommandController {

    private ProductCommandService productService;

    public productCommandController(ProductCommandService productService) {
        this.productService = productService;
    }

    @PostMapping("/add")
    public ResponseEntity<ProductResponseDto> addProduct(@Valid @RequestBody ProductRequestDto product){
        return ResponseEntity.ok(productService.addProduct(product));
    }

    @PostMapping("/add/bulk")
    public ResponseEntity<SuccessResponse> addProductsBulk(@RequestBody List<@Valid ProductRequestDto> products) {
        return ResponseEntity.ok(productService.addProductsBulk(products));
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable("id") long id, @Valid @RequestBody ProductUpdateRequestDto product){
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/remove/{name}")
    public ResponseEntity<String> deleteProduct(@PathVariable("name") String name){
        return ResponseEntity.ok(productService.deleteProduct(name));
    }
}
