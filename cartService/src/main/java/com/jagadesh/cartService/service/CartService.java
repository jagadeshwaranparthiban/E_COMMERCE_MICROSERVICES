package com.jagadesh.cartService.service;

import com.jagadesh.cartService.dto.CartItemInfoDto;
import com.jagadesh.cartService.dto.CartRequestDto;
import com.jagadesh.cartService.dto.CartResponseDto;
import com.jagadesh.cartService.model.Cart;
import com.jagadesh.cartService.model.CartItem;
import com.jagadesh.cartService.repository.CartItemRepo;
import com.jagadesh.cartService.repository.CartRepo;
import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.product.grpc.v1.ProductSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepo cartRepo;
    private final CartItemRepo cartItemRepo;
    private final ProductGrpcClient productGrpcClient;

    @Transactional(readOnly = true)
    public CartResponseDto getCartItems(String userId) {
        Optional<Cart> existingCart = cartRepo.findByUserId(userId);

        if (existingCart.isEmpty()) {
            return new CartResponseDto(null, List.of());
        }

        String cartId = existingCart.get().getId();
        List<CartItem> cartItems = cartItemRepo.findAllByCartId(cartId);

        List<CartItemInfoDto> items = fetchProductDetails(cartId, cartItems);

        return new CartResponseDto(cartId, items);
    }

    public CartResponseDto addItemToCart(String userId, CartRequestDto request) {
        Long productId = request.productId();
        List<CartItem> updatedCart = null;

        Boolean isProductExist = productGrpcClient.isProductExist(productId);
        
        if(!isProductExist) {
            return new CartResponseDto(null, List.of());
        }

        Optional<Cart> existingCart = cartRepo.findByUserId(userId);

        if(!existingCart.isEmpty()) {
            String cartId = existingCart.get().getId();
            List<CartItem> existingCartItems = cartItemRepo.findAllByCartId(cartId);
            Boolean isItemAdded = false;

            for(CartItem item: existingCartItems) {
                if(Objects.equals(productId, item.getProductId())) {
                    item.setQuantity(item.getQuantity()+request.quantity());
                    isItemAdded = true;
                    break;
                }
            }

            if(!isItemAdded) {
                existingCartItems.add(new CartItem(cartId, productId, request.quantity()));     
            }

            updatedCart = cartItemRepo.saveAll(existingCartItems);
        }else {
            String cartId = "CT-".concat(UUID.randomUUID().toString().replace("-", "").substring(10));
            cartRepo.save(new Cart(cartId, userId));

            CartItem savedCartItem = cartItemRepo.save(new CartItem(cartId, productId, request.quantity()));
            updatedCart = List.of(savedCartItem);
        }

        String cartId = existingCart.isEmpty() ? updatedCart.get(0).getCartId() : existingCart.get().getId();
        List<CartItemInfoDto> items = fetchProductDetails(cartId, updatedCart);

        return new CartResponseDto(cartId, items);
    }

    private CartItemInfoDto toItemInfoDto(
            String cartId,
            CartItem cartItem,
            Map<Long, ProductSummary> productSummaries) 
    {

        if (cartItem.getProductId() == null) {
            log.warn("Skipping cart item {} in cart {} because productId is null", cartItem.getId(), cartId);
            return null;
        }

        ProductSummary summary = productSummaries.get(cartItem.getProductId());

        if (summary == null || !summary.getExists()) {
            log.warn("Skipping product {} in cart {} because it was not found or is discontinued",
                    cartItem.getProductId(), cartId);
            return null;
        }

        return new CartItemInfoDto(
                cartItem.getProductId(),
                summary.getName(),
                summary.getDescription(),
                BigDecimal.valueOf(summary.getPriceMinorUnits(), 2),
                parseCategory(summary.getCategory()),
                cartItem.getQuantity()
        );
    }

    private ProductCategory parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        try {
            return ProductCategory.valueOf(category);
        } catch (IllegalArgumentException ex) {
            log.warn("Unknown ProductCategory received from productQueryService: {}", category);
            return null;
        }
    }

    private List<CartItemInfoDto> fetchProductDetails(String cartId, List<CartItem> cartItems) {
        if (cartItems.isEmpty()) {
            return List.of();
        }

        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, ProductSummary> productSummaries = productGrpcClient.getProducts(productIds);

        List<CartItemInfoDto> items = cartItems.stream()
                .map(item -> toItemInfoDto(cartId, item, productSummaries))
                .filter(Objects::nonNull)
                .toList();

        return items;
    }
}
