package com.redder.shop.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.redder.shop.catalog.AdminProductController;
import com.redder.shop.catalog.CategoryService;
import com.redder.shop.catalog.ProductForm;
import com.redder.shop.catalog.ProductService;
import com.redder.shop.config.SecurityConfig;

@WebMvcTest(AdminProductController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")  
class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void blankNameShowsFormAgainAndSavesNothing() throws Exception {
        mockMvc.perform(post("/admin/products")
        				.with(csrf())
                        .param("name", "   ")
                        .param("price", "25000")
                        .param("stock", "10")
                        .param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("form", "name"))
                .andExpect(model().attributeErrorCount("form", 1));

        verify(productService, never()).create(any());
    }

    @Test
    void validFormSavesAndRedirects() throws Exception {
        mockMvc.perform(post("/admin/products")
        				.with(csrf())
                        .param("name", "Cotton Shirt")
                        .param("price", "25000")
                        .param("stock", "10")
                        .param("categoryId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/products"))
                .andExpect(flash().attribute("success", "Product saved."));

        ArgumentCaptor<ProductForm> captor = ArgumentCaptor.forClass(ProductForm.class);
        verify(productService).create(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Cotton Shirt");
        assertThat(captor.getValue().getPrice()).isEqualByComparingTo("25000");
    }
}
