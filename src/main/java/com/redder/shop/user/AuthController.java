package com.redder.shop.user;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    // BCrypt only works with passwords up to 72 bytes (not characters).
    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserService userService;
    
    public AuthController(UserService userService) {
    	this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult result,
                           RedirectAttributes redirect) {
        checkPasswords(form, result);
        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.register(form);
        } catch (EmailAlreadyUsedException e) {
            result.rejectValue("email", "email.taken", "An account with this email already exists.");
            return "auth/register";
        }

        redirect.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login";
    }

    private void checkPasswords(RegisterForm form, BindingResult result) {
        String password = form.getPassword();
        if (password != null && password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            result.rejectValue("password", "password.tooLong", "Password is too long.");
        }
        if (!Objects.equals(password, form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
    }
}