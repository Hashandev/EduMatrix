package com.edumatrix.backend.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

// Topic data that goes in and out of the API.
// No @AllArgsConstructor on purpose: with it, Jackson 3 builds the object
// through that constructor and gives null to the counts the form does not
// send -> "Cannot map null into type long" -> 400. With only the empty
// constructor, Jackson uses the setters and missing numbers stay 0.
@Data
@NoArgsConstructor
public class TopicDTO {

    private String id;
    private String classId;

    @NotBlank(message = "Title is required")
    private String title;

    private boolean visible;

    // Filled by the server (the admin topic table shows these numbers)
    private long lessonCount;
    private long tuteCount;
    private long zoomCount;

    // Filled only for the student class page (topic + its items)
    private List<ContentDTO> contents;
}
