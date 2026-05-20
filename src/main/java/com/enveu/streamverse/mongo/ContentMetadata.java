package com.enveu.streamverse.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;

@Document(collection = "content_metadata")
public class ContentMetadata {

    @Id
    private String id;
    private List<String> subtitles;
    private Map<String, String> customFields;
    private Map<String, Boolean> regionAvailability;

    public ContentMetadata() {
    }

    public ContentMetadata(String id, List<String> subtitles, Map<String, String> customFields, Map<String, Boolean> regionAvailability) {
        this.id = id;
        this.subtitles = subtitles;
        this.customFields = customFields;
        this.regionAvailability = regionAvailability;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<String> getSubtitles() {
        return subtitles;
    }

    public void setSubtitles(List<String> subtitles) {
        this.subtitles = subtitles;
    }

    public Map<String, String> getCustomFields() {
        return customFields;
    }

    public void setCustomFields(Map<String, String> customFields) {
        this.customFields = customFields;
    }

    public Map<String, Boolean> getRegionAvailability() {
        return regionAvailability;
    }

    public void setRegionAvailability(Map<String, Boolean> regionAvailability) {
        this.regionAvailability = regionAvailability;
    }
}
