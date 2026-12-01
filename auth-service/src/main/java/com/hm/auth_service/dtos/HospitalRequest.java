package com.hm.auth_service.dtos;

import java.util.UUID;

public record HospitalRequest(String name, String address, UUID registeredByAdminId) {}
