package org.example.ss11_b2_javaservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void updateStock_whenAddingValidQuantity_updatesStockAndSavesProduct() {
        ProductService.Product product = new ProductService.Product("P-001", 10);
        when(productRepository.findById("P-001")).thenReturn(Optional.of(product));

        int newStock = productService.updateStock("P-001", 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void updateStock_whenSubtractingValidQuantity_updatesStockAndSavesProduct() {
        ProductService.Product product = new ProductService.Product("P-002", 10);
        when(productRepository.findById("P-002")).thenReturn(Optional.of(product));

        int newStock = productService.updateStock("P-002", -4);

        assertThat(newStock).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);
        verify(productRepository).save(product);
    }

    @Test
    void updateStock_whenSubtractingMoreThanCurrentStock_throwsExceptionAndDoesNotSave() {
        ProductService.Product product = new ProductService.Product("P-003", 3);
        when(productRepository.findById("P-003")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P-003", -4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Resulting stock would be negative");

        assertThat(product.getStockQuantity()).isEqualTo(3);
        verify(productRepository, never()).save(product);
    }

    @Test
    void updateStock_whenProductDoesNotExist_throwsExceptionAndDoesNotSave() {
        when(productRepository.findById("P-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P-404", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product not found with ID: P-404");

        verify(productRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void updateStock_afterSuccessfulUpdate_callsSaveWithUpdatedProduct() {
        ProductService.Product product = new ProductService.Product("P-005", 7);
        when(productRepository.findById("P-005")).thenReturn(Optional.of(product));

        productService.updateStock("P-005", 8);

        ArgumentCaptor<ProductService.Product> productCaptor =
                ArgumentCaptor.forClass(ProductService.Product.class);
        verify(productRepository).save(productCaptor.capture());
        assertThat(productCaptor.getValue().getId()).isEqualTo("P-005");
        assertThat(productCaptor.getValue().getStockQuantity()).isEqualTo(15);
    }
}
