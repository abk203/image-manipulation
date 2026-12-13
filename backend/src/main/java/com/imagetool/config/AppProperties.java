package com.imagetool.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Aws aws, Limits limits) {

    public record Jwt(String secret, long expirationMinutes) {}

    /** endpoint is optional; set it to point at LocalStack during development. */
    public record Aws(String region, String bucket, String imagesTable, String usersTable, String endpoint) {}

    public record Limits(long maxPixels) {}
}
