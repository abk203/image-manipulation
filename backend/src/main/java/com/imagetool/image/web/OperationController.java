package com.imagetool.image.web;

import com.imagetool.image.ops.OperationRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Lets the frontend build its controls from the server's operation list instead of hard-coding them. */
@RestController
public class OperationController {

    private final OperationRegistry registry;

    public OperationController(OperationRegistry registry) {
        this.registry = registry;
    }

    @GetMapping("/api/operations")
    public List<OperationView> list() {
        return registry.all().stream().map(OperationView::of).toList();
    }
}
