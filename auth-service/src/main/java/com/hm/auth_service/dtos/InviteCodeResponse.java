package com.hm.auth_service.dtos;

import java.time.Instant;

public record InviteCodeResponse(String code, Instant expiresAt) {}
