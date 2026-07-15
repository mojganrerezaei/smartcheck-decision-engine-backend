package com.smartcheck.service.ai;

import com.smartcheck.entity.DocumentTransaction;

public interface AiInferenceService {
    /**
     * Executes the external calibrated ML python model and populates
     * prediction digits and real confidence metrics into the entity context.
     */
    void processConfidenceCalibration(DocumentTransaction transaction);
}
