package com.frenchmentor.auth;

import com.frenchmentor.user.UserRole;

public record AuthUserPrincipal(Long userId, String email, UserRole role) {
}
