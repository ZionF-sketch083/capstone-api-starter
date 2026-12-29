package org.yearup.repository.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;
import org.yearup.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void search_shouldReturnOnlyFeaturedProducts(){
        // Arrange
        Product product1 = new Product();
        product1.setProductId(1);
        product1.setName("Potato Please");
        product1.setPrice(new BigDecimal("19.99"));
        product1.setFeatured(true);

        Product product2 = new Product();
        product2.setProductId(2);
        product2.setName("Resident Evil Requiem");
        product2.setPrice(new BigDecimal("69.99"));
        product2.setFeatured(false);

        when(productRepository.findAll()).thenReturn(List.of(product1, product2));

        // Act
        List<Product> results = productService.search(null, null, null, null);

        // Assert
        assertEquals(1, results.size());
        assertEquals("Potato Please", results.get(0).getName());

        verify(productRepository).findByCategoryId(1);
        verify(productRepository, never()).findAll();

    }

}
