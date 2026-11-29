package com.redder.shop.catalog;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redder.shop.common.DuplicateValueException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

	private final CategoryRepository categoryRepository;
	
	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public Category create(CategoryForm form) {
        String name = form.getName().trim();
        String slug = form.getSlug().trim();

        if (categoryRepository.existsByName(name)) {
            throw new DuplicateValueException("name", "A category with this name already exists");
        }
        if (categoryRepository.existsBySlug(slug)) {
            throw new DuplicateValueException("slug", "This slug is already used");
        }

        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        return categoryRepository.save(category);
    }
}
