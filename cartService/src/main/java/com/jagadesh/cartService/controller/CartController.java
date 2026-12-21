package com.jagadesh.cartService.controller;

import com.jagadesh.cartService.dto.CartRequestDto;
import com.jagadesh.cartService.dto.CartResponseDto;
import com.jagadesh.cartService.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/me")
    public ResponseEntity<CartResponseDto> getCart(Authentication authentication) {
        String userId = authentication.getName();
        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<CartResponseDto> addToCart(@RequestBody CartRequestDto request, Authentication authentication) {
        String userId = authentication.getName();
        return ResponseEntity.ok(cartService.addItemToCart(userId, request));
    }
}
