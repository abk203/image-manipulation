package com.imagetool.image.storage;

/** Binary storage for encoded image files. */
public interface ImageStorage {
    void put(String key, byte[] data, String contentType);

    byte[] get(String key);

    void delete(String key);
}
