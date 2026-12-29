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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Tests for getById()
    @Test
    void getById_returnProduct_productExists() {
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

    // Tests for search()
    @Test
    void search_returnAllProducts_noFiltersApplied() {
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

    @Test
    void search_returnAllProducts_aboveMinimumPrice() {
        Product zeldaBOTW = new Product(1,
                "The Legend of Zelda: Breath of the Wild", new BigDecimal("59.99"), 1,
                "Open-world adventure game for Nintendo Switch.", "Adventure", 50, true, "zelda-botw.jpg");

        Product spiderMan = new Product(5,
                "Spider-Man: Miles Morales", new BigDecimal("49.99"), 1,
                "Swing through New York as the new Spider-Man.", "Action", 30, false, "spiderman-miles.jpg");

        Product baldursGate = new Product(24, "Baldur's Gate 3", new BigDecimal("59.99"), 2,
                "Turn-based RPG based on Dungeons & Dragons.", "RPG", 75, true, "baldurs-gate-3.jpg");

        Product cyberpunk = new Product(21, "Cyberpunk 2077", new BigDecimal("29.99"), 2,
                "Futuristic open-world RPG in Night City.", "RPG", 100, false, "cyberpunk-2077.jpg");

        int expectedCount = 2;

        when(productRepository.findAll()).thenReturn(List.of(zeldaBOTW, spiderMan, baldursGate, cyberpunk));

        // Act
        List<Product> results = productService.search(null, new BigDecimal("50"), null, null);

        // Assert
        assertEquals(expectedCount, results.size(), "Only 2 games have a price going above $50.");
    }

    @Test
    void search_returnAllProducts_belowMaximumPrice() {
        Product zeldaBOTW = new Product(1,
                "The Legend of Zelda: Breath of the Wild", new BigDecimal("59.99"), 1,
                "Open-world adventure game for Nintendo Switch.", "Adventure", 50, true, "zelda-botw.jpg");

        Product spiderMan = new Product(5,
                "Spider-Man: Miles Morales", new BigDecimal("49.99"), 1,
                "Swing through New York as the new Spider-Man.", "Action", 30, false, "spiderman-miles.jpg");

        Product baldursGate = new Product(24, "Baldur's Gate 3", new BigDecimal("59.99"), 2,
                "Turn-based RPG based on Dungeons & Dragons.", "RPG", 75, true, "baldurs-gate-3.jpg");

        Product cyberpunk = new Product(21, "Cyberpunk 2077", new BigDecimal("29.99"), 2,
                "Futuristic open-world RPG in Night City.", "RPG", 100, false, "cyberpunk-2077.jpg");

        int expectedCount = 1;

        when(productRepository.findAll()).thenReturn(List.of(zeldaBOTW, spiderMan, baldursGate, cyberpunk));

        // Act
        List<Product> results = productService.search(null, null, new BigDecimal("35"), null);

        // Assert
        assertEquals(expectedCount, results.size(), "Only 1 games has a price falling beneath $35.");
    }

    @Test
    void search_returnAllProducts_fromSubCategory_withinCategory() {
        Product zeldaBOTW = new Product(1,
                "The Legend of Zelda: Breath of the Wild", new BigDecimal("59.99"), 1,
                "Open-world adventure game for Nintendo Switch.", "Adventure", 50, true, "zelda-botw.jpg");

        Product spiderMan = new Product(5,
                "Spider-Man: Miles Morales", new BigDecimal("49.99"), 1,
                "Swing through New York as the new Spider-Man.", "Action", 30, false, "spiderman-miles.jpg");

        Product baldursGate = new Product(24, "Baldur's Gate 3", new BigDecimal("59.99"), 2,
                "Turn-based RPG based on Dungeons & Dragons.", "RPG", 75, true, "baldurs-gate-3.jpg");

        Product cyberpunk = new Product(21, "Cyberpunk 2077", new BigDecimal("29.99"), 2,
                "Futuristic open-world RPG in Night City.", "RPG", 100, false, "cyberpunk-2077.jpg");

        Product minecraft = new Product(25, "Minecraft Java Edition", new BigDecimal("26.95"), 2,
                "Build and explore infinite procedural worlds.", "Simulation", 200, true, "minecraft.jpg");

        int expectedCount = 2;

        when(productRepository.findByCategoryId(2)).thenReturn(List.of(baldursGate, cyberpunk, minecraft));

        // Act
        List<Product> results = productService.search(2, null, null, "RPG");

        // Assert
        assertEquals(expectedCount, results.size(), "There are 3 games with category_id \"2\", " +
                                                             "but only 2 of the games are RPG. ");
    }

    // Tests for update()
    @Test
    void update_savesNewStock_whenStockChanges()
    {
        // Arrange
        Product beforeUpdate = new Product(63, "Sonic Mania", new BigDecimal("49.99"), 1,
                "Classic side-scrolling Sonic adventure with new zones", "Adventure", 35, true, "sonic-mania.jpg");

        Product afterUpdate = new Product(63, "Sonic Mania", new BigDecimal("49.99"), 1,
                "Classic side-scrolling Sonic adventure with new zones", "Adventure", 25, true, "sonic-mania.jpg");

        int expectedStock = 25;

        when(productRepository.findById(63)).thenReturn(Optional.of(beforeUpdate));
        when(productRepository.save(beforeUpdate)).thenReturn(beforeUpdate);

        // Act
        Product updatedProduct = productService.update(63, afterUpdate);

        // Assert
        assertEquals(expectedStock, updatedProduct.getStock(), "The new stock should be copied onto the existing product.");
    }
}