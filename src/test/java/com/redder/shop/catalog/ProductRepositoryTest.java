package com.redder.shop.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.redder.shop.TestcontainersConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void searchFindsActiveProductsByNameAndCategory() {
        Category shirts = saveCategory("Shirts", "shirts");
        Category shoes = saveCategory("Shoes", "shoes");

        saveProduct("Cotton Shirt", shirts, true);
        saveProduct("Silk Shirt", shirts, false);          // hidden
        saveProduct("Shirt-Style Sneakers", shoes, true);  // other category
        saveProduct("Running Shoes", shoes, true);         // name doesn't match

        Page<Product> inShirts =
                productRepository.search("SHIRT", shirts.getId(), PageRequest.of(0, 12));
        assertThat(inShirts.getContent())
                .extracting(Product::getName)
                .containsExactly("Cotton Shirt");

        Page<Product> allCategories =
                productRepository.search("shirt", null, PageRequest.of(0, 12));
        assertThat(allCategories.getContent())
                .extracting(Product::getName)
                .containsExactlyInAnyOrder("Cotton Shirt", "Shirt-Style Sneakers");
    }

    private Category saveCategory(String name, String slug) {
        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        return categoryRepository.save(category);
    }

    private void saveProduct(String name, Category category, boolean active) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(new BigDecimal("25000"));
        product.setStock(10);
        product.setActive(active);
        product.setCategory(category);
        productRepository.save(product);
    }
}
