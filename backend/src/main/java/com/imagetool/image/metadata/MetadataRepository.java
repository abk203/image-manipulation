package com.imagetool.image.metadata;

import com.imagetool.image.model.ImageMetadata;

import java.util.List;
import java.util.Optional;

/** All lookups are scoped by user, so one user can never read another's metadata. */
public interface MetadataRepository {
    void save(ImageMetadata metadata);

    Optional<ImageMetadata> find(String userId, String imageId);

    /** Newest first. */
    List<ImageMetadata> findAll(String userId);

    void delete(String userId, String imageId);
}
