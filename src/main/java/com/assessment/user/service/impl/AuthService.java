package com.assessment.user.service.impl;

import com.assessment.user.auth.TokenService;
import com.assessment.user.entity.User;
import com.assessment.user.enumaration.AccountStatus;
import com.assessment.user.enumaration.ResponseStatus;
import com.assessment.user.enumaration.UserRole;
import com.assessment.user.exception.CustomException;
import com.assessment.user.request.LoginRequest;
import com.assessment.user.request.RegisterRequest;
import com.assessment.user.response.CommonResponse;
import com.assessment.user.model.UserClaims;
import com.assessment.user.repository.UserRepository;
import com.assessment.user.response.LoginResponse;
import com.assessment.user.response.RegisterResponse;
import com.assessment.user.service.IAuthService;
import com.assessment.user.service.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService implements IAuthService {

    private  TokenService tokenService;
    private  UserRepository userRepository;
    private  PasswordEncoder passwordEncoder;
    private  RolePermissionService rolePermissionService;

    public AuthService(TokenService tokenService,UserRepository userRepository,PasswordEncoder passwordEncoder,RolePermissionService rolePermissionService){
        this.tokenService=tokenService;
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.rolePermissionService=rolePermissionService;
    }

    public CommonResponse login(LoginRequest request){
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null || user.getAccountStatus() != AccountStatus.ACTIVE || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        List<String> permissions = rolePermissionService.permissionCodesFor(user.getUserRole());

        UserClaims claims = UserClaims.builder()
                .userId(user.getUserID())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getUserRole().name())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .permissions(permissions)
                .build();

        String token = tokenService.createAccessToken(claims);

        CommonResponse response = new CommonResponse();
        response.setStatus(ResponseStatus.SUCCESS);
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Login successful");
        response.setData(new LoginResponse(token, "Bearer", tokenService.accessTokenSeconds()));
        return response;
    }

    public CommonResponse register(RegisterRequest registerRequest) {
            String email = normalizeEmail(registerRequest.getEmail());
            String username = registerRequest.getUsername().trim();

            if (userRepository.existsByEmail(email)) {
                throw new CustomException(HttpStatus.CONFLICT, "Email is already registered");
            }
            if (userRepository.existsByUsername(username)) {
                throw new CustomException(HttpStatus.CONFLICT, "Username is already taken");
            }

            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
            user.setFirstName(registerRequest.getFirstName().trim());
            user.setLastName(registerRequest.getLastName().trim());
            user.setPhoneNumber(registerRequest.getPhoneNumber());
            user.setDateOfBirth(registerRequest.getDateOfBirth());
            user.setCountry(registerRequest.getCountry());

            user.setUserRole(UserRole.STUDENT);
            user.setAccountStatus(AccountStatus.ACTIVE);

            try {
                user = userRepository.save(user);
            } catch (DataIntegrityViolationException e) {
                throw new CustomException(HttpStatus.CONFLICT, "Email or username is already registered");
            }

            CommonResponse response = new CommonResponse();
            response.setStatus(ResponseStatus.SUCCESS);
            response.setStatusCode(HttpStatus.CREATED.value());
            response.setMessage("Registration successful");
            response.setData(new RegisterResponse(user.getUserID(), user.getUsername(), user.getEmail(), user.getUserRole().name()));
            return response;
    }

    // "sample@KCE.edu " and "sample@kce.edu" are the same person
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}