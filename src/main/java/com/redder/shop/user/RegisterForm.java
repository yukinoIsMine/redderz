package com.redder.shop.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
public class RegisterForm {

    @NotBlank(message = "Please enter your name.")
    @Size(max = 100, message = "Name must be 100 characters or less.")
    private String fullName;

    @NotBlank(message = "Please enter your email.")
    @Email(message = "Please enter a valid email.")
    @Size(max = 255, message = "Email must be 255 characters or less.")
    private String email;

    @NotNull
    @Size(min = 8, message = "Password must be at least 8 characters.")
    @ToString.Exclude
    private String password;

    @ToString.Exclude
    private String confirmPassword;

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}
}