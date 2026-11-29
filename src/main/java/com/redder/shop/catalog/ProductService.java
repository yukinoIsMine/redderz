package com.redder.shop.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redder.shop.common.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
	}


    // ---------- Shop (customers) ----------

    public Page<Product> search(String q, Long categoryId, Pageable pageable) {
        String query = (q == null) ? "" : q.trim();
        return productRepository.search(query, categoryId, pageable);
    }

    public Product getActiveProduct(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    // ---------- Admin ----------

    public Page<Product> findAllForAdmin(Pageable pageable) {
        return productRepository.findAllWithCategory(pageable);
    }

    public ProductForm getForm(Long id) {
        return ProductForm.from(findProduct(id));
    }

    @Transactional
    public Product create(ProductForm form) {
        Product product = new Product();
        copyFormToProduct(form, product);
        return productRepository.save(product);
    }

    @Transactional
    public void update(Long id, ProductForm form) {
        Product product = findProduct(id);
        copyFormToProduct(form, product);
        // No save() needed: Hibernate sees the changes and writes them at commit.
    }

    @Transactional
    public void setActive(Long id, boolean active) {
        Product product = findProduct(id);
        product.setActive(active);
    }

    // ---------- Helpers ----------

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    private void copyFormToProduct(ProductForm form, Product product) {
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category " + form.getCategoryId() + " not found"));

        product.setName(form.getName().trim());
        product.setDescription(blankToNull(form.getDescription()));
        product.setPrice(form.getPrice());
        product.setStock(form.getStock());
        product.setImageUrl(blankToNull(form.getImageUrl()));
        product.setCategory(category);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}