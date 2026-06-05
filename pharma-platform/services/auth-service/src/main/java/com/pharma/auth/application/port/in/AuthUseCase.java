package com.pharma.auth.application.port.in;

import com.pharma.auth.application.dto.*;

public interface AuthUseCase {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
    UserDto validateToken(String token);
    UserDto getCurrentUser(String username);
}
