package com.imagetool.image.ops;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Looks up operations by name. Order of registration is preserved for the UI. */
public final class OperationRegistry {

    private final Map<String, ImageOperation> byName = new LinkedHashMap<>();

    public OperationRegistry(List<ImageOperation> operations) {
        for (ImageOperation op : operations) {
            if (byName.putIfAbsent(op.name(), op) != null) {
                throw new IllegalArgumentException("Duplicate operation name: " + op.name());
            }
        }
    }

    public Optional<ImageOperation> find(String name) {
        return Optional.ofNullable(byName.get(name));
    }

    public Collection<ImageOperation> all() {
        return Collections.unmodifiableCollection(byName.values());
    }
}
