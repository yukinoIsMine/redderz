package com.redder.shop.catalog;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ProductController {

	private static final int PAGE_SIZE = 12;
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final ProductService productService;
    private final CategoryService categoryService;
    
    public ProductController(ProductService productService, CategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }

    @GetMapping("/products")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, NEWEST_FIRST);

        model.addAttribute("products", productService.search(q, categoryId, pageable));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("pageUrl", buildPageUrl(q, categoryId));
        return "product/list";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getActiveProduct(id));
        return "product/detail";
    }

    /** The shop URL with the current filters, for the page links. Example: /products?q=shirt&categoryId=2 */
    private static String buildPageUrl(String q, Long categoryId) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/products");
        if (!q.isBlank()) {
            url.queryParam("q", q.trim());
        }
        if (categoryId != null) {
            url.queryParam("categoryId", categoryId);
        }
        return url.build().encode().toUriString();
    }
}