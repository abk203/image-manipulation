package com.imagetool.auth;

import java.time.Instant;

public record UserAccount(String username, String passwordHash, Instant createdAt) {}
