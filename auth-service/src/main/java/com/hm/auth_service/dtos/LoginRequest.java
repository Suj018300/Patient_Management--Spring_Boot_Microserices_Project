package com.hm.auth_service.dtos;

public record LoginRequest(
        String email,
        String password
) {
}
