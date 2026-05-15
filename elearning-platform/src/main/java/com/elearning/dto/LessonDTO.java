package com.elearning.dto;

import lombok.Data;

@Data
public class LessonDTO {
    private String title;
    private String content;
    private Integer orderIndex;
    private String contentUrl;    // NOUVEAU
    private String contentType;   // NOUVEAU (VIDEO, PDF, TEXT)
}