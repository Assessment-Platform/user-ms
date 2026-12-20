package com.assessment.user.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class UserClaims {

    private final String userId;
    private final String username;
    private final String email;
    private final String role;
    private final String firstName;
    private final String lastName;
    private final List<String> permissions;
}