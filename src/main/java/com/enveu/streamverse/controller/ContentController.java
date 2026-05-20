package com.enveu.streamverse.controller;

import com.enveu.streamverse.dto.ApiResponse;
import com.enveu.streamverse.dto.ContentRequest;
import com.enveu.streamverse.dto.ContentResponse;
import com.enveu.streamverse.dto.PagedResponse;
import com.enveu.streamverse.dto.StreamUrlResponse;
import com.enveu.streamverse.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/content")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ContentResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        PagedResponse<ContentResponse> pageResponse = contentService.list(search, category, status, type, page, size, sort);
        return ResponseEntity.ok(new ApiResponse<>(true, pageResponse, null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContentResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(new ApiResponse<>(true, contentService.getById(id), null));
    }

    @GetMapping("/{id}/stream-url")
    public ResponseEntity<ApiResponse<StreamUrlResponse>> streamUrl(@PathVariable String id) {
        StreamUrlResponse response = contentService.generateStreamUrl(id);
        return ResponseEntity.ok(new ApiResponse<>(true, response, null));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContentResponse>> create(@Valid @RequestBody ContentRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, contentService.create(request), null));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContentResponse>> update(@PathVariable String id,
                                                              @Valid @RequestBody ContentRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, contentService.update(id, request), null));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        contentService.delete(id);
        return ResponseEntity.ok(new ApiResponse<>(true, null, null));
    }
}
