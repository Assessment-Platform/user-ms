package com.assessment.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest{
        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        public String email;
        @NotBlank(message = "Password is required")
        public String password;
}