package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest{

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void getById_returnProduct_productExists()
    {
        // Arrange
        Product sonicMania = new Product(1,
                "Sonic Mania",
                new BigDecimal("49.99"),
                1,
                "Speed platformer",
                "Adventure",
                35,
                true,
                "sonic-mania.jpg");
        when(productRepository.findById(1)).thenReturn(Optional.of(sonicMania));

        // Act
        Product foundProduct = productService.getById(1);

        // Assert
        assertEquals("Sonic Mania", foundProduct.getName());
    }
    @Test
    void search_returnAllProducts_noFiltersApplied()
    {
        // Arrange
        Product zeldaBOTW = new Product(1,
                "The Legend of Zelda: Breath of the Wild",
                new BigDecimal("59.99"),
                1,
                "Open-world adventure game for Nintendo Switch.",
                "Adventure",
                50,
                true,
                "zelda-botw.jpg");

        Product spiderMan = new Product(5,
                "Spider-Man: Miles Morales",
                new BigDecimal("49.99"),
                1,
                "Swing through New York as the new Spider-Man.",
                "Action",
                30,
                false,
                "spiderman-miles.jpg");

        int expectedCount = 2;
        when(productRepository.findAll()).thenReturn(List.of(zeldaBOTW, spiderMan));

        // Act
        List<Product> results = productService.search(null, null, null, null);

        // Assert
        assertEquals(expectedCount, results.size());
    }
}