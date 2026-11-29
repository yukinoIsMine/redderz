package com.redder.shop.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.redder.shop.catalog.CategoryForm;
import com.redder.shop.catalog.CategoryService;
import com.redder.shop.common.DuplicateValueException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
	
	private final CategoryService categoryService;
	
	public AdminCategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new CategoryForm());
        return showPage(model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CategoryForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showPage(model);
        }
        try {
            categoryService.create(form);
        } catch (DuplicateValueException e) {
            result.rejectValue(e.getField(), "duplicate", e.getMessage());
            return showPage(model);
        }
        redirect.addFlashAttribute("success", "Category saved.");
        return "redirect:/admin/categories";
    }

    /** One page shows both the category list and the add form. */
    private String showPage(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }
}