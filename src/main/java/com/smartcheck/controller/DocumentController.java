package com.smartcheck.controller;



import com.smartcheck.entity.DocumentTransaction;
import com.smartcheck.service.DocumentTransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
// Crucial: Allow CORS for Next.js default port (3000)
@CrossOrigin(origins ="http://localhost:3000")
public class DocumentController {

    private final DocumentTransactionService documentService;

    public DocumentController(DocumentTransactionService documentService) {
        this.documentService = documentService;
    }

    /**
     * Endpoint for customers to upload documents for automated AI processing.
     */
    @PostMapping("/upload")
    public ResponseEntity<DocumentTransaction> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            DocumentTransaction processedTransaction = documentService.processNewDocument(file);
            return ResponseEntity.ok(processedTransaction);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Endpoint for Bank Operators to fetch items requiring manual human review.
     */
    @GetMapping("/pending")
    public ResponseEntity<List<DocumentTransaction>> getPendingDocuments() {
        List<DocumentTransaction> pendingItems = documentService.getPendingReviews();
        return ResponseEntity.ok(pendingItems);
    }
}
