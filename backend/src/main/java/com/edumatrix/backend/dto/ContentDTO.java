package com.edumatrix.backend.dto;

import java.time.LocalDateTime;

import com.edumatrix.backend.model.ContentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Lesson / tute / zoom data that goes in and out of the API
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContentDTO {

    private String id;
    private String topicId;
    private String classId;

    @NotNull(message = "Type is required")
    private ContentType type;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String videoUrl;          // LESSON
    private String fileId;            // TUTE
    private String fileName;          // TUTE
    private String zoomLink;          // ZOOM
    private LocalDateTime zoomTime;   // ZOOM, e.g. "2026-12-20T18:30"
}
