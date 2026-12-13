package com.imagetool.auth;

public record AuthResponse(String token, String username, long expiresInSeconds) {}
