package com.jagadesh.cartService.dto;

import java.util.List;

public record CartResponseDto(String cartId, List<CartItemInfoDto> items) {
}
