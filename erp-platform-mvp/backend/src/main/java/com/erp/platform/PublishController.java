package com.erp.platform;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/publish")
public class PublishController {

    private final PublishService service;

    public PublishController(PublishService service) {
        this.service = service;
    }

    @PostMapping("/object/{id}")
    public Map<String, Object> object(@PathVariable UUID id) {
        return service.publishObject(id);
    }

    @PostMapping("/table/{id}")
    public Map<String, Object> table(@PathVariable UUID id) {
        return service.publishTable(id);
    }
}
