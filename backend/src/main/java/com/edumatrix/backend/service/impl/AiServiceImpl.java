package com.edumatrix.backend.service.impl;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.edumatrix.backend.ai.GeminiClient;
import com.edumatrix.backend.dto.AskRequest;
import com.edumatrix.backend.dto.AskResponse;
import com.edumatrix.backend.dto.PdfDocumentDTO;
import com.edumatrix.backend.model.DocumentChunk;
import com.edumatrix.backend.model.PdfDocument;
import com.edumatrix.backend.repository.DocumentChunkRepository;
import com.edumatrix.backend.repository.PdfDocumentRepository;
import com.edumatrix.backend.service.AiService;

// AI PDF Q&A (this idea is called RAG: Retrieval-Augmented Generation)
// 1. Upload: read the PDF text, cut it into small pieces (chunks), save them.
// 2. Ask:    find the pieces that share the most words with the question,
//            send only those pieces + the question to the AI,
//            and tell the AI to answer only from that text.
@Service
public class AiServiceImpl implements AiService {

    // How many letters in one chunk
    private static final int CHUNK_SIZE = 1000;

    // How many of the best chunks we send to the AI
    private static final int TOP_CHUNKS = 5;

    // Common words that do not help the search
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "are", "was", "what", "why", "how", "when", "where",
            "which", "who", "does", "this", "that", "with", "from", "about", "into",
            "can", "you", "your", "explain", "tell", "give", "please");

    private final PdfDocumentRepository pdfDocumentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final GeminiClient geminiClient;

    public AiServiceImpl(PdfDocumentRepository pdfDocumentRepository,
                         DocumentChunkRepository documentChunkRepository,
                         GeminiClient geminiClient) {
        this.pdfDocumentRepository = pdfDocumentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.geminiClient = geminiClient;
    }

    // ---------- Upload ----------

    // Read the PDF page by page, cut the text into chunks, and save everything
    @Override
    public PdfDocumentDTO uploadPdf(String userId, MultipartFile file) {
        checkIsPdf(file);

        try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
            int pageCount = pdf.getNumberOfPages();
            PDFTextStripper stripper = new PDFTextStripper();

            // Save the PDF information first, so we get its id
            PdfDocument document = new PdfDocument();
            document.setUserId(userId);
            document.setFileName(file.getOriginalFilename());
            document.setPageCount(pageCount);
            document.setUploadedAt(Instant.now());
            PdfDocument savedDocument = pdfDocumentRepository.save(document);

            // Read each page and cut its text into chunks
            List<DocumentChunk> chunks = new ArrayList<>();
            for (int page = 1; page <= pageCount; page++) {
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                String pageText = stripper.getText(pdf).trim();

                for (int start = 0; start < pageText.length(); start += CHUNK_SIZE) {
                    int end = Math.min(start + CHUNK_SIZE, pageText.length());
                    chunks.add(new DocumentChunk(null, savedDocument.getId(), page,
                            pageText.substring(start, end)));
                }
            }

            // A scanned PDF (only pictures) has no text we can read
            if (chunks.isEmpty()) {
                pdfDocumentRepository.deleteById(savedDocument.getId());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "This PDF has no text. It may be a scanned image.");
            }

            documentChunkRepository.saveAll(chunks);
            return convertToDTO(savedDocument);

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read this PDF file");
        }
    }

    // ---------- List and delete ----------

    // PDFs uploaded by one student
    @Override
    public List<PdfDocumentDTO> getMyDocuments(String userId) {
        return pdfDocumentRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Delete a PDF and all its chunks
    @Override
    public void deleteDocument(String userId, String documentId) {
        findMyDocumentOrThrow(userId, documentId);
        documentChunkRepository.deleteByDocumentId(documentId);
        pdfDocumentRepository.deleteById(documentId);
    }

    // ---------- Ask ----------

    // Find the best chunks and ask the AI to answer from them
    @Override
    public AskResponse ask(String userId, AskRequest request) {
        findMyDocumentOrThrow(userId, request.getDocumentId());

        List<String> questionWords = getKeywords(request.getQuestion());
        List<DocumentChunk> allChunks = documentChunkRepository.findByDocumentId(request.getDocumentId());

        // Keep the chunks that share at least one word with the question, best first
        List<DocumentChunk> bestChunks = allChunks.stream()
                .filter(chunk -> score(chunk, questionWords) > 0)
                .sorted(Comparator.comparingInt((DocumentChunk chunk) -> score(chunk, questionWords)).reversed())
                .limit(TOP_CHUNKS)
                .toList();

        if (bestChunks.isEmpty()) {
            return new AskResponse("Sorry, I could not find this in the PDF.", List.of());
        }

        List<String> sources = bestChunks.stream()
                .map(chunk -> chunk.getPageNumber())
                .distinct()
                .sorted()
                .map(page -> "Page " + page)
                .toList();

        // No AI key yet: show the best matching text instead of an AI answer
        if (!geminiClient.isConfigured()) {
            String bestText = bestChunks.get(0).getText();
            return new AskResponse(
                    "AI is not set up yet (no AI_API_KEY). The most related part of the PDF is:\n\n" + bestText,
                    sources);
        }

        try {
            String answer = geminiClient.generate(buildPrompt(request.getQuestion(), bestChunks));
            return new AskResponse(answer, sources);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The AI service did not answer. Try again.");
        }
    }

    // ---------- Helper methods ----------

    // Only accept PDF files
    private void checkIsPdf(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (file.isEmpty() || name == null || !name.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload a PDF file");
        }
    }

    // A student can only use their own PDFs
    private PdfDocument findMyDocumentOrThrow(String userId, String documentId) {
        PdfDocument document = pdfDocumentRepository.findById(documentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Document not found with id: " + documentId));
        if (!document.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your document");
        }
        return document;
    }

    // "What is ACID in databases?" -> ["acid", "databases"]
    private List<String> getKeywords(String question) {
        List<String> keywords = new ArrayList<>();
        for (String word : question.toLowerCase().split("[^a-z0-9]+")) {
            if (word.length() >= 3 && !STOP_WORDS.contains(word)) {
                keywords.add(word);
            }
        }
        return keywords;
    }

    // Score = how many question words are found in this chunk
    private int score(DocumentChunk chunk, List<String> questionWords) {
        String text = chunk.getText().toLowerCase();
        int score = 0;
        for (String word : questionWords) {
            if (text.contains(word)) {
                score++;
            }
        }
        return score;
    }

    // The message we send to the AI
    private String buildPrompt(String question, List<DocumentChunk> chunks) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a helpful teacher. Answer the student's question in simple English, ");
        prompt.append("using ONLY the text below. If the answer is not in the text, say: ");
        prompt.append("\"Sorry, I could not find this in the PDF.\"\n\n");
        prompt.append("Text from the PDF:\n");
        for (DocumentChunk chunk : chunks) {
            prompt.append("[Page ").append(chunk.getPageNumber()).append("]\n");
            prompt.append(chunk.getText()).append("\n\n");
        }
        prompt.append("Question: ").append(question);
        return prompt.toString();
    }

    // Model -> DTO
    private PdfDocumentDTO convertToDTO(PdfDocument document) {
        return new PdfDocumentDTO(
                document.getId(),
                document.getFileName(),
                document.getPageCount(),
                document.getUploadedAt()
        );
    }
}
