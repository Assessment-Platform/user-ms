package com.assessment.user.service;


import com.assessment.user.enumaration.Permission;
import com.assessment.user.enumaration.UserRole;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.assessment.user.enumaration.Permission.*;

@Service
public class RolePermissionService {

    // In memory for now. When permission CRUD is built, only this class changes.
    private static final Map<UserRole, Set<Permission>> ROLE_PERMISSIONS = new EnumMap<>(UserRole.class);

    static {
        // ADMIN: everything except ATTEMPT_EXAM
        ROLE_PERMISSIONS.put(UserRole.ADMIN, EnumSet.complementOf(EnumSet.of(ATTEMPT_EXAM)));

        ROLE_PERMISSIONS.put(UserRole.FACULTY, EnumSet.of(
                VIEW_USERS, VIEW_COURSES, ENROLL_STUDENTS, VIEW_OWN_PROFILE, UPDATE_OWN_PROFILE,
                CREATE_QUESTION, UPDATE_QUESTION, DELETE_QUESTION, VIEW_QUESTION, IMPORT_QUESTIONS,
                CREATE_EXAM, UPDATE_EXAM, DELETE_EXAM, PUBLISH_EXAM, VIEW_EXAM,
                VIEW_OWN_ATTEMPTS, VIEW_ATTEMPTS,
                OVERRIDE_GRADE, VIEW_ALL_RESULTS, VIEW_LEADERBOARD,
                VIEW_OWN_NOTIFICATIONS));

        ROLE_PERMISSIONS.put(UserRole.STUDENT, EnumSet.of(
                VIEW_COURSES, VIEW_OWN_PROFILE, UPDATE_OWN_PROFILE,
                VIEW_EXAM, ATTEMPT_EXAM, VIEW_OWN_ATTEMPTS,
                VIEW_OWN_RESULT, VIEW_LEADERBOARD,
                VIEW_OWN_NOTIFICATIONS));
    }

    public List<String> permissionCodesFor(UserRole role) {
        return ROLE_PERMISSIONS.getOrDefault(role, Set.of()).stream()
                .map(Permission::name)
                .sorted()
                .toList();
    }
}