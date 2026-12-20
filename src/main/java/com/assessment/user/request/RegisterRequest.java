package com.assessment.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class RegisterRequest{

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters")
        @Pattern(regexp = "^[A-Za-z0-9._-]*$", message = "Username can contain only letters, digits, dot, underscore and hyphen")
        String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        @Size(max = 150, message = "Email is too long")
        String email;

        @NotBlank(message = "Password is required")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$", message = "Password must be 8 to 72 characters with at least one letter and one digit")
        String password;

        @NotBlank(message = "First name is required")
        @Size(max = 60, message = "First name is too long")
        String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 60, message = "Last name is too long")
        String lastName;

        String phoneNumber;

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth;

        @Size(max = 60, message = "Country is too long")
        String country;
}