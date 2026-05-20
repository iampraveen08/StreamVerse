package com.enveu.streamverse.service;

import com.enveu.streamverse.dto.ContentRequest;
import com.enveu.streamverse.dto.ContentResponse;
import com.enveu.streamverse.dto.PagedResponse;
import com.enveu.streamverse.dto.StreamUrlResponse;
import com.enveu.streamverse.entity.ContentEntity;
import com.enveu.streamverse.event.ContentEventPublisher;
import com.enveu.streamverse.exception.NotFoundException;
import com.enveu.streamverse.mongo.ContentMetadata;
import com.enveu.streamverse.repository.ContentMetadataRepository;
import com.enveu.streamverse.repository.ContentRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final ContentMetadataRepository metadataRepository;
    private final ContentEventPublisher eventPublisher;

    public ContentService(ContentRepository contentRepository,
                          ContentMetadataRepository metadataRepository,
                          ContentEventPublisher eventPublisher) {
        this.contentRepository = contentRepository;
        this.metadataRepository = metadataRepository;
        this.eventPublisher = eventPublisher;
    }

    @Cacheable(value = "contentList", key = "#page + ':' + #size + ':' + #search + ':' + #category + ':' + #status + ':' + #type + ':' + #sort")
    public PagedResponse<ContentResponse> list(String search, String category, String status, String type, int page, int size, String sort) {
        Page<ContentEntity> result = contentRepository.search(normalize(search), normalize(category), normalize(status), normalize(type), buildPageable(page, size, sort));
        return new PagedResponse<>(mapEntities(result.getContent()), result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Cacheable(value = "content", key = "#id")
    public ContentResponse getById(String id) {
        ContentEntity entity = contentRepository.findById(id).orElseThrow(() -> new NotFoundException("Content not found"));
        ContentMetadata metadata = metadataRepository.findById(id).orElse(null);
        return toResponse(entity, metadata);
    }

    @Transactional
    @CacheEvict(value = {"content", "contentList"}, allEntries = true)
    public ContentResponse create(ContentRequest request) {
        ContentEntity entity = new ContentEntity();
        fillEntity(entity, request);
        ContentEntity saved = contentRepository.save(entity);
        metadataRepository.save(buildMetadata(saved.getId(), request));
        return toResponse(saved, metadataRepository.findById(saved.getId()).orElse(null));
    }

    @Transactional
    @CacheEvict(value = {"content", "contentList"}, allEntries = true)
    public ContentResponse update(String id, ContentRequest request) {
        ContentEntity existing = contentRepository.findById(id).orElseThrow(() -> new NotFoundException("Content not found"));
        fillEntity(existing, request);
        ContentEntity saved = contentRepository.save(existing);
        metadataRepository.save(buildMetadata(id, request));
        return toResponse(saved, metadataRepository.findById(id).orElse(null));
    }

    @Transactional
    @CacheEvict(value = {"content", "contentList"}, allEntries = true)
    public void delete(String id) {
        if (!contentRepository.existsById(id)) {
            throw new NotFoundException("Content not found");
        }
        contentRepository.deleteById(id);
        metadataRepository.deleteById(id);
    }

    public StreamUrlResponse generateStreamUrl(String id) {
        ContentEntity entity = contentRepository.findById(id).orElseThrow(() -> new NotFoundException("Content not found"));
        eventPublisher.publishViewEvent(id);
        return new StreamUrlResponse(String.format("https://streamverse.example.com/play/%s?token=mock-%s", entity.getId(), entity.getId()));
    }

    private List<ContentResponse> mapEntities(List<ContentEntity> entities) {
        List<ContentResponse> responses = new ArrayList<>();
        for (ContentEntity entity : entities) {
            ContentMetadata metadata = metadataRepository.findById(entity.getId()).orElse(null);
            responses.add(toResponse(entity, metadata));
        }
        return responses;
    }

    private void fillEntity(ContentEntity entity, ContentRequest request) {
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setType(request.getType());
        entity.setCategory(request.getCategory());
        entity.setStatus(request.getStatus());
        entity.setTags(joinTags(request.getTags()));
    }

    private ContentMetadata buildMetadata(String id, ContentRequest request) {
        return new ContentMetadata(id, request.getSubtitles(), request.getCustomFields(), request.getRegionAvailability());
    }

    private ContentResponse toResponse(ContentEntity entity, ContentMetadata metadata) {
        ContentResponse response = new ContentResponse();
        response.setId(entity.getId());
        response.setTitle(entity.getTitle());
        response.setDescription(entity.getDescription());
        response.setType(entity.getType());
        response.setCategory(entity.getCategory());
        response.setStatus(entity.getStatus());
        response.setViewCount(entity.getViewCount());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        response.setTags(splitTags(entity.getTags()));
        if (metadata != null) {
            response.setSubtitles(metadata.getSubtitles());
            response.setCustomFields(metadata.getCustomFields());
            response.setRegionAvailability(metadata.getRegionAvailability());
        }
        return response;
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String property = parts.length > 0 ? parts[0] : "createdAt";
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1]) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, property));
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String joinTags(List<String> tags) {
        return (tags == null || tags.isEmpty()) ? null : String.join(",", tags);
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return List.of(tags.split(","));
    }
}
