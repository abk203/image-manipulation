package com.imagetool.image.service;

import com.imagetool.common.NotFoundException;
import com.imagetool.image.metadata.InMemoryMetadataRepository;
import com.imagetool.image.model.ImageMetadata;
import com.imagetool.image.ops.ImageUtils;
import com.imagetool.image.ops.OperationRegistry;
import com.imagetool.image.ops.Operations;
import com.imagetool.image.storage.InMemoryImageStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.time.Clock;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ImageServiceTest {

    private final ImageCodec codec = new ImageCodec();
    private ImageService service;

    @BeforeEach
    void setUp() {
        service = new ImageService(new InMemoryImageStorage(), new InMemoryMetadataRepository(),
                new OperationRegistry(Operations.all()), codec, 1_000_000, Clock.systemUTC());
    }

    private byte[] png(int w, int h, int argb) {
        BufferedImage img = ImageUtils.blank(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setRGB(x, y, argb);
        return codec.encode(img);
    }

    private ProcessRequest op(String name) {
        return new ProcessRequest(name, Map.of(), null, null);
    }

    @Test
    void uploadStoresMetadataAndContent() {
        ImageMetadata m = service.upload("alice", "cat.png", png(4, 3, 0xFF112233));
        assertEquals(4, m.width());
        assertEquals(3, m.height());
        assertEquals("cat.png", m.name());
        assertNull(m.parentId());
        assertEquals(0xFF112233, codec.decode(service.content("alice", m.imageId())).getRGB(0, 0));
    }

    @Test
    void uploadRejectsNonImages() {
        assertThrows(IllegalArgumentException.class, () -> service.upload("alice", "x.txt", "hello".getBytes()));
    }

    @Test
    void uploadRejectsEmptyFiles() {
        assertThrows(IllegalArgumentException.class, () -> service.upload("alice", "x.png", new byte[0]));
    }

    @Test
    void uploadRejectsHugeImages() {
        assertThrows(IllegalArgumentException.class, () -> service.upload("alice", "big.png", png(1001, 1000, 0)));
    }

    @Test
    void usersCannotSeeEachOthersImages() {
        ImageMetadata m = service.upload("alice", "a.png", png(2, 2, 0));
        assertThrows(NotFoundException.class, () -> service.get("bob", m.imageId()));
        assertThrows(NotFoundException.class, () -> service.content("bob", m.imageId()));
        assertTrue(service.list("bob").isEmpty());
    }

    @Test
    void listReturnsOnlyOwnImages() {
        service.upload("alice", "a.png", png(2, 2, 0));
        service.upload("alice", "b.png", png(2, 2, 0));
        service.upload("bob", "c.png", png(2, 2, 0));
        assertEquals(2, service.list("alice").size());
    }

    @Test
    void previewDoesNotSaveAnything() {
        ImageMetadata m = service.upload("alice", "a.png", png(2, 2, 0xFF000000));
        BufferedImage out = codec.decode(service.preview("alice", m.imageId(), op("invert")));
        assertEquals(0xFFFFFFFF, out.getRGB(0, 0));
        assertEquals(1, service.list("alice").size());
    }

    @Test
    void applySavesDerivedImageWithLineage() {
        ImageMetadata m = service.upload("alice", "photo.jpg", png(2, 2, 0xFF000000));
        ImageMetadata d = service.apply("alice", m.imageId(), op("invert"));
        assertEquals(m.imageId(), d.parentId());
        assertEquals("invert", d.operation());
        assertEquals("photo-invert.png", d.name());
        assertEquals(2, service.list("alice").size());
    }

    @Test
    void unknownOperationIsRejected() {
        ImageMetadata m = service.upload("alice", "a.png", png(2, 2, 0));
        assertThrows(IllegalArgumentException.class, () -> service.preview("alice", m.imageId(), op("melt")));
    }

    @Test
    void maskLimitsWhereOperationApplies() {
        ImageMetadata img = service.upload("alice", "a.png", png(2, 1, 0xFF000000));
        BufferedImage maskImg = ImageUtils.blank(2, 1);
        maskImg.setRGB(0, 0, 0xFF000000);
        maskImg.setRGB(1, 0, 0xFFFFFFFF);
        ImageMetadata mask = service.upload("alice", "mask.png", codec.encode(maskImg));
        BufferedImage out = codec.decode(service.preview("alice", img.imageId(),
                new ProcessRequest("invert", Map.of(), mask.imageId(), null)));
        assertEquals(0xFFFFFFFF, out.getRGB(0, 0));
        assertEquals(0xFF000000, out.getRGB(1, 0));
    }

    @Test
    void maskFromAnotherUserIsNotFound() {
        ImageMetadata img = service.upload("alice", "a.png", png(2, 2, 0));
        ImageMetadata bobsMask = service.upload("bob", "m.png", png(2, 2, 0));
        assertThrows(NotFoundException.class, () -> service.preview("alice", img.imageId(),
                new ProcessRequest("invert", Map.of(), bobsMask.imageId(), null)));
    }

    @Test
    void splitPreviewAppliesToLeftPart() {
        ImageMetadata img = service.upload("alice", "a.png", png(10, 1, 0xFF000000));
        BufferedImage out = codec.decode(service.preview("alice", img.imageId(),
                new ProcessRequest("invert", Map.of(), null, 50.0)));
        assertEquals(0xFFFFFFFF, out.getRGB(4, 0));
        assertEquals(0xFF000000, out.getRGB(5, 0));
    }

    @Test
    void sizeChangingOperationsCannotBeSplit() {
        ImageMetadata img = service.upload("alice", "a.png", png(4, 4, 0));
        assertThrows(IllegalArgumentException.class, () -> service.preview("alice", img.imageId(),
                new ProcessRequest("scale", Map.of(), null, 50.0)));
    }

    @Test
    void deleteRemovesImage() {
        ImageMetadata m = service.upload("alice", "a.png", png(2, 2, 0));
        service.delete("alice", m.imageId());
        assertThrows(NotFoundException.class, () -> service.get("alice", m.imageId()));
    }

    @Test
    void deletingAnotherUsersImageFails() {
        ImageMetadata m = service.upload("alice", "a.png", png(2, 2, 0));
        assertThrows(NotFoundException.class, () -> service.delete("bob", m.imageId()));
        assertNotNull(service.get("alice", m.imageId()));
    }

    @Test
    void fileNamesAreSanitised() {
        assertEquals("evil.png", ImageService.sanitize("../../etc/evil.png"));
        assertEquals("a_b.png", ImageService.sanitize("a<b.png"));
        assertEquals("untitled.png", ImageService.sanitize(null));
    }

    @Test
    void derivedNamesDropExtension() {
        assertEquals("cat-blur.png", ImageService.derivedName("cat.jpeg", "blur"));
        assertEquals("cat-blur.png", ImageService.derivedName("cat", "blur"));
    }
}
