package com.assessment.user.response;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class LoginResponse{
    public String accessToken;
    public String tokenType;
    public long expiresInSeconds;
}