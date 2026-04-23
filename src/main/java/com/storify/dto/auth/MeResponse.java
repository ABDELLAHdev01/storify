package com.storify.dto.auth;

public record MeResponse(Long userId, String email, String tenant, String role) {}
