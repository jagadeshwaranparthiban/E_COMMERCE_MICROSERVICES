package com.jagadesh.productQueryService.service;

import com.jagadesh.product.grpc.v1.GetProductsByIdsRequest;
import com.jagadesh.product.grpc.v1.GetProductsByIdsResponse;
import com.jagadesh.product.grpc.v1.IsProductExistRequest;
import com.jagadesh.product.grpc.v1.IsProductExistResponse;
import com.jagadesh.product.grpc.v1.ProductQueryServiceGrpc;
import com.jagadesh.product.grpc.v1.ProductSummary;
import com.jagadesh.productQueryService.model.Product;
import com.jagadesh.productQueryService.repository.ProductRepo;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class ProductServiceGrpcService extends ProductQueryServiceGrpc.ProductQueryServiceImplBase {

    private final ProductRepo productRepo;

    @Override
    public void getProductsByIds(GetProductsByIdsRequest request,
                                  StreamObserver<GetProductsByIdsResponse> responseObserver) {
        try {
            if (request == null || request.getProductIdsCount() == 0) {
                responseObserver.onNext(GetProductsByIdsResponse.getDefaultInstance());
                responseObserver.onCompleted();
                return;
            }

            Set<Long> uniqueRequestedIds = new LinkedHashSet<>(request.getProductIdsList());

            Map<Long, Product> byId = uniqueRequestedIds.isEmpty()
                    ? Map.of()
                    : productRepo.findAllById(uniqueRequestedIds).stream()
                            .collect(Collectors.toMap(Product::getProductId, Function.identity()));

            GetProductsByIdsResponse.Builder builder = GetProductsByIdsResponse.newBuilder();

            for (Long productId : uniqueRequestedIds) {
                ProductSummary.Builder summary = ProductSummary.newBuilder()
                        .setProductId(productId)
                        .setExists(false);

                Product product = byId.get(productId);

                if (product != null) {
                    summary.setExists(true);
                    if (product.getName() != null) {
                        summary.setName(product.getName());
                    }
                    if (product.getDescription() != null) {
                        summary.setDescription(product.getDescription());
                    }
                    if (product.getCategory() != null) {
                        summary.setCategory(product.getCategory().name());
                    }
                    if (product.getPrice() != null) {
                        summary.setPriceMinorUnits(toMinorUnits(product.getPrice()));
                    }
                }
                builder.addProducts(summary.build());
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
            
        } catch (Exception ex) {
            log.error("Failed to fetch products for gRPC GetProductsByIds", ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to fetch products")
                    .withCause(ex)
                    .asRuntimeException());
        }
    }

    @Override
    public void isProductExist(IsProductExistRequest request,
                               StreamObserver<IsProductExistResponse> responseObserver) {
        try {
            long productId = request != null ? request.getProductId() : 0L;
            boolean exists = productId > 0 && productRepo.existsById(productId);

            IsProductExistResponse response = IsProductExistResponse.newBuilder()
                    .setExists(exists)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception ex) {
            log.error("Failed to check product existence for gRPC IsProductExist", ex);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to check product existence")
                    .withCause(ex)
                    .asRuntimeException());
        }
    }

    private long toMinorUnits(BigDecimal price) {
        return price.movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
