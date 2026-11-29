package com.redder.shop.catalog;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** What the admin types into the add/edit product form. Not an entity. */
@Data
public class ProductForm {

    @NotBlank(message = "Name is required")
    @Size(max = 200, message = "Name must be 200 characters or less")
    private String name;

    @Size(max = 5000, message = "Description must be 5000 characters or less")
    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be more than 0")
    @Digits(integer = 10, fraction = 2, message = "Price is too large or has more than 2 decimals")
    private BigDecimal price;

    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock can't be negative")
    private Integer stock;

    @Size(max = 500, message = "Image link must be 500 characters or less")
    @Pattern(regexp = "^(https?://.*)?$", message = "Image link must start with http:// or https://")
    private String imageUrl;

    @NotNull(message = "Choose a category")
    private Long categoryId;

    /** Fills the form from an existing product, for the edit page. */
    public static ProductForm from(Product product) {
        ProductForm form = new ProductForm();
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setPrice(product.getPrice());
        form.setStock(product.getStock());
        form.setImageUrl(product.getImageUrl());
        form.setCategoryId(product.getCategory().getId());
        return form;
    }

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStock() {
		return stock;
	}

	public void setStock(Integer stock) {
		this.stock = stock;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}
}
