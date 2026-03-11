package com.smartfarmer.service;

import com.smartfarmer.dto.AiChatRequest;
import com.smartfarmer.dto.AiChatResponse;
import com.smartfarmer.dto.LiveAnimalDataResponse;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {
    private final FarmerService farmerService;
    private final AnimalService animalService;
    private final RealtimeDbService realtimeDbService;
    private final GeminiService geminiService;

    public AiChatService(
            FarmerService farmerService,
            AnimalService animalService,
            RealtimeDbService realtimeDbService,
            GeminiService geminiService
    ) {
        this.farmerService = farmerService;
        this.animalService = animalService;
        this.realtimeDbService = realtimeDbService;
        this.geminiService = geminiService;
    }

    public AiChatResponse chat(String farmerUsername, AiChatRequest req) {
        Farmer farmer = farmerService.getByUsernameOrThrow(farmerUsername);

        Animal animal = null;
        LiveAnimalDataResponse live = null;
        if (req.getAnimalId() != null && !req.getAnimalId().isBlank()) {
            animal = animalService.getForFarmerUsername(farmerUsername, req.getAnimalId().trim());
            live = realtimeDbService.getLiveAnimalData(animal.getId());
        }

        String language = farmer.getLanguage() == null || farmer.getLanguage().isBlank()
                ? "Hindi"
                : farmer.getLanguage();

        String prompt = buildPrompt(language, req.getMessage(), animal, live);

        String answer = geminiService.generateTextWithOptionalImage(
                prompt,
                req.getPhotoBase64(),
                req.getPhotoMimeType()
        );

        if (answer == null || answer.isBlank()) {
            answer = "AI service is not configured right now. Please try again later.";
        }

        return new AiChatResponse(answer);
    }

    private static String buildPrompt(String language, String userMessage, Animal animal, LiveAnimalDataResponse live) {
        StringBuilder sb = new StringBuilder();
        sb.append("Role: You are an expert livestock veterinarian and practical farming advisor.\n");
        sb.append("Language: ").append(language).append("\n");
        sb.append("Style: Simple, clear, farmer-friendly.\n\n");

        if (animal != null) {
            sb.append("Selected Animal:\n");
            sb.append("- id: ").append(safe(animal.getId())).append("\n");
            sb.append("- name: ").append(safe(animal.getName())).append("\n");
            sb.append("- type: ").append(safe(animal.getType())).append("\n");
            sb.append("- breed: ").append(safe(animal.getBreed())).append("\n");
            sb.append("- age: ").append(safe(animal.getAge())).append("\n");
            sb.append("- weight: ").append(safe(animal.getWeight())).append("\n\n");
        }

        if (live != null) {
            sb.append("Current Live Readings:\n");
            sb.append("- temperature: ").append(safe(live.getTemperature())).append("\n");
            sb.append("- blood_pressure: ").append(safe(live.getBloodPressure())).append("\n");
            sb.append("- spo2: ").append(safe(live.getSpo2())).append("\n");
            sb.append("- battery: ").append(safe(live.getBattery())).append("\n");
            sb.append("- latitude: ").append(safe(live.getLatitude())).append("\n");
            sb.append("- longitude: ").append(safe(live.getLongitude())).append("\n\n");
        }

        sb.append("Farmer question:\n");
        sb.append(userMessage == null ? "" : userMessage.trim()).append("\n\n");
        sb.append("Answer with clear steps and precautions.\n");
        return sb.toString();
    }

    private static String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}

