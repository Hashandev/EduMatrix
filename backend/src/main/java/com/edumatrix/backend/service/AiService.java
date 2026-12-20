package com.edumatrix.backend.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.edumatrix.backend.dto.AskRequest;
import com.edumatrix.backend.dto.AskResponse;
import com.edumatrix.backend.dto.PdfDocumentDTO;

// What the AI PDF Q&A service can do
public interface AiService {

    // Read a PDF, cut its text into pieces, and save them
    PdfDocumentDTO uploadPdf(String userId, MultipartFile file);

    List<PdfDocumentDTO> getMyDocuments(String userId);

    void deleteDocument(String userId, String documentId);

    // Answer a question using only the text of the PDF
    AskResponse ask(String userId, AskRequest request);
}
