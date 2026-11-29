package com.redder.shop.catalog;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.redder.shop.catalog.CategoryService;
import com.redder.shop.catalog.ProductForm;
import com.redder.shop.catalog.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

	private static final int PAGE_SIZE = 20;
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final ProductService productService;
    private final CategoryService categoryService;
    

    public AdminProductController(ProductService productService,
			CategoryService categoryService) {
		this.productService = productService;
		this.categoryService = categoryService;
	}

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, NEWEST_FIRST);
        model.addAttribute("products", productService.findAllForAdmin(pageable));
        return "admin/products";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ProductForm());
        return showForm(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ProductForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, null);           // show the form again, with errors
        }
        productService.create(form);
        redirect.addFlashAttribute("success", "Product saved.");
        return "redirect:/admin/products";          // Post/Redirect/Get
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", productService.getForm(id));
        return showForm(model, id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ProductForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showForm(model, id);
        }
        productService.update(id, form);
        redirect.addFlashAttribute("success", "Product updated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/hide")
    public String hide(@PathVariable Long id, RedirectAttributes redirect) {
        productService.setActive(id, false);
        redirect.addFlashAttribute("success", "Product hidden from the shop.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/show")
    public String show(@PathVariable Long id, RedirectAttributes redirect) {
        productService.setActive(id, true);
        redirect.addFlashAttribute("success", "Product is visible in the shop again.");
        return "redirect:/admin/products";
    }

    /** Adds what the form page needs. productId is null when adding a new product. */
    private String showForm(Model model, Long productId) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("productId", productId);
        return "admin/product-form";
    }
}