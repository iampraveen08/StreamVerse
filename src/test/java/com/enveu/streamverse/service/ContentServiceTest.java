package com.enveu.streamverse.service;

import com.enveu.streamverse.dto.ContentResponse;
import com.enveu.streamverse.dto.PagedResponse;
import com.enveu.streamverse.entity.ContentEntity;
import com.enveu.streamverse.mongo.ContentMetadata;
import com.enveu.streamverse.repository.ContentMetadataRepository;
import com.enveu.streamverse.repository.ContentRepository;
import com.enveu.streamverse.event.ContentEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private ContentRepository contentRepository;

    @Mock
    private ContentMetadataRepository metadataRepository;

    @Mock
    private ContentEventPublisher eventPublisher;

    @InjectMocks
    private ContentService contentService;

    @Test
    void listReturnsSearchResults() {
        ContentEntity content = new ContentEntity();
        content.setId("abc-123");
        content.setTitle("Test video");
        content.setDescription("A sample item");
        content.setType("video");
        content.setCategory("movie");
        content.setStatus("published");
        content.setTags("sample,video");

        when(contentRepository.search(anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(content)));
        when(metadataRepository.findById("abc-123"))
                .thenReturn(Optional.of(new ContentMetadata("abc-123", List.of("en"), null, null)));

        PagedResponse<ContentResponse> response = contentService.list("test", "movie", "published", "video", 0, 10, "createdAt,desc");

        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getTitle()).isEqualTo("Test video");
    }
}
