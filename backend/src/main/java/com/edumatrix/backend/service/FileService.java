package com.edumatrix.backend.service;

import org.springframework.web.multipart.MultipartFile;

import com.edumatrix.backend.dto.FileDTO;
import com.edumatrix.backend.model.StoredFile;

// Upload and read files (class images and tute PDFs)
public interface FileService {

    FileDTO uploadFile(MultipartFile file);

    StoredFile getFile(String id);
}
