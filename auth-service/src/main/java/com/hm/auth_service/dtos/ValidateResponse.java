package com.hm.auth_service.dtos;

import java.util.List;
import java.util.UUID;

public record ValidateResponse(UUID userId, List<String> roles) {}
