package com.enveu.streamverse.dto;

public class StreamUrlResponse {
    private String streamUrl;

    public StreamUrlResponse() {
    }

    public StreamUrlResponse(String streamUrl) {
        this.streamUrl = streamUrl;
    }

    public String getStreamUrl() {
        return streamUrl;
    }

    public void setStreamUrl(String streamUrl) {
        this.streamUrl = streamUrl;
    }
}
