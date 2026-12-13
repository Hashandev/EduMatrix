package com.edumatrix.backend.service.impl;

import java.io.IOException;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.dto.FileDTO;
import com.edumatrix.backend.model.StoredFile;
import com.edumatrix.backend.repository.StoredFileRepository;
import com.edumatrix.backend.service.FileService;

// Saves uploaded files in MongoDB and gives them back
@Service
public class FileServiceImpl implements FileService {

    private final StoredFileRepository storedFileRepository;

    public FileServiceImpl(StoredFileRepository storedFileRepository) {
        this.storedFileRepository = storedFileRepository;
    }

    @Override
    public FileDTO uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose a file");
        }

        // We only accept images and PDFs
        String type = file.getContentType();
        boolean isImage = type != null && type.startsWith("image/");
        boolean isPdf = "application/pdf".equals(type);
        if (!isImage && !isPdf) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only images and PDF files are allowed");
        }

        StoredFile storedFile = new StoredFile();
        storedFile.setFileName(file.getOriginalFilename());
        storedFile.setContentType(type);
        storedFile.setSize(file.getSize());
        storedFile.setUploadedAt(Instant.now());
        try {
            storedFile.setData(file.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the file");
        }

        StoredFile saved = storedFileRepository.save(storedFile);
        return new FileDTO(saved.getId(), saved.getFileName(), saved.getContentType(), saved.getSize());
    }

    @Override
    public StoredFile getFile(String id) {
        return storedFileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "File not found"));
    }
}
