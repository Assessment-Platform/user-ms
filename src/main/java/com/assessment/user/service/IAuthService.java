package com.assessment.user.service;

import com.assessment.user.request.LoginRequest;
import com.assessment.user.request.RegisterRequest;
import com.assessment.user.response.CommonResponse;

public interface IAuthService {

     CommonResponse login(LoginRequest request);

     CommonResponse register(RegisterRequest registerRequest);
}
