package com.jagadesh.cartService.service;

import com.jagadesh.product.grpc.v1.GetProductsByIdsRequest;
import com.jagadesh.product.grpc.v1.GetProductsByIdsResponse;
import com.jagadesh.product.grpc.v1.IsProductExistRequest;
import com.jagadesh.product.grpc.v1.IsProductExistResponse;
import com.jagadesh.product.grpc.v1.ProductQueryServiceGrpc;
import com.jagadesh.product.grpc.v1.ProductSummary;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class ProductGrpcClient {

    @GrpcClient("product-query-service")
    private ProductQueryServiceGrpc.ProductQueryServiceBlockingStub stub;

    @Value("${grpc.client.product-query-service.deadline-ms:2000}")
    private long deadlineMs;

    public Map<Long, ProductSummary> getProducts(Collection<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) return Map.of();

        GetProductsByIdsRequest request = GetProductsByIdsRequest.newBuilder()
                .addAllProductIds(productIds)
                .build();

        GetProductsByIdsResponse response = stub
                .withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                .getProductsByIds(request);

        return response.getProductsList().stream()
                .collect(Collectors.toMap(
                        ProductSummary::getProductId,
                        p -> p,
                        (existing, replacement) -> existing
                ));
    }

    public boolean isProductExist(Long productId) {
        if (productId == null || productId == 0) {
            return false;
        }

        IsProductExistRequest request = IsProductExistRequest.newBuilder()
                .setProductId(productId)
                .build();

        IsProductExistResponse response = stub
                .withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                .isProductExist(request);

        return response.getExists();
    }
}
