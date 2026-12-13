package com.imagetool.image.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

/**
 * Metadata for a stored image. Derived images record the image they came from (parentId) and the
 * operation that produced them, giving each image a simple edit history.
 */
public record ImageMetadata(
        String imageId,
        String userId,
        String name,
        int width,
        int height,
        long sizeBytes,
        @JsonIgnore String storageKey,
        String parentId,
        String operation,
        Instant createdAt) {}
