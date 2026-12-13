package com.imagetool.image.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.imagetool.common.NotFoundException;
import com.imagetool.config.AppProperties;
import com.imagetool.image.metadata.MetadataRepository;
import com.imagetool.image.model.ImageMetadata;
import com.imagetool.image.ops.Compositor;
import com.imagetool.image.ops.ImageOperation;
import com.imagetool.image.ops.OperationParams;
import com.imagetool.image.ops.OperationRegistry;
import com.imagetool.image.storage.ImageStorage;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Coordinates storage, metadata and operations. Controllers stay thin; this class owns the rules. */
@Service
public class ImageService {

    private final ImageStorage storage;
    private final MetadataRepository metadata;
    private final OperationRegistry operations;
    private final ImageCodec codec;
    private final long maxPixels;
    private final Clock clock;

    @Autowired
    public ImageService(ImageStorage storage, MetadataRepository metadata, OperationRegistry operations,
                        ImageCodec codec, AppProperties props) {
        this(storage, metadata, operations, codec, props.limits().maxPixels(), Clock.systemUTC());
    }

    ImageService(ImageStorage storage, MetadataRepository metadata, OperationRegistry operations,
                 ImageCodec codec, long maxPixels, Clock clock) {
        this.storage = storage;
        this.metadata = metadata;
        this.operations = operations;
        this.codec = codec;
        this.maxPixels = maxPixels;
        this.clock = clock;
    }

    public ImageMetadata upload(String userId, String fileName, byte[] bytes) {
        if (bytes == null || bytes.length == 0) throw new IllegalArgumentException("The file is empty");
        BufferedImage img = codec.decode(bytes);
        return store(userId, sanitize(fileName), img, null, null);
    }

    public List<ImageMetadata> list(String userId) {
        return metadata.findAll(userId);
    }

    public ImageMetadata get(String userId, String imageId) {
        return metadata.find(userId, imageId).orElseThrow(() -> new NotFoundException("Image not found"));
    }

    public byte[] content(String userId, String imageId) {
        return storage.get(get(userId, imageId).storageKey());
    }

    /** Runs an operation without saving anything; used for live previews. */
    public byte[] preview(String userId, String imageId, ProcessRequest req) {
        return codec.encode(render(userId, imageId, req));
    }

    /** Runs an operation and saves the result as a new image linked to its source. */
    public ImageMetadata apply(String userId, String imageId, ProcessRequest req) {
        ImageMetadata source = get(userId, imageId);
        BufferedImage result = render(userId, imageId, req);
        return store(userId, derivedName(source.name(), req.operation()), result, source.imageId(), req.operation());
    }

    public void delete(String userId, String imageId) {
        ImageMetadata m = get(userId, imageId);
        storage.delete(m.storageKey());
        metadata.delete(userId, imageId);
    }

    BufferedImage render(String userId, String imageId, ProcessRequest req) {
        ImageOperation op = operations.find(req.operation())
                .orElseThrow(() -> new IllegalArgumentException("Unknown operation: " + req.operation()));
        boolean masked = req.maskImageId() != null && !req.maskImageId().isBlank();
        boolean split = req.splitPercent() != null && req.splitPercent() < 100;
        if ((masked || split) && !op.preservesDimensions()) {
            throw new IllegalArgumentException(op.name() + " changes the image size, so it can't be masked or split");
        }

        BufferedImage source = load(userId, imageId);
        BufferedImage result = op.apply(source, OperationParams.of(req.params()));
        if (masked) {
            result = Compositor.mask(source, result, load(userId, req.maskImageId()));
        }
        if (split) {
            result = Compositor.split(source, result, req.splitPercent());
        }
        return result;
    }

    private BufferedImage load(String userId, String imageId) {
        return codec.decode(content(userId, imageId));
    }

    private ImageMetadata store(String userId, String name, BufferedImage img, String parentId, String operation) {
        long pixels = (long) img.getWidth() * img.getHeight();
        if (pixels > maxPixels) {
            throw new IllegalArgumentException("Images can be at most " + maxPixels / 1_000_000 + " megapixels");
        }
        byte[] png = codec.encode(img);
        String id = UUID.randomUUID().toString();
        String key = userId + "/" + id + ".png";
        storage.put(key, png, ImageCodec.CONTENT_TYPE);
        ImageMetadata m = new ImageMetadata(id, userId, name, img.getWidth(), img.getHeight(), png.length,
                key, parentId, operation, Instant.now(clock));
        metadata.save(m);
        return m;
    }

    static String sanitize(String fileName) {
        if (fileName == null || fileName.isBlank()) return "untitled.png";
        String base = fileName.replaceAll(".*[/\\\\]", "").replaceAll("[^A-Za-z0-9._ -]", "_");
        return base.length() > 100 ? base.substring(0, 100) : base;
    }

    static String derivedName(String sourceName, String operation) {
        int dot = sourceName.lastIndexOf('.');
        String stem = dot > 0 ? sourceName.substring(0, dot) : sourceName;
        return stem + "-" + operation + ".png";
    }
}
