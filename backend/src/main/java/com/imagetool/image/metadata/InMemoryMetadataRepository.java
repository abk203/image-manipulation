package com.imagetool.image.metadata;

import com.imagetool.image.model.ImageMetadata;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("!aws")
public class InMemoryMetadataRepository implements MetadataRepository {

    private final Map<String, Map<String, ImageMetadata>> byUser = new ConcurrentHashMap<>();

    @Override
    public void save(ImageMetadata m) {
        byUser.computeIfAbsent(m.userId(), k -> new ConcurrentHashMap<>()).put(m.imageId(), m);
    }

    @Override
    public Optional<ImageMetadata> find(String userId, String imageId) {
        return Optional.ofNullable(byUser.getOrDefault(userId, Map.of()).get(imageId));
    }

    @Override
    public List<ImageMetadata> findAll(String userId) {
        return byUser.getOrDefault(userId, Map.of()).values().stream()
                .sorted(Comparator.comparing(ImageMetadata::createdAt).reversed())
                .toList();
    }

    @Override
    public void delete(String userId, String imageId) {
        byUser.getOrDefault(userId, Map.of()).remove(imageId);
    }
}
