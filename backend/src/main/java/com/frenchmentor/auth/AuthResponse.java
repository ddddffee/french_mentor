package com.frenchmentor.auth;

import com.frenchmentor.user.UserResponse;

public record AuthResponse(String token, UserResponse user) {
}
