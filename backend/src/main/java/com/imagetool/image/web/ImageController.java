package com.imagetool.image.web;

import com.imagetool.image.model.ImageMetadata;
import com.imagetool.image.service.ImageService;
import com.imagetool.image.service.ProcessRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService images;

    public ImageController(ImageService images) {
        this.images = images;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImageMetadata upload(Authentication auth, @RequestParam("file") MultipartFile file) throws IOException {
        return images.upload(auth.getName(), file.getOriginalFilename(), file.getBytes());
    }

    @GetMapping
    public List<ImageMetadata> list(Authentication auth) {
        return images.list(auth.getName());
    }

    @GetMapping("/{id}")
    public ImageMetadata get(Authentication auth, @PathVariable String id) {
        return images.get(auth.getName(), id);
    }

    // No "produces" on the PNG endpoints, so error responses can still be returned as JSON problems.
    @GetMapping("/{id}/content")
    public ResponseEntity<byte[]> content(Authentication auth, @PathVariable String id) {
        // Stored images never change, so the browser may cache them privately.
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .body(images.content(auth.getName(), id));
    }

    @PostMapping("/{id}/preview")
    public ResponseEntity<byte[]> preview(Authentication auth, @PathVariable String id,
                                          @Valid @RequestBody ProcessRequest req) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore())
                .body(images.preview(auth.getName(), id, req));
    }

    @PostMapping("/{id}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ImageMetadata apply(Authentication auth, @PathVariable String id, @Valid @RequestBody ProcessRequest req) {
        return images.apply(auth.getName(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable String id) {
        images.delete(auth.getName(), id);
    }
}
