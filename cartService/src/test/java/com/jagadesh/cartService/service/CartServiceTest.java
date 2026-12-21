package com.jagadesh.cartService.service;

import com.jagadesh.cartService.dto.CartItemInfoDto;
import com.jagadesh.cartService.dto.CartResponseDto;
import com.jagadesh.cartService.model.Cart;
import com.jagadesh.cartService.model.CartItem;
import com.jagadesh.cartService.repository.CartItemRepo;
import com.jagadesh.cartService.repository.CartRepo;
import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.product.grpc.v1.ProductSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepo cartRepo;

    @Mock
    private CartItemRepo cartItemRepo;

    @Mock
    private ProductGrpcClient productGrpcClient;

    @InjectMocks
    private CartService cartService;

    @Test
    void getCartItems_returnsEmptyWhenCartMissing() {
        when(cartRepo.findByUserId("user-1")).thenReturn(Optional.empty());

        CartResponseDto response = cartService.getCartItems("user-1");

        assertNull(response.cartId());
        assertTrue(response.items().isEmpty());
        verifyNoInteractions(cartItemRepo, productGrpcClient);
    }

    @Test
    void getCartItems_skipsGrpcWhenCartHasNoItems() {
        Cart cart = new Cart("cart-1", "user-1", Instant.now(), Instant.now());
        when(cartRepo.findByUserId("user-1")).thenReturn(Optional.of(cart));
        when(cartItemRepo.findAllByCartId("cart-1")).thenReturn(List.of());

        CartResponseDto response = cartService.getCartItems("user-1");

        assertEquals("cart-1", response.cartId());
        assertTrue(response.items().isEmpty());
        verifyNoInteractions(productGrpcClient);
    }

    @Test
    void getCartItems_enrichesItemsWithProductDetailsAndSkipsMissing() {
        Cart cart = new Cart("cart-1", "user-1", Instant.now(), Instant.now());
        List<CartItem> cartItems = List.of(
                new CartItem(1L, "cart-1", 101L, 2),
                new CartItem(2L, "cart-1", 102L, 1),
                new CartItem(3L, "cart-1", 103L, 4),
                new CartItem(4L, "cart-1", 101L, 1)
        );
        ProductSummary phone = ProductSummary.newBuilder()
                .setProductId(101L)
                .setName("OnePlus 11R 5G")
                .setDescription("Flagship smartphone")
                .setCategory(ProductCategory.ELECTRONICS.name())
                .setPriceMinorUnits(2499950L)
                .setExists(true)
                .build();
        ProductSummary discontinued = ProductSummary.newBuilder()
                .setProductId(102L)
                .setExists(false)
                .build();

        when(cartRepo.findByUserId("user-1")).thenReturn(Optional.of(cart));
        when(cartItemRepo.findAllByCartId("cart-1")).thenReturn(cartItems);
        when(productGrpcClient.getProducts(List.of(101L, 102L, 103L)))
                .thenReturn(Map.of(101L, phone, 102L, discontinued));

        CartResponseDto response = cartService.getCartItems("user-1");

        assertEquals("cart-1", response.cartId());
        assertEquals(2, response.items().size());

        CartItemInfoDto first = response.items().get(0);
        assertEquals(101L, first.productId());
        assertEquals("OnePlus 11R 5G", first.name());
        assertEquals("Flagship smartphone", first.description());
        assertEquals(new BigDecimal("24999.50"), first.price());
        assertEquals(ProductCategory.ELECTRONICS, first.category());
        assertEquals(2, first.quantity());

        assertEquals(1, response.items().get(1).quantity());
        verify(productGrpcClient).getProducts(List.of(101L, 102L, 103L));
    }

    @Test
    void getCartItems_setsCategoryNullWhenUnknownCategoryReturned() {
        Cart cart = new Cart("cart-1", "user-1", Instant.now(), Instant.now());
        List<CartItem> cartItems = List.of(new CartItem(1L, "cart-1", 201L, 1));
        ProductSummary item = ProductSummary.newBuilder()
                .setProductId(201L)
                .setName("Mystery Item")
                .setDescription("Unknown category item")
                .setCategory("FUTURE_CATEGORY")
                .setPriceMinorUnits(1999L)
                .setExists(true)
                .build();

        when(cartRepo.findByUserId("user-1")).thenReturn(Optional.of(cart));
        when(cartItemRepo.findAllByCartId("cart-1")).thenReturn(cartItems);
        when(productGrpcClient.getProducts(List.of(201L))).thenReturn(Map.of(201L, item));

        CartResponseDto response = cartService.getCartItems("user-1");

        assertEquals(1, response.items().size());
        assertNull(response.items().get(0).category());
        assertEquals(new BigDecimal("19.99"), response.items().get(0).price());
    }
}
