package com.imagetool.image.storage;

import com.imagetool.common.NotFoundException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Profile("!aws")
public class InMemoryImageStorage implements ImageStorage {

    private final Map<String, byte[]> blobs = new ConcurrentHashMap<>();

    @Override
    public void put(String key, byte[] data, String contentType) {
        blobs.put(key, data.clone());
    }

    @Override
    public byte[] get(String key) {
        byte[] data = blobs.get(key);
        if (data == null) throw new NotFoundException("Image file not found");
        return data.clone();
    }

    @Override
    public void delete(String key) {
        blobs.remove(key);
    }
}
