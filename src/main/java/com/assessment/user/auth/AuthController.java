package com.assessment.user.auth;

import com.assessment.user.request.LoginRequest;
import com.assessment.user.request.RegisterRequest;
import com.assessment.user.response.CommonResponse;
import com.assessment.user.service.IAuthService;
import com.assessment.user.service.impl.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private IAuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/login")
    public ResponseEntity<CommonResponse> login(@Valid @RequestBody LoginRequest request) {
        CommonResponse response = authService.login(request);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @PostMapping("/register")
    public ResponseEntity<CommonResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        CommonResponse response = authService.register(registerRequest);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}