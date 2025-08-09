package com.example.bookmarkintel.web.dto;

import jakarta.validation.constraints.NotBlank;

public class ShareRequest {
    @NotBlank
    private String url;
    private String title;
    private String sourceApp;

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSourceApp() { return sourceApp; }
    public void setSourceApp(String sourceApp) { this.sourceApp = sourceApp; }
}