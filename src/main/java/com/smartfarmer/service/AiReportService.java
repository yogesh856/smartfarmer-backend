package com.smartfarmer.service;

import com.smartfarmer.model.AiReport;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.model.HealthRecord;
import com.smartfarmer.repository.AiReportRepository;
import com.smartfarmer.repository.AnimalRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AiReportService {
    private final GeminiService geminiService;
    private final AiReportRepository aiReportRepository;
    private final FarmerService farmerService;
    private final AnimalRepository animalRepository;

    public AiReportService(GeminiService geminiService, AiReportRepository aiReportRepository, FarmerService farmerService, AnimalRepository animalRepository) {
        this.geminiService = geminiService;
        this.aiReportRepository = aiReportRepository;
        this.farmerService = farmerService;
        this.animalRepository = animalRepository;
    }

    public AiReport generateAndSave(Farmer farmer, Animal animal, HealthRecord current, List<HealthRecord> trend) {
        String language = farmer.getLanguage() == null ? "Hindi" : farmer.getLanguage();

        String prompt = buildPrompt(language, farmer, animal, current, trend);
        String aiText = geminiService.generateText(prompt);
        if (aiText == null) {
            aiText = "Health Analysis (fallback)\n" +
                    "- Problem: " + safe(animal.getId()) + "\n" +
                    "- Suggestion: Please check the animal and consult a vet if symptoms persist.";
        }

        AiReport report = new AiReport();
        report.setAnimalId(animal.getId());
        report.setFarmerId(farmer.getId());
        report.setReport(aiText);
        report.setHealthSummary(extractSection(aiText, "Health Summary"));
        report.setTrendAnalysis(extractSection(aiText, "Trend Analysis"));
        Instant now = Instant.now();
        report.setTimestamp(now);
        report.setAutoDeleteAt(now.plus(30, ChronoUnit.DAYS));
        return aiReportRepository.create(report);
    }

    public AiReport getLatestForFarmerUsername(String username, String animalId) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new IllegalArgumentException("animal not found"));
        if (!farmer.getId().equals(animal.getFarmerId())) throw new IllegalArgumentException("forbidden");
        return aiReportRepository.findLatestForAnimal(farmer.getId(), animalId).orElse(null);
    }

    public List<AiReport> getHistoryForFarmerUsername(String username, String animalId, int limit) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        Animal animal = animalRepository.findById(animalId).orElseThrow(() -> new IllegalArgumentException("animal not found"));
        if (!farmer.getId().equals(animal.getFarmerId())) throw new IllegalArgumentException("forbidden");
        int capped = Math.max(1, Math.min(limit, 200));
        return aiReportRepository.listForAnimal(farmer.getId(), animalId, capped);
    }

    private static String buildPrompt(String language, Farmer farmer, Animal animal, HealthRecord current, List<HealthRecord> trend) {
        return """
Role: You are an expert livestock veterinarian and practical farming advisor.
Task: Analyze the animal health data, identify likely issues, and give actionable steps.
Output language: %s
Style: Simple, clear, farmer-friendly.

Animal:
- id: %s
- name: %s
- type: %s
- breed: %s
- age: %s
- weight: %s

Current readings:
- temperature: %s
- blood_pressure: %s
- spo2: %s
- battery: %s

Trend (recent readings count=%d): provide a short trend analysis.

Return answer in this format:
Health Summary:
...
Reason:
...
Suggestion:
...
Trend Analysis:
...
""".formatted(
                language,
                safe(animal.getId()),
                safe(animal.getName()),
                safe(animal.getType()),
                safe(animal.getBreed()),
                safe(animal.getAge()),
                safe(animal.getWeight()),
                safe(current.getTemperature()),
                safe(current.getBloodPressure()),
                safe(current.getSpo2()),
                safe(current.getBattery()),
                trend == null ? 0 : trend.size()
        );
    }

    private static String extractSection(String text, String header) {
        if (text == null) return null;
        String h = header + ":";
        int idx = text.indexOf(h);
        if (idx < 0) return null;
        int start = idx + h.length();
        int end = text.indexOf("\n\n", start);
        if (end < 0) end = Math.min(text.length(), start + 500);
        return text.substring(start, end).trim();
    }

    private static String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}

