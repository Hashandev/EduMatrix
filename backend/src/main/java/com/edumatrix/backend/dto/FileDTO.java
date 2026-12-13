package com.edumatrix.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What we send back after an upload (we never send the bytes here)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDTO {

    private String id;
    private String fileName;
    private String contentType;
    private long size;
}
