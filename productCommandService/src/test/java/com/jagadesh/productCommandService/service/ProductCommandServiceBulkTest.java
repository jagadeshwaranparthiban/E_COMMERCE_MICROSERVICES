package com.jagadesh.productCommandService.service;

import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.event.product.ProductCreatedEvent;
import com.jagadesh.productCommandService.dto.ProductRequestDto;
import com.jagadesh.productCommandService.dto.SuccessResponse;
import com.jagadesh.productCommandService.exception.ProductAlreadyExistsException;
import com.jagadesh.productCommandService.model.Product;
import com.jagadesh.productCommandService.repository.ProductRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductCommandServiceBulkTest {

    @Mock
    private ProductRepo productRepo;

    @Mock
    private ProductEventPublisher productEventPublisher;

    @InjectMocks
    private ProductCommandService productCommandService;

    private List<ProductRequestDto> buildProducts(int count) {
        List<ProductRequestDto> list = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            list.add(new ProductRequestDto(
                    "Product-" + i,
                    "Description " + i,
                    BigDecimal.valueOf(10.50),
                    ProductCategory.ELECTRONICS
            ));
        }
        return list;
    }

    @Test
    void addProductsBulk_succeedsWithHundredProductsAndPublishesAllEvents() {
        List<ProductRequestDto> requests = buildProducts(100);
        when(productRepo.findExistingNames(anyCollection())).thenReturn(Collections.emptySet());

        AtomicLong idGenerator = new AtomicLong(1);
        when(productRepo.saveAll(anyList())).thenAnswer(invocation -> {
            List<Product> batch = invocation.getArgument(0);
            for (Product product : batch) {
                product.setProductId(idGenerator.getAndIncrement());
            }
            return batch;
        });

        SuccessResponse response = productCommandService.addProductsBulk(requests);

        assertEquals("Successfully added 100 products", response.message());
        verify(productRepo, times(1)).findExistingNames(anyCollection());
        verify(productRepo, times(1)).saveAll(anyList());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ProductCreatedEvent>> eventCaptor = ArgumentCaptor.forClass(List.class);
        verify(productEventPublisher, times(1)).publishProductCreatedEvents(eventCaptor.capture());
        assertEquals(100, eventCaptor.getValue().size());
        assertEquals(1L, eventCaptor.getValue().get(0).getProductId());
        assertEquals(100L, eventCaptor.getValue().get(99).getProductId());
    }

    @Test
    void addProductsBulk_chunksRequestsExceedingBatchSize() {
        List<ProductRequestDto> requests = buildProducts(600);
        when(productRepo.findExistingNames(anyCollection())).thenReturn(Collections.emptySet());
        when(productRepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        SuccessResponse response = productCommandService.addProductsBulk(requests);

        assertEquals("Successfully added 600 products", response.message());
        verify(productRepo, times(2)).findExistingNames(anyCollection());
        verify(productRepo, times(2)).saveAll(anyList());
        verify(productEventPublisher, times(1)).publishProductCreatedEvents(argThat(events -> events.size() == 600));
    }

    @Test
    void addProductsBulk_defersPublishUntilAfterCommitWhenTransactionActive() {
        List<ProductRequestDto> requests = buildProducts(2);
        when(productRepo.findExistingNames(anyCollection())).thenReturn(Collections.emptySet());
        when(productRepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionSynchronizationManager.initSynchronization();
        try {
            productCommandService.addProductsBulk(requests);

            verify(productEventPublisher, never()).publishProductCreatedEvents(anyList());
            for (TransactionSynchronization synchronization : TransactionSynchronizationManager.getSynchronizations()) {
                synchronization.afterCommit();
            }
            verify(productEventPublisher, times(1)).publishProductCreatedEvents(argThat(events -> events.size() == 2));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void addProductsBulk_rejectsEmptyOrOversizedLists() {
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(null));
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(Collections.emptyList()));

        List<ProductRequestDto> oversized = Collections.nCopies(
                10_001,
                new ProductRequestDto("Product", "Description", BigDecimal.TEN, ProductCategory.ELECTRONICS)
        );
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(oversized));

        verifyNoInteractions(productRepo, productEventPublisher);
    }

    @Test
    void addProductsBulk_rejectsInvalidProductFields() {
        List<ProductRequestDto> blankName = List.of(
                new ProductRequestDto("   ", "desc", BigDecimal.TEN, ProductCategory.BOOKS)
        );
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(blankName));

        List<ProductRequestDto> negativePrice = List.of(
                new ProductRequestDto("Book", "desc", BigDecimal.valueOf(-1), ProductCategory.BOOKS)
        );
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(negativePrice));

        List<ProductRequestDto> nullCategory = List.of(
                new ProductRequestDto("Book", "desc", BigDecimal.TEN, null)
        );
        assertThrows(IllegalArgumentException.class, () -> productCommandService.addProductsBulk(nullCategory));

        verifyNoInteractions(productRepo, productEventPublisher);
    }

    @Test
    void addProductsBulk_throwsConflictOnDuplicateNameInPayload() {
        List<ProductRequestDto> duplicates = List.of(
                new ProductRequestDto("Laptop", "desc 1", BigDecimal.TEN, ProductCategory.ELECTRONICS),
                new ProductRequestDto("Laptop", "desc 2", BigDecimal.TEN, ProductCategory.ELECTRONICS)
        );

        assertThrows(ProductAlreadyExistsException.class, () -> productCommandService.addProductsBulk(duplicates));
        verifyNoInteractions(productRepo, productEventPublisher);
    }

    @Test
    void addProductsBulk_throwsConflictWhenProductAlreadyExistsInDb() {
        List<ProductRequestDto> requests = buildProducts(3);
        when(productRepo.findExistingNames(anyCollection())).thenReturn(Set.of("Product-2"));

        assertThrows(ProductAlreadyExistsException.class, () -> productCommandService.addProductsBulk(requests));
        verify(productRepo, never()).saveAll(anyList());
        verifyNoInteractions(productEventPublisher);
    }
}
