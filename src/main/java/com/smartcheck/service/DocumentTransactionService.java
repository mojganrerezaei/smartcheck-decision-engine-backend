package com.smartcheck.service;


import com.smartcheck.entity.DocumentTransaction;
import com.smartcheck.repository.DocumentTransactionRepository;
import com.smartcheck.service.ai.AiInferenceService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentTransactionService {

    private final DocumentTransactionRepository repository;
    private final AiInferenceService aiInferenceService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public DocumentTransactionService(DocumentTransactionRepository repository, AiInferenceService aiInferenceService) {
        this.repository = repository;
        this.aiInferenceService = aiInferenceService;
    }

    @Transactional
    public DocumentTransaction processNewDocument(MultipartFile file) throws IOException {
        // 1. Ensure the upload directory exists
        Path directory = Paths.get(uploadDir);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        // 2. Save the multipart file to the local file system securely
        String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = directory.resolve(uniqueFileName);
        file.transferTo(filePath.toFile());

        // 3. Initialize the transaction entity
        DocumentTransaction transaction = new DocumentTransaction();
        transaction.setFileName(uniqueFileName);
        transaction.setFilePath(filePath.toString());

        // 4. Delegate to Python AI Bridge for Inference
        aiInferenceService.processConfidenceCalibration(transaction);

        // 5. DECISION ENGINE: Apply Business Rules based on Calibrated Confidence
        double confidence = transaction.getConfidenceScore();
        if (confidence >= 0.90) {
            transaction.setStatus(DocumentTransaction.TransactionStatus.AUTOMATED_APPROVED);
        } else if (confidence >= 0.65) {
            transaction.setStatus(DocumentTransaction.TransactionStatus.PENDING_HUMAN_REVIEW);
        } else {
            transaction.setStatus(DocumentTransaction.TransactionStatus.AUTOMATED_REJECTED);
        }

        // 6. Persist the final calculated state to PostgreSQL
        return repository.save(transaction);
    }

    public List<DocumentTransaction> getPendingReviews() {
        return repository.findByStatus(DocumentTransaction.TransactionStatus.PENDING_HUMAN_REVIEW);
    }
}
