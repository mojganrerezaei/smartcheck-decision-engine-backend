package com.smartcheck.service.impl;


import com.smartcheck.entity.DocumentTransaction;
import com.smartcheck.service.ai.AiInferenceService;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class AiInferenceServiceImpl implements AiInferenceService {

    @Override
    public void processConfidenceCalibration(DocumentTransaction transaction) {
        try {
            // Absolute path to your virtual environment python executable on Windows 10
            String pythonExecutable = "C:/Users/Poone/Desktop/machinelearning/qmnist_confidence_calibration/.venv1/Scripts/python.exe";
            // Absolute path to the script inside your spring resources directory
            String pythonScript = "C:/Users/Poone/Desktop/machinelearning/smartcheckback/src/main/resources/inference.py";
            List<String> command = new ArrayList<>();
            command.add(pythonExecutable);
            command.add(pythonScript);
            command.add(transaction.getFilePath());

            // Build and execute the OS native process pipeline
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // Read the script console standard output stream
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            String resultLine = "";
            while ((line = reader.readLine()) != null) {
                if (line.contains("DIGIT:") && line.contains("CONFIDENCE:")) {
                    resultLine = line;
                }
            }
            process.waitFor();

            // Parse the custom tokenized output string safely
            if (!resultLine.isEmpty()) {
                // Expected format: DIGIT:5;CONFIDENCE:0.9245
                String[] parts = resultLine.split(";");
                int digit = Integer.parseInt(parts[0].split(":")[1]);
                double confidence = Double.parseDouble(parts[1].split(":")[1]);

                transaction.setPredictedDigit(digit);
                transaction.setConfidenceScore(confidence);
            } else {
                throw new RuntimeException("Inference engine returned an empty output stream.");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to execute native machine learning process sequence: " + e.getMessage(), e);
        }
    }
}
